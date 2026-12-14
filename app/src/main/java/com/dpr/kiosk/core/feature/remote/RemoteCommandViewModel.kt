package com.dpr.kiosk.feature.remote

import android.app.Application
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpr.kiosk.core.network.model.RemoteCommandData
import com.dpr.kiosk.core.network.model.RemoteCommandResultRequest
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.data.repository.RemoteCommandRepository
import com.dpr.kiosk.data.repository.RemoteSessionRepository
import com.dpr.kiosk.feature.remote.executor.CommandExecutionResult
import com.dpr.kiosk.feature.remote.executor.RemoteCommandExecutor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import android.util.Log

class RemoteCommandViewModel(
    application: Application
) : AndroidViewModel(application) {

    companion object {

        private const val POLLING_INTERVAL =
            1_000L
    }

    private val repository =
        RemoteCommandRepository()

    private val sessionRepository =
        RemoteSessionRepository()

    private val secureStorage =
        SecureStorage(
            application.applicationContext
        )

    private val commandExecutor =
        RemoteCommandExecutor(
            context = application.applicationContext
        )

    private var pollingJob: Job? = null

    private val _commandEvent =
        MutableSharedFlow<RemoteCommandEvent>()

    val commandEvent:
            SharedFlow<RemoteCommandEvent> =
        _commandEvent.asSharedFlow()

    var sessionState by mutableStateOf<RemoteSessionState>(
        RemoteSessionState.Idle
    )
        private set

    var commandMessage by mutableStateOf(
        "Remote Command belum diperiksa."
    )
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun reportReloadExecuted(
        commandId: Long
    ) {

        viewModelScope.launch {

            sendCommandResult(
                commandId = commandId,

                status = "executed"
            )
        }
    }

    fun reportReloadFailed(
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

    fun reportCaptureScreenExecuted(
        commandId: Long
    ) {

        viewModelScope.launch {

            sendCommandResult(
                commandId = commandId,
                status = "executed"
            )
        }
    }

    fun reportCaptureScreenFailed(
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

    fun reportLiveScreenExecuted(
        commandId: Long
    ) {

        viewModelScope.launch {

            sendCommandResult(
                commandId = commandId,
                status = "executed"
            )
        }
    }

    fun reportLiveScreenFailed(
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

    fun reportHomeExecuted(
        commandId: Long
    ) {

        viewModelScope.launch {

            sendCommandResult(
                commandId = commandId,
                status = "executed"
            )
        }
    }

    fun reportHomeFailed(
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

    fun reportBackExecuted(
        commandId: Long
    ) {

        viewModelScope.launch {

            sendCommandResult(
                commandId = commandId,
                status = "executed"
            )
        }
    }

    fun reportBackFailed(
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

    fun reportRecentsExecuted(
        commandId: Long
    ) {

        viewModelScope.launch {

            sendCommandResult(
                commandId = commandId,
                status = "executed"
            )
        }
    }

    fun reportRecentsFailed(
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

    fun startAutomaticCommandPolling() {
        Log.d(
            "RemoteCommand",
            "startAutomaticCommandPolling() dipanggil"
        )
        /*
         * Jangan membuat polling baru apabila
         * polling sebelumnya masih berjalan.
         */
        if (pollingJob?.isActive == true) {
            return
        }

        pollingJob =
            viewModelScope.launch {

                commandMessage =
                    "Automatic Remote Command aktif."

                while (isActive) {

                    performCheckPendingCommand()

                    /*
                     * Tunggu sebelum melakukan
                     * polling berikutnya.
                     */
                    delay(
                        POLLING_INTERVAL
                    )
                }
            }
    }

    fun stopAutomaticCommandPolling() {

        pollingJob?.cancel()

        pollingJob = null

        commandMessage =
            "Automatic Remote Command dihentikan."
    }

    fun checkPendingCommand() {

        if (isLoading) {
            return
        }

        viewModelScope.launch {

            performCheckPendingCommand()
        }
    }

    private suspend fun performCheckPendingCommand() {
        Log.d(
            "RemoteCommand",
            "performCheckPendingCommand() dijalankan"
        )

        if (isLoading) {
            return
        }

        val accessToken =
            secureStorage.getAccessToken()

        Log.d(
            "RemoteCommand",
            "Access Token tersedia: ${!accessToken.isNullOrBlank()}"
        )

        if (accessToken.isNullOrBlank()) {

            commandMessage =
                "Access Token tidak ditemukan."

            return
        }

        isLoading = true

        try {

            val sessionResponse =
                sessionRepository.getActiveSession(
                    accessToken = accessToken
                )

            Log.d(
                "RemoteCommand",
                "Remote Session Response: " +
                        "HTTP ${sessionResponse.code()} " +
                        "Success: ${sessionResponse.isSuccessful}"
            )

            if (!sessionResponse.isSuccessful) {

                commandMessage =
                    "Gagal mengambil Remote Session.\n\n" +
                            "HTTP ${sessionResponse.code()}"

                return
            }

            val sessionBody =
                sessionResponse.body()

            Log.d(
                "RemoteCommand",
                "Remote Session Body: $sessionBody"
            )

            if (sessionBody == null) {

                commandMessage =
                    "Server tidak mengirimkan respons Remote Session."

                return
            }

            if (!sessionBody.success) {

                commandMessage =
                    sessionBody.message

                return
            }

            val sessionData =
                sessionBody.data

            if (sessionData == null) {

                sessionState =
                    RemoteSessionState.Idle

                commandMessage =
                    sessionBody.message

                return
            }

            val sessionId =
                sessionData.sessionId

            val sessionStatus =
                sessionData.status

            when (sessionStatus) {

                "waiting" -> {

                    sessionState =
                        RemoteSessionState.Waiting(
                            sessionId = sessionId
                        )
                }

                "active" -> {

                    sessionState =
                        RemoteSessionState.Active(
                            sessionId = sessionId
                        )
                }

                else -> {

                    sessionState =
                        RemoteSessionState.Error(
                            message =
                                "Status Remote Session tidak dikenali: $sessionStatus"
                        )
                }
            }

            val sessionReady =
                activateRemoteSessionIfNeeded(
                    sessionId = sessionId,
                    sessionStatus = sessionStatus,
                    accessToken = accessToken
                )

            if (!sessionReady) {
                return
            }

            val commandResponse =
                repository.getPendingCommand(
                    sessionId = sessionId,
                    accessToken = accessToken
                )

            Log.d(
                "RemoteCommand",
                "Mengambil pending command untuk Session ID: $sessionId"
            )

            if (!commandResponse.isSuccessful) {

                commandMessage =
                    "Gagal mengambil Remote Command.\n\n" +
                            "HTTP ${commandResponse.code()}"

                return
            }

            val commandBody =
                commandResponse.body()

            Log.d(
                "RemoteCommand",
                "Pending Command Body: $commandBody"
            )

            if (commandBody == null) {

                commandMessage =
                    "Server tidak mengirimkan respons Remote Command."

                return
            }

            if (!commandBody.success) {

                commandMessage =
                    commandBody.message

                return
            }

            val commandData =
                commandBody.data

            Log.d(
                "RemoteCommand",
                "Command Data: $commandData"
            )

            if (commandData == null) {

                commandMessage =
                    "Remote Agent aktif.\n\n" +
                            "Menunggu Remote Command..."

                return
            }

            commandMessage =
                "Remote Command ditemukan.\n\n" +
                        "Command ID: ${commandData.commandId}\n" +
                        "Command: ${commandData.command}\n" +
                        "Status: ${commandData.status}"


            val confirmed =
                confirmCommand(
                    commandId = commandData.commandId,
                    accessToken = accessToken
                )

            if (!confirmed) {
                return
            }

            val processing =
                markCommandProcessing(
                    commandId = commandData.commandId,
                    accessToken = accessToken
                )

            if (!processing) {
                return
            }

            Log.d(
                "RemoteCommand",
                "Memulai executeCommand(): ${commandData.command}"
            )

            executeCommand(
                commandData = commandData,
                sessionId = sessionId
            )

        } catch (exception: Exception) {

            commandMessage =
                exception.message
                    ?: "Terjadi kesalahan saat memeriksa Remote Command."

        } finally {

            isLoading = false
        }
    }

    private suspend fun activateRemoteSessionIfNeeded(
        sessionId: Long,
        sessionStatus: String,
        accessToken: String
    ): Boolean {

        if (sessionStatus == "active") {
            return true
        }

        if (sessionStatus != "waiting") {

            commandMessage =
                "Remote Session tidak dapat digunakan.\n\n" +
                        "Session ID: $sessionId\n" +
                        "Status: $sessionStatus"

            return false
        }

        commandMessage =
            "Remote Session ditemukan.\n\n" +
                    "Session ID: $sessionId\n" +
                    "Status: waiting\n\n" +
                    "Mengaktifkan Remote Session..."

        val activateResponse =
            sessionRepository.activateRemoteSession(
                sessionId = sessionId,
                accessToken = accessToken
            )

        if (!activateResponse.isSuccessful) {

            commandMessage =
                "Gagal mengaktifkan Remote Session.\n\n" +
                        "HTTP ${activateResponse.code()}"

            return false
        }

        val activateBody =
            activateResponse.body()

        if (activateBody == null) {

            commandMessage =
                "Server tidak mengirimkan respons aktivasi Remote Session."

            return false
        }

        if (!activateBody.success) {

            commandMessage =
                activateBody.message

            return false
        }

        val activatedSession =
            activateBody.data

        if (activatedSession == null) {

            commandMessage =
                "Data Remote Session tidak ditemukan setelah aktivasi."

            return false
        }

        if (activatedSession.status != "active") {

            sessionState =
                RemoteSessionState.Error(
                    message =
                        "Aktivasi Remote Session gagal.\n\n" +
                                "Session ID: ${activatedSession.sessionId}\n" +
                                "Status: ${activatedSession.status}"
                )

            commandMessage =
                "Remote Session belum aktif.\n\n" +
                        "Session ID: ${activatedSession.sessionId}\n" +
                        "Status: ${activatedSession.status}"

            return false
        }

        sessionState =
            RemoteSessionState.Active(
                sessionId =
                    activatedSession.sessionId
            )

        commandMessage =
            "Remote Session aktif.\n\n" +
                    "Session ID: ${activatedSession.sessionId}\n" +
                    "Status: ${activatedSession.status}"

        return true
    }

    private suspend fun confirmCommand(
        commandId: Long,
        accessToken: String
    ): Boolean {

        val confirmResponse =
            repository.confirmCommand(
                commandId = commandId,
                accessToken = accessToken
            )

        if (!confirmResponse.isSuccessful) {

            commandMessage =
                "Gagal mengonfirmasi Remote Command.\n\n" +
                        "Command ID: $commandId\n" +
                        "HTTP ${confirmResponse.code()}"

            return false
        }

        val confirmBody =
            confirmResponse.body()

        if (confirmBody == null) {

            commandMessage =
                "Server tidak mengirimkan respons konfirmasi Remote Command."

            return false
        }

        if (!confirmBody.success) {

            commandMessage =
                confirmBody.message
                    ?: "Remote Command gagal dikonfirmasi."

            return false
        }

        commandMessage =
            "Remote Command diterima.\n\n" +
                    "Command ID: $commandId\n" +
                    "Status: ${confirmBody.data?.status ?: "received"}"

        return true
    }

    private suspend fun markCommandProcessing(
        commandId: Long,
        accessToken: String
    ): Boolean {

        val processingResponse =
            repository.markCommandProcessing(
                commandId = commandId,
                accessToken = accessToken
            )

        Log.d(
            "RemoteCommand",
            "markCommandProcessing HTTP: ${processingResponse.code()}"
        )

        Log.d(
            "RemoteCommand",
            "markCommandProcessing successful: ${processingResponse.isSuccessful}"
        )

        Log.d(
            "RemoteCommand",
            "markCommandProcessing body: ${processingResponse.body()}"
        )

        if (!processingResponse.isSuccessful) {

            commandMessage =
                "Gagal mengubah status Remote Command menjadi processing.\n\n" +
                        "Command ID: $commandId\n" +
                        "HTTP ${processingResponse.code()}"

            return false
        }

        val processingBody =
            processingResponse.body()

        if (processingBody == null) {

            commandMessage =
                "Server tidak mengirimkan respons processing Remote Command."

            return false
        }

        if (!processingBody.success) {

            commandMessage =
                processingBody.message
                    ?: "Remote Command gagal diproses."

            return false
        }

        commandMessage =
            "Remote Command sedang diproses.\n\n" +
                    "Command ID: $commandId\n" +
                    "Status: ${processingBody.data?.status ?: "processing"}"

        return true
    }

    private suspend fun executeCommand(
        commandData: RemoteCommandData,
        sessionId: Long
    ) {

        try {

            commandMessage =
                "Menjalankan Remote Command...\n\n" +
                        "Command ID: ${commandData.commandId}\n" +
                        "Command: ${commandData.command}"

            val executionResult =
                commandExecutor.execute(
                    command = commandData.command
                )

            when (executionResult) {

                is CommandExecutionResult.Success -> {

                    sendCommandResult(
                        commandId = commandData.commandId,
                        status = "executed"
                    )
                }

                is CommandExecutionResult.ReloadContent -> {

                    android.util.Log.d(
                        "RemoteCommand",
                        "Mengirim event ReloadContent ke KioskHomeScreen"
                    )

                    _commandEvent.emit(
                        RemoteCommandEvent.ReloadContent(
                            commandId = commandData.commandId
                        )
                    )
                }

                is CommandExecutionResult.RestartApp -> {

                    val reportSuccess =
                        sendCommandResult(
                            commandId = commandData.commandId,
                            status = "executed"
                        )

                    if (reportSuccess) {

                        restartApplication()
                    }
                }

                is CommandExecutionResult.CaptureScreen -> {

                    android.util.Log.d(
                        "RemoteCommand",
                        "Mengirim event CaptureScreen ke KioskHomeScreen"
                    )

                    _commandEvent.emit(
                        RemoteCommandEvent.CaptureScreen(
                            commandId = commandData.commandId,
                            sessionId = sessionId
                        )
                    )
                }

                is CommandExecutionResult.StartLiveScreen -> {

                    Log.d(
                        "RemoteLive",
                        "Mengirim event StartLiveScreen ke KioskHomeScreen. " +
                                "Command ID=${commandData.commandId}, " +
                                "Session ID=$sessionId"
                    )

                    _commandEvent.emit(
                        RemoteCommandEvent.StartLiveScreen(
                            commandId = commandData.commandId,
                            sessionId = sessionId
                        )
                    )
                }

                is CommandExecutionResult.StopLiveScreen -> {

                    Log.d(
                        "RemoteLive",
                        "Mengirim event StopLiveScreen ke KioskHomeScreen. " +
                                "Command ID=${commandData.commandId}, " +
                                "Session ID=$sessionId"
                    )

                    _commandEvent.emit(
                        RemoteCommandEvent.StopLiveScreen(
                            commandId = commandData.commandId,
                            sessionId = sessionId
                        )
                    )
                }

                is CommandExecutionResult.Home -> {

                    Log.d(
                        "RemoteCommand",
                        "Mengirim event Home ke KioskHomeScreen"
                    )

                    _commandEvent.emit(
                        RemoteCommandEvent.Home(
                            commandId = commandData.commandId
                        )
                    )
                }

                is CommandExecutionResult.Back -> {

                    Log.d(
                        "RemoteCommand",
                        "Mengirim event Back ke KioskHomeScreen"
                    )

                    _commandEvent.emit(
                        RemoteCommandEvent.Back(
                            commandId = commandData.commandId
                        )
                    )
                }

                is CommandExecutionResult.Recents -> {

                    Log.d(
                        "RemoteCommand",
                        "Mengirim event Recents ke KioskHomeScreen"
                    )

                    _commandEvent.emit(
                        RemoteCommandEvent.Recents(
                            commandId = commandData.commandId
                        )
                    )
                }

                is CommandExecutionResult.Failure -> {

                    sendCommandResult(
                        commandId = commandData.commandId,
                        status = "failed",
                        errorMessage = executionResult.message
                    )
                }
            }

        } catch (exception: Exception) {

            try {

                sendCommandResult(
                    commandId =
                        commandData.commandId,

                    status =
                        "failed",

                    errorMessage =
                        exception.message
                            ?: "Terjadi kesalahan ketika menjalankan command."
                )

            } catch (_: Exception) {

                commandMessage =
                    "Gagal menjalankan dan melaporkan Remote Command."
            }
        }
    }

    private fun restartApplication() {

        Log.d(
            "RemoteCommand",
            "restartApplication() dipanggil"
        )

        val context =
            getApplication<Application>()
                .applicationContext

        val packageManager =
            context.packageManager

        val restartIntent =
            packageManager
                .getLaunchIntentForPackage(
                    context.packageName
                )

        if (restartIntent == null) {

            Log.e(
                "RemoteCommand",
                "Gagal mendapatkan LaunchIntent untuk aplikasi"
            )

            commandMessage =
                "Gagal membuat Intent untuk restart aplikasi."

            return
        }

        Log.d(
            "RemoteCommand",
            "LaunchIntent berhasil dibuat"
        )

        restartIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        )

        Log.d(
            "RemoteCommand",
            "Menjalankan Activity utama aplikasi"
        )

        context.startActivity(
            restartIntent
        )

        Log.d(
            "RemoteCommand",
            "Menghentikan process aplikasi lama"
        )

        android.os.Process.killProcess(
            android.os.Process.myPid()
        )
    }

    private suspend fun sendCommandResult(
        commandId: Long,
        status: String,
        errorMessage: String? = null
    ): Boolean {

        val accessToken =
            secureStorage.getAccessToken()

        if (accessToken.isNullOrBlank()) {

            commandMessage =
                "Access Token tidak ditemukan."

            return false
        }

        val request =
            RemoteCommandResultRequest(
                status = status,
                errorMessage = errorMessage,
                accessToken = accessToken
            )

        val resultResponse =
            repository.sendCommandResult(
                commandId = commandId,
                request = request
            )

        if (!resultResponse.isSuccessful) {

            commandMessage =
                "Gagal mengirim hasil Remote Command.\n\n" +
                        "HTTP ${resultResponse.code()}"

            return false
        }

        val resultBody =
            resultResponse.body()

        if (resultBody == null) {

            commandMessage =
                "Server tidak mengirimkan respons hasil command."

            return false
        }

        if (!resultBody.success) {

            commandMessage =
                resultBody.message

            return false
        }

        commandMessage =
            "Remote Command berhasil dijalankan.\n\n" +
                    "Command ID: $commandId\n" +
                    "Status: $status\n\n" +
                    resultBody.message

        return true
    }

    override fun onCleared() {

        super.onCleared()

        stopAutomaticCommandPolling()
    }
}
