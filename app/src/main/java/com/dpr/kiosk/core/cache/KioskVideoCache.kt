package com.dpr.kiosk.core.cache

import android.content.Context
import java.io.File
class KioskVideoCache(
    context: Context
) {
    private val applicationContext =
        context.applicationContext
    private val mediaDirectory =
        File(
            applicationContext.filesDir,
            "kiosk_media"
        )
    private val videoDirectory =
        File(
            mediaDirectory,
            "videos"
        )

    init {

        if (!videoDirectory.exists()) {
            videoDirectory.mkdirs()
        }
    }
    fun getVideoFile(
        mediaId: Long,
        extension: String = "mp4"
    ): File {

        return File(
            videoDirectory,
            "video_${mediaId}.$extension"
        )
    }

    fun hasVideo(
        mediaId: Long
    ): Boolean {

        val file =
            findVideoFile(
                mediaId
            )

        return file != null &&
                file.exists() &&
                file.length() > 0
    }
    fun findVideoFile(
        mediaId: Long
    ): File? {

        if (!videoDirectory.exists()) {

            return null
        }

        return videoDirectory
            .listFiles()
            ?.firstOrNull { file ->

                file.name.startsWith(
                    "video_${mediaId}."
                ) &&
                        file.length() > 0
            }
    }

    fun deleteVideo(
        mediaId: Long
    ) {

        findVideoFile(
            mediaId
        )?.delete()
    }

    fun getVideoDirectory(): File {

        return videoDirectory
    }
}