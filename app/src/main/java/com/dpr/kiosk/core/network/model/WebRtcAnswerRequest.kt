package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class WebRtcAnswerRequest(
    val access_token: String,
    val sdp: String
)