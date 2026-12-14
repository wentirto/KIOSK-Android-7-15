package com.dpr.kiosk.core.feature.content

import android.util.Log

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

import com.dpr.kiosk.core.analytics.DisplayMediaStateManager
import com.dpr.kiosk.core.feature.runningtext.KioskRunningTextRenderer
import com.dpr.kiosk.core.network.model.DisplayMediaStateItem
import com.dpr.kiosk.core.network.model.KioskContent
import com.dpr.kiosk.core.network.model.KioskLayoutChild
import com.dpr.kiosk.core.settings.HtmlFullscreenTimeoutPreferences
import com.dpr.kiosk.feature.content.GridConfigResolver

import kotlinx.coroutines.delay

@Composable
fun KioskContentRenderer(
    content: KioskContent,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    val displayMediaStateManager = remember {
        DisplayMediaStateManager(
            context.applicationContext
        )
    }

    var isRakBukuFullscreen by remember {
        mutableStateOf(false)
    }

    var fullscreenSpotId by remember {
        mutableStateOf<Long?>(null)
    }

    var navigationUrl by remember {
        mutableStateOf<String?>(null)
    }

    var htmlActivityVersion by remember {
        mutableIntStateOf(0)
    }

    var htmlReturnHomeVersion by remember {
        mutableIntStateOf(0)
    }

    val timeoutPreferences = remember {
        HtmlFullscreenTimeoutPreferences(
            context.applicationContext
        )
    }

    val mediaSnapshotKey = remember(content) {
        content.spots.joinToString("|") { spot ->
            "${spot.id}:${spot.media.id}"
        }
    }

    LaunchedEffect(mediaSnapshotKey) {

        try {

            val states =
                content.spots.map { spot ->

                    DisplayMediaStateItem(
                        spot_id = spot.id,
                        media_id = spot.media.id
                    )
                }

            displayMediaStateManager.syncCurrentSnapshot(
                states = states
            )

        } catch (e: Exception) {

            Log.e(
                "KioskContentRenderer",
                "Gagal sync display media state",
                e
            )
        }
    }

    LaunchedEffect(
        fullscreenSpotId,
        htmlActivityVersion
    ) {

        val activeSpotId =
            fullscreenSpotId

        if (activeSpotId == null) {
            return@LaunchedEffect
        }

        val timeoutMillis =
            timeoutPreferences.getTimeoutMillis()

        Log.d(
            "KioskHtmlFullscreen",
            "Fullscreen inactivity timeout: " +
                    "${timeoutMillis}ms, " +
                    "spot=$activeSpotId, " +
                    "activity=$htmlActivityVersion"
        )

        delay(timeoutMillis)

        if (fullscreenSpotId == activeSpotId) {

            Log.d(
                "KioskHtmlFullscreen",
                "Inactivity timeout → kembali ke Spot. " +
                        "spot=$activeSpotId"
            )

            htmlReturnHomeVersion++
            fullscreenSpotId = null
            navigationUrl = null
        }
    }

    val gridConfig =
        GridConfigResolver.resolve(content)
            ?: return

    val columns =
        gridConfig.columns

    val rows =
        gridConfig.rows

    if (columns <= 0 || rows <= 0) {
        return
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize()
    ) {

        val containerWidth =
            maxWidth

        val containerHeight =
            maxHeight

        val coordinateSystem =
            KioskCoordinateSystem(
                containerWidth = containerWidth,
                containerHeight = containerHeight,

                designWidth =
                    KioskCoordinateSystem.DESIGN_WIDTH,

                designHeight =
                    KioskCoordinateSystem.DESIGN_HEIGHT
            )

        if (fullscreenSpotId != null) {

            val fullscreenSpot =
                content.spots.firstOrNull {
                    it.id == fullscreenSpotId
                }

            if (fullscreenSpot != null) {

                KioskSpotRenderer(

                    spot = fullscreenSpot,
                    columns = columns,
                    rows = rows,
                    containerWidth = containerWidth,
                    containerHeight = containerHeight,
                    isHtmlFullscreen = true,
                    returnHomeVersion = htmlReturnHomeVersion,
                    navigationUrl = navigationUrl,
                    isRakBukuFullscreen = isRakBukuFullscreen,
                    onRakBukuOpen = {
                        isRakBukuFullscreen = true

                        Log.d(
                            "KioskContentRenderer",
                            "Rak Buku fullscreen state = true"
                        )
                    },

                    onHtmlTouch = {
                        htmlActivityVersion++
                    },

                    onHtmlNavigation = { url ->

                        if (url.isNotBlank()) {

                            navigationUrl =
                                url
                        }
                    },

                    onExitHtmlFullscreen = {
                        htmlReturnHomeVersion++
                        fullscreenSpotId = null
                        navigationUrl = null
                        isRakBukuFullscreen = false
                    }
                )
            }

            return@BoxWithConstraints
        }

        Box(
            modifier =
                Modifier.fillMaxSize()
        ) {

            val runningTextData =
                content.runningText

            Box(
                modifier =
                    Modifier.fillMaxSize()
            ) {

                content.spots.forEach { spot ->

                    KioskSpotRenderer(

                        spot = spot,
                        columns = columns,
                        rows = rows,
                        containerWidth = containerWidth,
                        containerHeight = containerHeight,
                        isHtmlFullscreen = false,
                        returnHomeVersion = htmlReturnHomeVersion,
                        navigationUrl = null,
                        isRakBukuFullscreen = isRakBukuFullscreen,
                        onRakBukuOpen = {
                            isRakBukuFullscreen = true
                            Log.d(
                                "KioskContentRenderer",
                                "Rak Buku fullscreen state = true"
                            )
                        },
                        onHtmlTouch = {
                            htmlActivityVersion++
                        },
                        onHtmlNavigation = { url ->

                            if (url.isBlank()) {
                                return@KioskSpotRenderer
                            }

                            Log.d(
                                "KioskHtmlFullscreen",
                                "HTML navigation detected"
                            )

                            Log.d(
                                "KioskHtmlFullscreen",
                                "spot=${spot.id}"
                            )

                            Log.d(
                                "KioskHtmlFullscreen",
                                "url=$url"
                            )

                            navigationUrl = url
                            fullscreenSpotId = spot.id
                            htmlActivityVersion++
                        },

                        onExitHtmlFullscreen = {

                            htmlReturnHomeVersion++
                            fullscreenSpotId = null
                            navigationUrl = null
                            isRakBukuFullscreen = false
                        }
                    )
                }

                runningTextData?.let { runningText ->

                    val runningTextPosition =
                        runningText.position
                            .trim()
                            .uppercase()

                    val emptyLayoutChildren =
                        content.layout.children
                            .filter { child: KioskLayoutChild ->

                                content.spots.none { spot ->

                                    spot.position.x == child.x &&
                                            spot.position.y == child.y &&
                                            spot.position.w == child.w &&
                                            spot.position.h == child.h
                                }
                            }

                    val emptyLayoutChild =
                        emptyLayoutChildren
                            .filter { child ->

                                child.w == columns
                            }
                            .let { candidates ->

                                when {

                                    candidates.isEmpty() -> {
                                        null
                                    }

                                    runningTextPosition == "TOP" -> {
                                        candidates.minByOrNull {
                                            it.y
                                        }
                                    }

                                    else -> {
                                        candidates.maxByOrNull {
                                            it.y
                                        }
                                    }
                                }
                            }

                    if (emptyLayoutChild != null) {

                        val runningTextX =
                            coordinateSystem.gridX(
                                value = emptyLayoutChild.x,
                                columns = columns
                            )

                        val runningTextY =
                            coordinateSystem.gridY(
                                value = emptyLayoutChild.y,
                                rows = rows
                            )

                        val runningTextWidth =
                            coordinateSystem.gridWidth(
                                value = emptyLayoutChild.w,
                                columns = columns
                            )

                        val runningTextHeight =
                            coordinateSystem.gridHeight(
                                value = emptyLayoutChild.h,
                                rows = rows
                            )

                        Log.d(
                            "KioskCoordinateSystem",
                            "RunningText: " +
                                    "design=" +
                                    "${emptyLayoutChild.x}," +
                                    "${emptyLayoutChild.y} " +
                                    "${emptyLayoutChild.w}x" +
                                    "${emptyLayoutChild.h} | " +
                                    "device=" +
                                    "${runningTextX} x " +
                                    "${runningTextY} " +
                                    "${runningTextWidth} x " +
                                    "${runningTextHeight} | " +
                                    "scale=${coordinateSystem.scale}"
                        )

                        Box(
                            modifier =
                                Modifier
                                    .offset(
                                        x = runningTextX,
                                        y = runningTextY
                                    )
                                    .width(
                                        runningTextWidth
                                    )
                                    .height(
                                        runningTextHeight
                                    )
                        ) {

                            KioskRunningTextRenderer(
                                runningText =
                                    runningText,

                                modifier =
                                    Modifier.fillMaxSize()
                            )
                        }

                    } else {

                        Log.w(
                            "KioskContentRenderer",
                            "Running Text tersedia tetapi " +
                                    "tidak ditemukan EMPTY FULL-WIDTH SPOT " +
                                    "pada layout.children"
                        )
                    }
                }
            }
        }
    }
}