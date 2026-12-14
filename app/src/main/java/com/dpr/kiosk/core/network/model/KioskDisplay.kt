package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskDisplay(

    val id: Long,

    val name: String,

    val description: String? = null,

    @SerialName("display_type")
    val displayType: String,

    @SerialName("operating_system")
    val operatingSystem: String
)