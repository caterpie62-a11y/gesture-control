package com.gesturecontrol.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Entity для слотов кругового меню (раздел 13.1 ТЗ).
 */
@Entity(
    tableName = "menu_slots",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class MenuSlotEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val slotIndex: Int,  // 0-4
    val actionId: String,
    val iconRes: String,
)
