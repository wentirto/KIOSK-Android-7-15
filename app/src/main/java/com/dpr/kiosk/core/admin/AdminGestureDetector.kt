package com.dpr.kiosk.core.admin

import android.os.SystemClock

class AdminGestureDetector(
    private val requiredTaps: Int = 5,
    private val maxDurationMs: Long = 3000L,
    private val onTriggered: () -> Unit
) {
    private var tapCount = 0
    private var firstTapTime = 0L
    fun onTap() {

        val now =
            SystemClock.elapsedRealtime()
        if (tapCount == 0) {

            firstTapTime = now
            tapCount = 1

            return
        }

        if (now - firstTapTime > maxDurationMs) {

            firstTapTime = now
            tapCount = 1

            return
        }

        tapCount++

        if (tapCount >= requiredTaps) {

            tapCount = 0
            firstTapTime = 0L

            onTriggered()
        }
    }
    fun reset() {

        tapCount = 0
        firstTapTime = 0L
    }
}