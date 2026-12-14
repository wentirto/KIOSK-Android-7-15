
package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HeartbeatRequest(

    @SerialName("device_uuid")
    val deviceUuid: String,

    @SerialName("access_token")
    val accessToken: String,

    @SerialName("ram_used")
    val ramUsed: Long,

    @SerialName("ram_total")
    val ramTotal: Long,

    @SerialName("storage_used")
    val storageUsed: Long,

    @SerialName("storage_total")
    val storageTotal: Long
)
