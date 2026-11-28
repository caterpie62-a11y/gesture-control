package com.gesturecontrol.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.gesturecontrol.domain.action.executor.ActionExecutor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DataStore для хранения настроек (раздел 13.2 ТЗ).
 * Ключи: floating_button_config, gesture_config, haptic_config,
 * proximity_enabled, blacklist, selected_language, active_profile_id, license_state
 */
@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val dataStore: DataStore<androidx.datastore.preferences.core.Preferences> =
        context.dataStore

    // ---- Floating Button Config ----
    private val BUTTON_SIZE = intPreferencesKey("floating_button_size")
    private val BUTTON_ICON = stringPreferencesKey("floating_button_icon")
    private val BUTTON_BORDER_COLOR = intPreferencesKey("floating_button_border_color")
    private val BUTTON_ALPHA = intPreferencesKey("floating_button_alpha")
    private val BUTTON_EDGE_BEHAVIOR = stringPreferencesKey("floating_button_edge_behavior")

    suspend fun saveButtonSize(size: Int) {
        dataStore.edit { prefs -> prefs[BUTTON_SIZE] = size }
    }

    fun getButtonSize(): Flow<Int> = dataStore.data.map { prefs ->
        prefs[BUTTON_SIZE] ?: 56
    }

    suspend fun saveButtonIcon(icon: String) {
        dataStore.edit { prefs -> prefs[BUTTON_ICON] = icon }
    }

    fun getButtonIcon(): Flow<String> = dataStore.data.map { prefs ->
        prefs[BUTTON_ICON] ?: "finger"
    }

    suspend fun saveButtonBorderColor(color: Int) {
        dataStore.edit { prefs -> prefs[BUTTON_BORDER_COLOR] = color }
    }

    fun getButtonBorderColor(): Flow<Int> = dataStore.data.map { prefs ->
        prefs[BUTTON_BORDER_COLOR] ?: 0xFFD32F2F.toInt()
    }

    suspend fun saveButtonAlpha(alpha: Int) {
        dataStore.edit { prefs -> prefs[BUTTON_ALPHA] = alpha }
    }

    fun getButtonAlpha(): Flow<Int> = dataStore.data.map { prefs ->
        prefs[BUTTON_ALPHA] ?: 204
    }

    suspend fun saveButtonEdgeBehavior(behavior: String) {
        dataStore.edit { prefs -> prefs[BUTTON_EDGE_BEHAVIOR] = behavior }
    }

    fun getButtonEdgeBehavior(): Flow<String> = dataStore.data.map { prefs ->
        prefs[BUTTON_EDGE_BEHAVIOR] ?: "magnetic"
    }

    // ---- Gesture Config ----
    private val GESTURE_SENSITIVITY = stringPreferencesKey("gesture_sensitivity")
    private val GESTURE_MIN_LENGTH = intPreferencesKey("gesture_min_length")
    private val GESTURE_ANGLE = intPreferencesKey("gesture_angle")
    private val GESTURE_DEBOUNCE = intPreferencesKey("gesture_debounce")

    suspend fun saveGestureSensitivity(sensitivity: String) {
        dataStore.edit { prefs -> prefs[GESTURE_SENSITIVITY] = sensitivity }
    }

    fun getGestureSensitivity(): Flow<String> = dataStore.data.map { prefs ->
        prefs[GESTURE_SENSITIVITY] ?: "medium"
    }

    suspend fun saveGestureMinLength(length: Int) {
        dataStore.edit { prefs -> prefs[GESTURE_MIN_LENGTH] = length }
    }

    fun getGestureMinLength(): Flow<Int> = dataStore.data.map { prefs ->
        prefs[GESTURE_MIN_LENGTH] ?: 50
    }

    suspend fun saveGestureAngle(angle: Int) {
        dataStore.edit { prefs -> prefs[GESTURE_ANGLE] = angle }
    }

    fun getGestureAngle(): Flow<Int> = dataStore.data.map { prefs ->
        prefs[GESTURE_ANGLE] ?: 45
    }

    suspend fun saveGestureDebounce(debounce: Int) {
        dataStore.edit { prefs -> prefs[GESTURE_DEBOUNCE] = debounce }
    }

    fun getGestureDebounce(): Flow<Int> = dataStore.data.map { prefs ->
        prefs[GESTURE_DEBOUNCE] ?: 100
    }

    // ---- Haptic Feedback ----
    private val HAPTIC_MODE = stringPreferencesKey("haptic_mode")

    suspend fun saveHapticMode(mode: String) {
        dataStore.edit { prefs -> prefs[HAPTIC_MODE] = mode }
    }

    fun getHapticMode(): Flow<String> = dataStore.data.map { prefs ->
        prefs[HAPTIC_MODE] ?: "standard"
    }

    // ---- Proximity Sensor ----
    private val PROXIMITY_ENABLED = booleanPreferencesKey("proximity_enabled")

    suspend fun saveProximityEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[PROXIMITY_ENABLED] = enabled }
    }

    fun getProximityEnabled(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[PROXIMITY_ENABLED] ?: true
    }

    // ---- Blacklist ----
    private val BLACKLIST = stringPreferencesKey("blacklist")

    suspend fun saveBlacklist(packageNames: List<String>) {
        dataStore.edit { prefs -> prefs[BLACKLIST] = packageNames.joinToString(",") }
    }

    fun getBlacklist(): Flow<List<String>> = dataStore.data.map { prefs ->
        prefs[BLACKLIST]?.split(",")?.filterNotNull() ?: emptyList()
    }

    // ---- Language ----
    private val LANGUAGE = stringPreferencesKey("selected_language")

    suspend fun saveLanguage(language: String) {
        dataStore.edit { prefs -> prefs[LANGUAGE] = language }
    }

    fun getLanguage(): Flow<String> = dataStore.data.map { prefs ->
        prefs[LANGUAGE] ?: "en"
    }

    // ---- Active Profile ----
    private val ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")

    suspend fun saveActiveProfileId(id: String) {
        dataStore.edit { prefs -> prefs[ACTIVE_PROFILE_ID] = id }
    }

    fun getActiveProfileId(): Flow<String> = dataStore.data.map { prefs ->
        prefs[ACTIVE_PROFILE_ID] ?: "default"
    }

    // ---- License State ----
    private val LICENSE_PRO = booleanPreferencesKey("license_pro")

    suspend fun saveLicensePro(isPro: Boolean) {
        dataStore.edit { prefs -> prefs[LICENSE_PRO] = isPro }
    }

    fun getLicensePro(): Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[LICENSE_PRO] ?: true
    }
}
