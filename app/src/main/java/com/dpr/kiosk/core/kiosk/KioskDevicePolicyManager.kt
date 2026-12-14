package com.dpr.kiosk.core.kiosk

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.util.Log

import com.dpr.kiosk.core.device.DprDeviceAdminReceiver

class KioskDevicePolicyManager(
    private val context: Context
) {

    companion object {
        private const val TAG = "KioskDevicePolicy"
        private const val KIOSK_PACKAGE = "com.dpr.kiosk"
    }

    private val devicePolicyManager =
        context.getSystemService(
            Context.DEVICE_POLICY_SERVICE
        ) as DevicePolicyManager

    private val adminComponent =
        ComponentName(
            context,
            DprDeviceAdminReceiver::class.java
        )

    fun isDeviceOwner(): Boolean {
        return try {
            devicePolicyManager.isDeviceOwnerApp(
                KIOSK_PACKAGE
            )
        } catch (e: Exception) {
            Log.e(
                TAG,
                "Gagal mengecek Device Owner.",
                e
            )
            false
        }
    }

    fun configureKiosk() {

        if (!isDeviceOwner()) {
            Log.w(
                TAG,
                "Aplikasi belum menjadi Device Owner."
            )
            return
        }

        try {

            configureLockTask()

            configureDefaultHome()

            Log.i(
                TAG,
                "Kiosk policy berhasil dikonfigurasi."
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Gagal mengkonfigurasi Kiosk Policy.",
                e
            )
        }
    }

    private fun configureLockTask() {

        devicePolicyManager.setLockTaskPackages(
            adminComponent,
            arrayOf(KIOSK_PACKAGE)
        )

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.P
        ) {

            devicePolicyManager.setLockTaskFeatures(
                adminComponent,
                DevicePolicyManager.LOCK_TASK_FEATURE_NONE
            )
        }

        Log.i(
            TAG,
            "Lock Task configured."
        )
    }

    private fun configureDefaultHome() {

        val homeFilter =
            IntentFilter(
                Intent.ACTION_MAIN
            ).apply {

                addCategory(
                    Intent.CATEGORY_HOME
                )

                addCategory(
                    Intent.CATEGORY_DEFAULT
                )
            }

        val homeActivity =
            ComponentName(
                context,
                com.dpr.kiosk.MainActivity::class.java
            )

        devicePolicyManager
            .addPersistentPreferredActivity(
                adminComponent,
                homeFilter,
                homeActivity
            )

        Log.i(
            TAG,
            "DPR KIOSK ditetapkan sebagai Default Home."
        )
    }

    fun startLockTask(
        activity: Activity
    ) {

        if (!isDeviceOwner()) {

            Log.w(
                TAG,
                "Tidak dapat memulai Lock Task karena bukan Device Owner."
            )

            return
        }

        try {

            if (
                !devicePolicyManager.isLockTaskPermitted(
                    KIOSK_PACKAGE
                )
            ) {

                Log.w(
                    TAG,
                    "Package belum diizinkan untuk Lock Task."
                )

                return
            }

            activity.startLockTask()

            Log.i(
                TAG,
                "Lock Task started."
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Gagal memulai Lock Task.",
                e
            )
        }
    }

    fun stopLockTask(
        activity: Activity
    ) {

        try {

            if (activity.isFinishing) {
                return
            }

            activity.stopLockTask()

            Log.i(
                TAG,
                "Lock Task stopped."
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Gagal menghentikan Lock Task.",
                e
            )
        }
    }

    fun isLockTaskPermitted(): Boolean {

        return try {

            devicePolicyManager.isLockTaskPermitted(
                KIOSK_PACKAGE
            )

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Gagal membaca status Lock Task.",
                e
            )

            false
        }
    }
}