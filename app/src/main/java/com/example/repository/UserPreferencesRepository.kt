package com.example.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppLanguage
import com.example.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "academy_prefs")

data class UserSettings(
    val language: AppLanguage = AppLanguage.BENGALI,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val highQualityPdf: Boolean = true,
    val totalStudySeconds: Long = 0L,
    val lastReadLessonId: String = "lesson_06_01",
    val lastReadPdfId: String = "bundled_guide",
    val lastReadPdfPage: Int = 1,
    val lastSyncTimestamp: Long = 0L
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME = stringPreferencesKey("theme_preference")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val HIGH_QUALITY_PDF = booleanPreferencesKey("high_quality_pdf")
        val STUDY_SECONDS = longPreferencesKey("total_study_seconds")
        val LAST_LESSON_ID = stringPreferencesKey("last_lesson_id")
        val LAST_PDF_ID = stringPreferencesKey("last_pdf_id")
        val LAST_PDF_PAGE = intPreferencesKey("last_pdf_page")
        val LAST_SYNC_TS = longPreferencesKey("last_sync_ts")
    }

    val userSettings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val lang = enumValues<AppLanguage>().firstOrNull {
            it.name == prefs[Keys.LANGUAGE]
        } ?: AppLanguage.BENGALI
        val theme = enumValues<ThemePreference>().firstOrNull {
            it.name == prefs[Keys.THEME]
        } ?: ThemePreference.SYSTEM

        UserSettings(
            language = lang,
            themePreference = theme,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            highQualityPdf = prefs[Keys.HIGH_QUALITY_PDF] ?: true,
            totalStudySeconds = prefs[Keys.STUDY_SECONDS] ?: 0L,
            lastReadLessonId = prefs[Keys.LAST_LESSON_ID] ?: "lesson_06_01",
            lastReadPdfId = prefs[Keys.LAST_PDF_ID] ?: "bundled_guide",
            lastReadPdfPage = prefs[Keys.LAST_PDF_PAGE] ?: 1,
            lastSyncTimestamp = prefs[Keys.LAST_SYNC_TS] ?: 0L
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun toggleLanguage() {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.LANGUAGE] ?: AppLanguage.BENGALI.name
            prefs[Keys.LANGUAGE] = if (current == AppLanguage.BENGALI.name) {
                AppLanguage.ENGLISH.name
            } else {
                AppLanguage.BENGALI.name
            }
        }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setHighQualityPdf(highQuality: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_QUALITY_PDF] = highQuality }
    }

    suspend fun addStudySeconds(deltaSeconds: Long) {
        if (deltaSeconds <= 0) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.STUDY_SECONDS] ?: 0L
            prefs[Keys.STUDY_SECONDS] = current + deltaSeconds
        }
    }

    suspend fun setLastReadLesson(lessonId: String) {
        context.dataStore.edit { it[Keys.LAST_LESSON_ID] = lessonId }
    }

    suspend fun setLastReadPdf(pdfId: String, page: Int) {
        context.dataStore.edit {
            it[Keys.LAST_PDF_ID] = pdfId
            it[Keys.LAST_PDF_PAGE] = page
        }
    }

    suspend fun setLastSyncTimestamp(ts: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_TS] = ts }
    }
}
