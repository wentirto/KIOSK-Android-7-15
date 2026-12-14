package com.dpr.kiosk.feature.remote.executor

sealed class CommandExecutionResult {
    data object Success :
        CommandExecutionResult()

    data object ReloadContent :
        CommandExecutionResult()

    data object RestartApp :
        CommandExecutionResult()

    data object CaptureScreen :
        CommandExecutionResult()

    data object StartLiveScreen :
        CommandExecutionResult()

    data object StopLiveScreen :
        CommandExecutionResult()

    data object Home : CommandExecutionResult()

    data object Back : CommandExecutionResult()

    data object Recents : CommandExecutionResult()

    data class Failure(
        val message: String
    ) : CommandExecutionResult()
}