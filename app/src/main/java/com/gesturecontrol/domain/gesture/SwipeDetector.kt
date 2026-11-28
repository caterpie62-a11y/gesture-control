package com.gesturecontrol.domain.gesture

import android.view.MotionEvent

/**
 * Детектор свайпов с настраиваемой чувствительностью и дебаунсом (раздел 6.2-6.4 ТЗ).
 * Распознаёт: SWIPE_LEFT, SWIPE_RIGHT, SWIPE_UP, SWIPE_DOWN, DOUBLE_TAP.
 */
class SwipeDetector(
    private var config: GestureConfig = GestureConfig.Default,
) {
    private var lastSwipeTime = 0L
    private var lastTapTime = 0L
    private var startX = 0f
    private var startY = 0f
    private var isTrackingSwipe = false

    var callback: SwipeCallback? = null

    /**
     * Обновить конфигурацию.
     */
    fun updateConfig(newConfig: GestureConfig) {
        config = newConfig
    }

    /**
     * Обработать MotionEvent.
     * @return true если жест распознан
     */
    fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startX = event.rawX
                startY = event.rawY
                isTrackingSwipe = true

                // Двойной тап
                val now = System.currentTimeMillis()
                if (now - lastTapTime < 300) {
                    callback?.onGestureDetected(GestureType.DOUBLE_TAP)
                    lastTapTime = now
                    isTrackingSwipe = false
                    return true
                }
                lastTapTime = now
            }
            MotionEvent.ACTION_MOVE -> {
                if (!isTrackingSwipe) return false

                val deltaX = event.rawX - startX
                val deltaY = event.rawY - startY

                // Проверяем минимальную длину свайпа
                val distance = Math.sqrt((deltaX * deltaX + deltaY * deltaY).toDouble())
                val minSwipeLengthPx = (config.minSwipeLength * config.sensitivity.getMultiplier()).toInt()

                if (distance >= minSwipeLengthPx) {
                    // Проверяем угол
                    val angle = Math.toDegrees(Math.atan2(deltaY.toDouble(), deltaX.toDouble()))
                    val gesture = detectGesture(angle, deltaX, deltaY)

                    if (gesture != null) {
                        // Проверка дебаунса
                        val now = System.currentTimeMillis()
                        if (now - lastSwipeTime >= config.debounceMs) {
                            callback?.onGestureDetected(gesture)
                            lastSwipeTime = now
                            isTrackingSwipe = false
                            return true
                        }
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isTrackingSwipe = false
            }
        }
        return false
    }

    /**
     * Определить тип жеста по углу и направлению.
     */
    private fun detectGesture(angle: Double, deltaX: Float, deltaY: Float): GestureType? {
        val angleRange = config.recognitionAngle

        return when {
            // Горизонтальный свайп
            Math.abs(angle) < angleRange || Math.abs(angle - 180) < angleRange || Math.abs(angle + 180) < angleRange -> {
                if (deltaX > 0) GestureType.SWIPE_RIGHT else GestureType.SWIPE_LEFT
            }
            // Вертикальный свайп
            Math.abs(Math.abs(angle) - 90) < angleRange -> {
                if (deltaY < 0) GestureType.SWIPE_UP else GestureType.SWIPE_DOWN
            }
            else -> null
        }
    }

    /**
     * Интерфейс callback'ов.
     */
    interface SwipeCallback {
        fun onGestureDetected(gesture: GestureType)
    }
}
