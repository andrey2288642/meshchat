package com.meshmessenger.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.meshmessenger.domain.model.NetworkMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.io.IOException

/**
 * DataStore delegate for app-level preferences
 */
val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "app_preferences"
)

/**
 * Local data storage using DataStore Preferences
 * Stores user settings, network state, and other preferences
 */
class LocalDataStore(private val context: Context) {
    
    private val dataStore = context.appDataStore
    
    // Preference keys
    object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val AVATAR_URL = stringPreferencesKey("avatar_url")
        val PUBLIC_KEY = stringPreferencesKey("public_key")
        
        val NETWORK_MODE = stringPreferencesKey("network_mode")
        val IS_MESH_ENABLED = booleanPreferencesKey("is_mesh_enabled")
        val AUTO_START_MESH = booleanPreferencesKey("auto_start_mesh")
        
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val LAST_SYNC_TIME = stringPreferencesKey("last_sync_time")
        
        val ENCRYPTION_INITIALIZED = booleanPreferencesKey("encryption_initialized")
        val APP_VERSION_CODE = stringPreferencesKey("app_version_code")
    }
    
    /**
     * Get current user ID
     */
    val userIdFlow: Flow<String?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Timber.e(exception, "Error reading user ID from DataStore")
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[Keys.USER_ID]
        }
    
    /**
     * Get current user email
     */
    val userEmailFlow: Flow<String?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Timber.e(exception, "Error reading user email from DataStore")
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[Keys.USER_EMAIL]
        }
    
    /**
     * Check if mesh is enabled
     */
    val isMeshEnabledFlow: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[Keys.IS_MESH_ENABLED] ?: true
        }
    
    /**
     * Check if auto-start mesh is enabled
     */
    val autoStartMeshFlow: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[Keys.AUTO_START_MESH] ?: false
        }
    
    /**
     * Check if dark mode is enabled
     */
    val darkModeFlow: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[Keys.DARK_MODE] ?: false
        }
    
    /**
     * Save user info after login/registration
     */
    suspend fun saveUserInfo(
        userId: String,
        email: String,
        displayName: String?,
        avatarUrl: String?,
        publicKey: String
    ) {
        dataStore.edit { preferences ->
            preferences[Keys.USER_ID] = userId
            preferences[Keys.USER_EMAIL] = email
            displayName?.let { preferences[Keys.DISPLAY_NAME] = it }
            avatarUrl?.let { preferences[Keys.AVATAR_URL] = it }
            preferences[Keys.PUBLIC_KEY] = publicKey
        }
        Timber.d("User info saved to DataStore: $userId")
    }
    
    /**
     * Clear user data on logout
     */
    suspend fun clearUserInfo() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.USER_ID)
            preferences.remove(Keys.USER_EMAIL)
            preferences.remove(Keys.DISPLAY_NAME)
            preferences.remove(Keys.AVATAR_URL)
            preferences.remove(Keys.PUBLIC_KEY)
        }
        Timber.d("User info cleared from DataStore")
    }
    
    /**
     * Update network mode
     */
    suspend fun updateNetworkMode(mode: NetworkMode) {
        dataStore.edit { preferences ->
            preferences[Keys.NETWORK_MODE] = mode.name
        }
    }
    
    /**
     * Get current network mode
     */
    suspend fun getNetworkMode(): NetworkMode {
        return dataStore.data.map { preferences ->
            val modeName = preferences[Keys.NETWORK_MODE] ?: NetworkMode.SERVER.name
            try {
                NetworkMode.valueOf(modeName)
            } catch (e: IllegalArgumentException) {
                NetworkMode.SERVER
            }
        }.first()
    }
    
    /**
     * Enable/disable mesh
     */
    suspend fun setMeshEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.IS_MESH_ENABLED] = enabled
        }
    }
    
    /**
     * Set auto-start mesh preference
     */
    suspend fun setAutoStartMesh(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.AUTO_START_MESH] = enabled
        }
    }
    
    /**
     * Set dark mode preference
     */
    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.DARK_MODE] = enabled
        }
    }
    
    /**
     * Update last sync time
     */
    suspend fun updateLastSyncTime(timestamp: String) {
        dataStore.edit { preferences ->
            preferences[Keys.LAST_SYNC_TIME] = timestamp
        }
    }
    
    /**
     * Get last sync time
     */
    suspend fun getLastSyncTime(): String? {
        return dataStore.data.map { preferences ->
            preferences[Keys.LAST_SYNC_TIME]
        }.first()
    }
    
    /**
     * Mark encryption as initialized
     */
    suspend fun markEncryptionInitialized() {
        dataStore.edit { preferences ->
            preferences[Keys.ENCRYPTION_INITIALIZED] = true
        }
    }
    
    /**
     * Check if encryption is initialized
     */
    suspend fun isEncryptionInitialized(): Boolean {
        return dataStore.data.map { preferences ->
            preferences[Keys.ENCRYPTION_INITIALIZED] ?: false
        }.first()
    }
    
    /**
     * Get all preferences as a snapshot (for debugging)
     */
    suspend fun getAllPreferences(): Map<String, Any?> {
        return dataStore.data.map { preferences ->
            preferences.asMap().mapKeys { it.key.name }
        }.first()
    }
}

// Extension function to get first value from Flow (simple implementation)
private suspend fun <T> Flow<T>.first(): T {
    var result: T? = null
    collect { value ->
        result = value
        return@collect
    }
    @Suppress("UNCHECKED_CAST")
    return result as T
}
