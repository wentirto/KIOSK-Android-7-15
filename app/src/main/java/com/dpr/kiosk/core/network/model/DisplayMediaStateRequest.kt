package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class DisplayMediaStateRequest(
    val device_uuid: String,
    val access_token: String,
    val spot_id: Long,
    val media_id: Long
)