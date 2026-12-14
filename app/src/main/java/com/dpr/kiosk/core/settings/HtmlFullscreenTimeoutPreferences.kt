package com.dpr.kiosk.core.settings

import android.content.Context

class HtmlFullscreenTimeoutPreferences(
    context: Context
) {

    companion object {

        private const val PREF_NAME =
            "html_fullscreen_preferences"

        private const val KEY_TIMEOUT_SECONDS =
            "html_fullscreen_timeout_seconds"

        const val DEFAULT_TIMEOUT_SECONDS = 15

        const val MIN_TIMEOUT_SECONDS = 5

        const val MAX_TIMEOUT_SECONDS = 3600
    }

    private val preferences =
        context.applicationContext.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    fun getTimeoutSeconds(): Int {
        return preferences.getInt(
            KEY_TIMEOUT_SECONDS,
            DEFAULT_TIMEOUT_SECONDS
        )
    }

    fun getTimeoutMillis(): Long {
        return getTimeoutSeconds() * 1000L
    }

    fun setTimeoutSeconds(
        seconds: Int
    ) {

        val value =
            seconds.coerceIn(
                MIN_TIMEOUT_SECONDS,
                MAX_TIMEOUT_SECONDS
            )

        preferences.edit()
            .putInt(
                KEY_TIMEOUT_SECONDS,
                value
            )
            .apply()
    }
}