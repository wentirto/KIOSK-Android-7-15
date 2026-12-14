package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class DeviceCommandResultRequest(
    val access_token: String,
    val status: String,
    val error_message: String? = null
)