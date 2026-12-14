package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class DeviceCommandResponse(

    val success: Boolean,

    val message: String,

    val data: DeviceCommandData? = null
)

@Serializable
data class DeviceCommandData(

    val command_id: Long,

    val command: String,

    val payload: JsonObject? = null,

    val status: String
)