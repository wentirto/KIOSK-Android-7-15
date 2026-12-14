package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceCommandResultResponse(

    val success: Boolean,

    val message: String,

    val data: DeviceCommandResultData? = null
)

@Serializable
data class DeviceCommandResultData(

    @SerialName("command_id")
    val commandId: Long,

    val status: String
)