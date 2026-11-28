package com.gesturecontrol.service.radialmenu

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.util.TypedValue
import android.view.GestureDetector
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import com.gesturecontrol.R
import com.gesturecontrol.domain.action.RadialMenuSlot
import com.gesturecontrol.domain.model.RadialMenuConfig
import com.gesturecontrol.util.HapticFeedbackManager

/**
 * RadialMenuOverlay — отображает круговое меню поверх всех приложений (раздел 5 ТЗ).
 * Использует WindowManager.TYPE_APPLICATION_OVERLAY.
 *
 * features:
 * - 6 кнопок по окружности с шагом 60°
 * - Spring-анимация раскрытия
 * - Автозакрытие через N секунд
 * - Закрытие по тапу на фон
 * - Адаптивное позиционирование у краёв экрана
 */
@SuppressLint("ViewConstructor")
class RadialMenuOverlay(
    private val context: Context,
    private val slots: List<RadialMenuSlot>,
    private val config: RadialMenuConfig = RadialMenuConfig.Default,
    private val callbacks: RadialMenuCallbacks,
) {
    private val hapticFeedback = HapticFeedbackManager(context)
    // WindowManager
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    // Layout params для оверлея
    private val layoutParams = WindowManager.LayoutParams().apply {
        width = WindowManager.LayoutParams.MATCH_PARENT
        height = WindowManager.LayoutParams.MATCH_PARENT
        type = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }
        flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH
        format = PixelFormat.TRANSLUCENT
        gravity = Gravity.CENTER
    }

    // Основной layout
    private val rootLayout: ViewGroup
    private val menuContainer: ViewGroup

    // Анимация
    private val overshootInterpolator = OvershootInterpolator(0.6f)

    // Автозакрытие
    private var autoCloseHandler: android.os.Handler? = null
    private var autoCloseRunnable: Runnable? = null

    // Центр меню (будет установлен при показе)
    private var centerX = 0f
    private var centerY = 0f

    // Кнопки меню (будут созданы динамически)
    private val menuButtonViews = mutableListOf<View>()

    init {
        // Создаём root layout
        rootLayout = LayoutInflater.from(context).inflate(R.layout.overlay_radial_menu, null) as ViewGroup

        // Менеджер меню
        menuContainer = rootLayout.findViewById(R.id.menu_container)

        // Жесты для закрытия
        val gestureDetector = GestureDetector(
            context,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(e: MotionEvent): Boolean = true

                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    // Тап вне кнопок — закрыть меню
                    dismiss()
                    return true
                }
            },
        )

        rootLayout.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            true
        }

        // Инициализация кнопок меню
        createMenuButtons()
    }

    /**
     * Показать меню.
     */
    fun show(centerX: Float, centerY: Float) {
        this.centerX = centerX
        this.centerY = centerY

        // Адаптивное позиционирование
        val adjustedPosition = adjustPositionForEdges(centerX, centerY)

        // Обновляем позицию контейнера
        updateMenuPosition(adjustedPosition.x, adjustedPosition.y)

        // Показываем overlay
        windowManager.addView(rootLayout, layoutParams)

        // Запускаем анимацию раскрытия
        animateMenuOpen()

        // Запускаем автозакрытие
        startAutoClose()

        hapticFeedback.vibrate(10)
    }

    /**
     * Закрыть меню.
     */
    fun dismiss() {
        try {
            windowManager.removeView(rootLayout)
            stopAutoClose()
            callbacks.onMenuDismissed()
        } catch (e: Exception) {
            // Ignore if already removed
        }
    }

    /**
     * Обновить список кнопок (при смене профиля).
     */
    fun updateItems(newItems: List<RadialMenuSlot>) {
        menuContainer.removeAllViews()
        menuButtonViews.clear()
        createMenuButtons()
    }

    // ---- Private methods ----

    private fun createMenuButtons() {
        slots.forEachIndexed { index, item ->
            val button = createMenuItemView(item, index)
            menuContainer.addView(button)
            menuButtonViews.add(button)
        }
    }

    private fun createMenuItemView(slot: RadialMenuSlot, index: Int): View {
        return LayoutInflater.from(context).inflate(R.layout.item_radial_menu_button, null).apply {
            val iconView = findViewById<ImageView>(R.id.menu_button_icon)
            val labelView = findViewById<TextView>(R.id.menu_button_label)

            iconView.setImageResource(slot.iconRes)
            labelView.text = slot.label

            // Настройка клика
            setOnClickListener {
                callbacks.onSlotClicked(slot)
                dismiss()
            }

            // Начальная прозрачность для анимации
            alpha = 0f
            tag = index // Сохраняем индекс для анимации
        }
    }

    private fun updateMenuPosition(x: Float, y: Float) {
        layoutParams.x = x.toInt()
        layoutParams.y = y.toInt()
    }

    /**
     * Адаптивное позиционирование у краёв экрана.
     */
    private fun adjustPositionForEdges(x: Float, y: Float): Pair<Float, Float> {
        val display = windowManager.defaultDisplay
        val metrics = android.util.DisplayMetrics().also { display.getRealMetrics(it) }
        val screenW = metrics.widthPixels.toFloat()
        val screenH = metrics.heightPixels.toFloat()

        val menuRadius = config.radius

        // Если кнопка у края, смещаем центр внутрь
        var adjustedX = x
        var adjustedY = y

        if (x - menuRadius < 0) {
            adjustedX = menuRadius
        } else if (x + menuRadius > screenW) {
            adjustedX = screenW - menuRadius
        }

        if (y - menuRadius < 0) {
            adjustedY = menuRadius
        } else if (y + menuRadius > screenH) {
            adjustedY = screenH - menuRadius
        }

        return adjustedX to adjustedY
    }

    private fun animateMenuOpen() {
        menuButtonViews.forEachIndexed { index, button ->
            val delay = config.staggerDelayMs * index

            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                button.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(250)
                    .setInterpolator(overshootInterpolator)
                    .start()
            }, delay)
        }
    }

    private fun startAutoClose() {
        stopAutoClose()

        autoCloseHandler = android.os.Handler(android.os.Looper.getMainLooper())
        autoCloseRunnable = Runnable { dismiss() }

        val autoCloseTime = if (config.autoCloseMs > 0) config.autoCloseMs else 0

        if (autoCloseTime > 0) {
            autoCloseHandler?.postDelayed(autoCloseRunnable!!, autoCloseTime)
        }
    }

    private fun stopAutoClose() {
        autoCloseHandler?.removeCallbacksAndMessages(null)
        autoCloseHandler = null
        autoCloseRunnable = null
    }

    // Callback interface
    interface RadialMenuCallbacks {
        fun onSlotClicked(slot: RadialMenuSlot)
        fun onMenuDismissed()
    }
}
