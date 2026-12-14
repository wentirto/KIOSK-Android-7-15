package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class AdminPinVerifyRequest(
    val display_id: Long,
    val pin: String
)
