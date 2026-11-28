package com.gesturecontrol.data.repository

import com.gesturecontrol.data.local.dao.GestureActionDao
import com.gesturecontrol.data.local.dao.MacroDao
import com.gesturecontrol.data.local.dao.MenuSlotDao
import com.gesturecontrol.data.local.dao.ProfileDao
import com.gesturecontrol.data.local.entity.ProfileEntity
import com.gesturecontrol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Реализация ProfileRepository (Clean Architecture).
 */
@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val profileDao: ProfileDao,
    private val gestureActionDao: GestureActionDao,
    private val menuSlotDao: MenuSlotDao,
    private val macroDao: MacroDao,
) : ProfileRepository {

    override fun getAllProfiles(): Flow<List<ProfileEntity>> {
        return profileDao.getAllProfiles()
    }

    override suspend fun getProfileById(id: String): ProfileEntity? {
        return profileDao.getProfileById(id)
    }

    override suspend fun getDefaultProfile(): ProfileEntity? {
        return profileDao.getDefaultProfile()
    }

    override suspend fun getProfileByPackageName(packageName: String): ProfileEntity? {
        return profileDao.getProfileByPackageName(packageName)
    }

    override suspend fun insertProfile(profile: ProfileEntity): Long {
        return profileDao.insertProfile(profile)
    }

    override suspend fun updateProfile(profile: ProfileEntity) {
        profileDao.updateProfile(profile)
    }

    override suspend fun deleteProfile(profile: ProfileEntity) {
        profileDao.deleteProfile(profile)
        gestureActionDao.deleteActionsByProfile(profile.id)
        menuSlotDao.deleteSlotsByProfile(profile.id)
        // TODO: delete macros
    }

    override suspend fun switchToDefault() {
        val defaultProfile = profileDao.getDefaultProfile()
        defaultProfile?.let {
            // Деактивируем все профили
            // TODO: добавить поле isActive в ProfileEntity
        }
    }

    override suspend fun incrementUsageCount(id: String) {
        profileDao.incrementUsageCount(id)
    }

    override suspend fun updateLastUsedAt(id: String, timestamp: Long) {
        profileDao.updateLastUsedAt(id, timestamp)
    }
}
