package com.dpr.kiosk.data.repository

import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.HtmlTouchRequest
import com.dpr.kiosk.core.network.model.HtmlTouchResponse
import retrofit2.Response

class HtmlTouchRepository {

    private val remoteAgentApi =
        RetrofitClient.remoteAgentApi

    suspend fun sendHtmlTouch(
        request: HtmlTouchRequest
    ): Response<HtmlTouchResponse> {

        return remoteAgentApi.sendHtmlTouch(
            request = request
        )
    }
}