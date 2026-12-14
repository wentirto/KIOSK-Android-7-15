package com.dpr.kiosk.feature.registration

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import android.widget.Toast

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.dpr.kiosk.core.network.model.AvailableDisplay
import com.dpr.kiosk.core.settings.HtmlFullscreenTimeoutPreferences


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    deviceUuid: String,
    uiState: RegistrationUiState,
    availableDisplays: List<AvailableDisplay>,
    isLoadingDisplays: Boolean,
    displayLoadError: String?,
    isRegisteredDevice: Boolean,
    registeredDisplayId: Long?,
    onConnectClick: (Long, String, String) -> Unit,
    onRecoveryClick: (Long, String, String) -> Unit,
    onScreenSleepClick: () -> Unit,
    onRetryLoadDisplays: () -> Unit,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    val htmlTimeoutPreferences =
        remember {
            HtmlFullscreenTimeoutPreferences(
                context.applicationContext
            )
        }

    var htmlTimeoutSeconds by remember {
        mutableStateOf(
            htmlTimeoutPreferences
                .getTimeoutSeconds()
        )
    }

    var showHtmlTimeoutDialog by remember {
        mutableStateOf(false)
    }

    var htmlTimeoutInput by remember {
        mutableStateOf(
            htmlTimeoutSeconds.toString()
        )
    }

    var htmlTimeoutError by remember {
        mutableStateOf<String?>(null)
    }

    var selectedDisplay by remember {
        mutableStateOf<AvailableDisplay?>(null)
    }

    var dropdownExpanded by remember {
        mutableStateOf(false)
    }

    var showRegistrationPinDialog by remember {
        mutableStateOf(false)
    }

    var registrationPinInput by remember {
        mutableStateOf("")
    }

    var registrationPinError by remember {
        mutableStateOf<String?>(null)
    }

    var registrationPinMode by remember {
        mutableStateOf(RegistrationPinMode.REGISTER)
    }

    LaunchedEffect(
        availableDisplays,
        registeredDisplayId,
        isRegisteredDevice
    ) {

        if (
            isRegisteredDevice &&
            registeredDisplayId != null
        ) {

            selectedDisplay =
                availableDisplays.firstOrNull {
                    it.id == registeredDisplayId
                }

        } else if (!isRegisteredDevice) {

            if (
                selectedDisplay != null &&
                availableDisplays.none {
                    it.id == selectedDisplay?.id
                }
            ) {

                selectedDisplay = null
            }
        }
    }

    val selectedDisplayId =
        selectedDisplay?.id


    val selectedDisplayToken =
        selectedDisplay?.token


    val displayLabel =
        selectedDisplay?.let {
            "${it.token} - (${it.name})"
        } ?: ""

    val isBusy =
        isLoadingDisplays ||
                uiState is RegistrationUiState.Loading

    Column(

        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Text(
            text = "DPR KIOSK",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFB700)
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text = "Pilih Display",

            modifier =
                Modifier.fillMaxWidth(),

            fontWeight =
                FontWeight.Bold,

            fontSize =
                18.sp
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )

        when {

            isLoadingDisplays -> {

                CircularProgressIndicator()

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(
                    "Mengambil daftar Display..."
                )
            }

            displayLoadError != null -> {

                Text(
                    text = displayLoadError,

                    modifier =
                        Modifier.fillMaxWidth(),

                    color =
                        MaterialTheme
                            .colorScheme
                            .error
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Button(
                    onClick =
                        onRetryLoadDisplays,

                    enabled =
                        !isBusy,

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        "COBA LAGI"
                    )
                }
            }

            availableDisplays.isEmpty() -> {

                Text(
                    text =
                        if (isRegisteredDevice) {

                            "Display perangkat terdaftar tidak ditemukan."

                        } else {

                            "Tidak ada Display yang tersedia."
                        },

                    modifier =
                        Modifier.fillMaxWidth(),

                    color =
                        MaterialTheme
                            .colorScheme
                            .error
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Button(
                    onClick =
                        onRetryLoadDisplays,

                    enabled =
                        !isBusy,

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        "MUAT ULANG"
                    )
                }
            }

            else -> {

                ExposedDropdownMenuBox(

                    expanded =
                        dropdownExpanded,

                    onExpandedChange = {

                        if (!isBusy) {

                            dropdownExpanded =
                                !dropdownExpanded
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    OutlinedTextField(

                        value =
                            displayLabel,

                        onValueChange = {},

                        readOnly = true,

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .menuAnchor(),

                        label = {

                            Text(
                                "Token Display - Nama Display"
                            )
                        },

                        placeholder = {

                            Text(
                                "Pilih Display"
                            )
                        },

                        trailingIcon = {

                            ExposedDropdownMenuDefaults
                                .TrailingIcon(
                                    expanded =
                                        dropdownExpanded
                                )
                        },

                        enabled =
                            !isBusy,

                        singleLine =
                            false
                    )


                    DropdownMenu(

                        expanded =
                            dropdownExpanded,

                        onDismissRequest = {

                            dropdownExpanded =
                                false
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        availableDisplays.forEach {
                                display ->

                            DropdownMenuItem(

                                text = {

                                    Text(
                                        text =
                                            "${display.token} - (${display.name})",

                                        fontWeight =
                                            FontWeight.Medium
                                    )
                                },

                                onClick = {

                                    selectedDisplay =
                                        display

                                    dropdownExpanded =
                                        false
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(
            modifier =
                Modifier.height(20.dp)
        )

        when (uiState) {

            is RegistrationUiState.Idle -> Unit

            is RegistrationUiState.Loading -> {

                CircularProgressIndicator()

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(

                    if (isRegisteredDevice) {

                        "Menghubungkan perangkat..."

                    } else {

                        "Memproses perangkat..."
                    }
                )
            }

            is RegistrationUiState.Success -> {

                Text(

                    text =
                        uiState.message,

                    color =
                        MaterialTheme
                            .colorScheme
                            .primary,

                    fontWeight =
                        FontWeight.Bold
                )
            }

            is RegistrationUiState.Error -> {

                Text(

                    text =
                        uiState.message,

                    color =
                        MaterialTheme
                            .colorScheme
                            .error,

                    fontWeight =
                        FontWeight.Bold
                )
            }
        }

        if (selectedDisplayId != null) {

            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )

            Button(

                onClick = {

                    val displayId =
                        selectedDisplayId

                    val displayToken =
                        selectedDisplayToken

                    if (
                        displayToken.isNullOrBlank()
                    ) {
                        return@Button
                    }

                    if (isRegisteredDevice) {

                        onConnectClick(
                            displayId,
                            displayToken,
                            ""
                        )

                    } else {

                        registrationPinMode =
                            RegistrationPinMode.REGISTER

                        registrationPinInput =
                            ""

                        registrationPinError =
                            null

                        showRegistrationPinDialog =
                            true
                    }
                },

                enabled =
                    !isBusy &&
                            !selectedDisplayToken
                                .isNullOrBlank(),

                modifier =
                    Modifier.fillMaxWidth(),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            Color(0xFFFFB700),

                        contentColor =
                            Color.Black
                    )
            ) {

                Text(

                    text =
                        "CONNECT",

                    fontWeight =
                        FontWeight.Bold
                )
            }

            if (!isRegisteredDevice) {

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                Button(

                    onClick = {

                        val displayId =
                            selectedDisplayId

                        val displayToken =
                            selectedDisplayToken

                        if (
                            displayToken.isNullOrBlank()
                        ) {
                            return@Button
                        }

                        registrationPinMode =
                            RegistrationPinMode.RECOVERY

                        registrationPinInput =
                            ""

                        registrationPinError =
                            null

                        showRegistrationPinDialog =
                            true
                    },

                    enabled =
                        !isBusy &&
                                !selectedDisplayToken
                                    .isNullOrBlank(),

                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme
                                    .colorScheme
                                    .secondaryContainer,

                            contentColor =
                                MaterialTheme
                                    .colorScheme
                                    .onSecondaryContainer
                        )
                ) {

                    Text(

                        text =
                            "RECOVERY",

                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }
        }

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        Text(

            text =
                "Device UUID",

            modifier =
                Modifier.fillMaxWidth(),

            fontWeight =
                FontWeight.Bold
        )

        Spacer(
            modifier =
                Modifier.height(4.dp)
        )

        Text(

            text =
                deviceUuid,

            modifier =
                Modifier.fillMaxWidth(),

            fontSize =
                12.sp
        )

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        Button(

            onClick =
                onScreenSleepClick,

            enabled =
                !isBusy,

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Text(
                "SCREEN SLEEP"
            )
        }

        Button(

            onClick = {

                try {

                    context.startActivity(
                        Intent(
                            Settings
                                .ACTION_ACCESSIBILITY_SETTINGS
                        )
                    )

                } catch (
                    _: ActivityNotFoundException
                ) {

                    Toast.makeText(

                        context,

                        "Pengaturan aksesibilitas tidak tersedia.",

                        Toast.LENGTH_LONG

                    ).show()
                }
            },

            enabled =
                !isBusy,

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Text(
                "SETTINGS AKSESIBILITAS"
            )
        }

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        Button(

            onClick = {

                try {

                    context.startActivity(
                        Intent(
                            Settings.ACTION_SETTINGS
                        )
                    )

                } catch (
                    _: ActivityNotFoundException
                ) {

                    Toast.makeText(

                        context,

                        "Menu Pengaturan tidak tersedia.",

                        Toast.LENGTH_LONG

                    ).show()
                }
            },

            enabled =
                !isBusy,

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Text(
                "SETTINGS"
            )
        }

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        Button(

            onClick = {

                htmlTimeoutInput =
                    htmlTimeoutSeconds.toString()

                htmlTimeoutError =
                    null

                showHtmlTimeoutDialog =
                    true
            },

            enabled =
                !isBusy,

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text =
                        "HTML TIMEOUT",

                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    text =
                        "$htmlTimeoutSeconds DETIK",

                    fontSize =
                        12.sp
                )
            }
        }
    }

    if (showRegistrationPinDialog) {

        val isRecovery =
            registrationPinMode ==
                    RegistrationPinMode.RECOVERY

        AlertDialog(

            onDismissRequest = {

                if (!isBusy) {

                    showRegistrationPinDialog =
                        false

                    registrationPinInput =
                        ""

                    registrationPinError =
                        null
                }
            },

            title = {

                Text(

                    text =
                        if (isRecovery) {

                            "RECOVERY PERANGKAT"

                        } else {

                            "REGISTRASI PERANGKAT"
                        },

                    fontWeight =
                        FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(

                        text =
                            if (isRecovery) {

                                "Masukkan PIN Admin untuk mengembalikan perangkat yang sebelumnya sudah terdaftar."

                            } else {

                                "Masukkan PIN Admin untuk mendaftarkan perangkat ke Display yang dipilih."
                            }
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    OutlinedTextField(

                        value =
                            registrationPinInput,

                        onValueChange = { value ->

                            if (
                                value.all {
                                    it.isDigit()
                                } &&
                                value.length <= 6
                            ) {

                                registrationPinInput =
                                    value

                                registrationPinError =
                                    null
                            }
                        },

                        label = {

                            Text(
                                "PIN Admin"
                            )
                        },

                        placeholder = {

                            Text(
                                "6 digit"
                            )
                        },

                        singleLine =
                            true,

                        visualTransformation =
                            PasswordVisualTransformation(),

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.NumberPassword
                            ),

                        isError =
                            registrationPinError != null,

                        supportingText = {

                            if (
                                registrationPinError != null
                            ) {

                                Text(
                                    registrationPinError!!
                                )

                            } else {

                                Text(
                                    "PIN harus terdiri dari 6 digit."
                                )
                            }
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    )
                }
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        val pin =
                            registrationPinInput.trim()

                        if (
                            pin.length != 6 ||
                            !pin.all {
                                it.isDigit()
                            }
                        ) {

                            registrationPinError =
                                "PIN Admin harus terdiri dari 6 digit."

                            return@TextButton
                        }

                        val displayId =
                            selectedDisplayId

                        val displayToken =
                            selectedDisplayToken

                        if (
                            displayId == null ||
                            displayToken.isNullOrBlank()
                        ) {

                            registrationPinError =
                                "Display belum dipilih."

                            return@TextButton
                        }

                        showRegistrationPinDialog =
                            false

                        if (isRecovery) {

                            onRecoveryClick(
                                displayId,
                                displayToken,
                                pin
                            )

                        } else {

                            onConnectClick(
                                displayId,
                                displayToken,
                                pin
                            )
                        }
                    },

                    enabled =
                        !isBusy &&
                                registrationPinInput.length == 6
                ) {

                    Text(
                        "VERIFIKASI"
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {

                        if (!isBusy) {

                            showRegistrationPinDialog =
                                false

                            registrationPinInput =
                                ""

                            registrationPinError =
                                null
                        }
                    }
                ) {

                    Text(
                        "BATAL"
                    )
                }
            }
        )
    }

    if (showHtmlTimeoutDialog) {

        AlertDialog(

            onDismissRequest = {

                showHtmlTimeoutDialog =
                    false
            },


            title = {

                Text(
                    text =
                        "HTML TIMEOUT",

                    fontWeight =
                        FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text =
                            "Atur berapa lama konten HTML berada dalam mode fullscreen sebelum kembali ke Home dan posisi Spot semula."
                    )

                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )

                    OutlinedTextField(

                        value =
                            htmlTimeoutInput,

                        onValueChange = { value ->

                            if (
                                value.all {
                                    it.isDigit()
                                }
                            ) {

                                htmlTimeoutInput =
                                    value

                                htmlTimeoutError =
                                    null
                            }
                        },

                        label = {

                            Text(
                                "Waktu"
                            )
                        },

                        suffix = {

                            Text(
                                "detik"
                            )
                        },

                        singleLine =
                            true,

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Number
                            ),

                        isError =
                            htmlTimeoutError != null,

                        supportingText = {

                            if (
                                htmlTimeoutError != null
                            ) {

                                Text(
                                    htmlTimeoutError!!
                                )

                            } else {

                                Text(
                                    "Minimum 5 detik, maksimum 3600 detik."
                                )
                            }
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    )
                }
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        val seconds =
                            htmlTimeoutInput
                                .toIntOrNull()


                        when {

                            seconds == null -> {

                                htmlTimeoutError =
                                    "Masukkan angka yang valid."
                            }

                            seconds <
                                    HtmlFullscreenTimeoutPreferences
                                        .MIN_TIMEOUT_SECONDS -> {

                                htmlTimeoutError =
                                    "Minimum ${HtmlFullscreenTimeoutPreferences.MIN_TIMEOUT_SECONDS} detik."
                            }

                            seconds >
                                    HtmlFullscreenTimeoutPreferences
                                        .MAX_TIMEOUT_SECONDS -> {

                                htmlTimeoutError =
                                    "Maksimum ${HtmlFullscreenTimeoutPreferences.MAX_TIMEOUT_SECONDS} detik."
                            }

                            else -> {

                                htmlTimeoutPreferences
                                    .setTimeoutSeconds(
                                        seconds
                                    )

                                htmlTimeoutSeconds =
                                    seconds

                                showHtmlTimeoutDialog =
                                    false

                                Toast.makeText(

                                    context,

                                    "HTML Timeout disimpan: $seconds detik",

                                    Toast.LENGTH_SHORT

                                ).show()
                            }
                        }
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

private enum class RegistrationPinMode {

    REGISTER,

    RECOVERY
}