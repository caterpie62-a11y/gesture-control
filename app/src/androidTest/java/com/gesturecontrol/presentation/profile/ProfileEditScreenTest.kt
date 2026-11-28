package com.gesturecontrol.presentation.profile

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

/**
 * UI-тесты для ProfileEditScreen (Этап 9).
 */
class ProfileEditScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun profileEditScreen_shouldDisplayProfileNameField() {
        composeTestRule.setContent {
            ProfileEditScreen(
                profile = null,
                onBack = {},
                onSave = {},
                onDelete = {},
            )
        }

        composeTestRule.onNodeWithText("Profile Name").assertExists()
    }

    @Test
    fun profileEditScreen_shouldDisplayControlMethodOptions() {
        composeTestRule.setContent {
            ProfileEditScreen(
                profile = null,
                onBack = {},
                onSave = {},
                onDelete = {},
            )
        }

        composeTestRule.onNodeWithText("Control Method").assertExists()
    }

    @Test
    fun profileEditScreen_shouldDisplaySaveButton() {
        composeTestRule.setContent {
            ProfileEditScreen(
                profile = null,
                onBack = {},
                onSave = {},
                onDelete = {},
            )
        }

        composeTestRule.onNodeWithText("Save").assertExists()
    }

    @Test
    fun profileEditScreen_shouldDisplayDeleteButtonWhenProfileExists() {
        val profile = com.gesturecontrol.data.local.entity.ProfileEntity(
            id = "test_id",
            name = "Test Profile",
            packageName = "com.example.app",
            method = "MEDIA_SESSION",
            iconRes = "default",
            isDefault = false,
        )

        composeTestRule.setContent {
            ProfileEditScreen(
                profile = profile,
                onBack = {},
                onSave = {},
                onDelete = {},
            )
        }

        composeTestRule.onNodeWithText("Delete").assertExists()
    }
}
