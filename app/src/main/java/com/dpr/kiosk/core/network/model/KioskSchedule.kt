package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class KioskSchedule(

    val id: Long,

    val name: String,

    val description: String? = null
)