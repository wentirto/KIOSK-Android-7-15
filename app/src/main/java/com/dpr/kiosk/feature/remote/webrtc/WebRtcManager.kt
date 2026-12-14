package com.dpr.kiosk.feature.remote.webrtc

import android.content.Context
import android.content.Intent
import android.util.Log
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpTransceiver
import org.webrtc.ScreenCapturerAndroid
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import android.os.Handler
import android.os.Looper
import org.webrtc.CapturerObserver
import org.webrtc.VideoFrame
import java.nio.ByteBuffer
import org.webrtc.DataChannel
import com.dpr.kiosk.feature.remote.input.RemoteInputHandler

class WebRtcManager(
    private val context: Context,
    private val mediaProjectionPermissionData: Intent
) {

    companion object {

        private const val TAG =
            "WebRtcManager"

        private const val VIDEO_TRACK_ID =
            "DPR_KIOSK_SCREEN"

        private const val VIDEO_STREAM_ID =
            "DPR_KIOSK_SCREEN_STREAM"

        private const val CAPTURE_THREAD_NAME =
            "DPR-KIOSK-WebRTC-Capture"

        private const val CAPTURE_FPS =
            15
    }

    private var peerConnectionFactory:
            PeerConnectionFactory? = null

    private var peerConnection:
            PeerConnection? = null

    private var remoteInputDataChannel:
            DataChannel? = null

    private val remoteInputHandler =
        RemoteInputHandler()

    private var eglBase:
            EglBase? = null

    private var surfaceTextureHelper:
            SurfaceTextureHelper? = null

    private var screenCapturer:
            ScreenCapturerAndroid? = null

    private var videoSource:
            VideoSource? = null

    private var videoTrack:
            VideoTrack? = null

    private var screenCaptureStarted =
        false

    private var videoTrackAdded =
        false

    private var capturedFrameCounter =
        0L

    fun initialize() {

        if (peerConnectionFactory != null) {

            Log.d(
                TAG,
                "WebRTC sudah di-initialize."
            )

            return
        }

        Log.d(
            TAG,
            "Initializing WebRTC..."
        )

        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions
                .builder(context)
                .setEnableInternalTracer(false)
                .createInitializationOptions()
        )

        if (eglBase == null) {

            Log.d(
                TAG,
                "Membuat EglBase untuk Video Codec Factory..."
            )

            eglBase =
                EglBase.create()
        }

        val videoEncoderFactory =
            DefaultVideoEncoderFactory(
                eglBase!!.eglBaseContext,
                true,
                true
            )

        val videoDecoderFactory =
            DefaultVideoDecoderFactory(
                eglBase!!.eglBaseContext
            )

        peerConnectionFactory =
            PeerConnectionFactory
                .builder()
                .setVideoEncoderFactory(
                    videoEncoderFactory
                )
                .setVideoDecoderFactory(
                    videoDecoderFactory
                )
                .createPeerConnectionFactory()

        Log.d(
            TAG,
            "PeerConnectionFactory berhasil dibuat."
        )

        Log.d(
            TAG,
            "VideoEncoderFactory: ${
                videoEncoderFactory.javaClass.simpleName
            }"
        )

        Log.d(
            TAG,
            "VideoDecoderFactory: ${
                videoDecoderFactory.javaClass.simpleName
            }"
        )
    }

    fun createPeerConnection() {

        if (
            peerConnectionFactory == null
        ) {

            initialize()
        }

        if (
            peerConnection != null
        ) {

            Log.d(
                TAG,
                "PeerConnection sudah tersedia."
            )

            return
        }

        val iceServers =
            listOf(
                PeerConnection.IceServer
                    .builder(
                        "stun:stun.l.google.com:19302"
                    )
                    .createIceServer()
            )

        val configuration =
            PeerConnection.RTCConfiguration(
                iceServers
            )

        peerConnection =
            peerConnectionFactory
                ?.createPeerConnection(
                    configuration,
                    createPeerConnectionObserver()
                )

        Log.d(
            TAG,
            "PeerConnection berhasil dibuat: " +
                    "${peerConnection != null}"
        )
    }

    private fun waitForIceGatheringComplete(
        connection: PeerConnection,
        onComplete: () -> Unit
    ) {

        if (
            connection.iceGatheringState() ==
            PeerConnection.IceGatheringState.COMPLETE
        ) {

            Log.d(
                TAG,
                "ICE gathering sudah COMPLETE."
            )

            onComplete()

            return
        }

        Log.d(
            TAG,
            "Menunggu ICE gathering COMPLETE..."
        )

        val handler =
            Handler(
                Looper.getMainLooper()
            )

        val startTime =
            System.currentTimeMillis()

        val timeoutMs =
            10_000L

        val checkRunnable =
            object : Runnable {

                override fun run() {

                    val state =
                        connection.iceGatheringState()

                    val elapsed =
                        System.currentTimeMillis() -
                                startTime

                    Log.d(
                        TAG,
                        "Menunggu ICE gathering: " +
                                "state=$state, " +
                                "elapsed=${elapsed}ms"
                    )

                    if (
                        state ==
                        PeerConnection.IceGatheringState.COMPLETE
                    ) {

                        Log.d(
                            TAG,
                            "ICE gathering COMPLETE."
                        )

                        onComplete()

                        return
                    }

                    if (
                        elapsed >= timeoutMs
                    ) {

                        Log.w(
                            TAG,
                            "Timeout menunggu ICE gathering."
                        )

                        onComplete()

                        return
                    }

                    handler.postDelayed(
                        this,
                        100L
                    )
                }
            }

        handler.post(
            checkRunnable
        )
    }

    private fun initializeScreenVideo() {

        if (
            videoTrack != null
        ) {

            Log.d(
                TAG,
                "Screen VideoTrack sudah tersedia."
            )

            return
        }

        val factory =
            peerConnectionFactory

        if (
            factory == null
        ) {

            Log.e(
                TAG,
                "Tidak dapat membuat Screen Video. " +
                        "PeerConnectionFactory belum tersedia."
            )

            return
        }

        val connection =
            peerConnection

        if (
            connection == null
        ) {

            Log.e(
                TAG,
                "Tidak dapat membuat Screen Video. " +
                        "PeerConnection belum tersedia."
            )

            return
        }

        if (
            eglBase == null
        ) {

            Log.d(
                TAG,
                "Membuat EglBase..."
            )

            eglBase =
                EglBase.create()
        }

        if (
            surfaceTextureHelper == null
        ) {

            Log.d(
                TAG,
                "Membuat SurfaceTextureHelper..."
            )

            surfaceTextureHelper =
                SurfaceTextureHelper.create(
                    CAPTURE_THREAD_NAME,
                    eglBase!!.eglBaseContext
                )
        }

        if (
            videoSource == null
        ) {

            Log.d(
                TAG,
                "Membuat VideoSource..."
            )

            videoSource =
                factory.createVideoSource(
                    false
                )
        }

        if (
            screenCapturer == null
        ) {

            Log.d(
                TAG,
                "Membuat ScreenCapturerAndroid..."
            )

            screenCapturer =
                ScreenCapturerAndroid(
                    mediaProjectionPermissionData,
                    object :
                        android.media.projection.MediaProjection.Callback() {

                        override fun onStop() {

                            Log.e(
                                TAG,
                                "================================================"
                            )

                            Log.e(
                                TAG,
                                "WEBRTC MEDIAPROJECTION ONSTOP DIPANGGIL!"
                            )

                            Log.e(
                                TAG,
                                "MediaProjection WebRTC dihentikan oleh Android."
                            )

                            Log.e(
                                TAG,
                                "screenCaptureStarted sebelumnya=" +
                                        screenCaptureStarted
                            )

                            screenCaptureStarted =
                                false

                            try {

                                screenCapturer?.dispose()

                            } catch (
                                exception: Exception
                            ) {

                                Log.e(
                                    TAG,
                                    "Gagal dispose ScreenCapturer setelah " +
                                            "MediaProjection dihentikan.",
                                    exception
                                )
                            }

                            screenCapturer =
                                null

                            Log.e(
                                TAG,
                                "WebRTC ScreenCapturer sudah dibersihkan."
                            )

                            Log.e(
                                TAG,
                                "================================================"
                            )
                        }
                    }
                )
        }

        Log.d(
            TAG,
            "Menghubungkan ScreenCapturerAndroid " +
                    "dengan VideoSource..."
        )

        screenCapturer!!.initialize(
            surfaceTextureHelper,
            context,
            object : CapturerObserver {

                override fun onCapturerStarted(
                    success: Boolean
                ) {

                    Log.d(
                        TAG,
                        "ScreenCapturer onCapturerStarted(): " +
                                "success=$success"
                    )

                    videoSource!!
                        .capturerObserver
                        .onCapturerStarted(
                            success
                        )
                }

                override fun onCapturerStopped() {

                    Log.e(
                        TAG,
                        "================================================"
                    )

                    Log.e(
                        TAG,
                        "ScreenCapturer onCapturerStopped() DIPANGGIL!"
                    )

                    Log.e(
                        TAG,
                        "Total frame yang diterima=" +
                                capturedFrameCounter
                    )

                    Log.e(
                        TAG,
                        "================================================"
                    )

                    videoSource!!
                        .capturerObserver
                        .onCapturerStopped()
                }

                override fun onFrameCaptured(
                    frame: VideoFrame
                ) {

                    capturedFrameCounter++

                    if (
                        capturedFrameCounter % 30L == 0L
                    ) {

                        Log.d(
                            TAG,
                            "ScreenCapturer FRAME #" +
                                    capturedFrameCounter +
                                    " diterima. " +
                                    "timestamp=" +
                                    frame.timestampNs
                        )
                    }

                    videoSource!!
                        .capturerObserver
                        .onFrameCaptured(
                            frame
                        )
                }
            }
        )

        Log.d(
            TAG,
            "Membuat VideoTrack..."
        )

        videoTrack =
            factory.createVideoTrack(
                VIDEO_TRACK_ID,
                videoSource
            )

        videoTrack?.setEnabled(
            true
        )

        Log.d(
            TAG,
            "VideoTrack berhasil dibuat: " +
                    "${videoTrack != null}"
        )

        videoTrackAdded =
            false

        connection.transceivers.forEachIndexed {
                index,
                transceiver ->

            Log.d(
                TAG,
                "Video init Transceiver[$index]: " +
                        "mid=${transceiver.mid}, " +
                        "direction=${transceiver.direction}, " +
                        "currentDirection=${transceiver.currentDirection}"
            )
        }
    }

    private fun startScreenCapture() {

        if (
            screenCaptureStarted
        ) {

            Log.d(
                TAG,
                "Screen capture WebRTC sudah berjalan."
            )

            return
        }

        val capturer =
            screenCapturer

        if (
            capturer == null
        ) {

            Log.e(
                TAG,
                "ScreenCapturerAndroid belum tersedia."
            )

            return
        }

        val metrics =
            context.resources.displayMetrics

        val width =
            metrics.widthPixels

        val height =
            metrics.heightPixels

        if (
            width <= 0 ||
            height <= 0
        ) {

            Log.e(
                TAG,
                "Ukuran layar tidak valid: " +
                        "${width}x${height}"
            )

            return
        }

        Log.d(
            TAG,
            "Memulai WebRTC screen capture: " +
                    "width=$width, " +
                    "height=$height, " +
                    "fps=$CAPTURE_FPS"
        )

        try {

            capturedFrameCounter =
                0L

            capturer.startCapture(
                width,
                height,
                CAPTURE_FPS
            )

            screenCaptureStarted =
                true

            Log.d(
                TAG,
                "WebRTC screen capture berhasil dimulai."
            )

            Log.d(
                TAG,
                "WebRTC ScreenCapturer status: ACTIVE"
            )

        } catch (
            exception: Exception
        ) {

            Log.e(
                TAG,
                "Gagal memulai WebRTC screen capture.",
                exception
            )

            screenCaptureStarted =
                false
        }
    }

    fun createAnswer(
        offerSdp: String,
        onAnswerCreated: (String) -> Unit,
        onError: (String) -> Unit
    ) {

        Log.d(
            TAG,
            "createAnswer() V4 - SCREEN VIDEO + SDP CRLF FIX"
        )

        if (
            peerConnection == null
        ) {

            createPeerConnection()
        }

        val connection =
            peerConnection

        if (
            connection == null
        ) {

            onError(
                "PeerConnection tidak tersedia."
            )

            return
        }

        Log.d(
            TAG,
            "Memanggil initializeScreenVideo()..."
        )

        try {

            initializeScreenVideo()

        } catch (
            exception: Exception
        ) {

            Log.e(
                TAG,
                "Gagal menginisialisasi screen video.",
                exception
            )

            onError(
                "Gagal menginisialisasi screen video: " +
                        "${exception.message}"
            )

            return
        }

        try {

            startScreenCapture()

        } catch (
            exception: Exception
        ) {

            Log.e(
                TAG,
                "Gagal memulai screen capture.",
                exception
            )

            onError(
                "Gagal memulai screen capture: " +
                        "${exception.message}"
            )

            return
        }

        val normalizedOfferSdp =
            normalizeSdp(
                offerSdp
            )

        Log.d(
            TAG,
            "Original Offer SDP length: " +
                    "${offerSdp.length}"
        )

        Log.d(
            TAG,
            "Normalized Offer SDP length: " +
                    "${normalizedOfferSdp.length}"
        )

        Log.d(
            TAG,
            "SDP starts with: " +
                    normalizedOfferSdp
                        .take(40)
                        .replace(
                            "\r",
                            "\\r"
                        )
                        .replace(
                            "\n",
                            "\\n"
                        )
        )

        Log.d(
            TAG,
            "SDP ends with: " +
                    normalizedOfferSdp
                        .takeLast(80)
                        .replace(
                            "\r",
                            "\\r"
                        )
                        .replace(
                            "\n",
                            "\\n"
                        )
        )

        Log.d(
            TAG,
            "Offer SDP ends CRLF: " +
                    normalizedOfferSdp.endsWith("\r\n")
        )

        if (
            !normalizedOfferSdp.startsWith(
                "v=0\r\n"
            )
        ) {

            Log.e(
                TAG,
                "SDP tidak valid: tidak dimulai dengan v=0."
            )

            onError(
                "SDP Offer tidak valid."
            )

            return
        }

        val remoteDescription =
            SessionDescription(
                SessionDescription.Type.OFFER,
                normalizedOfferSdp
            )

        Log.d(
            TAG,
            "Menerima WebRTC Offer..."
        )

        connection.setRemoteDescription(
            object :
                SimpleSdpObserver() {

                override fun onSetSuccess() {

                    Log.d(
                        TAG,
                        "Remote SDP Offer berhasil di-set."
                    )

                    connection.transceivers
                        .forEachIndexed {
                                index,
                                transceiver ->

                            Log.d(
                                TAG,
                                "SET_REMOTE Transceiver[$index]: " +
                                        "mid=${transceiver.mid}, " +
                                        "direction=${transceiver.direction}, " +
                                        "currentDirection=${transceiver.currentDirection}, " +
                                        "senderTrack=${transceiver.sender.track()?.kind()}"
                            )
                        }

                    val remoteVideoTransceiver =
                        connection.transceivers
                            .firstOrNull {
                                it.mid == "0"
                            }

                    if (
                        remoteVideoTransceiver == null
                    ) {

                        Log.e(
                            TAG,
                            "Transceiver video dari Offer tidak ditemukan."
                        )

                        onError(
                            "Transceiver video dari Offer tidak ditemukan."
                        )

                        return
                    }

                    Log.d(
                        TAG,
                        "Transceiver video dari Offer ditemukan: " +
                                "mid=${remoteVideoTransceiver.mid}, " +
                                "direction=${remoteVideoTransceiver.direction}"
                    )

                    val track =
                        videoTrack

                    if (
                        track == null
                    ) {

                        Log.e(
                            TAG,
                            "VideoTrack belum tersedia."
                        )

                        onError(
                            "VideoTrack belum tersedia."
                        )

                        return
                    }

                    val sender =
                        remoteVideoTransceiver.sender

                    try {

                        sender.setTrack(
                            track,
                            false
                        )

                        videoTrackAdded =
                            true

                        Log.d(
                            TAG,
                            "VideoTrack berhasil dipasang " +
                                    "ke transceiver mid=0."
                        )

                    } catch (
                        exception: Exception
                    ) {

                        Log.e(
                            TAG,
                            "Gagal memasang VideoTrack " +
                                    "ke transceiver mid=0.",
                            exception
                        )

                        onError(
                            "Gagal memasang VideoTrack: " +
                                    "${exception.message}"
                        )

                        return
                    }

                    try {

                        remoteVideoTransceiver.direction =
                            RtpTransceiver
                                .RtpTransceiverDirection
                                .SEND_ONLY

                        Log.d(
                            TAG,
                            "Direction transceiver setelah " +
                                    "VideoTrack dipasang: " +
                                    "${remoteVideoTransceiver.direction}"
                        )

                    } catch (
                        exception: Exception
                    ) {

                        Log.e(
                            TAG,
                            "Gagal mengubah direction transceiver.",
                            exception
                        )

                        onError(
                            "Gagal mengubah direction transceiver: " +
                                    "${exception.message}"
                        )

                        return
                    }

                    connection.transceivers
                        .forEachIndexed {
                                index,
                                transceiver ->

                            Log.d(
                                TAG,
                                "BEFORE_ANSWER Transceiver[$index]: " +
                                        "mid=${transceiver.mid}, " +
                                        "direction=${transceiver.direction}, " +
                                        "currentDirection=${transceiver.currentDirection}, " +
                                        "senderTrack=${transceiver.sender.track()?.kind()}"
                            )
                        }

                    createAnswerInternal(
                        connection =
                            connection,

                        onAnswerCreated =
                            onAnswerCreated,

                        onError =
                            onError
                    )
                }

                override fun onSetFailure(
                    error: String
                ) {

                    Log.e(
                        TAG,
                        "Gagal set Remote SDP: $error"
                    )

                    onError(
                        "Gagal set Remote SDP: $error"
                    )
                }
            },
            remoteDescription
        )
    }

    private fun createAnswerInternal(
        connection: PeerConnection,
        onAnswerCreated: (String) -> Unit,
        onError: (String) -> Unit
    ) {

        val constraints =
            MediaConstraints()

        Log.d(
            TAG,
            "Membuat WebRTC Answer..."
        )

        connection.createAnswer(
            object :
                SimpleSdpObserver() {

                override fun onCreateSuccess(
                    answer: SessionDescription
                ) {

                    Log.d(
                        TAG,
                        "========== RAW ANSWER SDP CHECK =========="
                    )

                    Log.d(
                        TAG,
                        "RAW ANSWER length: " +
                                answer.description.length
                    )

                    Log.d(
                        TAG,
                        "RAW ANSWER contains escaped colon: " +
                                answer.description.contains("\\:")
                    )

                    Log.d(
                        TAG,
                        "RAW ANSWER contains CRLF: " +
                                answer.description.contains("\r\n")
                    )

                    Log.d(
                        TAG,
                        "RAW ANSWER ends CRLF: " +
                                answer.description.endsWith("\r\n")
                    )

                    answer.description
                        .lineSequence()
                        .filter {
                            it.contains("\\:")
                        }
                        .forEach {
                            Log.e(
                                TAG,
                                "BAD SDP LINE: [$it]"
                            )
                        }

                    Log.d(
                        TAG,
                        "=========================================="
                    )

                    val normalizedAnswerSdp =
                        normalizeSdp(
                            answer.description
                        )

                    Log.d(
                        TAG,
                        "Normalized ANSWER length: " +
                                normalizedAnswerSdp.length
                    )

                    Log.d(
                        TAG,
                        "ANSWER SDP contains escaped colon: " +
                                normalizedAnswerSdp.contains("\\:")
                    )

                    Log.d(
                        TAG,
                        "ANSWER SDP contains CRLF: " +
                                normalizedAnswerSdp.contains("\r\n")
                    )

                    Log.d(
                        TAG,
                        "ANSWER SDP ENDS CRLF: " +
                                normalizedAnswerSdp.endsWith("\r\n")
                    )

                    Log.d(
                        TAG,
                        "ANSWER SDP LAST 100: " +
                                normalizedAnswerSdp
                                    .takeLast(100)
                                    .replace(
                                        "\r",
                                        "\\r"
                                    )
                                    .replace(
                                        "\n",
                                        "\\n"
                                    )
                    )

                    if (
                        !normalizedAnswerSdp.startsWith(
                            "v=0\r\n"
                        )
                    ) {

                        Log.e(
                            TAG,
                            "ANSWER SDP tidak valid: " +
                                    "tidak dimulai dengan v=0."
                        )

                        onError(
                            "ANSWER SDP tidak valid."
                        )

                        return
                    }

                    if (
                        !normalizedAnswerSdp.endsWith(
                            "\r\n"
                        )
                    ) {

                        Log.e(
                            TAG,
                            "ANSWER SDP tidak berakhir dengan CRLF."
                        )

                        onError(
                            "ANSWER SDP tidak berakhir dengan CRLF."
                        )

                        return
                    }

                    Log.d(
                        TAG,
                        "WebRTC Answer berhasil dibuat."
                    )

                    logVideoSection(
                        normalizedAnswerSdp
                    )

                    val normalizedAnswer =
                        SessionDescription(
                            SessionDescription.Type.ANSWER,
                            normalizedAnswerSdp
                        )

                    connection.setLocalDescription(
                        object :
                            SimpleSdpObserver() {

                            override fun onSetSuccess() {

                                Log.d(
                                    TAG,
                                    "Local SDP Answer berhasil di-set."
                                )

                                Log.d(
                                    TAG,
                                    "ICE gathering state setelah setLocalDescription: " +
                                            connection.iceGatheringState()
                                )

                                waitForIceGatheringComplete(
                                    connection = connection
                                ) {

                                    val finalLocalDescription =
                                        connection.localDescription

                                    if (
                                        finalLocalDescription == null
                                    ) {

                                        Log.e(
                                            TAG,
                                            "LocalDescription tidak tersedia setelah ICE gathering."
                                        )

                                        onError(
                                            "LocalDescription tidak tersedia."
                                        )

                                        return@waitForIceGatheringComplete
                                    }

                                    val finalAnswerSdp =
                                        normalizeSdp(
                                            finalLocalDescription.description
                                        )

                                    Log.d(
                                        TAG,
                                        "========== FINAL ANSWER AFTER ICE =========="
                                    )

                                    Log.d(
                                        TAG,
                                        "Final Answer SDP length: " +
                                                finalAnswerSdp.length
                                    )

                                    Log.d(
                                        TAG,
                                        "Final Answer SDP ends CRLF: " +
                                                finalAnswerSdp.endsWith(
                                                    "\r\n"
                                                )
                                    )

                                    Log.d(
                                        TAG,
                                        "Final Answer contains candidate: " +
                                                finalAnswerSdp.contains(
                                                    "a=candidate:"
                                                )
                                    )

                                    val candidateCount =
                                        finalAnswerSdp
                                            .lines()
                                            .count {
                                                it.startsWith(
                                                    "a=candidate:"
                                                )
                                            }

                                    Log.d(
                                        TAG,
                                        "Final Answer ICE candidate count: " +
                                                candidateCount
                                    )

                                    Log.d(
                                        TAG,
                                        "Final Answer SDP:"
                                    )

                                    Log.d(
                                        TAG,
                                        finalAnswerSdp
                                    )

                                    Log.d(
                                        TAG,
                                        "=========================================="
                                    )

                                    if (
                                        candidateCount == 0
                                    ) {

                                        Log.w(
                                            TAG,
                                            "PERINGATAN: Final Answer tidak memiliki ICE candidate."
                                        )

                                    }

                                    onAnswerCreated(
                                        finalAnswerSdp
                                    )
                                }
                            }

                            override fun onSetFailure(
                                error: String
                            ) {

                                Log.e(
                                    TAG,
                                    "Gagal set Local SDP: $error"
                                )

                                onError(
                                    "Gagal set Local SDP: $error"
                                )
                            }
                        },
                        normalizedAnswer
                    )
                }

                override fun onCreateFailure(
                    error: String
                ) {

                    Log.e(
                        TAG,
                        "Gagal membuat WebRTC Answer: $error"
                    )

                    onError(
                        "Gagal membuat WebRTC Answer: $error"
                    )
                }
            },
            constraints
        )
    }

    private fun normalizeSdp(
        sdp: String
    ): String {

        val normalized =
            sdp
                .replace(
                    "\r\n",
                    "\n"
                )
                .replace(
                    "\r",
                    "\n"
                )
                .replace(
                    "\n",
                    "\r\n"
                )

        return if (
            normalized.endsWith("\r\n")
        ) {

            normalized

        } else {

            "$normalized\r\n"
        }
    }

    private fun logVideoSection(
        sdp: String
    ) {

        try {

            val lines =
                normalizeSdp(
                    sdp
                )
                    .split("\r\n")

            var insideVideoSection =
                false

            Log.d(
                TAG,
                "========== ANSWER VIDEO SECTION =========="
            )

            for (
            line in lines
            ) {

                if (
                    line.startsWith(
                        "m="
                    )
                ) {

                    insideVideoSection =
                        line.startsWith(
                            "m=video"
                        )

                    if (
                        insideVideoSection
                    ) {

                        Log.d(
                            TAG,
                            line
                        )
                    }

                    continue
                }

                if (
                    insideVideoSection &&
                    (
                            line.startsWith(
                                "a=send"
                            ) ||
                                    line.startsWith(
                                        "a=recv"
                                    ) ||
                                    line.startsWith(
                                        "a=inactive"
                                    ) ||
                                    line.startsWith(
                                        "a=mid"
                                    ) ||
                                    line.startsWith(
                                        "a=msid"
                                    )
                            )
                ) {

                    Log.d(
                        TAG,
                        line
                    )
                }
            }

            Log.d(
                TAG,
                "=========================================="
            )

        } catch (
            exception: Exception
        ) {

            Log.e(
                TAG,
                "Gagal membaca video section SDP.",
                exception
            )
        }
    }

    private fun createPeerConnectionObserver():
            PeerConnection.Observer {

        return object :
            PeerConnection.Observer {

            override fun onSignalingChange(
                state:
                PeerConnection.SignalingState
            ) {

                Log.d(
                    TAG,
                    "Signaling state: $state"
                )
            }

            override fun onIceConnectionChange(
                state:
                PeerConnection.IceConnectionState
            ) {

                Log.d(
                    TAG,
                    "ICE connection state: $state"
                )
            }

            override fun onIceConnectionReceivingChange(
                receiving:
                Boolean
            ) {

                Log.d(
                    TAG,
                    "ICE receiving: $receiving"
                )
            }

            override fun onIceGatheringChange(
                state:
                PeerConnection.IceGatheringState
            ) {

                Log.d(
                    TAG,
                    "ICE gathering state: $state"
                )
            }

            override fun onIceCandidate(
                candidate:
                IceCandidate
            ) {

                Log.d(
                    TAG,
                    "ICE candidate: $candidate"
                )

            }

            override fun onIceCandidatesRemoved(
                candidates:
                Array<out IceCandidate>
            ) {

                Log.d(
                    TAG,
                    "ICE candidates removed."
                )
            }

            override fun onAddStream(
                stream:
                org.webrtc.MediaStream
            ) {

                Log.d(
                    TAG,
                    "onAddStream()"
                )
            }

            override fun onRemoveStream(
                stream:
                org.webrtc.MediaStream
            ) {

                Log.d(
                    TAG,
                    "onRemoveStream()"
                )
            }

            override fun onDataChannel(
                dataChannel: DataChannel
            ) {

                Log.d(
                    TAG,
                    "DataChannel received: " +
                            "label=${dataChannel.label()}"
                )

                remoteInputDataChannel =
                    dataChannel

                dataChannel.registerObserver(
                    object : DataChannel.Observer {

                        override fun onBufferedAmountChange(
                            previousAmount: Long
                        ) {

                            Log.d(
                                TAG,
                                "DataChannel buffered amount: " +
                                        "$previousAmount"
                            )
                        }

                        override fun onStateChange() {

                            val state =
                                dataChannel.state()

                            Log.d(
                                TAG,
                                "DataChannel state changed: $state"
                            )

                            if (
                                state ==
                                DataChannel.State.OPEN
                            ) {

                                Log.d(
                                    TAG,
                                    "Remote Input DataChannel OPEN."
                                )
                            }

                            if (
                                state ==
                                DataChannel.State.CLOSED
                            ) {

                                Log.d(
                                    TAG,
                                    "Remote Input DataChannel CLOSED."
                                )

                                if (
                                    remoteInputDataChannel ===
                                    dataChannel
                                ) {

                                    remoteInputDataChannel =
                                        null
                                }
                            }
                        }

                        override fun onMessage(
                            buffer: DataChannel.Buffer
                        ) {

                            remoteInputHandler.handleMessage(
                                dataChannel =
                                    dataChannel,

                                buffer =
                                    buffer
                            )
                        }
                    }
                )
            }

            override fun onRenegotiationNeeded() {

                Log.d(
                    TAG,
                    "Renegotiation diperlukan."
                )
            }

            override fun onConnectionChange(
                newState:
                PeerConnection.PeerConnectionState
            ) {

                Log.d(
                    TAG,
                    "PeerConnection state: $newState"
                )
            }
        }
    }

    fun closeRemoteSession() {

        Log.d(
            TAG,
            "================================================"
        )

        Log.d(
            TAG,
            "Menutup WebRTC Remote Session..."
        )

        Log.d(
            TAG,
            "Screen capture TIDAK akan dihentikan."
        )

        remoteInputDataChannel
            ?.let { dataChannel ->

                try {

                    Log.d(
                        TAG,
                        "Menutup Remote Input DataChannel..."
                    )

                    dataChannel.close()

                } catch (
                    exception: Exception
                ) {

                    Log.e(
                        TAG,
                        "Gagal menutup Remote Input DataChannel.",
                        exception
                    )
                }
            }

        remoteInputDataChannel =
            null

        peerConnection
            ?.let { connection ->

                try {

                    Log.d(
                        TAG,
                        "Menutup PeerConnection..."
                    )

                    connection.close()

                } catch (
                    exception: Exception
                ) {

                    Log.e(
                        TAG,
                        "Gagal menutup PeerConnection.",
                        exception
                    )
                }

                try {

                    connection.dispose()

                } catch (
                    exception: Exception
                ) {

                    Log.e(
                        TAG,
                        "Gagal dispose PeerConnection.",
                        exception
                    )
                }
            }

        peerConnection =
            null

        videoTrackAdded =
            false

        Log.d(
            TAG,
            "Screen capture tetap dipertahankan."
        )

        Log.d(
            TAG,
            "screenCaptureStarted=$screenCaptureStarted"
        )

        Log.d(
            TAG,
            "screenCapturer tersedia=" +
                    "${screenCapturer != null}"
        )

        Log.d(
            TAG,
            "videoSource tersedia=" +
                    "${videoSource != null}"
        )

        Log.d(
            TAG,
            "videoTrack tersedia=" +
                    "${videoTrack != null}"
        )

        Log.d(
            TAG,
            "================================================"
        )
    }

    fun closePeerConnection() {

        Log.d(
            TAG,
            "closePeerConnection() dipanggil."
        )

        closeRemoteSession()
    }

    fun release() {

        Log.d(
            TAG,
            "Releasing WebRTC resources..."
        )

        if (
            screenCaptureStarted
        ) {

            try {

                screenCapturer
                    ?.stopCapture()

            } catch (
                exception: Exception
            ) {

                Log.e(
                    TAG,
                    "Gagal menghentikan screen capturer.",
                    exception
                )
            }

            screenCaptureStarted =
                false
        }

        screenCapturer
            ?.dispose()

        screenCapturer =
            null

        videoTrack
            ?.dispose()

        videoTrack =
            null

        videoSource
            ?.dispose()

        videoSource =
            null

        surfaceTextureHelper
            ?.dispose()

        surfaceTextureHelper =
            null

        eglBase
            ?.release()

        eglBase =
            null

        remoteInputDataChannel?.close()
        remoteInputDataChannel = null

        peerConnection
            ?.close()

        peerConnection
            ?.dispose()

        peerConnection =
            null

        videoTrackAdded =
            false

        peerConnectionFactory
            ?.dispose()

        peerConnectionFactory =
            null

        Log.d(
            TAG,
            "WebRTC resources released."
        )
    }
}

