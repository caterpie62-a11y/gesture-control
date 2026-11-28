package com.gesturecontrol.domain.repository

import com.gesturecontrol.data.local.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository для работы с профилями (Clean Architecture).
 */
interface ProfileRepository {

    fun getAllProfiles(): Flow<List<ProfileEntity>>

    suspend fun getProfileById(id: String): ProfileEntity?

    suspend fun getDefaultProfile(): ProfileEntity?

    suspend fun getProfileByPackageName(packageName: String): ProfileEntity?

    suspend fun insertProfile(profile: ProfileEntity): Long

    suspend fun updateProfile(profile: ProfileEntity)

    suspend fun deleteProfile(profile: ProfileEntity)

    suspend fun switchToDefault()

    suspend fun incrementUsageCount(id: String)

    suspend fun updateLastUsedAt(id: String, timestamp: Long)
}
