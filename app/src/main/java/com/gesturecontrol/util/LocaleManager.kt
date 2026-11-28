package com.gesturecontrol.util

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import java.util.Locale

/**
 * Менеджер локалей для in-app переключения языка (раздел 11 ТЗ).
 * Хранит выбранную локаль в DataStore, применяет при каждом запуске.
 */
class LocaleManager(private val context: Context) {

    companion object {
        const val LANGUAGE_KEY = "selected_language"
        const val LANGUAGE_RU = "ru"
        const val LANGUAGE_EN = "en"
    }

    /**
     * Применить сохранённую локаль.
     */
    fun applyLocale() {
        val language = getSavedLanguage()
        setLocale(language)
    }

    /**
     * Установить новую локаль.
     */
    fun setLanguage(language: String) {
        setLocale(language)
        saveLanguage(language)
    }

    private fun setLocale(language: String) {
        val locale = when (language) {
            LANGUAGE_RU -> Locale("ru")
            LANGUAGE_EN -> Locale("en")
            else -> Locale("en")
        }
        Locale.setDefault(locale)
        AppCompatDelegate.setApplicationLocales(locale.toLanguageTag())
    }

    /**
     * Получить текущую локаль.
     */
    fun getCurrentLocale(): String {
        return getSavedLanguage()
    }

    /**
     * Список поддерживаемых языков.
     */
    fun getAvailableLanguages(): List<Language> {
        return listOf(
            Language(LANGUAGE_RU, "Русский"),
            Language(LANGUAGE_EN, "English"),
        )
    }
}

data class Language(
    val code: String,
    val name: String,
)
