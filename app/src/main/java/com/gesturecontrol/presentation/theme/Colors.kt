package com.gesturecontrol.presentation.theme

import androidx.compose.ui.graphics.Color

/**
 * Цветовая палитра Dark Tech (раздел 3.1 ТЗ).
 * Все токены строго по спецификации.
 */
object Colors {
    // Основные фоны
    val Background = Color(0xFF0A0A0A)
    val Surface = Color(0xFF1A1A1A)
    val SurfaceVariant = Color(0xFF222222)
    val Outline = Color(0xFF2A2A2A)

    // Акценты
    val Primary = Color(0xFFD32F2F)
    val PrimaryContainer = Color(0xFF3A1010)
    val OnPrimary = Color(0xFFFFFFFF)

    // Текст
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9E9E9E)

    // Статус
    val Success = Color(0xFF4CAF50)
    val Error = Color(0xFFFF5252)

    // Прозрачный (для фона кнопки и оверлеев)
    val Transparent = Color(0x00000000)

    // Вспомогательные цвета
    val Ripple = Color(0x40FFFFFF)
    val Overlay = Color(0x80000000)
}
