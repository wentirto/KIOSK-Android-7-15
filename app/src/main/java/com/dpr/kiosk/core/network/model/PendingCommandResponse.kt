package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PendingCommandResponse(

    val success: Boolean,

    val message: String,

    val data: PendingCommandData? = null

)

@Serializable
data class PendingCommandData(

    @SerialName("command_id")
val commandId: Long,

@SerialName("remote_session_id")
val remoteSessionId: Long,

val command: String,

val payload: String? = null,

val status: String,

@SerialName("created_at")
val createdAt: String? = null

)
