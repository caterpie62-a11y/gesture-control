package com.gesturecontrol.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.gesturecontrol.data.local.dao.GestureActionDao
import com.gesturecontrol.data.local.dao.MacroDao
import com.gesturecontrol.data.local.dao.MenuSlotDao
import com.gesturecontrol.data.local.dao.ProfileDao
import com.gesturecontrol.data.local.entity.GestureActionEntity
import com.gesturecontrol.data.local.entity.MacroEntity
import com.gesturecontrol.data.local.entity.MacroStepEntity
import com.gesturecontrol.data.local.entity.MenuSlotEntity
import com.gesturecontrol.data.local.entity.ProfileEntity

/**
 * Room Database (раздел 13.1 ТЗ).
 * Версия 1 — schemaVersion по умолчанию.
 */
@Database(
    entities = [
        ProfileEntity::class,
        GestureActionEntity::class,
        MenuSlotEntity::class,
        MacroEntity::class,
        MacroStepEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class GestureControlDatabase : RoomDatabase() {

    abstract fun profileDao(): ProfileDao
    abstract fun gestureActionDao(): GestureActionDao
    abstract fun macroDao(): MacroDao
    abstract fun menuSlotDao(): MenuSlotDao

    companion object {
        const val DATABASE_NAME = "gesture_control_db"
        private var INSTANCE: GestureControlDatabase? = null

        fun getInstance(context: Context): GestureControlDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    GestureControlDatabase::class.java,
                    DATABASE_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
