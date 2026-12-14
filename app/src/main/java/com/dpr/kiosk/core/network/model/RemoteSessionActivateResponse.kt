package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteSessionActivateResponse(
    val success: Boolean,
    val message: String,
    val data: RemoteSessionActivateData? = null
)

@Serializable
data class RemoteSessionActivateData(

    @SerialName("session_id")
    val sessionId: Long,

    val status: String
)