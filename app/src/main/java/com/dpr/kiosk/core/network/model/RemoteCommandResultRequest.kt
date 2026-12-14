package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteCommandResultRequest(
    val status: String,

    @SerialName("error_message")
    val errorMessage: String? = null,

    @SerialName("access_token")
    val accessToken: String
)