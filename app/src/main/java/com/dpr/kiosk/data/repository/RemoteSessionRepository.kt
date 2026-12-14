package com.dpr.kiosk.data.repository

import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.RemoteSessionResponse
import com.dpr.kiosk.core.network.model.RemoteSessionActivateRequest
import com.dpr.kiosk.core.network.model.RemoteSessionActivateResponse
import com.dpr.kiosk.core.network.model.WebRtcAnswerRequest
import com.dpr.kiosk.core.network.model.WebRtcAnswerResponse
import com.dpr.kiosk.core.network.model.WebRtcOfferResponse
import retrofit2.Response

class RemoteSessionRepository {

    private val remoteAgentApi =
        RetrofitClient.remoteAgentApi

    suspend fun getActiveSession(
        accessToken: String
    ): Response<RemoteSessionResponse> {

        return remoteAgentApi.getActiveSession(
            accessToken = accessToken
        )
    }

    suspend fun activateRemoteSession(
        sessionId: Long,
        accessToken: String
    ): Response<RemoteSessionActivateResponse> {

        val request =
            RemoteSessionActivateRequest(
                accessToken = accessToken
            )

        return remoteAgentApi.activateRemoteSession(
            sessionId = sessionId,
            request = request
        )
    }

    suspend fun getWebRtcOffer(
        sessionId: Long,
        accessToken: String
    ): Response<WebRtcOfferResponse> {

        return remoteAgentApi.getWebRtcOffer(
            sessionId = sessionId,
            accessToken = accessToken
        )
    }

    suspend fun sendWebRtcAnswer(
        sessionId: Long,
        accessToken: String,
        sdp: String
    ): Response<WebRtcAnswerResponse> {

        val request =
            WebRtcAnswerRequest(
                access_token = accessToken,
                sdp = sdp
            )

        return remoteAgentApi.sendWebRtcAnswer(
            sessionId = sessionId,
            request = request
        )
    }
}