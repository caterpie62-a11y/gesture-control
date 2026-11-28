package com.gesturecontrol.data.local.dao

import androidx.room.*
import com.gesturecontrol.data.local.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с профилями (раздел 13.1 ТЗ).
 */
@Dao
interface ProfileDao {

    @Query("SELECT * FROM profiles ORDER BY isDefault DESC, name ASC")
    fun getAllProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun getProfileById(id: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: ProfileEntity)

    @Delete
    suspend fun deleteProfile(profile: ProfileEntity)

    @Query("UPDATE profiles SET usageCount = usageCount + 1 WHERE id = :id")
    suspend fun incrementUsageCount(id: String)

    @Query("UPDATE profiles SET lastUsedAt = :timestamp WHERE id = :id")
    suspend fun updateLastUsedAt(id: String, timestamp: Long)

    @Query("SELECT * FROM profiles WHERE packageName = :packageName LIMIT 1")
    suspend fun getProfileByPackageName(packageName: String): ProfileEntity?
}
