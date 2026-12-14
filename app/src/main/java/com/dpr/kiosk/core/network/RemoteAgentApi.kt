package com.dpr.kiosk.core.network

import com.dpr.kiosk.core.network.model.HeartbeatRequest
import com.dpr.kiosk.core.network.model.HeartbeatResponse
import com.dpr.kiosk.core.network.model.RegisterDeviceRequest
import com.dpr.kiosk.core.network.model.RegisterDeviceResponse
import com.dpr.kiosk.core.network.model.RemoteCommandResponse
import com.dpr.kiosk.core.network.model.RemoteCommandConfirmRequest
import com.dpr.kiosk.core.network.model.RemoteCommandConfirmResponse
import com.dpr.kiosk.core.network.model.RemoteSessionResponse
import com.dpr.kiosk.core.network.model.RemoteCommandResultRequest
import com.dpr.kiosk.core.network.model.RemoteCommandResultResponse
import com.dpr.kiosk.core.network.model.RemoteScreenUploadResponse
import com.dpr.kiosk.core.network.model.RemoteSessionActivateRequest
import com.dpr.kiosk.core.network.model.RemoteSessionActivateResponse
import com.dpr.kiosk.core.network.model.RemoteCommandProcessingResponse
import com.dpr.kiosk.core.network.model.WebRtcOfferResponse
import com.dpr.kiosk.core.network.model.WebRtcAnswerRequest
import com.dpr.kiosk.core.network.model.WebRtcAnswerResponse
import com.dpr.kiosk.core.network.model.DeviceRecoveryRequest

import com.dpr.kiosk.core.network.model.DeviceCommandPendingRequest
import com.dpr.kiosk.core.network.model.DeviceCommandResponse
import com.dpr.kiosk.core.network.model.DeviceCommandResultRequest
import com.dpr.kiosk.core.network.model.DeviceCommandResultResponse
import com.dpr.kiosk.core.network.model.DisplayMediaStateRequest
import com.dpr.kiosk.core.network.model.DisplayMediaStateResponse
import com.dpr.kiosk.core.network.model.HtmlTouchRequest
import com.dpr.kiosk.core.network.model.HtmlTouchResponse

import com.dpr.kiosk.core.network.model.DisplayMediaStateBatchRequest
import com.dpr.kiosk.core.network.model.DisplayMediaStateBatchResponse
import com.dpr.kiosk.core.network.model.AvailableDisplaysResponse

import com.dpr.kiosk.core.network.model.AdminPinVerifyRequest
import com.dpr.kiosk.core.network.model.AdminPinVerifyResponse

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

interface RemoteAgentApi {

    @POST("api/remote-agent/register")
    suspend fun registerDevice(
        @Body request: RegisterDeviceRequest
    ): Response<RegisterDeviceResponse>

    @POST("api/remote-agent/recover")
    suspend fun recoverDevice(
        @Body request: DeviceRecoveryRequest
    ): Response<RegisterDeviceResponse>

    @GET("api/remote-agent/available-displays")
    suspend fun getAvailableDisplays(
        @retrofit2.http.Query("device_uuid")
        deviceUuid: String?
    ): Response<AvailableDisplaysResponse>

    @POST("api/remote-agent/heartbeat")
    suspend fun sendHeartbeat(
        @Body request: HeartbeatRequest
    ): Response<HeartbeatResponse>

    @POST("api/remote-agent/analytics/html-touch")
    suspend fun sendHtmlTouch(
        @Body request: HtmlTouchRequest
    ): Response<HtmlTouchResponse>

    @GET("api/remote-agent/session/active")
    suspend fun getActiveSession(
        @Query("access_token") accessToken: String
    ): Response<RemoteSessionResponse>

    @POST("api/remote-agent/sessions/{session}/activate")
    suspend fun activateRemoteSession(
        @Path("session") sessionId: Long,
        @Body request: RemoteSessionActivateRequest
    ): Response<RemoteSessionActivateResponse>

    @GET("api/remote-agent/sessions/{session}/commands/pending")
    suspend fun getPendingCommand(
        @Path("session") sessionId: Long,
        @Query("access_token") accessToken: String
    ): Response<RemoteCommandResponse>

    @POST("api/remote-agent/commands/{command}/confirm")
    suspend fun confirmCommand(
        @Path("command") commandId: Long,
        @Body request: RemoteCommandConfirmRequest
    ): Response<RemoteCommandConfirmResponse>

    @POST("api/remote-agent/commands/{command}/processing")
    suspend fun markCommandProcessing(
        @Path("command") commandId: Long,
        @Body request: RemoteCommandConfirmRequest
    ): Response<RemoteCommandProcessingResponse>

    @POST("api/remote-agent/commands/{command}/result")
    suspend fun sendCommandResult(
        @Path("command") commandId: Long,
        @Body request: RemoteCommandResultRequest
    ): Response<RemoteCommandResultResponse>

    @Multipart
    @POST("api/remote-agent/sessions/{session}/screen")
    suspend fun uploadRemoteScreen(
        @Path("session") sessionId: Long,
        @Part screen: MultipartBody.Part,
        @PartMap data: Map<String, @JvmSuppressWildcards RequestBody>
    ): Response<RemoteScreenUploadResponse>

    @GET("api/remote-agent/sessions/{session}/webrtc/offer")
    suspend fun getWebRtcOffer(
        @Path("session") sessionId: Long,
        @Query("access_token") accessToken: String
    ): Response<WebRtcOfferResponse>

    @POST("api/remote-agent/sessions/{session}/webrtc/answer")
    suspend fun sendWebRtcAnswer(
        @Path("session") sessionId: Long,
        @Body request: WebRtcAnswerRequest
    ): Response<WebRtcAnswerResponse>

    @POST("api/device-agent/commands/pending")
    suspend fun getPendingDeviceCommand(
        @Body request: DeviceCommandPendingRequest
    ): Response<DeviceCommandResponse>

    @POST("api/device-agent/commands/{command}/result")
    suspend fun sendDeviceCommandResult(
        @Path("command") commandId: Long,
        @Body request: DeviceCommandResultRequest
    ): Response<DeviceCommandResultResponse>

    @POST("api/remote-agent/analytics/display-media-state")
    suspend fun updateDisplayMediaState(
        @Body request: DisplayMediaStateRequest
    ): Response<DisplayMediaStateResponse>

    @POST("api/remote-agent/analytics/display-media-state/batch")
    suspend fun syncDisplayMediaStates(
        @Body request: DisplayMediaStateBatchRequest
    ): Response<DisplayMediaStateBatchResponse>

    @POST("api/remote-agent/admin-pin/verify")
    suspend fun verifyAdminPin(
        @Body request: AdminPinVerifyRequest
    ): Response<AdminPinVerifyResponse>
}