package com.dpr.kiosk.feature.remote

sealed interface RemoteSessionState {

    data object Idle : RemoteSessionState

    data class Waiting(
        val sessionId: Long
    ) : RemoteSessionState

    data class Active(
        val sessionId: Long
    ) : RemoteSessionState

    data class Error(
        val message: String
    ) : RemoteSessionState
}