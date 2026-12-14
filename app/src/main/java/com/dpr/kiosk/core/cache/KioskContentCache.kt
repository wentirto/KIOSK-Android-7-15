package com.dpr.kiosk.core.cache

import android.content.Context
import com.dpr.kiosk.core.network.model.KioskContentResponse
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class KioskContentCache(
    context: Context
) {
    private val applicationContext =
        context.applicationContext
    private val json =
        Json {
            ignoreUnknownKeys = true
            prettyPrint = false
        }
    private val cacheDirectory =
        File(
            applicationContext.filesDir,
            "kiosk_content"
        )
    private val cacheFile =
        File(
            cacheDirectory,
            "content.json"
        )
    fun save(
        response: KioskContentResponse
    ) {

        try {

            if (!cacheDirectory.exists()) {

                cacheDirectory.mkdirs()
            }

            val contentJson =
                json.encodeToString(
                    response
                )

            cacheFile.writeText(
                contentJson
            )

        } catch (_: Exception) {

        }
    }
    fun load():
            KioskContentResponse? {

        return try {

            if (!cacheFile.exists()) {

                return null
            }

            val contentJson =
                cacheFile.readText()

            if (contentJson.isBlank()) {

                return null
            }

            json.decodeFromString<
                    KioskContentResponse
                    >(
                contentJson
            )

        } catch (_: Exception) {

            null
        }
    }
    fun clear() {

        try {

            if (cacheFile.exists()) {

                cacheFile.delete()
            }

        } catch (_: Exception) {

        }
    }
}