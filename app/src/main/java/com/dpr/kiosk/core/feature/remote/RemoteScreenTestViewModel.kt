package com.dpr.kiosk.feature.remote

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.data.repository.RemoteScreenRepository
import com.dpr.kiosk.feature.remote.screen.RemoteScreenCaptureManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

class RemoteScreenTestViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val secureStorage =
        SecureStorage(
            application.applicationContext
        )

    private val remoteScreenRepository =
        RemoteScreenRepository()

    fun captureAndUploadScreen(
        sessionId: Long,
        captureManager: RemoteScreenCaptureManager,
        onResult: (
            Boolean,
            String
        ) -> Unit
    ) {

        viewModelScope.launch(
            Dispatchers.IO
        ) {

            try {

                Log.d(
                    "RemoteScreen",
                    "captureAndUploadScreen() dimulai"
                )

                if (
                    !captureManager.isReady()
                ) {

                    onResult(
                        false,
                        "MediaProjection belum tersedia."
                    )

                    return@launch
                }

                val accessToken =
                    secureStorage.getAccessToken()

                if (
                    accessToken.isNullOrBlank()
                ) {

                    onResult(
                        false,
                        "Access Token tidak ditemukan."
                    )

                    return@launch
                }

                Log.d(
                    "RemoteScreen",
                    "Mengambil screenshot layar KIOSK..."
                )

                val screenFile =
                    captureManager.captureScreen()

                if (
                    screenFile == null
                ) {

                    onResult(
                        false,
                        "Gagal mengambil screenshot layar KIOSK."
                    )

                    return@launch
                }

                Log.d(
                    "RemoteScreen",
                    "Screenshot berhasil dibuat: " +
                            "${screenFile.absolutePath}"
                )

                Log.d(
                    "RemoteScreen",
                    "Ukuran file: ${screenFile.length()} bytes"
                )

                val response =
                    remoteScreenRepository.uploadScreen(
                        sessionId =
                            sessionId,

                        accessToken =
                            accessToken,

                        screenFile =
                            screenFile
                    )

                if (
                    !response.isSuccessful
                ) {

                    onResult(
                        false,
                        "Upload screenshot gagal.\n\n" +
                                "HTTP ${response.code()}"
                    )

                    return@launch
                }

                val body =
                    response.body()

                if (
                    body == null
                ) {

                    onResult(
                        false,
                        "Server tidak mengirimkan response."
                    )

                    return@launch
                }

                if (
                    !body.success
                ) {

                    onResult(
                        false,
                        body.message
                    )

                    return@launch
                }

                val uploadedData =
                    body.data

                Log.d(
                    "RemoteScreen",
                    "Screenshot berhasil di-upload."
                )

                Log.d(
                    "RemoteScreen",
                    "URL: ${uploadedData?.url}"
                )

                onResult(
                    true,

                    "Screenshot layar KIOSK berhasil di-upload.\n\n" +
                            "URL: ${uploadedData?.url}\n\n" +
                            "Width: ${uploadedData?.width}\n" +
                            "Height: ${uploadedData?.height}\n" +
                            "File Size: ${uploadedData?.fileSize}"
                )

                try {

                    screenFile.delete()

                } catch (exception: Exception) {

                    Log.w(
                        "RemoteScreen",
                        "Gagal menghapus file screenshot.",
                        exception
                    )
                }

            } catch (exception: Exception) {

                Log.e(
                    "RemoteScreen",
                    "Error capture/upload screenshot.",
                    exception
                )

                onResult(
                    false,

                    exception.message
                        ?: "Terjadi kesalahan saat capture/upload screenshot."
                )
            }
        }
    }
}