package com.dpr.kiosk.core.feature.content

import android.util.Log

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex

import com.dpr.kiosk.core.network.model.KioskSpot
import com.dpr.kiosk.feature.content.media.KioskMediaRenderer

@Composable
fun KioskSpotRenderer(
    spot: KioskSpot,
    columns: Int,
    rows: Int,
    containerWidth: Dp,
    containerHeight: Dp,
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

    if (columns <= 0 || rows <= 0) {
        return
    }

    val coordinateSystem =
        KioskCoordinateSystem(
            containerWidth = containerWidth,
            containerHeight = containerHeight,
            designWidth = KioskCoordinateSystem.DESIGN_WIDTH,
            designHeight = KioskCoordinateSystem.DESIGN_HEIGHT
        )

    val position = spot.position

    val spotX =
        coordinateSystem.gridX(
            value = position.x,
            columns = columns
        )

    val spotY =
        coordinateSystem.gridY(
            value = position.y,
            rows = rows
        )

    val spotWidth =
        coordinateSystem.gridWidth(
            value = position.w,
            columns = columns
        )

    val spotHeight =
        coordinateSystem.gridHeight(
            value = position.h,
            rows = rows
        )

    val isHtml =
        spot.media.type
            .trim()
            .lowercase() == "html"

    Log.d(
        "KioskCoordinateSystem",
        "Spot ${spot.id}: " +
                "designGrid=" +
                "${position.x},${position.y} " +
                "${position.w}x${position.h} | " +
                "device=" +
                "${spotX} x ${spotY} " +
                "${spotWidth} x ${spotHeight} | " +
                "scale=${coordinateSystem.scale}"
    )

    Log.d(
        "KioskSpotRenderer",
        "Spot ${spot.id}: " +
                "type=${spot.media.type}, " +
                "fullscreen=$isHtmlFullscreen, " +
                "rakBuku=$isRakBukuFullscreen, " +
                "x=$spotX, " +
                "y=$spotY, " +
                "width=$spotWidth, " +
                "height=$spotHeight, " +
                "mediaId=${spot.media.id}, " +
                "navigationRequestVersion=$navigationRequestVersion"
    )

    Box(
        modifier =
            Modifier
                .zIndex(
                    if (isHtml && isHtmlFullscreen) {
                        100f
                    } else {
                        0f
                    }
                )
                .then(
                    if (isHtml && isHtmlFullscreen) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .offset(
                                x = spotX,
                                y = spotY
                            )
                            .size(
                                width = spotWidth,
                                height = spotHeight
                            )
                    }
                )
    ) {

        KioskMediaRenderer(
            media = spot.media,
            modifier = Modifier.fillMaxSize(),
            isHtmlFullscreen = isHtmlFullscreen,
            isRakBukuFullscreen = isRakBukuFullscreen,
            returnHomeVersion = returnHomeVersion,
            navigationUrl = navigationUrl,
            navigationRequestVersion = navigationRequestVersion,
            onHtmlTouch = onHtmlTouch,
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
    }
}
