package com.gesturecontrol.presentation.settings

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

/**
 * UI-тесты для SettingsScreen (Этап 9).
 */
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun settingsScreen_shouldDisplaySettingsTitle() {
        composeTestRule.setContent {
            SettingsScreen(
                onBack = {},
                onExportProfiles = {},
                onImportProfiles = {},
                onAbout = {},
            )
        }

        composeTestRule.onNodeWithText("Settings").assertExists()
    }

    @Test
    fun settingsScreen_shouldDisplayFloatingButtonSection() {
        composeTestRule.setContent {
            SettingsScreen(
                onBack = {},
                onExportProfiles = {},
                onImportProfiles = {},
                onAbout = {},
            )
        }

        composeTestRule.onNodeWithText("Floating Button").assertExists()
    }

    @Test
    fun settingsScreen_shouldDisplayGesturesSection() {
        composeTestRule.setContent {
            SettingsScreen(
                onBack = {},
                onExportProfiles = {},
                onImportProfiles = {},
                onAbout = {},
            )
        }

        composeTestRule.onNodeWithText("Gestures").assertExists()
    }

    @Test
    fun settingsScreen_shouldDisplayHapticFeedbackSection() {
        composeTestRule.setContent {
            SettingsScreen(
                onBack = {},
                onExportProfiles = {},
                onImportProfiles = {},
                onAbout = {},
            )
        }

        composeTestRule.onNodeWithText("Haptic Feedback").assertExists()
    }

    @Test
    fun settingsScreen_shouldDisplayProximitySensorSection() {
        composeTestRule.setContent {
            SettingsScreen(
                onBack = {},
                onExportProfiles = {},
                onImportProfiles = {},
                onAbout = {},
            )
        }

        composeTestRule.onNodeWithText("Proximity Sensor").assertExists()
    }

    @Test
    fun settingsScreen_shouldDisplayLanguageSection() {
        composeTestRule.setContent {
            SettingsScreen(
                onBack = {},
                onExportProfiles = {},
                onImportProfiles = {},
                onAbout = {},
            )
        }

        composeTestRule.onNodeWithText("Language").assertExists()
    }

    @Test
    fun settingsScreen_shouldDisplayProfilesSection() {
        composeTestRule.setContent {
            SettingsScreen(
                onBack = {},
                onExportProfiles = {},
                onImportProfiles = {},
                onAbout = {},
            )
        }

        composeTestRule.onNodeWithText("Profiles").assertExists()
    }
}
