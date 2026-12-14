package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskRunningText(

    val id: Long,

    val name: String,

    val description: String? = null,

    val url: String? = null,

    val direction: String,

    val speed: Int,

    @SerialName("background_color")
    val backgroundColor: String,

    @SerialName("text_color")
    val textColor: String,

    val preview: Boolean,

    @SerialName("font_type")
    val fontType: String,

    @SerialName("font_size")
    val fontSize: Int,

    val position: String
)