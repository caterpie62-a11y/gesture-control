package com.gesturecontrol.domain.action

/**
 * Элемент кругового меню (раздел 5.1 ТЗ).
 * 5 пользовательских кнопок + 1 системная "Профили".
 * Использует ActionRegistry для получения действий.
 */
data class RadialMenuSlot(
    val id: String,
    val actionId: String,
    val order: Int,
    val isSystemButton: Boolean = false,
) {
    /**
     * Полученное действие из ActionRegistry.
     */
    val action: Action? get() = ActionRegistry.getById(actionId)

    /**
     * Отображаемое название.
     */
    val label: String get() = action?.label ?: "Unknown"

    /**
     * Иконка.
     */
    val iconRes: Int get() = action?.iconRes ?: android.R.drawable.ic_menu_mylocation

    /**
     * Угловая позиция в радиальных координатах.
     */
    val angle: Float get() = order * 60f // 60° шаг

    companion object {
        /**
         * Системная кнопка "Профили" (всегда присутствует, не удаляется).
         */
        val Profiles = RadialMenuSlot(
            id = "system_profiles",
            actionId = "switch_profile",
            order = 5,
            isSystemButton = true,
        )
    }
}
