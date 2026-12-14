package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class WebRtcOfferResponse(
    val success: Boolean,
    val message: String,
    val data: WebRtcOfferData? = null
)

@Serializable
data class WebRtcOfferData(
    val sessionId: Long,
    val sdp: String
)