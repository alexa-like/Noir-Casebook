package com.example.ui.canvas

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.core.model.AmbientMood
import com.example.core.model.HotspotDefinition
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.ParchmentIvory
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

data class SceneHotspotUiState(
    val definition: HotspotDefinition,
    val isUnlocked: Boolean,
    val isInspected: Boolean,
    val isFullyCollected: Boolean
)

@Composable
fun InteractiveSceneCanvas(
    sceneAssetId: String,
    ambientMood: AmbientMood,
    hotspots: List<SceneHotspotUiState>,
    selectedHotspotId: String?,
    zoomRequestCounter: Int,
    zoomDirection: Float,
    resetCameraCounter: Int,
    onHotspotTapped: (HotspotDefinition) -> Unit,
    onZoomChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "scene_atmosphere")
    val dustPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dust"
    )
    val rainPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain"
    )
    val lampFlicker by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lamp_flicker"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NoirObsidian)
            .clipToBounds()
            .testTag("scene_canvas")
    ) {
        val density = LocalDensity.current
        val viewportWidthPx = with(density) { maxWidth.toPx() }
        val viewportHeightPx = with(density) { maxHeight.toPx() }

        val sceneAspect = 16f / 9f
        val viewportAspect = if (viewportHeightPx > 0f) viewportWidthPx / viewportHeightPx else 1f
        val baseWorldWidthPx: Float
        val baseWorldHeightPx: Float
        if (viewportAspect < sceneAspect) {
            baseWorldHeightPx = viewportHeightPx
            baseWorldWidthPx = viewportHeightPx * sceneAspect
        } else {
            baseWorldWidthPx = viewportWidthPx
            baseWorldHeightPx = viewportWidthPx / sceneAspect
        }

        val minScale = 1f
        val maxScale = 3.0f

        var scale by remember(sceneAssetId) { mutableFloatStateOf(1.0f) }
        var offsetX by remember(sceneAssetId) { mutableFloatStateOf(0f) }
        var offsetY by remember(sceneAssetId) { mutableFloatStateOf(0f) }
        var lastTapFlashPoint by remember { mutableStateOf<Offset?>(null) }
        var lastTapWasDiscovery by remember { mutableStateOf(false) }
        val tapRippleProgress = remember { Animatable(1f) }

        val animScale = remember(sceneAssetId) { Animatable(1.0f) }
        val animOffsetX = remember(sceneAssetId) { Animatable(0f) }
        val animOffsetY = remember(sceneAssetId) { Animatable(0f) }

        fun clampOffsets(targetScale: Float, x: Float, y: Float): Pair<Float, Float> {
            val scaledW = baseWorldWidthPx * targetScale
            val scaledH = baseWorldHeightPx * targetScale
            val maxPanX = max(0f, (scaledW - viewportWidthPx) / 2f)
            val maxPanY = max(0f, (scaledH - viewportHeightPx) / 2f)
            return x.coerceIn(-maxPanX, maxPanX) to y.coerceIn(-maxPanY, maxPanY)
        }

        LaunchedEffect(scale) {
            onZoomChanged(scale)
        }

        LaunchedEffect(resetCameraCounter) {
            if (resetCameraCounter > 0) {
                animScale.snapTo(scale)
                animOffsetX.snapTo(offsetX)
                animOffsetY.snapTo(offsetY)
                launch {
                    animScale.animateTo(1f, spring(stiffness = 260f)) {
                        scale = value
                    }
                }
                launch {
                    animOffsetX.animateTo(0f, spring(stiffness = 260f)) {
                        offsetX = value
                    }
                }
                launch {
                    animOffsetY.animateTo(0f, spring(stiffness = 260f)) {
                        offsetY = value
                    }
                }
            }
        }

        LaunchedEffect(zoomRequestCounter) {
            if (zoomRequestCounter > 0) {
                val targetScale = (scale + zoomDirection).coerceIn(minScale, maxScale)
                val (cx, cy) = clampOffsets(targetScale, offsetX, offsetY)
                animScale.snapTo(scale)
                animOffsetX.snapTo(offsetX)
                animOffsetY.snapTo(offsetY)
                launch {
                    animScale.animateTo(targetScale, spring(stiffness = 320f)) {
                        scale = value
                    }
                }
                launch {
                    animOffsetX.animateTo(cx, spring(stiffness = 320f)) {
                        offsetX = value
                    }
                }
                launch {
                    animOffsetY.animateTo(cy, spring(stiffness = 320f)) {
                        offsetY = value
                    }
                }
            }
        }

        // Smooth camera focus when a discovered hotspot is selected
        LaunchedEffect(selectedHotspotId) {
            val target = hotspots.firstOrNull { it.definition.id == selectedHotspotId }?.definition
            if (target != null && baseWorldWidthPx > 0f && baseWorldHeightPx > 0f) {
                val targetScale = max(scale, 1.35f).coerceIn(minScale, maxScale)
                val desiredOffsetX = (0.5f - target.anchorPoint.x) * baseWorldWidthPx * targetScale
                val desiredOffsetY = (0.5f - target.anchorPoint.y) * baseWorldHeightPx * targetScale
                val (clampedX, clampedY) = clampOffsets(targetScale, desiredOffsetX, desiredOffsetY)

                animScale.snapTo(scale)
                animOffsetX.snapTo(offsetX)
                animOffsetY.snapTo(offsetY)
                launch { animScale.animateTo(targetScale, spring(stiffness = 240f)) { scale = value } }
                launch { animOffsetX.animateTo(clampedX, spring(stiffness = 240f)) { offsetX = value } }
                launch { animOffsetY.animateTo(clampedY, spring(stiffness = 240f)) { offsetY = value } }
            }
        }

        val worldWidthDp = with(density) { baseWorldWidthPx.toDp() }
        val worldHeightDp = with(density) { baseWorldHeightPx.toDp() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(sceneAssetId, baseWorldWidthPx, baseWorldHeightPx) {
                    detectTransformGestures { centroid, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(minScale, maxScale)
                        val scaleFactor = if (scale > 0f) newScale / scale else 1f
                        val viewportCenter = Offset(viewportWidthPx / 2f, viewportHeightPx / 2f)
                        val centroidDelta = centroid - viewportCenter
                        val nextX = (offsetX - centroidDelta.x) * scaleFactor + centroidDelta.x + pan.x
                        val nextY = (offsetY - centroidDelta.y) * scaleFactor + centroidDelta.y + pan.y
                        val (clampedX, clampedY) = clampOffsets(newScale, nextX, nextY)
                        scale = newScale
                        offsetX = clampedX
                        offsetY = clampedY
                    }
                }
                .pointerInput(sceneAssetId, hotspots, baseWorldWidthPx, baseWorldHeightPx) {
                    detectTapGestures(
                        onDoubleTap = { tapOffset ->
                            val targetScale = if (scale < 1.6f) 2.0f else 1.0f
                            val viewportCenter = Offset(viewportWidthPx / 2f, viewportHeightPx / 2f)
                            val relX = (tapOffset.x - viewportCenter.x - offsetX) / (baseWorldWidthPx * scale)
                            val relY = (tapOffset.y - viewportCenter.y - offsetY) / (baseWorldHeightPx * scale)
                            val desiredX = if (targetScale == 1f) 0f else -relX * baseWorldWidthPx * targetScale
                            val desiredY = if (targetScale == 1f) 0f else -relY * baseWorldHeightPx * targetScale
                            val (cx, cy) = clampOffsets(targetScale, desiredX, desiredY)
                            scope.launch {
                                animScale.snapTo(scale)
                                animOffsetX.snapTo(offsetX)
                                animOffsetY.snapTo(offsetY)
                                launch { animScale.animateTo(targetScale, spring(stiffness = 280f)) { scale = value } }
                                launch { animOffsetX.animateTo(cx, spring(stiffness = 280f)) { offsetX = value } }
                                launch { animOffsetY.animateTo(cy, spring(stiffness = 280f)) { offsetY = value } }
                            }
                        },
                        onTap = { tapOffset ->
                            val viewportCenter = Offset(viewportWidthPx / 2f, viewportHeightPx / 2f)
                            val worldLeft = viewportCenter.x + offsetX - (baseWorldWidthPx * scale) / 2f
                            val worldTop = viewportCenter.y + offsetY - (baseWorldHeightPx * scale) / 2f
                            val nx = (tapOffset.x - worldLeft) / (baseWorldWidthPx * scale)
                            val ny = (tapOffset.y - worldTop) / (baseWorldHeightPx * scale)

                            if (nx in 0f..1f && ny in 0f..1f) {
                                // Discover invisible hotspots by tapping directly on scene objects
                                val directMatches = hotspots.filter {
                                    it.definition.normalizedBounds.contains(nx, ny)
                                }
                                val hit = if (directMatches.isNotEmpty()) {
                                    directMatches.minByOrNull { hs ->
                                        val dx = hs.definition.anchorPoint.x - nx
                                        val dy = hs.definition.anchorPoint.y - ny
                                        dx * dx + dy * dy
                                    }
                                } else {
                                    hotspots.minByOrNull { hs ->
                                        val dx = hs.definition.anchorPoint.x - nx
                                        val dy = hs.definition.anchorPoint.y - ny
                                        dx * dx + dy * dy
                                    }?.takeIf { hs ->
                                        val dx = hs.definition.anchorPoint.x - nx
                                        val dy = hs.definition.anchorPoint.y - ny
                                        (dx * dx + dy * dy) < 0.0055f
                                    }
                                }

                                lastTapFlashPoint = Offset(nx, ny)
                                lastTapWasDiscovery = hit != null
                                scope.launch {
                                    tapRippleProgress.snapTo(0f)
                                    tapRippleProgress.animateTo(
                                        targetValue = 1f,
                                        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
                                    )
                                }
                                hit?.let { onHotspotTapped(it.definition) }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // World-space container that pans and zooms smoothly as a unified 2D canvas
            Box(
                modifier = Modifier
                    .size(worldWidthDp, worldHeightDp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offsetX
                        translationY = offsetY
                    }
            ) {
                // Layer 1: Smoothly crossfaded 2D illustrated environment painting
                AnimatedContent(
                    targetState = sceneAssetId,
                    transitionSpec = { fadeIn(tween(380)) togetherWith fadeOut(tween(320)) },
                    label = "scene_crossfade"
                ) { currentAssetId ->
                    val currentRes = SceneAssetRegistry.resolveSceneDrawable(currentAssetId)
                    Image(
                        painter = painterResource(id = currentRes),
                        contentDescription = "Room scene",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Layer 2: Atmospheric lighting, rain, dust & subtle tap feedback (no visible clue markers)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    if (ambientMood == AmbientMood.RAINY_LAMPLIGHT) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x3242B872), Color.Transparent),
                                center = Offset(w * 0.13f, h * 0.50f),
                                radius = w * 0.21f * lampFlicker
                            ),
                            center = Offset(w * 0.13f, h * 0.50f),
                            radius = w * 0.21f * lampFlicker,
                            blendMode = BlendMode.Screen
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2CF2B052), Color.Transparent),
                                center = Offset(w * 0.44f, h * 0.40f),
                                radius = w * 0.23f * lampFlicker
                            ),
                            center = Offset(w * 0.44f, h * 0.40f),
                            radius = w * 0.23f * lampFlicker,
                            blendMode = BlendMode.Screen
                        )
                        for (i in 0 until 18) {
                            val rx = w * (0.60f + (i % 6) * 0.022f)
                            val ryStart = h * (((rainPhase + i * 0.17f) % 1f) * 0.46f + 0.14f)
                            drawLine(
                                color = MoonlightBlue.copy(alpha = 0.22f),
                                start = Offset(rx, ryStart),
                                end = Offset(rx - w * 0.006f, ryStart + h * 0.045f),
                                strokeWidth = 1.6f
                            )
                        }
                    } else {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2A7CA6D4), Color.Transparent),
                                center = Offset(w * 0.53f, h * 0.38f),
                                radius = w * 0.26f * lampFlicker
                            ),
                            center = Offset(w * 0.53f, h * 0.38f),
                            radius = w * 0.26f * lampFlicker,
                            blendMode = BlendMode.Screen
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2EF2B864), Color.Transparent),
                                center = Offset(w * 0.72f, h * 0.45f),
                                radius = w * 0.19f * lampFlicker
                            ),
                            center = Offset(w * 0.72f, h * 0.45f),
                            radius = w * 0.19f * lampFlicker,
                            blendMode = BlendMode.Screen
                        )
                        for (i in 0 until 22) {
                            val rx = w * (0.45f + (i % 9) * 0.055f)
                            val ryStart = h * (((rainPhase + i * 0.13f) % 1f) * 0.65f + 0.08f)
                            drawLine(
                                color = MoonlightBlue.copy(alpha = 0.24f),
                                start = Offset(rx, ryStart),
                                end = Offset(rx - w * 0.008f, ryStart + h * 0.055f),
                                strokeWidth = 1.8f
                            )
                        }
                    }

                    // Drifting atmospheric dust motes
                    for (i in 0 until 20) {
                        val baseX = ((i * 73) % 100) / 100f
                        val baseY = ((i * 41) % 100) / 100f
                        val dx = sin(dustPhase + i * 0.7f) * 0.012f
                        val dy = cos(dustPhase * 0.8f + i * 0.9f) * 0.015f
                        drawCircle(
                            color = ParchmentIvory.copy(alpha = 0.12f + (i % 3) * 0.04f),
                            radius = (1.5f + (i % 3)) * (1f / scale.coerceAtLeast(1f)),
                            center = Offset(w * (baseX + dx), h * (baseY + dy))
                        )
                    }

                    // Subtle natural tap feedback
                    lastTapFlashPoint?.let { pt ->
                        val p = tapRippleProgress.value
                        if (p < 0.99f) {
                            val invScale = 1f / scale.coerceAtLeast(1f)
                            val rippleColor = if (lastTapWasDiscovery) BrassBright else ParchmentIvory
                            val maxAlpha = if (lastTapWasDiscovery) 0.70f else 0.28f
                            val maxRadius = if (lastTapWasDiscovery) 30f else 18f
                            drawCircle(
                                color = rippleColor.copy(alpha = (1f - p) * maxAlpha),
                                radius = (6f + p * maxRadius) * invScale,
                                center = Offset(w * pt.x, h * pt.y),
                                style = Stroke(width = (if (lastTapWasDiscovery) 2.2f else 1.4f) * invScale)
                            )
                        }
                    }
                }
            }

            // Layer 3: Cinematic noir edge vignette
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, NoirObsidian.copy(alpha = 0.50f)),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = max(size.width, size.height) * 0.74f
                    )
                )
            }
        }
    }
}
