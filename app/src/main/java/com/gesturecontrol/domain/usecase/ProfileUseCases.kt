package com.gesturecontrol.domain.usecase

import com.gesturecontrol.data.local.entity.ProfileEntity
import com.gesturecontrol.domain.action.Macro
import com.gesturecontrol.domain.action.MacroExecutor
import com.gesturecontrol.domain.repository.ProfileRepository
import com.gesturecontrol.service.profile.UsageStatsMonitor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * UseCase для работы с профилями (Этап 6).
 */
class UseCases(
    private val repository: ProfileRepository,
    private val monitor: UsageStatsMonitor,
) {
    val getAllProfiles = GetAllProfiles(repository)

    val switchToProfileByPackage = SwitchToProfileByPackage(repository, monitor)

    val executeMacro = ExecuteMacro(MacroExecutor(android.content.Context))
}
