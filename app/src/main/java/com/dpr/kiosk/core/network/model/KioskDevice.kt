package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskDevice(

    val id: Long,

    @SerialName("device_name")
    val deviceName: String,

    @SerialName("device_uuid")
    val deviceUuid: String
)