package com.dpr.kiosk.feature.remote

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.data.repository.RemoteSessionRepository
import com.dpr.kiosk.feature.remote.screen.RemoteScreenCaptureManager
import com.dpr.kiosk.feature.remote.webrtc.WebRtcManager

import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch


class RemoteSessionViewModel(
    application: Application
) : AndroidViewModel(application) {

    companion object {

        private const val TAG =
            "RemoteSessionViewModel"

        private const val SESSION_CHECK_INTERVAL =
            5_000L
    }

    private val repository =
        RemoteSessionRepository()

    private val secureStorage =
        SecureStorage(application)

    private var remoteScreenCaptureManager:
            RemoteScreenCaptureManager? = null

    fun setRemoteScreenCaptureManager(
        manager: RemoteScreenCaptureManager
    ) {

        remoteScreenCaptureManager =
            manager

        android.util.Log.d(
            TAG,
            "RemoteScreenCaptureManager instance diterima."
        )
    }

    private var webRtcManager:
            WebRtcManager? = null

    private var webRtcManagerSessionId:
            Long? = null

    private var sessionMonitoringJob:
            Job? = null

    private var webRtcStartingSessionId:
            Long? = null

    private var webRtcActiveSessionId:
            Long? = null

    private val _sessionState =
        MutableStateFlow<RemoteSessionState>(
            RemoteSessionState.Idle
        )

    val sessionState:
            StateFlow<RemoteSessionState> =
        _sessionState.asStateFlow()

    private val _mediaProjectionPermissionRequired =
        MutableStateFlow(false)

    val mediaProjectionPermissionRequired:
            StateFlow<Boolean> =
        _mediaProjectionPermissionRequired
            .asStateFlow()

    fun startSessionMonitoring() {

        android.util.Log.d(
            TAG,
            "startSessionMonitoring() dipanggil."
        )

        if (
            sessionMonitoringJob?.isActive == true
        ) {

            android.util.Log.d(
                TAG,
                "Session monitoring sudah aktif."
            )

            return
        }

        sessionMonitoringJob =
            viewModelScope.launch {

                android.util.Log.d(
                    TAG,
                    "Session monitoring job dimulai."
                )

                while (isActive) {

                    checkRemoteSession()

                    delay(
                        SESSION_CHECK_INTERVAL
                    )
                }
            }
    }

    fun stopSessionMonitoring() {

        sessionMonitoringJob?.cancel()

        sessionMonitoringJob = null
    }

    fun onMediaProjectionPermissionGranted() {

        android.util.Log.d(
            TAG,
            "MediaProjection permission berhasil diberikan."
        )

        _mediaProjectionPermissionRequired.value =
            false
    }

    fun resetMediaProjectionPermissionRequest() {

        android.util.Log.d(
            TAG,
            "Status permintaan MediaProjection di-reset."
        )

        _mediaProjectionPermissionRequired.value =
            false

        webRtcStartingSessionId = null
    }

    private suspend fun checkRemoteSession() {

        android.util.Log.d(
            TAG,
            "Memeriksa Remote Session..."
        )

        try {

            val accessToken =
                secureStorage.getAccessToken()

            if (
                accessToken.isNullOrBlank()
            ) {

                _sessionState.value =
                    RemoteSessionState.Error(
                        "Access token perangkat tidak ditemukan."
                    )

                return
            }

            val response =
                repository.getActiveSession(
                    accessToken =
                        accessToken
                )

            if (
                !response.isSuccessful
            ) {

                _sessionState.value =
                    RemoteSessionState.Error(
                        "Gagal mengambil Remote Session."
                    )

                return
            }

            val body =
                response.body()

            if (
                body == null
            ) {

                _sessionState.value =
                    RemoteSessionState.Error(
                        "Response Remote Session kosong."
                    )

                return
            }

            if (
                !body.success
            ) {

                _sessionState.value =
                    RemoteSessionState.Error(
                        body.message
                    )

                return
            }

            val session =
                body.data

            android.util.Log.d(
                TAG,
                "Remote Session response: " +
                        "success=${body.success}, " +
                        "sessionId=${session?.sessionId}, " +
                        "status=${session?.status}"
            )

            if (
                session == null
            ) {

                _sessionState.value =
                    RemoteSessionState.Idle

                resetWebRtcState()

                return
            }

            when (
                session.status
            ) {

                "waiting" -> {

                    _sessionState.value =
                        RemoteSessionState.Waiting(
                            sessionId =
                                session.sessionId
                        )

                    activateSession(
                        sessionId =
                            session.sessionId,

                        accessToken =
                            accessToken
                    )
                }

                "active" -> {

                    android.util.Log.d(
                        TAG,
                        "Remote Session ACTIVE: " +
                                "sessionId=${session.sessionId}"
                    )

                    _sessionState.value =
                        RemoteSessionState.Active(
                            sessionId =
                                session.sessionId
                        )

                    startWebRtcIfNeeded(
                        sessionId =
                            session.sessionId,

                        accessToken =
                            accessToken
                    )
                }

                else -> {

                    _sessionState.value =
                        RemoteSessionState.Idle

                    resetWebRtcState()
                }
            }

        } catch (
            exception: Exception
        ) {

            _sessionState.value =
                RemoteSessionState.Error(
                    exception.message
                        ?: "Terjadi kesalahan saat memeriksa Remote Session."
                )
        }
    }

    private fun resetWebRtcState() {

        android.util.Log.d(
            TAG,
            "================================================"
        )

        android.util.Log.d(
            TAG,
            "resetWebRtcState()"
        )

        webRtcStartingSessionId =
            null

        webRtcActiveSessionId =
            null

        webRtcManagerSessionId =
            null

        _mediaProjectionPermissionRequired.value =
            false

        webRtcManager
            ?.closeRemoteSession()

        android.util.Log.d(
            TAG,
            "WebRtcManager tetap dipertahankan."
        )

        android.util.Log.d(
            TAG,
            "MediaProjection tetap dipertahankan."
        )

        android.util.Log.d(
            TAG,
            "Screen capture tetap dipertahankan."
        )

        android.util.Log.d(
            TAG,
            "================================================"
        )
    }

    private fun startWebRtcIfNeeded(
        sessionId: Long,
        accessToken: String
    ) {

        if (
            webRtcActiveSessionId ==
            sessionId
        ) {

            return
        }

        if (
            webRtcStartingSessionId ==
            sessionId
        ) {

            return
        }

        if (
            webRtcManagerSessionId != null &&
            webRtcManagerSessionId != sessionId
        ) {

            android.util.Log.d(
                TAG,
                "================================================"
            )

            android.util.Log.d(
                TAG,
                "Session WebRTC berubah."
            )

            android.util.Log.d(
                TAG,
                "oldSession=$webRtcManagerSessionId"
            )

            android.util.Log.d(
                TAG,
                "newSession=$sessionId"
            )

            android.util.Log.d(
                TAG,
                "Menutup PeerConnection lama..."
            )

            webRtcManager
                ?.closeRemoteSession()

            webRtcManagerSessionId =
                null

            android.util.Log.d(
                TAG,
                "PeerConnection lama ditutup."
            )

            android.util.Log.d(
                TAG,
                "MediaProjection tetap aktif."
            )

            android.util.Log.d(
                TAG,
                "Screen capture tetap aktif."
            )

            android.util.Log.d(
                TAG,
                "================================================"
            )
        }

        webRtcStartingSessionId =
            sessionId

        viewModelScope.launch {

            processWebRtcOffer(
                sessionId =
                    sessionId,

                accessToken =
                    accessToken
            )
        }
    }

    private fun getOrCreateWebRtcManager():
            WebRtcManager? {

        val captureManager =
            remoteScreenCaptureManager

        if (
            captureManager == null
        ) {

            android.util.Log.e(
                TAG,
                "RemoteScreenCaptureManager belum diberikan."
            )

            return null
        }

        webRtcManager?.let {

            return it
        }

        val permissionData =
            captureManager
                .consumeMediaProjectionPermissionData()

        if (
            permissionData == null
        ) {

            android.util.Log.e(
                TAG,
                "MediaProjection permission data belum tersedia."
            )

            _mediaProjectionPermissionRequired.value =
                true

            return null
        }

        android.util.Log.d(
            TAG,
            "MediaProjection permission data tersedia."
        )

        _mediaProjectionPermissionRequired.value =
            false

        val manager =
            WebRtcManager(
                getApplication<Application>()
                    .applicationContext,

                permissionData
            )

        webRtcManager =
            manager

        return manager
    }

    private suspend fun processWebRtcOffer(
        sessionId: Long,
        accessToken: String
    ) {

        android.util.Log.d(
            TAG,
            "processWebRtcOffer() dimulai. " +
                    "sessionId=$sessionId"
        )

        try {

            val manager =
                getOrCreateWebRtcManager()

            if (
                manager == null
            ) {

                android.util.Log.w(
                    TAG,
                    "WebRTC belum dimulai karena " +
                            "MediaProjection permission data belum tersedia."
                )

                webRtcStartingSessionId =
                    null

                return
            }

            webRtcManagerSessionId =
                sessionId

            manager.initialize()

            val response =
                repository.getWebRtcOffer(
                    sessionId =
                        sessionId,

                    accessToken =
                        accessToken
                )

            if (
                !response.isSuccessful
            ) {

                android.util.Log.e(
                    TAG,
                    "Gagal mengambil WebRTC Offer. " +
                            "HTTP ${response.code()}"
                )

                webRtcStartingSessionId =
                    null

                return
            }

            val body =
                response.body()


            if (
                body == null
            ) {

                android.util.Log.e(
                    TAG,
                    "Response WebRTC Offer kosong."
                )

                webRtcStartingSessionId =
                    null

                return
            }

            val offerData =
                body.data

            if (
                !body.success ||
                offerData == null
            ) {

                android.util.Log.d(
                    TAG,
                    "WebRTC Offer belum tersedia: " +
                            body.message
                )

                webRtcStartingSessionId =
                    null

                return
            }

            if (
                offerData.sessionId !=
                sessionId
            ) {

                android.util.Log.e(
                    TAG,
                    "Session ID WebRTC tidak sesuai. " +
                            "expected=$sessionId, " +
                            "actual=${offerData.sessionId}"
                )

                webRtcStartingSessionId =
                    null

                return
            }


            android.util.Log.d(
                TAG,
                "WebRTC Offer diterima. " +
                        "Session ID: $sessionId"
            )

            manager.createAnswer(

                offerSdp =
                    offerData.sdp,

                onAnswerCreated = { answerSdp ->

                    android.util.Log.d(
                        TAG,
                        "WebRTC Answer berhasil dibuat. " +
                                "length=${answerSdp.length}, " +
                                "prefix=${answerSdp.take(100)}"
                    )

                    android.util.Log.d(
                        TAG,
                        "ANSWER BEFORE REPOSITORY: " +
                                "length=${answerSdp.length}, " +
                                "endsCRLF=${answerSdp.endsWith("\r\n")}, " +
                                "endsLF=${answerSdp.endsWith("\n")}, " +
                                "suffix=${answerSdp.takeLast(30)
                                    .replace("\r", "\\r")
                                    .replace("\n", "\\n")}"
                    )

                    viewModelScope.launch {

                        sendWebRtcAnswer(
                            sessionId =
                                sessionId,

                            accessToken =
                                accessToken,

                            answerSdp =
                                answerSdp
                        )
                    }
                },

                onError = { error ->

                    android.util.Log.e(
                        TAG,
                        "WebRTC Answer gagal: $error"
                    )

                    webRtcStartingSessionId =
                        null
                }
            )

        } catch (
            exception: Exception
        ) {

            android.util.Log.e(
                TAG,
                "Exception WebRTC: " +
                        (
                                exception.message
                                    ?: "unknown error"
                                )
            )

            webRtcStartingSessionId =
                null
        }
    }

    private suspend fun sendWebRtcAnswer(
        sessionId: Long,
        accessToken: String,
        answerSdp: String
    ) {

        try {

            val response =
                repository.sendWebRtcAnswer(
                    sessionId =
                        sessionId,

                    accessToken =
                        accessToken,

                    sdp =
                        answerSdp
                )

            if (
                !response.isSuccessful
            ) {

                android.util.Log.e(
                    TAG,
                    "Gagal mengirim WebRTC Answer. " +
                            "HTTP ${response.code()}"
                )

                webRtcStartingSessionId =
                    null

                return
            }

            val body =
                response.body()

            if (
                body == null ||
                !body.success
            ) {

                android.util.Log.e(
                    TAG,
                    "WebRTC Answer ditolak Laravel: " +
                            (
                                    body?.message
                                        ?: "Response kosong"
                                    )
                )

                webRtcStartingSessionId =
                    null

                return
            }

            webRtcActiveSessionId =
                sessionId

            webRtcStartingSessionId =
                null

            android.util.Log.d(
                TAG,
                "WebRTC Answer berhasil dikirim. " +
                        "Session ID: $sessionId"
            )

        } catch (
            exception: Exception
        ) {

            android.util.Log.e(
                TAG,
                "Exception mengirim WebRTC Answer: " +
                        (
                                exception.message
                                    ?: "unknown error"
                                )
            )

            webRtcStartingSessionId =
                null
        }
    }

    private suspend fun activateSession(
        sessionId: Long,
        accessToken: String
    ) {

        try {

            val response =
                repository.activateRemoteSession(
                    sessionId =
                        sessionId,

                    accessToken =
                        accessToken
                )

            if (
                !response.isSuccessful
            ) {

                _sessionState.value =
                    RemoteSessionState.Error(
                        "Gagal mengaktifkan Remote Session."
                    )

                return
            }

            val body =
                response.body()


            if (
                body == null ||
                !body.success ||
                body.data == null
            ) {

                _sessionState.value =
                    RemoteSessionState.Error(
                        body?.message
                            ?: "Response aktivasi Remote Session tidak valid."
                    )

                return
            }

            if (
                body.data.status ==
                "active"
            ) {

                _sessionState.value =
                    RemoteSessionState.Active(
                        sessionId =
                            body.data.sessionId
                    )

                startWebRtcIfNeeded(
                    sessionId =
                        body.data.sessionId,

                    accessToken =
                        accessToken
                )
            }

        } catch (
            exception: Exception
        ) {

            _sessionState.value =
                RemoteSessionState.Error(
                    exception.message
                        ?: "Gagal mengaktifkan Remote Session."
                )
        }
    }

    override fun onCleared() {

        stopSessionMonitoring()

        webRtcManager?.release()

        webRtcManager =
            null

        super.onCleared()
    }
}