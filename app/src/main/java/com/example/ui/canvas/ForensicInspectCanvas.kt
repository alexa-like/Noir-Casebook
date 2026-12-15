package com.example.ui.canvas

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.example.core.model.ForensicVisualType
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.FogSilver
import com.example.ui.theme.LeatherCover
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.UltravioletCyan
import com.example.ui.theme.UltravioletViolet
import kotlin.math.roundToInt

@Composable
fun ForensicInspectCanvas(
    visualType: ForensicVisualType,
    uvModeEnabled: Boolean,
    onUvSwept: () -> Unit,
    modifier: Modifier = Modifier
) {
    var lensNormalized by remember(visualType) { mutableStateOf(Offset(0.5f, 0.5f)) }
    var targetRotationDeg by remember(visualType) { mutableFloatStateOf(0f) }
    var showingBack by remember(visualType) { mutableStateOf(false) }

    val animatedRotationDeg by animateFloatAsState(
        targetValue = targetRotationDeg,
        animationSpec = tween(220),
        label = "artifact_inspect_rotation"
    )
    val animatedFlipDeg by animateFloatAsState(
        targetValue = if (showingBack) 180f else 0f,
        animationSpec = tween(320),
        label = "artifact_flip_y"
    )
    val isBackFaceVisible = animatedFlipDeg >= 90f
    val density = LocalDensity.current.density
    val textMeasurer = rememberTextMeasurer()
    val paintedDrawable = remember(visualType) { SceneAssetRegistry.resolveEvidenceDrawable(visualType) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NoirObsidian)
            .border(
                1.dp,
                if (uvModeEnabled) UltravioletCyan.copy(alpha = 0.72f) else BrassMuted.copy(alpha = 0.55f),
                RoundedCornerShape(14.dp)
            )
            .pointerInput(visualType, uvModeEnabled) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val nx = (change.position.x / size.width.toFloat()).coerceIn(0.1f, 0.9f)
                    val ny = (change.position.y / size.height.toFloat()).coerceIn(0.1f, 0.9f)
                    lensNormalized = Offset(nx, ny)
                    if (uvModeEnabled) {
                        onUvSwept()
                    } else {
                        targetRotationDeg = (targetRotationDeg + dragAmount.x * 0.45f) % 360f
                    }
                }
            }
            .pointerInput(visualType, uvModeEnabled) {
                detectTapGestures { pos ->
                    val nx = (pos.x / size.width.toFloat()).coerceIn(0.1f, 0.9f)
                    val ny = (pos.y / size.height.toFloat()).coerceIn(0.1f, 0.9f)
                    lensNormalized = Offset(nx, ny)
                    if (uvModeEnabled) onUvSwept()
                }
            }
            .testTag("forensic_inspect_canvas")
    ) {
        // Desk mat background & subtle grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1A1E28), NoirObsidian),
                    center = Offset(w / 2f, h / 2f),
                    radius = maxOf(w, h) * 0.72f
                )
            )
            val step = 28.dp.toPx()
            var gx = step
            while (gx < w) {
                drawLine(BrassMuted.copy(alpha = 0.08f), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += step
            }
            var gy = step
            while (gy < h) {
                drawLine(BrassMuted.copy(alpha = 0.08f), Offset(0f, gy), Offset(w, gy), 1f)
                gy += step
            }
        }

        // Rotating & Flipping Physical Specimen Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .graphicsLayer {
                    rotationZ = animatedRotationDeg
                    rotationY = if (isBackFaceVisible) animatedFlipDeg - 180f else animatedFlipDeg
                    cameraDistance = 12f * density
                },
            contentAlignment = Alignment.Center
        ) {
            if (!isBackFaceVisible && paintedDrawable != null) {
                PaintedSpecimenView(
                    visualType = visualType,
                    drawableRes = paintedDrawable,
                    uvModeEnabled = uvModeEnabled,
                    textMeasurer = textMeasurer
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArtifactIllustration(
                        type = visualType,
                        w = size.width,
                        h = size.height,
                        uv = uvModeEnabled,
                        isBackView = isBackFaceVisible,
                        textMeasurer = textMeasurer
                    )
                }
            }
        }

        // Top UV Beam / Examination Loupe Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val lx = w * lensNormalized.x
            val ly = h * lensNormalized.y
            if (uvModeEnabled) {
                val radius = minOf(w, h) * 0.35f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            UltravioletCyan.copy(alpha = 0.32f),
                            UltravioletViolet.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(lx, ly),
                        radius = radius
                    ),
                    center = Offset(lx, ly),
                    radius = radius
                )
                drawCircle(
                    color = UltravioletCyan.copy(alpha = 0.8f),
                    radius = radius * 0.72f,
                    center = Offset(lx, ly),
                    style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)))
                )
            } else {
                val loupeR = minOf(w, h) * 0.18f
                drawCircle(
                    color = BrassAmber.copy(alpha = 0.32f),
                    radius = loupeR,
                    center = Offset(lx, ly),
                    style = Stroke(width = 1.4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)))
                )
                drawCircle(
                    color = BrassBright.copy(alpha = 0.6f),
                    radius = 2.dp.toPx(),
                    center = Offset(lx, ly)
                )
            }
        }

        // Top-Left Front/Back Flip Chip (48dp accessible touch box)
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .minimumInteractiveComponentSize()
                .clickable { showingBack = !showingBack }
                .padding(6.dp)
                .testTag("forensic_flip_button"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = LeatherCover.copy(alpha = 0.88f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.6f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Flip,
                        contentDescription = if (showingBack) "Show front view" else "Show back view",
                        tint = BrassBright,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (showingBack) "Back" else "Front",
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentIvory
                    )
                }
            }
        }

        // Top-Right Rotate Chip (48dp accessible touch box)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .minimumInteractiveComponentSize()
                .clickable { targetRotationDeg = ((targetRotationDeg + 45f) % 360f) }
                .padding(6.dp)
                .testTag("forensic_rotate_button"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = LeatherCover.copy(alpha = 0.88f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.6f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.RotateRight,
                        contentDescription = "Rotate 45 degrees",
                        tint = BrassBright,
                        modifier = Modifier.size(14.dp)
                    )
                    val displayDeg = ((animatedRotationDeg % 360f) + 360f).roundToInt() % 360
                    Text(
                        text = if (displayDeg == 0) "Turn" else "$displayDeg°",
                        style = MaterialTheme.typography.labelSmall,
                        color = ParchmentIvory
                    )
                }
            }
        }

        Text(
            text = if (uvModeEnabled) "Move UV light over item" else "Drag to turn · Tap Flip for other side",
            style = MaterialTheme.typography.labelSmall,
            color = if (uvModeEnabled) UltravioletCyan else FogSilver.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun PaintedSpecimenView(
    visualType: ForensicVisualType,
    drawableRes: Int,
    uvModeEnabled: Boolean,
    textMeasurer: TextMeasurer
) {
    val shape = when (visualType) {
        ForensicVisualType.VINYL_RECORD -> CircleShape
        ForensicVisualType.UV_PHOTOGRAPH -> RoundedCornerShape(6.dp)
        else -> RoundedCornerShape(14.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxSize(0.92f)
            .clip(shape)
            .then(
                if (visualType == ForensicVisualType.UV_PHOTOGRAPH) {
                    Modifier
                        .background(ParchmentIvory)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                } else {
                    Modifier.border(1.dp, BrassMuted.copy(alpha = 0.45f), shape)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPaintedSpecimenOverlay(
                type = visualType,
                w = size.width,
                h = size.height,
                uv = uvModeEnabled,
                detailed = minOf(size.width, size.height) >= 120f,
                textMeasurer = textMeasurer
            )
        }
    }
}

@Composable
fun ArtifactThumbnailCanvas(
    visualType: ForensicVisualType,
    uvVerified: Boolean = false,
    modifier: Modifier = Modifier
) {
    val paintedDrawable = remember(visualType) { SceneAssetRegistry.resolveEvidenceDrawable(visualType) }
    val textMeasurer = rememberTextMeasurer()

    if (paintedDrawable != null) {
        Box(modifier = modifier.background(NoirObsidian)) {
            Image(
                painter = painterResource(id = paintedDrawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (visualType == ForensicVisualType.VINYL_RECORD) Modifier.clip(CircleShape) else Modifier)
            )
            if (uvVerified) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawPaintedSpecimenOverlay(
                        type = visualType,
                        w = size.width,
                        h = size.height,
                        uv = true,
                        detailed = false,
                        textMeasurer = textMeasurer
                    )
                }
            }
        }
    } else {
        Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF1F242E), NoirObsidian),
                    center = Offset(w / 2f, h / 2f),
                    radius = maxOf(w, h) * 0.78f
                )
            )
            drawArtifactIllustration(
                type = visualType,
                w = w,
                h = h,
                uv = uvVerified,
                isBackView = false,
                textMeasurer = textMeasurer
            )
        }
    }
}