open class SimpleSdpObserver :
    PeerConnection.Observer,
    org.webrtc.SdpObserver {

    override fun onCreateSuccess(
        sessionDescription:
        SessionDescription
    ) {
    }

    override fun onSetSuccess() {
    }

    override fun onCreateFailure(
        error:
        String
    ) {
    }

    override fun onSetFailure(
        error:
        String
    ) {
    }

    override fun onSignalingChange(
        state:
        PeerConnection.SignalingState
    ) {
    }

    override fun onIceConnectionChange(
        state:
        PeerConnection.IceConnectionState
    ) {
    }

    override fun onIceConnectionReceivingChange(
        receiving:
        Boolean
    ) {
    }

    override fun onIceGatheringChange(
        state:
        PeerConnection.IceGatheringState
    ) {
    }

    override fun onIceCandidate(
        candidate:
        IceCandidate
    ) {
    }

    override fun onIceCandidatesRemoved(
        candidates:
        Array<out IceCandidate>
    ) {
    }

    override fun onAddStream(
        stream:
        org.webrtc.MediaStream
    ) {
    }

    override fun onRemoveStream(
        stream:
        org.webrtc.MediaStream
    ) {
    }

    override fun onDataChannel(
        dataChannel:
        org.webrtc.DataChannel
    ) {
    }

    override fun onRenegotiationNeeded() {
    }

    override fun onConnectionChange(
        newState:
        PeerConnection.PeerConnectionState
    ) {
    }
}