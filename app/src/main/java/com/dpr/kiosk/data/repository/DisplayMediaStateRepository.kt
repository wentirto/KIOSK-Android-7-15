package com.dpr.kiosk.data.repository

import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.DisplayMediaStateRequest
import com.dpr.kiosk.core.network.model.DisplayMediaStateResponse
import com.dpr.kiosk.core.network.model.DisplayMediaStateBatchRequest
import com.dpr.kiosk.core.network.model.DisplayMediaStateBatchResponse
import retrofit2.Response

class DisplayMediaStateRepository {

    private val remoteAgentApi =
        RetrofitClient.remoteAgentApi

    suspend fun updateDisplayMediaState(
        request: DisplayMediaStateRequest
    ): Response<DisplayMediaStateResponse> {

        return remoteAgentApi.updateDisplayMediaState(
            request = request
        )
    }

    suspend fun syncDisplayMediaStates(
        request: DisplayMediaStateBatchRequest
    ): Response<DisplayMediaStateBatchResponse> {

        return remoteAgentApi.syncDisplayMediaStates(
            request = request
        )
    }
}