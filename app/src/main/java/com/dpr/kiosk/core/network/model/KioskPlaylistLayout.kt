package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskPlaylistLayout(

    val id: Long,

    @SerialName("start_time")
    val startTime: String,

    @SerialName("end_time")
    val endTime: String
)