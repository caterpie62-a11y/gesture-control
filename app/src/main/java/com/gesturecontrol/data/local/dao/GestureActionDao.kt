package com.gesturecontrol.data.local.dao

import androidx.room.*
import com.gesturecontrol.data.local.entity.GestureActionEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с действиями жестов (раздел 13.1 ТЗ).
 */
@Dao
interface GestureActionDao {

    @Query("SELECT * FROM gesture_actions WHERE profileId = :profileId ORDER BY order ASC")
    fun getActionsByProfile(profileId: String): Flow<List<GestureActionEntity>>

    @Query("SELECT * FROM gesture_actions WHERE id = :id")
    suspend fun getActionById(id: String): GestureActionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAction(action: GestureActionEntity): Long

    @Update
    suspend fun updateAction(action: GestureActionEntity)

    @Delete
    suspend fun deleteAction(action: GestureActionEntity)

    @Query("DELETE FROM gesture_actions WHERE profileId = :profileId")
    suspend fun deleteActionsByProfile(profileId: String)
}
