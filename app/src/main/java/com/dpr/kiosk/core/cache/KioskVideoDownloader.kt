package com.dpr.kiosk.core.cache

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

class KioskVideoDownloader(
    context: Context
) {
    private val videoCache =
        KioskVideoCache(
            context.applicationContext
        )
    private val httpClient =
        OkHttpClient()

    suspend fun downloadVideo(
        mediaId: Long,
        videoUrl: String
    ): Result<File> {

        return try {

            val extension =
                getFileExtension(
                    videoUrl
                )

            val videoFile =
                videoCache.getVideoFile(
                    mediaId = mediaId,
                    extension = extension
                )

            if (
                videoFile.exists() &&
                videoFile.length() > 0
            ) {

                return Result.success(
                    videoFile
                )
            }

            if (videoFile.exists()) {

                videoFile.delete()
            }

            val request =
                Request.Builder()
                    .url(videoUrl)
                    .get()
                    .build()

            httpClient
                .newCall(request)
                .execute()
                .use { response ->

                    if (!response.isSuccessful) {

                        return Result.failure(
                            IllegalStateException(
                                "Gagal download video. " +
                                        "HTTP ${response.code}"
                            )
                        )
                    }

                    val responseBody =
                        response.body
                            ?: return Result.failure(
                                IllegalStateException(
                                    "Response video kosong."
                                )
                            )

                    responseBody
                        .byteStream()
                        .use { inputStream ->

                            videoFile
                                .outputStream()
                                .use { outputStream ->

                                    inputStream.copyTo(
                                        outputStream
                                    )
                                }
                        }
                }

            if (
                !videoFile.exists() ||
                videoFile.length() <= 0
            ) {

                return Result.failure(
                    IllegalStateException(
                        "File video hasil download kosong."
                    )
                )
            }

            Result.success(
                videoFile
            )

        } catch (exception: Exception) {

            Result.failure(
                exception
            )
        }
    }

    private fun getFileExtension(
        url: String
    ): String {

        val cleanUrl =
            url.substringBefore("?")

        val extension =
            cleanUrl
                .substringAfterLast(
                    ".",
                    missingDelimiterValue = ""
                )
                .lowercase()

        return if (
            extension.isBlank() ||
            extension.length > 5
        ) {

            "mp4"

        } else {

            extension
        }
    }
}