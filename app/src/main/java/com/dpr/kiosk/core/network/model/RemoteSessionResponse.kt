package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteSessionResponse(
    val success: Boolean,
    val message: String,
    val data: RemoteSessionData? = null
)

@Serializable
data class RemoteSessionData(
    @SerialName("session_id")
    val sessionId: Long,

    val status: String
)