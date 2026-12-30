package com.reno666.youtubeaurora.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.reno666.youtubeaurora.model.AuroraThemeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.auroraDataStore: DataStore<Preferences> by preferencesDataStore(name = "youtube_aurora_prefs")

data class UserSettings(
    val incognitoMode: Boolean = false,
    val pauseWatchHistory: Boolean = false,
    val pauseSearchHistory: Boolean = false,
    val autoplayEnabled: Boolean = true,
    val pipEnabled: Boolean = true,
    val backgroundPlaybackEnabled: Boolean = true,
    val defaultPlaybackSpeed: Float = 1.0f,
    val themeStyle: AuroraThemeStyle = AuroraThemeStyle.AURORA_PURPLE,
    val hasCustomOAuthClientId: Boolean = false,
    val hasCustomYouTubeApiKey: Boolean = false
)

class AppPreferences(
    private val context: Context,
    private val crypto: KeystoreCryptoManager
) {
    private object Keys {
        val INCOGNITO = booleanPreferencesKey("incognito_mode")
        val PAUSE_WATCH_HISTORY = booleanPreferencesKey("pause_watch_history")
        val PAUSE_SEARCH_HISTORY = booleanPreferencesKey("pause_search_history")
        val AUTOPLAY = booleanPreferencesKey("autoplay_enabled")
        val PIP = booleanPreferencesKey("pip_enabled")
        val BACKGROUND_PLAYBACK = booleanPreferencesKey("background_playback")
        val SPEED = floatPreferencesKey("default_speed")
        val THEME = stringPreferencesKey("aurora_theme")
        val OAUTH_CLIENT_ID_ENC = stringPreferencesKey("oauth_client_id_enc")
        val YT_API_KEY_ENC = stringPreferencesKey("yt_api_key_enc")
        val PKCE_VERIFIER = stringPreferencesKey("pkce_verifier")
    }

    val settingsFlow: Flow<UserSettings> = context.auroraDataStore.data.map { prefs ->
        val themeId = prefs[Keys.THEME] ?: AuroraThemeStyle.AURORA_PURPLE.id
        UserSettings(
            incognitoMode = prefs[Keys.INCOGNITO] ?: false,
            pauseWatchHistory = prefs[Keys.PAUSE_WATCH_HISTORY] ?: false,
            pauseSearchHistory = prefs[Keys.PAUSE_SEARCH_HISTORY] ?: false,
            autoplayEnabled = prefs[Keys.AUTOPLAY] ?: true,
            pipEnabled = prefs[Keys.PIP] ?: true,
            backgroundPlaybackEnabled = prefs[Keys.BACKGROUND_PLAYBACK] ?: true,
            defaultPlaybackSpeed = prefs[Keys.SPEED] ?: 1.0f,
            themeStyle = AuroraThemeStyle.entries.firstOrNull { it.id == themeId } ?: AuroraThemeStyle.AURORA_PURPLE,
            hasCustomOAuthClientId = !prefs[Keys.OAUTH_CLIENT_ID_ENC].isNullOrBlank(),
            hasCustomYouTubeApiKey = !prefs[Keys.YT_API_KEY_ENC].isNullOrBlank()
        )
    }

    suspend fun setIncognito(enabled: Boolean) {
        context.auroraDataStore.edit { it[Keys.INCOGNITO] = enabled }
    }

    suspend fun setPauseWatchHistory(paused: Boolean) {
        context.auroraDataStore.edit { it[Keys.PAUSE_WATCH_HISTORY] = paused }
    }

    suspend fun setPauseSearchHistory(paused: Boolean) {
        context.auroraDataStore.edit { it[Keys.PAUSE_SEARCH_HISTORY] = paused }
    }

    suspend fun setAutoplay(enabled: Boolean) {
        context.auroraDataStore.edit { it[Keys.AUTOPLAY] = enabled }
    }

    suspend fun setPipEnabled(enabled: Boolean) {
        context.auroraDataStore.edit { it[Keys.PIP] = enabled }
    }

    suspend fun setBackgroundPlayback(enabled: Boolean) {
        context.auroraDataStore.edit { it[Keys.BACKGROUND_PLAYBACK] = enabled }
    }

    suspend fun setThemeStyle(style: AuroraThemeStyle) {
        context.auroraDataStore.edit { it[Keys.THEME] = style.id }
    }

    suspend fun saveEncryptedCredentials(oauthClientId: String, youtubeApiKey: String) {
        context.auroraDataStore.edit { prefs ->
            prefs[Keys.OAUTH_CLIENT_ID_ENC] = if (oauthClientId.isBlank()) "" else crypto.encrypt(oauthClientId.trim())
            prefs[Keys.YT_API_KEY_ENC] = if (youtubeApiKey.isBlank()) "" else crypto.encrypt(youtubeApiKey.trim())
        }
    }

    suspend fun getOAuthClientId(): String {
        val enc = context.auroraDataStore.data.first()[Keys.OAUTH_CLIENT_ID_ENC].orEmpty()
        return crypto.decrypt(enc)
    }

    suspend fun getYouTubeApiKey(): String {
        val enc = context.auroraDataStore.data.first()[Keys.YT_API_KEY_ENC].orEmpty()
        return crypto.decrypt(enc)
    }

    suspend fun savePkceVerifier(verifier: String) {
        context.auroraDataStore.edit { it[Keys.PKCE_VERIFIER] = crypto.encrypt(verifier) }
    }

    suspend fun consumePkceVerifier(): String {
        val enc = context.auroraDataStore.data.first()[Keys.PKCE_VERIFIER].orEmpty()
        context.auroraDataStore.edit { it[Keys.PKCE_VERIFIER] = "" }
        return crypto.decrypt(enc)
    }
}
