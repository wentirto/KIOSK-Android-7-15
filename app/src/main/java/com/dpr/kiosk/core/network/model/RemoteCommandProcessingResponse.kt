package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCommandProcessingResponse(

    val success: Boolean,

    val message: String? = null,

    val data: RemoteCommandProcessingData? = null
)

@Serializable
data class RemoteCommandProcessingData(

    @SerialName("command_id")
    val commandId: Long,

    val status: String
)