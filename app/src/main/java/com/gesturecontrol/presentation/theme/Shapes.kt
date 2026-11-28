package com.gesturecontrol.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Формы и скругления (раздел 3.3 ТЗ).
 */
object Shapes {
    // Скругление карточек: 16dp
    val Card = RoundedCornerShape(16.dp)

    // Скругление кнопок: 12dp
    val Button = RoundedCornerShape(12.dp)

    // Скругление круговой кнопки (круглая)
    val Circular = RoundedCornerShape(50%)

    // Скругление для Action Picker слотов
    val Slot = RoundedCornerShape(12.dp)

    // Скругление для иконок
    val Icon = RoundedCornerShape(8.dp)
}
