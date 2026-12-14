package com.dpr.kiosk.core.analytics

import android.content.Context
import android.util.Log
import com.dpr.kiosk.core.network.model.DisplayMediaStateRequest
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.data.repository.DisplayMediaStateRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.dpr.kiosk.core.network.model.DisplayMediaStateBatchRequest
import com.dpr.kiosk.core.network.model.DisplayMediaStateItem

class DisplayMediaStateManager(
    context: Context
) {
    companion object {
        private const val TAG = "DisplayMediaStateManager"
    }
    private val applicationContext =
        context.applicationContext
    private val secureStorage =
        SecureStorage(applicationContext)
    private val repository =
        DisplayMediaStateRepository()
    private val scope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.IO
        )
    fun updateCurrentMedia(
        spotId: Long,
        mediaId: Long
    ) {
        Log.d(
            TAG,
            "updateCurrentMedia() DIPANGGIL. mediaId=$mediaId"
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
                DisplayMediaStateRequest(
                    device_uuid = deviceUuid,
                    access_token = accessToken,
                    spot_id = spotId,
                    media_id = mediaId
                )

            Log.d(
                TAG,
                "Mengirim current media. " +
                        "spotId=$spotId, mediaId=$mediaId"
            )

            try {

                val response =
                    repository.updateDisplayMediaState(
                        request = request
                    )

                if (response.isSuccessful) {

                    val body =
                        response.body()

                    Log.d(
                        TAG,
                        "Current media berhasil dikirim. " +
                                "spotId=$spotId, mediaId=$mediaId"
                    )

                    Log.d(
                        TAG,
                        "Media ID: $mediaId"
                    )

                    Log.d(
                        TAG,
                        "Display ID: " +
                                "${body?.data?.display_id}"
                    )

                    Log.d(
                        TAG,
                        "Display Device ID: " +
                                "${body?.data?.display_device_id}"
                    )

                } else {

                    Log.e(
                        TAG,
                        "Current media gagal. " +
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
                    "Exception saat mengirim current media.",
                    exception
                )
            }
        }
    }
    fun syncCurrentSnapshot(
        states: List<DisplayMediaStateItem>
    ) {

        Log.d(
            TAG,
            "syncCurrentSnapshot() DIPANGGIL. count=${states.size}"
        )

        scope.launch {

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

            val request =
                DisplayMediaStateBatchRequest(
                    device_uuid = deviceUuid,
                    access_token = accessToken,
                    states = states
                )

            Log.d(
                TAG,
                "Mengirim current media snapshot. " +
                        "count=${states.size}"
            )

            try {

                val response =
                    repository.syncDisplayMediaStates(
                        request = request
                    )

                if (response.isSuccessful) {

                    val body =
                        response.body()

                    Log.d(
                        TAG,
                        "Current media snapshot berhasil dikirim."
                    )

                    Log.d(
                        TAG,
                        "Display ID: ${body?.display_id}"
                    )

                    Log.d(
                        TAG,
                        "Display Device ID: " +
                                "${body?.display_device_id}"
                    )

                    Log.d(
                        TAG,
                        "State count: ${body?.count}"
                    )

                } else {

                    Log.e(
                        TAG,
                        "Current media snapshot gagal. " +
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
                    "Exception saat mengirim current media snapshot.",
                    exception
                )
            }
        }
    }
}