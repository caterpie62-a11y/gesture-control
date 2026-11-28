package com.gesturecontrol.presentation.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Типографика (раздел 3.2 ТЗ).
 * Шрифт: системный sans-serif (Roboto / Inter).
 */
object Typography {
    // Заголовки экранов: 28sp, Bold
    val ScreenTitle = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
    )

    // Заголовки секций: 18sp, Medium
    val SectionTitle = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
    )

    // Основной текст: 16sp, Regular
    val BodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
    )

    // Вторичный текст: 14sp, Regular
    val BodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
    )

    // Подписи: 12sp, Regular
    val Caption = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
    )
}
