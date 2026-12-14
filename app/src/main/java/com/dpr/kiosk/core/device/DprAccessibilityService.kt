package com.dpr.kiosk.core.device

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.util.Log
import android.view.accessibility.AccessibilityEvent
class DprAccessibilityService : AccessibilityService() {
    companion object {
        private const val TAG =
            "DprAccessibilityService"
        @Volatile
        private var instance:
                DprAccessibilityService? = null

        fun isRunning(): Boolean {

            val running =
                instance != null

            Log.d(
                TAG,
                "isRunning(): $running"
            )

            return running
        }
        fun goHome(): Boolean {

            val service =
                instance

            Log.d(
                TAG,
                "goHome(): instance=${service != null}"
            )

            if (service == null) {

                Log.e(
                    TAG,
                    "goHome(): Accessibility Service instance NULL."
                )

                return false
            }

            val result =
                service.performGlobalAction(
                    GLOBAL_ACTION_HOME
                )

            Log.d(
                TAG,
                "goHome(): performGlobalAction(GLOBAL_ACTION_HOME) result=$result"
            )

            return result
        }
        fun goBack(): Boolean {

            val service =
                instance

            Log.d(
                TAG,
                "goBack(): instance=${service != null}"
            )

            if (service == null) {

                Log.e(
                    TAG,
                    "goBack(): Accessibility Service instance NULL."
                )

                return false
            }

            val result =
                service.performGlobalAction(
                    GLOBAL_ACTION_BACK
                )

            Log.d(
                TAG,
                "goBack(): performGlobalAction(GLOBAL_ACTION_BACK) result=$result"
            )

            return result
        }
        fun goRecents(): Boolean {

            val service =
                instance

            Log.d(
                TAG,
                "goRecents(): instance=${service != null}"
            )

            if (service == null) {

                Log.e(
                    TAG,
                    "goRecents(): Accessibility Service instance NULL."
                )

                return false
            }

            val result =
                service.performGlobalAction(
                    GLOBAL_ACTION_RECENTS
                )

            Log.d(
                TAG,
                "goRecents(): performGlobalAction(GLOBAL_ACTION_RECENTS) result=$result"
            )

            return result
        }
        fun tap(
            x: Float,
            y: Float
        ): Boolean {

            val service = instance

            Log.d(
                TAG,
                "tap(): instance=${service != null}, x=$x, y=$y"
            )

            if (service == null) {
                Log.e(
                    TAG,
                    "tap(): AccessibilityService instance is NULL"
                )
                return false
            }

            if (
                x < 0f ||
                y < 0f
            ) {
                Log.e(
                    TAG,
                    "tap(): invalid coordinate x=$x y=$y"
                )
                return false
            }

            val path = Path().apply {
                moveTo(x, y)
            }

            val gesture =
                GestureDescription.Builder()
                    .addStroke(
                        GestureDescription.StrokeDescription(
                            path,
                            0L,
                            50L
                        )
                    )
                    .build()

            val result =
                service.dispatchGesture(
                    gesture,
                    object : GestureResultCallback() {

                        override fun onCompleted(
                            gestureDescription: GestureDescription
                        ) {
                            Log.d(
                                TAG,
                                "tap(): gesture COMPLETED"
                            )
                        }

                        override fun onCancelled(
                            gestureDescription: GestureDescription
                        ) {
                            Log.e(
                                TAG,
                                "tap(): gesture CANCELLED"
                            )
                        }
                    },
                    null
                )

            Log.d(
                TAG,
                "tap(): dispatchGesture() result=$result"
            )

            return result
        }
        fun tapNormalized(
            nx: Float,
            ny: Float
        ): Boolean {

            val service = instance

            Log.d(
                TAG,
                "tapNormalized(): instance=${service != null}, nx=$nx, ny=$ny"
            )

            if (service == null) {
                Log.e(
                    TAG,
                    "tapNormalized(): AccessibilityService instance is NULL"
                )
                return false
            }

            if (
                nx < 0f ||
                nx > 1f ||
                ny < 0f ||
                ny > 1f
            ) {
                Log.e(
                    TAG,
                    "tapNormalized(): invalid coordinate nx=$nx ny=$ny"
                )
                return false
            }

            val metrics =
                service.resources.displayMetrics

            val screenWidth =
                metrics.widthPixels

            val screenHeight =
                metrics.heightPixels

            val x =
                nx * (screenWidth - 1)

            val y =
                ny * (screenHeight - 1)

            Log.d(
                TAG,
                "tapNormalized(): screen=${screenWidth}x${screenHeight}, " +
                        "mapped=($x,$y)"
            )

            return tap(
                x = x,
                y = y
            )
        }
        fun swipe(
            startX: Float,
            startY: Float,
            endX: Float,
            endY: Float,
            durationMs: Long
        ): Boolean {

            val service =
                instance

            Log.d(
                TAG,
                "swipe(): instance=${service != null}, " +
                        "start=($startX,$startY), " +
                        "end=($endX,$endY), " +
                        "durationMs=$durationMs"
            )

            if (service == null) {

                Log.e(
                    TAG,
                    "swipe(): Accessibility Service instance NULL."
                )

                return false
            }

            if (
                startX < 0f ||
                startY < 0f ||
                endX < 0f ||
                endY < 0f
            ) {

                Log.e(
                    TAG,
                    "swipe(): koordinat tidak valid. " +
                            "start=($startX,$startY), " +
                            "end=($endX,$endY)"
                )

                return false
            }

            if (durationMs < 50L) {

                Log.e(
                    TAG,
                    "swipe(): durationMs terlalu kecil. " +
                            "durationMs=$durationMs"
                )

                return false
            }

            val displayMetrics =
                service.resources.displayMetrics

            val screenWidth =
                displayMetrics.widthPixels

            val screenHeight =
                displayMetrics.heightPixels

            if (
                startX > screenWidth - 1 ||
                startY > screenHeight - 1 ||
                endX > screenWidth - 1 ||
                endY > screenHeight - 1
            ) {

                Log.e(
                    TAG,
                    "swipe(): koordinat berada di luar layar. " +
                            "screen=${screenWidth}x${screenHeight}, " +
                            "start=($startX,$startY), " +
                            "end=($endX,$endY)"
                )

                return false
            }

            val path =
                Path().apply {

                    moveTo(
                        startX,
                        startY
                    )

                    lineTo(
                        endX,
                        endY
                    )

                }

            val stroke =
                GestureDescription.StrokeDescription(
                    path,
                    0L,
                    durationMs
                )

            val gesture =
                GestureDescription.Builder()
                    .addStroke(stroke)
                    .build()

            val result =
                service.dispatchGesture(
                    gesture,
                    object :
                        GestureResultCallback() {

                        override fun onCompleted(
                            gestureDescription:
                            GestureDescription?
                        ) {

                            super.onCompleted(
                                gestureDescription
                            )

                            Log.d(
                                TAG,
                                "swipe(): gesture COMPLETED. " +
                                        "start=($startX,$startY), " +
                                        "end=($endX,$endY), " +
                                        "durationMs=$durationMs"
                            )
                        }

                        override fun onCancelled(
                            gestureDescription:
                            GestureDescription?
                        ) {

                            super.onCancelled(
                                gestureDescription
                            )

                            Log.e(
                                TAG,
                                "swipe(): gesture CANCELLED. " +
                                        "start=($startX,$startY), " +
                                        "end=($endX,$endY), " +
                                        "durationMs=$durationMs"
                            )
                        }

                    },
                    null
                )

            Log.d(
                TAG,
                "swipe(): dispatchGesture() result=$result"
            )

            return result
        }
        fun swipeNormalized(
            startNx: Float,
            startNy: Float,
            endNx: Float,
            endNy: Float,
            durationMs: Long
        ): Boolean {

            val service =
                instance

            Log.d(
                TAG,
                "swipeNormalized(): instance=${service != null}, " +
                        "start=($startNx,$startNy), " +
                        "end=($endNx,$endNy), " +
                        "durationMs=$durationMs"
            )

            if (service == null) {

                Log.e(
                    TAG,
                    "swipeNormalized(): Accessibility Service instance NULL."
                )

                return false
            }

            if (
                startNx < 0f ||
                startNx > 1f ||
                startNy < 0f ||
                startNy > 1f ||
                endNx < 0f ||
                endNx > 1f ||
                endNy < 0f ||
                endNy > 1f
            ) {

                Log.e(
                    TAG,
                    "swipeNormalized(): koordinat tidak valid. " +
                            "start=($startNx,$startNy), " +
                            "end=($endNx,$endNy)"
                )

                return false
            }

            val displayMetrics =
                service.resources.displayMetrics

            val screenWidth =
                displayMetrics.widthPixels

            val screenHeight =
                displayMetrics.heightPixels

            val startX =
                startNx *
                        (screenWidth - 1)

            val startY =
                startNy *
                        (screenHeight - 1)

            val endX =
                endNx *
                        (screenWidth - 1)

            val endY =
                endNy *
                        (screenHeight - 1)

            Log.d(
                TAG,
                "swipeNormalized(): " +
                        "screen=${screenWidth}x${screenHeight}, " +
                        "startPixel=($startX,$startY), " +
                        "endPixel=($endX,$endY), " +
                        "durationMs=$durationMs"
            )

            return swipe(
                startX = startX,
                startY = startY,
                endX = endX,
                endY = endY,
                durationMs = durationMs
            )
        }
    }

    override fun onServiceConnected() {

        super.onServiceConnected()

        instance = this

        Log.d(
            TAG,
            "onServiceConnected(): Accessibility Service CONNECTED"
        )

        Log.d(
            TAG,
            "onServiceConnected(): instance=${instance != null}"
        )
    }

    override fun onAccessibilityEvent(
        event: AccessibilityEvent?
    ) {


    }

    override fun onInterrupt() {

        Log.w(
            TAG,
            "onInterrupt(): Accessibility Service INTERRUPTED"
        )
    }

    override fun onDestroy() {

        Log.w(
            TAG,
            "onDestroy(): Accessibility Service DESTROYED"
        )

        if (instance === this) {
            instance = null

            Log.w(
                TAG,
                "onDestroy(): instance cleared"
            )
        }

        super.onDestroy()
    }
}