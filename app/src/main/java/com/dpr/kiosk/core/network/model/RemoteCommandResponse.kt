package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCommandResponse(
    val success: Boolean,
    val message: String,
    val data: RemoteCommandData? = null
)

@Serializable
data class RemoteCommandData(
    @SerialName("command_id")
    val commandId: Long,

    @SerialName("remote_session_id")
    val remoteSessionId: Long,

    val command: String,

    val payload: kotlinx.serialization.json.JsonElement? = null,

    val status: String,

    @SerialName("created_at")
    val createdAt: String? = null
)