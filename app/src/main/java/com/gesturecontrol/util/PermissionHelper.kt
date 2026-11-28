package com.gesturecontrol.util

import android.accessibilityservice.AccessibilityService
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService

/**
 * Хелпер для проверки и запроса системных разрешений (раздел 10.2 ТЗ).
 */
object PermissionHelper {

    /**
     * Перечень всех необходимых разрешений.
     */
    enum class Permission(
        val androidName: String,
        val titleResId: String,
        val descriptionResId: String,
    ) {
        OVERLAY(
            androidName = "", // SYSTEM_ALERT_WINDOW проверяется отдельно
            titleResId = "permissions_overlay",
            descriptionResId = "permissions_overlay_desc",
        ),
        ACCESSIBILITY(
            androidName = "", // Accessibility Service проверяется отдельно
            titleResId = "permissions_accessibility",
            descriptionResId = "permissions_accessibility_desc",
        ),
        USAGE_STATS(
            androidName = android.Manifest.permission.PACKAGE_USAGE_STATS,
            titleResId = "permissions_usage_stats",
            descriptionResId = "permissions_usage_stats_desc",
        ),
        NOTIFICATIONS(
            androidName = android.Manifest.permission.POST_NOTIFICATIONS,
            titleResId = "permissions_notifications",
            descriptionResId = "permissions_notifications_desc",
        ),
        WRITE_SETTINGS(
            androidName = android.Manifest.permission.WRITE_SETTINGS,
            titleResId = "permissions_write_settings",
            descriptionResId = "permissions_write_settings_desc",
        ),
        PROXIMITY_SENSOR(
            androidName = "", // Датчик проверяется через SensorManager
            titleResId = "permissions_proximity",
            descriptionResId = "permissions_proximity_desc",
        );

        fun isRuntimePermission(): Boolean = androidName.isNotBlank()
    }

    /**
     * Проверка, предоставлено ли разрешение.
     */
    fun isGranted(context: Context, permission: Permission): Boolean {
        return when (permission) {
            Permission.OVERLAY -> Settings.canDrawOverlays(context)
            Permission.ACCESSIBILITY -> isAccessibilityEnabled(context)
            Permission.USAGE_STATS -> isUsageStatsGranted(context)
            Permission.NOTIFICATIONS -> isNotificationsGranted(context)
            Permission.WRITE_SETTINGS -> Settings.System.canWrite(context)
            Permission.PROXIMITY_SENSOR -> hasProximitySensor(context)
        }
    }

    /**
     * Intent для перехода на страницу предоставления разрешения.
     */
    fun getPermissionIntent(permission: Permission, packageName: String): Intent? {
        return when (permission) {
            Permission.OVERLAY -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            Permission.ACCESSIBILITY -> Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            Permission.USAGE_STATS -> Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
            Permission.NOTIFICATIONS -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
            }
            Permission.WRITE_SETTINGS -> Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            Permission.PROXIMITY_SENSOR -> null // Нет явного разрешения для датчика
        }
    }

    /**
     * Проверка, включена ли Accessibility Service для данного пакета.
     */
    private fun isAccessibilityEnabled(context: Context): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false

        val serviceName = context.packageName + "/.service.GestureAccessibilityService"
        return enabledServices.contains(serviceName) ||
            enabledServices.contains(context.packageName)
    }

    /**
     * Проверка, предоставлен ли доступ к статистике использования.
     */
    private fun isUsageStatsGranted(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            val appOps = context.getSystemService<AppOpsManager>() ?: return false
            val mode = appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(),
                context.packageName,
            )
            return mode == AppOpsManager.MODE_ALLOWED
        }
        return false
    }

    /**
     * Проверка, предоставлены ли уведомления.
     */
    private fun isNotificationsGranted(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
        return true
    }

    /**
     * Проверка наличия датчика приближения.
     */
    private fun hasProximitySensor(context: Context): Boolean {
        val sensorManager = context.getSystemService(android.hardware.SensorManager::class.java)
        return sensorManager.getSensorList(android.hardware.Sensor.TYPE_PROXIMITY).isNotEmpty()
    }
}
