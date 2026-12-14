package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HeartbeatResponse(

    val success: Boolean,

    val message: String,

    val data: HeartbeatData? = null

)

@Serializable
data class HeartbeatData(

    @SerialName("device_id")
val deviceId: Long,

@SerialName("last_seen_at")
val lastSeenAt: String? = null

)
