package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskSliderContent(

    val id: Long,

    val name: String,

    val file: String? = null,

    val url: String? = null,

    val mime: String? = null,

    val duration: Long = 5000,

    @SerialName("sort_order")
    val sortOrder: Int
)