package com.dpr.kiosk.feature.kiosk

import com.dpr.kiosk.core.network.model.KioskContentData

sealed class KioskContentUiState {

    data object Idle :
        KioskContentUiState()

    data object Loading :
        KioskContentUiState()

    data class Success(
        val data: KioskContentData
    ) : KioskContentUiState()

    data class Empty(
        val message: String
    ) : KioskContentUiState()

    data class Error(
        val message: String
    ) : KioskContentUiState()
}