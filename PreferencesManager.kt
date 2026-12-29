package com.amarvoice.ai.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore by preferencesDataStore(name = "amar_voice_profile")

data class UserProfile(
    val displayName: String = "User",
    val preferredLanguage: String = "auto",
    val voiceSpeed: Float = 1.0f,
    val autoListen: Boolean = false,
    val isPasswordEnabled: Boolean = false
)

class PreferencesManager(private val context: Context) {
    companion object {
        private val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        private val KEY_PREFERRED_LANG = stringPreferencesKey("preferred_language")
        private val KEY_VOICE_SPEED = floatPreferencesKey("voice_speed")
        private val KEY_AUTO_LISTEN = booleanPreferencesKey("auto_listen")
        private val KEY_PASSWORD_HASH = stringPreferencesKey("settings_password_hash")
    }

    val userProfile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            displayName = prefs[KEY_DISPLAY_NAME] ?: "User",
            preferredLanguage = prefs[KEY_PREFERRED_LANG] ?: "auto",
            voiceSpeed = prefs[KEY_VOICE_SPEED] ?: 1.0f,
            autoListen = prefs[KEY_AUTO_LISTEN] ?: false,
            isPasswordEnabled = !prefs[KEY_PASSWORD_HASH].isNullOrEmpty()
        )
    }

    suspend fun saveProfile(
        displayName: String,
        preferredLanguage: String,
        voiceSpeed: Float,
        autoListen: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DISPLAY_NAME] = displayName.trim().ifEmpty { "User" }
            prefs[KEY_PREFERRED_LANG] = preferredLanguage
            prefs[KEY_VOICE_SPEED] = voiceSpeed.coerceIn(0.5f, 2.0f)
            prefs[KEY_AUTO_LISTEN] = autoListen
        }
    }

    suspend fun setSettingsPassword(plainPassword: String) {
        context.dataStore.edit { prefs ->
            if (plainPassword.isBlank()) {
                prefs.remove(KEY_PASSWORD_HASH)
            } else {
                prefs[KEY_PASSWORD_HASH] = sha256(plainPassword)
            }
        }
    }

    suspend fun verifySettingsPassword(plainPassword: String): Boolean {
        val storedHash = context.dataStore.data.first()[KEY_PASSWORD_HASH]
        if (storedHash.isNullOrEmpty()) return true
        return storedHash == sha256(plainPassword)
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
