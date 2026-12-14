    package com.dpr.kiosk.core.network.model

    import kotlinx.serialization.SerialName
    import kotlinx.serialization.Serializable

    @Serializable
    data class RegisterDeviceResponse(
        val success: Boolean,
        val message: String,
        val data: RegisterDeviceData? = null
    )

    @Serializable
    data class RegisterDeviceData(
        @SerialName("display_id")
        val displayId: Long,

        @SerialName("device_id")
        val deviceId: Long,

        @SerialName("device_uuid")
        val deviceUuid: String,

        @SerialName("access_token")
        val accessToken: String
    )