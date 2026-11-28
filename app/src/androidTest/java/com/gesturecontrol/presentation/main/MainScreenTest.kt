package com.gesturecontrol.presentation.main

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

/**
 * UI-тесты для MainScreen (Этап 9).
 */
class MainScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mainScreen_shouldDisplayTitle() {
        composeTestRule.setContent {
            // TODO: [Этап 9] Тестирование с моком ViewModel
        }

        composeTestRule.onNodeWithText("Gesture Control").assertExists()
    }

    @Test
    fun mainScreen_shouldDisplayStartServiceButton() {
        composeTestRule.setContent {
            // TODO: [Этап 9] Тестирование с моком ViewModel
        }

        composeTestRule.onNodeWithText("START SERVICE").assertExists()
    }

    @Test
    fun mainScreen_shouldDisplayProfilesTitle() {
        composeTestRule.setContent {
            // TODO: [Этап 9] Тестирование с моком ViewModel
        }

        composeTestRule.onNodeWithText("Profiles").assertExists()
    }
}
