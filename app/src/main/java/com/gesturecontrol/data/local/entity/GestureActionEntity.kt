package com.gesturecontrol.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Entity для действий жестов (раздел 13.1 ТЗ).
 */
@Entity(
    tableName = "gesture_actions",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class GestureActionEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val gestureType: String,  // SWIPE_UP / SWIPE_DOWN / SWIPE_LEFT / SWIPE_RIGHT / DOUBLE_TAP
    val actionId: String,
    val order: Int,
)
