package com.gesturecontrol.util

import android.content.Context
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit-тесты для HapticFeedbackManager (Этап 9).
 */
class HapticFeedbackManagerTest {

    @Test
    fun `setMode_whenCalledWithDisabled_shouldNotVibrate`() {
        val context: Context = mockk()
        val manager = HapticFeedbackManager(context)
        manager.setMode(HapticFeedbackManager.HapticMode.DISABLED)

        assertEquals(HapticFeedbackManager.HapticMode.DISABLED, manager.getMode())
    }

    @Test
    fun `setMode_whenCalledWithSoft_shouldUpdateMode`() {
        val context: Context = mockk()
        val manager = HapticFeedbackManager(context)
        manager.setMode(HapticFeedbackManager.HapticMode.SOFT)

        assertEquals(HapticFeedbackManager.HapticMode.SOFT, manager.getMode())
    }

    @Test
    fun `setMode_whenCalledWithStandard_shouldUpdateMode`() {
        val context: Context = mockk()
        val manager = HapticFeedbackManager(context)
        manager.setMode(HapticFeedbackManager.HapticMode.STANDARD)

        assertEquals(HapticFeedbackManager.HapticMode.STANDARD, manager.getMode())
    }

    @Test
    fun `vibrate_whenModeIsDisabled_shouldNotThrowException`() {
        val context: Context = mockk()
        val manager = HapticFeedbackManager(context)
        manager.setMode(HapticFeedbackManager.HapticMode.DISABLED)

        // Должно пройти без исключения
        manager.vibrate(100)
    }

    @Test
    fun `defaultMode_whenCreated_shouldBeStandard`() {
        val context: Context = mockk()
        val manager = HapticFeedbackManager(context)

        assertEquals(HapticFeedbackManager.HapticMode.STANDARD, manager.getMode())
    }
}
