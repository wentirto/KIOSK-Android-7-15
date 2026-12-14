package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class KioskContentResponse(
    val success: Boolean,
    val message: String,
    val data: KioskContentData? = null
)