package com.dpr.kiosk.core.feature.media

import android.webkit.JavascriptInterface

class HtmlTouchBridge {

    var onTouch: (() -> Unit)? = null

    @JavascriptInterface
    fun onHtmlTouch() {
        onTouch?.invoke()
    }

    fun notifyTouch() {
        onTouch?.invoke()
    }
}