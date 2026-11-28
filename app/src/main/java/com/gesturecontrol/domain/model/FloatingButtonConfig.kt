package com.gesturecontrol.domain.model

/**
 * Конфигурация плавающей кнопки (раздел 4.3 ТЗ).
 * Все параметры сохраняются в DataStore.
 */
data class FloatingButtonConfig(
    val size: Int = 56,           // dp (по умолчанию 56dp)
    val icon: ButtonIcon = ButtonIcon.FINGER,
    val borderColor: Int = 0xFFD32F2F.toInt(),  // ARGB
    val backgroundAlpha: Int = 204,  // 0-255 (80% по умолчанию)
    val edgeBehavior: EdgeBehavior = EdgeBehavior.MAGNETIC,
) {
    // Размер в пикселях (вычисляется динамически)
    val sizePx: Int get() = (size * ResourcesProvider.displayDensity + 0.5f).toInt()

    enum class ButtonIcon(val resName: String) {
        FINGER("finger"),
        HAND("hand"),
        LIGHTNING("lightning"),
        GEAR("gear"),
        CUSTOM("custom"),
    }

    enum class EdgeBehavior {
        /** Магнитное прилипание с утапливанием */
        MAGNETIC,

        /** Динамическое направление открытия меню */
        DYNAMIC_MENU,

        /** Автоматический отступ */
        AUTO_MARGIN,
    }

    companion object {
        val Default = FloatingButtonConfig()
    }
}
