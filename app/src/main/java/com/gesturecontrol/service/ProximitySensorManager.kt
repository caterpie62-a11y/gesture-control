package com.gesturecontrol.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import com.gesturecontrol.util.HapticFeedbackManager

/**
 * Менеджер датчика приближения (раздел 9.1 ТЗ).
 * Блокирует жесты когда телефон в кармане/у уха.
 */
class ProximitySensorManager(
    private val context: Context,
    private val callback: ProximityCallback,
) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val hapticFeedback = HapticFeedbackManager(context)

    private var isEnabled = true
    private var isNear = false
    private var lastProximityStateChange = 0L

    init {
        registerSensor()
    }

    /**
     * Включить/выключить датчик.
     */
    fun setEnabled(enabled: Boolean) {
        isEnabled = enabled
        if (enabled) registerSensor() else unregisterSensor()
    }

    /**
     * Проверить, заблокирован ли датчик.
     */
    fun isLocked(): Boolean {
        return isEnabled && isNear
    }

    /**
     * Проверить, поддерживается ли датчик на устройстве.
     */
    fun isSupported(): Boolean {
        return proximitySensor != null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_PROXIMITY) return

        // Проверяем, является ли датчик виртуальным
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (!event.sensor.isCapabilityPresent(Sensor.CAPABILITY_PROXIMITY_NEAR_ABSOLUTE)) return
        }

        val distance = event.values[0]
        val maxDistance = event.sensor.maximumRange

        // Проверяем близость
        val wasNear = isNear
        isNear = distance < maxDistance * 0.8f

        // Избегаем слишком частых колбэков
        val now = System.currentTimeMillis()
        if (now - lastProximityStateChange < 200) return

        if (wasNear != isNear) {
            lastProximityStateChange = now

            if (isNear) {
                callback.onProximityLocked()
                // Вибрация при блокировке
                if (isEnabled) {
                    hapticFeedback.vibrate(10)
                }
            } else {
                callback.onProximityUnlocked()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Не обрабатываем изменения точности
    }

    /**
     * Интерфейс callback'ов.
     */
    interface ProximityCallback {
        fun onProximityLocked()
        fun onProximityUnlocked()
    }

    private fun registerSensor() {
        proximitySensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    private fun unregisterSensor() {
        sensorManager.unregisterListener(this)
    }

    fun destroy() {
        unregisterSensor()
    }
}
