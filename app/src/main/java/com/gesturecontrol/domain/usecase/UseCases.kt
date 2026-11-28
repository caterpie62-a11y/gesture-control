package com.gesturecontrol.domain.usecase

import com.gesturecontrol.data.local.entity.ProfileEntity
import com.gesturecontrol.domain.action.Macro
import com.gesturecontrol.domain.action.MacroExecutor
import com.gesturecontrol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * UseCase для получения списка профилей.
 */
class GetAllProfiles(private val repository: ProfileRepository) {
    operator fun invoke(): Flow<List<ProfileEntity>> {
        return repository.getAllProfiles()
    }
}

/**
 * UseCase для переключения на профиль по имени пакета.
 */
class SwitchToProfileByPackage(
    private val repository: ProfileRepository,
    private val appPreferences: com.gesturecontrol.data.datastore.AppPreferences,
) {
    suspend operator fun invoke(packageName: String): String? {
        val profile = repository.getProfileByPackageName(packageName)
        if (profile != null) {
            repository.incrementUsageCount(profile.id)
            repository.updateLastUsedAt(profile.id, System.currentTimeMillis())
            appPreferences.saveActiveProfileId(profile.id)
            return profile.id
        }
        // Возврат к дефолтному профилю
        val default = repository.getDefaultProfile()
        default?.let {
            appPreferences.saveActiveProfileId(it.id)
            return it.id
        }
        return null
    }
}

/**
 * UseCase для выполнения макроса.
 */
class ExecuteMacro(private val executor: MacroExecutor) {
    suspend operator fun invoke(macro: Macro, callback: MacroExecutor.MacroCallback?) {
        executor.execute(macro, callback)
    }
}
