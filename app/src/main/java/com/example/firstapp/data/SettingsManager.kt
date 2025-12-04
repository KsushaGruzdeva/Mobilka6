package com.example.firstapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

class SettingsManager(private val context: Context) {

    private val emailKey = stringPreferencesKey("email")
    private val notificationsKey = booleanPreferencesKey("notifications")
    private val darkThemeKey = booleanPreferencesKey("dark_theme")
    private val backupFilenameKey = stringPreferencesKey("backup_filename")
    private val backupUriKey = stringPreferencesKey("backup_uri")
    private val backupCreatedKey = booleanPreferencesKey("backup_created")

    suspend fun saveEmail(email: String) {
        context.dataStore.edit { prefs -> prefs[emailKey] = email }
    }

    fun getEmail(): Flow<String> =
        context.dataStore.data.map { prefs -> prefs[emailKey] ?: "" }

    suspend fun saveNotifications(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[notificationsKey] = enabled }
    }

    fun getNotifications(): Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[notificationsKey] ?: true }

    suspend fun saveDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[darkThemeKey] = enabled }
    }

    fun getDarkTheme(): Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[darkThemeKey] ?: false }

    suspend fun saveBackupFilename(filename: String) {
        context.dataStore.edit { prefs -> prefs[backupFilenameKey] = filename }
    }

    fun getBackupFilename(): Flow<String> =
        context.dataStore.data.map { prefs -> prefs[backupFilenameKey] ?: "backup.txt" }

    suspend fun saveBackupUri(uri: String) {
        context.dataStore.edit { prefs -> prefs[backupUriKey] = uri }
    }

    fun getBackupUri(): Flow<String?> =
        context.dataStore.data.map { prefs -> prefs[backupUriKey] }
}
