package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskScreen(

    val id: Long,

    val name: String,

    val width: Int,

    val height: Int,

    val mode: String,

    @SerialName("aspect_ratio")
    val aspectRatio: String? = null,

    val column: Int,

    val row: Int
)