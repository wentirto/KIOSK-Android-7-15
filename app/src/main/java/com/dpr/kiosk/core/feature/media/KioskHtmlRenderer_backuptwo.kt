//package com.dpr.kiosk.core.feature.media
//
//import android.annotation.SuppressLint
//import android.content.Context
//import android.graphics.Color
//import android.graphics.Typeface
//import android.graphics.drawable.GradientDrawable
//import android.os.Build
//import android.os.SystemClock
//import android.util.Log
//import android.view.Gravity
//import android.view.MotionEvent
//import android.view.View
//import android.view.ViewGroup
//import android.webkit.CookieManager
//import android.webkit.ConsoleMessage
//import android.webkit.WebChromeClient
//import android.webkit.WebResourceError
//import android.webkit.WebResourceRequest
//import android.webkit.WebSettings
//import android.webkit.WebView
//import android.webkit.WebViewClient
//import android.widget.FrameLayout
//import android.widget.TextView
//
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.DisposableEffect
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.remember
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.viewinterop.AndroidView
//
//import com.dpr.kiosk.R
//
//import kotlinx.coroutines.delay
//
//
///* ================================================================
// * WEBVIEW HOLDER
// * ================================================================ */
//
//private class WebViewHolder {
//
//    var webView: WebView? = null
//
//    var isFullscreen: Boolean = false
//
//    var navigationUrl: String? = null
//}
//
//
///* ================================================================
// * HTML RENDERER
// * ================================================================ */
//
//@SuppressLint("SetJavaScriptEnabled")
//@Composable
//fun KioskHtmlRenderer(
//    htmlContent: String?,
//    htmlUrl: String?,
//    refreshInterval: Int? = null,
//    modifier: Modifier = Modifier,
//
//    /*
//     * false = HTML berada di Spot
//     * true  = HTML fullscreen
//     */
//    isHtmlFullscreen: Boolean = false,
//
//    /*
//     * Naik ketika HTML harus kembali
//     * ke halaman awal / Spot.
//     */
//    returnHomeVersion: Int = 0,
//
//    /*
//     * URL yang sedang dibuka fullscreen.
//     */
//    navigationUrl: String? = null,
//
//    /*
//     * Dipanggil ketika user tap HTML
//     * pada mode Spot.
//     */
//    onHtmlTouch: () -> Unit = {},
//
//    /*
//     * Dipanggil ketika ada navigasi
//     * halaman utama.
//     */
//    onHtmlNavigation: (String) -> Unit = {},
//
//    /*
//     * Keluar dari fullscreen.
//     */
//    onExitHtmlFullscreen: () -> Unit = {}
//) {
//
//    /* ============================================================
//     * INITIAL HOME URL
//     * ============================================================ */
//
//    val initialHomeUrl =
//        remember(htmlUrl) {
//
//            htmlUrl
//                ?.trim()
//                ?.takeIf {
//                    it.isNotEmpty()
//                }
//        }
//
//
//    /* ============================================================
//     * WEBVIEW HOLDER
//     * ============================================================ */
//
//    val webViewHolder =
//        remember {
//            WebViewHolder()
//        }
//
//
//    /*
//     * Simpan state terbaru.
//     */
//    webViewHolder.isFullscreen =
//        isHtmlFullscreen
//
//    webViewHolder.navigationUrl =
//        navigationUrl
//
//
//    /* ============================================================
//     * AUTO REFRESH
//     * ============================================================ */
//
//    LaunchedEffect(
//        refreshInterval,
//        isHtmlFullscreen
//    ) {
//
//        val interval =
//            refreshInterval ?: 0
//
//        if (interval <= 0) {
//            return@LaunchedEffect
//        }
//
//        while (true) {
//
//            delay(
//                interval * 1000L
//            )
//
//            /*
//             * Jangan reload ketika sedang fullscreen.
//             *
//             * Karena fullscreen bisa sedang berada
//             * di halaman hyperlink.
//             */
//            if (isHtmlFullscreen) {
//                continue
//            }
//
//            val webView =
//                webViewHolder.webView
//                    ?: continue
//
//            webView.post {
//
//                try {
//
//                    Log.d(
//                        TAG,
//                        "Refreshing HTML Spot"
//                    )
//
//                    webView.reload()
//
//                } catch (e: Exception) {
//
//                    Log.e(
//                        TAG,
//                        "HTML refresh failed",
//                        e
//                    )
//                }
//            }
//        }
//    }
//
//
//    /* ============================================================
//     * RETURN TO HOME / SPOT
//     * ============================================================ */
//
//    LaunchedEffect(
//        returnHomeVersion
//    ) {
//
//        if (returnHomeVersion <= 0) {
//            return@LaunchedEffect
//        }
//
//        val webView =
//            webViewHolder.webView
//                ?: return@LaunchedEffect
//
//        Log.d(
//            TAG,
//            "Returning HTML to Spot"
//        )
//
//        /*
//         * Reset fullscreen state.
//         */
//        webViewHolder.isFullscreen =
//            false
//
//        webViewHolder.navigationUrl =
//            null
//
//        configureWebView(
//            webView = webView,
//            fullscreen = false
//        )
//
//        webView.post {
//
//            try {
//
//                /*
//                 * Jika HTML berasal dari URL.
//                 */
//                if (
//                    !initialHomeUrl.isNullOrBlank()
//                ) {
//
//                    Log.d(
//                        TAG,
//                        "Loading home URL: $initialHomeUrl"
//                    )
//
//                    webView.loadUrl(
//                        initialHomeUrl
//                    )
//
//                }
//
//                /*
//                 * Jika HTML berasal dari database/content.
//                 */
//                else if (
//                    !htmlContent.isNullOrBlank()
//                ) {
//
//                    Log.d(
//                        TAG,
//                        "Loading inline HTML home"
//                    )
//
//                    webView.loadDataWithBaseURL(
//                        null,
//                        makeInlineHtmlResponsive(
//                            htmlContent
//                        ),
//                        "text/html",
//                        "UTF-8",
//                        null
//                    )
//                }
//
//            } catch (e: Exception) {
//
//                Log.e(
//                    TAG,
//                    "Failed returning HTML to Spot",
//                    e
//                )
//            }
//        }
//    }
//
//
//    /* ============================================================
//     * NAVIGATION URL
//     * ============================================================ */
//
//    LaunchedEffect(
//        navigationUrl
//    ) {
//
//        if (
//            navigationUrl.isNullOrBlank()
//        ) {
//            return@LaunchedEffect
//        }
//
//        val webView =
//            webViewHolder.webView
//                ?: return@LaunchedEffect
//
//        /*
//         * Masuk fullscreen.
//         */
//        webViewHolder.isFullscreen =
//            true
//
//        webViewHolder.navigationUrl =
//            navigationUrl
//
//        configureWebView(
//            webView = webView,
//            fullscreen = true
//        )
//
//        webView.post {
//
//            try {
//
//                Log.d(
//                    TAG,
//                    "Loading fullscreen navigation URL: $navigationUrl"
//                )
//
//                /*
//                 * PENTING:
//                 *
//                 * URL asli dibuka langsung.
//                 *
//                 * Jangan membungkusnya dengan HTML baru.
//                 * Jangan inject CSS global sebelum halaman
//                 * selesai loading.
//                 */
//                webView.loadUrl(
//                    navigationUrl
//                )
//
//            } catch (e: Exception) {
//
//                Log.e(
//                    TAG,
//                    "Failed loading fullscreen URL",
//                    e
//                )
//            }
//        }
//    }
//
//
//    /* ============================================================
//     * ANDROID VIEW
//     * ============================================================ */
//
//    AndroidView(
//
//        modifier = modifier,
//
//        factory = { context ->
//
//            /* ====================================================
//             * ROOT
//             * ==================================================== */
//
//            val root =
//                android.view.LayoutInflater
//                    .from(context)
//                    .inflate(
//                        R.layout.view_kiosk_html_fullscreen,
//                        null,
//                        false
//                    ) as FrameLayout
//
//
//            /* ====================================================
//             * WEBVIEW
//             * ==================================================== */
//
//            val webView =
//                root.findViewById<WebView>(
//                    R.id.htmlFullscreenWebView
//                )
//
//
//            /* ====================================================
//             * BACK BUTTON
//             * ==================================================== */
//
//            val backButton =
//                root.findViewById<TextView>(
//                    R.id.htmlFullscreenBackButton
//                )
//
//
//            /* ====================================================
//             * HOLDER
//             * ==================================================== */
//
//            webViewHolder.webView =
//                webView
//
//            webViewHolder.isFullscreen =
//                isHtmlFullscreen
//
//            webViewHolder.navigationUrl =
//                navigationUrl
//
//
//            /* ====================================================
//             * BACK BUTTON
//             * ==================================================== */
//
//            configureBackButton(
//                context = context,
//                button = backButton,
//                onClick = {
//                    onExitHtmlFullscreen()
//                }
//            )
//
//
//            /* ====================================================
//             * WEBVIEW CONFIG
//             * ==================================================== */
//
//            configureWebView(
//                webView = webView,
//                fullscreen = isHtmlFullscreen
//            )
//
//
//            /* ====================================================
//             * WEB CHROME CLIENT
//             * ==================================================== */
//
//            webView.webChromeClient =
//                object : WebChromeClient() {
//
//                    override fun onConsoleMessage(
//                        consoleMessage: ConsoleMessage
//                    ): Boolean {
//
//                        Log.d(
//                            TAG,
//                            "JS: ${consoleMessage.message()} " +
//                                    "| line=${consoleMessage.lineNumber()} " +
//                                    "| source=${consoleMessage.sourceId()}"
//                        )
//
//                        return true
//                    }
//                }
//
//
//            /* ====================================================
//             * WEBVIEW CLIENT
//             * ==================================================== */
//
//            webView.webViewClient =
//                object : WebViewClient() {
//
//
//                    /* ============================================
//                     * URL LOADING — ANDROID 7+
//                     * ============================================ */
//
//                    override fun shouldOverrideUrlLoading(
//                        view: WebView?,
//                        request: WebResourceRequest?
//                    ): Boolean {
//
//                        if (
//                            view == null ||
//                            request == null
//                        ) {
//                            return false
//                        }
//
//                        /*
//                         * Jangan intercept iframe,
//                         * image, CSS, JS, font, dll.
//                         *
//                         * Hanya main frame.
//                         */
//                        if (
//                            !request.isForMainFrame
//                        ) {
//                            return false
//                        }
//
//                        val url =
//                            request.url
//                                ?.toString()
//                                ?.trim()
//                                ?: return false
//
//                        if (url.isBlank()) {
//                            return false
//                        }
//
//                        return handleMainFrameNavigation(
//                            view = view,
//                            url = url,
//                            onHtmlNavigation =
//                                onHtmlNavigation
//                        )
//                    }
//
//
//                    /* ============================================
//                     * URL LOADING — ANDROID 7 / LEGACY
//                     * ============================================ */
//
//                    @Suppress("DEPRECATION")
//                    override fun shouldOverrideUrlLoading(
//                        view: WebView?,
//                        url: String?
//                    ): Boolean {
//
//                        if (
//                            view == null ||
//                            url.isNullOrBlank()
//                        ) {
//                            return false
//                        }
//
//                        return handleMainFrameNavigation(
//                            view = view,
//                            url = url.trim(),
//                            onHtmlNavigation =
//                                onHtmlNavigation
//                        )
//                    }
//
//
//                    /* ============================================
//                     * PAGE STARTED
//                     * ============================================ */
//
//                    override fun onPageStarted(
//                        view: WebView?,
//                        url: String?,
//                        favicon: android.graphics.Bitmap?
//                    ) {
//
//                        super.onPageStarted(
//                            view,
//                            url,
//                            favicon
//                        )
//
//                        if (view != null) {
//
//                            configureWebView(
//                                webView = view,
//                                fullscreen =
//                                    webViewHolder
//                                        .isFullscreen
//                            )
//                        }
//
//                        Log.d(
//                            TAG,
//                            "Page started: $url"
//                        )
//                    }
//
//
//                    /* ============================================
//                     * PAGE FINISHED
//                     * ============================================ */
//
//                    override fun onPageFinished(
//                        view: WebView?,
//                        url: String?
//                    ) {
//
//                        super.onPageFinished(
//                            view,
//                            url
//                        )
//
//                        if (view == null) {
//                            return
//                        }
//
//                        /*
//                         * Pastikan konfigurasi tetap aktif.
//                         */
//                        configureWebView(
//                            webView = view,
//                            fullscreen =
//                                webViewHolder
//                                    .isFullscreen
//                        )
//
//
//                        /*
//                         * Hanya inject compatibility ringan.
//                         *
//                         * Tidak mengubah CSS layout website.
//                         */
//                        injectViewportCompatibility(
//                            webView = view
//                        )
//
//
//                        /*
//                         * Force reflow ringan.
//                         */
//                        view.post {
//
//                            try {
//
//                                view.requestLayout()
//
//                                view.invalidate()
//
//                                /*
//                                 * Kembalikan scroll ke atas
//                                 * hanya ketika halaman pertama
//                                 * selesai dibuka.
//                                 */
//                                if (
//                                    webViewHolder
//                                        .isFullscreen
//                                ) {
//
//                                    view.scrollTo(
//                                        0,
//                                        0
//                                    )
//                                }
//
//                                view.evaluateJavascript(
//                                    """
//                                    (function() {
//                                        try {
//                                            window.dispatchEvent(
//                                                new Event('resize')
//                                            );
//
//                                            if (
//                                                typeof window.dispatchEvent === 'function'
//                                            ) {
//                                                window.dispatchEvent(
//                                                    new Event('orientationchange')
//                                                );
//                                            }
//
//                                            void document.documentElement.offsetHeight;
//
//                                        } catch (e) {
//                                            console.log(
//                                                'DPR KIOSK reflow:',
//                                                e
//                                            );
//                                        }
//                                    })();
//                                    """.trimIndent(),
//                                    null
//                                )
//
//                            } catch (e: Exception) {
//
//                                Log.e(
//                                    TAG,
//                                    "WebView relayout failed",
//                                    e
//                                )
//                            }
//                        }
//
//                        Log.d(
//                            TAG,
//                            "Page finished: $url"
//                        )
//                    }
//
//
//                    /* ============================================
//                     * RESOURCE ERROR
//                     * ============================================ */
//
//                    override fun onReceivedError(
//                        view: WebView?,
//                        request: WebResourceRequest?,
//                        error: WebResourceError?
//                    ) {
//
//                        super.onReceivedError(
//                            view,
//                            request,
//                            error
//                        )
//
//                        if (
//                            request != null &&
//                            request.isForMainFrame
//                        ) {
//
//                            Log.e(
//                                TAG,
//                                "MAIN FRAME ERROR: " +
//                                        "${request.url} | " +
//                                        "code=${error?.errorCode} | " +
//                                        "description=${error?.description}"
//                            )
//                        } else if (
//                            request != null
//                        ) {
//
//                            /*
//                             * Sangat penting untuk debugging
//                             * CSS / JS / font / image.
//                             */
//                            Log.w(
//                                TAG,
//                                "RESOURCE ERROR: " +
//                                        "${request.url} | " +
//                                        "code=${error?.errorCode} | " +
//                                        "description=${error?.description}"
//                            )
//                        }
//                    }
//
//
//                    /* ============================================
//                     * HTTP ERROR
//                     * ============================================ */
//
//                    override fun onReceivedHttpError(
//                        view: WebView?,
//                        request: WebResourceRequest?,
//                        errorResponse:
//                        android.webkit.WebResourceResponse?
//                    ) {
//
//                        super.onReceivedHttpError(
//                            view,
//                            request,
//                            errorResponse
//                        )
//
//                        if (request == null) {
//                            return
//                        }
//
//                        val statusCode =
//                            errorResponse?.statusCode ?: -1
//
//                        /*
//                         * Hanya log error.
//                         *
//                         * Jangan memblokir resource.
//                         */
//                        if (
//                            statusCode >= 400
//                        ) {
//
//                            Log.w(
//                                TAG,
//                                "HTTP RESOURCE ERROR: " +
//                                        "${request.url} | " +
//                                        "status=$statusCode"
//                            )
//                        }
//                    }
//
//
//                    /* ============================================
//                     * SSL ERROR
//                     * ============================================ */
//
//                    @Suppress("DEPRECATION")
//                    override fun onReceivedSslError(
//                        view: WebView?,
//                        handler:
//                        android.webkit.SslErrorHandler?,
//                        error:
//                        android.net.http.SslError?
//                    ) {
//
//                        /*
//                         * JANGAN menggunakan handler.proceed().
//                         *
//                         * Sertifikat SSL tetap harus valid.
//                         */
//                        Log.e(
//                            TAG,
//                            "SSL ERROR: " +
//                                    "${error?.url} | " +
//                                    "primaryError=${error?.primaryError}"
//                        )
//
//                        handler?.cancel()
//                    }
//                }
//
//
//            /* ====================================================
//             * TOUCH HANDLER
//             * ==================================================== */
//
//            var touchDownX = 0f
//            var touchDownY = 0f
//            var touchDownTime = 0L
//            var touchMoved = false
//
//            webView.setOnTouchListener { _, event ->
//
//                when (event.actionMasked) {
//
//                    MotionEvent.ACTION_DOWN -> {
//
//                        touchDownX =
//                            event.x
//
//                        touchDownY =
//                            event.y
//
//                        touchDownTime =
//                            SystemClock.uptimeMillis()
//
//                        touchMoved =
//                            false
//                    }
//
//
//                    MotionEvent.ACTION_MOVE -> {
//
//                        val dx =
//                            kotlin.math.abs(
//                                event.x -
//                                        touchDownX
//                            )
//
//                        val dy =
//                            kotlin.math.abs(
//                                event.y -
//                                        touchDownY
//                            )
//
//                        if (
//                            dx > 25f ||
//                            dy > 25f
//                        ) {
//
//                            touchMoved =
//                                true
//                        }
//                    }
//
//
//                    MotionEvent.ACTION_UP -> {
//
//                        val duration =
//                            SystemClock.uptimeMillis() -
//                                    touchDownTime
//
//                        /*
//                         * HANYA Spot yang menggunakan
//                         * onHtmlTouch().
//                         *
//                         * Ketika fullscreen:
//                         *
//                         * - jangan panggil onHtmlTouch()
//                         * - jangan mengganggu hyperlink
//                         * - WebView bekerja normal
//                         */
//                        if (
//                            !webViewHolder
//                                .isFullscreen &&
//                            !touchMoved &&
//                            duration <= 700L
//                        ) {
//
//                            onHtmlTouch()
//                        }
//                    }
//                }
//
//                /*
//                 * false:
//                 *
//                 * WebView tetap menerima gesture.
//                 */
//                false
//            }
//
//
//            /* ====================================================
//             * INITIAL LOAD
//             * ==================================================== */
//
//            when {
//
//                /*
//                 * -----------------------------------------------
//                 * FULLSCREEN URL
//                 * -----------------------------------------------
//                 */
//
//                isHtmlFullscreen &&
//                        !navigationUrl.isNullOrBlank() -> {
//
//                    webViewHolder.isFullscreen =
//                        true
//
//                    webViewHolder.navigationUrl =
//                        navigationUrl
//
//                    configureWebView(
//                        webView = webView,
//                        fullscreen = true
//                    )
//
//                    Log.d(
//                        TAG,
//                        "Initial fullscreen URL: $navigationUrl"
//                    )
//
//                    webView.loadUrl(
//                        navigationUrl
//                    )
//                }
//
//
//                /*
//                 * -----------------------------------------------
//                 * HTML URL
//                 * -----------------------------------------------
//                 */
//
//                !htmlUrl.isNullOrBlank() -> {
//
//                    webViewHolder.isFullscreen =
//                        false
//
//                    webViewHolder.navigationUrl =
//                        null
//
//                    configureWebView(
//                        webView = webView,
//                        fullscreen = false
//                    )
//
//                    Log.d(
//                        TAG,
//                        "Initial HTML URL: $htmlUrl"
//                    )
//
//                    webView.loadUrl(
//                        htmlUrl
//                    )
//                }
//
//
//                /*
//                 * -----------------------------------------------
//                 * INLINE HTML
//                 * -----------------------------------------------
//                 */
//
//                !htmlContent.isNullOrBlank() -> {
//
//                    webViewHolder.isFullscreen =
//                        false
//
//                    webViewHolder.navigationUrl =
//                        null
//
//                    configureWebView(
//                        webView = webView,
//                        fullscreen = false
//                    )
//
//                    Log.d(
//                        TAG,
//                        "Initial inline HTML"
//                    )
//
//                    webView.loadDataWithBaseURL(
//                        null,
//                        makeInlineHtmlResponsive(
//                            htmlContent
//                        ),
//                        "text/html",
//                        "UTF-8",
//                        null
//                    )
//                }
//
//
//                /*
//                 * -----------------------------------------------
//                 * EMPTY
//                 * -----------------------------------------------
//                 */
//
//                else -> {
//
//                    Log.w(
//                        TAG,
//                        "HTML source is empty"
//                    )
//                }
//            }
//
//
//            /* ====================================================
//             * ROOT PARAMS
//             * ==================================================== */
//
//            root.layoutParams =
//                ViewGroup.LayoutParams(
//                    ViewGroup.LayoutParams.MATCH_PARENT,
//                    ViewGroup.LayoutParams.MATCH_PARENT
//                )
//
//
//            /* ====================================================
//             * BACK BUTTON VISIBILITY
//             * ==================================================== */
//
//            backButton.visibility =
//                if (isHtmlFullscreen) {
//                    View.VISIBLE
//                } else {
//                    View.GONE
//                }
//
//
//            root
//        },
//
//
//        /* ========================================================
//         * UPDATE
//         * ======================================================== */
//
//        update = { root ->
//
//            val webView =
//                webViewHolder.webView
//
//            if (webView != null) {
//
//                webViewHolder.isFullscreen =
//                    isHtmlFullscreen
//
//                webViewHolder.navigationUrl =
//                    navigationUrl
//
//                configureWebView(
//                    webView = webView,
//                    fullscreen = isHtmlFullscreen
//                )
//            }
//
//
//            val backButton =
//                root.findViewById<TextView>(
//                    R.id.htmlFullscreenBackButton
//                )
//
//            backButton.visibility =
//                if (isHtmlFullscreen) {
//                    View.VISIBLE
//                } else {
//                    View.GONE
//                }
//        }
//    )
//
//
//    /* ============================================================
//     * DISPOSE
//     * ============================================================ */
//
//    DisposableEffect(Unit) {
//
//        onDispose {
//
//            webViewHolder.webView?.let { webView ->
//
//                try {
//
//                    webView.stopLoading()
//
//                    webView.onPause()
//
//                    webView.loadUrl(
//                        "about:blank"
//                    )
//
//                    webView.clearHistory()
//
//                    webView.removeAllViews()
//
//                    webView.destroy()
//
//                } catch (e: Exception) {
//
//                    Log.e(
//                        TAG,
//                        "Error destroying WebView",
//                        e
//                    )
//                }
//            }
//
//            webViewHolder.webView =
//                null
//        }
//    }
//}
//
//
///* ================================================================
// * WEBVIEW CONFIGURATION
// * ================================================================ */
//
//@Suppress("DEPRECATION")
//private fun configureWebView(
//    webView: WebView,
//    fullscreen: Boolean
//) {
//
//    val settings =
//        webView.settings
//
//
//    /* ============================================================
//     * JAVASCRIPT
//     * ============================================================ */
//
//    settings.javaScriptEnabled =
//        true
//
//    settings.javaScriptCanOpenWindowsAutomatically =
//        true
//
//
//    /* ============================================================
//     * DOM / STORAGE
//     * ============================================================ */
//
//    settings.domStorageEnabled =
//        true
//
//    settings.databaseEnabled =
//        true
//
//
//    /* ============================================================
//     * CACHE
//     * ============================================================ */
//
//    settings.cacheMode =
//        WebSettings.LOAD_DEFAULT
//
//
//    /* ============================================================
//     * VIEWPORT
//     * ============================================================ */
//
//    settings.useWideViewPort =
//        true
//
//    /*
//     * Jangan memaksa overview pada website.
//     *
//     * Website E-Media harus menentukan sendiri
//     * ukuran responsive-nya berdasarkan viewport.
//     */
//    settings.loadWithOverviewMode =
//        false
//
//
//    /* ============================================================
//     * ZOOM
//     * ============================================================ */
//
//    settings.setSupportZoom(
//        false
//    )
//
//    settings.builtInZoomControls =
//        false
//
//    settings.displayZoomControls =
//        false
//
//
//    /* ============================================================
//     * TEXT SIZE
//     * ============================================================ */
//
//    settings.textZoom =
//        100
//
//
//    /* ============================================================
//     * LAYOUT ALGORITHM
//     * ============================================================ */
//
//    settings.layoutAlgorithm =
//        WebSettings.LayoutAlgorithm.NORMAL
//
//
//    /* ============================================================
//     * MEDIA
//     * ============================================================ */
//
//    settings.mediaPlaybackRequiresUserGesture =
//        false
//
//
//    /* ============================================================
//     * FILE / CONTENT
//     * ============================================================ */
//
//    settings.allowFileAccess =
//        true
//
//    settings.allowContentAccess =
//        true
//
//
//    /* ============================================================
//     * MIXED CONTENT
//     * ============================================================ */
//
//    if (
//        Build.VERSION.SDK_INT >=
//        Build.VERSION_CODES.LOLLIPOP
//    ) {
//
//        settings.mixedContentMode =
//            WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
//    }
//
//
//    /* ============================================================
//     * SAFE BROWSING
//     * ============================================================ */
//
//    if (
//        Build.VERSION.SDK_INT >=
//        Build.VERSION_CODES.O
//    ) {
//
//        settings.safeBrowsingEnabled =
//            true
//    }
//
//
//    /* ============================================================
//     * GEOLOCATION
//     * ============================================================ */
//
//    settings.setGeolocationEnabled(
//        true
//    )
//
//
//    /* ============================================================
//     * ACCEPT COOKIES
//     * ============================================================ */
//
//    try {
//
//        val cookieManager =
//            CookieManager.getInstance()
//
//        cookieManager.setAcceptCookie(
//            true
//        )
//
//        if (
//            Build.VERSION.SDK_INT >=
//            Build.VERSION_CODES.LOLLIPOP
//        ) {
//
//            cookieManager.setAcceptThirdPartyCookies(
//                webView,
//                true
//            )
//        }
//
//    } catch (e: Exception) {
//
//        Log.w(
//            TAG,
//            "Cookie configuration failed",
//            e
//        )
//    }
//
//
//    /* ============================================================
//     * BACKGROUND
//     * ============================================================ */
//
//    webView.setBackgroundColor(
//        Color.WHITE
//    )
//
//
//    /* ============================================================
//     * IMPORTANT:
//     *
//     * Jangan mengubah User-Agent menjadi Chrome versi tertentu.
//     *
//     * WebView Android 7–14 harus menggunakan User-Agent
//     * bawaan WebView agar website dapat menentukan engine
//     * yang sebenarnya.
//     * ============================================================ */
//
//    Log.d(
//        TAG,
//        "WebView configured: " +
//                if (fullscreen) {
//                    "FULLSCREEN"
//                } else {
//                    "SPOT"
//                } +
//                " | API=${Build.VERSION.SDK_INT}" +
//                " | UA=${settings.userAgentString}"
//    )
//}
//
//
///* ================================================================
// * VIEWPORT COMPATIBILITY
// * ================================================================ */
//
//private fun injectViewportCompatibility(
//    webView: WebView
//) {
//
//    /*
//     * Kita TIDAK memasukkan CSS layout global.
//     *
//     * Tujuannya:
//     *
//     * - tidak merusak CSS E-Media
//     * - tidak mengubah ukuran logo
//     * - tidak mengubah margin website
//     * - tidak mengubah grid website
//     * - tidak mengubah display/flex website
//     *
//     * Hanya memastikan viewport tersedia.
//     */
//
//    val script =
//        """
//        (function() {
//
//            try {
//
//                var viewport =
//                    document.querySelector(
//                        'meta[name="viewport"]'
//                    );
//
//                if (!viewport) {
//
//                    viewport =
//                        document.createElement(
//                            'meta'
//                        );
//
//                    viewport.name =
//                        'viewport';
//
//                    viewport.content =
//                        'width=device-width,' +
//                        'initial-scale=1.0,' +
//                        'maximum-scale=1.0,' +
//                        'user-scalable=no';
//
//                    if (document.head) {
//
//                        document.head.appendChild(
//                            viewport
//                        );
//                    }
//
//                }
//
//
//                /*
//                 * Jangan mengganti viewport milik website
//                 * jika website sudah memilikinya.
//                 */
//
//
//                /*
//                 * Force browser melakukan reflow.
//                 */
//                window.dispatchEvent(
//                    new Event('resize')
//                );
//
//
//                if (
//                    document.documentElement
//                ) {
//
//                    void document
//                        .documentElement
//                        .offsetHeight;
//                }
//
//
//                console.log(
//                    'DPR KIOSK viewport compatibility applied'
//                );
//
//            } catch (e) {
//
//                console.log(
//                    'DPR KIOSK viewport compatibility error:',
//                    e
//                );
//            }
//
//        })();
//        """.trimIndent()
//
//
//    try {
//
//        webView.evaluateJavascript(
//            script,
//            null
//        )
//
//    } catch (e: Exception) {
//
//        Log.e(
//            TAG,
//            "Viewport compatibility failed",
//            e
//        )
//    }
//}
//
//
///* ================================================================
// * INLINE HTML RESPONSIVE
// * ================================================================ */
//
//private fun makeInlineHtmlResponsive(
//    html: String
//): String {
//
//    /*
//     * Ini hanya digunakan untuk HTML yang berasal dari CMS.
//     *
//     * Tidak digunakan untuk URL eksternal seperti:
//     *
//     * https://emedia.dpr.go.id/
//     */
//
//    val viewport =
//        """
//        <meta
//            name="viewport"
//            content="
//                width=device-width,
//                initial-scale=1.0,
//                maximum-scale=1.0,
//                user-scalable=no,
//                viewport-fit=cover
//            "
//        >
//        """.trimIndent()
//
//
//    val css =
//        """
//        <style>
//
//            *,
//            *::before,
//            *::after {
//                box-sizing: border-box;
//            }
//
//            html {
//                width: 100%;
//                max-width: 100%;
//                overflow-x: hidden;
//            }
//
//            body {
//                width: 100%;
//                max-width: 100%;
//                margin: 0;
//                padding: 0;
//                overflow-x: hidden;
//
//                -webkit-text-size-adjust: 100%;
//                text-size-adjust: 100%;
//            }
//
//            img {
//                max-width: 100%;
//                height: auto;
//            }
//
//            video {
//                max-width: 100%;
//                height: auto;
//            }
//
//            iframe {
//                max-width: 100%;
//            }
//
//            canvas {
//                max-width: 100%;
//            }
//
//            svg {
//                max-width: 100%;
//            }
//
//            table {
//                max-width: 100%;
//            }
//
//        </style>
//        """.trimIndent()
//
//
//    val headRegex =
//        Regex(
//            "<head[^>]*>",
//            RegexOption.IGNORE_CASE
//        )
//
//
//    val headMatch =
//        headRegex.find(
//            html
//        )
//
//
//    return if (
//        headMatch != null
//    ) {
//
//        val replacement =
//            headMatch.value +
//                    "\n" +
//                    viewport +
//                    "\n" +
//                    css
//
//        html.replaceRange(
//            headMatch.range,
//            replacement
//        )
//
//    } else {
//
//        """
//        <!DOCTYPE html>
//
//        <html>
//
//        <head>
//
//            $viewport
//
//            $css
//
//        </head>
//
//        <body>
//
//            $html
//
//        </body>
//
//        </html>
//        """.trimIndent()
//    }
//}
//
//
///* ================================================================
// * MAIN FRAME NAVIGATION
// * ================================================================ */
//
//private fun handleMainFrameNavigation(
//    view: WebView,
//    url: String,
//    onHtmlNavigation: (String) -> Unit
//): Boolean {
//
//    val cleanUrl =
//        url.trim()
//
//
//    if (cleanUrl.isBlank()) {
//        return false
//    }
//
//
//    /* ============================================================
//     * JAVASCRIPT
//     * ============================================================ */
//
//    if (
//        cleanUrl.startsWith(
//            "javascript:",
//            ignoreCase = true
//        )
//    ) {
//
//        /*
//         * Biarkan WebView menjalankan JavaScript URL.
//         */
//        return false
//    }
//
//
//    /* ============================================================
//     * ABOUT BLANK
//     * ============================================================ */
//
//    if (
//        cleanUrl.equals(
//            "about:blank",
//            ignoreCase = true
//        )
//    ) {
//
//        return false
//    }
//
//
//    /* ============================================================
//     * CURRENT URL
//     * ============================================================ */
//
//    val currentUrl =
//        view.url
//            ?.trim()
//            ?.removeTrailingSlash()
//
//
//    val destinationUrl =
//        cleanUrl
//            .removeTrailingSlash()
//
//
//    /*
//     * URL sama.
//     *
//     * Biarkan WebView bekerja normal.
//     */
//    if (
//        !currentUrl.isNullOrBlank() &&
//        currentUrl == destinationUrl
//    ) {
//
//        return false
//    }
//
//
//    /* ============================================================
//     * LOG
//     * ============================================================ */
//
//    Log.d(
//        TAG,
//        "Main frame navigation: $cleanUrl"
//    )
//
//
//    /* ============================================================
//     * NOTIFY PARENT
//     * ============================================================ */
//
//    onHtmlNavigation(
//        cleanUrl
//    )
//
//
//    /*
//     * true:
//     *
//     * Parent/KioskContentRenderer akan mengubah state
//     * menjadi fullscreen + navigationUrl.
//     *
//     * Kemudian LaunchedEffect(navigationUrl)
//     * akan menjalankan:
//     *
//     * webView.loadUrl(navigationUrl)
//     *
//     * sehingga halaman tetap berada di WebView fullscreen.
//     */
//    return true
//}
//
//
///* ================================================================
// * BACK BUTTON
// * ================================================================ */
//
//private fun configureBackButton(
//    context: Context,
//    button: TextView,
//    onClick: () -> Unit
//) {
//
//    button.text =
//        "←\nKembali"
//
//    button.gravity =
//        Gravity.CENTER
//
//    button.setTextColor(
//        Color.WHITE
//    )
//
//    button.setTextSize(
//        16f
//    )
//
//    button.setTypeface(
//        Typeface.DEFAULT,
//        Typeface.BOLD
//    )
//
//
//    /* ============================================================
//     * BACKGROUND
//     * ============================================================ */
//
//    val background =
//        GradientDrawable()
//
//    background.setColor(
//        Color.rgb(
//            0,
//            125,
//            165
//        )
//    )
//
//    background.cornerRadius =
//        dp(
//            context,
//            28
//        ).toFloat()
//
//    button.background =
//        background
//
//
//    /* ============================================================
//     * PADDING
//     * ============================================================ */
//
//    button.setPadding(
//        dp(
//            context,
//            8
//        ),
//        dp(
//            context,
//            8
//        ),
//        dp(
//            context,
//            8
//        ),
//        dp(
//            context,
//            8
//        )
//    )
//
//
//    /* ============================================================
//     * ELEVATION
//     * ============================================================ */
//
//    button.elevation =
//        dp(
//            context,
//            8
//        ).toFloat()
//
//
//    /* ============================================================
//     * CLICK
//     * ============================================================ */
//
//    button.setOnClickListener {
//
//        onClick()
//    }
//}
//
//
///* ================================================================
// * HELPERS
// * ================================================================ */
//
//private const val TAG =
//    "KioskHtmlRenderer"
//
//
//private fun dp(
//    context: Context,
//    value: Int
//): Int {
//
//    return (
//            value *
//                    context.resources
//                        .displayMetrics
//                        .density
//            ).toInt()
//}
//
//
//private fun String.removeTrailingSlash():
//        String {
//
//    return if (
//        length > 1 &&
//        endsWith("/")
//    ) {
//
//        dropLast(1)
//
//    } else {
//
//        this
//    }
//}