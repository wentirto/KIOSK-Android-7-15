package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskPlaylist(

    val id: Long,

    val name: String,

    val description: String? = null,

    @SerialName("is_all_day")
    val isAllDay: Boolean,

    @SerialName("layout_interval")
    val layoutInterval: Int
)