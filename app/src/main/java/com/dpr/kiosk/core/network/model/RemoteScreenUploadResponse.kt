package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RemoteScreenUploadResponse(

    val success: Boolean,

    val message: String,

    val data: RemoteScreenUploadData? = null
)

@Serializable
data class RemoteScreenUploadData(

    val id: Long,

    @SerialName("remote_session_id")
    val remoteSessionId: Long,

    val path: String,

    val url: String,

    val width: Int? = null,

    val height: Int? = null,

    @SerialName("file_size")
    val fileSize: Long? = null,

    @SerialName("captured_at")
    val capturedAt: String? = null
)