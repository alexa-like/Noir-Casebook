package com.example.ui.canvas

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.core.model.ForensicVisualType
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.FogSilver
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.UltravioletCyan
import com.example.ui.theme.WaxCrimson

internal fun DrawScope.drawPaintedSpecimenOverlay(
    type: ForensicVisualType,
    w: Float,
    h: Float,
    uv: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    val cx = w * 0.5f
    val cy = h * 0.5f
    val u = minOf(w, h)

    when (type) {
        ForensicVisualType.CRYSTAL_GLASS -> {
            if (uv) {
                // Cyan fluorescence on chloral hydrate grains inside goblet bowl
                for (i in 0..10) {
                    val gx = cx - u * 0.04f + ((i * 19) % 7) * u * 0.018f
                    val gy = cy + u * 0.02f + ((i * 11) % 5) * u * 0.014f
                    drawCircle(color = UltravioletCyan.copy(alpha = 0.85f), radius = (u * 0.012f).coerceAtLeast(1.8f), center = Offset(gx, gy))
                }
            }
        }

        ForensicVisualType.VINYL_RECORD -> {
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "CHOPIN\nNOCTURNE",
                    topLeft = Offset(cx - u * 0.09f, cy - u * 0.08f),
                    maxWidth = (u * 0.22f).toInt(),
                    color = ParchmentIvory.copy(alpha = 0.88f),
                    fontSizeSp = (u * 0.024f).coerceIn(5.5f, 8.5f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
            if (uv) {
                drawLine(
                    color = UltravioletCyan.copy(alpha = 0.8f),
                    start = Offset(cx - u * 0.28f, cy - u * 0.14f),
                    end = Offset(cx - u * 0.05f, cy - u * 0.34f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
        }

        ForensicVisualType.BOOT_FOOTPRINT -> {
            if (detailed) {
                // Forensic L-scale metric ruler along bottom-left corner
                val rx = w * 0.10f
                val ry = h * 0.86f
                val rw = u * 0.42f
                val rh = u * 0.045f
                drawRect(color = ParchmentIvory, topLeft = Offset(rx, ry), size = Size(rw, rh))
                for (i in 0 until 6) {
                    if (i % 2 == 0) {
                        drawRect(
                            color = NoirObsidian,
                            topLeft = Offset(rx + i * (rw / 6f), ry),
                            size = Size(rw / 6f, rh)
                        )
                    }
                }
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "SIZE 10",
                    topLeft = Offset(rx + rw + 6f, ry - 2f),
                    maxWidth = (u * 0.22f).toInt(),
                    color = ParchmentIvory,
                    fontSizeSp = (u * 0.028f).coerceIn(6f, 9.5f),
                    fontWeight = FontWeight.Bold
                )
            }
            if (uv) {
                drawCircle(
                    color = UltravioletCyan.copy(alpha = 0.45f),
                    radius = u * 0.10f,
                    center = Offset(cx + u * 0.05f, cy + u * 0.20f),
                    style = Stroke(2.5f)
                )
            }
        }

        ForensicVisualType.UV_PHOTOGRAPH -> {
            if (uv) {
                drawOval(
                    color = UltravioletCyan.copy(alpha = 0.32f),
                    topLeft = Offset(cx - u * 0.22f, cy - u * 0.14f),
                    size = Size(u * 0.46f, u * 0.28f)
                )
            }
        }

        ForensicVisualType.TURKISH_CIGARETTE -> {
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "M.T.",
                    topLeft = Offset(cx + u * 0.23f, cy - u * 0.15f),
                    maxWidth = (u * 0.14f).toInt(),
                    color = NoirObsidian.copy(alpha = 0.72f),
                    fontSizeSp = (u * 0.028f).coerceIn(6f, 9.5f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
            if (uv) {
                drawCircle(
                    color = UltravioletCyan.copy(alpha = 0.48f),
                    radius = u * 0.10f,
                    center = Offset(cx + u * 0.26f, cy - u * 0.16f),
                    style = Stroke(3f)
                )
            }
        }

        else -> Unit
    }
}

internal fun DrawScope.drawPaintedSpecimenBack(
    type: ForensicVisualType,
    w: Float,
    h: Float,
    uv: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    val cx = w * 0.5f
    val cy = h * 0.5f
    val u = minOf(w, h)

    when (type) {
        ForensicVisualType.CRYSTAL_GLASS -> {
            // Reverse underside view: snapped stem base + sharp bevel glass shards + Merlot drops + magnified crystals
            drawOval(
                color = CrimsonClue.copy(alpha = 0.55f),
                topLeft = Offset(cx - u * 0.36f, cy - u * 0.18f),
                size = Size(u * 0.72f, u * 0.36f)
            )
            // Snapped circular goblet foot
            drawCircle(
                color = Color(0xFFDCE6F2).copy(alpha = 0.75f),
                radius = u * 0.15f,
                center = Offset(cx - u * 0.14f, cy - u * 0.04f),
                style = Stroke(width = 4f)
            )
            // Scattered razor-sharp crystal glass fragments with specular edge glints
            val shards = listOf(
                listOf(Offset(cx + u * 0.06f, cy - u * 0.16f), Offset(cx + u * 0.24f, cy - u * 0.08f), Offset(cx + u * 0.12f, cy + u * 0.03f)),
                listOf(Offset(cx + u * 0.16f, cy + u * 0.08f), Offset(cx + u * 0.32f, cy + u * 0.14f), Offset(cx + u * 0.19f, cy + u * 0.24f)),
                listOf(Offset(cx - u * 0.06f, cy + u * 0.14f), Offset(cx + u * 0.08f, cy + u * 0.22f), Offset(cx - u * 0.14f, cy + u * 0.28f))
            )
            shards.forEach { pts ->
                val path = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    lineTo(pts[1].x, pts[1].y)
                    lineTo(pts[2].x, pts[2].y)
                    close()
                }
                drawPath(path, Color(0xFFBBD3E8).copy(alpha = 0.42f))
                drawPath(path, Color.White.copy(alpha = 0.85f), style = Stroke(1.8f))
            }
            for (i in 0..9) {
                val gx = cx - u * 0.04f + ((i * 17) % 6) * u * 0.025f
                val gy = cy - u * 0.02f + ((i * 13) % 5) * u * 0.025f
                drawCircle(
                    color = if (uv) UltravioletCyan else Color.White.copy(alpha = 0.9f),
                    radius = (u * 0.012f).coerceAtLeast(2f),
                    center = Offset(gx, gy)
                )
            }
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = if (uv) "UV: Chloral hydrate crystals" else "Snapped crystal fragments",
                    topLeft = Offset(cx - u * 0.28f, cy + u * 0.30f),
                    maxWidth = (u * 0.62f).toInt(),
                    color = if (uv) UltravioletCyan else FogSilver,
                    fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        ForensicVisualType.VINYL_RECORD -> {
            // Side B of the 78rpm shellac disc
            val r = u * 0.41f
            drawCircle(color = Color(0xFF13151A), radius = r, center = Offset(cx, cy))
            for (g in 1..7) {
                drawCircle(
                    color = BrassAmber.copy(alpha = 0.14f),
                    radius = r * (0.38f + g * 0.08f),
                    center = Offset(cx, cy),
                    style = Stroke(1.4f)
                )
            }
            drawCircle(color = Color(0xFF7D1F26), radius = r * 0.33f, center = Offset(cx, cy))
            drawCircle(color = BrassBright.copy(alpha = 0.65f), radius = r * 0.30f, center = Offset(cx, cy), style = Stroke(1.2f))
            drawCircle(color = NoirObsidian, radius = r * 0.06f, center = Offset(cx, cy))
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "SIDE B\nSONATA NO. 14",
                    topLeft = Offset(cx - r * 0.24f, cy - r * 0.22f),
                    maxWidth = (r * 0.52f).toInt(),
                    color = ParchmentIvory,
                    fontSizeSp = (u * 0.026f).coerceIn(5.5f, 8.8f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
            if (uv) {
                drawArc(
                    color = UltravioletCyan,
                    startAngle = 210f,
                    sweepAngle = 55f,
                    useCenter = false,
                    topLeft = Offset(cx - r * 0.92f, cy - r * 0.92f),
                    size = Size(r * 1.84f, r * 1.84f),
                    style = Stroke(3.5f)
                )
            }
        }

        ForensicVisualType.BOOT_FOOTPRINT -> {
            // Forensic evidence lift card reverse
            val cw = u * 0.72f
            val ch = u * 0.78f
            val left = cx - cw / 2f
            val top = cy - ch / 2f
            drawRoundRect(
                color = ParchmentPaper,
                topLeft = Offset(left, top),
                size = Size(cw, ch),
                cornerRadius = CornerRadius(8f, 8f)
            )
            drawRect(color = WaxCrimson.copy(alpha = 0.14f), topLeft = Offset(left, top), size = Size(cw, ch * 0.18f))
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "FORENSIC PRINT LIFT",
                    topLeft = Offset(left + cw * 0.10f, top + ch * 0.05f),
                    maxWidth = (cw * 0.80f).toInt(),
                    color = WaxCrimson,
                    fontSizeSp = (u * 0.032f).coerceIn(6f, 10.5f),
                    fontWeight = FontWeight.Bold
                )
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "Location: Study Parquet\nBoot Size: Men's 10\nHeel Wear: Outer Right\nResidue: Balcony Iron Rust",
                    topLeft = Offset(left + cw * 0.10f, top + ch * 0.26f),
                    maxWidth = (cw * 0.80f).toInt(),
                    color = SepiaInk,
                    fontSizeSp = (u * 0.031f).coerceIn(6f, 10.5f),
                    fontFamily = FontFamily.Serif
                )
                if (uv) {
                    drawMeasuredText(
                        textMeasurer = textMeasurer,
                        text = "UV: Alley limestone grit",
                        topLeft = Offset(left + cw * 0.10f, top + ch * 0.72f),
                        maxWidth = (cw * 0.80f).toInt(),
                        color = UltravioletCyan,
                        fontSizeSp = (u * 0.031f).coerceIn(6f, 10.5f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        ForensicVisualType.UV_PHOTOGRAPH -> {
            // Matte photo reverse with Julian's rubber stamp "EXHIBIT A — THORNE GALLERY FORGERY"
            val pw = u * 0.80f
            val ph = u * 0.62f
            val left = cx - pw / 2f
            val top = cy - ph / 2f
            drawRoundRect(
                color = Color(0xFFEBE2D0),
                topLeft = Offset(left, top),
                size = Size(pw, ph),
                cornerRadius = CornerRadius(5f, 5f)
            )
            rotate(-7f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = WaxCrimson.copy(alpha = if (uv) 0.95f else 0.75f),
                    topLeft = Offset(left + pw * 0.12f, top + ph * 0.20f),
                    size = Size(pw * 0.76f, ph * 0.36f),
                    cornerRadius = CornerRadius(4f, 4f),
                    style = Stroke(width = 2.4f)
                )
                if (detailed) {
                    drawMeasuredText(
                        textMeasurer = textMeasurer,
                        text = "EXHIBIT A\nTHORNE GALLERY FORGERY",
                        topLeft = Offset(left + pw * 0.16f, top + ph * 0.25f),
                        maxWidth = (pw * 0.68f).toInt(),
                        color = if (uv) UltravioletCyan else WaxCrimson,
                        fontSizeSp = (u * 0.032f).coerceIn(6f, 10.8f),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "Batch #409 · Zinc White Primer",
                    topLeft = Offset(left + pw * 0.12f, top + ph * 0.70f),
                    maxWidth = (pw * 0.76f).toInt(),
                    color = SepiaInk,
                    fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic
                )
            }
        }

        ForensicVisualType.TURKISH_CIGARETTE -> {
            // Underside macro of gold-leaf filter seam + stamped band
            rotate(-18f, pivot = Offset(cx, cy)) {
                val bodyW = u * 0.44f
                val filterW = u * 0.22f
                val hTube = u * 0.14f
                val startX = cx - (bodyW + filterW) / 2f
                drawRoundRect(
                    color = ParchmentIvory,
                    topLeft = Offset(startX, cy - hTube / 2f),
                    size = Size(bodyW, hTube),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(BrassBright, BrassAmber, Color(0xFF7B571A))),
                    topLeft = Offset(startX + bodyW - 4f, cy - hTube / 2f),
                    size = Size(filterW, hTube),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawCircle(color = Color(0xFF332E2B), radius = hTube * 0.52f, center = Offset(startX, cy))
                if (detailed) {
                    drawMeasuredText(
                        textMeasurer = textMeasurer,
                        text = "TURKISH BLEND · IMP.",
                        topLeft = Offset(startX + u * 0.04f, cy - hTube * 0.34f),
                        maxWidth = (bodyW * 0.90f).toInt(),
                        color = SepiaMuted,
                        fontSizeSp = (u * 0.025f).coerceIn(5.5f, 8.8f),
                        fontWeight = FontWeight.Bold
                    )
                }
                if (uv) {
                    drawOval(
                        color = UltravioletCyan.copy(alpha = 0.55f),
                        topLeft = Offset(startX + bodyW, cy - hTube * 0.65f),
                        size = Size(filterW, hTube * 1.3f),
                        style = Stroke(3f)
                    )
                }
            }
        }

        else -> Unit
    }
}
