package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class AvailableDisplaysResponse(
    val success: Boolean,
    val message: String,
    val data: List<AvailableDisplay> = emptyList()
)