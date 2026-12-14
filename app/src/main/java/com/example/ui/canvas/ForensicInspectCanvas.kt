package com.example.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.model.ForensicVisualType
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.FogSilver
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirCharcoal
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.UltravioletCyan
import com.example.ui.theme.UltravioletViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ForensicInspectCanvas(
    visualType: ForensicVisualType,
    uvModeEnabled: Boolean,
    onUvSwept: () -> Unit,
    modifier: Modifier = Modifier
) {
    var lensNormalized by remember(visualType) { mutableStateOf(Offset(0.5f, 0.5f)) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NoirObsidian)
            .border(1.dp, if (uvModeEnabled) UltravioletCyan.copy(alpha = 0.7f) else NoirOutline, RoundedCornerShape(14.dp))
            .pointerInput(visualType, uvModeEnabled) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val nx = (change.position.x / size.width.toFloat()).coerceIn(0.1f, 0.9f)
                    val ny = (change.position.y / size.height.toFloat()).coerceIn(0.1f, 0.9f)
                    lensNormalized = Offset(nx, ny)
                    if (uvModeEnabled) onUvSwept()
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Forensic dark examination mat grid
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(NoirCharcoal, NoirObsidian),
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.7f
                )
            )
            val step = 28.dp.toPx()
            var gx = step
            while (gx < w) {
                drawLine(NoirOutline.copy(alpha = 0.16f), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += step
            }
            var gy = step
            while (gy < h) {
                drawLine(NoirOutline.copy(alpha = 0.16f), Offset(0f, gy), Offset(w, gy), 1f)
                gy += step
            }

            // Artifact illustration
            drawArtifactIllustration(visualType, w, h, uvModeEnabled)

            // Interactive UV / Magnifier cone overlay
            if (uvModeEnabled) {
                val lx = w * lensNormalized.x
                val ly = h * lensNormalized.y
                val radius = minOf(w, h) * 0.34f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            UltravioletCyan.copy(alpha = 0.32f),
                            UltravioletViolet.copy(alpha = 0.18f),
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
            }
        }

        Text(
            text = if (uvModeEnabled) "UV LENS ACTIVE · DRAG TO SCAN" else "EVIDENCE EXAMINATION MAT",
            style = MaterialTheme.typography.labelSmall,
            color = if (uvModeEnabled) UltravioletCyan else FogSilver.copy(alpha = 0.75f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

private fun DrawScope.drawArtifactIllustration(
    type: ForensicVisualType,
    w: Float,
    h: Float,
    uv: Boolean
) {
    val cx = w * 0.5f
    val cy = h * 0.48f
    val u = minOf(w, h)

    when (type) {
        ForensicVisualType.CONCERT_PROGRAM,
        ForensicVisualType.TELEPHONE_MEMO,
        ForensicVisualType.CLEANING_STUB,
        ForensicVisualType.POLICE_AFFIDAVIT -> {
            // Torn or official paper sheet
            val paperW = u * 0.66f
            val paperH = u * 0.76f
            rotate(-4f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = ParchmentIvory.copy(alpha = 0.92f),
                    topLeft = Offset(cx - paperW / 2f, cy - paperH / 2f),
                    size = Size(paperW, paperH),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Document lines
                for (i in 0..4) {
                    val ly = cy - paperH * 0.25f + i * (paperH * 0.13f)
                    drawLine(
                        color = NoirObsidian.copy(alpha = 0.55f),
                        start = Offset(cx - paperW * 0.34f, ly),
                        end = Offset(cx + paperW * (if (i == 4) 0.1f else 0.34f), ly),
                        strokeWidth = 3f
                    )
                }
                if (type == ForensicVisualType.POLICE_AFFIDAVIT) {
                    drawCircle(
                        color = CrimsonClue,
                        radius = u * 0.08f,
                        center = Offset(cx + paperW * 0.22f, cy + paperH * 0.24f)
                    )
                }
                if (uv) {
                    drawLine(
                        color = UltravioletCyan,
                        start = Offset(cx - paperW * 0.32f, cy + paperH * 0.06f),
                        end = Offset(cx + paperW * 0.28f, cy + paperH * 0.06f),
                        strokeWidth = 4f
                    )
                }
            }
        }

        ForensicVisualType.VINYL_RECORD -> {
            val r = u * 0.36f
            drawCircle(color = Color(0xFF17191F), radius = r, center = Offset(cx, cy))
            for (ring in 1..5) {
                drawCircle(
                    color = FogSilver.copy(alpha = 0.2f),
                    radius = r * (0.4f + ring * 0.1f),
                    center = Offset(cx, cy),
                    style = Stroke(1.5f)
                )
            }
            drawCircle(color = CrimsonClue, radius = r * 0.30f, center = Offset(cx, cy))
            drawCircle(color = NoirObsidian, radius = r * 0.07f, center = Offset(cx, cy))
            // Violent needle gouge
            drawLine(
                color = if (uv) UltravioletCyan else BrassBright,
                start = Offset(cx - r * 0.65f, cy - r * 0.25f),
                end = Offset(cx + r * 0.35f, cy + r * 0.45f),
                strokeWidth = 3.2f
            )
        }

        ForensicVisualType.BRASS_KEY,
        ForensicVisualType.STUDY_KEY -> {
            val keyColor = if (type == ForensicVisualType.BRASS_KEY) BrassBright else MoonlightBlue
            rotate(-25f, pivot = Offset(cx, cy)) {
                drawCircle(
                    color = keyColor,
                    radius = u * 0.13f,
                    center = Offset(cx - u * 0.2f, cy),
                    style = Stroke(width = u * 0.045f)
                )
                drawLine(
                    color = keyColor,
                    start = Offset(cx - u * 0.07f, cy),
                    end = Offset(cx + u * 0.28f, cy),
                    strokeWidth = u * 0.042f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = keyColor,
                    start = Offset(cx + u * 0.16f, cy),
                    end = Offset(cx + u * 0.16f, cy + u * 0.09f),
                    strokeWidth = u * 0.035f
                )
                drawLine(
                    color = keyColor,
                    start = Offset(cx + u * 0.24f, cy),
                    end = Offset(cx + u * 0.24f, cy + u * 0.11f),
                    strokeWidth = u * 0.035f
                )
            }
        }

        ForensicVisualType.PROVENANCE_LEDGER -> {
            val wBook = u * 0.62f
            val hBook = u * 0.72f
            drawRoundRect(
                color = CrimsonClue.copy(alpha = 0.85f),
                topLeft = Offset(cx - wBook / 2f, cy - hBook / 2f),
                size = Size(wBook, hBook),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRect(
                color = BrassAmber,
                topLeft = Offset(cx - wBook / 2f + 10f, cy - hBook / 2f),
                size = Size(12f, hBook)
            )
            drawRoundRect(
                color = ParchmentIvory,
                topLeft = Offset(cx - wBook * 0.25f, cy - hBook * 0.22f),
                size = Size(wBook * 0.55f, hBook * 0.18f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            if (uv) {
                drawCircle(
                    color = UltravioletCyan.copy(alpha = 0.55f),
                    radius = u * 0.14f,
                    center = Offset(cx + u * 0.12f, cy + u * 0.15f)
                )
            }
        }

        ForensicVisualType.CRYSTAL_GLASS -> {
            // Spilled Merlot puddle + tipped crystal goblet
            drawOval(
                color = CrimsonClue.copy(alpha = 0.65f),
                topLeft = Offset(cx - u * 0.34f, cy + u * 0.02f),
                size = Size(u * 0.68f, u * 0.28f)
            )
            rotate(72f, pivot = Offset(cx, cy - u * 0.05f)) {
                drawArc(
                    color = MoonlightBlue.copy(alpha = 0.75f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(cx - u * 0.14f, cy - u * 0.22f),
                    size = Size(u * 0.28f, u * 0.30f),
                    style = Stroke(3.5f)
                )
                drawLine(
                    color = MoonlightBlue.copy(alpha = 0.8f),
                    start = Offset(cx, cy + u * 0.08f),
                    end = Offset(cx, cy + u * 0.28f),
                    strokeWidth = 4f
                )
                drawLine(
                    color = MoonlightBlue.copy(alpha = 0.8f),
                    start = Offset(cx - u * 0.1f, cy + u * 0.28f),
                    end = Offset(cx + u * 0.1f, cy + u * 0.28f),
                    strokeWidth = 4f
                )
            }
            if (uv) {
                for (i in 0..8) {
                    drawCircle(
                        color = UltravioletCyan,
                        radius = 3.5f,
                        center = Offset(cx - u * 0.18f + i * u * 0.045f, cy + u * (0.08f + (i % 3) * 0.04f))
                    )
                }
            }
        }

        ForensicVisualType.SHATTERED_WATCH -> {
            val r = u * 0.30f
            drawCircle(color = BrassAmber, radius = r + 6f, center = Offset(cx, cy), style = Stroke(8f))
            drawCircle(color = ParchmentIvory.copy(alpha = 0.94f), radius = r, center = Offset(cx, cy))
            // Hour markers
            for (hIdx in 0 until 12) {
                val angle = (hIdx * 30.0) * PI / 180.0
                val sx = cx + (r * 0.78f * cos(angle)).toFloat()
                val sy = cy + (r * 0.78f * sin(angle)).toFloat()
                val ex = cx + (r * 0.92f * cos(angle)).toFloat()
                val ey = cy + (r * 0.92f * sin(angle)).toFloat()
                drawLine(NoirObsidian, Offset(sx, sy), Offset(ex, ey), 3f)
            }
            // Frozen hands at 11:42
            drawLine(NoirObsidian, Offset(cx, cy), Offset(cx - r * 0.18f, cy - r * 0.52f), 5f, StrokeCap.Round)
            drawLine(CrimsonClue, Offset(cx, cy), Offset(cx - r * 0.58f, cy - r * 0.32f), 3.5f, StrokeCap.Round)
            // Cracked crystal lines
            drawLine(FogSilver, Offset(cx - r * 0.6f, cy - r * 0.5f), Offset(cx + r * 0.2f, cy + r * 0.1f), 2f)
            drawLine(FogSilver, Offset(cx + r * 0.2f, cy + r * 0.1f), Offset(cx + r * 0.7f, cy - r * 0.2f), 2f)
            drawLine(FogSilver, Offset(cx + r * 0.2f, cy + r * 0.1f), Offset(cx - r * 0.1f, cy + r * 0.8f), 2f)
        }

        ForensicVisualType.WALL_SAFE -> {
            val s = u * 0.62f
            drawRoundRect(
                color = Color(0xFF2B3544),
                topLeft = Offset(cx - s / 2f, cy - s / 2f),
                size = Size(s, s),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = FogSilver.copy(alpha = 0.4f),
                topLeft = Offset(cx - s / 2f, cy - s / 2f),
                size = Size(s, s),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(4f)
            )
            drawCircle(color = BrassAmber, radius = s * 0.22f, center = Offset(cx, cy), style = Stroke(6f))
            drawCircle(color = NoirObsidian, radius = s * 0.14f, center = Offset(cx, cy))
        }

        ForensicVisualType.BOOT_FOOTPRINT -> {
            rotate(-18f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = if (uv) UltravioletCyan.copy(alpha = 0.7f) else Color(0xFF5D4B3A),
                    topLeft = Offset(cx - u * 0.16f, cy - u * 0.32f),
                    size = Size(u * 0.32f, u * 0.42f)
                )
                drawRoundRect(
                    color = if (uv) UltravioletCyan.copy(alpha = 0.8f) else Color(0xFF473729),
                    topLeft = Offset(cx - u * 0.13f, cy + u * 0.14f),
                    size = Size(u * 0.26f, u * 0.18f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }

        ForensicVisualType.UV_PHOTOGRAPH -> {
            val pw = u * 0.68f
            val ph = u * 0.52f
            drawRoundRect(
                color = ParchmentIvory,
                topLeft = Offset(cx - pw / 2f, cy - ph / 2f),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRect(
                color = NoirSlate,
                topLeft = Offset(cx - pw * 0.43f, cy - ph * 0.40f),
                size = Size(pw * 0.86f, ph * 0.72f)
            )
            val sigPath = Path().apply {
                moveTo(cx - pw * 0.26f, cy + ph * 0.05f)
                cubicTo(cx - pw * 0.1f, cy - ph * 0.2f, cx + pw * 0.08f, cy + ph * 0.18f, cx + pw * 0.26f, cy - ph * 0.08f)
            }
            drawPath(sigPath, color = if (uv) UltravioletCyan else BrassBright, style = Stroke(4f))
        }

        ForensicVisualType.TURKISH_CIGARETTE -> {
            rotate(-20f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = ParchmentIvory,
                    topLeft = Offset(cx - u * 0.30f, cy - u * 0.05f),
                    size = Size(u * 0.45f, u * 0.10f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawRoundRect(
                    color = BrassAmber,
                    topLeft = Offset(cx + u * 0.15f, cy - u * 0.05f),
                    size = Size(u * 0.16f, u * 0.10f),
                    cornerRadius = CornerRadius(3f, 3f)
                )
                drawCircle(
                    color = CrimsonClue.copy(alpha = 0.85f),
                    radius = u * 0.055f,
                    center = Offset(cx - u * 0.31f, cy)
                )
            }
        }

        ForensicVisualType.COAT_RACK,
        ForensicVisualType.CROOKED_PORTRAIT,
        ForensicVisualType.DESK_LAMP,
        ForensicVisualType.OAK_DOOR -> {
            val frameW = u * 0.52f
            val frameH = u * 0.64f
            val tilt = if (type == ForensicVisualType.CROOKED_PORTRAIT) -11f else 0f
            rotate(tilt, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = BrassMuted,
                    topLeft = Offset(cx - frameW / 2f, cy - frameH / 2f),
                    size = Size(frameW, frameH),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(8f)
                )
                drawRect(
                    color = EmeraldVerified.copy(alpha = 0.25f),
                    topLeft = Offset(cx - frameW * 0.44f, cy - frameH * 0.44f),
                    size = Size(frameW * 0.88f, frameH * 0.88f)
                )
                if (uv) {
                    drawLine(
                        color = UltravioletCyan,
                        start = Offset(cx - frameW * 0.25f, cy),
                        end = Offset(cx + frameW * 0.25f, cy),
                        strokeWidth = 5f
                    )
                }
            }
        }
    }
}
