package com.dpr.kiosk.core.cache

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class KioskCacheMetadata(
    context: Context
) {
    companion object {
        private const val DIRECTORY_NAME =
            "kiosk_cache_metadata"
        private const val FILE_NAME =
            "metadata.json"

        private const val TAG =
            "KioskCacheMetadata"
    }
    private val applicationContext =
        context.applicationContext
    private val json =
        Json {
            ignoreUnknownKeys = true
            prettyPrint = true
        }
    private val metadataDirectory =
        File(
            applicationContext.filesDir,
            DIRECTORY_NAME
        )
    private val metadataFile =
        File(
            metadataDirectory,
            FILE_NAME
        )
    @Serializable
    data class Metadata(

        val media: MutableMap<String, CacheItem> =
            mutableMapOf(),

        val slider: MutableMap<String, CacheItem> =
            mutableMapOf(),

        val runningText: MutableMap<String, CacheItem> =
            mutableMapOf()
    )
    @Serializable
    data class CacheItem(

        val orphanSince: Long? = null
    )
    private fun load(): Metadata {

        return try {

            if (!metadataFile.exists()) {

                Metadata()
            } else {

                val content =
                    metadataFile.readText()

                if (content.isBlank()) {

                    Metadata()

                } else {

                    json.decodeFromString<Metadata>(
                        content
                    )
                }
            }

        } catch (_: Exception) {
            Metadata()
        }
    }
    private fun save(
        metadata: Metadata
    ) {

        try {

            if (
                !metadataDirectory.exists()
            ) {

                metadataDirectory.mkdirs()
            }

            val content =
                json.encodeToString(
                    metadata
                )

            metadataFile.writeText(
                content
            )

        } catch (_: Exception) {

        }
    }
    fun markMediaActive(
        mediaId: Long
    ) {

        val metadata =
            load()

        metadata.media.remove(
            mediaId.toString()
        )

        save(
            metadata
        )
    }
    fun markMediaOrphan(
        mediaId: Long,
        now: Long = System.currentTimeMillis()
    ) {

        val metadata =
            load()

        val key =
            mediaId.toString()

        val existing =
            metadata.media[key]

        if (
            existing == null
        ) {

            metadata.media[key] =
                CacheItem(
                    orphanSince = now
                )

            save(
                metadata
            )
        }
    }
    fun getMediaOrphanSince(
        mediaId: Long
    ): Long? {

        return load()
            .media[
            mediaId.toString()
        ]
            ?.orphanSince
    }
    fun removeMedia(
        mediaId: Long
    ) {

        val metadata =
            load()

        metadata.media.remove(
            mediaId.toString()
        )

        save(
            metadata
        )
    }
    fun markSliderActive(
        sliderContentId: Long
    ) {

        val metadata =
            load()

        metadata.slider.remove(
            sliderContentId.toString()
        )

        save(
            metadata
        )
    }
    fun markSliderOrphan(
        sliderContentId: Long,
        now: Long = System.currentTimeMillis()
    ) {

        val metadata =
            load()

        val key =
            sliderContentId.toString()

        val existing =
            metadata.slider[key]

        if (
            existing == null
        ) {

            metadata.slider[key] =
                CacheItem(
                    orphanSince = now
                )

            save(
                metadata
            )
        }
    }
    fun getSliderOrphanSince(
        sliderContentId: Long
    ): Long? {

        return load()
            .slider[
            sliderContentId.toString()
        ]
            ?.orphanSince
    }
    fun removeSlider(
        sliderContentId: Long
    ) {

        val metadata =
            load()

        metadata.slider.remove(
            sliderContentId.toString()
        )

        save(
            metadata
        )
    }

    fun markRunningTextActive(
        runningTextId: Long
    ) {

        val metadata =
            load()

        metadata.runningText.remove(
            runningTextId.toString()
        )

        save(
            metadata
        )
    }

    fun markRunningTextOrphan(
        runningTextId: Long,
        now: Long = System.currentTimeMillis()
    ) {

        val metadata =
            load()

        val key =
            runningTextId.toString()

        val existing =
            metadata.runningText[key]

        if (
            existing == null
        ) {

            metadata.runningText[key] =
                CacheItem(
                    orphanSince = now
                )

            save(
                metadata
            )
        }
    }

    fun getRunningTextOrphanSince(
        runningTextId: Long
    ): Long? {

        return load()
            .runningText[
            runningTextId.toString()
        ]
            ?.orphanSince
    }

    fun removeRunningText(
        runningTextId: Long
    ) {

        val metadata =
            load()

        metadata.runningText.remove(
            runningTextId.toString()
        )

        save(
            metadata
        )
    }

    fun clear() {

        try {

            if (
                metadataFile.exists()
            ) {

                metadataFile.delete()
            }

        } catch (_: Exception) {

        }
    }
}