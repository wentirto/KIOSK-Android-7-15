package com.dpr.kiosk.core.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitClient {
    private const val BASE_URL =
//        "http://192.168.1.42:8000/"
        "https://kiosk.gikvision.com/"
    private val json = Json {
        ignoreUnknownKeys = true
    }
    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    private val okHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()
    private val retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()

    val remoteAgentApi: RemoteAgentApi =
        retrofit.create(RemoteAgentApi::class.java)

    val kioskContentApi: KioskContentApi by lazy {
        retrofit.create(KioskContentApi::class.java)
    }

    val deviceCommandApi: DeviceCommandApi by lazy {
        retrofit.create(
            DeviceCommandApi::class.java
        )
    }
}