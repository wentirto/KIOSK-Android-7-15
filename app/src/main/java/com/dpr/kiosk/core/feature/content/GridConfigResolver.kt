package com.dpr.kiosk.feature.content

import com.dpr.kiosk.core.network.model.KioskContent
data class GridConfig(
    val columns: Int,
    val rows: Int
)
object GridConfigResolver {
    const val MASTER_COLUMNS = 12
    const val MASTER_ROWS = 32
    fun resolve(
        content: KioskContent
    ): GridConfig {
        return GridConfig(
            columns = MASTER_COLUMNS,
            rows = MASTER_ROWS
        )
    }
}