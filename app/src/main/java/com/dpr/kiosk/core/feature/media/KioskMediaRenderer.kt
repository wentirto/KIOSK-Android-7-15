package com.dpr.kiosk.feature.content.media

import android.util.Log

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

import com.dpr.kiosk.core.analytics.HtmlTouchManager
import com.dpr.kiosk.core.cache.KioskMediaSourceResolver
import com.dpr.kiosk.core.feature.media.KioskHlsRenderer
import com.dpr.kiosk.core.feature.media.KioskHtmlRenderer
import com.dpr.kiosk.core.feature.media.KioskImageRenderer
import com.dpr.kiosk.core.feature.media.KioskSliderRenderer
import com.dpr.kiosk.core.feature.media.KioskVideoRenderer
import com.dpr.kiosk.core.network.model.KioskMedia

@Composable
fun KioskMediaRenderer(
    media: KioskMedia,
    modifier: Modifier = Modifier,
    isHtmlFullscreen: Boolean = false,
    isRakBukuFullscreen: Boolean = false,
    returnHomeVersion: Int = 0,
    navigationUrl: String? = null,
    navigationRequestVersion: Int = 0,
    onHtmlTouch: () -> Unit = {},
    onHtmlNavigation: (String) -> Unit = {},
    onRakBukuOpen: () -> Unit = {},
    onExitHtmlFullscreen: () -> Unit = {}
) {

    val context = LocalContext.current

    val mediaSourceResolver = remember {
        KioskMediaSourceResolver(
            context.applicationContext
        )
    }

    val htmlTouchManager = remember {
        HtmlTouchManager(
            context.applicationContext
        )
    }

    val mediaType = media.type
        .trim()
        .lowercase()

    when (mediaType) {

        "image" -> {

            val imageSource =
                mediaSourceResolver.resolve(media)

            if (!imageSource.isNullOrBlank()) {

                KioskImageRenderer(
                    imageUrl = imageSource,
                    modifier = modifier
                )

            } else {

                MediaErrorBox(
                    message = "Gambar tidak tersedia.",
                    modifier = modifier
                )
            }
        }

        "video" -> {

            val videoSource =
                mediaSourceResolver.resolve(media)

            if (!videoSource.isNullOrBlank()) {

                KioskVideoRenderer(
                    videoUrl = videoSource,
                    modifier = modifier
                )

            } else {

                MediaErrorBox(
                    message = "Video tidak tersedia.",
                    modifier = modifier
                )
            }
        }

        "hls" -> {

            val hlsUrl =
                media.content.url
                    ?: media.content.path

            if (!hlsUrl.isNullOrBlank()) {

                KioskHlsRenderer(
                    hlsUrl = hlsUrl,
                    modifier = modifier
                )

            } else {

                MediaErrorBox(
                    message = "HLS URL tidak tersedia.",
                    modifier = modifier
                )
            }
        }

        "html" -> {

            val htmlContent =
                media.content.htmlContent

            val htmlUrl =
                media.content.url
                    ?: media.content.path

            if (
                !htmlContent.isNullOrBlank() ||
                !htmlUrl.isNullOrBlank()
            ) {

                KioskHtmlRenderer(
                    htmlContent = htmlContent,
                    htmlUrl = htmlUrl,
                    refreshInterval = media.content.refreshInterval,
                    modifier = modifier,
                    returnHomeVersion = returnHomeVersion,
                    isHtmlFullscreen = isHtmlFullscreen,
                    isRakBukuFullscreen = isRakBukuFullscreen,
                    navigationUrl = navigationUrl,

                    onHtmlTouch = {

                        Log.d(
                            "KioskHtmlTouch",
                            "Aktivitas HTML: " +
                                    "mediaId=${media.id}, " +
                                    "fullscreen=$isHtmlFullscreen"
                        )

                        htmlTouchManager.recordTouch(
                            mediaId = media.id
                        )

                        onHtmlTouch()
                    },

                    onHtmlNavigation = { url ->
                        onHtmlNavigation(url)
                    },

                    onRakBukuOpen = {
                        onRakBukuOpen()
                    },

                    onExitHtmlFullscreen = {
                        onExitHtmlFullscreen()
                    }
                )

            } else {

                MediaErrorBox(
                    message = "HTML content tidak tersedia.",
                    modifier = modifier
                )
            }
        }

        "slider" -> {

            KioskSliderRenderer(
                contents = media.content.contents,
                animation = media.content.animation,
                modifier = modifier
            )
        }

        else -> {

            MediaErrorBox(
                message = """
                    Media belum didukung

                    Type:
                    ${media.type}
                """.trimIndent(),
                modifier = modifier
            )
        }
    }
}

@Composable
fun MediaErrorBox(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.DarkGray),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = message,
            color = Color.White
        )
    }
}