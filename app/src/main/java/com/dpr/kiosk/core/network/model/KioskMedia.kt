package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class KioskMedia(

    val id: Long,

    val name: String,

    val description: String? = null,

    val type: String,

    val content: KioskMediaContent
)