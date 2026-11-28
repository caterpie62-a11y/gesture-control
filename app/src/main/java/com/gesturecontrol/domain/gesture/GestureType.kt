package com.gesturecontrol.domain.gesture

/**
 * Тип жеста (раздел 6.2 ТЗ).
 * Поддерживаемые жесты: 4 направления + двойной тап.
 */
enum class GestureType {
    SWIPE_LEFT,
    SWIPE_RIGHT,
    SWIPE_UP,
    SWIPE_DOWN,
    DOUBLE_TAP,
}
