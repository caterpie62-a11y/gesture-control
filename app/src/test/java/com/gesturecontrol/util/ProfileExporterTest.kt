package com.gesturecontrol.util

import android.content.Context
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/**
 * Unit-тесты для ProfileExporter (Этап 9).
 */
class ProfileExporterTest {

    @Test
    fun `exportProfile_whenCalled_shouldCreateJsonFile`() = runBlocking {
        val context: Context = mockk()
        val profiles = listOf(
            com.gesturecontrol.data.local.entity.ProfileEntity(
                id = "test_id",
                name = "Test Profile",
                packageName = "com.example.app",
                method = "MEDIA_SESSION",
                iconRes = "default",
                isDefault = false,
            ),
        )

        val result = ProfileExporter.exportProfiles(
            context = context,
            profiles = profiles,
            menuSlots = emptyList(),
            gestureActions = emptyList(),
            macros = emptyList(),
            macroSteps = emptyList(),
        )

        assertNotNull(result)
    }

    @Test
    fun `importProfile_whenCalled_withInvalidJson_shouldReturnFailure`() = runBlocking {
        val context: Context = mockk()
        val tempFile = File.createTempFile("test", ".json")
        tempFile.writeText("invalid json content")

        val result = ProfileExporter.importProfiles(context, tempFile)
        assertTrue(result.isFailure)
    }

    @Test
    fun `exportProfile_withEmptyList_shouldCreateEmptyJsonFile`() = runBlocking {
        val context: Context = mockk()
        val result = ProfileExporter.exportProfiles(
            context = context,
            profiles = emptyList(),
            menuSlots = emptyList(),
            gestureActions = emptyList(),
            macros = emptyList(),
            macroSteps = emptyList(),
        )

        assertNotNull(result)
        assertTrue(result.exists())
    }

    @Test
    fun `exportProfile_whenCalled_shouldGenerateUniqueFilename`() = runBlocking {
        val context: Context = mockk()
        val result1 = ProfileExporter.exportProfiles(
            context = context,
            profiles = emptyList(),
            menuSlots = emptyList(),
            gestureActions = emptyList(),
            macros = emptyList(),
            macroSteps = emptyList(),
        )
        val result2 = ProfileExporter.exportProfiles(
            context = context,
            profiles = emptyList(),
            menuSlots = emptyList(),
            gestureActions = emptyList(),
            macros = emptyList(),
            macroSteps = emptyList(),
        )

        // Файлы должны иметь разные имена (из-за timestamp)
        assertNotEquals(result1.name, result2.name)
    }
}
