package com.dpr.kiosk.core.screen

data class ScreenSleepSettings(
    val enabled: Boolean = false,
    val offTime: String = "22:00",
    val onTime: String = "06:00"
)