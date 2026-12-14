package com.dpr.kiosk.core.cache

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File

class KioskMediaDownloader(
    context: Context
) {

    companion object {

        private const val TAG =
            "KioskMediaDownloader"

        private const val BUFFER_SIZE =
            64 * 1024
    }

    private val applicationContext =
        context.applicationContext

    private val mediaCache =
        KioskMediaCache(
            applicationContext
        )

    private val httpClient =
        OkHttpClient.Builder()
            .build()
    suspend fun downloadMedia(
        mediaId: Long,
        mediaUrl: String
    ): Result<File> {

        val extension =
            getFileExtension(
                mediaUrl
            )

        val destination =
            mediaCache.getMediaFile(
                mediaId = mediaId,
                extension = extension
            )

        Log.d(
            TAG,
            "Persiapan download media. " +
                    "Media ID: $mediaId, " +
                    "Extension: $extension"
        )

        return download(
            url = mediaUrl,
            destination = destination
        )
    }
    suspend fun downloadSliderContent(
        sliderContentId: Long,
        mediaUrl: String
    ): Result<File> {

        val extension =
            getFileExtension(
                mediaUrl
            )

        val destination =
            mediaCache.getSliderFile(
                sliderContentId = sliderContentId,
                extension = extension
            )

        Log.d(
            TAG,
            "Persiapan download Slider Content. " +
                    "Slider Content ID: $sliderContentId, " +
                    "Extension: $extension"
        )

        return download(
            url = mediaUrl,
            destination = destination
        )
    }
    private suspend fun download(
        url: String,
        destination: File
    ): Result<File> {

        return withContext(
            Dispatchers.IO
        ) {

            val temporaryFile =
                File(
                    destination.parentFile,
                    "${destination.name}.download"
                )

            try {

                Log.d(
                    TAG,
                    "========================================"
                )

                Log.d(
                    TAG,
                    "MULAI DOWNLOAD"
                )

                Log.d(
                    TAG,
                    "URL: $url"
                )

                Log.d(
                    TAG,
                    "Destination: " +
                            destination.absolutePath
                )

                Log.d(
                    TAG,
                    "Temporary: " +
                            temporaryFile.absolutePath
                )

                if (
                    temporaryFile.exists()
                ) {

                    Log.d(
                        TAG,
                        "Temporary file lama ditemukan."
                    )

                    Log.d(
                        TAG,
                        "Ukuran: " +
                                "${temporaryFile.length()} bytes"
                    )

                    temporaryFile.delete()

                    Log.d(
                        TAG,
                        "Temporary file lama dihapus."
                    )
                }

                val request =
                    Request.Builder()
                        .url(url)
                        .get()
                        .build()

                Log.d(
                    TAG,
                    "Membuat HTTP Request..."
                )

                httpClient
                    .newCall(request)
                    .execute()
                    .use { response ->

                        Log.d(
                            TAG,
                            "HTTP Response Code: " +
                                    "${response.code}"
                        )

                        if (
                            !response.isSuccessful
                        ) {

                            return@withContext Result.failure(
                                IllegalStateException(
                                    "Gagal download media. " +
                                            "HTTP ${response.code}"
                                )
                            )
                        }

                        val body =
                            response.body
                                ?: return@withContext Result.failure(
                                    IllegalStateException(
                                        "Response media kosong."
                                    )
                                )

                        val expectedLength =
                            body.contentLength()

                        Log.d(
                            TAG,
                            "Expected Content Length: " +
                                    "$expectedLength bytes"
                        )

                        var downloadedBytes =
                            0L

                        body.byteStream().use { input ->

                            temporaryFile
                                .outputStream()
                                .use { output ->

                                    val buffer =
                                        ByteArray(
                                            BUFFER_SIZE
                                        )

                                    while (true) {

                                        val bytesRead =
                                            input.read(
                                                buffer
                                            )

                                        if (
                                            bytesRead == -1
                                        ) {

                                            break
                                        }

                                        output.write(
                                            buffer,
                                            0,
                                            bytesRead
                                        )

                                        downloadedBytes +=
                                            bytesRead
                                    }

                                    output.flush()
                                }
                        }

                        Log.d(
                            TAG,
                            "Downloaded: " +
                                    "$downloadedBytes bytes"
                        )

                        if (
                            expectedLength >= 0 &&
                            downloadedBytes !=
                            expectedLength
                        ) {

                            Log.e(
                                TAG,
                                "DOWNLOAD TIDAK LENGKAP!"
                            )

                            Log.e(
                                TAG,
                                "Expected: " +
                                        "$expectedLength bytes"
                            )

                            Log.e(
                                TAG,
                                "Actual: " +
                                        "$downloadedBytes bytes"
                            )

                            temporaryFile.delete()

                            return@withContext Result.failure(
                                IllegalStateException(
                                    "Download media tidak lengkap. " +
                                            "Expected=$expectedLength, " +
                                            "Actual=$downloadedBytes"
                                )
                            )
                        }
                    }

                if (
                    !temporaryFile.exists()
                ) {

                    return@withContext Result.failure(
                        IllegalStateException(
                            "Temporary file tidak ditemukan."
                        )
                    )
                }

                if (
                    !temporaryFile.isFile
                ) {

                    temporaryFile.delete()

                    return@withContext Result.failure(
                        IllegalStateException(
                            "Temporary path bukan file."
                        )
                    )
                }

                if (
                    temporaryFile.length() <= 0L
                ) {

                    temporaryFile.delete()

                    return@withContext Result.failure(
                        IllegalStateException(
                            "File hasil download kosong."
                        )
                    )
                }

                Log.d(
                    TAG,
                    "Temporary download valid."
                )

                Log.d(
                    TAG,
                    "Ukuran temporary: " +
                            "${temporaryFile.length()} bytes"
                )

                if (
                    destination.exists()
                ) {

                    Log.d(
                        TAG,
                        "Cache lama ditemukan."
                    )

                    Log.d(
                        TAG,
                        "Ukuran cache lama: " +
                                "${destination.length()} bytes"
                    )

                    val deleted =
                        destination.delete()

                    if (!deleted) {

                        temporaryFile.delete()

                        return@withContext Result.failure(
                            IllegalStateException(
                                "Gagal menghapus cache lama."
                            )
                        )
                    }

                    Log.d(
                        TAG,
                        "Cache lama berhasil dihapus."
                    )
                }

                val renamed =
                    temporaryFile.renameTo(
                        destination
                    )


                if (
                    !renamed
                ) {
                    temporaryFile.delete()

                    return@withContext Result.failure(
                        IllegalStateException(
                            "Gagal memindahkan file " +
                                    "temporary ke cache."
                        )
                    )
                }

                if (
                    !destination.exists() ||
                    !destination.isFile ||
                    destination.length() <= 0L
                ) {

                    destination.delete()

                    return@withContext Result.failure(
                        IllegalStateException(
                            "File cache final tidak valid."
                        )
                    )
                }

                Log.d(
                    TAG,
                    "========================================"
                )

                Log.d(
                    TAG,
                    "DOWNLOAD BERHASIL"
                )

                Log.d(
                    TAG,
                    "File: " +
                            destination.absolutePath
                )

                Log.d(
                    TAG,
                    "Ukuran: " +
                            "${destination.length()} bytes"
                )

                Log.d(
                    TAG,
                    "========================================"
                )


                Result.success(
                    destination
                )

            } catch (
                exception: Exception
            ) {

                Log.e(
                    TAG,
                    "Terjadi error saat download media.",
                    exception
                )

                if (
                    temporaryFile.exists()
                ) {

                    temporaryFile.delete()

                    Log.d(
                        TAG,
                        "Temporary file dibersihkan."
                    )
                }

                Result.failure(
                    exception
                )
            }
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
                    ""
                )
                .lowercase()

        return if (
            extension.isBlank() ||
            extension.length > 10
        ) {

            "bin"

        } else {

            extension
        }
    }
}