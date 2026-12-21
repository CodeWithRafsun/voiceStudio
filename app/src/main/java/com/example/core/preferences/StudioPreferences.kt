package com.example.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.i18n.AppLanguage
import com.example.ui.theme.AppFontScale
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "codesun_studio_prefs")

data class StudioPreferencesState(
    val onboardingCompleted: Boolean = false,
    val primaryUse: String = "",
    val preferredLanguage: String = "",
    val preferredVoiceType: String = "",
    val interestedFeatures: String = "",
    val experienceLevel: String = "",
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val appLanguage: AppLanguage = AppLanguage.ENGLISH,
    val fontScale: AppFontScale = AppFontScale.DEFAULT,
    val defaultAudioFormat: String = "WAV",
    val defaultAudioQuality: String = "High (PCM)",
    val defaultSpeechRate: Float = 1.0f,
    val defaultPitch: Float = 1.0f,
    val defaultVoiceId: String = "",
    val consentConfirmedOnce: Boolean = false
)

class StudioPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PRIMARY_USE = stringPreferencesKey("primary_use")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val PREFERRED_VOICE_TYPE = stringPreferencesKey("preferred_voice_type")
        val INTERESTED_FEATURES = stringPreferencesKey("interested_features")
        val EXPERIENCE_LEVEL = stringPreferencesKey("experience_level")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val FONT_SCALE = stringPreferencesKey("font_scale")
        val DEFAULT_FORMAT = stringPreferencesKey("default_format")
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val DEFAULT_SPEED = floatPreferencesKey("default_speed")
        val DEFAULT_PITCH = floatPreferencesKey("default_pitch")
        val DEFAULT_VOICE_ID = stringPreferencesKey("default_voice_id")
        val CONSENT_ONCE = booleanPreferencesKey("consent_once")
    }

    val preferencesFlow: Flow<StudioPreferencesState> = context.studioDataStore.data.map { prefs ->
        StudioPreferencesState(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            primaryUse = prefs[Keys.PRIMARY_USE] ?: "",
            preferredLanguage = prefs[Keys.PREFERRED_LANGUAGE] ?: "",
            preferredVoiceType = prefs[Keys.PREFERRED_VOICE_TYPE] ?: "",
            interestedFeatures = prefs[Keys.INTERESTED_FEATURES] ?: "",
            experienceLevel = prefs[Keys.EXPERIENCE_LEVEL] ?: "",
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: "dark"),
            appLanguage = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE] ?: "en"),
            fontScale = AppFontScale.fromKey(prefs[Keys.FONT_SCALE] ?: "default"),
            defaultAudioFormat = prefs[Keys.DEFAULT_FORMAT] ?: "WAV",
            defaultAudioQuality = prefs[Keys.DEFAULT_QUALITY] ?: "High (PCM)",
            defaultSpeechRate = prefs[Keys.DEFAULT_SPEED] ?: 1.0f,
            defaultPitch = prefs[Keys.DEFAULT_PITCH] ?: 1.0f,
            defaultVoiceId = prefs[Keys.DEFAULT_VOICE_ID] ?: "",
            consentConfirmedOnce = prefs[Keys.CONSENT_ONCE] ?: false
        )
    }

    suspend fun saveOnboarding(
        primaryUse: String,
        preferredLanguage: String,
        preferredVoiceType: String,
        interestedFeatures: String,
        experienceLevel: String
    ) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = true
            prefs[Keys.PRIMARY_USE] = primaryUse
            prefs[Keys.PREFERRED_LANGUAGE] = preferredLanguage
            prefs[Keys.PREFERRED_VOICE_TYPE] = preferredVoiceType
            prefs[Keys.INTERESTED_FEATURES] = interestedFeatures
            prefs[Keys.EXPERIENCE_LEVEL] = experienceLevel
            if (preferredLanguage.contains("Bangla", ignoreCase = true) ||
                preferredLanguage.contains("বাংলা")
            ) {
                if (!preferredLanguage.contains("Both", ignoreCase = true) &&
                    !preferredLanguage.contains("উভয়")
                ) {
                    prefs[Keys.APP_LANGUAGE] = AppLanguage.BANGLA.code
                }
            }
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.studioDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.studioDataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setFontScale(scale: AppFontScale) {
        context.studioDataStore.edit { it[Keys.FONT_SCALE] = scale.key }
    }

    suspend fun setDefaultAudioFormat(format: String) {
        context.studioDataStore.edit { it[Keys.DEFAULT_FORMAT] = format }
    }

    suspend fun setDefaultAudioQuality(quality: String) {
        context.studioDataStore.edit { it[Keys.DEFAULT_QUALITY] = quality }
    }

    suspend fun setDefaultSpeechRate(rate: Float) {
        context.studioDataStore.edit { it[Keys.DEFAULT_SPEED] = rate.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setDefaultPitch(pitch: Float) {
        context.studioDataStore.edit { it[Keys.DEFAULT_PITCH] = pitch.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setDefaultVoiceId(voiceId: String) {
        context.studioDataStore.edit { it[Keys.DEFAULT_VOICE_ID] = voiceId }
    }

    suspend fun resetAll() {
        context.studioDataStore.edit { it.clear() }
    }
}
