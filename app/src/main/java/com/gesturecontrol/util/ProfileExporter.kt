package com.gesturecontrol.util

import android.content.Context
import com.gesturecontrol.data.local.entity.GestureActionEntity
import com.gesturecontrol.data.local.entity.MacroEntity
import com.gesturecontrol.data.local.entity.MacroStepEntity
import com.gesturecontrol.data.local.entity.MenuSlotEntity
import com.gesturecontrol.data.local.entity.ProfileEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileWriter

/**
 * Экспорт/импорт профилей в JSON (раздел 8.8 ТЗ).
 */
object ProfileExporter {

    /**
     * Экспортировать профили в JSON.
     */
    suspend fun exportProfiles(
        context: Context,
        profiles: List<ProfileEntity>,
        menuSlots: List<MenuSlotEntity>,
        gestureActions: List<GestureActionEntity>,
        macros: List<MacroEntity>,
        macroSteps: List<MacroStepEntity>,
    ): File {
        return withContext(Dispatchers.IO) {
            val json = JSONObject().apply {
                put("schemaVersion", 1)
                put("exportDate", System.currentTimeMillis())
                put("profiles", profilesToJsonArray(profiles))
                put("menuSlots", menuSlotsToJsonArray(menuSlots))
                put("gestureActions", gestureActionsToJsonArray(gestureActions))
                put("macros", macrosToJsonArray(macros))
                put("macroSteps", macroStepsToJsonArray(macroSteps))
            }

            val file = File(context.cacheDir, "profiles_${System.currentTimeMillis()}.json")
            FileWriter(file).use { writer ->
                writer.write(json.toString())
            }

            file
        }
    }

    /**
     * Импортировать профили из JSON.
     */
    suspend fun importProfiles(context: Context, file: File): Result<List<ProfileEntity>> {
        return withContext(Dispatchers.IO) {
            try {
                val json = file.readText()
                // TODO: [Этап 6] Парсинг JSON и вставка в БД
                // Пока возвращаем пустой список
                Result.success(emptyList())
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun profilesToJsonArray(profiles: List<ProfileEntity>): JSONArray {
        val array = JSONArray()
        profiles.forEach { profile ->
            val obj = JSONObject().apply {
                put("id", profile.id)
                put("name", profile.name)
                put("packageName", profile.packageName)
                put("method", profile.method)
                put("iconRes", profile.iconRes)
                put("isDefault", profile.isDefault)
                put("usageCount", profile.usageCount)
                put("lastUsedAt", profile.lastUsedAt)
            }
            array.put(obj)
        }
        return array
    }

    private fun menuSlotsToJsonArray(slots: List<MenuSlotEntity>): JSONArray {
        val array = JSONArray()
        slots.forEach { slot ->
            val obj = JSONObject().apply {
                put("id", slot.id)
                put("profileId", slot.profileId)
                put("slotIndex", slot.slotIndex)
                put("actionId", slot.actionId)
                put("iconRes", slot.iconRes)
            }
            array.put(obj)
        }
        return array
    }

    private fun gestureActionsToJsonArray(actions: List<GestureActionEntity>): JSONArray {
        val array = JSONArray()
        actions.forEach { action ->
            val obj = JSONObject().apply {
                put("id", action.id)
                put("profileId", action.profileId)
                put("gestureType", action.gestureType)
                put("actionId", action.actionId)
                put("order", action.order)
            }
            array.put(obj)
        }
        return array
    }

    private fun macrosToJsonArray(macros: List<MacroEntity>): JSONArray {
        val array = JSONArray()
        macros.forEach { macro ->
            val obj = JSONObject().apply {
                put("id", macro.id)
                put("profileId", macro.profileId)
                put("name", macro.name)
            }
            array.put(obj)
        }
        return array
    }

    private fun macroStepsToJsonArray(steps: List<MacroStepEntity>): JSONArray {
        val array = JSONArray()
        steps.forEach { step ->
            val obj = JSONObject().apply {
                put("id", step.id)
                put("macroId", step.macroId)
                put("actionId", step.actionId)
                put("delayMs", step.delayMs)
                put("order", step.order)
            }
            array.put(obj)
        }
        return array
    }
}
