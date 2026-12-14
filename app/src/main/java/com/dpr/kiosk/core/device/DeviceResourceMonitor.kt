
package com.dpr.kiosk.core.device

import android.app.ActivityManager
import android.content.Context
import android.os.Environment
import android.os.StatFs
data class DeviceResourceInfo(
    val ramUsed: Long,
    val ramTotal: Long,
    val storageUsed: Long,
    val storageTotal: Long
)
class DeviceResourceMonitor(
    private val context: Context
) {
    fun getResourceInfo(): DeviceResourceInfo {

        val activityManager =
            context.getSystemService(
                Context.ACTIVITY_SERVICE
            ) as ActivityManager

        val memoryInfo =
            ActivityManager.MemoryInfo()

        activityManager.getMemoryInfo(memoryInfo)

        val ramTotal =
            memoryInfo.totalMem.coerceAtLeast(0L)

        val ramAvailable =
            memoryInfo.availMem.coerceIn(
                0L,
                ramTotal
            )

        val ramUsed =
            (ramTotal - ramAvailable).coerceAtLeast(0L)

        val storageStats =
            StatFs(
                Environment.getDataDirectory().path
            )

        val storageTotal =
            storageStats.totalBytes.coerceAtLeast(0L)

        val storageAvailable =
            storageStats.availableBytes.coerceIn(
                0L,
                storageTotal
            )

        val storageUsed =
            (storageTotal - storageAvailable).coerceAtLeast(0L)

        return DeviceResourceInfo(
            ramUsed = ramUsed,
            ramTotal = ramTotal,
            storageUsed = storageUsed,
            storageTotal = storageTotal
        )
    }
}
