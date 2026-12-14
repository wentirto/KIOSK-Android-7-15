package com.dpr.kiosk

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast

import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel

import com.dpr.kiosk.core.device.DeviceUuidManager
import com.dpr.kiosk.core.kiosk.KioskDevicePolicyManager
import com.dpr.kiosk.core.screen.ScreenSleepController
import com.dpr.kiosk.core.screen.ScreenSleepPreferences
import com.dpr.kiosk.core.screen.ScreenSleepScheduler
import com.dpr.kiosk.core.screen.ScreenSleepSettings
import com.dpr.kiosk.core.screen.ScreenSleepSettingsScreen
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.core.settings.HtmlFullscreenTimeoutPreferences

import com.dpr.kiosk.feature.kiosk.KioskHomeScreen
import com.dpr.kiosk.feature.registration.RegistrationScreen
import com.dpr.kiosk.feature.registration.RegistrationUiState
import com.dpr.kiosk.feature.registration.RegistrationViewModel
import com.dpr.kiosk.feature.remote.screen.RemoteScreenCaptureManager

import com.dpr.kiosk.ui.theme.DPRKIOSKAPPSTheme


class MainActivity : ComponentActivity() {
    private var returnToAdminMenuOnResume = false

    private val reopenAdminMenu = mutableStateOf(false)

    private lateinit var screenSleepController: ScreenSleepController

    private lateinit var kioskDevicePolicyManager: KioskDevicePolicyManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        kioskDevicePolicyManager =
            KioskDevicePolicyManager(this)

        kioskDevicePolicyManager.configureKiosk()

        screenSleepController =
            ScreenSleepController(window)

        hideSystemBars()

