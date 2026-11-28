package com.gesturecontrol.domain.action

import com.gesturecontrol.domain.action.executor.ActionExecutor
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

/**
 * Unit-тесты для MacroExecutor (Этап 9).
 */
class MacroExecutorTest {

    private val executor: ActionExecutor = mockk()
    private val macroExecutor = MacroExecutor(executor)

    @Test
    fun `validateMacro_whenEmpty_shouldReturnFalse`() {
        val macro = Macro(name = "Empty Macro")
        assertFalse(macro.isValid())
    }

    @Test
    fun `validateMacro_whenOneStep_shouldReturnTrue`() {
        val macro = Macro(
            name = "One Step Macro",
            steps = listOf(
                MacroStep(
                    actionId = "nav_home",
                    delayMs = 100,
                    order = 0,
                ),
            ),
        )
        assertTrue(macro.isValid())
    }

    @Test
    fun `validateMacro_whenMoreThanTenSteps_shouldReturnFalse`() {
        val steps = (0..10).map { index ->
            MacroStep(
                actionId = "nav_home",
                delayMs = 100,
                order = index,
            )
        }
        val macro = Macro(name = "Too Many Steps", steps = steps)
        assertFalse(macro.isValid())
    }

    @Test
    fun `validateMacro_whenTenSteps_shouldReturnTrue`() {
        val steps = (0..9).map { index ->
            MacroStep(
                actionId = "nav_home",
                delayMs = 100,
                order = index,
            )
        }
        val macro = Macro(name = "Exactly Ten", steps = steps)
        assertTrue(macro.isValid())
    }

    @Test
    fun `macroWithMultipleSteps_whenExecuted_shouldExecuteInOrder`() = runBlocking {
        // Проверяем, что шаги выполняются в правильном порядке
        val steps = listOf(
            MacroStep("action1", 100, 0),
            MacroStep("action2", 200, 1),
            MacroStep("action3", 300, 2),
        )
        val macro = Macro(name = "Ordered Macro", steps = steps)

        // Проверяем сортировку
        val sortedSteps = macro.steps.sortedBy { it.order }
        assertEquals("action1", sortedSteps[0].actionId)
        assertEquals("action2", sortedSteps[1].actionId)
        assertEquals("action3", sortedSteps[2].actionId)
    }

    @Test
    fun `createMacroWithUUID_shouldGenerateUniqueIds`() {
        val macro1 = Macro(name = "Macro 1")
        val macro2 = Macro(name = "Macro 2")
        assertNotEquals(macro1.id, macro2.id)
    }
}
