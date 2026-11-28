package com.gesturecontrol.service.profile

import android.app.AppOpsManager
import android.app.Service
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.gesturecontrol.data.local.entity.ProfileEntity
import com.gesturecontrol.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Монитор использования приложений через UsageStatsManager (раздел 8.1, 8.8 ТЗ).
 * Определяет foreground-пакет и автоматически переключает профили.
 */
@Singleton
class UsageStatsMonitor @Inject constructor(
    private val context: Context,
    private val repository: ProfileRepository,
) {
    private val appOpsManager = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    private val packageManager = context.packageManager

    private val _currentForegroundPackage = MutableStateFlow<String?>(null)
    val currentForegroundPackage: StateFlow<String?> = _currentForegroundPackage.asStateFlow()

    private val _activeProfileId = MutableStateFlow<String?>(null)
    val activeProfileId: StateFlow<String?> = _activeProfileId.asStateFlow()

    private val handler = Handler(Looper.getMainLooper())
    private var pollRunnable: Runnable? = null
    private var lastPollTime = 0L
    private val POLL_INTERVAL_MS = 1000L // 1 сек

    /**
     * Начать мониторинг foreground-пакета.
     */
    fun startMonitoring() {
        if (pollRunnable != null) return

        pollRunnable = Runnable {
            val now = System.currentTimeMillis()
            if (now - lastPollTime >= POLL_INTERVAL_MS) {
                lastPollTime = now
                pollForegroundPackage()
            }
            handler.postDelayed(pollRunnable!!, POLL_INTERVAL_MS)
        }
        handler.post(pollRunnable!!)
    }

    /**
     * Остановить мониторинг.
     */
    fun stopMonitoring() {
        pollRunnable?.let { handler.removeCallbacks(it) }
        pollRunnable = null
    }

    /**
     * Получить активный профиль по текущему foreground-пакету.
     */
    suspend fun getActiveProfile(): ProfileEntity? {
        val packageName = _currentForegroundPackage.value
        if (packageName != null) {
            val profile = repository.getProfileByPackageName(packageName)
            if (profile != null) return profile
        }
        return repository.getDefaultProfile()
    }

    /**
     * Получить список установленных приложений для выбора целевого.
     */
    fun getInstalledApps(): List<InstalledApp> {
        val intent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_LAUNCHER)
        }
        val resolvingActivities = packageManager.queryIntentActivities(intent, 0)

        return resolvingActivities.mapNotNull { resolveInfo ->
            val packageName = resolveInfo.activityInfo.packageName
            val appName = resolveInfo.loadLabel(packageManager).toString()
            val icon = resolveInfo.loadIcon(packageManager)

            // Исключаем системные приложения
            if (isSystemApp(packageName)) return@mapNotNull null

            InstalledApp(
                packageName = packageName,
                appName = appName,
                icon = icon,
            )
        }.sortedBy { it.appName }
    }

    /**
     * Проверить, является ли приложение системным.
     */
    private fun isSystemApp(packageName: String): Boolean {
        return try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            packageInfo.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM != 0
        } catch (e: Exception) {
            true
        }
    }

    private fun pollForegroundPackage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            try {
                val mode = appOpsManager.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    context.packageName,
                )

                if (mode == AppOpsManager.MODE_ALLOWED) {
                    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
                    val currentTime = System.currentTimeMillis()
                    val interval = POLL_INTERVAL_MS * 2

                    val stats = usageStatsManager.queryEvents(currentTime - interval, currentTime)
                    val events = mutableMapOf<String, Long>()

                    var event = android.app.usage.UsageEvents.Event()
                    while (stats.hasNextEvent()) {
                        stats.getNextEvent(event)
                        if (event.eventType == android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED) {
                            events[event.packageName] = event.timeStamp
                        }
                    }

                    val latestPackage = events.entries.maxByOrNull { it.value }?.key
                    _currentForegroundPackage.value = latestPackage
                }
            } catch (e: Exception) {
                // Не удалось получить статистику использования
            }
        }
    }

    /**
     * Установить активный профиль.
     */
    fun setActiveProfile(profileId: String) {
        _activeProfileId.value = profileId
    }

    data class InstalledApp(
        val packageName: String,
        val appName: String,
        val icon: android.graphics.drawable.Drawable?,
    )
}
