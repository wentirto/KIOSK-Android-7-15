package com.dpr.kiosk.feature.remote.executor

import android.content.Context
import android.util.Log

class RemoteCommandExecutor(
    private val context: Context
) {

    suspend fun execute(
        command: String
    ): CommandExecutionResult {

        Log.d(
            "RemoteCommand",
            "RemoteCommandExecutor.execute(): $command"
        )

        return try {

            when (command) {

                "reload" -> {

                    Log.d(
                        "RemoteCommand",
                        "Menjalankan command RELOAD"
                    )

                    executeReload()
                }

                "restart_app" -> {

                    Log.d(
                        "RemoteCommand",
                        "Menjalankan command RESTART_APP"
                    )

                    executeRestartApp()
                }

                "capture_screen" -> {

                    Log.d(
                        "RemoteCommand",
                        "Menjalankan command CAPTURE_SCREEN"
                    )

                    executeCaptureScreen()
                }

                "start_live_screen" -> {

                    Log.d(
                        "RemoteCommand",
                        "Menjalankan command START_LIVE_SCREEN"
                    )

                    executeStartLiveScreen()
                }

                "stop_live_screen" -> {

                    Log.d(
                        "RemoteCommand",
                        "Menjalankan command STOP_LIVE_SCREEN"
                    )

                    executeStopLiveScreen()
                }

                "home" -> {

                    Log.d(
                        "RemoteCommand",
                        "Menjalankan command HOME"
                    )

                    executeHome()
                }

                "back" -> {

                    Log.d(
                        "RemoteCommand",
                        "Menjalankan command BACK"
                    )

                    executeBack()
                }

                "recents" -> {

                    Log.d(
                        "RemoteCommand",
                        "Menjalankan command RECENTS"
                    )

                    executeRecents()
                }

                "reboot_device" -> {

                    CommandExecutionResult.Failure(
                        "Command reboot_device belum diimplementasikan."
                    )
                }

                "shutdown_device" -> {

                    CommandExecutionResult.Failure(
                        "Command shutdown_device belum diimplementasikan."
                    )
                }

                else -> {

                    CommandExecutionResult.Failure(
                        "Remote Command tidak dikenali: $command"
                    )
                }
            }

        } catch (exception: Exception) {

            Log.e(
                "RemoteCommand",
                "Error menjalankan command",
                exception
            )

            CommandExecutionResult.Failure(
                exception.message
                    ?: "Terjadi kesalahan saat menjalankan Remote Command."
            )
        }
    }

    private fun executeReload():
            CommandExecutionResult {

        Log.d(
            "RemoteCommand",
            "executeReload(): mengembalikan ReloadContent"
        )

        return CommandExecutionResult.ReloadContent
    }

    private fun executeRestartApp():
            CommandExecutionResult {

        return CommandExecutionResult.RestartApp
    }

    private fun executeCaptureScreen():
            CommandExecutionResult {

        Log.d(
            "RemoteCommand",
            "executeCaptureScreen(): mengembalikan CaptureScreen"
        )

        return CommandExecutionResult.CaptureScreen
    }

    private fun executeStartLiveScreen():
            CommandExecutionResult {

        Log.d(
            "RemoteCommand",
            "executeStartLiveScreen(): " +
                    "mengembalikan StartLiveScreen"
        )

        return CommandExecutionResult.StartLiveScreen
    }

    private fun executeStopLiveScreen():
            CommandExecutionResult {

        Log.d(
            "RemoteCommand",
            "executeStopLiveScreen(): " +
                    "mengembalikan StopLiveScreen"
        )

        return CommandExecutionResult.StopLiveScreen
    }

    private fun executeHome():
            CommandExecutionResult {

        Log.d(
            "RemoteCommand",
            "executeHome(): mengembalikan Home"
        )

        return CommandExecutionResult.Home
    }

    private fun executeBack():
            CommandExecutionResult {

        Log.d(
            "RemoteCommand",
            "executeBack(): mengembalikan Back"
        )

        return CommandExecutionResult.Back
    }

    private fun executeRecents():
            CommandExecutionResult {

        Log.d(
            "RemoteCommand",
            "executeRecents(): mengembalikan Recents"
        )

        return CommandExecutionResult.Recents
    }
}