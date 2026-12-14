package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskContentData(

    @SerialName("server_time")
    val serverTime: String,

    @SerialName("current_day")
    val currentDay: Int,

    @SerialName("current_time")
    val currentTime: String,

    val device: KioskDevice,

    val display: KioskDisplay,

    val schedule: KioskSchedule? = null,

    @SerialName("schedule_playlist")
    val schedulePlaylist: KioskSchedulePlaylist? = null,

    val playlist: KioskPlaylist? = null,

    @SerialName("playlist_layout")
    val playlistLayout: KioskPlaylistLayout? = null,

    val content: KioskContent? = null
)