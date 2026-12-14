package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class KioskPosition(

    val x: Int,

    val y: Int,

    val w: Int,

    val h: Int
)