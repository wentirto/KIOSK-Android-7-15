package com.dpr.kiosk.feature.registration

sealed class RegistrationUiState {

    data object Idle : RegistrationUiState()

    data object Loading : RegistrationUiState()

    data class Success(
        val message: String
    ) : RegistrationUiState()

    data class Error(
        val message: String
    ) : RegistrationUiState()
}