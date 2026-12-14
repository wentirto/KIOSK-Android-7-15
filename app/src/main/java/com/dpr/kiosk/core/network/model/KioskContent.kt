package com.dpr.kiosk.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KioskContent(

    val layout: KioskLayout,

    val screen: KioskScreen? = null,

    @SerialName("running_text")
    val runningText: KioskRunningText? = null,

    val spots: List<KioskSpot> = emptyList()
)