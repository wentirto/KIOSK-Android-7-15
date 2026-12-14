package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCommandConfirmResponse(

    val success: Boolean,

    val message: String? = null,

    val data: RemoteCommandConfirmData? = null
)

@Serializable
data class RemoteCommandConfirmData(

    @SerialName("command_id")
    val commandId: Long,

    @SerialName("remote_session_id")
    val remoteSessionId: Long? = null,

    val command: String? = null,

    val status: String
)