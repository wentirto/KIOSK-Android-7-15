package com.dpr.kiosk.core.cache

import android.content.Context
import android.net.Uri
import android.util.Log
import com.dpr.kiosk.core.network.model.KioskMedia

class KioskMediaSourceResolver(
    context: Context
) {
    companion object {

        private const val TAG =
            "KioskMediaResolver"
    }
    private val mediaCache =
        KioskMediaCache(
            context.applicationContext
        )
    fun resolve(
        media: KioskMedia
    ): String? {

        Log.d(
            TAG,
            "========================================"
        )

        Log.d(
            TAG,
            "RESOLVING MEDIA SOURCE"
        )

        Log.d(
            TAG,
            "Media ID: ${media.id}"
        )

        Log.d(
            TAG,
            "Media Name: ${media.name}"
        )

        Log.d(
            TAG,
            "Media Type: ${media.type}"
        )

        val mediaType =
            media.type
                .trim()
                .lowercase()

        Log.d(
            TAG,
            "Normalized Media Type: $mediaType"
        )

        val localFile =
            mediaCache.findMediaFile(
                media.id
            )

        if (
            localFile != null &&
            localFile.exists() &&
            localFile.isFile &&
            localFile.length() > 0L
        ) {

            val localUri =
                Uri.fromFile(
                    localFile
                ).toString()

            Log.d(
                TAG,
                "----------------------------------------"
            )

            Log.d(
                TAG,
                "MEDIA LOKAL DITEMUKAN"
            )

            Log.d(
                TAG,
                "Media Type: $mediaType"
            )

            Log.d(
                TAG,
                "File: ${localFile.absolutePath}"
            )

            Log.d(
                TAG,
                "Ukuran: ${localFile.length()} bytes"
            )

            Log.d(
                TAG,
                "URI: $localUri"
            )

            Log.d(
                TAG,
                "Menggunakan CACHE LOKAL."
            )

            Log.d(
                TAG,
                "========================================"
            )

            return localUri
        }

        Log.d(
            TAG,
            "----------------------------------------"
        )

        Log.d(
            TAG,
            "MEDIA LOKAL TIDAK DITEMUKAN"
        )

        Log.d(
            TAG,
            "Media Type: $mediaType"
        )

        val remoteUrl =
            media.content.url
                ?: media.content.path

        if (
            remoteUrl.isNullOrBlank()
        ) {

            Log.e(
                TAG,
                "MEDIA TIDAK MEMILIKI URL LOKAL " +
                        "MAUPUN URL CMS."
            )

            Log.e(
                TAG,
                "Media ID: ${media.id}"
            )

            Log.e(
                TAG,
                "Media Type: $mediaType"
            )

            Log.d(
                TAG,
                "========================================"
            )

            return null
        }

        Log.d(
            TAG,
            "Fallback ke URL CMS."
        )

        Log.d(
            TAG,
            "Remote URL: $remoteUrl"
        )

        Log.d(
            TAG,
            "========================================"
        )

        return remoteUrl
    }
}