internal fun DrawScope.drawArtifactIllustration(
    type: ForensicVisualType,
    w: Float,
    h: Float,
    uv: Boolean,
    isBackView: Boolean = false,
    textMeasurer: TextMeasurer
) {
    val detailed = minOf(w, h) >= 120f
    when (type) {
        ForensicVisualType.CONCERT_PROGRAM,
        ForensicVisualType.PROVENANCE_LEDGER,
        ForensicVisualType.TELEPHONE_MEMO,
        ForensicVisualType.CLEANING_STUB,
        ForensicVisualType.POLICE_AFFIDAVIT -> drawDocumentArtifact(type, w, h, uv, isBackView, textMeasurer)

        ForensicVisualType.SHATTERED_WATCH,
        ForensicVisualType.BRASS_KEY,
        ForensicVisualType.STUDY_KEY,
        ForensicVisualType.CROOKED_PORTRAIT,
        ForensicVisualType.WALL_SAFE,
        ForensicVisualType.OAK_DOOR,
        ForensicVisualType.COAT_RACK,
        ForensicVisualType.DESK_LAMP,
        ForensicVisualType.VICTIM_SCENE -> drawPhysicalObjectArtifact(type, w, h, uv, isBackView, textMeasurer)

        ForensicVisualType.CRYSTAL_GLASS,
        ForensicVisualType.VINYL_RECORD,
        ForensicVisualType.BOOT_FOOTPRINT,
        ForensicVisualType.UV_PHOTOGRAPH,
        ForensicVisualType.TURKISH_CIGARETTE -> drawPaintedSpecimenBack(type, w, h, uv, detailed, textMeasurer)
    }
}
