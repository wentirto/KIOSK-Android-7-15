package com.dpr.kiosk.core.screen

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.screenSleepDataStore by preferencesDataStore(
    name = "screen_sleep_preferences"
)

class ScreenSleepPreferences(
    private val context: Context
) {

    companion object {
        private val ENABLED_KEY =
            booleanPreferencesKey("screen_sleep_enabled")

        private val OFF_TIME_KEY =
            stringPreferencesKey("screen_sleep_off_time")

        private val ON_TIME_KEY =
            stringPreferencesKey("screen_sleep_on_time")
    }

    val settings: Flow<ScreenSleepSettings> =
        context.screenSleepDataStore.data.map { preferences ->

            ScreenSleepSettings(
                enabled = preferences[ENABLED_KEY] ?: false,
                offTime = preferences[OFF_TIME_KEY] ?: "22:00",
                onTime = preferences[ON_TIME_KEY] ?: "06:00"
            )
        }

    suspend fun saveSettings(
        settings: ScreenSleepSettings
    ) {
        context.screenSleepDataStore.edit { preferences ->

            preferences[ENABLED_KEY] = settings.enabled
            preferences[OFF_TIME_KEY] = settings.offTime
            preferences[ON_TIME_KEY] = settings.onTime
        }
    }
}