
package com.dpr.kiosk.core.feature.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

data class KioskCoordinateSystem(

    val containerWidth: Dp,
    val containerHeight: Dp,
    val designWidth: Float = DESIGN_WIDTH,
    val designHeight: Float = DESIGN_HEIGHT

) {
    private val isValid: Boolean
        get() =
            containerWidth.value.isFinite() &&
                    containerHeight.value.isFinite() &&
                    designWidth.isFinite() &&
                    designHeight.isFinite() &&
                    containerWidth.value > 0f &&
                    containerHeight.value > 0f &&
                    designWidth > 0f &&
                    designHeight > 0f
    val scale: Float
        get() {

            if (!isValid) {
                return 0f
            }

            val scaleX =
                containerWidth.value / designWidth

            val scaleY =
                containerHeight.value / designHeight

            return min(scaleX, scaleY)
                .coerceAtLeast(0f)
        }
    val renderedWidth: Dp
        get() =
            if (scale > 0f) {
                (designWidth * scale).dp
            } else {
                0.dp
            }
    val renderedHeight: Dp
        get() =
            if (scale > 0f) {
                (designHeight * scale).dp
            } else {
                0.dp
            }
    val offsetX: Dp
        get() {

            if (scale <= 0f) {
                return 0.dp
            }

            return (
                    (containerWidth.value - renderedWidth.value) / 2f
                    )
                .coerceAtLeast(0f)
                .dp
        }
    val offsetY: Dp
        get() {

            if (scale <= 0f) {
                return 0.dp
            }

            return (
                    (containerHeight.value - renderedHeight.value) / 2f
                    )
                .coerceAtLeast(0f)
                .dp
        }
    fun designToDp(value: Float): Dp {

        if (scale <= 0f || !value.isFinite()) {
            return 0.dp
        }

        return (value * scale).dp
    }

    fun x(designX: Float): Dp {

        if (scale <= 0f || !designX.isFinite()) {
            return 0.dp
        }

        return (
                offsetX.value + designX * scale
                ).dp
    }

    fun y(designY: Float): Dp {

        if (scale <= 0f || !designY.isFinite()) {
            return 0.dp
        }

        return (
                offsetY.value + designY * scale
                ).dp
    }

    fun width(designWidth: Float): Dp =
        designToDp(designWidth)

    fun height(designHeight: Float): Dp =
        designToDp(designHeight)
    fun gridX(
        value: Int,
        columns: Int
    ): Dp {

        if (columns <= 0) {
            return 0.dp
        }

        val cellWidth =
            designWidth / columns.toFloat()

        return x(
            value.toFloat() * cellWidth
        )
    }
    fun gridY(
        value: Int,
        rows: Int
    ): Dp {

        if (rows <= 0) {
            return 0.dp
        }

        val cellHeight =
            designHeight / rows.toFloat()

        return y(
            value.toFloat() * cellHeight
        )
    }
    fun gridWidth(
        value: Int,
        columns: Int
    ): Dp {

        if (columns <= 0) {
            return 0.dp
        }

        val cellWidth =
            designWidth / columns.toFloat()

        return width(
            value.toFloat() * cellWidth
        )
    }
    fun gridHeight(
        value: Int,
        rows: Int
    ): Dp {

        if (rows <= 0) {
            return 0.dp
        }

        val cellHeight =
            designHeight / rows.toFloat()

        return height(
            value.toFloat() * cellHeight
        )
    }

    fun gridCellWidth(
        columns: Int = GRID_COLUMNS
    ): Dp {

        if (columns <= 0) {
            return 0.dp
        }

        return width(
            designWidth / columns.toFloat()
        )
    }

    fun gridCellHeight(
        rows: Int = GRID_ROWS
    ): Dp {

        if (rows <= 0) {
            return 0.dp
        }

        return height(
            designHeight / rows.toFloat()
        )
    }

    fun debugInfo(): String {

        return buildString {

            append("Design=${designWidth}x${designHeight} ")
            append("Container=${containerWidth.value}x")
            append("${containerHeight.value}dp ")
            append("Rendered=${renderedWidth.value}x")
            append("${renderedHeight.value}dp ")
            append("Scale=$scale ")
            append("OffsetX=${offsetX.value}dp ")
            append("OffsetY=${offsetY.value}dp")

        }
    }

    companion object {
        const val DESIGN_WIDTH = 1080f
        const val DESIGN_HEIGHT = 1920f
        const val GRID_COLUMNS = 12
        const val GRID_ROWS = 32
    }
}
