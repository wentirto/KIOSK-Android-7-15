package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class KioskSpot(

    val id: Long,

    val position: KioskPosition,

    val media: KioskMedia
)