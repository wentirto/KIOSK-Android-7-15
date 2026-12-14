package com.dpr.kiosk.core.screen

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpr.kiosk.core.screen.ScreenSleepPreferences
import com.dpr.kiosk.core.screen.ScreenSleepSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScreenSleepSettingsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val preferences =
        ScreenSleepPreferences(application.applicationContext)

    val settings: StateFlow<ScreenSleepSettings> =
        preferences.settings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ScreenSleepSettings()
        )

    fun saveSettings(
        settings: ScreenSleepSettings
    ) {
        viewModelScope.launch {
            preferences.saveSettings(settings)
        }
    }
}