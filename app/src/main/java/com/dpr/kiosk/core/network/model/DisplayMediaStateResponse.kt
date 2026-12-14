package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class DisplayMediaStateResponse(
    val success: Boolean,
    val message: String? = null,
    val data: DisplayMediaStateResponseData? = null
)

@Serializable
data class DisplayMediaStateResponseData(
    val display_id: Long,
    val display_device_id: Long,
    val media_id: Long,
    val started_at: String? = null
)