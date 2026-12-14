package com.dpr.kiosk.core.feature.runningtext

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onSizeChanged
import com.dpr.kiosk.core.network.model.KioskRunningText
import kotlin.math.roundToInt

@Composable
fun KioskRunningTextRenderer(
    runningText: KioskRunningText,
    modifier: Modifier = Modifier
) {

    val text = remember(
        runningText.description,
        runningText.name
    ) {
        runningText.description
            ?.takeIf { it.isNotBlank() }
            ?: runningText.name
    }

    val backgroundColor = remember(
        runningText.backgroundColor
    ) {

        try {
            Color(
                android.graphics.Color.parseColor(
                    runningText.backgroundColor
                )
            )
        } catch (_: Exception) {
            Color.Black
        }
    }

    val textColor = remember(
        runningText.textColor
    ) {

        try {
            Color(
                android.graphics.Color.parseColor(
                    runningText.textColor
                )
            )
        } catch (_: Exception) {
            Color.White
        }
    }

    val typeface = remember(
        runningText.fontType
    ) {

        when (
            runningText.fontType
                .lowercase()
                .trim()
        ) {

            "serif" -> {
                Typeface.create(
                    Typeface.SERIF,
                    Typeface.NORMAL
                )
            }

            "sans-serif" -> {
                Typeface.create(
                    Typeface.SANS_SERIF,
                    Typeface.NORMAL
                )
            }

            "monospace" -> {
                Typeface.create(
                    Typeface.MONOSPACE,
                    Typeface.NORMAL
                )
            }

            "bold" -> {
                Typeface.create(
                    Typeface.SANS_SERIF,
                    Typeface.BOLD
                )
            }

            "serif-bold" -> {
                Typeface.create(
                    Typeface.SERIF,
                    Typeface.BOLD
                )
            }

            else -> {
                Typeface.create(
                    Typeface.SANS_SERIF,
                    Typeface.NORMAL
                )
            }
        }
    }

    var containerWidthPx by remember {
        mutableIntStateOf(0)
    }

    var containerHeightPx by remember {
        mutableIntStateOf(0)
    }

    val requestedFontSizePx = remember(
        runningText.fontSize
    ) {

        runningText.fontSize
            .coerceAtLeast(1)
            .toFloat()
    }

    val maximumFontSizePx = remember(
        containerHeightPx
    ) {

        val actualHeight =
            if (containerHeightPx > 0) {
                containerHeightPx
            } else {
                60
            }

        actualHeight
            .toFloat()
            .times(0.70f)
    }

    val finalFontSizePx = remember(
        requestedFontSizePx,
        maximumFontSizePx
    ) {

        requestedFontSizePx
            .coerceAtMost(
                maximumFontSizePx
            )
            .coerceAtLeast(1f)
    }

    val paint = remember(
        textColor,
        finalFontSizePx,
        typeface
    ) {

        Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {

            color =
                android.graphics.Color.argb(
                    (
                            textColor.alpha * 255f
                            ).roundToInt(),

                    (
                            textColor.red * 255f
                            ).roundToInt(),

                    (
                            textColor.green * 255f
                            ).roundToInt(),

                    (
                            textColor.blue * 255f
                            ).roundToInt()
                )

            textSize = finalFontSizePx
            this.typeface = typeface
            isAntiAlias = true
            isSubpixelText = true
            isFakeBoldText = false
        }
    }

    val textWidthPx = remember(
        text,
        finalFontSizePx,
        typeface
    ) {

        paint.measureText(
            text
        )
    }

    var offsetX by remember {
        mutableFloatStateOf(0f)
    }

    LaunchedEffect(
        containerWidthPx,
        containerHeightPx,
        textWidthPx,
        runningText.speed,
        runningText.direction,
        text
    ) {

        if (
            containerWidthPx <= 0 ||
            containerHeightPx <= 0 ||
            textWidthPx <= 0f ||
            text.isEmpty()
        ) {
            return@LaunchedEffect
        }

        val durationSeconds =
            runningText.speed
                .coerceAtLeast(1)
                .toDouble()

        val direction =
            runningText.direction
                .trim()
                .lowercase()

        val startX: Float
        val endX: Float

        if (
            direction == "right" ||
            direction == "ltr"
        ) {

            startX = -textWidthPx
            endX = containerWidthPx.toFloat()

        } else {

            startX = containerWidthPx.toFloat()
            endX = -textWidthPx
        }

        val distance = endX - startX
        var cycleStartNanos = 0L

        while (true) {

            val frameTimeNanos = withFrameNanos { it }
            if (cycleStartNanos == 0L) {

                cycleStartNanos = frameTimeNanos

                offsetX = startX

                continue
            }
            val elapsedNanos = frameTimeNanos - cycleStartNanos
            val elapsedSeconds = elapsedNanos / 1_000_000_000.0
            val progress =
                (
                        elapsedSeconds /
                                durationSeconds
                        ).coerceAtLeast(0.0)

            if (progress >= 1.0) {
                cycleStartNanos = frameTimeNanos
                offsetX = startX
                continue
            }

            val rawPosition =
                startX +
                        (
                                distance *
                                        progress
                                ).toFloat()

            offsetX = rawPosition
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    backgroundColor
                )
                .clipToBounds()
                .onSizeChanged { size ->
                    containerWidthPx = size.width
                    containerHeightPx = size.height
                }
    ) {

        Canvas(
            modifier =
                Modifier.fillMaxSize()
        ) {

            val fontMetrics = paint.fontMetrics

            val baseline =
                size.height / 2f -
                        (
                                fontMetrics.ascent +
                                        fontMetrics.descent
                                ) / 2f

            drawContext
                .canvas
                .nativeCanvas
                .drawText(
                    text,
                    offsetX,
                    baseline,
                    paint
                )
        }
    }
}