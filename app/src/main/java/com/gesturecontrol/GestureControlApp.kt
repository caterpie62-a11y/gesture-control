package com.gesturecontrol

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class — точка входа Hilt DI.
 * Инициализирует Hilt для внедрения зависимостей во всём приложении.
 */
@HiltAndroidApp
class GestureControlApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
