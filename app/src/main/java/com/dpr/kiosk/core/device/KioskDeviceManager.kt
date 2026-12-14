package com.dpr.kiosk.core.device

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context

class KioskDeviceManager(
    context: Context
) {
    private val appContext =
        context.applicationContext
    private val devicePolicyManager =
        appContext.getSystemService(
            Context.DEVICE_POLICY_SERVICE
        ) as DevicePolicyManager
    private val adminComponent =
        ComponentName(
            appContext,
            DprDeviceAdminReceiver::class.java
        )
    fun isDeviceOwner(): Boolean {

        return devicePolicyManager
            .isDeviceOwnerApp(
                appContext.packageName
            )
    }

    fun isAdminActive(): Boolean {

        return devicePolicyManager
            .isAdminActive(
                adminComponent
            )
    }

    fun isLockTaskPermitted(): Boolean {

        return devicePolicyManager
            .isLockTaskPermitted(
                appContext.packageName
            )
    }

    fun configureLockTask() {

        if (!isDeviceOwner()) {
            return
        }

        devicePolicyManager.setLockTaskPackages(
            adminComponent,
            arrayOf(appContext.packageName)
        )
    }
}