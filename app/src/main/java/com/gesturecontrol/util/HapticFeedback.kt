package com.gesturecontrol.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

/**
 * Менеджер виброотклика (раздел 9.3 ТЗ).
 * Режимы: Стандартная / Мягкая / Отключена.
 */
class HapticFeedbackManager(private val context: Context) {

    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    private var mode: HapticMode = HapticMode.STANDARD

    enum class HapticMode {
        STANDARD,
        SOFT,
        DISABLED,
    }

    /**
     * Установить режим вибрации.
     */
    fun setMode(mode: HapticMode) {
        this.mode = mode
    }

    /**
     * Получить текущий режим.
     */
    fun getMode(): HapticMode = mode

    /**
     * Вибрация с заданной длительностью.
     */
    fun vibrate(durationMs: Long, strength: Int = VibrationEffect.DEFAULT_AMPLITUDE) {
        if (mode == HapticMode.DISABLED) return
        if (!vibrator.hasVibrator()) return

        val actualStrength = if (mode == HapticMode.SOFT) {
            VibrationEffect.DEFAULT_AMPLITUDE / 2
        } else {
            strength
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, actualStrength))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(durationMs)
        }
    }

    /**
     * Короткая вибрация (10 мс — активация режима).
     */
    fun vibrateShort() {
        vibrate(10)
    }

    /**
     * Средняя вибрация (30 мс — выполнение действия).
     */
    fun vibrateMedium() {
        vibrate(30)
    }

    /**
     * Длинная вибрация (50 мс — ошибка/недоступно).
     */
    fun vibrateLong() {
        vibrate(50)
    }

    /**
     * Паттерн вибрации (для ошибок).
     */
    fun vibrateError() {
        if (mode == HapticMode.DISABLED) return
        if (!vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_DOUBLE_TICK))
        }
    }

    /**
     * Освободить ресурсы.
     */
    fun destroy() {
        mode = HapticMode.DISABLED
    }
}
