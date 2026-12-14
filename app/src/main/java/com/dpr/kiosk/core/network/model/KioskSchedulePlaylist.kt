package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskSchedulePlaylist(

    val id: Long,

    @SerialName("start_day")
    val startDay: Int,

    @SerialName("end_day")
    val endDay: Int
)