package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class HtmlTouchRequest(
    val device_uuid: String,
    val access_token: String,
    val media_id: Long
)