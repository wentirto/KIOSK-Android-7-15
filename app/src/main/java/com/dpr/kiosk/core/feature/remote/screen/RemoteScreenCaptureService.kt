package com.dpr.kiosk.feature.remote.screen

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

class RemoteScreenCaptureService : Service() {

    companion object {

        const val CHANNEL_ID =
            "dpr_kiosk_remote_screen"

        const val NOTIFICATION_ID =
            1001

        const val ACTION_START =
            "com.dpr.kiosk.REMOTE_SCREEN_START"

        const val ACTION_SET_PROJECTION =
            "com.dpr.kiosk.REMOTE_SCREEN_SET_PROJECTION"

        const val ACTION_STOP =
            "com.dpr.kiosk.REMOTE_SCREEN_STOP"

        const val EXTRA_RESULT_CODE =
            "extra_result_code"

        const val EXTRA_RESULT_DATA =
            "extra_result_data"
    }

    private val binder =
        LocalBinder()

    inner class LocalBinder : android.os.Binder() {

        fun getService():
                RemoteScreenCaptureService {

            return this@RemoteScreenCaptureService
        }
    }

    override fun onCreate() {

        super.onCreate()

        android.util.Log.d(
            "RemoteScreen",
            "RemoteScreenCaptureService onCreate."
        )

        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_START -> {

                android.util.Log.d(
                    "RemoteScreen",
                    "ACTION_START diterima."
                )

                startAsForeground()

                android.util.Log.d(
                    "RemoteScreen",
                    "RemoteScreenCaptureService " +
                            "berhasil menjadi foreground."
                )
            }

            ACTION_SET_PROJECTION -> {

                android.util.Log.d(
                    "RemoteScreen",
                    "ACTION_SET_PROJECTION diterima."
                )

                startAsForeground()

                android.util.Log.d(
                    "RemoteScreen",
                    "Service tetap foreground. " +
                            "MediaProjection tidak dibuat di Service."
                )
            }

            ACTION_STOP -> {

                android.util.Log.d(
                    "RemoteScreen",
                    "ACTION_STOP diterima."
                )

                stopCaptureService()
            }

            else -> {

                android.util.Log.d(
                    "RemoteScreen",
                    "Service menerima action: " +
                            "${intent?.action}"
                )
            }
        }

        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {

            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    "DPR KIOSK Remote Screen",
                    NotificationManager.IMPORTANCE_LOW
                )

            val notificationManager =
                getSystemService(
                    NotificationManager::class.java
                )

            notificationManager
                .createNotificationChannel(
                    channel
                )
        }
    }

    private fun createNotification():
            Notification {

        return if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {

            Notification.Builder(
                this,
                CHANNEL_ID
            )
                .setContentTitle(
                    "DPR KIOSK Remote Screen"
                )
                .setContentText(
                    "Remote screen sedang aktif."
                )
                .setSmallIcon(
                    android.R.drawable.ic_menu_view
                )
                .setOngoing(true)
                .build()

        } else {

            Notification.Builder(this)
                .setContentTitle(
                    "DPR KIOSK Remote Screen"
                )
                .setContentText(
                    "Remote screen sedang aktif."
                )
                .setSmallIcon(
                    android.R.drawable.ic_menu_view
                )
                .setOngoing(true)
                .build()
        }
    }

    private fun stopCaptureService() {

        android.util.Log.d(
            "RemoteScreen",
            "Menghentikan RemoteScreenCaptureService."
        )

        stopForeground(
            STOP_FOREGROUND_REMOVE
        )

        stopSelf()
    }

    private fun startAsForeground() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            startForeground(
                NOTIFICATION_ID,
                createNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            )

        } else {

            startForeground(
                NOTIFICATION_ID,
                createNotification()
            )
        }
    }

    override fun onBind(
        intent: Intent?
    ): IBinder {

        return binder
    }

    override fun onDestroy() {

        android.util.Log.d(
            "RemoteScreen",
            "RemoteScreenCaptureService onDestroy."
        )

        super.onDestroy()
    }
}