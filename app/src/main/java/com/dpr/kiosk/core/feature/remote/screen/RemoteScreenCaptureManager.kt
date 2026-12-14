package com.dpr.kiosk.feature.remote.screen

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

class RemoteScreenCaptureManager(
    private val context: Context
) {

    companion object {

        private const val TAG =
            "RemoteScreen"

        private const val LIVE_CAPTURE_NAME =
            "DPR-KIOSK-LiveScreen"

        private const val LIVE_FRAME_INTERVAL_MS =
            200L
    }

    private var remoteScreenService:
            RemoteScreenCaptureService? = null

    private var serviceBound =
        false

    private val serviceConnection =
        object : ServiceConnection {

            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?
            ) {

                val binder =
                    service as RemoteScreenCaptureService.LocalBinder

                remoteScreenService =
                    binder.getService()

                serviceBound =
                    true

                Log.d(
                    TAG,
                    "RemoteScreenCaptureService terhubung."
                )
            }

            override fun onServiceDisconnected(
                name: ComponentName?
            ) {

                remoteScreenService =
                    null

                serviceBound =
                    false

                Log.d(
                    TAG,
                    "RemoteScreenCaptureService terputus."
                )
            }
        }

    private var virtualDisplay:
            VirtualDisplay? = null

    private var imageReader:
            ImageReader? = null

    private var liveMediaProjection:
            android.media.projection.MediaProjection? = null

    private var liveCaptureThread:
            HandlerThread? = null

    private var liveCaptureHandler:
            Handler? = null

    private val liveCaptureRunning =
        AtomicBoolean(false)

    private val liveFrameCounter =
        AtomicLong(0L)

    private var lastLiveFrameTime =
        0L

    init {
        bindService()
    }

    private fun bindService() {

        val intent =
            Intent(
                context,
                RemoteScreenCaptureService::class.java
            )

        context.bindService(
            intent,
            serviceConnection,
            Context.BIND_AUTO_CREATE
        )
    }

    private var mediaProjectionPermissionData:
            Intent? = null

    fun createScreenCaptureIntent():
            Intent {

        val mediaProjectionManager =
            context.getSystemService(
                Context.MEDIA_PROJECTION_SERVICE
            ) as android.media.projection.MediaProjectionManager

        return mediaProjectionManager
            .createScreenCaptureIntent()
    }

    fun startCaptureService() {

        val intent =
            Intent(
                context,
                RemoteScreenCaptureService::class.java
            ).apply {

                action =
                    RemoteScreenCaptureService.ACTION_START
            }

        ContextCompat.startForegroundService(
            context,
            intent
        )
    }

    fun setPermissionResult(
        resultCode: Int,
        data: Intent
    ) {

        Log.d(
            TAG,
            "setPermissionResult() dipanggil. " +
                    "resultCode=$resultCode"
        )

        mediaProjectionPermissionData =
            data

        Log.d(
            TAG,
            "MediaProjection permission data disimpan di Manager."
        )

        val intent =
            Intent(
                context,
                RemoteScreenCaptureService::class.java
            ).apply {

                action =
                    RemoteScreenCaptureService
                        .ACTION_SET_PROJECTION

                putExtra(
                    RemoteScreenCaptureService
                        .EXTRA_RESULT_CODE,
                    resultCode
                )

                putExtra(
                    RemoteScreenCaptureService
                        .EXTRA_RESULT_DATA,
                    data
                )
            }

        Log.d(
            TAG,
            "Mengirim hasil permission ke " +
                    "RemoteScreenCaptureService."
        )

        ContextCompat.startForegroundService(
            context,
            intent
        )
    }

    fun isReady(): Boolean {
        return mediaProjectionPermissionData != null
    }

    fun getMediaProjectionPermissionData():
            Intent? {

        mediaProjectionPermissionData?.let {

            Log.d(
                TAG,
                "MediaProjection permission data tersedia di Manager."
            )

            return it
        }

        Log.w(
            TAG,
            "MediaProjection permission data belum tersedia."
        )

        return null
    }

    fun consumeMediaProjectionPermissionData():
            Intent? {

        val data =
            mediaProjectionPermissionData

        mediaProjectionPermissionData =
            null

        if (data != null) {

            Log.d(
                TAG,
                "MediaProjection permission data dikonsumsi " +
                        "untuk WebRtcManager."
            )

            Log.d(
                TAG,
                "Permission data tidak akan digunakan " +
                        "untuk membuat MediaProjection kedua."
            )

        } else {

            Log.w(
                TAG,
                "MediaProjection permission data tidak tersedia."
            )
        }

        return data
    }

    fun captureScreen(): File? {

        val permissionData =
            mediaProjectionPermissionData

        if (permissionData == null) {

            Log.w(
                TAG,
                "captureScreen() dibatalkan. " +
                        "MediaProjection permission sudah dikonsumsi " +
                        "atau belum tersedia."
            )

            return null
        }

        mediaProjectionPermissionData =
            null

        val mediaProjectionManager =
            context.getSystemService(
                Context.MEDIA_PROJECTION_SERVICE
            ) as android.media.projection.MediaProjectionManager

        val projection =
            try {

                mediaProjectionManager.getMediaProjection(
                    android.app.Activity.RESULT_OK,
                    permissionData
                )

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Gagal membuat MediaProjection " +
                            "untuk captureScreen().",
                    exception
                )

                return null
            }

        if (projection == null) {

            Log.e(
                TAG,
                "MediaProjection captureScreen() null."
            )

            return null
        }

        val metrics =
            context.resources
                .displayMetrics

        val width =
            metrics.widthPixels

        val height =
            metrics.heightPixels

        val density =
            metrics.densityDpi

        val reader =
            ImageReader.newInstance(
                width,
                height,
                PixelFormat.RGBA_8888,
                2
            )

        val display =
            try {

                projection.createVirtualDisplay(
                    "DPR-KIOSK-RemoteScreen",
                    width,
                    height,
                    density,
                    DisplayManager
                        .VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    reader.surface,
                    null,
                    Handler(
                        Looper.getMainLooper()
                    )
                )

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Gagal membuat VirtualDisplay " +
                            "untuk captureScreen().",
                    exception
                )

                reader.close()
                projection.stop()

                return null
            }

        var image =
            reader.acquireLatestImage()

        var attempt =
            0

        while (
            image == null &&
            attempt < 10
        ) {

            Thread.sleep(100)

            image =
                reader.acquireLatestImage()

            attempt++
        }

        if (image == null) {

            display?.release()
            reader.close()
            projection.stop()

            return null
        }

        try {

            val bitmap =
                imageToBitmap(
                    image = image,
                    width = width,
                    height = height
                )

            val file =
                File(
                    context.cacheDir,
                    "remote_screen_" +
                            "${System.currentTimeMillis()}.jpg"
                )

            FileOutputStream(file)
                .use { output ->

                    bitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        80,
                        output
                    )
                }

            bitmap.recycle()

            return file

        } finally {

            image.close()

            display?.release()

            reader.close()

            projection.stop()
        }
    }

    fun startLiveCapture(): Boolean {

        if (
            liveCaptureRunning.get()
        ) {

            Log.w(
                TAG,
                "Live capture sudah berjalan."
            )

            return false
        }

        val permissionData =
            mediaProjectionPermissionData

        if (permissionData == null) {

            Log.e(
                TAG,
                "Tidak dapat memulai live capture. " +
                        "MediaProjection permission belum tersedia " +
                        "atau sudah dikonsumsi oleh WebRTC."
            )

            return false
        }

        mediaProjectionPermissionData =
            null

        val mediaProjectionManager =
            context.getSystemService(
                Context.MEDIA_PROJECTION_SERVICE
            ) as android.media.projection.MediaProjectionManager

        val projection =
            try {

                mediaProjectionManager.getMediaProjection(
                    android.app.Activity.RESULT_OK,
                    permissionData
                )

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Gagal membuat MediaProjection " +
                            "untuk legacy live capture.",
                    exception
                )

                return false
            }

        if (projection == null) {

            Log.e(
                TAG,
                "Gagal membuat MediaProjection " +
                        "untuk live capture."
            )

            return false
        }

        liveMediaProjection =
            projection

        val metrics =
            context.resources
                .displayMetrics

        val width =
            metrics.widthPixels

        val height =
            metrics.heightPixels

        val density =
            metrics.densityDpi

        Log.d(
            TAG,
            "Memulai legacy live capture. " +
                    "width=$width, " +
                    "height=$height, " +
                    "density=$density"
        )

        val captureThread =
            HandlerThread(
                "DPR-KIOSK-LiveCapture"
            )

        captureThread.start()

        liveCaptureThread =
            captureThread

        liveCaptureHandler =
            Handler(
                captureThread.looper
            )

        liveCaptureRunning.set(
            true
        )

        liveFrameCounter.set(
            0L
        )

        lastLiveFrameTime =
            0L

        val reader =
            ImageReader.newInstance(
                width,
                height,
                PixelFormat.RGBA_8888,
                2
            )

        imageReader =
            reader

        reader.setOnImageAvailableListener(
            { imageReaderInstance ->

                processLiveFrame(
                    imageReaderInstance,
                    width,
                    height
                )

            },
            liveCaptureHandler
        )

        val display =
            try {

                projection.createVirtualDisplay(
                    LIVE_CAPTURE_NAME,
                    width,
                    height,
                    density,
                    DisplayManager
                        .VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                    reader.surface,
                    null,
                    liveCaptureHandler
                )

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "Gagal membuat VirtualDisplay " +
                            "untuk legacy live capture.",
                    exception
                )

                reader.setOnImageAvailableListener(
                    null,
                    null
                )

                reader.close()

                liveCaptureRunning.set(false)

                captureThread.quitSafely()

                liveCaptureThread = null
                liveCaptureHandler = null

                projection.stop()
                liveMediaProjection = null

                return false
            }

        virtualDisplay =
            display

        Log.d(
            TAG,
            "Legacy live capture berhasil dimulai."
        )

        return true
    }

    private fun processLiveFrame(
        reader: ImageReader,
        width: Int,
        height: Int
    ) {

        if (
            !liveCaptureRunning.get()
        ) {

            return
        }

        val now =
            System.currentTimeMillis()

        if (
            lastLiveFrameTime != 0L &&
            now - lastLiveFrameTime <
            LIVE_FRAME_INTERVAL_MS
        ) {

            reader.acquireLatestImage()
                ?.close()

            return
        }

        lastLiveFrameTime =
            now

        val image =
            reader.acquireLatestImage()
                ?: return

        try {

            val frameNumber =
                liveFrameCounter
                    .incrementAndGet()

            val bitmap =
                imageToBitmap(
                    image = image,
                    width = width,
                    height = height
                )

            Log.d(
                TAG,
                "LIVE FRAME #" +
                        "$frameNumber " +
                        "captured. " +
                        "size=" +
                        "${bitmap.width}x${bitmap.height}"
            )

            bitmap.recycle()

        } catch (exception: Exception) {

            Log.e(
                TAG,
                "Gagal memproses live frame.",
                exception
            )

        } finally {

            image.close()
        }
    }

    fun stopLiveCapture() {

        if (
            !liveCaptureRunning.getAndSet(false)
        ) {

            Log.d(
                TAG,
                "Live capture tidak sedang berjalan."
            )

            return
        }

        Log.d(
            TAG,
            "Menghentikan live capture..."
        )

        imageReader
            ?.setOnImageAvailableListener(
                null,
                null
            )

        virtualDisplay?.release()

        virtualDisplay =
            null

        liveMediaProjection?.stop()

        liveMediaProjection =
            null

        imageReader?.close()

        imageReader =
            null

        liveCaptureThread
            ?.quitSafely()

        liveCaptureThread =
            null

        liveCaptureHandler =
            null

        liveFrameCounter.set(
            0L
        )

        lastLiveFrameTime =
            0L

        Log.d(
            TAG,
            "Live capture berhasil dihentikan."
        )
    }

    private fun imageToBitmap(
        image: Image,
        width: Int,
        height: Int
    ): Bitmap {

        val plane =
            image.planes[0]

        val buffer =
            plane.buffer

        val pixelStride =
            plane.pixelStride

        val rowStride =
            plane.rowStride

        val rowPadding =
            rowStride -
                    pixelStride * width

        val bitmapWidth =
            width +
                    rowPadding / pixelStride

        val bitmap =
            Bitmap.createBitmap(
                bitmapWidth,
                height,
                Bitmap.Config.ARGB_8888
            )

        buffer.rewind()

        bitmap.copyPixelsFromBuffer(
            buffer
        )

        return if (
            bitmapWidth != width
        ) {

            val cropped =
                Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    width,
                    height
                )

            bitmap.recycle()

            cropped

        } else {

            bitmap
        }
    }

    private fun cleanupCaptureResources() {

        stopLiveCapture()

        virtualDisplay?.release()

        virtualDisplay =
            null

        imageReader?.close()

        imageReader =
            null
    }

    fun stop() {

        cleanupCaptureResources()

        val intent =
            Intent(
                context,
                RemoteScreenCaptureService::class.java
            ).apply {

                action =
                    RemoteScreenCaptureService.ACTION_STOP
            }

        context.startService(
            intent
        )

        mediaProjectionPermissionData =
            null

        if (
            serviceBound
        ) {

            context.unbindService(
                serviceConnection
            )

            serviceBound =
                false

            remoteScreenService =
                null
        }
    }
}