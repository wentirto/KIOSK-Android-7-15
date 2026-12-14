package com.dpr.kiosk.core.device

object DprAccessibilityTest {

    fun testHome(): Boolean {
        return DprAccessibilityService.goHome()
    }

    fun testBack(): Boolean {
        return DprAccessibilityService.goBack()
    }

    fun testRecents(): Boolean {
        return DprAccessibilityService.goRecents()
    }
}