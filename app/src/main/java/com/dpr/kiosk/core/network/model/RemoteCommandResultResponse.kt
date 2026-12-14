package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCommandResultResponse(
    val success: Boolean,

    val message: String,

    val data: RemoteCommandResultData? = null
)

@Serializable
data class RemoteCommandResultData(

    @SerialName("command_id")
    val commandId: Long,

    @SerialName("remote_session_id")
    val remoteSessionId: Long,

    val command: String,

    val status: String,

    @SerialName("processing_at")
    val processingAt: String? = null,

    @SerialName("executed_at")
    val executedAt: String? = null,

    @SerialName("error_message")
    val errorMessage: String? = null
)