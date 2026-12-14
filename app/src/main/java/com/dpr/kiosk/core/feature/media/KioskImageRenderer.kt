package com.dpr.kiosk.core.feature.media

import android.graphics.drawable.Drawable
import android.util.Log

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext

import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest

@Composable
fun KioskImageRenderer(
    imageUrl: String,
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current

    val imageLayoutWidth =
        remember {
            mutableStateOf(0)
        }

    val imageLayoutHeight =
        remember {
            mutableStateOf(0)
        }

    Log.d(
        "KioskImageRenderer",
        "========================================"
    )

    Log.d(
        "KioskImageRenderer",
        "REQUEST IMAGE: $imageUrl"
    )

    val imageRequest =
        ImageRequest.Builder(context)
            .data(imageUrl)

            .memoryCachePolicy(
                CachePolicy.ENABLED
            )

            .diskCachePolicy(
                CachePolicy.ENABLED
            )

            .networkCachePolicy(
                CachePolicy.ENABLED
            )

            .build()

    Box(
        modifier =
            modifier.fillMaxSize(),

        contentAlignment =
            Alignment.Center
    ) {

        AsyncImage(
            model =
                imageRequest,

            contentDescription =
                null,

            modifier =
                Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coordinates ->

                        val width =
                            coordinates.size.width

                        val height =
                            coordinates.size.height

                        if (
                            imageLayoutWidth.value != width ||
                            imageLayoutHeight.value != height
                        ) {

                            imageLayoutWidth.value =
                                width

                            imageLayoutHeight.value =
                                height

                            Log.d(
                                "KioskImageRenderer",
                                "----------------------------------------"
                            )

                            Log.d(
                                "KioskImageRenderer",
                                "ASYNC IMAGE LAYOUT"
                            )

                            Log.d(
                                "KioskImageRenderer",
                                "Layout width : ${width}px"
                            )

                            Log.d(
                                "KioskImageRenderer",
                                "Layout height: ${height}px"
                            )

                            Log.d(
                                "KioskImageRenderer",
                                "----------------------------------------"
                            )
                        }
                    },

            contentScale =
                ContentScale.FillBounds,

            onLoading = {

                Log.d(
                    "KioskImageRenderer",
                    "========================================"
                )

                Log.d(
                    "KioskImageRenderer",
                    "IMAGE LOADING"
                )

                Log.d(
                    "KioskImageRenderer",
                    "URL: $imageUrl"
                )

                Log.d(
                    "KioskImageRenderer",
                    "========================================"
                )
            },

            onSuccess = {

                val drawable =
                    it.result.drawable

                logDrawableInfo(
                    drawable =
                        drawable,

                    imageUrl =
                        imageUrl,

                    layoutWidth =
                        imageLayoutWidth.value,

                    layoutHeight =
                        imageLayoutHeight.value
                )
            },

            onError = {

                Log.e(
                    "KioskImageRenderer",
                    "========================================"
                )

                Log.e(
                    "KioskImageRenderer",
                    "IMAGE ERROR"
                )

                Log.e(
                    "KioskImageRenderer",
                    "URL: $imageUrl"
                )

                Log.e(
                    "KioskImageRenderer",
                    "Error: ${it.result.throwable.message}",
                    it.result.throwable
                )

                Log.e(
                    "KioskImageRenderer",
                    "========================================"
                )
            }
        )
    }
}

private fun logDrawableInfo(
    drawable: Drawable,
    imageUrl: String,
    layoutWidth: Int,
    layoutHeight: Int
) {

    val drawableWidth =
        drawable.intrinsicWidth

    val drawableHeight =
        drawable.intrinsicHeight

    val drawableRatio =
        if (
            drawableWidth > 0 &&
            drawableHeight > 0
        ) {

            drawableWidth.toFloat() /
                    drawableHeight.toFloat()

        } else {

            0f
        }

    val layoutRatio =
        if (
            layoutWidth > 0 &&
            layoutHeight > 0
        ) {

            layoutWidth.toFloat() /
                    layoutHeight.toFloat()

        } else {

            0f
        }

    Log.d(
        "KioskImageRenderer",
        "========================================"
    )

    Log.d(
        "KioskImageRenderer",
        "IMAGE SUCCESS"
    )

    Log.d(
        "KioskImageRenderer",
        "URL:"
    )

    Log.d(
        "KioskImageRenderer",
        imageUrl
    )

    Log.d(
        "KioskImageRenderer",
        "----------------------------------------"
    )

    Log.d(
        "KioskImageRenderer",
        "DRAWABLE / SOURCE"
    )

    Log.d(
        "KioskImageRenderer",
        "Drawable class: ${drawable::class.java.name}"
    )

    Log.d(
        "KioskImageRenderer",
        "Drawable width : ${drawableWidth}px"
    )

    Log.d(
        "KioskImageRenderer",
        "Drawable height: ${drawableHeight}px"
    )

    Log.d(
        "KioskImageRenderer",
        "Drawable ratio : $drawableRatio"
    )

    Log.d(
        "KioskImageRenderer",
        "----------------------------------------"
    )

    Log.d(
        "KioskImageRenderer",
        "ASYNC IMAGE CONTAINER"
    )

    Log.d(
        "KioskImageRenderer",
        "Container width : ${layoutWidth}px"
    )

    Log.d(
        "KioskImageRenderer",
        "Container height: ${layoutHeight}px"
    )

    Log.d(
        "KioskImageRenderer",
        "Container ratio : $layoutRatio"
    )

    Log.d(
        "KioskImageRenderer",
        "----------------------------------------"
    )

    Log.d(
        "KioskImageRenderer",
        "STRETCH MODE"
    )

    Log.d(
        "KioskImageRenderer",
        "ContentScale = FillBounds"
    )

    Log.d(
        "KioskImageRenderer",
        "Image dipaksa memenuhi seluruh Spot."
    )

    Log.d(
        "KioskImageRenderer",
        "Aspect ratio source tidak dipertahankan."
    )

    Log.d(
        "KioskImageRenderer",
        "========================================"
    )
}