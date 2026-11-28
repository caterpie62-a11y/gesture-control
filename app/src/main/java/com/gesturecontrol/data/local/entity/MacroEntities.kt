package com.gesturecontrol.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Entity для макросов (раздел 13.1 ТЗ).
 */
@Entity(
    tableName = "macros",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class MacroEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val name: String,
)

/**
 * Entity для шагов макроса (раздел 13.1 ТЗ).
 */
@Entity(
    tableName = "macro_steps",
    foreignKeys = [
        ForeignKey(
            entity = MacroEntity::class,
            parentColumns = ["id"],
            childColumns = ["macroId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class MacroStepEntity(
    @PrimaryKey val id: String,
    val macroId: String,
    val actionId: String,
    val delayMs: Int,
    val order: Int,
)
