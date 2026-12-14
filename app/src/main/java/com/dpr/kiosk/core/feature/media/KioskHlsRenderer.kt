package com.dpr.kiosk.core.feature.media

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.ViewGroup
import android.widget.FrameLayout

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi

import androidx.media3.exoplayer.ExoPlayer

import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView


@OptIn(UnstableApi::class)
@Composable
fun KioskHlsRenderer(
    hlsUrl: String,
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current

    val lifecycleOwner =
        LocalLifecycleOwner.current

    var isAppActive by remember {

        mutableStateOf(
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(
                    Lifecycle.State.STARTED
                )
        )
    }

    val mainHandler =
        remember {

            Handler(
                Looper.getMainLooper()
            )
        }

    val exoPlayer =
        remember(hlsUrl) {

            Log.d(
                "KioskHlsRenderer",
                "Membuat HLS Player. URL: $hlsUrl"
            )

            ExoPlayer.Builder(context)
                .build()
                .apply {

                    val audioAttributes =
                        AudioAttributes.Builder()
                            .setUsage(
                                C.USAGE_MEDIA
                            )
                            .setContentType(
                                C.AUDIO_CONTENT_TYPE_MOVIE
                            )
                            .build()

                    setAudioAttributes(
                        audioAttributes,
                        false
                    )

                    repeatMode =
                        Player.REPEAT_MODE_OFF

                    playWhenReady =
                        false

                    val mediaItem =
                        MediaItem.Builder()
                            .setUri(hlsUrl)
                            .build()

                    setMediaItem(
                        mediaItem
                    )

                    addListener(
                        object : Player.Listener {

                            override fun onPlaybackStateChanged(
                                playbackState: Int
                            ) {

                                if (
                                    playbackState !=
                                    Player.STATE_ENDED
                                ) {
                                    return
                                }

                                val active =
                                    lifecycleOwner.lifecycle
                                        .currentState
                                        .isAtLeast(
                                            Lifecycle.State.RESUMED
                                        )

                                if (!active) {

                                    Log.d(
                                        "KioskHlsRenderer",
                                        "HLS STATE_ENDED tetapi Activity tidak RESUMED. Tidak restart."
                                    )

                                    return
                                }

                                Log.w(
                                    "KioskHlsRenderer",
                                    "HLS mencapai STATE_ENDED."
                                )

                                mainHandler
                                    .removeCallbacksAndMessages(
                                        null
                                    )

                                mainHandler.postDelayed(
                                    {

                                        val stillActive =
                                            lifecycleOwner
                                                .lifecycle
                                                .currentState
                                                .isAtLeast(
                                                    Lifecycle.State.RESUMED
                                                )

                                        if (!stillActive) {

                                            Log.d(
                                                "KioskHlsRenderer",
                                                "Restart HLS dibatalkan karena Activity sudah background."
                                            )

                                            return@postDelayed
                                        }

                                        if (!isPlaying) {

                                            Log.d(
                                                "KioskHlsRenderer",
                                                "Restart HLS setelah STATE_ENDED."
                                            )

                                            seekToDefaultPosition()

                                            prepare()

                                            playWhenReady =
                                                true

                                            play()
                                        }

                                    },
                                    1000
                                )
                            }

                            override fun onPlayerError(
                                error: PlaybackException
                            ) {

                                Log.e(
                                    "KioskHlsRenderer",
                                    "HLS PLAYER ERROR: ${error.message}",
                                    error
                                )

                                val active =
                                    lifecycleOwner.lifecycle
                                        .currentState
                                        .isAtLeast(
                                            Lifecycle.State.RESUMED
                                        )

                                if (!active) {

                                    Log.d(
                                        "KioskHlsRenderer",
                                        "HLS error saat background. Retry dibatalkan."
                                    )

                                    return
                                }

                                mainHandler
                                    .removeCallbacksAndMessages(
                                        null
                                    )

                                mainHandler.postDelayed(
                                    {

                                        val stillActive =
                                            lifecycleOwner
                                                .lifecycle
                                                .currentState
                                                .isAtLeast(
                                                    Lifecycle.State.RESUMED
                                                )

                                        if (!stillActive) {

                                            Log.d(
                                                "KioskHlsRenderer",
                                                "Reconnect HLS dibatalkan karena Activity background."
                                            )

                                            return@postDelayed
                                        }

                                        Log.d(
                                            "KioskHlsRenderer",
                                            "Mencoba reconnect HLS."
                                        )

                                        playWhenReady =
                                            false

                                        pause()

                                        stop()

                                        setMediaItem(
                                            MediaItem.fromUri(
                                                hlsUrl
                                            )
                                        )

                                        prepare()

                                        val activeBeforePlay =
                                            lifecycleOwner
                                                .lifecycle
                                                .currentState
                                                .isAtLeast(
                                                    Lifecycle.State.RESUMED
                                                )

                                        if (
                                            activeBeforePlay
                                        ) {

                                            playWhenReady =
                                                true

                                            play()

                                        } else {

                                            playWhenReady =
                                                false
                                        }

                                    },
                                    3000
                                )
                            }
                        }
                    )

                    prepare()
                }
        }

    DisposableEffect(
        lifecycleOwner,
        exoPlayer
    ) {

        val observer =
            LifecycleEventObserver {
                    _,
                    event ->

                when (event) {

                    Lifecycle.Event.ON_START -> {

                        Log.d(
                            "KioskHlsRenderer",
                            "Activity ON_START"
                        )

                        isAppActive =
                            true
                    }

                    Lifecycle.Event.ON_RESUME -> {

                        Log.d(
                            "KioskHlsRenderer",
                            "Activity ON_RESUME - HLS Play"
                        )

                        isAppActive =
                            true

                        if (
                            exoPlayer.playbackState ==
                            Player.STATE_IDLE
                        ) {

                            Log.d(
                                "KioskHlsRenderer",
                                "HLS player IDLE - prepare ulang."
                            )

                            exoPlayer.prepare()
                        }

                        exoPlayer.playWhenReady =
                            true

                        if (
                            exoPlayer.playbackState ==
                            Player.STATE_READY
                        ) {

                            exoPlayer.play()
                        }
                    }

                    Lifecycle.Event.ON_PAUSE -> {

                        Log.d(
                            "KioskHlsRenderer",
                            "Activity ON_PAUSE - HLS Pause"
                        )

                        isAppActive =
                            false

                        mainHandler
                            .removeCallbacksAndMessages(
                                null
                            )

                        exoPlayer.playWhenReady =
                            false

                        exoPlayer.pause()
                    }

                    Lifecycle.Event.ON_STOP -> {

                        Log.d(
                            "KioskHlsRenderer",
                            "Activity ON_STOP - HLS Stop"
                        )

                        isAppActive =
                            false

                        mainHandler
                            .removeCallbacksAndMessages(
                                null
                            )

                        exoPlayer.playWhenReady =
                            false

                        exoPlayer.stop()
                    }

                    else -> Unit
                }
            }

        lifecycleOwner.lifecycle
            .addObserver(observer)

        if (
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(
                    Lifecycle.State.STARTED
                )
        ) {

            isAppActive =
                true

            if (
                lifecycleOwner.lifecycle.currentState
                    .isAtLeast(
                        Lifecycle.State.RESUMED
                    )
            ) {

                exoPlayer.playWhenReady =
                    true
            }
        }

        onDispose {

            lifecycleOwner.lifecycle
                .removeObserver(observer)
        }
    }

    AndroidView(
        modifier = modifier,

        factory = {

            PlayerView(context).apply {

                player =
                    exoPlayer

                useController =
                    false

                keepScreenOn =
                    true

                resizeMode =
                    AspectRatioFrameLayout
                        .RESIZE_MODE_FILL

                layoutParams =
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
            }
        },

        update = { playerView ->

            if (
                playerView.player != exoPlayer
            ) {
                playerView.player =
                    exoPlayer
            }

            playerView.resizeMode =
                AspectRatioFrameLayout
                    .RESIZE_MODE_FILL

            playerView.useController =
                false

            playerView.keepScreenOn =
                true

            val lifecycleActive =
                lifecycleOwner.lifecycle.currentState
                    .isAtLeast(
                        Lifecycle.State.RESUMED
                    )

            if (
                lifecycleActive &&
                isAppActive &&
                exoPlayer.playbackState ==
                Player.STATE_READY &&
                !exoPlayer.isPlaying &&
                exoPlayer.playWhenReady
            ) {
                exoPlayer.play()
            }
        }
    )

    DisposableEffect(exoPlayer) {

        onDispose {

            Log.d(
                "KioskHlsRenderer",
                "HLS Renderer keluar dari Composition."
            )

            mainHandler
                .removeCallbacksAndMessages(
                    null
                )

            exoPlayer.playWhenReady =
                false

            exoPlayer.pause()

            exoPlayer.release()
        }
    }
}