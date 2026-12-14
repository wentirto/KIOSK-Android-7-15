package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class DisplayMediaStateBatchResponse(
    val success: Boolean,
    val message: String,
    val display_device_id: Long? = null,
    val display_id: Long? = null,
    val count: Int? = null
)