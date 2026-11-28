package com.gesturecontrol.presentation.main

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gesturecontrol.data.local.entity.ProfileEntity
import com.gesturecontrol.domain.repository.ProfileRepository
import com.gesturecontrol.service.profile.UsageStatsMonitor
import com.gesturecontrol.util.ProfileExporter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

/**
 * ViewModel главного экрана (раздел 10.1 ТЗ).
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: ProfileRepository,
    private val monitor: UsageStatsMonitor,
) : ViewModel() {

    sealed class Screen {
        object Main : Screen()
        object Settings : Screen()
        object About : Screen()
        data class ProfileEdit(val profile: ProfileEntity? = null) : Screen()
    }

    val currentScreen: StateFlow<Screen> = _currentScreen
    private val _currentScreen = MutableStateFlow(Screen.Main)

    val profiles = repository.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val isServiceActive = flow { emit(false) }.stateIn(viewModelScope, SharingStarted.Lazily, false)

    val activeProfile = combine(profiles, monitor.currentForegroundPackage) { profiles, packageName ->
        profiles.find { it.packageName == packageName }
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    /**
     * Показать экран настроек.
     */
    fun showSettings() {
        _currentScreen.value = Screen.Settings
    }

    /**
     * Показать экран "О приложении".
     */
    fun showAbout() {
        _currentScreen.value = Screen.About
    }

    /**
     * Показать редактор профиля.
     */
    fun showProfileEdit(profile: ProfileEntity? = null) {
        _currentScreen.value = Screen.ProfileEdit(profile)
    }

    /**
     * Вернуться на главный экран.
     */
    fun goBack() {
        _currentScreen.value = Screen.Main
    }

    /**
     * Переключить режим жестов.
     */
    fun toggleGestures() {
        // TODO: [Этап 2] Реальная логика
    }

    /**
     * Переключить службу.
     */
    fun toggleService() {
        // TODO: [Этап 2] Реальная логика
    }

    /**
     * Создать новый профиль.
     */
    fun createProfile(
        name: String,
        packageName: String?,
        method: String,
        iconRes: String,
    ) {
        viewModelScope.launch {
            val profile = ProfileEntity(
                id = java.util.UUID.randomUUID().toString(),
                name = name,
                packageName = packageName,
                method = method,
                iconRes = iconRes,
                isDefault = false,
            )
            repository.insertProfile(profile)
        }
    }

    /**
     * Удалить профиль.
     */
    fun deleteProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
        }
    }

    /**
     * Обновить профиль.
     */
    fun updateProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            repository.updateProfile(profile)
        }
    }

    /**
     * Экспорт профилей в JSON.
     */
    suspend fun exportProfiles(context: Context): File? {
        val profileList = profiles.value
        // TODO: [Этап 6] Получить menuSlots, gestureActions, macros из БД
        return ProfileExporter.exportProfiles(
            context = context,
            profiles = profileList,
            menuSlots = emptyList(),
            gestureActions = emptyList(),
            macros = emptyList(),
            macroSteps = emptyList(),
        )
    }

    /**
     * Импортировать профили из JSON.
     */
    fun importProfiles(file: File) {
        viewModelScope.launch {
            ProfileExporter.importProfiles(context, file)
            // TODO: [Этап 6] Реальная логика импорта
        }
    }
}
