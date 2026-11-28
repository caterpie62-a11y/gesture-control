package com.gesturecontrol.domain.model

/**
 * Модель элемента кругового меню (раздел 5.1 ТЗ).
 * 5 пользовательских кнопок + 1 системная "Профили".
 */
data class RadialMenuItem(
    val id: String,
    val label: String,
    val iconRes: Int,
    val actionId: String,
    val order: Int,
    val isSystemButton: Boolean = false,
) {
    /**
     * Угловая позиция в радиальных координатах.
     */
    val angle: Float get() = order * 60f // 60° шаг

    companion object {
        /**
         * Системная кнопка "Профили" (всегда присутствует, не удаляется).
         */
        val Profiles = RadialMenuItem(
            id = "system_profiles",
            label = "Profiles",
            iconRes = android.R.drawable.ic_menu_mylocation,
            actionId = "action_profiles",
            order = 5,
            isSystemButton = true,
        )
    }
}

/**
 * Конфигурация кругового меню.
 */
data class RadialMenuConfig(
    /** Радиус меню: min(screenWidth, screenHeight) * 0.18 */
    val radius: Float = 100f,
    /** Автозакрытие через N секунд */
    val autoCloseMs: Long = 5000,
    /** Демпфирование пружины */
    val dampingRatio: Float = 0.6f,
    /** Жёсткость пружины */
    val stiffness: Float = 400f,
    /** Задержка между кнопками при раскрытии (мс) */
    val staggerDelayMs: Long = 30,
) {
    companion object {
        val Default = RadialMenuConfig()
    }
}
