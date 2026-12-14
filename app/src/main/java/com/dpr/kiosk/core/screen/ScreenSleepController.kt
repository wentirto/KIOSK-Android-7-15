package com.dpr.kiosk.core.screen

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout

import com.dpr.kiosk.core.admin.AdminGestureOverlay

class ScreenSleepController(
    private val window: Window
) {

    private var isSleeping = false

    private var blackOverlay: View? = null

    private var adminGestureOverlay: AdminGestureOverlay? = null

    private var isAppInBackground = false

    private var systemUiListenerInstalled = false

    private var adminGestureListener: (() -> Unit)? = null

    var onAdminGesture: (() -> Unit)?
        get() = adminGestureListener
        set(value) {
            setAdminGestureListener(value)
        }

    fun isSleeping(): Boolean = isSleeping

    fun setAdminGestureListener(
        listener: (() -> Unit)?
    ) {

        adminGestureListener = listener

        if (listener != null) {
            ensureAdminGestureOverlay()
        } else {
            removeAdminGestureOverlay()
        }
    }

    private fun ensureAdminGestureOverlay() {

        if (adminGestureOverlay != null) {
            bringAdminGestureOverlayToFront()
            return
        }

        val decorView =
            window.decorView as? ViewGroup
                ?: return

        val overlay = AdminGestureOverlay(
            context = window.context,
            onTriggered = {
                adminGestureListener?.invoke()
            }
        )

        val layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        decorView.addView(
            overlay,
            layoutParams
        )

        adminGestureOverlay = overlay

        overlay.bringToFront()
    }

    private fun bringAdminGestureOverlayToFront() {

        adminGestureOverlay?.let { overlay ->

            overlay.bringToFront()

            overlay.requestLayout()
            overlay.invalidate()
        }
    }

    private fun removeAdminGestureOverlay() {

        val decorView =
            window.decorView as? ViewGroup

        adminGestureOverlay?.let { overlay ->

            decorView?.removeView(overlay)

            overlay.reset()
        }

        adminGestureOverlay = null
    }

    fun screenOff() {

        if (isSleeping) return

        isSleeping = true

        adminGestureOverlay?.reset()

        hideSystemUi()

        val decorView =
            window.decorView as? ViewGroup

        if (
            decorView != null &&
            blackOverlay == null
        ) {

            val overlay =
                FrameLayout(window.context)

            overlay.setBackgroundColor(
                Color.BLACK
            )

            overlay.isClickable = true
            overlay.isFocusable = true
            overlay.isFocusableInTouchMode = true
            overlay.setOnTouchListener { _, _ ->
                true
            }

            val layoutParams =
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                ).apply {
                    gravity =
                        Gravity.TOP or Gravity.START
                }

            decorView.addView(
                overlay,
                layoutParams
            )

            blackOverlay = overlay

            overlay.requestFocus()

            bringAdminGestureOverlayToFront()
        }

        hideSystemUi()
    }

    fun screenOn() {

        if (!isSleeping) return

        val decorView =
            window.decorView as? ViewGroup

        blackOverlay?.let { overlay ->

            decorView?.removeView(
                overlay
            )
        }

        blackOverlay = null

        adminGestureOverlay?.reset()

        showSystemUi()

        bringAdminGestureOverlayToFront()

        isSleeping = false
    }

    fun onAppBackground() {

        if (isAppInBackground) return

        isAppInBackground = true

    }

    fun onAppForeground() {

        if (!isAppInBackground) return

        isAppInBackground = false

    }

    @Suppress("DEPRECATION")
    private fun immersiveFlags(): Int {

        return (
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
    }

    @Suppress("DEPRECATION")
    private fun hideSystemUi() {

        val decorView =
            window.decorView

        if (!systemUiListenerInstalled) {

            decorView.setOnSystemUiVisibilityChangeListener { visibility ->

                val hiddenFlags =
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION

                if (
                    isSleeping &&
                    (visibility and hiddenFlags) != hiddenFlags
                ) {

                    decorView.post {

                        if (isSleeping) {

                            decorView.systemUiVisibility =
                                immersiveFlags()
                        }
                    }
                }
            }

            systemUiListenerInstalled = true
        }

        decorView.systemUiVisibility =
            immersiveFlags()
    }

    @Suppress("DEPRECATION")
    private fun showSystemUi() {

        val decorView =
            window.decorView

        decorView.setOnSystemUiVisibilityChangeListener(
            null
        )

        systemUiListenerInstalled = false

        decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }
}