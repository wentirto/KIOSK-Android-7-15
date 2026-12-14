package com.dpr.kiosk.core.admin

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout

class AdminGestureOverlay(
    context: Context,
    private val onTriggered: () -> Unit
) : FrameLayout(context) {
    private val gestureDetector = AdminGestureDetector(
        requiredTaps = 5,
        maxDurationMs = 3000L,
        onTriggered = onTriggered
    )
    private val rightTriggerView: View

    init {
        setBackgroundColor(Color.TRANSPARENT)

        isClickable = false
        isFocusable = false

        val triggerWidth =
            (resources.displayMetrics.widthPixels * 0.20f).toInt()

        val triggerHeight =
            (resources.displayMetrics.heightPixels * 0.15f).toInt()

        rightTriggerView = View(context)

        rightTriggerView.setBackgroundColor(
            Color.TRANSPARENT
        )

        val rightParams = LayoutParams(
            triggerWidth,
            triggerHeight
        ).apply {

            gravity =
                Gravity.TOP or Gravity.END
        }

        addView(
            rightTriggerView,
            rightParams
        )

        rightTriggerView.setOnTouchListener { _, event ->

            when (event.actionMasked) {

                MotionEvent.ACTION_UP -> {
                    gestureDetector.onTap()
                }

                MotionEvent.ACTION_CANCEL -> {
                    // Tidak dihitung sebagai tap.
                }
            }

            true
        }
    }
    fun reset() {
        gestureDetector.reset()
    }
}