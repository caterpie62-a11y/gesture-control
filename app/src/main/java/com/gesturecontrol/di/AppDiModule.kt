package com.gesturecontrol.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.gesturecontrol.data.datastore.AppPreferences
import com.gesturecontrol.data.local.GestureControlDatabase
import com.gesturecontrol.data.local.dao.GestureActionDao
import com.gesturecontrol.data.local.dao.MacroDao
import com.gesturecontrol.data.local.dao.MenuSlotDao
import com.gesturecontrol.data.local.dao.ProfileDao
import com.gesturecontrol.data.repository.ProfileRepositoryImpl
import com.gesturecontrol.domain.repository.ProfileRepository
import com.gesturecontrol.util.LocaleManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt модуль для предоставления зависимостей (раздел 2.2 ТЗ).
 */
@Module
@InstallIn(SingletonComponent::class)
object DiModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GestureControlDatabase {
        return Room.databaseBuilder(
            context,
            GestureControlDatabase::class.java,
            GestureControlDatabase.DATABASE_NAME,
        ).build()
    }

    @Provides
    fun provideProfileDao(database: GestureControlDatabase): ProfileDao {
        return database.profileDao()
    }

    @Provides
    fun provideGestureActionDao(database: GestureControlDatabase): GestureActionDao {
        return database.gestureActionDao()
    }

    @Provides
    fun provideMacroDao(database: GestureControlDatabase): MacroDao {
        return database.macroDao()
    }

    @Provides
    fun provideMenuSlotDao(database: GestureControlDatabase): MenuSlotDao {
        return database.menuSlotDao()
    }

    @Provides
    @Singleton
    fun provideProfileRepository(
        profileDao: ProfileDao,
        gestureActionDao: GestureActionDao,
        menuSlotDao: MenuSlotDao,
        macroDao: MacroDao,
    ): ProfileRepository {
        return ProfileRepositoryImpl(profileDao, gestureActionDao, menuSlotDao, macroDao)
    }

    @Provides
    @Singleton
    fun provideAppPreferences(@ApplicationContext context: Context): AppPreferences {
        return AppPreferences(context)
    }

    @Provides
    @Singleton
    fun provideLocaleManager(@ApplicationContext context: Context): LocaleManager {
        return LocaleManager(context)
    }

    @Provides
    @Singleton
    fun provideUseCases(
        repository: ProfileRepository,
        appPreferences: AppPreferences,
        actionExecutor: ActionExecutor,
    ): UseCases {
        return UseCases(
            getAllProfiles = GetAllProfiles(repository),
            switchToProfileByPackage = SwitchToProfileByPackage(repository, appPreferences),
            executeMacro = ExecuteMacro(MacroExecutor(actionExecutor)),
        )
    }

    @Provides
    @Singleton
    fun provideActionExecutor(@ApplicationContext context: android.content.Context): ActionExecutor {
        return ActionExecutor(context)
    }
}
