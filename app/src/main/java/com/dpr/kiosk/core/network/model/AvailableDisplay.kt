
package com.dpr.kiosk.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class AvailableDisplay(
    val id: Long,
    val token: String,
    val name: String
)
