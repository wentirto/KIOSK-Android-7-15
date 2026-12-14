package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCommandConfirmRequest(

    @SerialName("access_token")
    val accessToken: String
)