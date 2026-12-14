package com.dpr.kiosk.data.repository

import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.DeviceCommandResponse
import com.dpr.kiosk.core.network.model.DeviceCommandResultRequest
import com.dpr.kiosk.core.network.model.DeviceCommandResultResponse
import com.dpr.kiosk.core.network.model.KioskContentRequest
import retrofit2.Response

class DeviceCommandRepository {

    private val deviceCommandApi =
        RetrofitClient.deviceCommandApi

    suspend fun getPendingCommand(
        accessToken: String
    ): Response<DeviceCommandResponse> {

        return deviceCommandApi
            .getPendingCommand(
                KioskContentRequest(
                    access_token = accessToken
                )
            )
    }

    suspend fun sendCommandResult(
        commandId: Long,
        accessToken: String,
        status: String,
        errorMessage: String? = null
    ): Response<DeviceCommandResultResponse> {

        return deviceCommandApi
            .sendCommandResult(
                commandId = commandId,

                request =
                    DeviceCommandResultRequest(
                        access_token = accessToken,
                        status = status,
                        error_message = errorMessage
                    )
            )
    }
}