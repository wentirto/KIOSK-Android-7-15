package com.dpr.kiosk.core.cache

import android.content.Context
import android.util.Log
import com.dpr.kiosk.core.network.model.KioskContent
import com.dpr.kiosk.core.network.model.KioskMedia

class KioskMediaSyncManager(
    context: Context
) {
    companion object {
        private const val TAG =
            "KioskMediaSync"
        private const val CACHE_RETENTION_DAYS =
            7L
        private const val CACHE_RETENTION_MILLIS =
            CACHE_RETENTION_DAYS *
                    24L *
                    60L *
                    60L *
                    1000L
    }
    private val applicationContext =
        context.applicationContext
    private val mediaCache =
        KioskMediaCache(
            applicationContext
        )
    private val mediaDownloader =
        KioskMediaDownloader(
            applicationContext
        )
    private val cacheMetadata =
        KioskCacheMetadata(
            applicationContext
        )
    suspend fun syncContent(
        content: KioskContent
    ) {

        Log.d(
            TAG,
            "================================================"
        )

        Log.d(
            TAG,
            "Memulai media synchronization"
        )

        Log.d(
            TAG,
            "Jumlah spot: ${content.spots.size}"
        )

        content.spots.forEach { spot ->

            try {

                Log.d(
                    TAG,
                    "Sync media ID=${spot.media.id}, " +
                            "type=${spot.media.type}, " +
                            "name=${spot.media.name}"
                )

                syncMedia(
                    spot.media
                )

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Gagal sync media ID=${spot.media.id}",
                    exception
                )
            }
        }

        try {

            cleanupUnusedMediaCache(
                content
            )

        } catch (exception: Exception) {

            Log.e(
                TAG,
                "Gagal melakukan media cache housekeeping",
                exception
            )
        }

        try {

            cleanupUnusedSliderCache(
                content
            )

        } catch (exception: Exception) {

            Log.e(
                TAG,
                "Gagal melakukan slider cache housekeeping",
                exception
            )
        }

        Log.d(
            TAG,
            "Media synchronization selesai"
        )

        Log.d(
            TAG,
            "================================================"
        )
    }
    private suspend fun syncMedia(
        media: KioskMedia
    ) {

        val mediaType =
            media.type
                .trim()
                .lowercase()

        when (mediaType) {

            "video" -> {

                syncVideo(
                    media
                )
            }

            "image" -> {

                syncImage(
                    media
                )
            }

            "slider" -> {

                syncSlider(
                    media
                )
            }

            else -> {

                Log.d(
                    TAG,
                    "Belum ada mekanisme cache untuk " +
                            "media type: $mediaType " +
                            "(ID=${media.id})"
                )
            }
        }
    }
    private suspend fun syncVideo(
        media: KioskMedia
    ) {

        Log.d(
            TAG,
            "------------------------------------------------"
        )

        Log.d(
            TAG,
            "Sync VIDEO"
        )

        Log.d(
            TAG,
            "Media ID : ${media.id}"
        )

        Log.d(
            TAG,
            "Media name : ${media.name}"
        )

        val cachedFile =
            mediaCache.findMediaFile(
                media.id
            )

        if (
            cachedFile != null &&
            cachedFile.exists() &&
            cachedFile.length() > 0L
        ) {

            Log.d(
                TAG,
                "Video sudah tersedia di cache:"
            )

            Log.d(
                TAG,
                "Path: ${cachedFile.absolutePath}"
            )

            cacheMetadata.markMediaActive(
                media.id
            )

            return
        }

        val videoUrl =
            media.content.url
                ?: media.content.path


        if (
            videoUrl.isNullOrBlank()
        ) {

            Log.e(
                TAG,
                "URL/path video kosong. " +
                        "Media ID=${media.id}"
            )

            return
        }

        Log.d(
            TAG,
            "Video URL: $videoUrl"
        )

        val result =
            mediaDownloader.downloadMedia(
                media.id,
                videoUrl
            )

        if (result.isSuccess) {

            Log.d(
                TAG,
                "Video berhasil di-download. " +
                        "Media ID=${media.id}"
            )

            cacheMetadata.markMediaActive(
                media.id
            )

        } else {

            Log.e(
                TAG,
                "Gagal download video. " +
                        "Media ID=${media.id}, " +
                        "error=${result.exceptionOrNull()?.message}"
            )
        }
    }
    private suspend fun syncImage(
        media: KioskMedia
    ) {

        Log.d(
            TAG,
            "------------------------------------------------"
        )

        Log.d(
            TAG,
            "Sync IMAGE"
        )

        Log.d(
            TAG,
            "Media ID : ${media.id}"
        )

        Log.d(
            TAG,
            "Media name : ${media.name}"
        )

        val cachedFile =
            mediaCache.findMediaFile(
                media.id
            )


        if (
            cachedFile != null &&
            cachedFile.exists() &&
            cachedFile.length() > 0L
        ) {

            Log.d(
                TAG,
                "Image sudah tersedia di cache:"
            )

            Log.d(
                TAG,
                "Path: ${cachedFile.absolutePath}"
            )

            cacheMetadata.markMediaActive(
                media.id
            )

            return
        }

        val imageUrl =
            media.content.url
                ?: media.content.path

        if (
            imageUrl.isNullOrBlank()
        ) {

            Log.e(
                TAG,
                "URL/path image kosong. " +
                        "Media ID=${media.id}"
            )

            return
        }

        Log.d(
            TAG,
            "Image URL: $imageUrl"
        )

        val result =
            mediaDownloader.downloadMedia(
                media.id,
                imageUrl
            )

        if (result.isSuccess) {

            Log.d(
                TAG,
                "Image berhasil di-download. " +
                        "Media ID=${media.id}"
            )

            cacheMetadata.markMediaActive(
                media.id
            )

        } else {

            Log.e(
                TAG,
                "Gagal download image. " +
                        "Media ID=${media.id}, " +
                        "error=${result.exceptionOrNull()?.message}"
            )
        }
    }
    private suspend fun syncSlider(
        media: KioskMedia
    ) {

        Log.d(
            TAG,
            "------------------------------------------------"
        )

        Log.d(
            TAG,
            "Sync SLIDER"
        )

        Log.d(
            TAG,
            "Media ID : ${media.id}"
        )

        Log.d(
            TAG,
            "Media name : ${media.name}"
        )

        val sliderContents =
            media.content.contents
                .sortedBy {
                    it.sortOrder
                }

        if (
            sliderContents.isEmpty()
        ) {

            Log.d(
                TAG,
                "Slider tidak memiliki content."
            )

            return
        }

        Log.d(
            TAG,
            "Jumlah slider content: " +
                    sliderContents.size
        )

        sliderContents.forEach { sliderContent ->

            try {

                Log.d(
                    TAG,
                    "Sync slider content " +
                            "ID=${sliderContent.id}, " +
                            "name=${sliderContent.name}"
                )

                val cachedFile =
                    mediaCache.findSliderFile(
                        sliderContent.id
                    )

                if (
                    cachedFile != null &&
                    cachedFile.exists() &&
                    cachedFile.length() > 0L
                ) {

                    Log.d(
                        TAG,
                        "Slider content sudah tersedia:"
                    )

                    Log.d(
                        TAG,
                        "Path: ${cachedFile.absolutePath}"
                    )

                    cacheMetadata.markSliderActive(
                        sliderContent.id
                    )

                    return@forEach
                }

                val sliderUrl =
                    sliderContent.url
                        ?: sliderContent.file

                if (
                    sliderUrl.isNullOrBlank()
                ) {

                    Log.e(
                        TAG,
                        "URL/file slider kosong. " +
                                "Slider content ID=" +
                                "${sliderContent.id}"
                    )

                    return@forEach
                }

                Log.d(
                    TAG,
                    "Slider URL: $sliderUrl"
                )

                val result =
                    mediaDownloader.downloadSliderContent(
                        sliderContent.id,
                        sliderUrl
                    )

                if (
                    result.isSuccess
                ) {

                    Log.d(
                        TAG,
                        "Slider content berhasil " +
                                "di-download. " +
                                "ID=${sliderContent.id}"
                    )

                    cacheMetadata.markSliderActive(
                        sliderContent.id
                    )

                } else {

                    Log.e(
                        TAG,
                        "Gagal download slider content. " +
                                "ID=${sliderContent.id}, " +
                                "error=${result.exceptionOrNull()?.message}"
                    )
                }

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Exception saat sync slider content " +
                            "ID=${sliderContent.id}",
                    exception
                )
            }
        }
    }
    private fun cleanupUnusedMediaCache(
        content: KioskContent
    ) {

        val activeMediaIds =
            content.spots
                .map { spot ->
                    spot.media.id
                }
                .toSet()

        Log.d(
            TAG,
            "Active media IDs: $activeMediaIds"
        )

        val cachedFiles =
            mediaCache.getAllMediaFiles()

        if (
            cachedFiles.isEmpty()
        ) {

            Log.d(
                TAG,
                "Tidak ada media cache untuk housekeeping."
            )

            return
        }

        Log.d(
            TAG,
            "Jumlah media cache: " +
                    cachedFiles.size
        )

        val now =
            System.currentTimeMillis()

        cachedFiles.forEach { file ->

            val mediaId =
                mediaCache.getMediaIdFromFile(
                    file
                )
                    ?: return@forEach

            if (
                mediaId in activeMediaIds
            ) {

                cacheMetadata.markMediaActive(
                    mediaId
                )

                Log.d(
                    TAG,
                    "Media masih aktif: ID=$mediaId"
                )

                return@forEach
            }

            cacheMetadata.markMediaOrphan(
                mediaId,
                now
            )

            val orphanSince =
                cacheMetadata.getMediaOrphanSince(
                    mediaId
                )
                    ?: return@forEach

            val orphanAge =
                now - orphanSince

            if (
                orphanAge >=
                CACHE_RETENTION_MILLIS
            ) {

                Log.d(
                    TAG,
                    "Media sudah orphan >= " +
                            "$CACHE_RETENTION_DAYS hari. " +
                            "Menghapus ID=$mediaId"
                )

                val deleted =
                    mediaCache.deleteMediaFile(
                        mediaId
                    )

                if (deleted) {

                    cacheMetadata.removeMedia(
                        mediaId
                    )

                    Log.d(
                        TAG,
                        "Media cache berhasil dihapus: " +
                                "ID=$mediaId"
                    )

                } else {

                    Log.e(
                        TAG,
                        "Gagal menghapus media cache: " +
                                "ID=$mediaId"
                    )
                }

            } else {

                val remaining =
                    CACHE_RETENTION_MILLIS -
                            orphanAge

                val remainingDays =
                    remaining /
                            (24L * 60L * 60L * 1000L)

                Log.d(
                    TAG,
                    "Media orphan masih dipertahankan: " +
                            "ID=$mediaId, " +
                            "remaining≈${remainingDays} hari"
                )
            }
        }
    }
    private fun cleanupUnusedSliderCache(
        content: KioskContent
    ) {
        val activeSliderIds =
            content.spots
                .flatMap { spot ->

                    val media =
                        spot.media

                    if (
                        media.type.equals(
                            "slider",
                            ignoreCase = true
                        )
                    ) {

                        media.content.contents

                    } else {

                        emptyList()
                    }
                }
                .map { sliderContent ->
                    sliderContent.id
                }
                .toSet()

        Log.d(
            TAG,
            "Active slider IDs: $activeSliderIds"
        )

        val cachedFiles =
            mediaCache.getAllSliderFiles()

        if (
            cachedFiles.isEmpty()
        ) {

            Log.d(
                TAG,
                "Tidak ada slider cache untuk housekeeping."
            )

            return
        }

        Log.d(
            TAG,
            "Jumlah slider cache: " +
                    cachedFiles.size
        )

        val now =
            System.currentTimeMillis()

        cachedFiles.forEach { file ->

            val sliderContentId =
                mediaCache.getSliderContentIdFromFile(
                    file
                )
                    ?: return@forEach

            if (
                sliderContentId in activeSliderIds
            ) {

                cacheMetadata.markSliderActive(
                    sliderContentId
                )

                Log.d(
                    TAG,
                    "Slider masih aktif: " +
                            "ID=$sliderContentId"
                )

                return@forEach
            }

            cacheMetadata.markSliderOrphan(
                sliderContentId,
                now
            )

            val orphanSince =
                cacheMetadata.getSliderOrphanSince(
                    sliderContentId
                )
                    ?: return@forEach

            val orphanAge =
                now - orphanSince

            if (
                orphanAge >=
                CACHE_RETENTION_MILLIS
            ) {

                Log.d(
                    TAG,
                    "Slider sudah orphan >= " +
                            "$CACHE_RETENTION_DAYS hari. " +
                            "Menghapus ID=$sliderContentId"
                )

                val deleted =
                    mediaCache.deleteSliderFile(
                        sliderContentId
                    )

                if (deleted) {

                    cacheMetadata.removeSlider(
                        sliderContentId
                    )

                    Log.d(
                        TAG,
                        "Slider cache berhasil dihapus: " +
                                "ID=$sliderContentId"
                    )

                } else {

                    Log.e(
                        TAG,
                        "Gagal menghapus slider cache: " +
                                "ID=$sliderContentId"
                    )
                }

            } else {

                val remaining =
                    CACHE_RETENTION_MILLIS -
                            orphanAge

                val remainingDays =
                    remaining /
                            (24L * 60L * 60L * 1000L)

                Log.d(
                    TAG,
                    "Slider orphan masih dipertahankan: " +
                            "ID=$sliderContentId, " +
                            "remaining≈${remainingDays} hari"
                )
            }
        }
    }
}