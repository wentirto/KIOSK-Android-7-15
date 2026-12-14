package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class WebRtcAnswerResponse(
    val success: Boolean,
    val message: String,
    val data: WebRtcAnswerData? = null
)

@Serializable
data class WebRtcAnswerData(
    val sessionId: Long,
    val status: String
)