package com.dpr.kiosk.core.cache

import android.content.Context
import android.util.Log
import java.io.File

class KioskMediaCache(
    context: Context
) {
    companion object {
        private const val TAG =
            "KioskMediaCache"
    }
    private val applicationContext =
        context.applicationContext
    private val kioskMediaDirectory =
        File(
            applicationContext.filesDir,
            "kiosk_media"
        )
    private val mediaDirectory =
        File(
            kioskMediaDirectory,
            "media"
        )
    private val sliderDirectory =
        File(
            kioskMediaDirectory,
            "slider"
        )

    init {

        ensureDirectory(
            mediaDirectory
        )

        ensureDirectory(
            sliderDirectory
        )
    }
    private fun ensureDirectory(
        directory: File
    ) {

        if (
            directory.exists()
        ) {

            if (
                !directory.isDirectory
            ) {

                Log.e(
                    TAG,
                    "Path bukan directory: " +
                            directory.absolutePath
                )
            }

            return
        }

        val created =
            directory.mkdirs()

        if (created) {

            Log.d(
                TAG,
                "Directory berhasil dibuat: " +
                        directory.absolutePath
            )

        } else if (
            !directory.exists()
        ) {

            Log.e(
                TAG,
                "Gagal membuat directory: " +
                        directory.absolutePath
            )
        }
    }
    fun getMediaFile(
        mediaId: Long,
        extension: String
    ): File {

        val safeExtension =
            normalizeExtension(
                extension
            )

        return File(
            mediaDirectory,
            "$mediaId.$safeExtension"
        )
    }
    fun findMediaFile(
        mediaId: Long
    ): File? {

        if (
            !mediaDirectory.exists() ||
            !mediaDirectory.isDirectory
        ) {

            return null
        }

        val expectedName =
            mediaId.toString()

        val files =
            mediaDirectory.listFiles()
                ?: return null

        val cachedFile =
            files.firstOrNull { file ->

                file.isFile &&

                        !file.name.endsWith(
                            ".download",
                            ignoreCase = true
                        ) &&

                        file.nameWithoutExtension ==
                        expectedName &&

                        file.length() > 0L
            }

        if (
            cachedFile != null
        ) {

            Log.d(
                TAG,
                "Cache media ditemukan."
            )

            Log.d(
                TAG,
                "Media ID: $mediaId"
            )

            Log.d(
                TAG,
                "File: ${cachedFile.absolutePath}"
            )

            Log.d(
                TAG,
                "Ukuran: ${cachedFile.length()} bytes"
            )
        }


        return cachedFile
    }
    fun getSliderFile(
        sliderContentId: Long,
        extension: String
    ): File {

        val safeExtension =
            normalizeExtension(
                extension
            )

        return File(
            sliderDirectory,
            "$sliderContentId.$safeExtension"
        )
    }
    fun findSliderFile(
        sliderContentId: Long
    ): File? {

        if (
            !sliderDirectory.exists() ||
            !sliderDirectory.isDirectory
        ) {

            return null
        }

        val expectedName =
            sliderContentId.toString()

        val files =
            sliderDirectory.listFiles()
                ?: return null

        val cachedFile =
            files.firstOrNull { file ->

                file.isFile &&

                        !file.name.endsWith(
                            ".download",
                            ignoreCase = true
                        ) &&

                        file.nameWithoutExtension ==
                        expectedName &&

                        file.length() > 0L
            }

        if (
            cachedFile != null
        ) {

            Log.d(
                TAG,
                "Cache Slider ditemukan."
            )

            Log.d(
                TAG,
                "Slider Content ID: " +
                        "$sliderContentId"
            )

            Log.d(
                TAG,
                "File: ${cachedFile.absolutePath}"
            )

            Log.d(
                TAG,
                "Ukuran: ${cachedFile.length()} bytes"
            )
        }

        return cachedFile
    }
    fun getAllSliderFiles(): List<File> {

        if (
            !sliderDirectory.exists() ||
            !sliderDirectory.isDirectory
        ) {
            return emptyList()
        }

        return sliderDirectory
            .listFiles()
            ?.filter { file ->
                file.isFile &&
                        !file.name.endsWith(
                            ".download",
                            ignoreCase = true
                        ) &&
                        file.length() > 0L
            }
            ?: emptyList()
    }
    fun getSliderContentIdFromFile(
        file: File
    ): Long? {

        if (!file.isFile) {
            return null
        }

        return file.nameWithoutExtension
            .toLongOrNull()
    }
    fun deleteSliderFile(
        sliderContentId: Long
    ): Boolean {

        if (
            !sliderDirectory.exists() ||
            !sliderDirectory.isDirectory
        ) {
            return false
        }

        val files =
            sliderDirectory
                .listFiles()
                ?: return false

        var deleted = false

        files.forEach { file ->

            if (
                file.isFile &&
                !file.name.endsWith(
                    ".download",
                    ignoreCase = true
                ) &&
                file.nameWithoutExtension ==
                sliderContentId.toString()
            ) {

                try {

                    if (file.delete()) {

                        Log.d(
                            TAG,
                            "Slider cache berhasil dihapus: ${file.name}"
                        )

                        deleted = true
                    }

                } catch (exception: Exception) {

                    Log.e(
                        TAG,
                        "Gagal menghapus slider cache: ${file.name}",
                        exception
                    )
                }
            }
        }

        return deleted
    }

    fun getMediaDirectory(): File {

        return mediaDirectory
    }

    fun getSliderDirectory(): File {

        return sliderDirectory
    }
    private fun normalizeExtension(
        extension: String
    ): String {

        val normalized =
            extension
                .trim()
                .lowercase()
                .removePrefix(".")


        return if (
            normalized.isBlank()
        ) {

            "bin"

        } else {

            normalized
        }
    }
    fun getAllMediaFiles(): List<File> {

        if (
            !mediaDirectory.exists() ||
            !mediaDirectory.isDirectory
        ) {
            return emptyList()
        }

        return mediaDirectory
            .listFiles()
            ?.filter { file ->
                file.isFile &&
                        !file.name.endsWith(
                            ".download",
                            ignoreCase = true
                        ) &&
                        file.length() > 0L
            }
            ?: emptyList()
    }
    fun getMediaIdFromFile(
        file: File
    ): Long? {

        if (!file.isFile) {
            return null
        }

        return file.nameWithoutExtension
            .toLongOrNull()
    }
    fun deleteMediaFile(
        mediaId: Long
    ): Boolean {

        if (
            !mediaDirectory.exists() ||
            !mediaDirectory.isDirectory
        ) {
            return false
        }

        val files =
            mediaDirectory
                .listFiles()
                ?: return false

        var deleted = false

        files.forEach { file ->

            if (
                file.isFile &&
                !file.name.endsWith(
                    ".download",
                    ignoreCase = true
                ) &&
                file.nameWithoutExtension ==
                mediaId.toString()
            ) {

                try {

                    if (file.delete()) {

                        Log.d(
                            TAG,
                            "Media cache berhasil dihapus: ${file.name}"
                        )

                        deleted = true
                    }

                } catch (exception: Exception) {

                    Log.e(
                        TAG,
                        "Gagal menghapus media cache: ${file.name}",
                        exception
                    )
                }
            }
        }

        return deleted
    }

}