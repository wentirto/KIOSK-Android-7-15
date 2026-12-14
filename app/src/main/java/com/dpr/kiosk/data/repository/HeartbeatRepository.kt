package com.dpr.kiosk.data.repository

import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.HeartbeatRequest
import com.dpr.kiosk.core.network.model.HeartbeatResponse
import retrofit2.Response

class HeartbeatRepository {

    private val remoteAgentApi =
        RetrofitClient.remoteAgentApi

    suspend fun sendHeartbeat(
        request: HeartbeatRequest
    ): Response<HeartbeatResponse> {

        return remoteAgentApi.sendHeartbeat(
            request = request
        )
    }

}
