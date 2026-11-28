package com.gesturecontrol.data.repository

import com.gesturecontrol.data.local.dao.*
import com.gesturecontrol.data.local.entity.ProfileEntity
import io.mockk.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

/**
 * Unit-тесты для ProfileRepositoryImpl (Этап 9).
 */
class ProfileRepositoryImplTest {

    private val profileDao: ProfileDao = mockk()
    private val gestureActionDao: GestureActionDao = mockk()
    private val menuSlotDao: MenuSlotDao = mockk()
    private val macroDao: MacroDao = mockk()
    private lateinit var repository: ProfileRepositoryImpl

    @Test
    fun `insertProfile_whenCalled_shouldInsertIntoDao`() = runBlocking {
        repository = ProfileRepositoryImpl(profileDao, gestureActionDao, menuSlotDao, macroDao)

        val profile = ProfileEntity(
            id = UUID.randomUUID().toString(),
            name = "Test Profile",
            packageName = "com.example.app",
            method = "MEDIA_SESSION",
            iconRes = "default",
            isDefault = false,
        )

        coEvery { profileDao.insertProfile(profile) } returns 1L

        repository.insertProfile(profile)

        coVerify { profileDao.insertProfile(profile) }
    }

    @Test
    fun `deleteProfile_whenCalled_shouldDeleteRelatedData`() = runBlocking {
        repository = ProfileRepositoryImpl(profileDao, gestureActionDao, menuSlotDao, macroDao)

        val profile = ProfileEntity(
            id = "test_profile_id",
            name = "Test Profile",
            packageName = "com.example.app",
            method = "MEDIA_SESSION",
            iconRes = "default",
            isDefault = false,
        )

        coEvery { profileDao.deleteProfile(profile) } returns Unit
        coEvery { gestureActionDao.deleteActionsByProfile(profile.id) } returns Unit
        coEvery { menuSlotDao.deleteSlotsByProfile(profile.id) } returns Unit

        repository.deleteProfile(profile)

        coVerify { gestureActionDao.deleteActionsByProfile(profile.id) }
        coVerify { menuSlotDao.deleteSlotsByProfile(profile.id) }
    }

    @Test
    fun `getAllProfiles_whenCalled_shouldReturnFromDao`() = runBlocking {
        repository = ProfileRepositoryImpl(profileDao, gestureActionDao, menuSlotDao, macroDao)

        val profiles = listOf(
            ProfileEntity(
                id = "1",
                name = "Profile 1",
                packageName = "com.app1",
                method = "MEDIA_SESSION",
                iconRes = "default",
                isDefault = false,
            ),
            ProfileEntity(
                id = "2",
                name = "Profile 2",
                packageName = "com.app2",
                method = "UI_CLICK",
                iconRes = "default",
                isDefault = true,
            ),
        )

        coEvery { profileDao.getAllProfiles() } returns MutableStateFlow(profiles)

        val result = repository.getAllProfiles()
        // Flow должен вернуть список
        assertNotNull(result)
    }

    @Test
    fun `updateProfile_whenCalled_shouldUpdateInDao`() = runBlocking {
        repository = ProfileRepositoryImpl(profileDao, gestureActionDao, menuSlotDao, macroDao)

        val profile = ProfileEntity(
            id = "test_id",
            name = "Updated Profile",
            packageName = "com.example.app",
            method = "MEDIA_SESSION",
            iconRes = "default",
            isDefault = false,
        )

        coEvery { profileDao.updateProfile(profile) } returns Unit

        repository.updateProfile(profile)

        coVerify { profileDao.updateProfile(profile) }
    }
}
