package com.gesturecontrol.domain.gesture

/**
 * Настройки жестов (раздел 6.3 ТЗ).
 */
data class GestureConfig(
    val sensitivity: Sensitivity = Sensitivity.MEDIUM,
    val minSwipeLength: Int = 100,      // dp (минимальная длина свайпа)
    val recognitionAngle: Int = 45,     // градусы (допустимое отклонение)
    val debounceMs: Int = 100,          // минимальный интервал между срабатываниями
    val blindGestureHintsEnabled: Boolean = true,
) {
    enum class Sensitivity {
        LOW,
        MEDIUM,
        HIGH;

        fun getMultiplier(): Float {
            return when (this) {
                LOW -> 0.7f
                MEDIUM -> 1.0f
                HIGH -> 1.3f
            }
        }
    }

    companion object {
        val Default = GestureConfig()
    }
}
