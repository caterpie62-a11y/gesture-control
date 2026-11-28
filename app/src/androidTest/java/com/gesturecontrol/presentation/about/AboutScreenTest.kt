package com.gesturecontrol.presentation.about

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

/**
 * UI-тесты для AboutScreen (Этап 9).
 */
class AboutScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun aboutScreen_shouldDisplayAboutTitle() {
        composeTestRule.setContent {
            AboutScreen(
                onBack = {},
            )
        }

        composeTestRule.onNodeWithText("About").assertExists()
    }

    @Test
    fun aboutScreen_shouldDisplayVersion() {
        composeTestRule.setContent {
            AboutScreen(
                onBack = {},
            )
        }

        composeTestRule.onNodeWithText("Version 1.0.0").assertExists()
    }

    @Test
    fun aboutScreen_shouldDisplayProBadge() {
        composeTestRule.setContent {
            AboutScreen(
                onBack = {},
            )
        }

        composeTestRule.onNodeWithText("PRO").assertExists()
    }

    @Test
    fun aboutScreen_shouldDisplayGithubButton() {
        composeTestRule.setContent {
            AboutScreen(
                onBack = {},
            )
        }

        composeTestRule.onNodeWithText("GitHub").assertExists()
    }

    @Test
    fun aboutScreen_shouldDisplaySupportButton() {
        composeTestRule.setContent {
            AboutScreen(
                onBack = {},
            )
        }

        composeTestRule.onNodeWithText("Support").assertExists()
    }
}
