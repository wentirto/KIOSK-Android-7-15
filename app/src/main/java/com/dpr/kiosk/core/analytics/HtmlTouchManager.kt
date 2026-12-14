package com.dpr.kiosk.core.analytics

import android.content.Context
import android.util.Log
import com.dpr.kiosk.core.network.model.HtmlTouchRequest
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.data.repository.HtmlTouchRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class HtmlTouchManager(
    context: Context
) {
    companion object {
        private const val TAG = "HtmlTouchManager"
    }
    private val applicationContext =
        context.applicationContext
    private val secureStorage =
        SecureStorage(applicationContext)
    private val repository =
        HtmlTouchRepository()
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.IO
        )

    init {

        Log.d(
            TAG,
            "=============================================="
        )

        Log.d(
            TAG,
            "HtmlTouchManager INSTANCE CREATED"
        )

        Log.d(
            TAG,
            "=============================================="
        )
    }
    fun recordTouch(
        mediaId: Long
    ) {

        Log.d(
            TAG,
            "recordTouch() DIPANGGIL. mediaId=$mediaId"
        )

        scope.launch {

            Log.d(
                TAG,
                "COROUTINE STARTED. mediaId=$mediaId"
            )

            val deviceUuid =
                secureStorage.getDeviceUuid()

            val accessToken =
                secureStorage.getAccessToken()

            if (deviceUuid.isNullOrBlank()) {

                Log.e(
                    TAG,
                    "Device UUID tidak tersedia."
                )

                return@launch
            }

            if (accessToken.isNullOrBlank()) {

                Log.e(
                    TAG,
                    "Access token tidak tersedia."
                )

                return@launch
            }

            Log.d(
                TAG,
                "Device UUID tersedia."
            )

            Log.d(
                TAG,
                "Access token tersedia."
            )

            val request =
                HtmlTouchRequest(
                    device_uuid = deviceUuid,
                    access_token = accessToken,
                    media_id = mediaId
                )

            Log.d(
                TAG,
                "Mengirim HTML touch. mediaId=$mediaId"
            )

            try {

                val response =
                    repository.sendHtmlTouch(
                        request = request
                    )

                if (response.isSuccessful) {

                    val body =
                        response.body()

                    Log.d(
                        TAG,
                        "HTML touch berhasil dikirim."
                    )

                    Log.d(
                        TAG,
                        "Media ID: $mediaId"
                    )

                    Log.d(
                        TAG,
                        "Touch count today: " +
                                "${body?.data?.touch_count_today}"
                    )

                } else {

                    Log.e(
                        TAG,
                        "HTML touch gagal. " +
                                "HTTP ${response.code()}"
                    )

                    Log.e(
                        TAG,
                        "Error body: " +
                                response.errorBody()?.string()
                    )
                }

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Exception saat mengirim HTML touch.",
                    exception
                )
            }
        }
    }
}