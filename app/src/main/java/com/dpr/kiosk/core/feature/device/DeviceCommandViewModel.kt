package com.dpr.kiosk.feature.device

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.data.repository.DeviceCommandRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import com.dpr.kiosk.core.device.DprAccessibilityService

class DeviceCommandViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val secureStorage =
        SecureStorage(
            application.applicationContext
        )

    private val repository =
        DeviceCommandRepository()

    private val _commandEvent =
        MutableSharedFlow<DeviceCommandEvent>()

    val commandEvent:
            SharedFlow<DeviceCommandEvent> =
        _commandEvent.asSharedFlow()

    private var pollingJob: Job? = null

    companion object {

        private const val POLLING_INTERVAL =
            5_000L
    }

    fun startAutomaticCommandPolling() {

        if (pollingJob?.isActive == true) {
            return
        }

        pollingJob =
            viewModelScope.launch {

                while (true) {

                    checkPendingCommand()

                    delay(
                        POLLING_INTERVAL
                    )
                }
            }
    }

    fun stopAutomaticCommandPolling() {

        pollingJob?.cancel()

        pollingJob = null
    }

    private suspend fun checkPendingCommand() {

        val accessToken =
            secureStorage.getAccessToken()

        if (accessToken.isNullOrBlank()) {
            return
        }

        try {

            val response =
                repository.getPendingCommand(
                    accessToken = accessToken
                )

            if (! response.isSuccessful) {
                return
            }

            val body =
                response.body()
                    ?: return

            if (! body.success) {
                return
            }

            val commandData =
                body.data
                    ?: return

            when (commandData.command) {

                "refresh_content" -> {

                    _commandEvent.emit(
                        DeviceCommandEvent.RefreshContent(
                            commandId =
                                commandData.command_id
                        )
                    )
                }

                "ping" -> {

                    reportCommandExecuted(
                        commandId =
                            commandData.command_id
                    )
                }

                "back" -> {

                    val success =
                        DprAccessibilityService.goBack()

                    if (success) {

                        reportCommandExecuted(
                            commandId =
                                commandData.command_id
                        )

                    } else {

                        reportCommandFailed(
                            commandId =
                                commandData.command_id,
                            errorMessage =
                                "Accessibility Service tidak aktif."
                        )
                    }
                }

                "home" -> {

                    val success =
                        DprAccessibilityService.goHome()

                    if (success) {

                        reportCommandExecuted(
                            commandId =
                                commandData.command_id
                        )

                    } else {

                        reportCommandFailed(
                            commandId =
                                commandData.command_id,
                            errorMessage =
                                "Accessibility Service tidak aktif."
                        )
                    }
                }

                "recents" -> {

                    val success =
                        DprAccessibilityService.goRecents()

                    if (success) {

                        reportCommandExecuted(
                            commandId =
                                commandData.command_id
                        )

                    } else {

                        reportCommandFailed(
                            commandId =
                                commandData.command_id,
                            errorMessage =
                                "Accessibility Service tidak aktif."
                        )
                    }
                }
            }

        } catch (_: Exception) {

        }
    }

    fun reportCommandExecuted(
        commandId: Long
    ) {

        viewModelScope.launch {

            sendCommandResult(
                commandId = commandId,
                status = "executed"
            )
        }
    }

    fun reportCommandFailed(
        commandId: Long,
        errorMessage: String
    ) {

        viewModelScope.launch {

            sendCommandResult(
                commandId = commandId,
                status = "failed",
                errorMessage = errorMessage
            )
        }
    }

    private suspend fun sendCommandResult(
        commandId: Long,
        status: String,
        errorMessage: String? = null
    ) {

        val accessToken =
            secureStorage.getAccessToken()

        if (accessToken.isNullOrBlank()) {
            return
        }

        try {

            repository.sendCommandResult(
                commandId = commandId,
                accessToken = accessToken,
                status = status,
                errorMessage = errorMessage
            )

        } catch (_: Exception) {

        }
    }
}