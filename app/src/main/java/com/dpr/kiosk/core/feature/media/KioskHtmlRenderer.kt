package com.dpr.kiosk.core.feature.media

import android.webkit.JavascriptInterface
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.http.SslError
import android.os.Build
import android.os.SystemClock
import android.util.Log
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

import kotlinx.coroutines.delay
import kotlin.math.abs

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun KioskHtmlRenderer(
    htmlContent: String?,
    htmlUrl: String?,
    refreshInterval: Int? = null,
    modifier: Modifier = Modifier,
    isHtmlFullscreen: Boolean = false,
    isRakBukuFullscreen: Boolean = false,
    returnHomeVersion: Int = 0,
    navigationUrl: String? = null,
    onHtmlTouch: () -> Unit = {},
    onHtmlNavigation: (String) -> Unit = {},
    onRakBukuOpen: () -> Unit = {},
    onExitHtmlFullscreen: () -> Unit = {}
) {

    val initialHomeUrl =
        remember(htmlUrl) {

            htmlUrl
                ?.trim()
                ?.takeIf {
                    it.isNotEmpty()
                }
        }

    val webViewHolder =
        remember {
            WebViewHolder()
        }

    webViewHolder.isFullscreen = isHtmlFullscreen
    webViewHolder.navigationUrl = navigationUrl
    webViewHolder.isRakBukuFullscreen = isRakBukuFullscreen

    LaunchedEffect(
        refreshInterval,
        isHtmlFullscreen
    ) {

        val interval =
            refreshInterval ?: 0

        if (interval <= 0) {
            return@LaunchedEffect
        }

        while (true) {

            delay(
                interval * 1000L
            )

            val webView =
                webViewHolder.webView
                    ?: continue

            if (!isHtmlFullscreen) {

                webView.post {

                    try {

                        Log.d(
                            TAG,
                            "Refreshing HTML"
                        )

                        webView.reload()

                    } catch (
                        e: Exception
                    ) {

                        Log.e(
                            TAG,
                            "Failed to refresh HTML",
                            e
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(
        returnHomeVersion
    ) {

        if (returnHomeVersion <= 0) {
            return@LaunchedEffect
        }

        val webView =
            webViewHolder.webView
                ?: return@LaunchedEffect

        Log.d(
            TAG,
            "Return Home"
        )

        webViewHolder.isFullscreen =
            false

        webViewHolder.navigationUrl =
            null

        webViewHolder.isRakBukuFullscreen = false

        configureWebViewForMode(
            webView = webView,
            fullscreen = false
        )

        if (!initialHomeUrl.isNullOrBlank()) {

            webViewHolder.isInlineHtml =
                false

            webView.post {

                try {

                    Log.d(
                        TAG,
                        "Returning to home URL: $initialHomeUrl"
                    )

                    webView.loadUrl(
                        initialHomeUrl
                    )

                } catch (
                    e: Exception
                ) {

                    Log.e(
                        TAG,
                        "Failed returning to home URL",
                        e
                    )
                }
            }

        } else if (
            !htmlContent.isNullOrBlank()
        ) {

            webViewHolder.isInlineHtml =
                true

            webView.post {

                try {

                    Log.d(
                        TAG,
                        "Returning to inline HTML"
                    )

                    webView.loadDataWithBaseURL(
                        null,
                        makeHtmlResponsive(
                            htmlContent
                        ),
                        "text/html",
                        "UTF-8",
                        null
                    )

                } catch (
                    e: Exception
                ) {

                    Log.e(
                        TAG,
                        "Failed returning to inline HTML",
                        e
                    )
                }
            }
        }
    }

    LaunchedEffect(
        navigationUrl,
        isHtmlFullscreen
    ) {

        if (
            !isHtmlFullscreen ||
            navigationUrl.isNullOrBlank()
        ) {
            return@LaunchedEffect
        }

        val webView =
            webViewHolder.webView
                ?: return@LaunchedEffect

        webViewHolder.isFullscreen =
            true

        webViewHolder.navigationUrl =
            navigationUrl

        webViewHolder.isInlineHtml =
            false

        configureWebViewForMode(
            webView = webView,
            fullscreen = true
        )

        webView.post {

            try {

                val currentUrl =
                    webView.url
                        ?.trim()
                        ?.removeTrailingSlash()

                val targetUrl =
                    navigationUrl
                        .trim()
                        .removeTrailingSlash()

                if (
                    currentUrl != targetUrl
                ) {

                    Log.d(
                        TAG,
                        "Loading fullscreen URL: $navigationUrl"
                    )

                    webView.loadUrl(
                        navigationUrl
                    )

                } else {

                    Log.d(
                        TAG,
                        "Fullscreen URL already loaded: $navigationUrl"
                    )
                }

            } catch (
                e: Exception
            ) {

                Log.e(
                    TAG,
                    "Failed loading fullscreen URL",
                    e
                )
            }
        }
    }

    AndroidView(

        modifier = modifier,

        factory = { context ->

            val root =
                FrameLayout(
                    context
                )

            val webView =
                TouchAwareWebView(
                    context
                )

            webViewHolder.webView = webView

            webView.addJavascriptInterface(
                object {

                    @JavascriptInterface
                    fun onOpenBook() {

                        webView.post {

                            webViewHolder.isRakBukuFullscreen = true

                            Log.d(
                                TAG,
                                "Rak Buku detected: book opened"
                            )

                            onRakBukuOpen()

                            fun updateNavigation(attempt: Int) {

                                val previousButton =
                                    root.findViewWithTag<View>(
                                        FLIPBOOK_PREVIOUS_BUTTON_TAG
                                    )

                                val nextButton =
                                    root.findViewWithTag<View>(
                                        FLIPBOOK_NEXT_BUTTON_TAG
                                    )

                                val fullscreen =
                                    webViewHolder.isFullscreen

                                val rakBuku =
                                    webViewHolder.isRakBukuFullscreen

                                val buttonsFound =
                                    previousButton != null &&
                                            nextButton != null

                                Log.d(
                                    TAG,
                                    "Rak Buku navigation check: " +
                                            "attempt=$attempt, " +
                                            "fullscreen=$fullscreen, " +
                                            "rakBuku=$rakBuku, " +
                                            "previousFound=${previousButton != null}, " +
                                            "nextFound=${nextButton != null}"
                                )

                                if (fullscreen && rakBuku && buttonsFound) {

                                    previousButton?.visibility = View.VISIBLE
                                    nextButton?.visibility = View.VISIBLE

                                    previousButton?.bringToFront()
                                    nextButton?.bringToFront()

                                    Log.d(
                                        TAG,
                                        "Rak Buku navigation buttons SHOWN"
                                    )

                                } else if (attempt < 20) {

                                    root.postDelayed(
                                        {
                                            updateNavigation(attempt + 1)
                                        },
                                        100L
                                    )

                                } else {

                                    Log.w(
                                        TAG,
                                        "Rak Buku navigation FAILED: " +
                                                "fullscreen=$fullscreen, " +
                                                "rakBuku=$rakBuku, " +
                                                "buttonsFound=$buttonsFound"
                                    )
                                }
                            }

                            updateNavigation(0)
                        }
                    }

                },
                "AndroidRakBuku"
            )

            webViewHolder.isFullscreen = isHtmlFullscreen
            webViewHolder.navigationUrl = navigationUrl
            webViewHolder.isInlineHtml =
                when {

                    isHtmlFullscreen &&
                            !navigationUrl.isNullOrBlank() -> {
                        false
                    }

                    !htmlUrl.isNullOrBlank() -> {
                        false
                    }

                    !htmlContent.isNullOrBlank() -> {
                        true
                    }

                    else -> {
                        false
                    }
                }

            configureWebViewForMode(
                webView = webView,
                fullscreen = isHtmlFullscreen
            )

            webView.webChromeClient =
                object : WebChromeClient() {

                    override fun onConsoleMessage(
                        consoleMessage:
                        ConsoleMessage?
                    ): Boolean {

                        if (
                            consoleMessage != null
                        ) {

                            Log.d(
                                "KioskHtmlConsole",
                                "${consoleMessage.message()} " +
                                        "at ${consoleMessage.sourceId()}:" +
                                        "${consoleMessage.lineNumber()}"
                            )
                        }

                        return true
                    }
                }

            webView.webViewClient =
                object : WebViewClient() {

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {

                        if (
                            view == null ||
                            request == null
                        ) {
                            return false
                        }

                        if (
                            !request.isForMainFrame
                        ) {

                            return false
                        }

                        val url =
                            request.url
                                ?.toString()
                                ?.trim()
                                ?: return false

                        if (
                            webViewHolder.isFullscreen
                        ) {

                            Log.d(
                                "KioskHtmlNavigation",
                                "Fullscreen navigation allowed: $url"
                            )

                            return false
                        }

                        return handleSpotNavigation(
                            view = view,
                            url = url,
                            isUserGesture =
                                request.hasGesture() ||
                                        (
                                                view is TouchAwareWebView &&
                                                        view.hasRecentUserGesture()
                                                ),
                            onHtmlNavigation =
                                onHtmlNavigation
                        )
                    }

                    @Suppress("DEPRECATION")
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        url: String?
                    ): Boolean {

                        if (
                            view == null ||
                            url.isNullOrBlank()
                        ) {

                            return false
                        }

                        if (
                            webViewHolder.isFullscreen
                        ) {

                            Log.d(
                                "KioskHtmlNavigation",
                                "Fullscreen navigation allowed: $url"
                            )

                            return false
                        }

                        val isGesture =
                            view is TouchAwareWebView &&
                                    view.hasRecentUserGesture()

                        return handleSpotNavigation(
                            view = view,
                            url = url.trim(),
                            isUserGesture =
                                isGesture,
                            onHtmlNavigation =
                                onHtmlNavigation
                        )
                    }

                    override fun onPageStarted(
                        view: WebView?,
                        url: String?,
                        favicon: Bitmap?
                    ) {

                        super.onPageStarted(
                            view,
                            url,
                            favicon
                        )

                        if (view != null) {

                            configureWebViewForMode(
                                webView = view,
                                fullscreen =
                                    webViewHolder
                                        .isFullscreen
                            )

                            if (
                                !webViewHolder.isFullscreen &&
                                isEmediaBookRackUrl(url)
                            ) {
                                view.alpha = 0f
                                Log.d(
                                    TAG,
                                    "E-Media initial render hidden until book rack is ready"
                                )
                            } else {
                                view.alpha = 1f
                            }
                        }

                        Log.d(
                            TAG,
                            "Page started: $url" +
                                    " | fullscreen=" +
                                    webViewHolder
                                        .isFullscreen
                        )
                    }

                    override fun onPageFinished(
                        view: WebView?,
                        url: String?
                    ) {

                        super.onPageFinished(
                            view,
                            url
                        )

                        if (view != null) {

                            configureWebViewForMode(
                                webView = view,
                                fullscreen =
                                    webViewHolder
                                        .isFullscreen
                            )

                            if (!webViewHolder.isFullscreen) {
                                view.postDelayed(
                                    {
                                        applyUniversalHtmlResponsive(
                                            webView = view,
                                            url = url,
                                            fullscreen = webViewHolder.isFullscreen
                                        )

                                        view.evaluateJavascript(
                                            """
                                            
                                            (function() {
                                            
                                                if (window.__dprRakBukuClickListenerInstalled) {
                                                    return;
                                                }
                                            
                                                window.__dprRakBukuClickListenerInstalled = true;
                                            
                                                document.addEventListener('click', function(event) {
                                            
                                                    var target = event.target;
                                            
                                                    if (!target || !target.closest) {
                                                        return;
                                                    }
                                            
                                                    var bookItem = target.closest(
                                                        '#book_list #grid .book-item'
                                                    );
                                            
                                                    if (!bookItem) {
                                                        return;
                                                    }
                                            
                                                    var bookLink = target.closest(
                                                        'a, button, [role="button"], .bk-book, .bk-cover'
                                                    );
                                            
                                                    if (!bookLink) {
                                                        return;
                                                    }
                                            
                                                    console.log(
                                                        'DPR KIOSK: Rak Buku item clicked',
                                                        bookLink.href ||
                                                        bookLink.textContent ||
                                                        bookItem.textContent
                                                    );
                                            
                                                    if (
                                                        window.AndroidRakBuku &&
                                                        window.AndroidRakBuku.onOpenBook
                                                    ) {
                                                        window.AndroidRakBuku.onOpenBook();
                                                    }
                                            
                                                }, true);
                                            
                                                console.log(
                                                    'DPR KIOSK: Rak Buku click detector installed'
                                                );
                                            
                                            })();
                                            """.trimIndent(),
                                            null
                                        )

                                        if (isEmediaBookRackUrl(url)) {
                                            revealEmediaWhenBookRackReady(view)
                                        } else {
                                            view.alpha = 1f
                                        }
                                    },
                                    150L
                                )
                            }
                        }

                        Log.d(
                            TAG,
                            "Page finished: $url" +
                                    " | inline=" +
                                    webViewHolder
                                        .isInlineHtml +
                                    " | fullscreen=" +
                                    webViewHolder
                                        .isFullscreen
                        )
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {

                        super.onReceivedError(
                            view,
                            request,
                            error
                        )

                        if (request == null || error == null) {
                            return
                        }

                        val errorUrl =
                            request.url
                                ?.toString()
                                ?: "unknown"

                        val description =
                            if (
                                Build.VERSION.SDK_INT >=
                                Build.VERSION_CODES.M
                            ) {

                                error.description
                                    ?.toString()
                                    ?: "unknown"

                            } else {

                                "unknown"
                            }

                        val code =
                            if (
                                Build.VERSION.SDK_INT >=
                                Build.VERSION_CODES.M
                            ) {

                                error.errorCode

                            } else {

                                -1
                            }

                        Log.e(
                            "KioskHtmlResource",
                            "RESOURCE ERROR" +
                                    " | mainFrame=" +
                                    request.isForMainFrame +
                                    " | code=" +
                                    code +
                                    " | description=" +
                                    description +
                                    " | url=" +
                                    errorUrl
                        )
                    }

                    override fun onReceivedHttpError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        errorResponse:
                        WebResourceResponse?
                    ) {

                        super.onReceivedHttpError(
                            view,
                            request,
                            errorResponse
                        )

                        if (
                            request == null ||
                            errorResponse == null
                        ) {
                            return
                        }

                        val errorUrl =
                            request.url
                                ?.toString()
                                ?: "unknown"

                        Log.e(
                            "KioskHtmlResource",
                            "HTTP ERROR" +
                                    " | mainFrame=" +
                                    request.isForMainFrame +
                                    " | status=" +
                                    errorResponse.statusCode +
                                    " | reason=" +
                                    errorResponse.reasonPhrase +
                                    " | url=" +
                                    errorUrl
                        )
                    }

                    override fun onReceivedSslError(
                        view: WebView?,
                        handler: SslErrorHandler?,
                        error: SslError?
                    ) {

                        Log.e(
                            "KioskHtmlSSL",
                            "SSL ERROR: $error"
                        )

                        /*
                         * Jangan bypass SSL.
                         */
                        handler?.cancel()
                    }

                    override fun onRenderProcessGone(
                        view: WebView?,
                        detail:
                        RenderProcessGoneDetail?
                    ): Boolean {

                        Log.e(
                            TAG,
                            "WebView render process gone" +
                                    " | didCrash=" +
                                    "${detail?.didCrash()}"
                        )

                        return true
                    }
                }

            webView.onUserTouch = {

                onHtmlTouch()
            }

            when {

                isHtmlFullscreen &&
                        !navigationUrl.isNullOrBlank() -> {

                    webViewHolder.isFullscreen =
                        true

                    webViewHolder.navigationUrl =
                        navigationUrl

                    webViewHolder.isInlineHtml =
                        false

                    configureWebViewForMode(
                        webView = webView,
                        fullscreen = true
                    )

                    Log.d(
                        TAG,
                        "Initial fullscreen URL: " +
                                navigationUrl
                    )

                    webView.loadUrl(
                        navigationUrl
                    )
                }

                !htmlUrl.isNullOrBlank() -> {

                    webViewHolder.isFullscreen =
                        false

                    webViewHolder.navigationUrl =
                        null

                    webViewHolder.isInlineHtml =
                        false

                    configureWebViewForMode(
                        webView = webView,
                        fullscreen = false
                    )

                    Log.d(
                        TAG,
                        "Initial HTML URL: $htmlUrl"
                    )

                    webView.loadUrl(
                        htmlUrl
                    )
                }

                !htmlContent.isNullOrBlank() -> {

                    webViewHolder.isFullscreen =
                        false

                    webViewHolder.navigationUrl =
                        null

                    webViewHolder.isInlineHtml =
                        true

                    configureWebViewForMode(
                        webView = webView,
                        fullscreen = false
                    )

                    Log.d(
                        TAG,
                        "Initial inline HTML"
                    )

                    webView.loadDataWithBaseURL(
                        null,
                        makeHtmlResponsive(
                            htmlContent
                        ),
                        "text/html",
                        "UTF-8",
                        null
                    )
                }

                else -> {

                    Log.w(
                        TAG,
                        "HTML source is empty"
                    )
                }
            }

            root.addView(
                webView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )

            val backButton =
                createBackButton(
                    context = context,
                    onClick = {
                        onExitHtmlFullscreen()
                    }
                )

            val backParams =
                FrameLayout.LayoutParams(
                    dp(
                        context,
                        116
                    ),
                    dp(
                        context,
                        92
                    )
                )

            backParams.gravity =
                Gravity.BOTTOM or
                        Gravity.START

            backParams.leftMargin =
                dp(
                    context,
                    20
                )

            backParams.bottomMargin =
                dp(
                    context,
                    20
                )

            root.addView(
                backButton,
                backParams
            )

            backButton.visibility =
                if (
                    isHtmlFullscreen
                ) {

                    View.VISIBLE

                } else {

                    View.GONE
                }

            val previousButton =
                createFlipbookNavigationButton(
                    context = context,
                    symbol = "‹",
                    description = "Halaman sebelumnya",
                    onClick = {
                        simulateFlipbookTap(
                            webView = webView,
                            isNext = false
                        )
                    }
                )

            val previousParams =
                FrameLayout.LayoutParams(
                    dp(context, 76),
                    dp(context, 116)
                )

            previousParams.gravity =
                Gravity.CENTER_VERTICAL or Gravity.START

            previousParams.leftMargin =
                dp(context, 0)

            root.addView(
                previousButton,
                previousParams
            )

            val nextButton =
                createFlipbookNavigationButton(
                    context = context,
                    symbol = "›",
                    description = "Halaman berikutnya",
                    onClick = {
                        simulateFlipbookTap(
                            webView = webView,
                            isNext = true
                        )
                    }
                )

            val nextParams =
                FrameLayout.LayoutParams(
                    dp(context, 76),
                    dp(context, 116)
                )

            nextParams.gravity =
                Gravity.CENTER_VERTICAL or Gravity.END

            nextParams.rightMargin =
                dp(context, 0)

            root.addView(
                nextButton,
                nextParams
            )

            val navigationVisibility =
                if (
                    isHtmlFullscreen &&
                    isRakBukuFullscreen
                ) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            previousButton.visibility =
                navigationVisibility

            nextButton.visibility =
                navigationVisibility

            root
        },

        update = { root ->

            val webView =
                webViewHolder.webView

            if (webView != null) {

                webViewHolder.isFullscreen = isHtmlFullscreen

                webViewHolder.navigationUrl = navigationUrl

                webViewHolder.isRakBukuFullscreen = isRakBukuFullscreen

                configureWebViewForMode(
                    webView = webView,
                    fullscreen = isHtmlFullscreen
                )
            }

            val backButton =
                root.findViewWithTag<View>(
                    BACK_BUTTON_TAG
                )

            if (backButton != null) {

                backButton.visibility =
                    if (
                        isHtmlFullscreen
                    ) {

                        View.VISIBLE

                    } else {

                        View.GONE
                    }
            }

            val previousButton =
                root.findViewWithTag<View>(
                    FLIPBOOK_PREVIOUS_BUTTON_TAG
                )

            val nextButton =
                root.findViewWithTag<View>(
                    FLIPBOOK_NEXT_BUTTON_TAG
                )

            val navigationVisibility =
                if (
                    isHtmlFullscreen &&
                    webViewHolder.isRakBukuFullscreen
                ) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            previousButton?.visibility = navigationVisibility
            nextButton?.visibility = navigationVisibility

            Log.d(
                TAG,
                "AndroidView navigation update: " +
                        "fullscreen=$isHtmlFullscreen, " +
                        "rakBuku=${webViewHolder.isRakBukuFullscreen}, " +
                        "previousFound=${previousButton != null}, " +
                        "nextFound=${nextButton != null}, " +
                        "visibility=$navigationVisibility"
            )
        }
    )

    DisposableEffect(Unit) {

        onDispose {

            webViewHolder.webView?.let { webView ->

                try {

                    webView.stopLoading()

                    webView.onUserTouch =
                        null

                    webView.loadUrl(
                        "about:blank"
                    )

                    webView.clearHistory()
                    webView.removeAllViews()
                    webView.destroy()

                } catch (
                    e: Exception
                ) {

                    Log.e(
                        TAG,
                        "Error destroying WebView",
                        e
                    )
                }
            }

            webViewHolder.webView =
                null
        }
    }
}

@Suppress("DEPRECATION")
private fun configureWebViewForMode(
    webView: WebView,
    fullscreen: Boolean
) {

    webView.settings.apply {

        javaScriptEnabled =
            true

        javaScriptCanOpenWindowsAutomatically =
            true

        domStorageEnabled =
            true

        databaseEnabled =
            true

        mediaPlaybackRequiresUserGesture =
            false

        useWideViewPort =
            true

        loadWithOverviewMode =
            true

        setSupportZoom(
            false
        )

        builtInZoomControls =
            false

        displayZoomControls =
            false

        textZoom =
            100

        layoutAlgorithm =
            WebSettings.LayoutAlgorithm.NORMAL

        cacheMode =
            WebSettings.LOAD_DEFAULT

        loadsImagesAutomatically =
            true

        blockNetworkImage =
            false

        allowFileAccess =
            true

        allowContentAccess =
            true

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.LOLLIPOP
        ) {

            mixedContentMode =
                WebSettings
                    .MIXED_CONTENT_ALWAYS_ALLOW
        }

        setSupportMultipleWindows(
            false
        )

        setGeolocationEnabled(
            true
        )

        try {

            userAgentString =
                WebSettings.getDefaultUserAgent(
                    webView.context
                )

        } catch (
            e: Exception
        ) {

            Log.w(
                TAG,
                "Unable to set default User-Agent",
                e
            )
        }

        defaultFontSize =
            16
        defaultFixedFontSize =
            13
        minimumFontSize =
            1
        minimumLogicalFontSize =
            1
    }

    if (
        Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.JELLY_BEAN
    ) {

        @Suppress("DEPRECATION")
        webView.settings
            .allowFileAccessFromFileURLs =
            true

        @Suppress("DEPRECATION")
        webView.settings
            .allowUniversalAccessFromFileURLs =
            true
    }

    webView.setInitialScale(
        0
    )

    try {

        val cookieManager =
            CookieManager.getInstance()

        cookieManager.setAcceptCookie(
            true
        )

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.LOLLIPOP
        ) {

            cookieManager.setAcceptThirdPartyCookies(
                webView,
                true
            )
        }

    } catch (
        e: Exception
    ) {

        Log.w(
            TAG,
            "Cookie configuration failed",
            e
        )
    }

    webView.setBackgroundColor(
        Color.WHITE
    )

    Log.d(
        TAG,
        "WebView configured: " +
                if (
                    fullscreen
                ) {
                    "FULLSCREEN"
                } else {
                    "SPOT"
                } +
                " | Android API=" +
                Build.VERSION.SDK_INT +
                " | wideViewport=true" +
                " | overview=true" +
                " | initialScale=0"
    )
}

private fun applyBookRackCompactIfDetected(
    webView: WebView,
    fullscreen: Boolean
) {
    if (fullscreen) {
        return
    }

    val script =
        """
        (function() {
            try {

                var rack = document.querySelector(
                    '#book_list #grid'
                );

                var items = document.querySelectorAll(
                    '#book_list #grid > .book-item'
                );

                if (!rack || !items || items.length === 0) {
                    return;
                }
                
                rack.style.setProperty(
                    'padding-top',
                    '25px',
                    'important'
                );

                console.log(
                    'DPR KIOSK BOOK RACK DETECTED:',
                    'items=', items.length,
                    'viewport=',
                    window.innerWidth + 'x' + window.innerHeight
                );

                var styleId =
                    '__dpr_kiosk_book_rack_force_compact';

                var style =
                    document.getElementById(styleId);

                if (!style) {

                    style = document.createElement('style');
                    style.id = styleId;
                    style.type = 'text/css';

                    style.textContent = `

                        #book_list {
                            width: 100% !important;
                            max-width: 100% !important;
                            height: auto !important;
                            min-height: 0 !important;
                            max-height: none !important;
                            overflow: hidden !important;
                        }

                        #book_list #grid {
                            display: block !important;
                            position: relative !important;
                            width: 100% !important;
                            height: auto !important;
                            min-height: 0 !important;
                            max-height: none !important;
                            margin: 0 !important;
                            padding: 25px 0 0 0 !important;
                            overflow: hidden !important;
                        }

                        #book_list #grid > .book-item {
                            display: block !important;
                            position: relative !important;
                            top: auto !important;
                            left: auto !important;
                            right: auto !important;
                            bottom: auto !important;
                            transform: none !important;
                            -webkit-transform: none !important;
                            opacity: 1 !important;
                            visibility: visible !important;
                            float: none !important;
                            clear: both !important;
                            box-sizing: border-box !important;
                            width: 100% !important;
                            max-width: 100% !important;
                            min-width: 0 !important;
                            height: 250px !important;
                            min-height: 250px !important;
                            max-height: 250px !important;
                            margin: 5px 0 !important;
                            padding: 6px 8px !important;
                            overflow: hidden !important;
                        }

                        #book_list #grid > .book-item:after {
                            top: 8px !important;
                            right: 8px !important;
                            bottom: 0 !important;
                            left: 105px !important;
                            width: calc(100% - 125px) !important;
                            height: 270px !important;
                            border-radius: 7px !important;
                        }

                        #book_list #grid > .book-item .bk-img {
                            display: block !important;
                            box-sizing: border-box !important;
                            width: 155px !important;
                            height: 220px !important;
                            margin: 0 !important;
                            padding: 0 10px 0 0 !important;
                            float: left !important;
                            overflow: visible !important;
                        }

                        #book_list #grid > .book-item .bk-wrapper,
                        #book_list #grid > .book-item .bk-img .bk-wrapper {
                            width: 145px !important;
                            height: 210px !important;
                            margin: 0 !important;
                            padding: 0 !important;
                            perspective: 700px !important;
                            -webkit-perspective: 700px !important;
                        }

                        #book_list #grid > .book-item .bk-book,
                        #book_list #grid > .book-item .bk-front,
                        #book_list #grid > .book-item .bk-back,
                        #book_list #grid > .book-item .bk-front > div {
                            width: 145px !important;
                            height: 210px !important;
                        }

                        #book_list #grid > .book-item .bk-cover {
                            width: 145px !important;
                            height: 210px !important;
                            overflow: hidden !important;
                        }

                        #book_list #grid > .book-item .bk-cover img {
                            display: block !important;
                            width: 145px !important;
                            height: 210px !important;
                            max-width: none !important;
                            max-height: none !important;
                            object-fit: cover !important;
                        }

                        #book_list #grid > .book-item .bk-left {
                            width: 18px !important;
                            height: 210px !important;
                            left: -9px !important;
                        }

                        #book_list #grid > .book-item .item-details {
                            display: block !important;
                            box-sizing: border-box !important;
                            width: calc(100% - 155px) !important;
                            height: 210px !important;
                            min-height: 210px !important;
                            max-height: 210px !important;
                            margin: 0 !important;
                            padding: 2px 8px 0 0 !important;
                            overflow: hidden !important;
                        }

                        #book_list #grid > .book-item .item-details h3,
                        #book_list #grid > .book-item .book-item_title {

                            display: block !important;
                            box-sizing: border-box !important;
                            width: 100% !important;
                            height: 30px !important;
                            max-height: 30px !important;
                            margin: 0 0 5px 0 !important;
                            padding: 0 !important;
                            font-size: 20px !important;
                            line-height: 30px !important;
                            white-space: nowrap !important;
                            overflow: hidden !important;
                            text-overflow: ellipsis !important;
                        }

                        #book_list #grid > .book-item .item-details p {

                            margin: 3px 0 !important;
                            padding: 0 !important;

                            font-size: 12px !important;
                            line-height: 16px !important;
                        }

                        #book_list #grid > .book-item .item-details p.author {

                            display: block !important;
                            height: 16px !important;
                            max-height: 16px !important;
                            line-height: 16px !important;
                            white-space: nowrap !important;
                            overflow: hidden !important;
                            text-overflow: ellipsis !important;
                        }

                        #book_list #grid > .book-item .item-details p:not(.author) {

                            display: -webkit-box !important;
                            -webkit-box-orient: vertical !important;
                            -webkit-line-clamp: 4 !important;
                            height: 64px !important;
                            max-height: 64px !important;
                            line-height: 16px !important;
                            overflow: hidden !important;
                            text-overflow: ellipsis !important;
                        }

                        #book_list #grid > .book-item a.button,
                        #book_list #grid > .book-item .button {

                            display: inline-block !important;
                            box-sizing: border-box !important;
                            height: 32px !important;
                            min-height: 32px !important;
                            margin: 8px 0 0 0 !important;
                            padding: 6px 14px !important;
                            font-size: 12px !important;
                            line-height: 20px !important;
                        }

                    `;

                    document.head.appendChild(style);
                }

                for (var i = 0; i < items.length; i++) {

                    var item = items[i];

                    item.style.setProperty(
                        'position',
                        'relative',
                        'important'
                    );

                    item.style.setProperty(
                        'top',
                        'auto',
                        'important'
                    );

                    item.style.setProperty(
                        'left',
                        'auto',
                        'important'
                    );

                    item.style.setProperty(
                        'right',
                        'auto',
                        'important'
                    );

                    item.style.setProperty(
                        'bottom',
                        'auto',
                        'important'
                    );

                    item.style.setProperty(
                        'transform',
                        'none',
                        'important'
                    );

                    item.style.setProperty(
                        '-webkit-transform',
                        'none',
                        'important'
                    );

                    item.style.setProperty(
                        'width',
                        '100%',
                        'important'
                    );

                    item.style.setProperty(
                        'height',
                        '250px',
                        'important'
                    );

                    item.style.setProperty(
                        'min-height',
                        '250px',
                        'important'
                    );

                    item.style.setProperty(
                        'max-height',
                        '250px',
                        'important'
                    );

                    item.style.setProperty(
                        'margin-top',
                        '5px',
                        'important'
                    );

                    item.style.setProperty(
                        'margin-bottom',
                        '5px',
                        'important'
                    );
                }

                rack.style.setProperty(
                    'height',
                    'auto',
                    'important'
                );

                rack.style.setProperty(
                    'min-height',
                    '0',
                    'important'
                );

                rack.style.setProperty(
                    'display',
                    'block',
                    'important'
                );

                console.log(
                    'DPR KIOSK BOOK RACK 4-BOOK MODE:',
                    'items=', items.length,
                    'cardHeight=', 250,
                    'firstHeight=',
                    items[0]
                        ? items[0].getBoundingClientRect().height
                        : 0
                );

            } catch (error) {

                console.log(
                    'DPR KIOSK BOOK RACK 4-BOOK ERROR:',
                    error
                );
            }

        })();
        """.trimIndent()

    try {

        webView.evaluateJavascript(
            script,
            null
        )

        Log.d(
            TAG,
            "Book rack compact 4-book detector executed"
        )

    } catch (e: Exception) {

        Log.e(
            TAG,
            "Failed to execute 4-book rack compact detector",
            e
        )
    }
}

private fun isEmediaBookRackUrl(url: String?): Boolean {
    return !url.isNullOrBlank() &&
            url.trim().lowercase().let {
                it.startsWith("http://") || it.startsWith("https://")
            } &&
            url.lowercase().contains("emedia.dpr.go.id")
}

private fun revealEmediaWhenBookRackReady(webView: WebView) {
    val maxAttempts = 100 // 100 x 100 ms = maksimal sekitar 10 detik.

    fun checkReady(attempt: Int) {
        if (!webView.isAttachedToWindow) return

        webView.evaluateJavascript(
            "Boolean(window.__dprBookRackReady)",
        ) { result ->
            if (result == "true") {
                webView.post {
                    webView.alpha = 1f
                    Log.d(
                        "KioskHtmlRenderer",
                        "E-Media Rak Buku ready; WebView displayed"
                    )
                }
            } else if (attempt >= maxAttempts) {
                webView.post {
                    webView.alpha = 1f
                    Log.w(
                        "KioskHtmlRenderer",
                        "E-Media book rack readiness timeout; displaying page"
                    )
                }
            } else {
                webView.postDelayed(
                    { checkReady(attempt + 1) },
                    100L
                )
            }
        }
    }

    checkReady(0)
}

private fun applyUniversalHtmlResponsive(
    webView: WebView,
    url: String?,
    fullscreen: Boolean
) {
    /*
     * ============================================================
     * FULLSCREEN PROTECTION
     * ============================================================
     *
     * Website fullscreen tidak boleh diubah oleh adapter Spot.
     */
    if (fullscreen) {
        Log.d(
            TAG,
            "Universal responsive skipped: fullscreen"
        )
        return
    }

    /*
     * ============================================================
     * RESPONSIVE ENGINE
     * ============================================================
     *
     * Berlaku untuk seluruh HTML di Spot.
     *
     * Adapter Rak Buku hanya aktif apabila struktur:
     *
     * #book_list
     *    #grid
     *       .book-item
     *
     * benar-benar ditemukan.
     */
    val script = """
        (function() {

            try {

                var root = document.documentElement;
                var body = document.body;

                if (!root || !body) {
                    return;
                }

                /* =================================================
                 * 1. VIEWPORT
                 * ================================================= */

                var viewport = document.querySelector(
                    'meta[name="viewport"]'
                );

                if (!viewport && document.head) {

                    viewport = document.createElement('meta');

                    viewport.name = 'viewport';

                    viewport.content =
                        'width=device-width, initial-scale=1.0';

                    document.head.appendChild(viewport);
                }

                /* =================================================
                 * 2. GENERAL RESPONSIVE MEDIA
                 * =================================================
                 *
                 * Tidak mengubah struktur website eksternal.
                 */

                var generalStyleId =
                    '__dpr_universal_responsive';

                if (!document.getElementById(generalStyleId)) {

                    var generalStyle =
                        document.createElement('style');

                    generalStyle.id = generalStyleId;

                    generalStyle.type = 'text/css';

                    generalStyle.textContent =

                        'img, video, canvas, svg {' +
                            'max-width:100%;' +
                            'box-sizing:border-box;' +
                        '}' +

                        'iframe {' +
                            'max-width:100%;' +
                        '}' +

                        'pre {' +
                            'max-width:100%;' +
                            'overflow-x:auto;' +
                        '}';

                    (document.head || root).appendChild(
                        generalStyle
                    );
                }

                /* =================================================
                 * 3. UKURAN WEBVIEW AKTUAL
                 * =================================================
                 *
                 * Menggunakan CSS viewport.
                 *
                 * Tidak menggunakan ukuran layar Android secara
                 * langsung.
                 *
                 * Dengan demikian adapter mengikuti ukuran Spot.
                 */

                function getSpotSize() {

                    var width =
                        root.clientWidth ||
                        window.innerWidth ||
                        0;

                    var height =
                        root.clientHeight ||
                        window.innerHeight ||
                        0;

                    return {

                        width: Math.max(1, width),

                        height: Math.max(1, height)

                    };
                }

                /* =================================================
                 * 4. BOOK RACK DETECTION
                 * ================================================= */

                function getBookRack() {

                    var rack = document.querySelector(
                        '#book_list #grid'
                    );

                    var items = document.querySelectorAll(
                        '#book_list #grid > .book-item'
                    );

                    if (
                        !rack ||
                        !items ||
                        items.length === 0
                    ) {
                        return null;
                    }

                    return {

                        rack: rack,

                        items: items

                    };
                }

                /* =================================================
                 * 5. BOOK RACK RESPONSIVE ADAPTER
                 * =================================================
                 *
                 * Maksimal 4 buku.
                 *
                 * Semua ukuran mengikuti tinggi dan lebar Spot.
                 */

                function applyBookRackAdapter() {
                    var result = getBookRack();
                    if (!result) {
                        return false;
                    }
                    var rack = result.rack;
                    var items = result.items;
                    var spot = getSpotSize();
                    var totalBooks = items.length;
                    var visibleCount = Math.min(
                        totalBooks,
                        4
                    );

                    if (
                        spot.width <= 0 ||
                        spot.height <= 0 ||
                        visibleCount <= 0
                    ) {
                        return false;
                    }

                    var topPadding = Math.min(
                        12,
                        spot.height * 0.012
                    );

                    var bottomPadding = Math.min(
                        8,
                        spot.height * 0.008
                    );

                    var cardGap = Math.min(
                        8,
                        spot.height * 0.008
                    );

                    var cardPadding = Math.max(
                        3,
                        Math.min(
                            8,
                            spot.width * 0.012
                        )
                    );

                    var totalGap =
                        Math.max(
                            0,
                            (visibleCount - 1) * cardGap
                        );

                    var availableHeight =
                        spot.height -
                        topPadding -
                        bottomPadding -
                        totalGap;

                    var cardHeight =
                        availableHeight / visibleCount;

                    cardHeight = Math.max(
                        1,
                        cardHeight
                    );

                    var coverHeight = Math.max(
                        1,
                        cardHeight - (cardPadding * 2)
                    );

                    var coverWidth = Math.min(

                        coverHeight * 0.69,

                        spot.width * 0.34

                    );

                    coverWidth = Math.max(
                        1,
                        coverWidth
                    );

                    var titleFont = Math.max(

                        8,

                        Math.min(

                            20,

                            Math.min(

                                cardHeight * 0.075,

                                spot.width * 0.038

                            )

                        )

                    );

                    var detailFont = Math.max(

                        7,

                        Math.min(

                            14,

                            titleFont * 0.62

                        )

                    );

                    var titleLineHeight =
                        titleFont * 1.25;

                    var detailLineHeight =
                        detailFont * 1.3;

                    var buttonHeight = Math.max(

                        18,

                        Math.min(
                            34,
                            cardHeight * 0.14
                        )

                    );

                    var styleId =
                        '__dpr_dynamic_book_rack';

                    var style =
                        document.getElementById(styleId);

                    if (!style) {

                        style =
                            document.createElement('style');

                        style.id = styleId;

                        style.type = 'text/css';

                        style.textContent = `

                            #book_list {

                                display: block !important;
                                width: 100% !important;
                                max-width: 100% !important;
                                height: auto !important;
                                min-height: 0 !important;
                                overflow: hidden !important;
                                box-sizing: border-box !important;

                            }


                            #book_list #grid {

                                display: block !important;
                                position: relative !important;
                                width: 100% !important;
                                max-width: 100% !important;
                                height: auto !important;
                                min-height: 0 !important;
                                margin: 0 !important;
                                padding:
                                    var(--dpr-rack-top)
                                    0
                                    var(--dpr-rack-bottom)
                                    0 !important;

                                overflow: hidden !important;
                                box-sizing: border-box !important;

                            }

                            #book_list #grid > .book-item {

                                display: flex !important;
                                flex-direction: row !important;
                                align-items: center !important;
                                position: relative !important;
                                top: auto !important;
                                left: auto !important;
                                right: auto !important;
                                bottom: auto !important;
                                transform: none !important;
                                -webkit-transform: none !important;
                                float: none !important;
                                clear: both !important;
                                width: 100% !important;
                                max-width: 100% !important;
                                min-width: 0 !important;

                                height:
                                    var(--dpr-card-height) !important;

                                min-height:
                                    var(--dpr-card-height) !important;

                                max-height:
                                    var(--dpr-card-height) !important;

                                margin:
                                    0 0 var(--dpr-card-gap) 0 !important;

                                padding:
                                    var(--dpr-card-padding) !important;

                                box-sizing: border-box !important;

                                overflow: hidden !important;

                            }

                            #book_list #grid > .book-item .bk-img {

                                display: block !important;
                                position: relative !important;
                                float: none !important;
                                flex: 0 0 var(--dpr-cover-width) !important;
                                width:
                                    var(--dpr-cover-width) !important;
                                height:
                                    var(--dpr-cover-height) !important;
                                min-width:
                                    var(--dpr-cover-width) !important;
                                max-width:
                                    var(--dpr-cover-width) !important;
                                margin: 0 !important;
                                padding: 0 !important;
                                overflow: visible !important;
                                box-sizing: border-box !important;

                            }

                            #book_list #grid > .book-item .bk-wrapper,
                            #book_list #grid > .book-item .bk-book,
                            #book_list #grid > .book-item .bk-front,
                            #book_list #grid > .book-item .bk-back,
                            #book_list #grid > .book-item .bk-front > div,
                            #book_list #grid > .book-item .bk-cover {
                                width:
                                    var(--dpr-cover-width) !important;

                                height:
                                    var(--dpr-cover-height) !important;

                                max-width: none !important;

                                max-height: none !important;

                            }

                            #book_list #grid > .book-item .bk-cover img {
                                display: block !important;
                                width: 100% !important;
                                height: 100% !important;
                                max-width: none !important;
                                max-height: none !important;
                                object-fit: cover !important;

                            }

                            #book_list #grid > .book-item .bk-left {

                                height:
                                    var(--dpr-cover-height) !important;

                            }

                            #book_list #grid > .book-item .item-details {
                                display: block !important;
                                flex: 1 1 0 !important;
                                width: auto !important;
                                min-width: 0 !important;
                                height:
                                    var(--dpr-cover-height) !important;
                                min-height: 0 !important;
                                max-height:
                                    var(--dpr-cover-height) !important;
                                margin: 0 !important;
                                padding:
                                    0 0 0 var(--dpr-details-gap) !important;
                                overflow: hidden !important;
                                box-sizing: border-box !important;

                            }

                            #book_list #grid > .book-item .item-details h3,
                            #book_list #grid > .book-item .book-item_title {
                                display: block !important;
                                width: 100% !important;
                                max-width: 100% !important;
                                height: auto !important;
                                max-height:
                                    var(--dpr-title-line-height) !important;
                                margin: 0 0 4px 0 !important;
                                padding: 0 !important;
                                font-size:
                                    var(--dpr-title-font) !important;
                                line-height:
                                    var(--dpr-title-line-height) !important;
                                white-space: nowrap !important;
                                overflow: hidden !important;
                                text-overflow: ellipsis !important;
                                box-sizing: border-box !important;

                            }

                            #book_list #grid > .book-item .item-details p {
                                margin: 2px 0 !important;
                                padding: 0 !important;
                                font-size:
                                    var(--dpr-detail-font) !important;
                                line-height:
                                    var(--dpr-detail-line-height) !important;
                                overflow: hidden !important;
                                box-sizing: border-box !important;
                            }

                            #book_list #grid > .book-item .item-details p.author {
                                display: block !important;
                                max-height:
                                    var(--dpr-detail-line-height) !important;
                                white-space: nowrap !important;
                                overflow: hidden !important;
                                text-overflow: ellipsis !important;
                            }

                            #book_list #grid > .book-item .item-details p:not(.author) {
                                display: -webkit-box !important;
                                -webkit-box-orient: vertical !important;
                                -webkit-line-clamp: 2 !important;
                                max-height:
                                    var(--dpr-detail-two-lines) !important;
                                overflow: hidden !important;

                            }

                            #book_list #grid > .book-item a.button,
                            #book_list #grid > .book-item .button {
                                display: inline-block !important;
                                box-sizing: border-box !important;
                                max-width: 100% !important;
                                height:
                                    var(--dpr-button-height) !important;
                                min-height:
                                    var(--dpr-button-height) !important;
                                margin: 4px 0 0 0 !important;
                                padding: 2px 10px !important;
                                font-size:
                                    var(--dpr-detail-font) !important;
                                line-height:
                                    var(--dpr-button-height) !important;
                                overflow: hidden !important;

                            }

                            #book_list #grid > .small-12,
                            #book_list #grid > .medium-12,
                            #book_list #grid > .columns {
                                width: 100% !important;
                                max-width: 100% !important;

                            }
                        `;
                        
                        (document.head || root).appendChild(
                            style
                        );
                    }

                    root.style.setProperty(
                        '--dpr-rack-top',
                        topPadding + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-rack-bottom',
                        bottomPadding + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-card-height',
                        cardHeight + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-card-gap',
                        cardGap + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-card-padding',
                        cardPadding + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-cover-height',
                        coverHeight + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-cover-width',
                        coverWidth + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-details-gap',
                        Math.max(3, cardPadding * 0.7) + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-title-font',
                        titleFont + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-detail-font',
                        detailFont + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-title-line-height',
                        titleLineHeight + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-detail-line-height',
                        (detailLineHeight * 2) + 'px'
                    );

                    root.style.setProperty(
                        '--dpr-button-height',
                        buttonHeight + 'px'
                    );
                    
                    for (
                        var i = 0;
                        i < totalBooks;
                        i++
                    ) {

                        items[i].style.setProperty(
                            'display',
                            'flex',
                            'important'
                        );

                    }
                    
                    window.__dprBookRackReady = true;

                    console.log(
                        'DPR BOOK RACK RESPONSIVE:',
                        'spot=' +
                            spot.width + 'x' + spot.height,
                        'books=' + visibleCount,
                        'cardHeight=' + cardHeight,
                        'cover=' +
                            coverWidth + 'x' + coverHeight,
                        'titleFont=' + titleFont
                    );

                    return true;
                }

                var applyQueued = false;

                function applyResponsive() {

                    if (applyQueued) {
                        return;
                    }

                    applyQueued = true;

                    var schedule =
                        window.requestAnimationFrame ||
                        function(callback) {
                            return window.setTimeout(callback, 16);
                        };

                    schedule(function() {

                        applyQueued = false;

                        applyBookRackAdapter();

                    });
                }

                if (!window.__dprResponsiveInitialized) {
                    window.__dprResponsiveInitialized = true;
                    window.addEventListener(
                        'resize',
                        applyResponsive
                    );

                    window.addEventListener(
                        'orientationchange',
                        applyResponsive
                    );

                    if (window.visualViewport) {
                        window.visualViewport.addEventListener(
                            'resize',
                            applyResponsive
                        );

                    }

                    if (window.MutationObserver) {
                        window.__dprResponsiveMutationObserver =
                            new MutationObserver(function() {

                                applyResponsive();

                            });

                        window.__dprResponsiveMutationObserver.observe(
                            body,
                            {
                                childList: true,
                                subtree: true
                            }
                        );

                    }

                    if (window.ResizeObserver) {

                        window.__dprResponsiveResizeObserver =
                            new ResizeObserver(function() {

                                applyResponsive();

                            });

                        window.__dprResponsiveResizeObserver.observe(
                            root
                        );

                        window.__dprResponsiveResizeObserver.observe(
                            body
                        );

                    }

                }

                window.__dprBookRackReady = false;
                applyResponsive();
                console.log(
                    'DPR UNIVERSAL HTML RESPONSIVE ACTIVE:',
                    location.href,
                    getSpotSize().width + 'x' +
                    getSpotSize().height
                );

            } catch (error) {

                console.log(
                    'DPR UNIVERSAL HTML RESPONSIVE ERROR:',
                    error
                );

            }

        })();
    """.trimIndent()

    try {

        webView.evaluateJavascript(
            script,
            null
        )

        Log.d(
            TAG,
            "Universal HTML Responsive Engine executed: $url"
        )

    } catch (e: Exception) {

        Log.e(
            TAG,
            "Universal HTML Responsive Engine failed",
            e
        )
    }
}

private fun normalizeExternalViewport(
    webView: WebView,
    url: String?,
    fullscreen: Boolean
) {

    if (url.isNullOrBlank()) {
        return
    }

    val lowerUrl =
        url.trim().lowercase()

    if (
        !lowerUrl.startsWith("http://") &&
        !lowerUrl.startsWith("https://")
    ) {
        return
    }
    val isEmedia =
        lowerUrl.contains("emedia.dpr.go.id")

    if (!isEmedia || fullscreen) {
        inspectExternalViewport(
            webView = webView,
            url = url
        )
        return
    }

    val javascript =
        """
        (function() {
            try {
                var viewport = document.querySelector(
                    'meta[name="viewport"]'
                );

                console.log(
                    'DPR KIOSK E-Media Spot viewport:',
                    window.innerWidth + 'x' + window.innerHeight,
                    'dpr=', window.devicePixelRatio,
                    'viewport=', viewport
                        ? viewport.getAttribute('content')
                        : '(none)'
                );

                var styleId = '__dpr_kiosk_emedia_book_compact';
                var style = document.getElementById(styleId);

                if (!style) {
                    style = document.createElement('style');
                    style.id = styleId;
                    style.type = 'text/css';

                    style.textContent = `

                        #grid > .book-item {
                            box-sizing: border-box !important;
                            margin: 5px 0 !important;
                            padding: 8px !important;
                            min-height: 124px !important;
                            height: 124px !important;
                            overflow: visible !important;
                        }

                        #grid > .book-item:after {
                            top: 0 !important;
                            right: 8px !important;
                            width: calc(100% - 58px) !important;
                            height: 100% !important;
                            border-radius: 5px !important;
                        }

                        #grid > .book-item .bk-img {
                            width: 83px !important;
                            height: 108px !important;
                            padding-right: 8px !important;
                            margin: 0 !important;
                            overflow: visible !important;
                        }

                        #grid > .book-item .bk-img .bk-wrapper {
                            width: 75px !important;
                            height: 108px !important;
                            margin: 0 !important;
                            padding: 0 !important;
                            perspective: 700px !important;
                            -webkit-perspective: 700px !important;
                        }

                        #grid > .book-item .bk-img .bk-book {
                            width: 75px !important;
                            height: 108px !important;
                        }

                        #grid > .book-item .bk-img .bk-front,
                        #grid > .book-item .bk-img .bk-back,
                        #grid > .book-item .bk-img .bk-front > div {
                            width: 75px !important;
                            height: 108px !important;
                        }

                        #grid > .book-item .bk-img .bk-left {
                            width: 20px !important;
                            height: 108px !important;
                            left: -10px !important;
                        }

                        #grid > .book-item .bk-img .bk-left h2 {
                            width: 108px !important;
                            height: 20px !important;
                            transform: rotate(90deg) translateY(-20px) !important;
                            -webkit-transform: rotate(90deg) translateY(-20px) !important;
                        }

                        #grid > .book-item .bk-img .bk-cover img {
                            width: 75px !important;
                            height: 108px !important;
                            max-width: none !important;
                            object-fit: cover !important;
                        }

                        #grid > .book-item .item-details {
                            box-sizing: border-box !important;
                            padding: 0 8px 0 0 !important;
                            margin: 0 !important;
                            min-height: 108px !important;
                            height: 108px !important;
                            overflow: hidden !important;
                        }

                        #grid > .book-item .item-details h3,
                        #grid > .book-item .book-item_title {
                            margin: 1px 0 4px 0 !important;
                            padding: 0 !important;
                            font-size: 15px !important;
                            line-height: 18px !important;
                            height: 18px !important;
                            max-height: 18px !important;
                            letter-spacing: -0.3px !important;
                            white-space: nowrap !important;
                            overflow: hidden !important;
                            text-overflow: ellipsis !important;
                        }

                        #grid > .book-item .item-details p {
                            margin: 2px 0 !important;
                            padding: 0 !important;
                            font-size: 9px !important;
                            line-height: 12px !important;
                            height: auto !important;
                            max-height: 36px !important;
                            overflow: hidden !important;
                        }

                        #grid > .book-item .item-details p.author {
                            margin: 0 0 3px 0 !important;
                            font-size: 9px !important;
                            line-height: 11px !important;
                            height: 11px !important;
                            max-height: 11px !important;
                            white-space: nowrap !important;
                            overflow: hidden !important;
                            text-overflow: ellipsis !important;
                        }

                        #grid > .book-item .item-details p:not(.author) {
                            display: -webkit-box !important;
                            -webkit-box-orient: vertical !important;
                            -webkit-line-clamp: 3 !important;
                            font-size: 9px !important;
                            line-height: 12px !important;
                            height: 36px !important;
                            max-height: 36px !important;
                            overflow: hidden !important;
                        }
                        
                        #grid > .book-item .item-details a.button,
                        #grid > .book-item a.button {
                            display: inline-block !important;
                            margin: 3px 0 0 0 !important;
                            padding: 4px 9px !important;
                            min-height: 24px !important;
                            height: 24px !important;
                            font-size: 9px !important;
                            line-height: 16px !important;
                            border-radius: 2px !important;
                            box-sizing: border-box !important;
                        }

                        #book_list #grid {
                            box-sizing: border-box !important;
                            margin: 0 !important;
                            padding-left: 0 !important;
                            padding-right: 0 !important;
                        }

                        #book_list #grid > .book-item {
                            box-sizing: border-box !important;
                        }
                        
                        #book_list #grid > .book-item,
                        #book_list #grid > .book-item p,
                        #book_list #grid > .book-item a,
                        #book_list #grid > .book-item h3 {
                            font-family: 'Lato', 'Helvetica Neue', Helvetica, Arial, sans-serif !important;
                        }

                    `;

                    document.head.appendChild(style);
                }

                function updateBookLayout() {
                    try {
                        if (
                            window.book_list &&
                            window.book_list.shuffle
                        ) {
                            if (
                                typeof window.book_list.shuffle.update === 'function'
                            ) {
                                window.book_list.shuffle.update();
                            }

                            if (
                                typeof window.book_list.shuffle.layout === 'function'
                            ) {
                                window.book_list.shuffle.layout();
                            }
                        }
                    } catch (shuffleError) {
                        console.log(
                            'DPR KIOSK Shuffle update error:',
                            shuffleError
                        );
                    }
                }

                updateBookLayout();
                setTimeout(updateBookLayout, 100);
                setTimeout(updateBookLayout, 300);
                setTimeout(updateBookLayout, 700);
                setTimeout(updateBookLayout, 1200);

                console.log(
                    'DPR KIOSK: E-Media compact book rack applied',
                    'items=',
                    document.querySelectorAll(
                        '#grid > .book-item'
                    ).length
                );

            } catch (error) {
                console.log(
                    'DPR KIOSK E-Media book rack error:',
                    error
                );
            }
        })();
        """.trimIndent()

    try {
        webView.evaluateJavascript(
            javascript,
            null
        )

        Log.d(
            TAG,
            "E-Media compact book rack injected: $url"
        )

    } catch (e: Exception) {
        Log.e(
            TAG,
            "Failed to inject E-Media compact book rack",
            e
        )
    }
}

private fun inspectExternalViewport(
    webView: WebView,
    url: String
) {

    val script =
        """
        (function() {
            try {
                var viewport = document.querySelector(
                    'meta[name="viewport"]'
                );

                console.log(
                    'DPR KIOSK external viewport report:',
                    'url=', location.href,
                    'inner=', window.innerWidth + 'x' + window.innerHeight,
                    'client=', document.documentElement
                        ? document.documentElement.clientWidth + 'x' +
                          document.documentElement.clientHeight
                        : 'n/a',
                    'devicePixelRatio=', window.devicePixelRatio,
                    'viewport=', viewport
                        ? viewport.getAttribute('content')
                        : '(none)'
                );
            } catch (e) {
                console.log(
                    'DPR KIOSK external viewport report error:',
                    e
                );
            }
        })();
        """.trimIndent()

    try {
        webView.evaluateJavascript(
            script,
            null
        )

        Log.d(
            TAG,
            "External viewport preserved: $url"
        )
    } catch (e: Exception) {
        Log.e(
            TAG,
            "Failed to inspect external viewport",
            e
        )
    }
}

private class WebViewHolder {

    var webView: TouchAwareWebView? = null
    var isFullscreen = false

    var navigationUrl: String? = null

    var isInlineHtml = false

    var isRakBukuFullscreen = false
}

private class TouchAwareWebView(
    context: Context
) : WebView(context) {

    var onUserTouch: (() -> Unit)? = null
    var userGestureInProgress = false
    private var downX = 0f
    private var downY = 0f
    private var moved = false
    private var lastUserGestureTime = 0L
    private var lastActivityCallbackTime = 0L

    private companion object {
        const val ACTIVITY_CALLBACK_INTERVAL_MS = 200L
        const val USER_GESTURE_WINDOW_MS = 1200L
    }

    private fun notifyUserActivity(
        force: Boolean = false
    ) {

        val now =
            SystemClock.uptimeMillis()

        if (
            force ||
            now - lastActivityCallbackTime >=
            ACTIVITY_CALLBACK_INTERVAL_MS
        ) {

            lastActivityCallbackTime =
                now

            onUserTouch?.invoke()
        }
    }

    fun hasRecentUserGesture():
            Boolean {

        val now = SystemClock.uptimeMillis()

        return (
                userGestureInProgress ||
                        (
                                now -
                                        lastUserGestureTime
                                        <=
                                        USER_GESTURE_WINDOW_MS
                                )
                )
    }

    override fun onTouchEvent(
        event: MotionEvent
    ): Boolean {

        when (
            event.actionMasked
        ) {

            MotionEvent.ACTION_DOWN -> {

                downX = event.x

                downY = event.y

                moved = false

                userGestureInProgress = true

                lastUserGestureTime = SystemClock.uptimeMillis()

                notifyUserActivity(
                    force = true
                )
            }

            MotionEvent.ACTION_MOVE -> {

                val dx =
                    abs(
                        event.x - downX
                    )

                val dy =
                    abs(
                        event.y - downY
                    )

                if (
                    dx > 20f ||
                    dy > 20f
                ) {

                    moved = true

                    lastUserGestureTime = SystemClock.uptimeMillis()

                    notifyUserActivity()
                }
            }

            MotionEvent.ACTION_UP -> {

                lastUserGestureTime = SystemClock.uptimeMillis()

                notifyUserActivity(
                    force = true
                )

                post {
                    userGestureInProgress =
                        false
                }
            }

            MotionEvent.ACTION_CANCEL -> {

                lastUserGestureTime = SystemClock.uptimeMillis()

                moved = true

                notifyUserActivity(
                    force = true
                )

                userGestureInProgress = false
            }
        }

        return super.onTouchEvent(
            event
        )
    }
}

private fun handleSpotNavigation(
    view: WebView,
    url: String,
    isUserGesture: Boolean,
    onHtmlNavigation:
        (String) -> Unit
): Boolean {

    val cleanUrl =
        url.trim()

    if (
        cleanUrl.isBlank()
    ) {
        return false
    }

    if (
        cleanUrl.startsWith(
            "javascript:",
            ignoreCase = true
        )
    ) {

        return false
    }

    if (
        cleanUrl.equals(
            "about:blank",
            ignoreCase = true
        )
    ) {

        return false
    }

    if (
        cleanUrl.startsWith(
            "data:",
            ignoreCase = true
        )
    ) {

        return false
    }

    val currentUrl =
        view.url
            ?.trim()
            ?.removeTrailingSlash()


    val destinationUrl =
        cleanUrl
            .removeTrailingSlash()


    if (
        !currentUrl.isNullOrBlank() &&
        currentUrl == destinationUrl
    ) {

        return false
    }

    if (
        !isUserGesture
    ) {

        Log.d(
            "KioskHtmlNavigation",
            "Automatic navigation allowed in Spot: $cleanUrl"
        )

        return false
    }

    Log.d(
        "KioskHtmlNavigation",
        "User navigation from Spot: $cleanUrl"
    )

    onHtmlNavigation(
        cleanUrl
    )

    return true
}

private fun makeHtmlResponsive(
    html: String
): String {

    val viewport =
        """
        <meta
            name="viewport"
            content="width=device-width,
                     initial-scale=1.0,
                     maximum-scale=1.0,
                     user-scalable=no"
        >
        """.trimIndent()

    val css =
        """
        <style>

            *,
            *::before,
            *::after {
                box-sizing: border-box;
            }

            html {
                width: 100%;
                max-width: 100%;
                overflow-x: hidden;
            }

            body {
                width: 100%;
                max-width: 100%;
                margin: 0;
                padding: 0;
                overflow-x: hidden;

                -webkit-text-size-adjust: 100%;
                text-size-adjust: 100%;
            }

            img {
                max-width: 100%;
                height: auto;
            }

            video {
                max-width: 100%;
                height: auto;
            }

            iframe {
                width: 100%;
                max-width: 100%;
                border: 0;
            }

            canvas {
                max-width: 100%;
            }

            svg {
                max-width: 100%;
            }

            table {
                max-width: 100%;
            }

        </style>
        """.trimIndent()

    val headRegex =
        Regex(
            "<head[^>]*>",
            RegexOption.IGNORE_CASE
        )

    val headMatch =
        headRegex.find(
            html
        )

    return if (
        headMatch != null
    ) {

        val replacement =
            headMatch.value +
                    "\n" +
                    viewport +
                    "\n" +
                    css

        html.replaceRange(
            headMatch.range,
            replacement
        )

    } else {

        """
        <!DOCTYPE html>
        <html>

        <head>
            $viewport
            $css
        </head>

        <body>
            $html
        </body>

        </html>
        """.trimIndent()
    }
}

private fun injectResponsiveRuntime(
    webView: WebView?
) {

    webView ?: return

    val script =
        """
        javascript:(function() {

            try {
            
                var viewport =
                    document.querySelector(
                        'meta[name="viewport"]'
                    );

                if (!viewport) {

                    viewport =
                        document.createElement(
                            'meta'
                        );

                    viewport.name =
                        'viewport';

                    if (document.head) {
                        document.head.appendChild(viewport);
                    }
                }

                if (viewport) {
                    viewport.content =
                        'width=device-width,' +
                        'initial-scale=1.0,' +
                        'maximum-scale=1.0,' +
                        'user-scalable=no';
                }

                if (document.documentElement) {
                    document.documentElement.style.width =
                        '100%';
                    document.documentElement.style.maxWidth =
                        '100%';
                    document.documentElement.style.overflowX =
                        'hidden';
                }

                if (document.body) {
                    document.body.style.width =
                        '100%';
                    document.body.style.maxWidth =
                        '100%';
                    document.body.style.marginLeft =
                        '0';
                    document.body.style.marginRight =
                        '0';
                    document.body.style.overflowX =
                        'hidden';
                    document.body.style.webkitTextSizeAdjust =
                        '100%';
                    document.body.style.textSizeAdjust =
                        '100%';
                }

                var compatStyle =
                    document.getElementById(
                        '__dpr_kiosk_compat'
                    );

                if (!compatStyle) {

                    compatStyle =
                        document.createElement('style');
                    compatStyle.id =
                        '__dpr_kiosk_compat';
                    compatStyle.type =
                        'text/css';
                    compatStyle.textContent = `
                        html {
                            width: 100% !important;
                            max-width: 100% !important;
                            overflow-x: hidden !important;
                        }

                        body {
                            width: 100% !important;
                            max-width: 100% !important;
                            overflow-x: hidden !important;
                            -webkit-text-size-adjust: 100% !important;
                            text-size-adjust: 100% !important;
                        }

                        img {
                            max-width: 100%;
                            height: auto;
                        }

                        video {
                            max-width: 100%;
                            height: auto;
                        }

                        iframe {
                            max-width: 100%;
                            border: 0;
                        }

                        canvas {
                            max-width: 100%;
                        }

                        table {
                            max-width: 100%;
                        }
                    `;

                    if (document.head) {
                        document.head.appendChild(compatStyle);
                    }
                }

                function isBookRackPresent() {
                    return !!(
                        document.querySelector(
                            '#book_list #grid'
                        ) &&
                        document.querySelector(
                            '#grid > .book-item'
                        )
                    );
                }

                function applyBookRackCompactStyle() {

                    if (!isBookRackPresent()) {
                        return false;
                    }

                    var bookStyle =
                        document.getElementById(
                            '__dpr_kiosk_book_rack_compact'
                        );

                    if (!bookStyle) {

                        bookStyle =
                            document.createElement('style');

                        bookStyle.id =
                            '__dpr_kiosk_book_rack_compact';

                        bookStyle.type =
                            'text/css';

                        bookStyle.textContent = `

                            #book_list {
                                width: 100% !important;
                                max-width: 100% !important;
                                overflow-x: hidden !important;
                            }

                            #book_list #grid {
                                width: 100% !important;
                                max-width: 100% !important;
                                margin: 0 !important;
                                padding: 0 !important;
                                overflow: visible !important;
                            }

                            #book_list #grid > .book-item {
                                box-sizing: border-box !important;
                                width: 100% !important;
                                max-width: 100% !important;
                                min-width: 0 !important;
                                float: none !important;
                                clear: both !important;
                                margin: 4px 0 !important;
                                padding: 6px 6px 6px 6px !important;
                                min-height: 116px !important;
                                height: 116px !important;
                                overflow: visible !important;
                            }

                            /* White card background from original HTML. */
                            #book_list #grid > .book-item:after {
                                top: 0 !important;
                                right: 4px !important;
                                width: calc(100% - 38px) !important;
                                height: 100% !important;
                                border-radius: 5px !important;
                            }

                            #book_list #grid > .book-item .bk-img {
                                box-sizing: border-box !important;
                                width: 82px !important;
                                height: 104px !important;
                                padding-right: 7px !important;
                                margin: 0 !important;
                                float: left !important;
                                overflow: visible !important;
                            }

                            #book_list #grid > .book-item .bk-wrapper {
                                width: 75px !important;
                                height: 108px !important;
                                margin: 0 !important;
                                padding: 0 !important;
                                perspective: 700px !important;
                                -webkit-perspective: 700px !important;
                            }

                            #book_list #grid > .book-item .bk-book {
                                width: 75px !important;
                                height: 108px !important;
                            }

                            #book_list #grid > .book-item .bk-front,
                            #book_list #grid > .book-item .bk-back,
                            #book_list #grid > .book-item .bk-front > div {
                                width: 75px !important;
                                height: 108px !important;
                            }

                            #book_list #grid > .book-item .bk-cover {
                                width: 75px !important;
                                height: 108px !important;
                                overflow: hidden !important;
                            }

                            #book_list #grid > .book-item .bk-cover img {
                                display: block !important;
                                width: 75px !important;
                                height: 108px !important;
                                max-width: none !important;
                                object-fit: cover !important;
                            }

                            #book_list #grid > .book-item .bk-left {
                                width: 16px !important;
                                height: 108px !important;
                                left: -8px !important;
                            }

                            #book_list #grid > .book-item .item-details {
                                box-sizing: border-box !important;
                                display: block !important;
                                margin: 0 !important;
                                padding: 0 7px 0 0 !important;
                                min-width: 0 !important;
                                min-height: 104px !important;
                                height: 104px !important;
                                overflow: hidden !important;
                            }

                            #book_list #grid > .book-item h3,
                            #book_list #grid > .book-item .book-item_title {
                                display: block !important;
                                width: 100% !important;
                                max-width: 100% !important;
                                box-sizing: border-box !important;
                                margin: 1px 0 3px 0 !important;
                                padding: 0 !important;
                                font-size: 14px !important;
                                line-height: 17px !important;
                                height: 17px !important;
                                max-height: 17px !important;
                                font-weight: 700 !important;
                                white-space: nowrap !important;
                                overflow: hidden !important;
                                text-overflow: ellipsis !important;
                            }

                            #book_list #grid > .book-item .item-details p {
                                margin: 1px 0 !important;
                                padding: 0 !important;
                                font-size: 8px !important;
                                line-height: 10px !important;
                            }

                            #book_list #grid > .book-item .item-details p.author {
                                height: 10px !important;
                                max-height: 10px !important;
                                line-height: 10px !important;
                                white-space: nowrap !important;
                                overflow: hidden !important;
                                text-overflow: ellipsis !important;
                            }

                            #book_list #grid > .book-item .item-details p:not(.author) {
                                display: -webkit-box !important;
                                -webkit-box-orient: vertical !important;
                                -webkit-line-clamp: 3 !important;
                                height: 30px !important;
                                max-height: 30px !important;
                                line-height: 10px !important;
                                overflow: hidden !important;
                                text-overflow: ellipsis !important;
                            }

                            #book_list #grid > .book-item a.button,
                            #book_list #grid > .book-item .button {
                                display: inline-block !important;
                                box-sizing: border-box !important;
                                margin: 3px 0 0 0 !important;
                                padding: 3px 8px !important;
                                width: auto !important;
                                min-width: 0 !important;
                                min-height: 21px !important;
                                height: 21px !important;
                                font-size: 8px !important;
                                line-height: 15px !important;
                                border-radius: 2px !important;
                            }

                            #book_list #grid > .book-item .item-img,
                            #book_list #grid > .book-item .item-details {
                                margin-top: 0 !important;
                                margin-bottom: 0 !important;
                            }

                            #book_list #grid > .small-12,
                            #book_list #grid > .medium-12,
                            #book_list #grid > .columns {
                                width: 100% !important;
                                max-width: 100% !important;
                            }

                            #book_list,
                            #book_list #grid,
                            #book_list #grid > .book-item {
                                max-height: none !important;
                            }
                        `;

                        if (document.head) {
                            document.head.appendChild(bookStyle);
                        }
                    }

                    function updateBookLayout() {
                        try {

                            if (
                                window.book_list &&
                                window.book_list.shuffle
                            ) {

                                if (
                                    typeof window.book_list.shuffle.update ===
                                    'function'
                                ) {
                                    window.book_list.shuffle.update();
                                }

                                if (
                                    typeof window.book_list.shuffle.layout ===
                                    'function'
                                ) {
                                    window.book_list.shuffle.layout();
                                }
                            }

                        } catch (shuffleError) {

                            console.log(
                                'DPR KIOSK Shuffle compact update error:',
                                shuffleError
                            );
                        }
                    }

                    updateBookLayout();

                    return true;
                }

                var attempts = 0;
                var maxAttempts = 25;

                function tryApplyBookRack() {

                    attempts++;

                    var applied =
                        applyBookRackCompactStyle();

                    if (
                        !applied &&
                        attempts < maxAttempts
                    ) {
                        setTimeout(
                            tryApplyBookRack,
                            100
                        );
                    }
                }

                tryApplyBookRack();

                setTimeout(function() {
                    if (isBookRackPresent()) {
                        applyBookRackCompactStyle();
                    }
                }, 500);

                setTimeout(function() {
                    if (isBookRackPresent()) {
                        applyBookRackCompactStyle();
                    }
                }, 1000);

                setTimeout(function() {
                    if (isBookRackPresent()) {
                        applyBookRackCompactStyle();
                    }
                }, 2000);

            } catch (e) {

                console.log(
                    'DPR KIOSK compatibility error:',
                    e
                );
            }

        })();
        """.trimIndent()

    try {

        webView.evaluateJavascript(
            script,
            null
        )

        Log.d(
            TAG,
            "Inline HTML responsive runtime injected"
        )

    } catch (
        e: Exception
    ) {

        Log.e(
            TAG,
            "Failed to inject responsive runtime",
            e
        )
    }
}

private fun simulateFlipbookTap(
    webView: WebView,
    isNext: Boolean
) {
    if (webView.width <= 0 || webView.height <= 0) return

    val x = if (isNext) {
        webView.width * 0.90f
    } else {
        webView.width * 0.10f
    }

    val y = webView.height * 0.50f
    val downTime = SystemClock.uptimeMillis()

    val downEvent = MotionEvent.obtain(
        downTime,
        downTime,
        MotionEvent.ACTION_DOWN,
        x,
        y,
        0
    )

    webView.dispatchTouchEvent(downEvent)
    downEvent.recycle()

    val upTime = SystemClock.uptimeMillis()

    val upEvent = MotionEvent.obtain(
        downTime,
        upTime,
        MotionEvent.ACTION_UP,
        x,
        y,
        0
    )

    webView.dispatchTouchEvent(upEvent)
    upEvent.recycle()
}

private fun createFlipbookNavigationButton(
    context: Context,
    symbol: String,
    description: String,
    onClick: () -> Unit
): TextView {

    val button = TextView(context)

    button.tag =
        if (description.contains("sebelumnya", ignoreCase = true)) {
            FLIPBOOK_PREVIOUS_BUTTON_TAG
        } else {
            FLIPBOOK_NEXT_BUTTON_TAG
        }

    button.text = symbol
    button.contentDescription = description
    button.gravity = Gravity.CENTER
    button.setTextColor(Color.WHITE)
    button.setTextSize(58f)
    button.setTypeface(Typeface.DEFAULT, Typeface.NORMAL)

    val background = GradientDrawable()
    background.setColor(Color.argb(175, 0, 0, 0))
    background.cornerRadius = 0f

    button.background = background
    button.elevation = dp(context, 16).toFloat()
    button.isClickable = true
    button.isFocusable = true

    button.setOnClickListener {
        onClick()
    }

    return button
}

private fun createBackButton(
    context: Context,
    onClick: () -> Unit
): TextView {

    val button =
        TextView(
            context
        )

    button.tag =
        BACK_BUTTON_TAG

    button.text =
        "←\nKembali"

    button.gravity =
        Gravity.CENTER

    button.setTextColor(
        Color.WHITE
    )

    button.setTextSize(
        16f
    )

    button.setTypeface(
        Typeface.DEFAULT,
        Typeface.BOLD
    )

    val background =
        GradientDrawable()

    background.setColor(
        Color.rgb(
            0,
            125,
            165
        )
    )

    background.cornerRadius =
        dp(
            context,
            28
        ).toFloat()

    button.background =
        background

    button.setPadding(
        dp(
            context,
            8
        ),
        dp(
            context,
            8
        ),
        dp(
            context,
            8
        ),
        dp(
            context,
            8
        )
    )

    button.elevation =
        dp(
            context,
            8
        ).toFloat()

    button.setOnTouchListener(
        object : View.OnTouchListener {

            private var downRawX =
                0f

            private var downRawY =
                0f

            private var originalX =
                0f

            private var originalY =
                0f

            private var dragged =
                false


            override fun onTouch(
                v: View,
                event: MotionEvent
            ): Boolean {

                when (
                    event.actionMasked
                ) {

                    MotionEvent.ACTION_DOWN -> {

                        downRawX =
                            event.rawX

                        downRawY =
                            event.rawY

                        originalX =
                            v.translationX

                        originalY =
                            v.translationY

                        dragged =
                            false

                        return true
                    }

                    MotionEvent.ACTION_MOVE -> {

                        val dx =
                            event.rawX -
                                    downRawX

                        val dy =
                            event.rawY -
                                    downRawY

                        if (
                            abs(dx) > 8f ||
                            abs(dy) > 8f
                        ) {

                            dragged =
                                true
                        }

                        if (
                            dragged
                        ) {

                            v.translationX =
                                originalX + dx

                            v.translationY =
                                originalY + dy
                        }

                        return true
                    }

                    MotionEvent.ACTION_UP -> {

                        if (!dragged) {

                            onClick()
                        }

                        return true
                    }

                    MotionEvent.ACTION_CANCEL -> {

                        return true
                    }
                }

                return true
            }
        }
    )

    return button
}

private const val TAG =
    "KioskHtmlRenderer"

private const val BACK_BUTTON_TAG =
    "kiosk_html_back_button"
private const val FLIPBOOK_PREVIOUS_BUTTON_TAG =
    "kiosk_flipbook_previous_button"
private const val FLIPBOOK_NEXT_BUTTON_TAG =
    "kiosk_flipbook_next_button"

private fun dp(
    context: Context,
    value: Int
): Int {

    return (
            value *
                    context.resources
                        .displayMetrics
                        .density
            ).toInt()
}

private fun String.removeTrailingSlash():
        String {

    return if (
        length > 1 &&
        endsWith("/")
    ) {

        dropLast(1)

    } else {

        this
    }
}