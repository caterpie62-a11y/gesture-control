package com.gesturecontrol.domain.action

/**
 * DTO для передачи данных из RadialMenu в ActionExecutor.
 */
data class RadialMenuAction(
    val id: String,
    val label: String,
    val actionId: String,
    val order: Int,
    val isSystemButton: Boolean = false,
)
