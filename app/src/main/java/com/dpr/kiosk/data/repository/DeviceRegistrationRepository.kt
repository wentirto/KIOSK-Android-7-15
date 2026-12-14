package com.dpr.kiosk.data.repository

import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.AdminPinVerifyRequest
import com.dpr.kiosk.core.network.model.AdminPinVerifyResponse
import com.dpr.kiosk.core.network.model.AvailableDisplaysResponse
import com.dpr.kiosk.core.network.model.DeviceRecoveryRequest
import com.dpr.kiosk.core.network.model.RegisterDeviceRequest
import com.dpr.kiosk.core.network.model.RegisterDeviceResponse
import retrofit2.Response

class DeviceRegistrationRepository {

    private val remoteAgentApi = RetrofitClient.remoteAgentApi

    suspend fun getAvailableDisplays(
        deviceUuid: String? = null
    ): Response<AvailableDisplaysResponse> {
        return remoteAgentApi.getAvailableDisplays(deviceUuid)
    }

    suspend fun registerDevice(
        request: RegisterDeviceRequest
    ): Response<RegisterDeviceResponse> {
        return remoteAgentApi.registerDevice(
            request = request
        )
    }

    suspend fun recoverDevice(
        request: DeviceRecoveryRequest
    ): Response<RegisterDeviceResponse> {
        return remoteAgentApi.recoverDevice(
            request = request
        )
    }

    suspend fun verifyAdminPin(
        displayId: Long,
        pin: String
    ): Response<AdminPinVerifyResponse> {
        return remoteAgentApi.verifyAdminPin(
            AdminPinVerifyRequest(
                display_id = displayId,
                pin = pin
            )
        )
    }
}