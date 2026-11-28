package com.gesturecontrol.service

import android.content.Context
import com.gesturecontrol.data.datastore.AppPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Менеджер чёрного списка приложений (раздел 9.2 ТЗ).
 * В списках — приложения, в которых Gesture Control полностью отключается.
 */
@Singleton
class BlacklistManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appPreferences: AppPreferences,
) {
    private val packageManager = context.packageManager

    /**
     * Проверить, находится ли приложение в чёрном списке.
     */
    fun isBlacklisted(packageName: String): Boolean {
        val blacklist = getBlacklist()
        return packageName in blacklist
    }

    /**
     * Получить текущий чёрный список.
     */
    fun getBlacklist(): List<String> {
        return appPreferences.getBlacklist()
            .value
    }

    /**
     * Получить чёрный список как Flow.
     */
    fun getBlacklistFlow(): Flow<List<String>> {
        return appPreferences.getBlacklist()
    }

    /**
     * Добавить приложение в чёрный список.
     */
    suspend fun addToBlacklist(packageName: String) {
        val current = getBlacklist()
        if (!current.contains(packageName)) {
            appPreferences.saveBlacklist(current + packageName)
        }
    }

    /**
     * Удалить приложение из чёрного списка.
     */
    suspend fun removeFromBlacklist(packageName: String) {
        val current = getBlacklist()
        appPreferences.saveBlacklist(current.filter { it != packageName })
    }

    /**
     * Очистить чёрный список.
     */
    suspend fun clearBlacklist() {
        appPreferences.saveBlacklist(emptyList())
    }

    /**
     * Получить список установленных приложений для выбора.
     */
    fun getInstalledAppsForBlacklist(): List<InstalledApp> {
        val installedPackages = packageManager.getInstalledPackages(0)
            .map { it.packageName }
            .toSet()

        return installedPackages.map { packageName ->
            val appName = try {
                packageManager.getApplicationInfo(packageName, 0)
                    .loadLabel(packageManager)
                    .toString()
            } catch (e: Exception) {
                packageName
            }

            val icon = try {
                packageManager.getApplicationInfo(packageName, 0)
                    .loadIcon(packageManager)
            } catch (e: Exception) {
                null
            }

            InstalledApp(
                packageName = packageName,
                appName = appName,
                icon = icon,
                isBlacklisted = isBlacklisted(packageName),
            )
        }.sortedBy { it.appName }
    }

    data class InstalledApp(
        val packageName: String,
        val appName: String,
        val icon: android.graphics.drawable.Drawable?,
        val isBlacklisted: Boolean,
    )
}
