package com.dpr.kiosk.core.network

import com.dpr.kiosk.core.network.model.DeviceCommandResponse
import com.dpr.kiosk.core.network.model.DeviceCommandResultRequest
import com.dpr.kiosk.core.network.model.DeviceCommandResultResponse
import com.dpr.kiosk.core.network.model.KioskContentRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface DeviceCommandApi {

    @POST("api/device-agent/commands/pending")
    suspend fun getPendingCommand(
        @Body request: KioskContentRequest
    ): Response<DeviceCommandResponse>

    @POST(
        "api/device-agent/commands/{commandId}/result"
    )
    suspend fun sendCommandResult(
        @Path("commandId")
        commandId: Long,

        @Body request: DeviceCommandResultRequest
    ): Response<DeviceCommandResultResponse>
}