package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskMediaContent(

    @SerialName("media_type")
    val mediaType: String,

    val name: String,

    val path: String? = null,

    val url: String? = null,

    @SerialName("html_content")
    val htmlContent: String? = null,

    @SerialName("refresh_interval")
    val refreshInterval: Int = 0,

    val animation: String? = null,

    val contents: List<KioskSliderContent> = emptyList()
)