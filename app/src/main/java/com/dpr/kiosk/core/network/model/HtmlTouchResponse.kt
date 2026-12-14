package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class HtmlTouchResponse(
    val success: Boolean,
    val message: String? = null,
    val data: HtmlTouchResponseData? = null
)

@Serializable
data class HtmlTouchResponseData(
    val event_id: Long,
    val display_id: Long,
    val display_device_id: Long,
    val media_id: Long,
    val touch_count_today: Int,
    val touched_at: String
)