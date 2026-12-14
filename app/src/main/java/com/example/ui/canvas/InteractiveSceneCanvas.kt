package com.example.ui.canvas

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.core.model.AmbientMood
import com.example.core.model.HotspotCategory
import com.example.core.model.HotspotDefinition
import com.example.core.model.HotspotOverlayStyle
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.UltravioletCyan
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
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
    showClueMarkers: Boolean,
    zoomRequestCounter: Int,
    zoomDirection: Float,
    resetCameraCounter: Int,
    onHotspotTapped: (HotspotDefinition) -> Unit,
    onZoomChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val drawableRes = SceneAssetRegistry.resolveSceneDrawable(sceneAssetId)
    val painter = painterResource(id = drawableRes)
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "scene_atmosphere")
    val pulsePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )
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

        // Scene artwork is 16:9. Compute world canvas size so the entire scene fills height
        // and allows smooth horizontal panning even at 1x zoom on portrait phones!
        val sceneAspect = 16f / 9f
        val viewportAspect = if (viewportHeightPx > 0f) viewportWidthPx / viewportHeightPx else 1f
        val baseWorldWidthPx: Float
        val baseWorldHeightPx: Float
        if (viewportAspect < sceneAspect) {
            // Portrait / taller viewport: fit height, pan horizontally across the wide painting
            baseWorldHeightPx = viewportHeightPx
            baseWorldWidthPx = viewportHeightPx * sceneAspect
        } else {
            // Wide tablet / landscape viewport: fit width
            baseWorldWidthPx = viewportWidthPx
            baseWorldHeightPx = viewportWidthPx / sceneAspect
        }

        val minScale = 1f
        val maxScale = 3.0f

        var scale by remember(sceneAssetId) { mutableFloatStateOf(1.0f) }
        var offsetX by remember(sceneAssetId) { mutableFloatStateOf(0f) }
        var offsetY by remember(sceneAssetId) { mutableFloatStateOf(0f) }
        var lastTapFlashPoint by remember { mutableStateOf<Offset?>(null) }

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

        // Smooth camera focus when a hotspot is selected
        LaunchedEffect(selectedHotspotId) {
            val target = hotspots.firstOrNull { it.definition.id == selectedHotspotId }?.definition
            if (target != null && baseWorldWidthPx > 0f && baseWorldHeightPx > 0f) {
                val targetScale = max(scale, 1.45f).coerceIn(minScale, maxScale)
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
                            // Convert viewport tap coordinate to normalized scene coordinate (0..1)
                            val viewportCenter = Offset(viewportWidthPx / 2f, viewportHeightPx / 2f)
                            val worldLeft = viewportCenter.x + offsetX - (baseWorldWidthPx * scale) / 2f
                            val worldTop = viewportCenter.y + offsetY - (baseWorldHeightPx * scale) / 2f
                            val nx = (tapOffset.x - worldLeft) / (baseWorldWidthPx * scale)
                            val ny = (tapOffset.y - worldTop) / (baseWorldHeightPx * scale)

                            if (nx in 0f..1f && ny in 0f..1f) {
                                lastTapFlashPoint = Offset(nx, ny)
                                // First check exact bounds, then fall back to generous anchor radius
                                val directHit = hotspots.firstOrNull {
                                    it.definition.normalizedBounds.contains(nx, ny)
                                }
                                val proximityHit = directHit ?: hotspots.minByOrNull { hs ->
                                    val dx = hs.definition.anchorPoint.x - nx
                                    val dy = hs.definition.anchorPoint.y - ny
                                    dx * dx + dy * dy
                                }?.takeIf { hs ->
                                    val dx = hs.definition.anchorPoint.x - nx
                                    val dy = hs.definition.anchorPoint.y - ny
                                    (dx * dx + dy * dy) < 0.0045f
                                }
                                proximityHit?.let { onHotspotTapped(it.definition) }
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
                // Layer 1: High-detail 2D illustrated environment painting
                Image(
                    painter = painter,
                    contentDescription = "Interactive detective crime scene",
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )

                // Layer 2: Custom 2D Canvas atmospheric lighting, rain, dust & forensic reticles
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Atmospheric lighting glow pools
                    if (ambientMood == AmbientMood.RAINY_LAMPLIGHT) {
                        // Emerald banker lamp & warm floor lamp glow
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2E42B872), Color.Transparent),
                                center = Offset(w * 0.13f, h * 0.50f),
                                radius = w * 0.20f
                            ),
                            center = Offset(w * 0.13f, h * 0.50f),
                            radius = w * 0.20f,
                            blendMode = BlendMode.Screen
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x28F2B052), Color.Transparent),
                                center = Offset(w * 0.44f, h * 0.40f),
                                radius = w * 0.22f
                            ),
                            center = Offset(w * 0.44f, h * 0.40f),
                            radius = w * 0.22f,
                            blendMode = BlendMode.Screen
                        )
                        // Rain streaks across tall French windows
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
                        // Study Moonlight & desk spotlight
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x267CA6D4), Color.Transparent),
                                center = Offset(w * 0.53f, h * 0.38f),
                                radius = w * 0.25f
                            ),
                            center = Offset(w * 0.53f, h * 0.38f),
                            radius = w * 0.25f,
                            blendMode = BlendMode.Screen
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x2AF2B864), Color.Transparent),
                                center = Offset(w * 0.72f, h * 0.45f),
                                radius = w * 0.18f
                            ),
                            center = Offset(w * 0.72f, h * 0.45f),
                            radius = w * 0.18f,
                            blendMode = BlendMode.Screen
                        )
                        // Storm rain streaks outside balcony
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

                    // Hotspot interactive reticles & selection highlight
                    hotspots.forEach { hs ->
                        val def = hs.definition
                        val cx = w * def.anchorPoint.x
                        val cy = h * def.anchorPoint.y
                        val isSelected = def.id == selectedHotspotId

                        val ringColor = when {
                            isSelected -> BrassBright
                            !hs.isUnlocked -> CrimsonClue
                            hs.isFullyCollected -> EmeraldVerified
                            def.overlayStyle == HotspotOverlayStyle.FORENSIC_TRACE -> UltravioletCyan
                            else -> BrassAmber
                        }

                        if (showClueMarkers || isSelected) {
                            val invScale = 1f / scale.coerceAtLeast(1f)
                            if (!hs.isFullyCollected || isSelected) {
                                val expandRadius = (16f + pulsePhase * 22f) * invScale
                                val pulseAlpha = ((1f - pulsePhase) * 0.65f).coerceIn(0f, 1f)
                                drawCircle(
                                    color = ringColor.copy(alpha = pulseAlpha),
                                    radius = expandRadius,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 2.2f * invScale)
                                )
                            }

                            // Subtle bounding highlight when selected
                            if (isSelected) {
                                val b = def.normalizedBounds
                                drawRect(
                                    color = ringColor.copy(alpha = 0.14f),
                                    topLeft = Offset(w * b.left, h * b.top),
                                    size = androidx.compose.ui.geometry.Size(
                                        w * (b.right - b.left),
                                        h * (b.bottom - b.top)
                                    )
                                )
                                drawRect(
                                    color = ringColor.copy(alpha = 0.7f),
                                    topLeft = Offset(w * b.left, h * b.top),
                                    size = androidx.compose.ui.geometry.Size(
                                        w * (b.right - b.left),
                                        h * (b.bottom - b.top)
                                    ),
                                    style = Stroke(
                                        width = 2f * invScale,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                    )
                                )
                            }
                        }
                    }

                    // Tap ripple feedback dot
                    lastTapFlashPoint?.let { pt ->
                        drawCircle(
                            color = BrassBright.copy(alpha = 0.35f),
                            radius = 12f / scale.coerceAtLeast(1f),
                            center = Offset(w * pt.x, h * pt.y),
                            style = Stroke(width = 2f / scale.coerceAtLeast(1f))
                        )
                    }
                }

                // Layer 3: Crisp interactive hotspot pins (minimum 48dp touch targets!)
                if (showClueMarkers) {
                    hotspots.forEach { hs ->
                        val def = hs.definition
                        val isSelected = def.id == selectedHotspotId
                        val pinX = (baseWorldWidthPx * def.anchorPoint.x).roundToInt()
                        val pinY = (baseWorldHeightPx * def.anchorPoint.y).roundToInt()
                        val pinHalfPx = with(density) { 24.dp.toPx().roundToInt() }

                        val badgeColor = when {
                            isSelected -> BrassBright
                            !hs.isUnlocked -> CrimsonClue
                            hs.isFullyCollected -> EmeraldVerified
                            def.overlayStyle == HotspotOverlayStyle.FORENSIC_TRACE -> UltravioletCyan
                            else -> BrassAmber
                        }

                        val iconVector = when {
                            !hs.isUnlocked -> Icons.Default.Lock
                            hs.isFullyCollected -> Icons.Default.Check
                            def.category == HotspotCategory.DOORWAY -> Icons.AutoMirrored.Filled.ArrowForward
                            else -> Icons.Default.Search
                        }

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(pinX - pinHalfPx, pinY - pinHalfPx) }
                                .size(48.dp)
                                .graphicsLayer {
                                    // Keep marker legible without ballooning when zoomed in
                                    val counterScale = (1f / scale.coerceAtLeast(1f)).coerceIn(0.45f, 1f)
                                    scaleX = counterScale
                                    scaleY = counterScale
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                onClick = { onHotspotTapped(def) },
                                shape = RoundedCornerShape(50),
                                color = NoirSlate.copy(alpha = if (hs.isFullyCollected) 0.72f else 0.92f),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (isSelected) 2.dp else 1.2.dp,
                                    color = badgeColor
                                ),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .size(34.dp)
                                    .testTag("hotspot_${def.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = def.title,
                                        tint = badgeColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Layer 4: Cinematic noir edge vignette
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, NoirObsidian.copy(alpha = 0.55f)),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = max(size.width, size.height) * 0.72f
                    )
                )
            }

            // Optional floating label chip for currently selected hotspot
            val selectedDef = hotspots.firstOrNull { it.definition.id == selectedHotspotId }?.definition
            if (selectedDef != null) {
                Surface(
                    color = NoirSlate.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrassAmber.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(top = 12.dp)
                ) {
                    Text(
                        text = selectedDef.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = ParchmentIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
