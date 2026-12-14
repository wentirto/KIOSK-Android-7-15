package com.dpr.kiosk.core.screen

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalTime

class ScreenSleepScheduler(
    private val screenSleepController: ScreenSleepController,
    private val preferences: ScreenSleepPreferences,
    private val scope: CoroutineScope
) {

    companion object {
        private const val TAG = "ScreenSleepScheduler"

        private const val CHECK_INTERVAL_MS = 30_000L
    }

    private var schedulerJob: Job? = null

    fun start() {
        if (schedulerJob?.isActive == true) {
            return
        }

        schedulerJob = scope.launch {

            preferences.settings.collectLatest { settings ->

                Log.d(
                    TAG,
                    "Settings changed: " +
                            "enabled=${settings.enabled}, " +
                            "offTime=${settings.offTime}, " +
                            "onTime=${settings.onTime}"
                )

                while (true) {

                    if (settings.enabled) {
                        checkSchedule(settings)
                    } else {
                        if (screenSleepController.isSleeping()) {
                            Log.d(
                                TAG,
                                "Screen Sleep disabled -> SCREEN ON"
                            )

                            screenSleepController.screenOn()
                        }
                    }

                    delay(CHECK_INTERVAL_MS)
                }
            }
        }
    }

    fun stop() {
        schedulerJob?.cancel()
        schedulerJob = null
    }

    private fun checkSchedule(
        settings: ScreenSleepSettings
    ) {
        val offTime = parseTime(settings.offTime)
        val onTime = parseTime(settings.onTime)

        if (offTime == null || onTime == null) {
            Log.e(
                TAG,
                "Invalid schedule: " +
                        "offTime=${settings.offTime}, " +
                        "onTime=${settings.onTime}"
            )
            return
        }

        val now = LocalTime.now()

        val shouldSleep =
            if (offTime == onTime) {
                false
            } else if (offTime < onTime) {

                now >= offTime && now < onTime
            } else {

                now >= offTime || now < onTime
            }

        if (shouldSleep) {

            if (!screenSleepController.isSleeping()) {
                Log.d(
                    TAG,
                    "Schedule active -> SCREEN OFF"
                )

                screenSleepController.screenOff()
            }

        } else {

            if (screenSleepController.isSleeping()) {
                Log.d(
                    TAG,
                    "Schedule inactive -> SCREEN ON"
                )

                screenSleepController.screenOn()
            }
        }
    }

    private fun parseTime(
        value: String
    ): LocalTime? {
        return try {
            LocalTime.parse(value)
        } catch (e: Exception) {
            null
        }
    }
}