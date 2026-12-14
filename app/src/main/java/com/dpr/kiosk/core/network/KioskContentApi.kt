package com.dpr.kiosk.core.network

import com.dpr.kiosk.core.network.model.KioskContentRequest
import com.dpr.kiosk.core.network.model.KioskContentResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface KioskContentApi {

    @POST("api/kiosk/content")
    suspend fun getKioskContent(
        @Body request: KioskContentRequest
    ): KioskContentResponse
}