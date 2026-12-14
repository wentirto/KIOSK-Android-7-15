package com.dpr.kiosk.data.repository

import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.RemoteScreenUploadResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File
import java.time.Instant

class RemoteScreenRepository {

    private val remoteAgentApi =
        RetrofitClient.remoteAgentApi

    suspend fun uploadScreen(
        sessionId: Long,
        accessToken: String,
        screenFile: File
    ): Response<RemoteScreenUploadResponse> {

        val imageMediaType =
            "image/jpeg".toMediaType()

        val screenRequestBody =
            screenFile.asRequestBody(
                imageMediaType
            )

        val screenPart =
            MultipartBody.Part.createFormData(
                "screen",
                screenFile.name,
                screenRequestBody
            )

        val textMediaType =
            "text/plain".toMediaType()

        val data: Map<String, RequestBody> =
            mapOf(

                "access_token" to
                        accessToken.toRequestBody(
                            textMediaType
                        ),

                "captured_at" to
                        Instant.now()
                            .toString()
                            .toRequestBody(
                                textMediaType
                            )
            )

        return remoteAgentApi.uploadRemoteScreen(
            sessionId = sessionId,
            screen = screenPart,
            data = data
        )
    }
}