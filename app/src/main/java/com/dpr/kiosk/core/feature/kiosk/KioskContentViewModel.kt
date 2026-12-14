package com.dpr.kiosk.feature.kiosk

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpr.kiosk.core.network.model.KioskContentResponse
import com.dpr.kiosk.core.repository.KioskContentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class KioskContentViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository =
        KioskContentRepository(
            application.applicationContext
        )

    companion object {
        private const val AUTO_REFRESH_INTERVAL_MS = 30_000L
    }

    private var autoRefreshJob: Job? = null

    private val _uiState =
        MutableStateFlow<KioskContentUiState>(
            KioskContentUiState.Idle
        )

    val uiState: StateFlow<KioskContentUiState> =
        _uiState.asStateFlow()

    fun loadContent() {

        startAutoRefresh()

        viewModelScope.launch {

            if (
                _uiState.value is
                        KioskContentUiState.Idle
            ) {

                _uiState.value =
                    KioskContentUiState.Loading
            }

            val result =
                repository.getKioskContent()

            result
                .onSuccess { response ->

                    handleSuccessResponse(
                        response
                    )
                }

                .onFailure { exception ->

                    if (
                        _uiState.value !is
                                KioskContentUiState.Success
                    ) {

                        _uiState.value =
                            KioskContentUiState.Error(

                                exception.message
                                    ?: "Terjadi kesalahan saat mengambil kiosk content."
                            )
                    }
                }
        }
    }

    private fun startAutoRefresh() {

        if (autoRefreshJob?.isActive == true) {
            return
        }

        autoRefreshJob =
            viewModelScope.launch {

                while (isActive) {

                    delay(
                        AUTO_REFRESH_INTERVAL_MS
                    )

                    refreshContentInternal()
                }
            }
    }

    private suspend fun refreshContentInternal() {

        val result =
            repository.refreshKioskContent()

        result
            .onSuccess { response ->

                handleSuccessResponse(
                    response
                )
            }

            .onFailure {

            }
    }

    private suspend fun handleSuccessResponse(
        response: KioskContentResponse
    ) {

        val data =
            response.data

        if (data == null) {

            if (
                _uiState.value !is
                        KioskContentUiState.Success
            ) {

                _uiState.value =
                    KioskContentUiState.Empty(
                        response.message
                    )
            }

            return
        }

        val content =
            data.content

        if (content == null) {

            if (
                _uiState.value !is
                        KioskContentUiState.Success
            ) {

                _uiState.value =
                    KioskContentUiState.Empty(
                        response.message
                    )
            }

            return
        }

        repository.syncMedia(
            content
        )

        _uiState.value =
            KioskContentUiState.Success(
                data
            )
    }

    fun refreshContent(
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {

        viewModelScope.launch {

            val result =
                repository.refreshKioskContent()

            result
                .onSuccess { response ->

                    handleSuccessResponse(
                        response
                    )

                    onSuccess()
                }

                .onFailure { exception ->

                    val message =
                        exception.message
                            ?: "Gagal mengambil content terbaru dari CMS."

                    if (
                        _uiState.value !is
                                KioskContentUiState.Success
                    ) {

                        _uiState.value =
                            KioskContentUiState.Error(
                                message
                            )
                    }

                    onFailure(
                        message
                    )
                }
        }
    }

    fun loadCachedContent(): Boolean {

        val response =
            repository.getCachedContent()
                ?: return false

        val data =
            response.data
                ?: return false

        val content =
            data.content
                ?: return false

        _uiState.value =
            KioskContentUiState.Success(
                data
            )

        return true
    }

    override fun onCleared() {

        autoRefreshJob?.cancel()
        autoRefreshJob = null

        super.onCleared()
    }
}