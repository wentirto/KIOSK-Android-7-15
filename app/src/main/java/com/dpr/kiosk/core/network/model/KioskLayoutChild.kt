package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class KioskLayoutChild(

    val id: Long? = null,

    val x: Int,

    val y: Int,

    val w: Int,

    val h: Int
)