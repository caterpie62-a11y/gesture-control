package com.gesturecontrol.domain.action.executor

import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import android.view.KeyEvent
import com.gesturecontrol.domain.action.ActionCategory
import com.gesturecontrol.domain.action.Action
import com.gesturecontrol.domain.action.LaunchAppAction
import com.gesturecontrol.domain.action.MediaAction
import com.gesturecontrol.domain.action.MediaCommand
import com.gesturecontrol.domain.action.NavigationAction
import com.gesturecontrol.domain.action.NavCommand
import com.gesturecontrol.domain.action.ProfileAction
import com.gesturecontrol.domain.action.SystemAction
import com.gesturecontrol.util.HapticFeedbackManager

/**
 * Executor для выполнения действий (раздел 7.2 ТЗ).
 * Системные, медиа, навигационные действия, запуск приложений.
 */
class ActionExecutor(private val context: Context) {
    private val hapticFeedback = HapticFeedbackManager(context)

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    /**
     * Выполнить действие.
     */
    suspend fun execute(action: Action, callback: ExecuteCallback? = null) {
        try {
            when (action) {
                is SystemAction -> executeSystemAction(action)
                is MediaAction -> executeMediaAction(action)
                is NavigationAction -> executeNavigationAction(action)
                is ProfileAction -> executeProfileAction(action, callback)
                is LaunchAppAction -> executeLaunchAppAction(action)
            }
            hapticFeedback.vibrate(30) // Средняя вибрация — действие выполнено
        } catch (e: Exception) {
            hapticFeedback.vibrate(50) // Длинная — ошибка
            callback?.onError(action.id, e.message)
        }
    }

    private suspend fun executeSystemAction(action: SystemAction) {
        when (action.id) {
            "brightness_up" -> adjustBrightness(0.1f)
            "brightness_down" -> adjustBrightness(-0.1f)
            "flashlight_on" -> toggleFlashlight(true)
            "flashlight_off" -> toggleFlashlight(false)
            "screen_lock" -> lockScreen()
            "screenshot" -> takeScreenshot()
            "notification_panel" -> toggleNotificationPanel()
            "quick_settings" -> toggleQuickSettings()
            "do_not_disturb" -> toggleDoNotDisturb()
            "rotate_screen" -> toggleRotation()
        }
    }

    private suspend fun executeMediaAction(action: MediaAction) {
        when (action.mediaCommand) {
            MediaCommand.PLAY -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY)
            MediaCommand.PAUSE -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_PAUSE)
            MediaCommand.NEXT -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            MediaCommand.PREVIOUS -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            MediaCommand.SKIP_FORWARD -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_SKIP_FORWARD)
            MediaCommand.SKIP_BACKWARD -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_SKIP_BACKWARD)
            MediaCommand.VOLUME_UP -> adjustVolume(1)
            MediaCommand.VOLUME_DOWN -> adjustVolume(-1)
        }
    }

    private suspend fun executeNavigationAction(action: NavigationAction) {
        when (action.navCommand) {
            NavCommand.BACK -> sendKeyEvent(KeyEvent.KEYCODE_BACK)
            NavCommand.HOME -> sendKeyEvent(KeyEvent.KEYCODE_HOME)
            NavCommand.RECENT -> sendKeyEvent(KeyEvent.KEYCODE_APP_SWITCH)
            NavCommand.SWITCH_APP -> sendKeyEvent(KeyEvent.KEYCODE_APP_SWITCH)
        }
    }

    private suspend fun executeProfileAction(action: ProfileAction, callback: ExecuteCallback?) {
        // Переключение на экран выбора профилей
        callback?.onProfileSwitchRequested()
    }

    private suspend fun executeLaunchAppAction(action: LaunchAppAction) {
        val intent = context.packageManager.getLaunchIntentForPackage(action.packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    // ---- Private helpers ----

    private fun adjustBrightness(delta: Float) {
        try {
            val current = Settings.System.getInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
            )
            val min = Settings.System.SCREEN_BRIGHTNESS_MIN
            val max = Settings.System.SCREEN_BRIGHTNESS_MAX
            val range = max - min
            val newValue = (current + (range * delta)).toInt().coerceIn(min, max)
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, newValue)
        } catch (e: Exception) {
            // Fallback: не удалось изменить яркость
        }
    }

    private fun toggleFlashlight(on: Boolean) {
        // TODO: [Этап 4] Реализация через CameraManager
    }

    private fun lockScreen() {
        // TODO: [Этап 4] Реализация через DevicePolicyManager
    }

    private fun takeScreenshot() {
        // TODO: [Этап 4] Реализация через AccessibilityService
    }

    private fun toggleNotificationPanel() {
        sendKeyEvent(KeyEvent.KEYCODE_NOTIFICATION)
    }

    private fun toggleQuickSettings() {
        sendKeyEvent(KeyEvent.KEYCODE_NOTIFICATION)
    }

    private fun toggleDoNotDisturb() {
        // TODO: [Этап 4] Реализация через NotificationManager
    }

    private fun toggleRotation() {
        val contentResolver = context.contentResolver
        val current = Settings.System.getInt(
            contentResolver,
            Settings.System.ACCELEROMETER_ROTATION,
            0,
        )
        Settings.System.putInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, if (current == 0) 1 else 0)
    }

    private fun sendMediaKey(keyCode: Int) {
        val event = KeyEvent(
            System.currentTimeMillis(),
            System.currentTimeMillis(),
            KeyEvent.ACTION_DOWN,
            keyCode,
            0,
        )
        audioManager.dispatchMediaKeyEvent(event)
    }

    private fun adjustVolume(delta: Int) {
        if (delta > 0) {
            audioManager.adjustVolume(AudioManager.ADJUST_RAISE, 0)
        } else {
            audioManager.adjustVolume(AudioManager.ADJUST_LOWER, 0)
        }
    }

    private fun sendKeyEvent(keyCode: Int) {
        val down = KeyEvent(0, 0, KeyEvent.ACTION_DOWN, keyCode, 0)
        val up = KeyEvent(0, 0, KeyEvent.ACTION_UP, keyCode, 0)
        android.view.inputmethod.InputMethodManager.instance?.let {
            // Это заглушка, реальная реализация через Instrumentation
        }
    }

    /**
     * Колбэк для callback-действий.
     */
    interface ExecuteCallback {
        fun onError(actionId: String, error: String?)
        fun onProfileSwitchRequested()
    }
}
