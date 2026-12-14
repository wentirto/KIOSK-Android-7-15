package com.dpr.kiosk.feature.device

sealed class DeviceCommandEvent {
    data class RefreshContent(
        val commandId: Long
    ) : DeviceCommandEvent()
}