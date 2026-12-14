package com.dpr.kiosk.core.repository

import android.content.Context
import com.dpr.kiosk.core.network.RetrofitClient
import com.dpr.kiosk.core.network.model.KioskContentResponse
import com.dpr.kiosk.core.network.model.KioskContentRequest
import com.dpr.kiosk.core.security.SecureStorage
import com.dpr.kiosk.core.cache.KioskContentCache
import com.dpr.kiosk.core.cache.KioskMediaSyncManager
import com.dpr.kiosk.core.network.model.KioskContent

class KioskContentRepository(
    context: Context
) {
    private val applicationContext =
        context.applicationContext

    private val secureStorage =
        SecureStorage(
            applicationContext
        )

    private val kioskContentCache =
        KioskContentCache(
            applicationContext
        )

    private val mediaSyncManager =
        KioskMediaSyncManager(
            applicationContext
        )

    private val kioskContentApi =
        RetrofitClient.kioskContentApi

    fun getCachedContent(): KioskContentResponse? {

        return kioskContentCache.load()
    }
    suspend fun getKioskContent():
            Result<KioskContentResponse> {

        val accessToken =
            secureStorage.getAccessToken()

        if (accessToken.isNullOrBlank()) {

            return Result.failure(
                IllegalStateException(
                    "Access token tidak ditemukan. Device belum terdaftar."
                )
            )
        }

        try {

            android.util.Log.d(
                "KioskContentRepository",
                "Memulai request Kiosk Content ke CMS"
            )

            val response =
                kioskContentApi.getKioskContent(
                    KioskContentRequest(
                        access_token = accessToken
                    )
                )

            android.util.Log.d(
                "KioskContentRepository",
                "Response CMS diterima. success=${response.success}"
            )

            if (response.success) {

                kioskContentCache.save(
                    response
                )

                return Result.success(
                    response
                )
            }

            return Result.failure(
                IllegalStateException(
                    response.message
                )
            )

        } catch (exception: Exception) {
            android.util.Log.e(
                "KioskContentRepository",
                "Gagal mengambil content dari CMS",
                exception
            )
        }

        val cachedResponse =
            kioskContentCache.load()

        android.util.Log.d(
            "KioskContentRepository",
            "Local cache tersedia: ${cachedResponse != null}"
        )

        if (cachedResponse != null) {

            return Result.success(
                cachedResponse
            )
        }

        return Result.failure(
            IllegalStateException(
                "Tidak dapat mengambil content dari CMS dan cache lokal belum tersedia."
            )
        )
    }

    suspend fun syncMedia(
        content: KioskContent
    ) {

        try {

            mediaSyncManager.syncContent(
                content
            )

        } catch (_: Exception) {

        }
    }

    suspend fun refreshKioskContent():
            Result<KioskContentResponse> {

        val accessToken =
            secureStorage.getAccessToken()

        if (accessToken.isNullOrBlank()) {

            return Result.failure(
                IllegalStateException(
                    "Access token tidak ditemukan. Device belum terdaftar."
                )
            )
        }

        return try {

            android.util.Log.d(
                "KioskContentRepository",
                "Memulai request Kiosk Content ke CMS"
            )

            val response =
                kioskContentApi.getKioskContent(
                    KioskContentRequest(
                        access_token = accessToken
                    )
                )

            android.util.Log.d(
                "KioskContentRepository",
                "Response CMS diterima. success=${response.success}"
            )

            if (! response.success) {

                return Result.failure(
                    IllegalStateException(
                        response.message
                    )
                )
            }

            kioskContentCache.save(
                response
            )

            Result.success(
                response
            )

        } catch (exception: Exception) {

            Result.failure(
                exception
            )
        }
    }

}