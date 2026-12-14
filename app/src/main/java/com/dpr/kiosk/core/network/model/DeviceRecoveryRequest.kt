package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceRecoveryRequest(
    @SerialName("device_uuid")
    val deviceUuid: String,

    @SerialName("display_id")
    val displayId: Long,

    @SerialName("display_token")
    val displayToken: String,

    @SerialName("admin_pin")
    val adminPin: String,

    @SerialName("device_name")
    val deviceName: String,

    val manufacturer: String? = null,

    val model: String? = null,

    @SerialName("android_version")
    val androidVersion: String? = null,

    @SerialName("app_version")
    val appVersion: String? = null
)