package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteSessionActivateRequest(

    @SerialName("access_token")
    val accessToken: String
)