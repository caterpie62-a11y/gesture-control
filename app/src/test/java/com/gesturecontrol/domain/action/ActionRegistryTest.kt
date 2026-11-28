package com.gesturecontrol.domain.action

import org.junit.Assert.*
import org.junit.Test

/**
 * Unit-тесты для ActionRegistry (Этап 9).
 */
class ActionRegistryTest {

    @Test
    fun `getAllActionsByCategory_whenGivenSystemCategory_shouldReturnSystemActions`() {
        val actions = ActionRegistry.getActionsByCategory(ActionCategory.SYSTEM)
        assertTrue(actions.isNotEmpty())
        actions.forEach {
            assertEquals(ActionCategory.SYSTEM, it.category)
        }
    }

    @Test
    fun `getById_whenGivenValidActionId_shouldReturnAction`() {
        val action = ActionRegistry.getById("nav_back")
        assertNotNull(action)
        assertEquals(ActionCategory.NAVIGATION, action?.category)
    }

    @Test
    fun `getById_whenGivenInvalidActionId_shouldReturnNull`() {
        val action = ActionRegistry.getById("nonexistent_action")
        assertNull(action)
    }

    @Test
    fun `createLaunchAppAction_whenGivenPackageName_shouldReturnLaunchAppAction`() {
        val action = ActionRegistry.createLaunchAppAction(
            packageName = "com.example.app",
            appName = "Example App",
            iconRes = android.R.drawable.ic_menu_mylocation,
        )
        assertEquals("launch_com.example.app", action.id)
        assertEquals("com.example.app", action.packageName)
        assertEquals(ActionCategory.LAUNCH_APP, action.category)
    }

    @Test
    fun `allActions_whenCalled_shouldReturnNonEmptyList`() {
        val actions = ActionRegistry.getActionsByCategory(ActionCategory.SYSTEM) +
            ActionRegistry.getActionsByCategory(ActionCategory.MEDIA) +
            ActionRegistry.getActionsByCategory(ActionCategory.NAVIGATION)

        assertTrue(actions.size >= 15)
    }
}
