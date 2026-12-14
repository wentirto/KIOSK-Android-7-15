package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class DisplayMediaStateBatchRequest(
    val device_uuid: String,
    val access_token: String,
    val states: List<DisplayMediaStateItem>
)

@Serializable
data class DisplayMediaStateItem(
    val spot_id: Long,
    val media_id: Long
)