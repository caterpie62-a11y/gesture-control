package com.gesturecontrol.domain.gesture

import android.content.Context
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import com.gesturecontrol.util.HapticFeedbackManager

/**
 * Менеджер жестов — объединяет SwipeDetector и визуальные подсказки (раздел 6 ТЗ).
 * Интегрируется с OverlayService для обработки свайпов поверх всех приложений.
 */
class GestureManager(
    private val context: Context,
    private val swipeCallback: SwipeDetector.SwipeCallback,
) {
    private val hapticFeedback = HapticFeedbackManager(context)
    private var swipeDetector = SwipeDetector(GestureConfig.Default)
    private var hintOverlay: GestureHintOverlay? = null
    private var isBlindModeActive = false
    private var isGesturesModeActive = false
    private var lastGestureTime = 0L

    // WindowManager для оверлеев
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    init {
        swipeDetector.callback = swipeCallback
    }

    /**
     * Обновить конфигурацию жестов.
     */
    fun updateConfig(newConfig: GestureConfig) {
        swipeDetector.updateConfig(newConfig)
    }

    /**
     * Обработать MotionEvent.
     * @return true если жест был распознан
     */
    fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isGesturesModeActive) return false

        return swipeDetector.onTouchEvent(event)
    }

    /**
     * Включить/выключить режим жестов.
     */
    fun setGesturesModeActive(active: Boolean) {
        isGesturesModeActive = active

        if (active) {
            showGestureHints()
        }
    }

    /**
     * Включить/выключить режим слепых жестов.
     */
    fun setBlindModeActive(active: Boolean) {
        isBlindModeActive = active

        if (active) {
            showGestureHints()
        } else {
            hideGestureHints()
        }
    }

    /**
     * Показать стрелки-подсказки (1 секунда).
     */
    private fun showGestureHints() {
        hideGestureHints()

        val display = windowManager.defaultDisplay
        val metrics = android.util.DisplayMetrics().also { display.getRealMetrics(it) }
        val screenWidth = metrics.widthPixels
        val screenHeight = metrics.heightPixels

        // Создаём overlay для стрелок
        hintOverlay = GestureHintOverlay(
            windowManager = windowManager,
            screenWidth = screenWidth,
            screenHeight = screenHeight,
            onDismiss = { hintOverlay = null },
        )

        hintOverlay?.show()

        // Вибрация
        hapticFeedback.vibrate(10)
    }

    /**
     * Скрыть стрелки-подсказки.
     */
    private fun hideGestureHints() {
        hintOverlay?.dismiss()
        hintOverlay = null
    }

    /**
     * Показать ripple-эффект в точке выполнения жеста.
     */
    fun showRippleAt(x: Float, y: Float) {
        hintOverlay?.showRipple(x, y)
    }

    /**
     * Проверить, активен ли режим жестов.
     */
    fun isGesturesModeActive(): Boolean = isGesturesModeActive

    /**
     * Проверить, активен ли режим слепых жестов.
     */
    fun isBlindModeActive(): Boolean = isBlindModeActive
}