        setContent {

            DPRKIOSKAPPSTheme {

                val context =
                    LocalContext.current

                val secureStorage =
                    remember {
                        SecureStorage(
                            applicationContext
                        )
                    }

                val deviceUuidManager =
                    remember {
                        DeviceUuidManager(
                            applicationContext
                        )
                    }

                val registrationViewModel:
                        RegistrationViewModel =
                    viewModel()

                val screenSleepPreferences =
                    remember {
                        ScreenSleepPreferences(
                            applicationContext
                        )
                    }

                val screenSleepScheduler =
                    remember {

                        ScreenSleepScheduler(
                            screenSleepController =
                                screenSleepController,

                            preferences =
                                screenSleepPreferences,

                            scope =
                                lifecycleScope
                        )
                    }

                LaunchedEffect(
                    screenSleepScheduler
                ) {

                    screenSleepScheduler.start()
                }

                val htmlTimeoutPreferences =
                    remember {

                        HtmlFullscreenTimeoutPreferences(
                            applicationContext
                        )
                    }

                var showScreenSleepSettings
                        by remember {
                            mutableStateOf(false)
                        }

                var showAdminPinDialog
                        by remember {
                            mutableStateOf(false)
                        }

                var showAdminControlsDialog
                        by remember {
                            mutableStateOf(false)
                        }

                var showAdminSettingsPage
                        by remember {
                            mutableStateOf(false)
                        }

                var showHtmlTimeoutDialog
                        by remember {
                            mutableStateOf(false)
                        }

                var adminPinInput
                        by remember {
                            mutableStateOf("")
                        }

                var adminPinDialogError
                        by remember {
                            mutableStateOf<String?>(null)
                        }

                var htmlTimeoutInput
                        by remember {

                            mutableStateOf(
                                htmlTimeoutPreferences
                                    .getTimeoutSeconds()
                                    .toString()
                            )
                        }

                val reopenAdminMenuRequest by
                reopenAdminMenu

                LaunchedEffect(
                    reopenAdminMenuRequest
                ) {

                    if (reopenAdminMenuRequest) {

                        showAdminControlsDialog =
                            true

                        reopenAdminMenu.value =
                            false
                    }
                }

                val screenSleepSettings by
                screenSleepPreferences
                    .settings
                    .collectAsState(
                        initial =
                            ScreenSleepSettings()
                    )

                val remoteScreenCaptureManager =
                    remember {

                        RemoteScreenCaptureManager(
                            context.applicationContext
                        )
                    }

                var screenCapturePermissionResult
                        by remember {
                            mutableStateOf<Boolean?>(null)
                        }

                val screenCaptureLauncher =
                    rememberLauncherForActivityResult(
                        contract =
                            ActivityResultContracts
                                .StartActivityForResult()
                    ) { result ->

                        if (
                            result.resultCode ==
                            Activity.RESULT_OK &&
                            result.data != null
                        ) {

                            Log.d(
                                "RemoteScreen",
                                "MediaProjection permission diberikan."
                            )

                            remoteScreenCaptureManager
                                .startCaptureService()

                            remoteScreenCaptureManager
                                .setPermissionResult(
                                    resultCode =
                                        result.resultCode,

                                    data =
                                        result.data!!
                                )

                            screenCapturePermissionResult =
                                true

                        } else {

                            Log.d(
                                "RemoteScreen",
                                "MediaProjection permission ditolak."
                            )

                            screenCapturePermissionResult =
                                false
                        }
                    }

                val requestScreenCapture:
                            () -> Unit = {

                    if (
                        !remoteScreenCaptureManager
                            .isReady()
                    ) {

                        screenCapturePermissionResult =
                            null

                        screenCaptureLauncher.launch(
                            remoteScreenCaptureManager
                                .createScreenCaptureIntent()
                        )

                    } else {

                        Log.d(
                            "RemoteScreen",
                            "MediaProjection sudah tersedia."
                        )
                    }
                }

                var isRegistered
                        by remember {
                            mutableStateOf<Boolean?>(null)
                        }

                var isConnected
                        by remember {
                            mutableStateOf(false)
                        }

                var deviceUuid
                        by remember {
                            mutableStateOf<String?>(null)
                        }

                var registeredDisplayId
                        by remember {
                            mutableStateOf<Long?>(null)
                        }

                var registeredDisplayName
                        by remember {
                            mutableStateOf<String?>(null)
                        }

                DisposableEffect(
                    screenSleepController,
                    isRegistered,
                    registeredDisplayId,
                    showAdminPinDialog,
                    showAdminControlsDialog,
                    showAdminSettingsPage
                ) {

                    screenSleepController
                        .setAdminGestureListener {

                            if (
                                isRegistered == true &&
                                registeredDisplayId != null &&
                                registeredDisplayId!! > 0L &&
                                !showAdminPinDialog &&
                                !showAdminControlsDialog &&
                                !showAdminSettingsPage
                            ) {

                                adminPinInput =
                                    ""

                                adminPinDialogError =
                                    null

                                showAdminPinDialog =
                                    true
                            }
                        }

                    onDispose {

                        screenSleepController
                            .setAdminGestureListener(
                                null
                            )
                    }
                }

                LaunchedEffect(Unit) {

                    val uuid =
                        deviceUuidManager
                            .getOrCreateDeviceUuid()

                    deviceUuid =
                        uuid

                    val registered =
                        secureStorage
                            .isRegistered()

                    isRegistered =
                        registered

                    if (registered) {

                        registeredDisplayId =
                            secureStorage
                                .getDisplayId()
                                ?.takeIf {
                                    it > 0L
                                }

                        isConnected =
                            true

                    } else {

                        registeredDisplayId =
                            null

                        registeredDisplayName =
                            null

                        isConnected =
                            false
                    }

                    registrationViewModel
                        .loadAvailableDisplays(
                            uuid
                        )
                }

                LaunchedEffect(
                    registrationViewModel.uiState
                ) {

                    if (
                        registrationViewModel
                            .uiState
                                is RegistrationUiState.Success &&
                        isRegistered == false
                    ) {

                        registeredDisplayId =
                            secureStorage
                                .getDisplayId()
                                ?.takeIf {
                                    it > 0L
                                }

                        isRegistered =
                            true

                        isConnected =
                            true
                    }
                }

                when {

                    isRegistered == null ||
                            deviceUuid == null -> {

                        Column(
                            modifier =
                                Modifier.fillMaxSize(),

                            horizontalAlignment =
                                Alignment.CenterHorizontally,

                            verticalArrangement =
                                Arrangement.Center
                        ) {

                            CircularProgressIndicator()

                            Text(
                                text =
                                    "Memeriksa perangkat...",

                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
                            )
                        }
                    }

                    showAdminSettingsPage &&
                            isRegistered == true -> {

                        RegistrationScreen(

                            deviceUuid =
                                deviceUuid!!,

                            uiState =
                                registrationViewModel.uiState,

                            availableDisplays =
                                registrationViewModel.availableDisplays,

                            isLoadingDisplays =
                                registrationViewModel.isLoadingDisplays,

                            displayLoadError =
                                registrationViewModel.displayLoadError,

                            isRegisteredDevice =
                                true,

                            registeredDisplayId =
                                registeredDisplayId,

                            onConnectClick = {
                                    displayId,
                                    _,
                                    _ ->

                                if (displayId == registeredDisplayId) {
                                    showAdminSettingsPage = false
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Display tidak sesuai dengan perangkat ini.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },

                            onRecoveryClick = { _, _, _ ->
                                // Recovery tidak digunakan pada perangkat terdaftar.
                            },

                            onScreenSleepClick = {
                                screenSleepController.screenOn()
                                showScreenSleepSettings = true
                            },

                            onRetryLoadDisplays = {
                                registrationViewModel.loadAvailableDisplays(
                                    deviceUuid
                                )
                            }
                        )
                    }

                    isConnected &&
                            isRegistered == true -> {

                        KioskHomeScreen(

                            onRequestScreenCapture =
                                requestScreenCapture,

                            onScreenCapturePermissionResult = {
                                    granted ->

                                Log.d(
                                    "RemoteScreen",
                                    "Permission result diterima: $granted"
                                )
                            },

                            remoteScreenCaptureManager =
                                remoteScreenCaptureManager
                        )
                    }

                    else -> {

                        RegistrationScreen(

                            deviceUuid =
                                deviceUuid!!,

                            uiState =
                                registrationViewModel
                                    .uiState,

                            availableDisplays =
                                registrationViewModel
                                    .availableDisplays,

                            isLoadingDisplays =
                                registrationViewModel
                                    .isLoadingDisplays,

                            displayLoadError =
                                registrationViewModel
                                    .displayLoadError,

                            isRegisteredDevice =
                                isRegistered == true,

                            registeredDisplayId =
                                registeredDisplayId,

                            onConnectClick = {
                                    displayId,
                                    displayToken,
                                    adminPin ->

                                if (isRegistered == true) {

                                    if (
                                        registeredDisplayId ==
                                        displayId
                                    ) {

                                        isConnected =
                                            true

                                    } else {

                                        Log.w(
                                            "Registration",
                                            "CONNECT ditolak: Display tidak sesuai perangkat terdaftar."
                                        )
                                    }

                                } else {

                                    val uuid =
                                        deviceUuid

                                    if (uuid == null) {

                                        Log.e(
                                            "Registration",
                                            "REGISTER gagal: Device UUID tidak tersedia."
                                        )

                                        return@RegistrationScreen
                                    }

                                    registrationViewModel
                                        .verifyAdminPin(

                                            displayId =
                                                displayId,

                                            pin =
                                                adminPin

                                        ) { verified ->

                                            if (verified) {

                                                registrationViewModel
                                                    .registerDevice(

                                                        deviceUuid =
                                                            uuid,

                                                        displayId =
                                                            displayId,

                                                        displayToken =
                                                            displayToken
                                                    )

                                            } else {

                                                Log.w(
                                                    "Registration",
                                                    "REGISTER ditolak: PIN Admin tidak valid."
                                                )
                                            }
                                        }
                                }
                            },

                            onRecoveryClick = {
                                    displayId,
                                    displayToken,
                                    adminPin ->

                                val uuid =
                                    deviceUuid

                                if (uuid == null) {

                                    Log.e(
                                        "Registration",
                                        "RECOVERY gagal: Device UUID tidak tersedia."
                                    )

                                    return@RegistrationScreen
                                }

                                registrationViewModel
                                    .verifyAdminPin(

                                        displayId =
                                            displayId,

                                        pin =
                                            adminPin

                                    ) { verified ->

                                        if (verified) {

                                            registrationViewModel
                                                .recoverDevice(

                                                    deviceUuid =
                                                        uuid,

                                                    displayId =
                                                        displayId,

                                                    displayToken =
                                                        displayToken,

                                                    adminPin =
                                                        adminPin
                                                )

                                        } else {

                                            Log.w(
                                                "Registration",
                                                "RECOVERY ditolak: PIN Admin tidak valid."
                                            )
                                        }
                                    }
                            },

                            onScreenSleepClick = {

                                showScreenSleepSettings =
                                    true
                            },

                            onRetryLoadDisplays = {

                                registrationViewModel
                                    .loadAvailableDisplays(
                                        deviceUuid
                                    )
                            }
                        )
                    }
                }

                if (
                    showScreenSleepSettings
                ) {

                    ScreenSleepSettingsScreen(

                        preferences =
                            screenSleepPreferences,

                        initialSettings =
                            screenSleepSettings,

                        onSaved = {

                            showScreenSleepSettings =
                                false

                            showAdminControlsDialog =
                                false
                        },

                        onCancel = {

                            showScreenSleepSettings =
                                false

                            showAdminControlsDialog =
                                false
                        }
                    )
                }

                if (
                    showAdminPinDialog
                ) {

                    AlertDialog(

                        onDismissRequest = {

                            showAdminPinDialog =
                                false

                            adminPinInput =
                                ""

                            adminPinDialogError =
                                null

                            registrationViewModel
                                .resetAdminPinVerification()
                        },

                        title = {

                            Text(
                                "PIN Admin"
                            )
                        },

                        text = {

                            Column {

                                Text(
                                    "Masukkan PIN Admin untuk membuka pengaturan KIOSK."
                                )

                                OutlinedTextField(

                                    value =
                                        adminPinInput,

                                    onValueChange = { value ->

                                        adminPinInput =
                                            value
                                                .filter {
                                                    it in '0'..'9'
                                                }
                                                .take(6)

                                        adminPinDialogError =
                                            null
                                    },

                                    label = {

                                        Text(
                                            "PIN Admin (6 digit)"
                                        )
                                    },

                                    singleLine =
                                        true,

                                    visualTransformation =
                                        androidx.compose.ui.text.input.PasswordVisualTransformation(),

                                    keyboardOptions =
                                        androidx.compose.foundation.text.KeyboardOptions(
                                            keyboardType =
                                                androidx.compose.ui.text.input.KeyboardType.NumberPassword
                                        ),

                                    enabled =
                                        !registrationViewModel
                                            .isVerifyingAdminPin
                                )

                                adminPinDialogError
                                    ?.let { message ->

                                        Text(
                                            text =
                                                message,

                                            color =
                                                MaterialTheme
                                                    .colorScheme
                                                    .error
                                        )
                                    }
                            }
                        },

                        confirmButton = {

                            Button(

                                enabled =
                                    adminPinInput.length ==
                                            6 &&
                                            !registrationViewModel
                                                .isVerifyingAdminPin,

                                onClick = {

                                    val displayId =
                                        registeredDisplayId

                                    if (
                                        displayId == null ||
                                        displayId <= 0L
                                    ) {

                                        adminPinDialogError =
                                            "Display perangkat tidak ditemukan."

                                        return@Button
                                    }

                                    registrationViewModel
                                        .verifyAdminPin(

                                            displayId =
                                                displayId,

                                            pin =
                                                adminPinInput

                                        ) { verified ->

                                            if (
                                                verified
                                            ) {

                                                adminPinInput =
                                                    ""

                                                adminPinDialogError =
                                                    null

                                                showAdminPinDialog =
                                                    false

                                                showAdminSettingsPage =
                                                    true

                                            } else {

                                                adminPinDialogError =
                                                    registrationViewModel
                                                        .adminPinError
                                                        ?: "PIN Admin tidak sesuai."
                                            }
                                        }
                                }
                            ) {

                                if (
                                    registrationViewModel
                                        .isVerifyingAdminPin
                                ) {

                                    CircularProgressIndicator()

                                } else {

                                    Text(
                                        "VERIFIKASI"
                                    )
                                }
                            }
                        },

                        dismissButton = {

                            TextButton(

                                enabled =
                                    !registrationViewModel
                                        .isVerifyingAdminPin,

                                onClick = {

                                    showAdminPinDialog =
                                        false

                                    adminPinInput =
                                        ""

                                    adminPinDialogError =
                                        null

                                    registrationViewModel
                                        .resetAdminPinVerification()
                                }

                            ) {

                                Text(
                                    "BATAL"
                                )
                            }
                        }
                    )
                }

                if (
                    showAdminControlsDialog
                ) {

                    AlertDialog(

                        onDismissRequest = {

                            showAdminControlsDialog =
                                false
                        },

                        title = {

                            Text(
                                "Pengaturan Admin"
                            )
                        },

                        text = {

                            Column {

                                Text(
                                    text =
                                        "Pilih pengaturan yang ingin dibuka."
                                )

                                TextButton(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    onClick = {

                                        showAdminControlsDialog =
                                            false

                                        screenSleepController
                                            .screenOn()

                                        showScreenSleepSettings =
                                            true
                                    }

                                ) {

                                    Text(
                                        "SCREEN SLEEP"
                                    )
                                }

                                TextButton(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    onClick = {

                                        showAdminControlsDialog =
                                            false

                                        screenSleepController
                                            .screenOn()

                                        returnToAdminMenuOnResume =
                                            true

                                        try {

                                            startActivity(
                                                Intent(
                                                    Settings
                                                        .ACTION_ACCESSIBILITY_SETTINGS
                                                )
                                            )

                                        } catch (
                                            e: Exception
                                        ) {

                                            Log.e(
                                                "AdminSettings",
                                                "Gagal membuka Accessibility Settings.",
                                                e
                                            )

                                            Toast.makeText(
                                                context,
                                                "Accessibility Settings tidak dapat dibuka.",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            returnToAdminMenuOnResume =
                                                false

                                            showAdminControlsDialog =
                                                true
                                        }
                                    }

                                ) {

                                    Text(
                                        "ACCESSIBILITY SETTINGS"
                                    )
                                }

                                TextButton(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    onClick = {

                                        showAdminControlsDialog =
                                            false

                                        screenSleepController
                                            .screenOn()

                                        returnToAdminMenuOnResume =
                                            true

                                        try {

                                            startActivity(
                                                Intent(
                                                    Settings
                                                        .ACTION_SETTINGS
                                                )
                                            )

                                        } catch (
                                            e: Exception
                                        ) {

                                            Log.e(
                                                "AdminSettings",
                                                "Gagal membuka Android Settings.",
                                                e
                                            )

                                            Toast.makeText(
                                                context,
                                                "Settings tidak dapat dibuka.",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            returnToAdminMenuOnResume =
                                                false

                                            showAdminControlsDialog =
                                                true
                                        }
                                    }

                                ) {

                                    Text(
                                        "SETTINGS"
                                    )
                                }

                                TextButton(

                                    modifier =
                                        Modifier.fillMaxWidth(),

                                    onClick = {

                                        showAdminControlsDialog =
                                            false

                                        screenSleepController
                                            .screenOn()

                                        htmlTimeoutInput =
                                            htmlTimeoutPreferences
                                                .getTimeoutSeconds()
                                                .toString()

                                        showHtmlTimeoutDialog =
                                            true
                                    }

                                ) {

                                    Text(
                                        "HTML TIMEOUT"
                                    )
                                }
                            }
                        },

                        confirmButton = {

                            TextButton(

                                onClick = {

                                    showAdminControlsDialog =
                                        false
                                }

                            ) {

                                Text(
                                    "TUTUP"
                                )
                            }
                        }
                    )
                }

                if (
                    showHtmlTimeoutDialog
                ) {

                    AlertDialog(

                        onDismissRequest = {

                            showHtmlTimeoutDialog =
                                false

                            showAdminControlsDialog =
                                true
                        },

                        title = {

                            Text(
                                "HTML Timeout"
                            )
                        },

                        text = {

                            Column {

                                Text(
                                    "Tentukan waktu timeout fullscreen HTML dalam detik."
                                )

                                OutlinedTextField(

                                    value =
                                        htmlTimeoutInput,

                                    onValueChange = { value ->

                                        htmlTimeoutInput =
                                            value
                                                .filter {
                                                    it in '0'..'9'
                                                }
                                                .take(4)
                                    },

                                    label = {

                                        Text(
                                            "Timeout (detik)"
                                        )
                                    },

                                    singleLine =
                                        true
                                )

                                Text(
                                    text =
                                        "Minimum 5 detik, maksimum 3600 detik."
                                )
                            }
                        },

                        confirmButton = {

                            Button(

                                onClick = {

                                    val seconds =
                                        htmlTimeoutInput
                                            .toIntOrNull()

                                    if (
                                        seconds == null ||
                                        seconds < 5 ||
                                        seconds > 3600
                                    ) {

                                        Toast.makeText(
                                            context,
                                            "Timeout harus antara 5 sampai 3600 detik.",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        return@Button
                                    }

                                    htmlTimeoutPreferences
                                        .setTimeoutSeconds(
                                            seconds
                                        )

                                    showHtmlTimeoutDialog =
                                        false

                                    showAdminControlsDialog =
                                        true

                                    Toast.makeText(
                                        context,
                                        "HTML Timeout disimpan: $seconds detik.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }

                            ) {

                                Text(
                                    "SIMPAN"
                                )
                            }
                        },

                        dismissButton = {

                            TextButton(

                                onClick = {

                                    showHtmlTimeoutDialog =
                                        false

                                    showAdminControlsDialog =
                                        true
                                }

                            ) {

                                Text(
                                    "BATAL"
                                )
                            }
                        }
                    )
                }
            }
        }
    }

    private fun hideSystemBars() {

        WindowCompat.setDecorFitsSystemWindows(
            window,
            false
        )

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.R
        ) {

            val controller =
                WindowInsetsControllerCompat(
                    window,
                    window.decorView
                )

            controller.systemBarsBehavior =
                WindowInsetsControllerCompat
                    .BEHAVIOR_DEFAULT

            controller.hide(
                WindowInsetsCompat.Type.systemBars()
            )

        } else {

            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        }
    }

    override fun onResume() {
        super.onResume()

        hideSystemBars()

        if (returnToAdminMenuOnResume) {

            returnToAdminMenuOnResume =
                false

            reopenAdminMenu.value =
                true
        }

        Log.d(
            "DPR_KIOSK",
            "Fullscreen KIOSK diaktifkan."
        )
    }


    override fun onWindowFocusChanged(
        hasFocus: Boolean
    ) {
        super.onWindowFocusChanged(
            hasFocus
        )

        if (hasFocus) {
            hideSystemBars()
        }
    }

    override fun onStart() {
        super.onStart()

        Log.d(
            "MainActivity",
            "onStart"
        )

        try {

            screenSleepController
                .onAppForeground()

        } catch (
            e: Exception
        ) {

            Log.e(
                "MainActivity",
                "Gagal mengaktifkan kembali audio KIOSK.",
                e
            )
        }
    }

    override fun onStop() {

        try {

            screenSleepController
                .onAppBackground()

        } catch (
            e: Exception
        ) {

            Log.e(
                "MainActivity",
                "Gagal menghentikan audio KIOSK saat aplikasi background.",
                e
            )
        }

        Log.d(
            "MainActivity",
            "onStop"
        )

        super.onStop()
    }
}