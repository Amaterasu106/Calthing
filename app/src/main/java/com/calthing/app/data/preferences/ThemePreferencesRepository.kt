package com.calthing.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calthing_preferences"
)

class ThemePreferencesRepository(private val context: Context) {
    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    }

    val isDarkMode: Flow<Boolean> = context.settingsDataStore.data.map { prefs ->
        prefs[Keys.IS_DARK_MODE] ?: true // Dark Mode is default
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_MODE] = enabled
        }
    }

    suspend fun toggleDarkMode() {
        context.settingsDataStore.edit { prefs ->
            val current = prefs[Keys.IS_DARK_MODE] ?: true
            prefs[Keys.IS_DARK_MODE] = !current
        }
    }
}
