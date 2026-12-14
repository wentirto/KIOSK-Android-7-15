//package com.dpr.kiosk.core.feature.content
//
//import android.util.Log
//
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.BoxWithConstraints
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableIntStateOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//
//import com.dpr.kiosk.core.analytics.DisplayMediaStateManager
//import com.dpr.kiosk.core.network.model.DisplayMediaStateItem
//import com.dpr.kiosk.core.network.model.KioskContent
//import com.dpr.kiosk.core.feature.runningtext.KioskRunningTextRenderer
//import com.dpr.kiosk.core.settings.HtmlFullscreenTimeoutPreferences
//import com.dpr.kiosk.feature.content.GridConfigResolver
//
//import kotlinx.coroutines.delay
//
//@Composable
//fun KioskContentRenderer(
//    content: KioskContent,
//    modifier: Modifier = Modifier
//) {
//    val context = LocalContext.current
//
//    /*
//     * ============================================================
//     * DISPLAY MEDIA STATE
//     * ============================================================
//     */
//    val displayMediaStateManager = remember {
//        DisplayMediaStateManager(
//            context.applicationContext
//        )
//    }
//
//    /*
//     * ============================================================
//     * HTML FULLSCREEN STATE
//     * ============================================================
//     */
//
//    var fullscreenSpotId by remember {
//        mutableStateOf<Long?>(null)
//    }
//
//    /*
//     * URL yang menyebabkan HTML masuk fullscreen.
//     *
//     * Contoh:
//     * Spot HTML:
//     *   /artikel
//     *
//     * klik "Baca"
//     *   ↓
//     * navigationUrl = /artikel/123
//     *   ↓
//     * fullscreen
//     *   ↓
//     * load /artikel/123
//     */
//    var navigationUrl by remember {
//        mutableStateOf<String?>(null)
//    }
//
//    /*
//     * Dipakai untuk me-reset timer fullscreen ketika
//     * ada aktivitas HTML.
//     */
//    var htmlActivityVersion by remember {
//        mutableIntStateOf(0)
//    }
//
//    /*
//     * Dipakai KioskHtmlRenderer untuk kembali ke halaman
//     * HTML awal ketika fullscreen ditutup.
//     */
//    var htmlReturnHomeVersion by remember {
//        mutableIntStateOf(0)
//    }
//
//    val timeoutPreferences = remember {
//        HtmlFullscreenTimeoutPreferences(
//            context.applicationContext
//        )
//    }
//
//    /*
//     * ============================================================
//     * DISPLAY MEDIA SNAPSHOT
//     * ============================================================
//     *
//     * Jangan menggunakan DisplayMediaStateItem dari
//     * network.model.
//     *
//     * Class tersebut berada di:
//     * com.dpr.kiosk.core.analytics
//     */
//    val mediaSnapshotKey = remember(content) {
//        content.spots.joinToString("|") { spot ->
//            "${spot.id}:${spot.media.id}"
//        }
//    }
//
//    LaunchedEffect(mediaSnapshotKey) {
//        try {
//            val states = content.spots.map { spot ->
//                DisplayMediaStateItem(
//                    spot_id = spot.id,
//                    media_id = spot.media.id
//                )
//            }
//
//            displayMediaStateManager.syncCurrentSnapshot(
//                states = states
//            )
//        } catch (e: Exception) {
//            Log.e(
//                "KioskContentRenderer",
//                "Gagal sync display media state",
//                e
//            )
//        }
//    }
//
//    /*
//     * ============================================================
//     * HTML FULLSCREEN TIMEOUT
//     * ============================================================
//     *
//     * Timer hanya berjalan ketika ada HTML yang sedang
//     * fullscreen.
//     */
//    LaunchedEffect(
//        fullscreenSpotId,
//        htmlActivityVersion
//    ) {
//        val activeSpotId = fullscreenSpotId
//
//        if (activeSpotId == null) {
//            return@LaunchedEffect
//        }
//
//        val timeoutMillis =
//            timeoutPreferences.getTimeoutMillis()
//
//        Log.d(
//            "KioskHtmlFullscreen",
//            "Fullscreen timeout: ${timeoutMillis}ms, " +
//                    "spot=$activeSpotId"
//        )
//
//        delay(timeoutMillis)
//
//        /*
//         * Pastikan state masih sama ketika timer selesai.
//         */
//        if (fullscreenSpotId == activeSpotId) {
//            Log.d(
//                "KioskHtmlFullscreen",
//                "Timeout → kembali ke Spot. " +
//                        "spot=$activeSpotId"
//            )
//
//            htmlReturnHomeVersion++
//
//            fullscreenSpotId = null
//            navigationUrl = null
//        }
//    }
//
//    /*
//     * ============================================================
//     * GRID CONFIG
//     * ============================================================
//     *
//     * GridConfigResolver.resolve() menghasilkan GridConfig?.
//     *
//     * Gunakan Elvis return supaya Kotlin tidak menganggap
//     * gridConfig masih nullable.
//     */
//    val gridConfig =
//        GridConfigResolver.resolve(content)
//            ?: return
//
//    val columns = gridConfig.columns
//    val rows = gridConfig.rows
//
//    if (columns <= 0 || rows <= 0) {
//        return
//    }
//
//    /*
//     * ============================================================
//     * CONTENT
//     * ============================================================
//     */
//    BoxWithConstraints(
//        modifier = modifier.fillMaxSize()
//    ) {
//        val containerWidth = maxWidth
//        val containerHeight = maxHeight
//
//        /*
//         * ========================================================
//         * FULLSCREEN HTML
//         * ========================================================
//         */
//        if (fullscreenSpotId != null) {
//
//            val fullscreenSpot =
//                content.spots.firstOrNull {
//                    it.id == fullscreenSpotId
//                }
//
//            if (fullscreenSpot != null) {
//
//                KioskSpotRenderer(
//                    spot = fullscreenSpot,
//                    columns = columns,
//                    rows = rows,
//                    containerWidth = containerWidth,
//                    containerHeight = containerHeight,
//
//                    isHtmlFullscreen = true,
//
//                    returnHomeVersion =
//                        htmlReturnHomeVersion,
//
//                    navigationUrl = navigationUrl,
//
//                    onHtmlTouch = {
//                        /*
//                         * Touch TIDAK membuka fullscreen.
//                         *
//                         * Hanya reset timer aktivitas.
//                         */
//                        htmlActivityVersion++
//                    },
//
//                    onHtmlNavigation = { url ->
//
//                        /*
//                         * Seharusnya callback ini tidak diperlukan
//                         * ketika sudah fullscreen, tetapi tetap
//                         * diteruskan agar alurnya konsisten.
//                         */
//                        if (url.isNotBlank()) {
//                            navigationUrl = url
//                        }
//                    },
//
//                    onExitHtmlFullscreen = {
//
//                        Log.d(
//                            "KioskHtmlFullscreen",
//                            "Exit fullscreen → Spot"
//                        )
//
//                        /*
//                         * Minta KioskHtmlRenderer kembali ke
//                         * halaman HTML awal.
//                         */
//                        htmlReturnHomeVersion++
//
//                        fullscreenSpotId = null
//                        navigationUrl = null
//                    }
//                )
//            }
//
//            /*
//             * Jangan render Running Text ketika HTML fullscreen.
//             */
//            return@BoxWithConstraints
//        }
//        /*
//         * ========================================================
//         * NORMAL MODE
//         * ========================================================
//         */
//        Box(
//            modifier = Modifier.fillMaxSize()
//        ) {
//
//            val runningTextData =
//                content.runningText
//
//            val hasRunningText =
//                runningTextData != null
//
//            /*
//             * Running Text menggunakan area tetap 60 px.
//             *
//             * Layout CMS 1080x1920 memang menyisakan
//             * 60 px untuk Running Text:
//             *
//             * 1920 - 60 = 1860 px area Spot.
//             */
//            val runningTextHeight =
//                if (hasRunningText) {
//                    60.dp
//                } else {
//                    0.dp
//                }
//
//            /*
//             * ====================================================
//             * AREA SPOT
//             * ====================================================
//             *
//             * Penting:
//             *
//             * containerHeight tetap menggunakan tinggi
//             * layout asli.
//             *
//             * Jadi koordinat Spot dari CMS tidak berubah.
//             *
//             * Kita hanya melakukan clipping agar Spot tidak
//             * masuk ke area Running Text.
//             */
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .then(
//                        if (hasRunningText) {
//
//                            if (
//                                runningTextData
//                                    ?.position
//                                    ?.trim()
//                                    ?.uppercase() == "TOP"
//                            ) {
//
//                                Modifier
//                                    .height(
//                                        containerHeight -
//                                                runningTextHeight
//                                    )
//                                    .align(
//                                        Alignment.BottomCenter
//                                    )
//
//                            } else {
//
//                                Modifier
//                                    .height(
//                                        containerHeight -
//                                                runningTextHeight
//                                    )
//                                    .align(
//                                        Alignment.TopCenter
//                                    )
//                            }
//
//                        } else {
//
//                            Modifier
//                                .fillMaxSize()
//                        }
//                    )
//            ) {
//
//                content.spots.forEach { spot ->
//
//                    val isHtml =
//                        spot.media.type
//                            .trim()
//                            .lowercase() == "html"
//
//                    KioskSpotRenderer(
//
//                        spot = spot,
//
//                        columns =
//                            columns,
//
//                        rows =
//                            rows,
//
//                        /*
//                         * Tetap gunakan ukuran layout asli.
//                         *
//                         * Jangan menggunakan:
//                         *
//                         * containerHeight - runningTextHeight
//                         *
//                         * karena itu akan mengubah perhitungan
//                         * posisi Spot.
//                         */
//                        containerWidth =
//                            containerWidth,
//
//                        containerHeight =
//                            containerHeight,
//
//                        isHtmlFullscreen =
//                            false,
//
//                        returnHomeVersion =
//                            htmlReturnHomeVersion,
//
//                        navigationUrl =
//                            null,
//
//                        /*
//                         * Touch HTML biasa.
//                         *
//                         * Tidak fullscreen.
//                         */
//                        onHtmlTouch = {
//                            htmlActivityVersion++
//                        },
//
//                        /*
//                         * Hyperlink HTML.
//                         *
//                         * Ini tetap menjadi satu-satunya pemicu
//                         * fullscreen.
//                         */
//                        onHtmlNavigation = { url ->
//
//                            if (url.isBlank()) {
//                                return@KioskSpotRenderer
//                            }
//
//                            Log.d(
//                                "KioskHtmlFullscreen",
//                                "HTML navigation detected"
//                            )
//
//                            Log.d(
//                                "KioskHtmlFullscreen",
//                                "spot=${spot.id}"
//                            )
//
//                            Log.d(
//                                "KioskHtmlFullscreen",
//                                "url=$url"
//                            )
//
//                            navigationUrl =
//                                url
//
//                            fullscreenSpotId =
//                                spot.id
//
//                            htmlActivityVersion++
//                        },
//
//                        onExitHtmlFullscreen = {
//
//                            htmlReturnHomeVersion++
//
//                            fullscreenSpotId =
//                                null
//
//                            navigationUrl =
//                                null
//                        }
//                    )
//                }
//            }
//
//            /*
//             * ====================================================
//             * RUNNING TEXT
//             * ====================================================
//             *
//             * Running Text sekarang mempunyai area sendiri.
//             *
//             * Tidak lagi menimpa Spot 5/6/7.
//             */
//            runningTextData?.let { runningText ->
//
//                val position =
//                    runningText.position
//                        .trim()
//                        .uppercase()
//
//                Box(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .height(
//                            runningTextHeight
//                        )
//                        .align(
//                            if (position == "TOP") {
//                                Alignment.TopCenter
//                            } else {
//                                Alignment.BottomCenter
//                            }
//                        )
//                ) {
//
//                    KioskRunningTextRenderer(
//                        runningText =
//                            runningText,
//
//                        modifier =
//                            Modifier.fillMaxSize()
//                    )
//                }
//            }
//        }
//    }
//}