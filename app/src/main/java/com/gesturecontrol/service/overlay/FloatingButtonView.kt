package com.gesturecontrol.service.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import com.gesturecontrol.domain.model.FloatingButtonConfig
import com.gesturecontrol.util.HapticFeedbackManager

/**
 * FloatingButtonView — кастомная View для плавающей кнопки оверлея (раздел 4 ТЗ).
 * Поддерживает:
 * - Перетаскивание с магнитным прилипанием к краям
 * - Одиночный тап — переключение режима жестов
 * - Двойной тап — режим слепых жестов
 * - Долгое нажатие — открытие кругового меню
 */
@SuppressLint("ViewConstructor")
class FloatingButtonView(
    context: Context,
    private val config: FloatingButtonConfig,
    private val callbacks: FloatingButtonCallbacks,
) : FrameLayout(context) {
    private val hapticFeedback = HapticFeedbackManager(context)

    // Внутренние view
    private val containerView: View
    private val iconView: ImageView
    private val statusIndicator: View

    // Параметры
    private var buttonSizePx: Int = (config.size * context.resources.displayDensity + 0.5f).toInt()
    private var centerX: Float = 0f
    private var centerY: Float = 0f

    // Состояние
    private var isGesturesModeActive = false
    private var isDragging = false

    // Жесты
    private val gestureDetector: GestureDetector
    private val scaleGestureDetector: ScaleGestureDetector

    // Анимации
    private val overshootInterpolator = OvershootInterpolator(0.6f)
    private val accelerateDecelerateInterpolator = AccelerateDecelerateInterpolator()

    // Границы экрана (обновляются при показе)
    private var screenBounds: RectF? = null

    init {
        isClickable = true
        isFocusable = false

        // Создаём layout
        val params = LayoutParams(
            LayoutParams.WRAP_CONTENT,
            LayoutParams.WRAP_CONTENT,
        )
        params.gravity = CENTER

        // Контейнер кнопки
        containerView = View(context).apply {
            layoutParams = params
            background = createButtonBackground()
        }

        // Иконка
        iconView = ImageView(context).apply {
            layoutParams = LayoutParams(buttonSizePx / 2, buttonSizePx / 2)
            layoutParams.gravity = CENTER
            setImageResource(getIconResId(config.icon))
            setColorFilter(Color.WHITE)
        }

        // Индикатор статуса (обводка)
        statusIndicator = View(context).apply {
            layoutParams = LayoutParams(
                buttonSizePx + 6,
                buttonSizePx + 6,
            )
            layoutParams.gravity = CENTER
            visibility = GONE
            background = createStatusRing()
        }

        addView(containerView)
        addView(iconView)
        addView(statusIndicator)

        // Инициализация жестов
        gestureDetector = GestureDetector(
            context,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(e: MotionEvent): Boolean = true

                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    callbacks.onSingleTap()
                    hapticFeedback.vibrate(10)
                    return true
                }

                override fun onDoubleTap(e: MotionEvent): Boolean {
                    callbacks.onDoubleClick()
                    hapticFeedback.vibrate(10)
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    callbacks.onLongPress()
                    hapticFeedback.vibrate(10)
                }

                override fun onScroll(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    distanceX: Float,
                    distanceY: Float,
                ): Boolean {
                    if (!isDragging) {
                        isDragging = true
                        showShadow()
                    }

                    // Обновляем позицию
                    val newX = centerX + e2.rawX
                    val newY = centerY + e2.rawY

                    updatePosition(newX, newY)
                    return true
                }

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float,
                ): Boolean {
                    isDragging = false
                    hideShadow()
                    snapToEdge()
                    return true
                }
            },
        )

        scaleGestureDetector = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleEnd(detector: ScaleGestureDetector) {
                isDragging = false
                hideShadow()
                snapToEdge()
            }
        })
    }

    /**
     * Показать кнопку на экране.
     */
    fun show(screenBounds: RectF) {
        this.screenBounds = screenBounds

        // Устанавливаем начальную позицию (центр экрана)
        if (centerX == 0f || centerY == 0f) {
            centerX = screenBounds.centerX()
            centerY = screenBounds.centerY()
        }

        // Применяем размеры и стиль
        applyConfig()

        // Обновляем bounds для snap
        updateLayoutParams()
    }

    /**
     * Обновить конфигурацию (при изменении настроек).
     */
    fun updateConfig(newConfig: FloatingButtonConfig) {
        config.copy(newConfig)
        buttonSizePx = (config.size * context.resources.displayDensity + 0.5f).toInt()
        applyConfig()
    }

    /**
     * Переключить режим жестов с визуальной индикацией.
     */
    fun toggleGesturesMode() {
        isGesturesModeActive = !isGesturesModeActive
        statusIndicator.visibility = if (isGesturesModeActive) VISIBLE else GONE

        if (isGesturesModeActive) {
            callbacks.onGesturesModeChanged(true)
        } else {
            callbacks.onGesturesModeChanged(false)
        }
    }

    /**
     * Показать подсказки для режима слепых жестов.
     */
    fun showBlindGestureHints() {
        // Показываем стрелки на 1 секунду
        showOverlay(
            listOf(
                createArrowHint(ArrowDirection.UP, -100f, -100f),
                createArrowHint(ArrowDirection.DOWN, -100f, 100f),
                createArrowHint(ArrowDirection.LEFT, -100f, 0f),
                createArrowHint(ArrowDirection.RIGHT, 100f, 0f),
            ),
        )
        postDelayed({ hideOverlay() }, 1000)
    }

    /**
     * Вернуть текущую позицию центра кнопки.
     */
    fun getPosition(): FloatPoint {
        return FloatPoint(centerX, centerY)
    }

    /**
     * Установить позицию кнопки.
     */
    fun setPosition(x: Float, y: Float) {
        centerX = x
        centerY = y
        updateLayoutParams()
    }

    // ---- Private methods ----

    private fun applyConfig() {
        containerView.background = createButtonBackground()
        iconView.setImageResource(getIconResId(config.icon))
        updateLayoutParams()
    }

    private fun updateLayoutParams() {
        val params = containerView.layoutParams as LayoutParams
        params.width = buttonSizePx
        params.height = buttonSizePx

        // Позиционируем через margins
        val leftMargin = (centerX - buttonSizePx / 2).toInt()
        val topMargin = (centerY - buttonSizePx / 2).toInt()

        // Ограничиваем, чтобы не выходило за экран
        screenBounds?.let { bounds ->
            val constrainedLeft = leftMargin.coerceIn(0, (bounds.right - bounds.left).toInt() - buttonSizePx)
            val constrainedTop = topMargin.coerceIn(0, (bounds.bottom - bounds.top).toInt() - buttonSizePx)

            params.leftMargin = constrainedLeft
            params.topMargin = constrainedTop
        }

        containerView.layoutParams = params
    }

    private fun updatePosition(x: Float, y: Float) {
        // Учитываем смещение касания относительно центра кнопки
        val display = (context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager).defaultDisplay
        val size = android.util.DisplayMetrics().also { display.getRealMetrics(it) }

        centerX = x.coerceIn(0f, size.widthPixels.toFloat() - buttonSizePx)
        centerY = y.coerceIn(0f, size.heightPixels.toFloat() - buttonSizePx)

        updateLayoutParams()
    }

    /**
     * Магнитное прилипание к ближайшему краю с утапливанием на 30%.
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun snapToEdge() {
        if (screenBounds == null) return

        val bounds = screenBounds!!
        val buttonHalf = buttonSizePx / 2
        val overlap = (buttonSizePx * 0.3f).toInt() // Утапливание на 30%

        // Расстояние до каждого края
        val distLeft = centerX - bounds.left
        val distRight = bounds.right - centerX
        val distTop = centerY - bounds.top
        val distBottom = bounds.bottom - centerY

        // Находим ближайший край
        val minDist = listOf(distLeft, distRight, distTop, distBottom).minOrNull() ?: 0f

        var targetX = centerX
        var targetY = centerY

        when (minDist) {
            distLeft -> targetX = bounds.left + buttonHalf - overlap
            distRight -> targetX = bounds.right - buttonHalf + overlap
            distTop -> targetY = bounds.top + buttonHalf - overlap
            distBottom -> targetY = bounds.bottom - buttonHalf + overlap
        }

        // Анимация пружины
        animatePosition(targetX, targetY)
        callbacks.onSnappedToEdge()
    }

    private fun animatePosition(targetX: Float, targetY: Float) {
        val startX = centerX
        val startY = centerY
        val duration = 200L

        val interpolatorValue = overshootInterpolator.getInterpolation(0f) // Будет обновляться в animation

        // Использу ValueAnimator
        android.animation.ValueAnimator.ofFloat(0f, 1f).apply {
            this.duration = duration
            interpolator = overshootInterpolator
            addUpdateListener { animator ->
                val fraction = animator.animatedValue as Float
                centerX = startX + (targetX - startX) * fraction
                centerY = startY + (targetY - startY) * fraction
                updateLayoutParams()
            }
            start()
        }
    }

    private fun createButtonBackground(): GradientDrawable {
        return GradientDrawable().apply {
            setShape(GradientDrawable.OVAL)
            setColor(Color.argb(
                config.backgroundAlpha,
                Color.red(config.borderColor),
                Color.green(config.borderColor),
                Color.blue(config.borderColor),
            ))
            setStroke(4, config.borderColor)
        }
    }

    private fun createStatusRing(): GradientDrawable {
        return GradientDrawable().apply {
            setShape(GradientDrawable.OVAL)
            setColor(Color.TRANSPARENT)
            setStroke(3, Color.YELLOW)
        }
    }

    private fun showShadow() {
        containerView.elevation = 8f
    }

    private fun hideShadow() {
        containerView.elevation = 0f
    }

    private fun getIconResId(icon: FloatingButtonConfig.ButtonIcon): Int {
        return when (icon) {
            FloatingButtonConfig.ButtonIcon.FINGER -> android.R.drawable.ic_menu_mylocation
            FloatingButtonConfig.ButtonIcon.HAND -> android.R.drawable.ic_menu_mylocation
            FloatingButtonConfig.ButtonIcon.LIGHTNING -> android.R.drawable.ic_menu_mylocation
            FloatingButtonConfig.ButtonIcon.GEAR -> android.R.drawable.ic_menu_manage
            FloatingButtonConfig.ButtonIcon.CUSTOM -> android.R.drawable.ic_menu_mylocation
        }
    }

    // Interface для callbacks
    interface FloatingButtonCallbacks {
        fun onSingleTap()
        fun onDoubleClick()
        fun onLongPress()
        fun onGesturesModeChanged(isActive: Boolean)
        fun onSnappedToEdge()
    }

    // Вспомогательные классы
    private data class RectF(
        val left: Float, val top: Float, val right: Float, val bottom: Float,
    ) {
        val centerX get() = (left + right) / 2
        val centerY get() = (top + bottom) / 2
    }

    private data class FloatPoint(val x: Float, val y: Float)

    private enum class ArrowDirection { UP, DOWN, LEFT, RIGHT }

    private data class ArrowHint(
        val direction: ArrowDirection,
        val x: Float, val y: Float,
    )
}
