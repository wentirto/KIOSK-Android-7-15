package com.dpr.kiosk.feature.remote

sealed interface RemoteCommandEvent {

    data class ReloadContent(
        val commandId: Long
    ) : RemoteCommandEvent

    data class CaptureScreen(
        val commandId: Long,
        val sessionId: Long
    ) : RemoteCommandEvent

    data class StartLiveScreen(
        val commandId: Long,
        val sessionId: Long
    ) : RemoteCommandEvent

    data class StopLiveScreen(
        val commandId: Long,
        val sessionId: Long
    ) : RemoteCommandEvent

    data class Home(
        val commandId: Long
    ) : RemoteCommandEvent

    data class Back(
        val commandId: Long
    ) : RemoteCommandEvent

    data class Recents(
        val commandId: Long
    ) : RemoteCommandEvent
}