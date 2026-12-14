
package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class AdminPinVerifyResponse(
    val success: Boolean,
    val verified: Boolean,
    val message: String
)
