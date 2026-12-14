package com.dpr.kiosk.feature.kiosk

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.viewmodel.compose.viewModel

import kotlinx.coroutines.delay

import com.dpr.kiosk.core.device.DprAccessibilityService
import com.dpr.kiosk.core.feature.content.KioskContentRenderer
import com.dpr.kiosk.feature.device.DeviceCommandEvent
import com.dpr.kiosk.feature.device.DeviceCommandViewModel
import com.dpr.kiosk.feature.heartbeat.HeartbeatViewModel
import com.dpr.kiosk.feature.remote.RemoteCommandEvent
import com.dpr.kiosk.feature.remote.RemoteCommandViewModel
import com.dpr.kiosk.feature.remote.RemoteSessionViewModel
import com.dpr.kiosk.feature.remote.RemoteScreenTestViewModel
import com.dpr.kiosk.feature.remote.screen.RemoteScreenCaptureManager


@Composable
fun KioskHomeScreen(
    modifier: Modifier = Modifier,

    onRequestScreenCapture: () -> Unit,

    onScreenCapturePermissionResult: (
        Boolean
    ) -> Unit,

    remoteScreenCaptureManager:
    RemoteScreenCaptureManager,

    heartbeatViewModel: HeartbeatViewModel =
        viewModel(),

    remoteCommandViewModel: RemoteCommandViewModel =
        viewModel(),

    remoteSessionViewModel: RemoteSessionViewModel =
        viewModel(),

    deviceCommandViewModel: DeviceCommandViewModel =
        viewModel(),

    kioskContentViewModel: KioskContentViewModel =
        viewModel(),

    remoteScreenTestViewModel:
    RemoteScreenTestViewModel =
        viewModel()
) {

    val kioskContentUiState by
    kioskContentViewModel
        .uiState
        .collectAsState()

    var reloadVersion by remember {
        mutableIntStateOf(0)
    }

    var pendingCaptureCommand
            by remember {

                mutableStateOf<
                        RemoteCommandEvent.CaptureScreen?
                        >(null)
            }

    var capturePermissionRequested
            by remember {

                mutableStateOf(false)
            }

    var liveScreenPermissionRequested
            by remember {

                mutableStateOf(false)
            }

    var pendingLiveScreenCommand
            by remember {

                mutableStateOf<
                        RemoteCommandEvent.StartLiveScreen?
                        >(null)
            }

    var webRtcPermissionRequested
            by remember {

                mutableStateOf(false)
            }

    LaunchedEffect(Unit) {

        kioskContentViewModel
            .loadCachedContent()

        kioskContentViewModel
            .loadContent()
    }

    DisposableEffect(
        remoteScreenCaptureManager
    ) {

        remoteSessionViewModel
            .setRemoteScreenCaptureManager(
                remoteScreenCaptureManager
            )

        heartbeatViewModel
            .startAutomaticHeartbeat()

        remoteSessionViewModel
            .startSessionMonitoring()


        remoteCommandViewModel
            .startAutomaticCommandPolling()


        deviceCommandViewModel
            .startAutomaticCommandPolling()


        onDispose {

            heartbeatViewModel
                .stopAutomaticHeartbeat()

            remoteSessionViewModel
                .stopSessionMonitoring()

            remoteCommandViewModel
                .stopAutomaticCommandPolling()

            deviceCommandViewModel
                .stopAutomaticCommandPolling()

            remoteScreenCaptureManager
                .stopLiveCapture()
        }
    }

    LaunchedEffect(
        remoteSessionViewModel
    ) {

        remoteSessionViewModel
            .mediaProjectionPermissionRequired
            .collect { required ->

                if (!required) {

                    return@collect
                }

                if (webRtcPermissionRequested) {

                    return@collect
                }

                webRtcPermissionRequested =
                    true


                android.util.Log.d(
                    "RemoteWebRTC",
                    "WebRTC membutuhkan MediaProjection permission."
                )

                onRequestScreenCapture()

                val timeoutMillis =
                    30_000L

                val startTime =
                    System.currentTimeMillis()


                while (
                    !remoteScreenCaptureManager.isReady() &&
                    System.currentTimeMillis() -
                    startTime <
                    timeoutMillis
                ) {

                    kotlinx.coroutines.delay(
                        100
                    )
                }

                if (
                    remoteScreenCaptureManager.isReady()
                ) {

                    android.util.Log.d(
                        "RemoteWebRTC",
                        "MediaProjection sudah ready setelah permission."
                    )

                    remoteSessionViewModel
                        .onMediaProjectionPermissionGranted()

                    webRtcPermissionRequested =
                        false

                } else {

                    android.util.Log.e(
                        "RemoteWebRTC",
                        "MediaProjection belum ready setelah timeout."
                    )

                    remoteSessionViewModel
                        .resetMediaProjectionPermissionRequest()

                    webRtcPermissionRequested =
                        false
                }
            }
    }

    LaunchedEffect(Unit) {

        remoteCommandViewModel
            .commandEvent
            .collect { event ->

                android.util.Log.d(
                    "RemoteCommand",
                    "Event diterima KioskHomeScreen: $event"
                )

                when (event) {

                    is RemoteCommandEvent.ReloadContent -> {

                        android.util.Log.d(
                            "RemoteCommand",
                            "Memulai refreshContent()"
                        )

                        kioskContentViewModel
                            .refreshContent(

                                onSuccess = {

                                    android.util.Log.d(
                                        "RemoteCommand",
                                        "refreshContent() berhasil"
                                    )

                                    reloadVersion++

                                    android.util.Log.d(
                                        "RemoteCommand",
                                        "reloadVersion sekarang: " +
                                                "$reloadVersion"
                                    )

                                    remoteCommandViewModel
                                        .reportReloadExecuted(
                                            commandId =
                                                event.commandId
                                        )
                                },

                                onFailure = { errorMessage ->

                                    android.util.Log.e(
                                        "RemoteCommand",
                                        "refreshContent() gagal: " +
                                                errorMessage
                                    )

                                    remoteCommandViewModel
                                        .reportReloadFailed(
                                            commandId =
                                                event.commandId,

                                            errorMessage =
                                                errorMessage
                                        )
                                }
                            )
                    }

                    is RemoteCommandEvent.CaptureScreen -> {

                        android.util.Log.d(
                            "RemoteScreen",
                            "CaptureScreen diterima. " +
                                    "Command ID=${event.commandId}, " +
                                    "Session ID=${event.sessionId}"
                        )

                        if (
                            !remoteScreenCaptureManager
                                .isReady()
                        ) {

                            if (
                                pendingCaptureCommand == null
                            ) {

                                pendingCaptureCommand =
                                    event

                                android.util.Log.d(
                                    "RemoteScreen",
                                    "Command capture_screen disimpan " +
                                            "sebagai pending. " +
                                            "Command ID=${event.commandId}"
                                )

                            } else {

                                android.util.Log.w(
                                    "RemoteScreen",
                                    "Sudah ada capture_screen command " +
                                            "yang sedang pending. " +
                                            "Command baru diabaikan."
                                )

                                return@collect
                            }

                            if (
                                !capturePermissionRequested
                            ) {

                                capturePermissionRequested =
                                    true

                                android.util.Log.d(
                                    "RemoteScreen",
                                    "Meminta MediaProjection permission."
                                )

                                onRequestScreenCapture()

                            } else {

                                android.util.Log.d(
                                    "RemoteScreen",
                                    "Permission request sudah dilakukan. " +
                                            "Menunggu result."
                                )
                            }


                            return@collect
                        }

                        android.util.Log.d(
                            "RemoteScreen",
                            "MediaProjection sudah ready. " +
                                    "Menjalankan capture."
                        )


                        captureAndUploadScreen(

                            command =
                                event,

                            remoteScreenTestViewModel =
                                remoteScreenTestViewModel,

                            remoteScreenCaptureManager =
                                remoteScreenCaptureManager,

                            remoteCommandViewModel =
                                remoteCommandViewModel
                        )
                    }

                    is RemoteCommandEvent.StartLiveScreen -> {

                        android.util.Log.d(
                            "RemoteLive",
                            "StartLiveScreen diterima. " +
                                    "Command ID=${event.commandId}, " +
                                    "Session ID=${event.sessionId}"
                        )

                        if (
                            !remoteScreenCaptureManager.isReady()
                        ) {

                            if (
                                pendingLiveScreenCommand == null
                            ) {

                                pendingLiveScreenCommand =
                                    event

                                android.util.Log.d(
                                    "RemoteLive",
                                    "StartLiveScreen disimpan sebagai pending. " +
                                            "Command ID=${event.commandId}"
                                )

                            } else {

                                android.util.Log.w(
                                    "RemoteLive",
                                    "Sudah ada StartLiveScreen command " +
                                            "yang sedang pending."
                                )

                                return@collect
                            }

                            if (
                                !liveScreenPermissionRequested
                            ) {

                                liveScreenPermissionRequested =
                                    true

                                android.util.Log.d(
                                    "RemoteLive",
                                    "Meminta MediaProjection permission " +
                                            "untuk Live Screen."
                                )

                                onRequestScreenCapture()

                            } else {

                                android.util.Log.d(
                                    "RemoteLive",
                                    "Permission request Live Screen " +
                                            "sudah dilakukan. Menunggu result."
                                )
                            }

                            return@collect
                        }

                        android.util.Log.d(
                            "RemoteLive",
                            "MediaProjection sudah ready. " +
                                    "Memulai Live Screen."
                        )


                        try {

                            val started =
                                remoteScreenCaptureManager
                                    .startLiveCapture()


                            if (!started) {

                                android.util.Log.e(
                                    "RemoteLive",
                                    "startLiveCapture() mengembalikan false."
                                )

                                remoteCommandViewModel
                                    .reportLiveScreenFailed(

                                        commandId =
                                            event.commandId,

                                        errorMessage =
                                            "Gagal memulai MediaProjection Live Screen."
                                    )

                                return@collect
                            }


                            android.util.Log.d(
                                "RemoteLive",
                                "Live Screen Capture berhasil dimulai."
                            )


                            remoteCommandViewModel
                                .reportLiveScreenExecuted(

                                    commandId =
                                        event.commandId
                                )

                        } catch (
                            exception: Exception
                        ) {

                            android.util.Log.e(
                                "RemoteLive",
                                "Gagal memulai Live Screen Capture.",
                                exception
                            )

                            remoteCommandViewModel
                                .reportLiveScreenFailed(

                                    commandId =
                                        event.commandId,

                                    errorMessage =
                                        exception.message
                                            ?: "Gagal memulai Live Screen Capture."
                                )
                        }
                    }

                    is RemoteCommandEvent.StopLiveScreen -> {

                        android.util.Log.d(
                            "RemoteLive",
                            "StopLiveScreen diterima. " +
                                    "Command ID=${event.commandId}, " +
                                    "Session ID=${event.sessionId}"
                        )

                        try {

                            remoteScreenCaptureManager
                                .stopLiveCapture()

                            android.util.Log.d(
                                "RemoteLive",
                                "Live Screen Capture berhasil dihentikan."
                            )

                            remoteCommandViewModel
                                .reportLiveScreenExecuted(
                                    commandId =
                                        event.commandId
                                )

                        } catch (
                            exception: Exception
                        ) {

                            android.util.Log.e(
                                "RemoteLive",
                                "Gagal menghentikan Live Screen Capture.",
                                exception
                            )

                            remoteCommandViewModel
                                .reportLiveScreenFailed(

                                    commandId =
                                        event.commandId,

                                    errorMessage =
                                        exception.message
                                            ?: "Gagal menghentikan Live Screen Capture."
                                )
                        }
                    }

                    is RemoteCommandEvent.Home -> {

                        android.util.Log.d(
                            "RemoteCommand",
                            "Menerima event HOME dari RemoteCommandViewModel. " +
                                    "Command ID=${event.commandId}"
                        )

                        val success =
                            DprAccessibilityService.goHome()

                        if (success) {

                            android.util.Log.d(
                                "RemoteCommand",
                                "GLOBAL_ACTION_HOME berhasil dijalankan. " +
                                        "Command ID=${event.commandId}"
                            )

                            remoteCommandViewModel
                                .reportHomeExecuted(
                                    commandId =
                                        event.commandId
                                )

                        } else {

                            val errorMessage =
                                "GLOBAL_ACTION_HOME gagal dijalankan. " +
                                        "Accessibility Service tidak tersedia."

                            android.util.Log.e(
                                "RemoteCommand",
                                "$errorMessage Command ID=${event.commandId}"
                            )

                            remoteCommandViewModel
                                .reportHomeFailed(
                                    commandId =
                                        event.commandId,

                                    errorMessage =
                                        errorMessage
                                )
                        }
                    }

                    is RemoteCommandEvent.Back -> {

                        android.util.Log.d(
                            "RemoteCommand",
                            "Menerima event BACK dari RemoteCommandViewModel. " +
                                    "Command ID=${event.commandId}"
                        )

                        val success =
                            DprAccessibilityService.goBack()

                        if (success) {

                            android.util.Log.d(
                                "RemoteCommand",
                                "GLOBAL_ACTION_BACK berhasil dijalankan. " +
                                        "Command ID=${event.commandId}"
                            )

                            remoteCommandViewModel
                                .reportBackExecuted(
                                    commandId =
                                        event.commandId
                                )

                        } else {

                            val errorMessage =
                                "GLOBAL_ACTION_BACK gagal dijalankan. " +
                                        "Accessibility Service tidak tersedia."

                            android.util.Log.e(
                                "RemoteCommand",
                                "$errorMessage Command ID=${event.commandId}"
                            )

                            remoteCommandViewModel
                                .reportBackFailed(
                                    commandId =
                                        event.commandId,

                                    errorMessage =
                                        errorMessage
                                )
                        }
                    }

                    is RemoteCommandEvent.Recents -> {

                        android.util.Log.d(
                            "RemoteCommand",
                            "Menerima event RECENTS dari RemoteCommandViewModel. " +
                                    "Command ID=${event.commandId}"
                        )

                        val success =
                            DprAccessibilityService.goRecents()

                        if (success) {

                            android.util.Log.d(
                                "RemoteCommand",
                                "GLOBAL_ACTION_RECENTS berhasil dijalankan. " +
                                        "Command ID=${event.commandId}"
                            )

                            remoteCommandViewModel
                                .reportRecentsExecuted(
                                    commandId =
                                        event.commandId
                                )

                        } else {

                            val errorMessage =
                                "GLOBAL_ACTION_RECENTS gagal dijalankan. " +
                                        "Accessibility Service tidak tersedia."

                            android.util.Log.e(
                                "RemoteCommand",
                                "$errorMessage Command ID=${event.commandId}"
                            )

                            remoteCommandViewModel
                                .reportRecentsFailed(
                                    commandId =
                                        event.commandId,

                                    errorMessage =
                                        errorMessage
                                )
                        }
                    }
                }
            }
    }

    LaunchedEffect(
        pendingLiveScreenCommand,
        capturePermissionRequested,
        liveScreenPermissionRequested
    ) {

        val pendingCommand =
            pendingLiveScreenCommand
                ?: return@LaunchedEffect


        android.util.Log.d(
            "RemoteLive",
            "Memproses pending Live Screen command: " +
                    "${pendingCommand.commandId}"
        )

        var waited = 0

        while (
            !remoteScreenCaptureManager.isReady() &&
            waited < 30_000
        ) {

            delay(500)

            waited += 500
        }

        if (!remoteScreenCaptureManager.isReady()) {

            android.util.Log.e(
                "RemoteLive",
                "Timeout menunggu permission MediaProjection."
            )

            remoteCommandViewModel
                .reportLiveScreenFailed(
                    commandId =
                        pendingCommand.commandId,

                    errorMessage =
                        "Timeout menunggu permission MediaProjection."
                )

            pendingLiveScreenCommand = null

            liveScreenPermissionRequested =
                false

            return@LaunchedEffect
        }

        android.util.Log.d(
            "RemoteLive",
            "Permission MediaProjection tersedia. " +
                    "Memulai Live Screen."
        )


        pendingLiveScreenCommand = null

        liveScreenPermissionRequested =
            false


        try {

            val started =
                remoteScreenCaptureManager
                    .startLiveCapture()


            if (!started) {

                android.util.Log.e(
                    "RemoteLive",
                    "startLiveCapture() mengembalikan false."
                )

                remoteCommandViewModel
                    .reportLiveScreenFailed(
                        commandId =
                            pendingCommand.commandId,

                        errorMessage =
                            "Gagal memulai Live Screen Capture."
                    )

                return@LaunchedEffect
            }


            android.util.Log.d(
                "RemoteLive",
                "Pending Live Screen berhasil dimulai."
            )


            remoteCommandViewModel
                .reportLiveScreenExecuted(
                    commandId =
                        pendingCommand.commandId
                )

        } catch (
            exception: Exception
        ) {

            android.util.Log.e(
                "RemoteLive",
                "Exception saat memulai pending Live Screen.",
                exception
            )

            remoteCommandViewModel
                .reportLiveScreenFailed(
                    commandId =
                        pendingCommand.commandId,

                    errorMessage =
                        exception.message
                            ?: "Gagal memulai Live Screen Capture."
                )
        }
    }

    LaunchedEffect(Unit) {

        deviceCommandViewModel
            .commandEvent
            .collect { event ->

                when (event) {

                    is DeviceCommandEvent.RefreshContent -> {

                        android.util.Log.d(
                            "DeviceCommand",
                            "RefreshContent diterima. Command ID=${event.commandId}"
                        )

                        kioskContentViewModel
                            .refreshContent(

                                onSuccess = {

                                    android.util.Log.d(
                                        "DeviceCommand",
                                        "refreshContent() berhasil"
                                    )

                                    reloadVersion++

                                    android.util.Log.d(
                                        "DeviceCommand",
                                        "reloadVersion sekarang: $reloadVersion"
                                    )

                                    deviceCommandViewModel
                                        .reportCommandExecuted(
                                            commandId = event.commandId
                                        )
                                },

                                onFailure = { errorMessage ->

                                    android.util.Log.e(
                                        "DeviceCommand",
                                        "refreshContent() gagal: $errorMessage"
                                    )

                                    deviceCommandViewModel
                                        .reportCommandFailed(
                                            commandId = event.commandId,
                                            errorMessage = errorMessage
                                        )
                                }
                            )
                    }
                }
            }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        when (
            val state = kioskContentUiState
        ) {

            is KioskContentUiState.Idle -> {

                KioskStatusScreen(
                    modifier =
                        Modifier.fillMaxSize(),

                    title =
                        "DPR KIOSK",

                    message =
                        "Menunggu content..."
                )
            }

            is KioskContentUiState.Loading -> {

                KioskStatusScreen(
                    modifier =
                        Modifier.fillMaxSize(),

                    title =
                        "DPR KIOSK",

                    message =
                        "Mengambil content dari CMS..."
                )
            }

            is KioskContentUiState.Success -> {

                val data =
                    state.data

                val content =
                    data.content

                if (
                    content != null
                ) {

                    key(reloadVersion) {

                        KioskContentRenderer(
                            content =
                                content,

                            modifier =
                                Modifier.fillMaxSize()
                        )
                    }

                } else {

                    KioskStatusScreen(
                        modifier =
                            Modifier.fillMaxSize(),

                        title =
                            "DPR KIOSK",

                        message =
                            "Content aktif tidak tersedia."
                    )
                }
            }

            is KioskContentUiState.Empty -> {

                KioskStatusScreen(
                    modifier =
                        Modifier.fillMaxSize(),

                    title =
                        "DPR KIOSK",

                    message =
                        state.message
                )
            }

            is KioskContentUiState.Error -> {

                KioskStatusScreen(
                    modifier =
                        Modifier.fillMaxSize(),

                    title =
                        "DPR KIOSK",

                    message =
                        state.message
                )
            }
        }
    }
}

