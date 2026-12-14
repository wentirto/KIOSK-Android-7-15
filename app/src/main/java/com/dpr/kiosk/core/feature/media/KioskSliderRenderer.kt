package com.dpr.kiosk.core.feature.media

import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import com.dpr.kiosk.core.cache.KioskMediaCache
import com.dpr.kiosk.core.network.model.KioskSliderContent
import com.dpr.kiosk.feature.content.media.MediaErrorBox
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun KioskSliderRenderer(
    contents: List<KioskSliderContent>,
    animation: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val mediaCache =
        remember(context) {
            KioskMediaCache(context)
        }

    Log.d(
        "KioskSliderRenderer",
        "Slider render: contents=${contents.size}, animation=$animation"
    )

    val sortedContents =
        remember(contents) {
            contents.sortedBy { it.sortOrder }
        }

    if (sortedContents.isEmpty()) {
        MediaErrorBox(
            message = "Slider tidak memiliki content",
            modifier = modifier
        )
        return
    }

    var currentIndex by remember {
        mutableIntStateOf(0)
    }

    LaunchedEffect(sortedContents.size) {
        if (currentIndex >= sortedContents.size) {
            currentIndex = 0
        }
    }

    LaunchedEffect(
        currentIndex,
        sortedContents
    ) {
        val currentContent =
            sortedContents[currentIndex]

        val duration =
            currentContent.duration
                .coerceAtLeast(1000L)

        delay(duration)

        currentIndex =
            (currentIndex + 1) %
                    sortedContents.size
    }

    val currentContent =
        sortedContents[currentIndex]

    val normalizedAnimation =
        animation
            ?.trim()
            ?.lowercase()
            ?: "slide"

    Log.d(
        "KioskSliderRenderer",
        "Current slide: " +
                "index=$currentIndex, " +
                "id=${currentContent.id}, " +
                "sortOrder=${currentContent.sortOrder}, " +
                "animation=$normalizedAnimation"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        when (normalizedAnimation) {

            "flip" -> {
                FlipSlider(
                    currentIndex = currentIndex,
                    contents = sortedContents,
                    mediaCache = mediaCache,
                    modifier = Modifier.fillMaxSize()
                )
            }

            "cube" -> {
                CubeSlider(
                    currentIndex = currentIndex,
                    contents = sortedContents,
                    mediaCache = mediaCache,
                    modifier = Modifier.fillMaxSize()
                )
            }

            "coverflow" -> {
                CoverflowSlider(
                    currentIndex = currentIndex,
                    contents = sortedContents,
                    mediaCache = mediaCache,
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                StandardSlider(
                    currentContent = currentContent,
                    contents = sortedContents,
                    mediaCache = mediaCache,
                    animation = normalizedAnimation,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun StandardSlider(
    currentContent: KioskSliderContent,
    contents: List<KioskSliderContent>,
    mediaCache: KioskMediaCache,
    animation: String,
    modifier: Modifier
) {
    val transition: ContentTransform =
        when (animation) {

            "fade" -> {

                fadeIn(
                    animationSpec =
                        tween(700)
                ) togetherWith
                        fadeOut(
                            animationSpec =
                                tween(700)
                        )
            }

            else -> {

                slideInHorizontally(
                    animationSpec =
                        tween(700),

                    initialOffsetX = {
                            fullWidth ->
                        fullWidth
                    }
                ) togetherWith
                        slideOutHorizontally(
                            animationSpec =
                                tween(700),

                            targetOffsetX = {
                                    fullWidth ->
                                -fullWidth
                            }
                        )
            }
        }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .clipToBounds()
    ) {

        AnimatedContent(
            targetState =
                currentContent.id,

            transitionSpec = {
                transition
                    .using(
                        SizeTransform(
                            clip = true
                        )
                    )
            },

            label =
                "slider_standard_transition"
        ) { targetId ->

            val targetContent =
                contents.firstOrNull {
                    it.id == targetId
                }

            if (targetContent == null) {

                MediaErrorBox(
                    message =
                        "Slider content tidak ditemukan.",

                    modifier =
                        Modifier.fillMaxSize()
                )

            } else {

                SliderImage(
                    content =
                        targetContent,

                    mediaCache =
                        mediaCache
                )
            }
        }
    }
}

@Composable
private fun FlipSlider(
    currentIndex: Int,
    contents: List<KioskSliderContent>,
    mediaCache: KioskMediaCache,
    modifier: Modifier
) {
    var displayedIndex by remember {
        mutableIntStateOf(currentIndex)
    }

    var isFlipping by remember {
        androidx.compose.runtime.mutableStateOf(false)
    }

    LaunchedEffect(currentIndex) {

        if (currentIndex == displayedIndex) {
            return@LaunchedEffect
        }

        isFlipping = true

        delay(350)

        displayedIndex =
            currentIndex

        delay(350)

        isFlipping = false
    }

    val displayedContent =
        contents[displayedIndex]

    val targetContent =
        contents[currentIndex]

    Box(
        modifier =
            modifier
                .fillMaxSize()
    ) {

        if (isFlipping) {

            FlipContent(
                oldContent =
                    displayedContent,

                newContent =
                    targetContent,

                mediaCache =
                    mediaCache,

                modifier =
                    Modifier.fillMaxSize()
            )

        } else {

            SliderImage(
                content =
                    displayedContent,

                mediaCache =
                    mediaCache,

                modifier =
                    Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun FlipContent(
    oldContent: KioskSliderContent,
    newContent: KioskSliderContent,
    mediaCache: KioskMediaCache,
    modifier: Modifier
) {
    val rotation =
        remember {
            Animatable(0f)
        }

    LaunchedEffect(
        oldContent.id,
        newContent.id
    ) {

        rotation.snapTo(0f)

        rotation.animateTo(
            targetValue = 180f,

            animationSpec =
                tween(
                    durationMillis = 700
                )
        )
    }

    val angle =
        rotation.value

    if (angle < 90f) {

        Box(
            modifier =
                modifier
                    .graphicsLayer {

                        cameraDistance =
                            12f * density

                        rotationY =
                            angle
                    }
        ) {

            SliderImage(
                content =
                    oldContent,

                mediaCache =
                    mediaCache,

                modifier =
                    Modifier.fillMaxSize()
            )
        }

    } else {

        Box(
            modifier =
                modifier
                    .graphicsLayer {

                        cameraDistance =
                            12f * density

                        rotationY =
                            angle - 180f

                        scaleX =
                            -1f
                    }
        ) {

            SliderImage(
                content =
                    newContent,

                mediaCache =
                    mediaCache,

                modifier =
                    Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun CubeSlider(
    currentIndex: Int,
    contents: List<KioskSliderContent>,
    mediaCache: KioskMediaCache,
    modifier: Modifier
) {
    var displayedIndex by remember {
        mutableIntStateOf(currentIndex)
    }

    var isAnimating by remember {
        androidx.compose.runtime.mutableStateOf(false)
    }

    LaunchedEffect(currentIndex) {

        if (currentIndex == displayedIndex) {
            return@LaunchedEffect
        }

        isAnimating = true

        delay(700)

        displayedIndex =
            currentIndex

        isAnimating = false
    }

    val nextIndex =
        (displayedIndex + 1) %
                contents.size

    val currentContent =
        contents[displayedIndex]

    val nextContent =
        contents[nextIndex]

    val rotation =
        remember {
            Animatable(0f)
        }

    LaunchedEffect(
        currentIndex,
        displayedIndex
    ) {

        if (!isAnimating) {
            return@LaunchedEffect
        }

        rotation.snapTo(0f)

        rotation.animateTo(
            targetValue = -90f,

            animationSpec =
                tween(
                    durationMillis = 700
                )
        )
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
    ) {

        if (!isAnimating) {

            SliderImage(
                content =
                    currentContent,

                mediaCache =
                    mediaCache,

                modifier =
                    Modifier.fillMaxSize()
            )

        } else {

            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {

                            cameraDistance =
                                14f * density

                            rotationY =
                                rotation.value

                            transformOrigin =
                                androidx.compose.ui.graphics
                                    .TransformOrigin(
                                        1f,
                                        0.5f
                                    )
                        }
            ) {

                SliderImage(
                    content =
                        currentContent,

                    mediaCache =
                        mediaCache,

                    modifier =
                        Modifier.fillMaxSize()
                )
            }

            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {

                            cameraDistance =
                                14f * density

                            rotationY =
                                rotation.value + 90f

                            transformOrigin =
                                androidx.compose.ui.graphics
                                    .TransformOrigin(
                                        0f,
                                        0.5f
                                    )
                        }
            ) {

                SliderImage(
                    content =
                        nextContent,

                    mediaCache =
                        mediaCache,

                    modifier =
                        Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun CoverflowSlider(
    currentIndex: Int,
    contents: List<KioskSliderContent>,
    mediaCache: KioskMediaCache,
    modifier: Modifier
) {
    var displayedIndex by remember {
        mutableIntStateOf(currentIndex)
    }

    var isAnimating by remember {
        androidx.compose.runtime.mutableStateOf(false)
    }

    val progress =
        remember {
            Animatable(0f)
        }

    LaunchedEffect(currentIndex) {

        if (currentIndex == displayedIndex) {
            return@LaunchedEffect
        }

        isAnimating = true

        progress.snapTo(0f)

        progress.animateTo(
            targetValue = 1f,

            animationSpec =
                tween(
                    durationMillis = 700
                )
        )

        displayedIndex =
            currentIndex

        progress.snapTo(0f)

        isAnimating = false
    }

    val previousIndex =
        if (displayedIndex == 0) {
            contents.lastIndex
        } else {
            displayedIndex - 1
        }

    val nextIndex =
        (displayedIndex + 1) %
                contents.size

    val previousContent =
        contents[previousIndex]

    val currentContent =
        contents[displayedIndex]

    val nextContent =
        contents[nextIndex]

    val p =
        progress.value

    Box(
        modifier =
            modifier
                .fillMaxSize()
    ) {

        CoverflowItem(
            content =
                previousContent,

            mediaCache =
                mediaCache,

            position =
                -1f - p,

            modifier =
                Modifier.fillMaxSize()
        )

        CoverflowItem(
            content =
                nextContent,

            mediaCache =
                mediaCache,

            position =
                1f - p,

            modifier =
                Modifier.fillMaxSize()
        )

        CoverflowItem(
            content =
                currentContent,

            mediaCache =
                mediaCache,

            position =
                p * 0.15f,

            modifier =
                Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun CoverflowItem(
    content: KioskSliderContent,
    mediaCache: KioskMediaCache,
    position: Float,
    modifier: Modifier
) {
    val distance =
        abs(position)
            .coerceIn(
                0f,
                1.5f
            )

    val scale =
        1f -
                (
                        distance
                            .coerceAtMost(1f) *
                                0.22f
                        )

    val rotation =
        when {

            position < 0f ->
                55f

            position > 0f ->
                -55f

            else ->
                0f
        }

    val translationX =
        position *
                0.58f

    val alpha =
        1f -
                (
                        distance
                            .coerceAtMost(1f) *
                                0.35f
                        )

    Box(
        modifier =
            modifier
                .graphicsLayer {

                    cameraDistance =
                        18f * density

                    scaleX =
                        scale

                    scaleY =
                        scale

                    rotationY =
                        rotation

                    this.translationX =
                        translationX *
                                size.width

                    this.alpha =
                        alpha
                }
    ) {

        SliderImage(
            content =
                content,

            mediaCache =
                mediaCache,

            modifier =
                Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun SliderImage(
    content: KioskSliderContent,
    mediaCache: KioskMediaCache,
    modifier: Modifier = Modifier
) {
    val cachedFile =
        remember(content.id) {
            mediaCache.findSliderFile(
                content.id
            )
        }

    val imageSource =
        cachedFile
            ?.takeIf {
                it.exists() &&
                        it.isFile &&
                        it.length() > 0L
            }
            ?.let {
                "file://${it.absolutePath}"
            }
            ?: (
                    content.url
                        ?: content.file
                    )

    Log.d(
        "KioskSliderRenderer",
        "Slider image: " +
                "id=${content.id}, " +
                "cached=${cachedFile != null}, " +
                "source=$imageSource"
    )

    if (
        !imageSource
            .isNullOrBlank()
    ) {

        KioskImageRenderer(
            imageUrl =
                imageSource,

            modifier =
                modifier.fillMaxSize()
        )

    } else {

        MediaErrorBox(
            message =
                "URL Slider tidak tersedia",

            modifier =
                modifier.fillMaxSize()
        )
    }
}
