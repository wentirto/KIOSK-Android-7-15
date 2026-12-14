package com.dpr.kiosk.core.feature.media

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup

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
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi

import androidx.media3.exoplayer.ExoPlayer

import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView

import com.dpr.kiosk.R


@OptIn(UnstableApi::class)
@Composable
fun KioskVideoRenderer(
    videoUrl: String,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppActive by remember {

        mutableStateOf(
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(
                    Lifecycle.State.STARTED
                )
        )
    }

    val exoPlayer =
        remember(videoUrl) {

            Log.d(
                "KioskVideoRenderer",
                "Membuat Video Player"
            )

            Log.d(
                "KioskVideoRenderer",
                "URL: $videoUrl"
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
                        Player.REPEAT_MODE_ONE

                    playWhenReady =
                        false

                    setMediaItem(
                        MediaItem.fromUri(
                            videoUrl
                        )
                    )

                    addListener(
                        object : Player.Listener {

                            override fun onPlaybackStateChanged(
                                playbackState: Int
                            ) {

                                when (playbackState) {

                                    Player.STATE_BUFFERING -> {

                                        Log.d(
                                            "KioskVideoRenderer",
                                            "Video BUFFERING"
                                        )
                                    }

                                    Player.STATE_READY -> {

                                        Log.d(
                                            "KioskVideoRenderer",
                                            "Video READY"
                                        )

                                        if (
                                            isAppActive &&
                                            playWhenReady &&
                                            !isPlaying
                                        ) {

                                            Log.d(
                                                "KioskVideoRenderer",
                                                "Video PLAY"
                                            )

                                            play()
                                        }
                                    }

                                    Player.STATE_ENDED -> {

                                        Log.d(
                                            "KioskVideoRenderer",
                                            "Video ENDED"
                                        )

                                        if (
                                            isAppActive
                                        ) {

                                            seekTo(
                                                0L
                                            )

                                            playWhenReady =
                                                true

                                            play()
                                        }
                                    }

                                    Player.STATE_IDLE -> {

                                        Log.d(
                                            "KioskVideoRenderer",
                                            "Video IDLE"
                                        )
                                    }
                                }
                            }

                            override fun onIsPlayingChanged(
                                isPlaying: Boolean
                            ) {

                                Log.d(
                                    "KioskVideoRenderer",
                                    "isPlaying=$isPlaying"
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
            LifecycleEventObserver { _, event ->

                when (event) {

                    Lifecycle.Event.ON_START -> {

                        Log.d(
                            "KioskVideoRenderer",
                            "Activity ON_START"
                        )

                        isAppActive =
                            true
                    }

                    Lifecycle.Event.ON_RESUME -> {

                        Log.d(
                            "KioskVideoRenderer",
                            "Activity ON_RESUME - Resume Video"
                        )


                        isAppActive =
                            true

                        if (
                            exoPlayer.playbackState ==
                            Player.STATE_IDLE
                        ) {

                            Log.d(
                                "KioskVideoRenderer",
                                "Player IDLE - prepare ulang"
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
                            "KioskVideoRenderer",
                            "Activity ON_PAUSE - Pause Video"
                        )

                        isAppActive =
                            false

                        exoPlayer.playWhenReady =
                            false

                        exoPlayer.pause()
                    }

                    Lifecycle.Event.ON_STOP -> {

                        Log.d(
                            "KioskVideoRenderer",
                            "Activity ON_STOP - Stop Video"
                        )

                        isAppActive =
                            false

                        exoPlayer.playWhenReady =
                            false

                        exoPlayer.pause()
                    }


                    else -> Unit
                }
            }

        lifecycleOwner.lifecycle
            .addObserver(
                observer
            )

        if (
            lifecycleOwner.lifecycle.currentState
                .isAtLeast(
                    Lifecycle.State.STARTED
                )
        ) {

            isAppActive =
                true


            exoPlayer.playWhenReady =
                true


            if (
                exoPlayer.playbackState ==
                Player.STATE_READY
            ) {

                exoPlayer.play()
            }
        }

        onDispose {

            lifecycleOwner.lifecycle
                .removeObserver(
                    observer
                )
        }
    }

    AndroidView(
        modifier = modifier,

        factory = { viewContext ->

            val playerView =
                LayoutInflater
                    .from(viewContext)
                    .inflate(
                        R.layout.view_kiosk_player,
                        null,
                        false
                    ) as PlayerView

            playerView.player =
                exoPlayer

            playerView.useController =
                false

            playerView.keepScreenOn =
                true

            playerView.resizeMode =
                AspectRatioFrameLayout
                    .RESIZE_MODE_FILL

            playerView.layoutParams =
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )

            playerView.clipChildren =
                true

            playerView.clipToPadding =
                true

            playerView
        },

        update = { playerView ->

            if (playerView.player != exoPlayer) {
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

            playerView.clipChildren =
                true

            playerView.clipToPadding =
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
                !exoPlayer.isPlaying
            ) {
                exoPlayer.playWhenReady =
                    true

                exoPlayer.play()
            }
        }
    )

    DisposableEffect(
        exoPlayer
    ) {

        onDispose {

            Log.d(
                "KioskVideoRenderer",
                "Video Renderer dispose."
            )

            exoPlayer.playWhenReady =
                false

            exoPlayer.pause()

            exoPlayer.release()
        }
    }
}