package com.dpr.kiosk.feature.registration

import android.app.Application
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpr.kiosk.core.network.model.AdminPinVerifyResponse
import com.dpr.kiosk.core.network.model.AvailableDisplay
import com.dpr.kiosk.core.network.model.DeviceRecoveryRequest
import com.dpr.kiosk.core.network.model.RegisterDeviceRequest
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.data.repository.DeviceRegistrationRepository
import kotlinx.coroutines.launch

class RegistrationViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = DeviceRegistrationRepository()

    private val secureStorage =
        SecureStorage(application.applicationContext)

    var uiState by mutableStateOf<RegistrationUiState>(
        RegistrationUiState.Idle
    )
        private set

    var availableDisplays by mutableStateOf<List<AvailableDisplay>>(
        emptyList()
    )
        private set

    var isLoadingDisplays by mutableStateOf(false)
        private set

    var displayLoadError by mutableStateOf<String?>(null)
        private set

    var isVerifyingAdminPin by mutableStateOf(false)
        private set

    var adminPinError by mutableStateOf<String?>(null)
        private set

    var isAdminPinVerified by mutableStateOf(false)
        private set

    var verifiedAdminPinDisplayId by mutableStateOf<Long?>(null)
        private set

    private var adminPinVerificationAttempt = 0

    fun loadAvailableDisplays(deviceUuid: String? = null) {
        if (isLoadingDisplays) return

        viewModelScope.launch {
            isLoadingDisplays = true
            displayLoadError = null

            try {
                val response = repository.getAvailableDisplays(deviceUuid)

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body == null) {
                        availableDisplays = emptyList()
                        displayLoadError =
                            "Server tidak mengirimkan daftar Display."
                        return@launch
                    }

                    if (!body.success) {
                        availableDisplays = emptyList()
                        displayLoadError = body.message
                        return@launch
                    }

                    availableDisplays = body.data
                } else {
                    availableDisplays = emptyList()

                    val errorMessage = try {
                        response.errorBody()?.string()
                            ?: "Tidak ada respons error dari server."
                    } catch (_: Exception) {
                        "Tidak dapat membaca respons error server."
                    }

                    displayLoadError =
                        "Gagal mengambil daftar Display.\n\n" +
                                "HTTP ${response.code()}\n\n" +
                                errorMessage
                }
            } catch (_: Exception) {
                availableDisplays = emptyList()
                displayLoadError =
                    "Server tidak dapat dihubungi. Periksa koneksi lalu coba kembali."
            } finally {
                isLoadingDisplays = false
            }
        }
    }

    fun verifyAdminPin(
        displayId: Long,
        pin: String,
        onResult: (Boolean) -> Unit
    ) {
        if (isVerifyingAdminPin) {
            return
        }

        adminPinVerificationAttempt += 1
        val currentAttempt = adminPinVerificationAttempt

        isAdminPinVerified = false
        verifiedAdminPinDisplayId = null
        adminPinError = null

        if (displayId <= 0L) {
            adminPinError = "Silakan pilih Display terlebih dahulu."
            onResult(false)
            return
        }

        if (pin.length != 6 || !pin.all { it in '0'..'9' }) {
            adminPinError = "PIN harus terdiri dari 6 digit."
            onResult(false)
            return
        }

        viewModelScope.launch {
            isVerifyingAdminPin = true

            try {
                val response = repository.verifyAdminPin(
                    displayId = displayId,
                    pin = pin
                )

                if (currentAttempt != adminPinVerificationAttempt) {
                    return@launch
                }

                val body: AdminPinVerifyResponse? = response.body()

                if (
                    response.isSuccessful &&
                    body != null &&
                    body.success &&
                    body.verified
                ) {
                    isAdminPinVerified = true
                    verifiedAdminPinDisplayId = displayId
                    adminPinError = null

                    onResult(true)
                } else {
                    isAdminPinVerified = false
                    verifiedAdminPinDisplayId = null

                    adminPinError = body?.message
                        ?: "Verifikasi PIN gagal. Silakan coba kembali."

                    onResult(false)
                }
            } catch (_: Exception) {
                if (currentAttempt == adminPinVerificationAttempt) {
                    isAdminPinVerified = false
                    verifiedAdminPinDisplayId = null

                    adminPinError =
                        "Server tidak dapat dihubungi. Periksa koneksi lalu coba kembali."

                    onResult(false)
                }
            } finally {
                if (currentAttempt == adminPinVerificationAttempt) {
                    isVerifyingAdminPin = false
                }
            }
        }
    }

    fun resetAdminPinVerification() {
        adminPinVerificationAttempt += 1

        isAdminPinVerified = false
        verifiedAdminPinDisplayId = null
        adminPinError = null
        isVerifyingAdminPin = false
    }

    fun isAdminPinVerifiedForDisplay(displayId: Long): Boolean {
        return isAdminPinVerified &&
                verifiedAdminPinDisplayId == displayId
    }

    fun registerDevice(
        deviceUuid: String,
        displayId: Long,
        displayToken: String
    ) {
        if (displayId <= 0L) {
            uiState = RegistrationUiState.Error(
                message = "Silakan pilih Display terlebih dahulu."
            )
            return
        }

        if (displayToken.isBlank()) {
            uiState = RegistrationUiState.Error(
                message = "Token Display tidak tersedia. Silakan muat ulang daftar Display."
            )
            return
        }

        if (!isAdminPinVerifiedForDisplay(displayId)) {
            uiState = RegistrationUiState.Error(
                message = "Verifikasi PIN Admin diperlukan sebelum menghubungkan perangkat."
            )
            return
        }

        viewModelScope.launch {
            uiState = RegistrationUiState.Loading

            try {
                val request = RegisterDeviceRequest(
                    deviceUuid = deviceUuid,
                    displayId = displayId,
                    displayToken = displayToken,
                    deviceName = Build.MODEL,
                    manufacturer = Build.MANUFACTURER,
                    model = Build.MODEL,
                    androidVersion = Build.VERSION.RELEASE,
                    appVersion = "1.0"
                )

                val response = repository.registerDevice(
                    request = request
                )

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body == null) {
                        uiState = RegistrationUiState.Error(
                            message = "Server tidak mengirimkan respons."
                        )
                        return@launch
                    }

                    if (!body.success) {
                        uiState = RegistrationUiState.Error(
                            message = body.message
                        )
                        return@launch
                    }

                    val registrationData = body.data

                    if (registrationData == null) {
                        uiState = RegistrationUiState.Error(
                            message = "Respons registrasi tidak memiliki data perangkat."
                        )
                        return@launch
                    }

                    if (registrationData.accessToken.isBlank()) {
                        uiState = RegistrationUiState.Error(
                            message = "Access Token tidak diterima dari server."
                        )
                        return@launch
                    }

                    secureStorage.saveRegistration(
                        deviceId = registrationData.deviceId,
                        displayId = registrationData.displayId,
                        deviceUuid = registrationData.deviceUuid,
                        accessToken = registrationData.accessToken
                    )

                    uiState = RegistrationUiState.Success(
                        message = body.message
                    )
                } else {
                    val errorMessage = try {
                        response.errorBody()?.string()
                            ?: "Tidak ada respons error dari server."
                    } catch (_: Exception) {
                        "Tidak dapat membaca respons error server."
                    }

                    uiState = RegistrationUiState.Error(
                        message =
                            "Registrasi gagal.\n\n" +
                                    "HTTP ${response.code()}\n\n" +
                                    errorMessage
                    )
                }
            } catch (_: Exception) {
                uiState = RegistrationUiState.Error(
                    message =
                        "Server tidak dapat dihubungi. Periksa koneksi lalu coba kembali."
                )
            }
        }
    }

    fun recoverDevice(
        deviceUuid: String,
        displayId: Long,
        displayToken: String,
        adminPin: String
    ) {
        if (displayId <= 0L) {
            uiState = RegistrationUiState.Error(
                message = "Silakan pilih Display terlebih dahulu."
            )
            return
        }

        if (deviceUuid.isBlank()) {
            uiState = RegistrationUiState.Error(
                message = "Device UUID tidak tersedia."
            )
            return
        }

        if (displayToken.isBlank()) {
            uiState = RegistrationUiState.Error(
                message = "Token Display tidak tersedia. Silakan muat ulang daftar Display."
            )
            return
        }

        if (adminPin.length != 6 || !adminPin.all { it in '0'..'9' }) {
            uiState = RegistrationUiState.Error(
                message = "PIN harus terdiri dari 6 digit."
            )
            return
        }

        if (!isAdminPinVerifiedForDisplay(displayId)) {
            uiState = RegistrationUiState.Error(
                message = "Verifikasi PIN Admin diperlukan sebelum melakukan recovery."
            )
            return
        }

        viewModelScope.launch {
            uiState = RegistrationUiState.Loading

            try {
                val request = DeviceRecoveryRequest(
                    deviceUuid = deviceUuid,
                    displayId = displayId,
                    displayToken = displayToken,
                    adminPin = adminPin,
                    deviceName = Build.MODEL,
                    manufacturer = Build.MANUFACTURER,
                    model = Build.MODEL,
                    androidVersion = Build.VERSION.RELEASE,
                    appVersion = "1.0"
                )

                val response = repository.recoverDevice(
                    request = request
                )

                if (response.isSuccessful) {
                    val body = response.body()

                    if (body == null) {
                        uiState = RegistrationUiState.Error(
                            message = "Server tidak mengirimkan respons recovery."
                        )
                        return@launch
                    }

                    if (!body.success) {
                        uiState = RegistrationUiState.Error(
                            message = body.message
                        )
                        return@launch
                    }

                    val recoveryData = body.data

                    if (recoveryData == null) {
                        uiState = RegistrationUiState.Error(
                            message =
                                "Respons recovery tidak memiliki data perangkat."
                        )
                        return@launch
                    }

                    if (recoveryData.accessToken.isBlank()) {
                        uiState = RegistrationUiState.Error(
                            message =
                                "Access Token tidak diterima dari server."
                        )
                        return@launch
                    }

                    secureStorage.saveRegistration(
                        deviceId = recoveryData.deviceId,
                        displayId = recoveryData.displayId,
                        deviceUuid = recoveryData.deviceUuid,
                        accessToken = recoveryData.accessToken
                    )

                    uiState = RegistrationUiState.Success(
                        message = body.message
                    )
                } else {
                    val errorMessage = try {
                        response.errorBody()?.string()
                            ?: "Tidak ada respons error dari server."
                    } catch (_: Exception) {
                        "Tidak dapat membaca respons error server."
                    }

                    uiState = RegistrationUiState.Error(
                        message =
                            "Recovery gagal.\n\n" +
                                    "HTTP ${response.code()}\n\n" +
                                    errorMessage
                    )
                }
            } catch (_: Exception) {
                uiState = RegistrationUiState.Error(
                    message =
                        "Server tidak dapat dihubungi. Periksa koneksi lalu coba kembali."
                )
            }
        }
    }
}