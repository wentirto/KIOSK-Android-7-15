//
//package com.dpr.kiosk.core.feature.media
//
//import android.annotation.SuppressLint
//import android.content.Context
//import android.graphics.Bitmap
//import android.graphics.Color
//import android.graphics.Typeface
//import android.graphics.drawable.GradientDrawable
//import android.net.http.SslError
//import android.os.Build
//import android.os.SystemClock
//import android.util.Log
//import android.view.Gravity
//import android.view.MotionEvent
//import android.view.View
//import android.view.ViewGroup
//import android.webkit.ConsoleMessage
//import android.webkit.CookieManager
//import android.webkit.RenderProcessGoneDetail
//import android.webkit.SslErrorHandler
//import android.webkit.WebChromeClient
//import android.webkit.WebResourceError
//import android.webkit.WebResourceRequest
//import android.webkit.WebResourceResponse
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
//import kotlinx.coroutines.delay
//import kotlin.math.abs
//
//
///*
// * ================================================================
// * HTML RENDERER
// * ================================================================
// *
// * Mode:
// *
// * 1. HTML inline
// * 2. HTML URL
// * 3. Fullscreen navigation URL
// *
// * Perbedaan penting versi ini:
// *
// * - Inline HTML:
// *      responsive injection AKTIF
// *
// * - External HTML / website:
// *      responsive injection TIDAK dilakukan
// *
// * Tujuannya agar website seperti:
// *
// *      https://emedia.dpr.go.id/
// *
// * tetap menggunakan layout/CSS asli website.
// */
//@SuppressLint("SetJavaScriptEnabled")
//@Composable
//fun KioskHtmlRenderer(
//    htmlContent: String?,
//    htmlUrl: String?,
//    refreshInterval: Int? = null,
//    modifier: Modifier = Modifier,
//
//    isHtmlFullscreen: Boolean = false,
//
//    returnHomeVersion: Int = 0,
//
//    navigationUrl: String? = null,
//
//    onHtmlTouch: () -> Unit = {},
//
//    onHtmlNavigation: (String) -> Unit = {},
//
//    onExitHtmlFullscreen: () -> Unit = {}
//) {
//
//    /*
//     * ============================================================
//     * INITIAL HOME URL
//     * ============================================================
//     */
//    val initialHomeUrl =
//        remember(htmlUrl) {
//            htmlUrl
//                ?.trim()
//                ?.takeIf {
//                    it.isNotEmpty()
//                }
//        }
//
//
//    /*
//     * ============================================================
//     * WEBVIEW HOLDER
//     * ============================================================
//     */
//    val webViewHolder =
//        remember {
//            WebViewHolder()
//        }
//
//
//    /*
//     * ============================================================
//     * UPDATE STATE
//     * ============================================================
//     */
//    webViewHolder.isFullscreen =
//        isHtmlFullscreen
//
//    webViewHolder.navigationUrl =
//        navigationUrl
//
//
//    /*
//     * ============================================================
//     * REFRESH
//     * ============================================================
//     */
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
//            val webView =
//                webViewHolder.webView
//                    ?: continue
//
//            /*
//             * Jangan refresh fullscreen.
//             */
//            if (!isHtmlFullscreen) {
//
//                webView.post {
//
//                    try {
//
//                        Log.d(
//                            TAG,
//                            "Refreshing HTML"
//                        )
//
//                        webView.reload()
//
//                    } catch (
//                        e: Exception
//                    ) {
//
//                        Log.e(
//                            TAG,
//                            "Failed to refresh HTML",
//                            e
//                        )
//                    }
//                }
//            }
//        }
//    }
//
//
//    /*
//     * ============================================================
//     * RETURN HOME
//     * ============================================================
//     */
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
//            "Return Home"
//        )
//
//        webViewHolder.isFullscreen =
//            false
//
//        webViewHolder.navigationUrl =
//            null
//
//        /*
//         * Kembali ke mode Spot.
//         */
//        configureWebViewForMode(
//            webView = webView,
//            fullscreen = false
//        )
//
//        if (!initialHomeUrl.isNullOrBlank()) {
//
//            webViewHolder.isInlineHtml =
//                false
//
//            webView.post {
//
//                Log.d(
//                    TAG,
//                    "Returning to home URL: $initialHomeUrl"
//                )
//
//                webView.loadUrl(
//                    initialHomeUrl
//                )
//            }
//
//        } else if (
//            !htmlContent.isNullOrBlank()
//        ) {
//
//            webViewHolder.isInlineHtml =
//                true
//
//            webView.post {
//
//                Log.d(
//                    TAG,
//                    "Returning to inline HTML"
//                )
//
//                webView.loadDataWithBaseURL(
//                    null,
//                    makeHtmlResponsive(
//                        htmlContent
//                    ),
//                    "text/html",
//                    "UTF-8",
//                    null
//                )
//            }
//        }
//    }
//
//
//    /*
//     * ============================================================
//     * FULLSCREEN NAVIGATION URL
//     * ============================================================
//     */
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
//        webViewHolder.isFullscreen =
//            true
//
//        webViewHolder.navigationUrl =
//            navigationUrl
//
//        /*
//         * Navigation URL selalu external/page URL.
//         *
//         * Jangan inject responsive CSS.
//         */
//        webViewHolder.isInlineHtml =
//            false
//
//        configureWebViewForMode(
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
//                    "Loading navigation URL: $navigationUrl"
//                )
//
//                webView.loadUrl(
//                    navigationUrl
//                )
//
//            } catch (
//                e: Exception
//            ) {
//
//                Log.e(
//                    TAG,
//                    "Failed loading navigation URL",
//                    e
//                )
//            }
//        }
//    }
//
//
//    /*
//     * ============================================================
//     * ANDROID VIEW
//     * ============================================================
//     */
//    AndroidView(
//
//        modifier = modifier,
//
//        factory = { context ->
//
//            val root =
//                FrameLayout(
//                    context
//                )
//
//
//            /*
//             * ====================================================
//             * WEBVIEW
//             * ====================================================
//             */
//            val webView =
//                TouchAwareWebView(
//                    context
//                )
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
//            /*
//             * Tentukan sumber awal.
//             */
//            webViewHolder.isInlineHtml =
//                when {
//
//                    isHtmlFullscreen &&
//                            !navigationUrl.isNullOrBlank() ->
//                        false
//
//                    !htmlUrl.isNullOrBlank() ->
//                        false
//
//                    !htmlContent.isNullOrBlank() ->
//                        true
//
//                    else ->
//                        false
//                }
//
//
//            /*
//             * ====================================================
//             * CONFIGURATION
//             * ====================================================
//             */
//            configureWebViewForMode(
//                webView = webView,
//                fullscreen = isHtmlFullscreen
//            )
//
//
//            /*
//             * ====================================================
//             * WEB CHROME CLIENT
//             * ====================================================
//             */
//            webView.webChromeClient =
//                object : WebChromeClient() {
//
//                    override fun onConsoleMessage(
//                        consoleMessage:
//                        ConsoleMessage?
//                    ): Boolean {
//
//                        if (
//                            consoleMessage != null
//                        ) {
//
//                            Log.d(
//                                "KioskHtmlConsole",
//                                "${consoleMessage.message()} " +
//                                        "at ${consoleMessage.sourceId()}:" +
//                                        "${consoleMessage.lineNumber()}"
//                            )
//                        }
//
//                        return true
//                    }
//                }
//
//
//            /*
//             * ====================================================
//             * WEBVIEW CLIENT
//             * ====================================================
//             */
//            webView.webViewClient =
//                object : WebViewClient() {
//
//
//                    /*
//                     * =================================================
//                     * ANDROID 7+
//                     * =================================================
//                     */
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
//                         * Hanya intercept MAIN FRAME.
//                         *
//                         * Jangan intercept:
//                         *
//                         * CSS
//                         * JS
//                         * image
//                         * font
//                         * iframe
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
//                        return handleNavigationRequest(
//                            view = view,
//                            url = url,
//                            isUserGesture =
//                                request.hasGesture(),
//                            onHtmlNavigation =
//                                onHtmlNavigation
//                        )
//                    }
//
//
//                    /*
//                     * =================================================
//                     * ANDROID API LAMA
//                     * =================================================
//                     */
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
//                        return handleNavigationRequest(
//                            view = view,
//                            url = url.trim(),
//                            isUserGesture =
//                                true,
//                            onHtmlNavigation =
//                                onHtmlNavigation
//                        )
//                    }
//
//
//                    /*
//                     * =================================================
//                     * PAGE STARTED
//                     * =================================================
//                     */
//                    override fun onPageStarted(
//                        view: WebView?,
//                        url: String?,
//                        favicon: Bitmap?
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
//                            configureWebViewForMode(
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
//                    /*
//                     * =================================================
//                     * PAGE FINISHED
//                     * =================================================
//                     */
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
//                        if (view != null) {
//
//                            configureWebViewForMode(
//                                webView = view,
//                                fullscreen =
//                                    webViewHolder
//                                        .isFullscreen
//                            )
//
//                            /*
//                             * =================================================
//                             * PENTING
//                             * =================================================
//                             *
//                             * Hanya inline HTML yang mendapat
//                             * responsive runtime injection.
//                             *
//                             * Website external seperti:
//                             *
//                             * https://emedia.dpr.go.id/
//                             *
//                             * TIDAK disentuh CSS-nya.
//                             */
//                            if (
//                                webViewHolder
//                                    .isInlineHtml
//                            ) {
//
//                                view.postDelayed(
//                                    {
//
//                                        injectResponsiveRuntime(
//                                            view
//                                        )
//
//                                    },
//                                    50L
//                                )
//                            }
//                        }
//
//                        Log.d(
//                            TAG,
//                            "Page finished: $url" +
//                                    " | inline=" +
//                                    webViewHolder
//                                        .isInlineHtml +
//                                    " | fullscreen=" +
//                                    webViewHolder
//                                        .isFullscreen
//                        )
//                    }
//
//
//                    /*
//                     * =================================================
//                     * RESOURCE ERROR
//                     * =================================================
//                     */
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
//                            request == null ||
//                            error == null
//                        ) {
//                            return
//                        }
//
//                        val url =
//                            request.url
//                                ?.toString()
//                                ?: "unknown"
//
//                        val description =
//                            if (
//                                Build.VERSION.SDK_INT >=
//                                Build.VERSION_CODES.M
//                            ) {
//
//                                error.description
//                                    ?.toString()
//                                    ?: "unknown"
//
//                            } else {
//
//                                "unknown"
//                            }
//
//                        val code =
//                            if (
//                                Build.VERSION.SDK_INT >=
//                                Build.VERSION_CODES.M
//                            ) {
//
//                                error.errorCode
//
//                            } else {
//
//                                -1
//                            }
//
//                        Log.e(
//                            "KioskHtmlResource",
//                            "RESOURCE ERROR" +
//                                    " | mainFrame=" +
//                                    request.isForMainFrame +
//                                    " | code=" +
//                                    code +
//                                    " | description=" +
//                                    description +
//                                    " | url=" +
//                                    url
//                        )
//                    }
//
//
//                    /*
//                     * =================================================
//                     * HTTP ERROR
//                     * =================================================
//                     */
//                    override fun onReceivedHttpError(
//                        view: WebView?,
//                        request: WebResourceRequest?,
//                        errorResponse:
//                        WebResourceResponse?
//                    ) {
//
//                        super.onReceivedHttpError(
//                            view,
//                            request,
//                            errorResponse
//                        )
//
//                        if (
//                            request == null ||
//                            errorResponse == null
//                        ) {
//                            return
//                        }
//
//                        val url =
//                            request.url
//                                ?.toString()
//                                ?: "unknown"
//
//                        Log.e(
//                            "KioskHtmlResource",
//                            "HTTP ERROR" +
//                                    " | mainFrame=" +
//                                    request.isForMainFrame +
//                                    " | status=" +
//                                    errorResponse.statusCode +
//                                    " | reason=" +
//                                    errorResponse.reasonPhrase +
//                                    " | url=" +
//                                    url
//                        )
//                    }
//
//
//                    /*
//                     * =================================================
//                     * SSL ERROR
//                     * =================================================
//                     */
//                    override fun onReceivedSslError(
//                        view: WebView?,
//                        handler: SslErrorHandler?,
//                        error: SslError?
//                    ) {
//
//                        Log.e(
//                            "KioskHtmlSSL",
//                            "SSL ERROR: $error"
//                        )
//
//                        /*
//                         * Jangan bypass SSL.
//                         */
//                        handler?.cancel()
//                    }
//
//
//                    /*
//                     * =================================================
//                     * RENDER PROCESS GONE
//                     * =================================================
//                     */
//                    override fun onRenderProcessGone(
//                        view: WebView?,
//                        detail:
//                        RenderProcessGoneDetail?
//                    ): Boolean {
//
//                        Log.e(
//                            TAG,
//                            "WebView render process gone"
//                        )
//
//                        return true
//                    }
//                }
//
//
//            /*
//             * ====================================================
//             * TOUCH CALLBACK
//             * ====================================================
//             */
//            webView.onUserTouch = {
//
//                onHtmlTouch()
//            }
//
//
//            /*
//             * ====================================================
//             * INITIAL LOAD
//             * ====================================================
//             */
//            when {
//
//                /*
//                 * -----------------------------------------------
//                 * FULLSCREEN URL
//                 * -----------------------------------------------
//                 */
//                isHtmlFullscreen &&
//                        !navigationUrl.isNullOrBlank() -> {
//
//                    webViewHolder.isFullscreen =
//                        true
//
//                    webViewHolder.navigationUrl =
//                        navigationUrl
//
//                    webViewHolder.isInlineHtml =
//                        false
//
//                    configureWebViewForMode(
//                        webView = webView,
//                        fullscreen = true
//                    )
//
//                    Log.d(
//                        TAG,
//                        "Initial fullscreen URL: " +
//                                navigationUrl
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
//                !htmlUrl.isNullOrBlank() -> {
//
//                    webViewHolder.isFullscreen =
//                        false
//
//                    webViewHolder.navigationUrl =
//                        null
//
//                    webViewHolder.isInlineHtml =
//                        false
//
//                    configureWebViewForMode(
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
//                !htmlContent.isNullOrBlank() -> {
//
//                    webViewHolder.isFullscreen =
//                        false
//
//                    webViewHolder.navigationUrl =
//                        null
//
//                    webViewHolder.isInlineHtml =
//                        true
//
//                    configureWebViewForMode(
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
//                        makeHtmlResponsive(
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
//            /*
//             * ====================================================
//             * ADD WEBVIEW
//             * ====================================================
//             */
//            root.addView(
//                webView,
//                FrameLayout.LayoutParams(
//                    ViewGroup.LayoutParams.MATCH_PARENT,
//                    ViewGroup.LayoutParams.MATCH_PARENT
//                )
//            )
//
//
//            /*
//             * ====================================================
//             * BACK BUTTON
//             * ====================================================
//             *
//             * Berbeda dari versi lama:
//             *
//             * tombol SELALU dibuat.
//             *
//             * Kemudian visibility dikontrol pada update().
//             *
//             * Ini penting karena Compose AndroidView tidak
//             * otomatis menjalankan factory ulang hanya karena
//             * isHtmlFullscreen berubah.
//             */
//            val backButton =
//                createBackButton(
//                    context = context,
//                    onClick = {
//                        onExitHtmlFullscreen()
//                    }
//                )
//
//            val backParams =
//                FrameLayout.LayoutParams(
//                    dp(
//                        context,
//                        116
//                    ),
//                    dp(
//                        context,
//                        92
//                    )
//                )
//
//            backParams.gravity =
//                Gravity.BOTTOM or
//                        Gravity.START
//
//            backParams.leftMargin =
//                dp(
//                    context,
//                    20
//                )
//
//            backParams.bottomMargin =
//                dp(
//                    context,
//                    20
//                )
//
//            root.addView(
//                backButton,
//                backParams
//            )
//
//            backButton.visibility =
//                if (
//                    isHtmlFullscreen
//                ) {
//                    View.VISIBLE
//                } else {
//                    View.GONE
//                }
//
//
//            root
//
//        },
//
//
//        /*
//         * ========================================================
//         * UPDATE
//         * ========================================================
//         */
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
//                configureWebViewForMode(
//                    webView = webView,
//                    fullscreen =
//                        isHtmlFullscreen
//                )
//            }
//
//
//            /*
//             * ====================================================
//             * BACK BUTTON VISIBILITY
//             * ====================================================
//             */
//            val backButton =
//                root.findViewWithTag<View>(
//                    BACK_BUTTON_TAG
//                )
//
//            if (backButton != null) {
//
//                backButton.visibility =
//                    if (
//                        isHtmlFullscreen
//                    ) {
//                        View.VISIBLE
//                    } else {
//                        View.GONE
//                    }
//            }
//        }
//    )
//
//
//    /*
//     * ============================================================
//     * DISPOSE
//     * ============================================================
//     */
//    DisposableEffect(Unit) {
//
//        onDispose {
//
//            webViewHolder.webView?.let {
//                    webView ->
//
//                try {
//
//                    webView.stopLoading()
//
//                    webView.onUserTouch =
//                        null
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
//                } catch (
//                    e: Exception
//                ) {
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
///*
// * ================================================================
// * WEBVIEW CONFIGURATION
// * ================================================================
// */
//@Suppress("DEPRECATION")
//private fun configureWebViewForMode(
//    webView: WebView,
//    fullscreen: Boolean
//) {
//
//    webView.settings.apply {
//
//        /*
//         * ========================================================
//         * JAVASCRIPT
//         * ========================================================
//         */
//        javaScriptEnabled =
//            true
//
//        javaScriptCanOpenWindowsAutomatically =
//            true
//
//
//        /*
//         * ========================================================
//         * DOM / STORAGE
//         * ========================================================
//         */
//        domStorageEnabled =
//            true
//
//        databaseEnabled =
//            true
//
//
//        /*
//         * ========================================================
//         * MEDIA
//         * ========================================================
//         */
//        mediaPlaybackRequiresUserGesture =
//            false
//
//
//        /*
//         * ========================================================
//         * RESPONSIVE VIEWPORT
//         * ========================================================
//         *
//         * PERUBAHAN UTAMA:
//         *
//         * Cosmic:
//         *
//         * useWideViewPort = true
//         * loadWithOverviewMode = true
//         *
//         * DPR sebelumnya:
//         *
//         * loadWithOverviewMode = false
//         *
//         * Versi ini menggunakan TRUE.
//         */
//        useWideViewPort =
//            true
//
//        loadWithOverviewMode =
//            true
//
//
//        /*
//         * ========================================================
//         * ZOOM
//         * ========================================================
//         */
//        setSupportZoom(
//            false
//        )
//
//        builtInZoomControls =
//            false
//
//        displayZoomControls =
//            false
//
//
//        /*
//         * ========================================================
//         * TEXT SCALE
//         * ========================================================
//         */
//        textZoom =
//            100
//
//
//        /*
//         * ========================================================
//         * LAYOUT ENGINE
//         * ========================================================
//         */
//        layoutAlgorithm =
//            WebSettings.LayoutAlgorithm.NORMAL
//
//
//        /*
//         * ========================================================
//         * CACHE
//         * ========================================================
//         */
//        cacheMode =
//            WebSettings.LOAD_DEFAULT
//
//
//        /*
//         * ========================================================
//         * IMAGE
//         * ========================================================
//         */
//        loadsImagesAutomatically =
//            true
//
//        blockNetworkImage =
//            false
//
//
//        /*
//         * ========================================================
//         * FILE / CONTENT
//         * ========================================================
//         */
//        allowFileAccess =
//            true
//
//        allowContentAccess =
//            true
//
//
//        /*
//         * ========================================================
//         * MIXED CONTENT
//         * ========================================================
//         *
//         * Tetap dipertahankan karena konfigurasi sebelumnya
//         * memang menggunakannya untuk kompatibilitas HTML lama.
//         */
//        if (
//            Build.VERSION.SDK_INT >=
//            Build.VERSION_CODES.LOLLIPOP
//        ) {
//
//            mixedContentMode =
//                WebSettings
//                    .MIXED_CONTENT_ALWAYS_ALLOW
//        }
//
//
//        /*
//         * ========================================================
//         * MULTIPLE WINDOWS
//         * ========================================================
//         */
//        setSupportMultipleWindows(
//            false
//        )
//
//
//        /*
//         * ========================================================
//         * GEOLOCATION
//         * ========================================================
//         */
//        setGeolocationEnabled(
//            true
//        )
//
//
//        /*
//         * ========================================================
//         * USER AGENT
//         * ========================================================
//         *
//         * Tetap menggunakan WebView User-Agent asli.
//         *
//         * JANGAN menggunakan Chrome desktop terlebih dahulu.
//         */
//        try {
//
//            userAgentString =
//                WebSettings.getDefaultUserAgent(
//                    webView.context
//                )
//
//        } catch (
//            e: Exception
//        ) {
//
//            Log.w(
//                TAG,
//                "Unable to set default User-Agent",
//                e
//            )
//        }
//
//
//        /*
//         * ========================================================
//         * FONT
//         * ========================================================
//         */
//        defaultFontSize =
//            16
//
//        defaultFixedFontSize =
//            13
//
//        minimumFontSize =
//            1
//
//        minimumLogicalFontSize =
//            1
//    }
//
//
//    /*
//     * ============================================================
//     * ANDROID 7+ FILE URL COMPATIBILITY
//     * ============================================================
//     */
//    if (
//        Build.VERSION.SDK_INT >=
//        Build.VERSION_CODES.JELLY_BEAN
//    ) {
//
//        @Suppress("DEPRECATION")
//        webView.settings.allowFileAccessFromFileURLs =
//            true
//
//        @Suppress("DEPRECATION")
//        webView.settings.allowUniversalAccessFromFileURLs =
//            true
//    }
//
//
//    /*
//     * ============================================================
//     * INITIAL SCALE
//     * ============================================================
//     *
//     * Tetap 0.
//     *
//     * WebView yang menentukan scale berdasarkan viewport.
//     */
//    webView.setInitialScale(
//        0
//    )
//
//
//    /*
//     * ============================================================
//     * COOKIE
//     * ============================================================
//     */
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
//    } catch (
//        e: Exception
//    ) {
//
//        Log.w(
//            TAG,
//            "Cookie configuration failed",
//            e
//        )
//    }
//
//
//    /*
//     * ============================================================
//     * BACKGROUND
//     * ============================================================
//     */
//    webView.setBackgroundColor(
//        Color.WHITE
//    )
//
//
//    /*
//     * ============================================================
//     * LOG
//     * ============================================================
//     */
//    Log.d(
//        TAG,
//        "WebView configured: " +
//                if (
//                    fullscreen
//                ) {
//                    "FULLSCREEN"
//                } else {
//                    "SPOT"
//                } +
//                " | Android API=" +
//                Build.VERSION.SDK_INT +
//                " | overview=true"
//    )
//}
//
//
///*
// * ================================================================
// * WEBVIEW HOLDER
// * ================================================================
// */
//private class WebViewHolder {
//
//    var webView:
//            TouchAwareWebView? = null
//
//    var isFullscreen =
//        false
//
//    var navigationUrl:
//            String? = null
//
//    /*
//     * TRUE:
//     * HTML berasal dari CMS sebagai inline HTML.
//     *
//     * FALSE:
//     * HTML adalah external URL.
//     */
//    var isInlineHtml =
//        false
//}
//
//
///*
// * ================================================================
// * TOUCH AWARE WEBVIEW
// * ================================================================
// */
//private class TouchAwareWebView(
//    context: Context
//) : WebView(context) {
//
//    var onUserTouch:
//            (() -> Unit)? = null
//
//    var userGestureInProgress =
//        false
//
//    private var downX =
//        0f
//
//    private var downY =
//        0f
//
//    private var downTime =
//        0L
//
//    private var moved =
//        false
//
//    /*
//     * Waktu terakhir callback aktivitas dikirim.
//     *
//     * MOVE pada WebView bisa terjadi sangat sering.
//     * Callback dibatasi agar Compose tidak menerima
//     * terlalu banyak update setiap frame.
//     */
//    private var lastActivityCallbackTime =
//        0L
//
//    /*
//     * Callback MOVE maksimal sekali setiap 200 ms.
//     *
//     * ACTION_DOWN dan ACTION_UP tetap dikirim langsung.
//     */
//    private companion object {
//        const val ACTIVITY_CALLBACK_INTERVAL_MS =
//            200L
//    }
//
//
//    private fun notifyUserActivity(
//        force: Boolean = false
//    ) {
//
//        val now =
//            SystemClock.uptimeMillis()
//
//        if (
//            force ||
//            now - lastActivityCallbackTime >=
//            ACTIVITY_CALLBACK_INTERVAL_MS
//        ) {
//
//            lastActivityCallbackTime =
//                now
//
//            onUserTouch?.invoke()
//        }
//    }
//
//
//    override fun onTouchEvent(
//        event: MotionEvent
//    ): Boolean {
//
//        when (
//            event.actionMasked
//        ) {
//
//            /*
//             * ====================================================
//             * DOWN
//             * ====================================================
//             *
//             * DOWN langsung dianggap aktivitas.
//             *
//             * Ini penting agar timer fullscreen mulai
//             * dihitung ulang sejak pengguna mulai menyentuh
//             * halaman.
//             */
//            MotionEvent.ACTION_DOWN -> {
//
//                downX =
//                    event.x
//
//                downY =
//                    event.y
//
//                downTime =
//                    SystemClock.uptimeMillis()
//
//                moved =
//                    false
//
//                userGestureInProgress =
//                    true
//
//                notifyUserActivity(
//                    force = true
//                )
//            }
//
//
//            /*
//             * ====================================================
//             * MOVE
//             * ====================================================
//             *
//             * Dipakai untuk:
//             *
//             * - scroll
//             * - swipe
//             * - drag
//             * - gesture lainnya
//             *
//             * Callback dibatasi 200 ms sekali supaya tidak
//             * membanjiri Compose.
//             */
//            MotionEvent.ACTION_MOVE -> {
//
//                val dx =
//                    abs(
//                        event.x - downX
//                    )
//
//                val dy =
//                    abs(
//                        event.y - downY
//                    )
//
//                if (
//                    dx > 20f ||
//                    dy > 20f
//                ) {
//
//                    moved =
//                        true
//
//                    notifyUserActivity()
//                }
//            }
//
//
//            /*
//             * ====================================================
//             * CANCEL
//             * ====================================================
//             */
//            MotionEvent.ACTION_CANCEL -> {
//
//                moved =
//                    true
//
//                /*
//                 * Tetap dianggap sebagai aktivitas terakhir.
//                 */
//                notifyUserActivity(
//                    force = true
//                )
//
//                userGestureInProgress =
//                    false
//            }
//
//
//            /*
//             * ====================================================
//             * UP
//             * ====================================================
//             *
//             * Semua UP dianggap aktivitas.
//             *
//             * Dengan demikian:
//             *
//             * - tap
//             * - akhir scroll
//             * - akhir swipe
//             * - akhir drag
//             *
//             * semuanya mereset timeout.
//             */
//            MotionEvent.ACTION_UP -> {
//
//                notifyUserActivity(
//                    force = true
//                )
//
//                /*
//                 * Beri kesempatan kepada
//                 * shouldOverrideUrlLoading()
//                 * membaca gesture.
//                 */
//                post {
//
//                    userGestureInProgress =
//                        false
//                }
//            }
//        }
//
//        return super.onTouchEvent(
//            event
//        )
//    }
//}/*
// * ================================================================
// * NAVIGATION HANDLER
// * ================================================================
// */
//private fun handleNavigationRequest(
//    view: WebView,
//    url: String,
//    isUserGesture: Boolean,
//    onHtmlNavigation:
//        (String) -> Unit
//): Boolean {
//
//    val cleanUrl =
//        url.trim()
//
//    if (
//        cleanUrl.isBlank()
//    ) {
//        return false
//    }
//
//
//    /*
//     * ============================================================
//     * JAVASCRIPT URL
//     * ============================================================
//     */
//    if (
//        cleanUrl.startsWith(
//            "javascript:",
//            ignoreCase = true
//        )
//    ) {
//        return false
//    }
//
//
//    /*
//     * ============================================================
//     * ABOUT BLANK
//     * ============================================================
//     */
//    if (
//        cleanUrl.equals(
//            "about:blank",
//            ignoreCase = true
//        )
//    ) {
//        return false
//    }
//
//
//    /*
//     * ============================================================
//     * DATA URL
//     * ============================================================
//     */
//    if (
//        cleanUrl.startsWith(
//            "data:",
//            ignoreCase = true
//        )
//    ) {
//        return false
//    }
//
//
//    /*
//     * ============================================================
//     * SAME URL
//     * ============================================================
//     */
//    val currentUrl =
//        view.url
//            ?.trim()
//            ?.removeTrailingSlash()
//
//    val destinationUrl =
//        cleanUrl
//            .removeTrailingSlash()
//
//    if (
//        !currentUrl.isNullOrBlank() &&
//        currentUrl == destinationUrl
//    ) {
//        return false
//    }
//
//
//    /*
//     * ============================================================
//     * AUTOMATIC REDIRECT
//     * ============================================================
//     *
//     * Jangan membuat redirect otomatis menjadi fullscreen.
//     */
//    if (
//        !isUserGesture &&
//        view is TouchAwareWebView &&
//        !view.userGestureInProgress
//    ) {
//
//        return false
//    }
//
//
//    /*
//     * ============================================================
//     * USER NAVIGATION
//     * ============================================================
//     */
//    Log.d(
//        "KioskHtmlNavigation",
//        "User navigation: $cleanUrl"
//    )
//
//    onHtmlNavigation(
//        cleanUrl
//    )
//
//
//    /*
//     * true:
//     *
//     * WebView tidak membuka URL sendiri.
//     *
//     * ContentRenderer akan menangani URL tersebut
//     * sebagai fullscreen HTML.
//     */
//    return true
//}
//
//
///*
// * ================================================================
// * INLINE HTML RESPONSIVE
// * ================================================================
// *
// * Fungsi ini HANYA dipakai untuk HTML yang berasal dari
// * htmlContent.
// *
// * Tidak dipakai untuk:
// *
// * https://emedia.dpr.go.id/
// *
// * atau website external lainnya.
// */
//private fun makeHtmlResponsive(
//    html: String
//): String {
//
//    val viewport =
//        """
//        <meta
//            name="viewport"
//            content="width=device-width,
//                     initial-scale=1.0,
//                     maximum-scale=1.0,
//                     user-scalable=no"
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
//                width: 100%;
//                max-width: 100%;
//                border: 0;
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
//        <html>
//
//        <head>
//            $viewport
//            $css
//        </head>
//
//        <body>
//            $html
//        </body>
//
//        </html>
//        """.trimIndent()
//    }
//}
//
//
///*
// * ================================================================
// * RESPONSIVE RUNTIME
// * ================================================================
// *
// * HANYA UNTUK INLINE HTML.
// *
// * Jangan panggil fungsi ini untuk E-Media / external website.
// */
//private fun injectResponsiveRuntime(
//    webView: WebView?
//) {
//
//    webView ?: return
//
//
//    val script =
//        """
//        javascript:(function() {
//
//            try {
//
//                /*
//                 * =================================================
//                 * VIEWPORT
//                 * =================================================
//                 */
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
//                    if (document.head) {
//
//                        document.head.appendChild(
//                            viewport
//                        );
//                    }
//                }
//
//                if (viewport) {
//
//                    viewport.content =
//                        'width=device-width,' +
//                        'initial-scale=1.0,' +
//                        'maximum-scale=1.0,' +
//                        'user-scalable=no';
//                }
//
//
//                /*
//                 * =================================================
//                 * HTML
//                 * =================================================
//                 */
//
//                if (
//                    document.documentElement
//                ) {
//
//                    document.documentElement.style.width =
//                        '100%';
//
//                    document.documentElement.style.maxWidth =
//                        '100%';
//
//                    document.documentElement.style.overflowX =
//                        'hidden';
//                }
//
//
//                /*
//                 * =================================================
//                 * BODY
//                 * =================================================
//                 */
//
//                if (
//                    document.body
//                ) {
//
//                    document.body.style.width =
//                        '100%';
//
//                    document.body.style.maxWidth =
//                        '100%';
//
//                    document.body.style.marginLeft =
//                        '0';
//
//                    document.body.style.marginRight =
//                        '0';
//
//                    document.body.style.overflowX =
//                        'hidden';
//
//                    document.body.style.webkitTextSizeAdjust =
//                        '100%';
//
//                    document.body.style.textSizeAdjust =
//                        '100%';
//                }
//
//
//                /*
//                 * =================================================
//                 * DPR INLINE COMPATIBILITY CSS
//                 * =================================================
//                 */
//
//                var style =
//                    document.getElementById(
//                        '__dpr_kiosk_compat'
//                    );
//
//                if (!style) {
//
//                    style =
//                        document.createElement(
//                            'style'
//                        );
//
//                    style.id =
//                        '__dpr_kiosk_compat';
//
//                    style.type =
//                        'text/css';
//
//                    style.innerHTML = `
//
//                        html {
//                            width: 100% !important;
//                            max-width: 100% !important;
//                            overflow-x: hidden !important;
//                        }
//
//                        body {
//                            width: 100% !important;
//                            max-width: 100% !important;
//                            overflow-x: hidden !important;
//
//                            -webkit-text-size-adjust:
//                                100% !important;
//
//                            text-size-adjust:
//                                100% !important;
//                        }
//
//                        img {
//                            max-width: 100%;
//                            height: auto;
//                        }
//
//                        video {
//                            max-width: 100%;
//                            height: auto;
//                        }
//
//                        iframe {
//                            max-width: 100%;
//                            border: 0;
//                        }
//
//                        canvas {
//                            max-width: 100%;
//                        }
//
//                        table {
//                            max-width: 100%;
//                        }
//
//                    `;
//
//                    if (
//                        document.head
//                    ) {
//
//                        document.head.appendChild(
//                            style
//                        );
//                    }
//                }
//
//            } catch (e) {
//
//                console.log(
//                    'DPR KIOSK compatibility error:',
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
//    } catch (
//        e: Exception
//    ) {
//
//        Log.e(
//            TAG,
//            "Failed to inject responsive runtime",
//            e
//        )
//    }
//}
//
//
///*
// * ================================================================
// * BACK BUTTON
// * ================================================================
// */
//private fun createBackButton(
//    context: Context,
//    onClick: () -> Unit
//): TextView {
//
//    val button =
//        TextView(
//            context
//        )
//
//
//    button.tag =
//        BACK_BUTTON_TAG
//
//
//    button.text =
//        "←\nKembali"
//
//
//    button.gravity =
//        Gravity.CENTER
//
//
//    button.setTextColor(
//        Color.WHITE
//    )
//
//
//    button.setTextSize(
//        16f
//    )
//
//
//    button.setTypeface(
//        Typeface.DEFAULT,
//        Typeface.BOLD
//    )
//
//
//    /*
//     * ============================================================
//     * BACKGROUND
//     * ============================================================
//     */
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
//    button.elevation =
//        dp(
//            context,
//            8
//        ).toFloat()
//
//
//    /*
//     * ============================================================
//     * DRAG + CLICK
//     * ============================================================
//     */
//    button.setOnTouchListener(
//        object : View.OnTouchListener {
//
//            private var downRawX =
//                0f
//
//            private var downRawY =
//                0f
//
//            private var originalX =
//                0f
//
//            private var originalY =
//                0f
//
//            private var dragged =
//                false
//
//
//            override fun onTouch(
//                v: View,
//                event: MotionEvent
//            ): Boolean {
//
//                when (
//                    event.actionMasked
//                ) {
//
//                    /*
//                     * --------------------------------------------
//                     * DOWN
//                     * --------------------------------------------
//                     */
//                    MotionEvent.ACTION_DOWN -> {
//
//                        downRawX =
//                            event.rawX
//
//                        downRawY =
//                            event.rawY
//
//                        originalX =
//                            v.translationX
//
//                        originalY =
//                            v.translationY
//
//                        dragged =
//                            false
//
//                        return true
//                    }
//
//
//                    /*
//                     * --------------------------------------------
//                     * MOVE
//                     * --------------------------------------------
//                     */
//                    MotionEvent.ACTION_MOVE -> {
//
//                        val dx =
//                            event.rawX -
//                                    downRawX
//
//                        val dy =
//                            event.rawY -
//                                    downRawY
//
//                        if (
//                            abs(dx) > 8f ||
//                            abs(dy) > 8f
//                        ) {
//
//                            dragged =
//                                true
//                        }
//
//                        if (
//                            dragged
//                        ) {
//
//                            v.translationX =
//                                originalX + dx
//
//                            v.translationY =
//                                originalY + dy
//                        }
//
//                        return true
//                    }
//
//
//                    /*
//                     * --------------------------------------------
//                     * UP
//                     * --------------------------------------------
//                     */
//                    MotionEvent.ACTION_UP -> {
//
//                        if (!dragged) {
//
//                            onClick()
//                        }
//
//                        return true
//                    }
//
//
//                    /*
//                     * --------------------------------------------
//                     * CANCEL
//                     * --------------------------------------------
//                     */
//                    MotionEvent.ACTION_CANCEL -> {
//
//                        return true
//                    }
//                }
//
//                return true
//            }
//        }
//    )
//
//    return button
//}
//
//
///*
// * ================================================================
// * HELPERS
// * ================================================================
// */
//private const val TAG =
//    "KioskHtmlRenderer"
//
//
//private const val BACK_BUTTON_TAG =
//    "kiosk_html_back_button"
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
///*
// * ================================================================
// * REMOVE TRAILING SLASH
// * ================================================================
// */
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