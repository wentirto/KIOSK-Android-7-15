package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class KioskDeviceData(

    val id: Int,

    val device_name: String,

    val device_uuid: String? = null
)

@Serializable
data class KioskDisplayData(

    val id: Int,

    val name: String,

    val description: String? = null,

    val display_type: String,

    val operating_system: String
)

@Serializable
data class KioskScheduleData(

    val id: Int,

    val name: String,

    val description: String? = null
)

@Serializable
data class KioskSchedulePlaylistData(

    val id: Int,

    val start_day: Int,

    val end_day: Int
)

@Serializable
data class KioskPlaylistData(

    val id: Int,

    val name: String,

    val description: String? = null,

    val is_all_day: Boolean,

    val layout_interval: Int
)

@Serializable
data class KioskPlaylistLayoutData(

    val id: Int,

    val start_time: String,

    val end_time: String
)

@Serializable
data class KioskContentDataContent(

    val layout: KioskLayoutData,

    val screen: KioskScreenData? = null,

    val running_text: KioskRunningTextData? = null,

    val spots: List<KioskSpotData> = emptyList()
)

@Serializable
data class KioskLayoutData(

    val id: Int,

    val name: String,

    val screen_id: Int,

    val children: List<KioskLayoutChild> = emptyList()
)

@Serializable
data class KioskScreenData(

    val id: Int,

    val name: String,

    val width: Int,

    val height: Int,

    val mode: String,

    val aspect_ratio: String? = null,

    val column: Int,

    val row: Int
)

@Serializable
data class KioskRunningTextData(

    val id: Int,

    val name: String,

    val description: String? = null,

    val url: String? = null,

    val direction: String,

    val speed: Int,

    val background_color: String,

    val text_color: String,

    val preview: Boolean,

    val font_type: String,

    val font_size: Int,

    val position: String
)

@Serializable
data class KioskSpotData(

    val id: Int,

    val position: KioskSpotPosition,

    val media: KioskMediaData
)

@Serializable
data class KioskSpotPosition(

    val x: Int,

    val y: Int,

    val w: Int,

    val h: Int
)

@Serializable
data class KioskMediaData(

    val id: Int,

    val name: String,

    val description: String? = null,

    val type: String,

    val content: KioskMediaContent
)
