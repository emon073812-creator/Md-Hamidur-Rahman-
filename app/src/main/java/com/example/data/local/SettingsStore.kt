package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "madrasah_settings")

data class AppSettings(
    val madrasahName: String = DEFAULT_MADRASAH_NAME,
    val adminPin: String = DEFAULT_ADMIN_PIN,
    val googleSheetUrl: String = "",
    val isSeeded: Boolean = false
) {
    companion object {
        const val DEFAULT_MADRASAH_NAME = "দারুল উলুম মাদ্রাসা"
        const val DEFAULT_ADMIN_PIN = "1234"
    }
}

class SettingsStore(private val context: Context) {
    private object Keys {
        val MADRASAH_NAME = stringPreferencesKey("madrasah_name")
        val ADMIN_PIN = stringPreferencesKey("admin_pin")
        val GOOGLE_SHEET_URL = stringPreferencesKey("google_sheet_url")
        val IS_SEEDED = booleanPreferencesKey("is_seeded")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            madrasahName = prefs[Keys.MADRASAH_NAME]?.takeIf { it.isNotBlank() }
                ?: AppSettings.DEFAULT_MADRASAH_NAME,
            adminPin = prefs[Keys.ADMIN_PIN]?.takeIf { it.length == 4 }
                ?: AppSettings.DEFAULT_ADMIN_PIN,
            googleSheetUrl = prefs[Keys.GOOGLE_SHEET_URL] ?: "",
            isSeeded = prefs[Keys.IS_SEEDED] ?: false
        )
    }

    suspend fun getCurrentSettings(): AppSettings = settingsFlow.first()

    suspend fun updateMadrasahName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            context.dataStore.edit { it[Keys.MADRASAH_NAME] = trimmed }
        }
    }

    suspend fun updateAdminPin(pin: String) {
        if (pin.length == 4 && pin.all { it.isDigit() }) {
            context.dataStore.edit { it[Keys.ADMIN_PIN] = pin }
        }
    }

    suspend fun updateGoogleSheetUrl(url: String) {
        context.dataStore.edit { it[Keys.GOOGLE_SHEET_URL] = url.trim() }
    }

    suspend fun markSeeded() {
        context.dataStore.edit { it[Keys.IS_SEEDED] = true }
    }
}
