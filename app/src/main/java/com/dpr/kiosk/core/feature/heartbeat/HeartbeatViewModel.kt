package com.dpr.kiosk.feature.heartbeat

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpr.kiosk.core.network.model.HeartbeatRequest
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.data.repository.HeartbeatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.dpr.kiosk.core.device.DeviceResourceMonitor

class HeartbeatViewModel(
    application: Application
) : AndroidViewModel(application) {

    companion object {

        private const val HEARTBEAT_INTERVAL =
            30_000L
    }

    private val repository =
        HeartbeatRepository()

    private val secureStorage =
        SecureStorage(
            application.applicationContext
        )

    private val resourceMonitor =
        DeviceResourceMonitor(
            application.applicationContext
        )

    private var heartbeatJob: Job? = null

    var isOnline by mutableStateOf(false)
        private set

    var lastHeartbeatAt by mutableStateOf<String?>(null)
        private set

    var statusMessage by mutableStateOf(
        "Heartbeat belum dikirim."
    )
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun sendHeartbeat() {

        if (isLoading) {
            return
        }

        viewModelScope.launch {
            performHeartbeat()
        }
    }

    fun startAutomaticHeartbeat() {

        if (
            heartbeatJob?.isActive == true
        ) {
            return
        }

        heartbeatJob =
            viewModelScope.launch {

                while (isActive) {

                    performHeartbeat()

                    delay(
                        HEARTBEAT_INTERVAL
                    )
                }
            }
    }

    fun stopAutomaticHeartbeat() {

        heartbeatJob?.cancel()

        heartbeatJob = null
    }

    private suspend fun performHeartbeat() {

        val deviceUuid =
            secureStorage.getDeviceUuid()

        val accessToken =
            secureStorage.getAccessToken()

        if (
            deviceUuid.isNullOrBlank()
        ) {

            isOnline = false

            statusMessage =
                "Device UUID tidak ditemukan."

            return
        }

        if (
            accessToken.isNullOrBlank()
        ) {

            isOnline = false

            statusMessage =
                "Access Token tidak ditemukan."

            return
        }

        isLoading = true

        statusMessage =
            "Mengirim heartbeat..."


        try {

            val resourceInfo =
                resourceMonitor.getResourceInfo()

            val request =
                HeartbeatRequest(

                    deviceUuid =
                        deviceUuid,

                    accessToken =
                        accessToken,

                    ramUsed =
                        resourceInfo.ramUsed,

                    ramTotal =
                        resourceInfo.ramTotal,

                    storageUsed =
                        resourceInfo.storageUsed,

                    storageTotal =
                        resourceInfo.storageTotal
                )

            val response =
                repository.sendHeartbeat(
                    request = request
                )

            if (response.isSuccessful) {

                val body =
                    response.body()


                if (body == null) {

                    isOnline = false

                    statusMessage =
                        "Server tidak mengirimkan respons."

                    return
                }

                if (!body.success) {

                    isOnline = false

                    statusMessage =
                        body.message

                    return
                }

                isOnline = true

                lastHeartbeatAt =
                    body.data?.lastSeenAt

                statusMessage =
                    buildString {

                        append(
                            body.message
                        )

                        body.data?.let { data ->

                            append("\n\n")

                            append(
                                "Device ID: ${data.deviceId}"
                            )

                            append("\n")

                            append(
                                "Last Seen: ${data.lastSeenAt}"
                            )
                        }
                    }

            } else {

                isOnline = false

                val errorMessage =
                    try {

                        response.errorBody()
                            ?.string()
                            ?: "Tidak ada respons error dari server."

                    } catch (
                        exception: Exception
                    ) {

                        "Tidak dapat membaca respons error server."
                    }

                statusMessage =
                    "Heartbeat gagal.\n\n" +
                            "HTTP ${response.code()}\n\n" +
                            errorMessage
            }

        } catch (
            exception: Exception
        ) {

            isOnline = false

            statusMessage =
                exception.message
                    ?: "Terjadi kesalahan saat mengirim heartbeat."

        } finally {

            isLoading = false
        }
    }

    override fun onCleared() {

        super.onCleared()

        stopAutomaticHeartbeat()
    }
}