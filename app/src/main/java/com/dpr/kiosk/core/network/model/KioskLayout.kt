package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskLayout(

    val id: Long,

    val name: String,

    @SerialName("screen_id")
    val screenId: Long,

    val children: List<KioskLayoutChild> = emptyList()
)