private fun captureAndUploadScreen(

    command:
    RemoteCommandEvent.CaptureScreen,

    remoteScreenTestViewModel:
    RemoteScreenTestViewModel,

    remoteScreenCaptureManager:
    RemoteScreenCaptureManager,

    remoteCommandViewModel:
    RemoteCommandViewModel
) {

    android.util.Log.d(
        "RemoteScreen",
        "captureAndUploadScreen(): " +
                "Command ID=${command.commandId}, " +
                "Session ID=${command.sessionId}"
    )


    remoteScreenTestViewModel
        .captureAndUploadScreen(

            sessionId =
                command.sessionId,

            captureManager =
                remoteScreenCaptureManager

        ) { success, message ->

            android.util.Log.d(
                "RemoteScreen",
                "Capture/Upload Result: " +
                        "success=$success, " +
                        "message=$message"
            )


            if (success) {

                android.util.Log.d(
                    "RemoteScreen",
                    "Capture screen berhasil. " +
                            "Command ID=${command.commandId}"
                )

                remoteCommandViewModel
                    .reportCaptureScreenExecuted(
                        commandId =
                            command.commandId
                    )

            } else {

                android.util.Log.e(
                    "RemoteScreen",
                    "Capture screen gagal. " +
                            "Command ID=${command.commandId}, " +
                            "error=$message"
                )

                remoteCommandViewModel
                    .reportCaptureScreenFailed(

                        commandId =
                            command.commandId,

                        errorMessage =
                            message
                    )
            }
        }
}

@Composable
private fun KioskStatusScreen(
    modifier: Modifier = Modifier,

    title: String,

    message: String
) {

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Text(
            text =
                title,

            fontSize =
                36.sp,

            fontWeight =
                FontWeight.ExtraBold,

            color =
                Color(0xFFFFB700)
        )

        Text(
            modifier =
                Modifier
                    .padding(
                        top = 24.dp
                    ),

            text =
                message,

            fontSize =
                24.sp,

            fontWeight =
                FontWeight.Bold,

            color =
                Color(0xFF212121)
        )
    }
}