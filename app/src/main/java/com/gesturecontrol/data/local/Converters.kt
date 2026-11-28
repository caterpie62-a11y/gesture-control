package com.gesturecontrol.data.local

import androidx.room.TypeConverter

/**
 * Конвертеры типов для Room (раздел 13.1 ТЗ).
 * Сериализация List<MacroStep> через JSON.
 */
class Converters {

    @TypeConverter
    fun fromString(value: String?): List<String> {
        return if (value.isNullOrEmpty()) emptyList() else value.split(",")
    }

    @TypeConverter
    fun toString(list: List<String>): String {
        return list.joinToString(",")
    }

    @TypeConverter
    fun fromLongList(value: String?): List<Long> {
        return if (value.isNullOrEmpty()) emptyList() else value.split(",").map { it.toLong() }
    }

    @TypeConverter
    fun toLongList(list: List<Long>): String {
        return list.joinToString(",")
    }
}
