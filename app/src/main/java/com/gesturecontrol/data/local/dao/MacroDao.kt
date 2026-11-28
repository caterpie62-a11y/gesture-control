package com.gesturecontrol.data.local.dao

import androidx.room.*
import com.gesturecontrol.data.local.entity.MacroEntity
import com.gesturecontrol.data.local.entity.MacroStepEntity
import com.gesturecontrol.data.local.entity.MenuSlotEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO для работы с макросами (раздел 13.1 ТЗ).
 */
@Dao
interface MacroDao {

    @Query("SELECT * FROM macros WHERE profileId = :profileId ORDER BY name ASC")
    fun getMacrosByProfile(profileId: String): Flow<List<MacroEntity>>

    @Query("SELECT * FROM macros WHERE id = :id")
    suspend fun getMacroById(id: String): MacroEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMacro(macro: MacroEntity): Long

    @Update
    suspend fun updateMacro(macro: MacroEntity)

    @Delete
    suspend fun deleteMacro(macro: MacroEntity)

    @Query("SELECT * FROM macro_steps WHERE macroId = :macroId ORDER BY order ASC")
    suspend fun getStepsByMacro(macroId: String): List<MacroStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStep(step: MacroStepEntity): Long

    @Update
    suspend fun updateStep(step: MacroStepEntity)

    @Delete
    suspend fun deleteStep(step: MacroStepEntity)

    @Query("DELETE FROM macro_steps WHERE macroId = :macroId")
    suspend fun deleteStepsByMacro(macroId: String)
}

/**
 * DAO для работы с слотами меню (раздел 13.1 ТЗ).
 */
@Dao
interface MenuSlotDao {

    @Query("SELECT * FROM menu_slots WHERE profileId = :profileId ORDER BY slotIndex ASC")
    fun getMenuSlotsByProfile(profileId: String): Flow<List<MenuSlotEntity>>

    @Query("SELECT * FROM menu_slots WHERE id = :id")
    suspend fun getMenuSlotById(id: String): MenuSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlot(slot: MenuSlotEntity): Long

    @Update
    suspend fun updateSlot(slot: MenuSlotEntity)

    @Delete
    suspend fun deleteSlot(slot: MenuSlotEntity)

    @Query("DELETE FROM menu_slots WHERE profileId = :profileId")
    suspend fun deleteSlotsByProfile(profileId: String)
}
