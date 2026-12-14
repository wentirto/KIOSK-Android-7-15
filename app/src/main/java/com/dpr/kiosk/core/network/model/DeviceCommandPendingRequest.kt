package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class DeviceCommandPendingRequest(
    val access_token: String
)