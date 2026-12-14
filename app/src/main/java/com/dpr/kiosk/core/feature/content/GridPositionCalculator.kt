package com.dpr.kiosk.feature.content

data class GridPosition(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
)

object GridPositionCalculator {

    fun calculate(
        gridX: Int,
        gridY: Int,
        gridWidth: Int,
        gridHeight: Int,
        screenWidth: Float,
        screenHeight: Float,
        columns: Int,
        rows: Int
    ): GridPosition {

        require(columns > 0) {
            "Grid columns must be greater than 0."
        }

        require(rows > 0) {
            "Grid rows must be greater than 0."
        }

        val cellWidth =
            screenWidth / columns.toFloat()

        val cellHeight =
            screenHeight / rows.toFloat()

        return GridPosition(
            x = gridX * cellWidth,
            y = gridY * cellHeight,
            width = gridWidth * cellWidth,
            height = gridHeight * cellHeight
        )
    }
}