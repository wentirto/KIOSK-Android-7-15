package com.dpr.kiosk.feature.remote.input

import android.util.Log
import org.json.JSONObject
import org.webrtc.DataChannel
import java.nio.ByteBuffer
import com.dpr.kiosk.core.device.DprAccessibilityService

class RemoteInputHandler {

    companion object {

        private const val TAG =
            "RemoteInputHandler"
        private const val MIN_SWIPE_DURATION_MS = 50L
        private const val MAX_SWIPE_DURATION_MS = 2000L
    }

    fun handleMessage(
        dataChannel: DataChannel,
        buffer: DataChannel.Buffer
    ) {

        try {

            val data = buffer.data

            val bytes =
                ByteArray(data.remaining())

            data.get(bytes)

            val message =
                String(
                    bytes,
                    Charsets.UTF_8
                )

            Log.d(
                TAG,
                "Received: $message"
            )

            val json =
                try {
                    JSONObject(message)
                } catch (
                    exception: Exception
                ) {

                    Log.e(
                        TAG,
                        "Invalid JSON message.",
                        exception
                    )

                    return
                }

            val type =
                json.optString(
                    "type"
                )

            Log.d(
                TAG,
                "Input type: $type"
            )

            if (
                type == "ping"
            ) {

                sendMessage(
                    dataChannel,
                    """{"type":"pong"}"""
                )

                return
            }

            if (
                type == "navigation"
            ) {

                val action =
                    json.optString(
                        "action"
                    )
                        .trim()
                        .lowercase()

                Log.d(
                    TAG,
                    "navigation: action=$action"
                )

                val success =
                    when (
                        action
                    ) {

                        "back" -> {

                            Log.d(
                                TAG,
                                "navigation: executing BACK"
                            )

                            DprAccessibilityService.goBack()
                        }

                        "home" -> {

                            Log.d(
                                TAG,
                                "navigation: executing HOME"
                            )

                            DprAccessibilityService.goHome()
                        }

                        "recents" -> {

                            Log.d(
                                TAG,
                                "navigation: executing RECENTS"
                            )

                            DprAccessibilityService.goRecents()
                        }

                        else -> {

                            Log.e(
                                TAG,
                                "navigation: action tidak dikenal: $action"
                            )

                            false
                        }
                    }

                Log.d(
                    TAG,
                    "navigation: action=$action, success=$success"
                )

                sendMessage(
                    dataChannel,
                    JSONObject()
                        .put(
                            "type",
                            "navigation_result"
                        )
                        .put(
                            "action",
                            action
                        )
                        .put(
                            "success",
                            success
                        )
                        .toString()
                )

                return
            }

            if (
                type == "mouse_click"
            ) {

                val nx =
                    json.optDouble(
                        "nx",
                        Double.NaN
                    )

                val ny =
                    json.optDouble(
                        "ny",
                        Double.NaN
                    )

                if (
                    nx.isNaN() ||
                    ny.isNaN()
                ) {

                    Log.e(
                        TAG,
                        "mouse_click: normalized koordinat tidak valid. " +
                                "nx=$nx, ny=$ny"
                    )

                    return
                }

                if (
                    nx < 0.0 ||
                    nx > 1.0 ||
                    ny < 0.0 ||
                    ny > 1.0
                ) {

                    Log.e(
                        TAG,
                        "mouse_click: normalized koordinat di luar range. " +
                                "nx=$nx, ny=$ny"
                    )

                    return
                }

                Log.d(
                    TAG,
                    "mouse_click: nx=$nx, ny=$ny"
                )

                val success =
                    DprAccessibilityService.tapNormalized(
                        nx = nx.toFloat(),
                        ny = ny.toFloat()
                    )

                Log.d(
                    TAG,
                    "mouse_click: tapNormalized result=$success"
                )

                sendMessage(
                    dataChannel,
                    JSONObject()
                        .put(
                            "type",
                            "mouse_click_result"
                        )
                        .put(
                            "success",
                            success
                        )
                        .put(
                            "nx",
                            nx
                        )
                        .put(
                            "ny",
                            ny
                        )
                        .toString()
                )

                return
            }

            if (
                type == "mouse_swipe"
            ) {

                val startNx =
                    json.optDouble(
                        "startNx",
                        Double.NaN
                    )

                val startNy =
                    json.optDouble(
                        "startNy",
                        Double.NaN
                    )

                val endNx =
                    json.optDouble(
                        "endNx",
                        Double.NaN
                    )

                val endNy =
                    json.optDouble(
                        "endNy",
                        Double.NaN
                    )

                val durationMs =
                    json.optLong(
                        "durationMs",
                        -1L
                    )

                Log.d(
                    TAG,
                    "mouse_swipe: " +
                            "start=($startNx,$startNy), " +
                            "end=($endNx,$endNy), " +
                            "durationMs=$durationMs"
                )

                if (
                    startNx.isNaN() ||
                    startNy.isNaN() ||
                    endNx.isNaN() ||
                    endNy.isNaN()
                ) {

                    Log.e(
                        TAG,
                        "mouse_swipe: normalized koordinat tidak valid. " +
                                "start=($startNx,$startNy), " +
                                "end=($endNx,$endNy)"
                    )

                    sendMessage(
                        dataChannel,
                        JSONObject()
                            .put(
                                "type",
                                "mouse_swipe_result"
                            )
                            .put(
                                "success",
                                false
                            )
                            .put(
                                "reason",
                                "invalid_coordinate"
                            )
                            .toString()
                    )

                    return
                }

                if (
                    startNx < 0.0 ||
                    startNx > 1.0 ||
                    startNy < 0.0 ||
                    startNy > 1.0 ||
                    endNx < 0.0 ||
                    endNx > 1.0 ||
                    endNy < 0.0 ||
                    endNy > 1.0
                ) {

                    Log.e(
                        TAG,
                        "mouse_swipe: normalized koordinat di luar range. " +
                                "start=($startNx,$startNy), " +
                                "end=($endNx,$endNy)"
                    )

                    sendMessage(
                        dataChannel,
                        JSONObject()
                            .put(
                                "type",
                                "mouse_swipe_result"
                            )
                            .put(
                                "success",
                                false
                            )
                            .put(
                                "reason",
                                "coordinate_out_of_range"
                            )
                            .toString()
                    )

                    return
                }

                if (
                    durationMs <
                    MIN_SWIPE_DURATION_MS ||
                    durationMs >
                    MAX_SWIPE_DURATION_MS
                ) {

                    Log.e(
                        TAG,
                        "mouse_swipe: duration tidak valid. " +
                                "durationMs=$durationMs, " +
                                "allowed=$MIN_SWIPE_DURATION_MS..$MAX_SWIPE_DURATION_MS"
                    )

                    sendMessage(
                        dataChannel,
                        JSONObject()
                            .put(
                                "type",
                                "mouse_swipe_result"
                            )
                            .put(
                                "success",
                                false
                            )
                            .put(
                                "reason",
                                "invalid_duration"
                            )
                            .put(
                                "durationMs",
                                durationMs
                            )
                            .toString()
                    )

                    return
                }

                val success =
                    DprAccessibilityService.swipeNormalized(
                        startNx =
                            startNx.toFloat(),

                        startNy =
                            startNy.toFloat(),

                        endNx =
                            endNx.toFloat(),

                        endNy =
                            endNy.toFloat(),

                        durationMs =
                            durationMs
                    )

                Log.d(
                    TAG,
                    "mouse_swipe: " +
                            "swipeNormalized result=$success"
                )

                sendMessage(
                    dataChannel,
                    JSONObject()
                        .put(
                            "type",
                            "mouse_swipe_result"
                        )
                        .put(
                            "success",
                            success
                        )
                        .put(
                            "startNx",
                            startNx
                        )
                        .put(
                            "startNy",
                            startNy
                        )
                        .put(
                            "endNx",
                            endNx
                        )
                        .put(
                            "endNy",
                            endNy
                        )
                        .put(
                            "durationMs",
                            durationMs
                        )
                        .toString()
                )

                return
            }

            Log.w(
                TAG,
                "Unknown remote input type: $type"
            )

        } catch (
            exception: Exception
        ) {

            Log.e(
                TAG,
                "Failed to handle DataChannel message.",
                exception
            )
        }
    }

    private fun sendMessage(
        dataChannel: DataChannel,
        message: String
    ) {

        try {

            if (
                dataChannel.state() !=
                DataChannel.State.OPEN
            ) {

                Log.w(
                    TAG,
                    "DataChannel belum OPEN. " +
                            "Message tidak dikirim."
                )

                return
            }

            val buffer =
                DataChannel.Buffer(
                    ByteBuffer.wrap(
                        message.toByteArray(
                            Charsets.UTF_8
                        )
                    ),
                    false
                )

            val sent =
                dataChannel.send(
                    buffer
                )

            Log.d(
                TAG,
                "Response sent: " +
                        "$message, success=$sent"
            )

        } catch (
            exception: Exception
        ) {

            Log.e(
                TAG,
                "Failed to send DataChannel response.",
                exception
            )
        }
    }
}