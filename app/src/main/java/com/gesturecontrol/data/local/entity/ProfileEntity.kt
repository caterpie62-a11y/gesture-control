package com.gesturecontrol.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity для профилей (раздел 13.1 ТЗ).
 */
@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val packageName: String?,
    val method: String,  // MEDIA_SESSION / UI_CLICK / ACCESSIBILITY
    val iconRes: String,
    val isDefault: Boolean,
    val usageCount: Int = 0,
    val lastUsedAt: Long = 0,
)
