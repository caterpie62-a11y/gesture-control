package com.gesturecontrol.di

import com.gesturecontrol.data.datastore.AppPreferences
import com.gesturecontrol.data.local.entity.ProfileEntity
import com.gesturecontrol.domain.action.Macro
import com.gesturecontrol.domain.action.MacroExecutor
import com.gesturecontrol.domain.action.executor.ActionExecutor
import com.gesturecontrol.domain.repository.ProfileRepository
import com.gesturecontrol.domain.usecase.ExecuteMacro
import com.gesturecontrol.domain.usecase.GetAllProfiles
import com.gesturecontrol.domain.usecase.SwitchToProfileByPackage
import kotlinx.coroutines.flow.Flow

/**
 * Обёртка для всех UseCase'ов.
 */
data class UseCases(
    val getAllProfiles: GetAllProfiles,
    val switchToProfileByPackage: SwitchToProfileByPackage,
    val executeMacro: ExecuteMacro,
)
