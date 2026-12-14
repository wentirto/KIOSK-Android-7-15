package com.dpr.kiosk.data.repository

import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.RemoteCommandConfirmRequest
import com.dpr.kiosk.core.network.model.RemoteCommandConfirmResponse
import com.dpr.kiosk.core.network.model.RemoteCommandResponse
import com.dpr.kiosk.core.network.model.RemoteCommandResultRequest
import com.dpr.kiosk.core.network.model.RemoteCommandResultResponse
import com.dpr.kiosk.core.network.model.RemoteCommandProcessingResponse
import retrofit2.Response

class RemoteCommandRepository {

    private val remoteAgentApi =
        RetrofitClient.remoteAgentApi

    suspend fun getPendingCommand(
        sessionId: Long,
        accessToken: String
    ): Response<RemoteCommandResponse> {

        return remoteAgentApi.getPendingCommand(
            sessionId = sessionId,
            accessToken = accessToken
        )
    }

    suspend fun confirmCommand(
        commandId: Long,
        accessToken: String
    ): Response<RemoteCommandConfirmResponse> {

        return remoteAgentApi.confirmCommand(
            commandId = commandId,
            request = RemoteCommandConfirmRequest(
                accessToken = accessToken
            )
        )
    }

    suspend fun sendCommandResult(
        commandId: Long,
        request: RemoteCommandResultRequest
    ): Response<RemoteCommandResultResponse> {

        return remoteAgentApi.sendCommandResult(
            commandId = commandId,
            request = request
        )
    }

    suspend fun markCommandProcessing(
        commandId: Long,
        accessToken: String
    ): Response<RemoteCommandProcessingResponse> {

        return remoteAgentApi.markCommandProcessing(
            commandId = commandId,
            request = RemoteCommandConfirmRequest(
                accessToken = accessToken
            )
        )
    }
}