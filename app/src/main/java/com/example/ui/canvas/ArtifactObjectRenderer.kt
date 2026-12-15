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
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.FogSilver
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.ParchmentPaperAged
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.UltravioletCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawPhysicalObjectArtifact(
    type: ForensicVisualType,
    w: Float,
    h: Float,
    uv: Boolean,
    isBackView: Boolean,
    textMeasurer: TextMeasurer
) {
    val cx = w * 0.5f
    val cy = h * 0.5f
    val u = minOf(w, h)
    val detailed = u >= 120f

    when (type) {
        ForensicVisualType.SHATTERED_WATCH -> drawRealisticWatch(cx, cy, u, uv, isBackView, detailed, textMeasurer)
        ForensicVisualType.BRASS_KEY -> drawRealisticBrassKey(cx, cy, u, uv, isBackView, detailed, textMeasurer)
        ForensicVisualType.STUDY_KEY -> drawRealisticIronStudyKey(cx, cy, u, uv, isBackView, detailed, textMeasurer)
        ForensicVisualType.CROOKED_PORTRAIT -> drawCrookedPortrait(cx, cy, u, uv, isBackView, detailed, textMeasurer)
        ForensicVisualType.WALL_SAFE -> drawWallSafe(cx, cy, u, uv, isBackView, detailed, textMeasurer)
        ForensicVisualType.OAK_DOOR -> drawOakDoor(cx, cy, u, uv, isBackView, detailed, textMeasurer)
        ForensicVisualType.COAT_RACK -> drawCoatPocket(cx, cy, u, uv, isBackView, detailed, textMeasurer)
        ForensicVisualType.DESK_LAMP -> drawBankerLamp(cx, cy, u, uv, isBackView)
        ForensicVisualType.VICTIM_SCENE -> drawVictimClues(cx, cy, u, uv, isBackView, detailed, textMeasurer)
        else -> Unit
    }
}

private fun DrawScope.drawRealisticWatch(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    val strapW = u * 0.24f
    val strapH = u * 0.84f
    val leatherDark = Color(0xFF3E2618)
    val leatherMid = Color(0xFF5A3722)
    val steelLight = Color(0xFFD8DEE8)
    val steelDark = Color(0xFF6B7482)
    val dialR = u * 0.23f

    rotate(-8f, pivot = Offset(cx, cy)) {
        // Drop shadow
        drawRoundRect(
            color = Color(0x55000000),
            topLeft = Offset(cx - strapW / 2f + 4f, cy - strapH / 2f + 6f),
            size = Size(strapW, strapH),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Stitched calfskin leather strap
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(leatherDark, leatherMid, leatherDark)),
            topLeft = Offset(cx - strapW / 2f, cy - strapH / 2f),
            size = Size(strapW, strapH),
            cornerRadius = CornerRadius(10f, 10f)
        )
        // Cream strap edge stitching
        val stitchInset = strapW * 0.14f
        drawRoundRect(
            color = Color(0xFFD8C6A8).copy(alpha = 0.45f),
            topLeft = Offset(cx - strapW / 2f + stitchInset, cy - strapH / 2f + 6f),
            size = Size(strapW - stitchInset * 2f, strapH - 12f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(width = 1.2f)
        )
        // Silver strap buckle at top
        drawRoundRect(
            color = steelLight,
            topLeft = Offset(cx - strapW * 0.56f, cy - strapH * 0.49f),
            size = Size(strapW * 1.12f, u * 0.055f),
            cornerRadius = CornerRadius(4f, 4f),
            style = Stroke(width = 3f)
        )

        // Four chamfered silver lugs
        val lugW = u * 0.07f
        val lugH = u * 0.10f
        listOf(
            Offset(cx - strapW * 0.52f - lugW * 0.4f, cy - dialR - lugH * 0.55f),
            Offset(cx + strapW * 0.52f - lugW * 0.6f, cy - dialR - lugH * 0.55f),
            Offset(cx - strapW * 0.52f - lugW * 0.4f, cy + dialR - lugH * 0.45f),
            Offset(cx + strapW * 0.52f - lugW * 0.6f, cy + dialR - lugH * 0.45f)
        ).forEach { lugTopLeft ->
            drawRoundRect(
                color = steelDark,
                topLeft = lugTopLeft,
                size = Size(lugW, lugH),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }

        // Winding crown
        drawRoundRect(
            color = steelLight,
            topLeft = Offset(cx + dialR + u * 0.015f, cy - u * 0.036f),
            size = Size(u * 0.045f, u * 0.072f),
            cornerRadius = CornerRadius(3f, 3f)
        )

        // Brushed steel outer bezel
        drawCircle(
            brush = Brush.sweepGradient(listOf(steelLight, steelDark, steelLight, steelDark, steelLight)),
            radius = dialR + u * 0.035f,
            center = Offset(cx, cy)
        )

        if (!isBackView) {
            // Ivory sunburst dial face
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFF6EEDF), Color(0xFFDDCFB3)),
                    center = Offset(cx, cy),
                    radius = dialR
                ),
                radius = dialR,
                center = Offset(cx, cy)
            )
            // Outer minute railroad track
            drawCircle(
                color = NoirObsidian.copy(alpha = 0.65f),
                radius = dialR * 0.90f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2f)
            )
            for (m in 0 until 60) {
                val angle = (m * 6.0 - 90.0) * PI / 180.0
                val isHour = m % 5 == 0
                val inner = dialR * if (isHour) 0.77f else 0.84f
                val outer = dialR * 0.90f
                drawLine(
                    color = NoirObsidian,
                    start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
                    end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
                    strokeWidth = if (isHour) 2.5f else 1f
                )
            }
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "XII",
                    topLeft = Offset(cx - u * 0.03f, cy - dialR * 0.74f),
                    maxWidth = (u * 0.12f).toInt(),
                    color = SepiaInk,
                    fontSizeSp = (u * 0.036f).coerceIn(6f, 12f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "III",
                    topLeft = Offset(cx + dialR * 0.49f, cy - u * 0.025f),
                    maxWidth = (u * 0.10f).toInt(),
                    color = SepiaInk,
                    fontSizeSp = (u * 0.032f).coerceIn(6f, 10.5f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "IX",
                    topLeft = Offset(cx - dialR * 0.68f, cy - u * 0.025f),
                    maxWidth = (u * 0.10f).toInt(),
                    color = SepiaInk,
                    fontSizeSp = (u * 0.032f).coerceIn(6f, 10.5f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }

            // Recessed seconds sub-dial at 6 o'clock
            val subY = cy + dialR * 0.44f
            drawCircle(
                color = Color(0xFFCBBBA0),
                radius = dialR * 0.22f,
                center = Offset(cx, subY),
                style = Stroke(width = 1.4f)
            )
            drawLine(
                color = Color(0xFF1E3254),
                start = Offset(cx, subY),
                end = Offset(cx + dialR * 0.14f, subY - dialR * 0.10f),
                strokeWidth = 1.6f
            )

            // Exact frozen hands at 11:42!
            // Hour hand: 11 + 42/60 = 11.7 hours -> -90 + 11.7*30 = 261 deg (-99 deg)
            val hourAngleRad = ((11.7 * 30.0) - 90.0) * PI / 180.0
            drawLine(
                color = Color(0xFF142442),
                start = Offset(cx, cy),
                end = Offset(cx + (dialR * 0.52f * cos(hourAngleRad)).toFloat(), cy + (dialR * 0.52f * sin(hourAngleRad)).toFloat()),
                strokeWidth = (u * 0.018f).coerceAtLeast(3.5f),
                cap = StrokeCap.Round
            )
            // Minute hand: 42 * 6 = 252 deg -> -90 + 252 = 162 deg
            val minAngleRad = ((42.0 * 6.0) - 90.0) * PI / 180.0
            drawLine(
                color = Color(0xFF142442),
                start = Offset(cx, cy),
                end = Offset(cx + (dialR * 0.78f * cos(minAngleRad)).toFloat(), cy + (dialR * 0.78f * sin(minAngleRad)).toFloat()),
                strokeWidth = (u * 0.013f).coerceAtLeast(2.6f),
                cap = StrokeCap.Round
            )
            drawCircle(color = BrassAmber, radius = u * 0.018f, center = Offset(cx, cy))

            // Specular diagonal crystal glare
            drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(cx - dialR * 0.65f, cy - dialR * 0.45f),
                end = Offset(cx + dialR * 0.40f, cy - dialR * 0.65f),
                strokeWidth = u * 0.025f,
                cap = StrokeCap.Round
            )

            // Spiderweb shattered crystal cracks radiating from impact at 7 o'clock!
            val impact = Offset(cx - dialR * 0.36f, cy + dialR * 0.34f)
            val crackRays = listOf(
                Offset(cx - dialR * 0.82f, cy - dialR * 0.15f),
                Offset(cx - dialR * 0.12f, cy - dialR * 0.85f),
                Offset(cx + dialR * 0.72f, cy - dialR * 0.30f),
                Offset(cx + dialR * 0.78f, cy + dialR * 0.38f),
                Offset(cx + dialR * 0.08f, cy + dialR * 0.88f),
                Offset(cx - dialR * 0.78f, cy + dialR * 0.56f)
            )
            crackRays.forEach { target ->
                val mid = Offset((impact.x + target.x) * 0.52f + u * 0.015f, (impact.y + target.y) * 0.48f)
                drawLine(Color.White.copy(alpha = 0.85f), impact, mid, strokeWidth = 1.8f)
                drawLine(Color(0xFF1B2028), impact, mid, strokeWidth = 0.9f)
                drawLine(Color.White.copy(alpha = 0.78f), mid, target, strokeWidth = 1.4f)
            }
            // Concentric shatter ring
            drawArc(
                color = Color.White.copy(alpha = 0.65f),
                startAngle = 190f,
                sweepAngle = 155f,
                useCenter = false,
                topLeft = Offset(impact.x - dialR * 0.36f, impact.y - dialR * 0.36f),
                size = Size(dialR * 0.72f, dialR * 0.72f),
                style = Stroke(width = 1.4f)
            )
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = u * 0.015f, center = impact)
        } else {
            // Back view: brushed steel engraved caseback + pinched herringbone wool fibers
            drawCircle(
                brush = Brush.radialGradient(listOf(steelLight, steelDark), Offset(cx, cy), dialR),
                radius = dialR,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = NoirObsidian.copy(alpha = 0.45f),
                radius = dialR * 0.84f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5f)
            )
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "J. MERCER\nOCT · 4189",
                    topLeft = Offset(cx - dialR * 0.52f, cy - u * 0.05f),
                    maxWidth = (dialR * 1.1f).toInt(),
                    color = NoirObsidian.copy(alpha = 0.78f),
                    fontSizeSp = (u * 0.032f).coerceIn(6f, 10.5f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }
            // Pinched grey wool suit fibers near lower clasp (glow bright cyan under UV!)
            val fiberColor = if (uv) UltravioletCyan else Color(0xFF9EA6B2)
            for (f in 0..5) {
                val fy = cy + dialR + u * (0.04f + f * 0.016f)
                drawLine(
                    color = fiberColor,
                    start = Offset(cx - u * 0.08f + f * 3f, fy),
                    end = Offset(cx + u * 0.09f, fy - u * 0.025f),
                    strokeWidth = if (uv) 2.4f else 1.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawRealisticBrassKey(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    rotate(-26f, pivot = Offset(cx, cy)) {
        val brassHighlight = Color(0xFFF6D585)
        val brassBody = BrassAmber
        val brassDeep = Color(0xFF6B4D1B)

        // Drop shadow
        drawLine(
            color = Color(0x55000000),
            start = Offset(cx - u * 0.22f, cy + 8f),
            end = Offset(cx + u * 0.34f, cy + 8f),
            strokeWidth = u * 0.055f,
            cap = StrokeCap.Round
        )

        // Ornate trefoil bow
        val bowCenter = Offset(cx - u * 0.21f, cy)
        val bowBrush = Brush.linearGradient(listOf(brassHighlight, brassBody, brassDeep))
        drawCircle(brush = bowBrush, radius = u * 0.145f, center = bowCenter)
        drawCircle(color = NoirObsidian, radius = u * 0.072f, center = bowCenter)
        // Filigree lobes around bow
        drawCircle(color = brassBody, radius = u * 0.05f, center = Offset(bowCenter.x - u * 0.09f, bowCenter.y - u * 0.08f), style = Stroke(u * 0.02f))
        drawCircle(color = brassBody, radius = u * 0.05f, center = Offset(bowCenter.x - u * 0.09f, bowCenter.y + u * 0.08f), style = Stroke(u * 0.02f))

        // Double beaded collar
        drawRoundRect(
            brush = bowBrush,
            topLeft = Offset(cx - u * 0.08f, cy - u * 0.055f),
            size = Size(u * 0.05f, u * 0.11f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Barrel shank
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(brassHighlight, brassBody, brassDeep)),
            topLeft = Offset(cx - u * 0.03f, cy - u * 0.028f),
            size = Size(u * 0.36f, u * 0.056f),
            cornerRadius = CornerRadius(6f, 6f)
        )
        // Stepped warded bit teeth
        val bitSign = if (isBackView) -1f else 1f
        val teethPath = Path().apply {
            val bx = cx + u * 0.17f
            moveTo(bx, cy)
            lineTo(bx, cy + bitSign * u * 0.12f)
            lineTo(bx + u * 0.045f, cy + bitSign * u * 0.12f)
            lineTo(bx + u * 0.045f, cy + bitSign * u * 0.07f)
            lineTo(bx + u * 0.09f, cy + bitSign * u * 0.07f)
            lineTo(bx + u * 0.09f, cy + bitSign * u * 0.14f)
            lineTo(bx + u * 0.14f, cy + bitSign * u * 0.14f)
            lineTo(bx + u * 0.14f, cy)
            close()
        }
        drawPath(path = teethPath, brush = bowBrush)

        if (isBackView && detailed) {
            drawMeasuredText(
                textMeasurer = textMeasurer,
                text = "DESK 4B",
                topLeft = Offset(cx - u * 0.12f, cy - u * 0.16f),
                maxWidth = (u * 0.25f).toInt(),
                color = brassHighlight,
                fontSizeSp = (u * 0.028f).coerceIn(6f, 9.5f),
                fontWeight = FontWeight.Bold
            )
        }
        if (uv) {
            drawCircle(
                color = UltravioletCyan.copy(alpha = 0.45f),
                radius = u * 0.08f,
                center = Offset(cx + u * 0.08f, cy),
                style = Stroke(2f)
            )
        }
    }
}

private fun DrawScope.drawRealisticIronStudyKey(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    rotate(-22f, pivot = Offset(cx, cy)) {
        val ironLight = Color(0xFF8C9AAD)
        val ironMid = Color(0xFF475361)
        val ironDark = Color(0xFF202730)

        drawLine(
            color = Color(0x55000000),
            start = Offset(cx - u * 0.24f, cy + 9f),
            end = Offset(cx + u * 0.34f, cy + 9f),
            strokeWidth = u * 0.07f,
            cap = StrokeCap.Round
        )

        val bowBrush = Brush.linearGradient(listOf(ironLight, ironMid, ironDark))
        // Heavy oval forged iron bow
        drawOval(
            brush = bowBrush,
            topLeft = Offset(cx - u * 0.36f, cy - u * 0.15f),
            size = Size(u * 0.30f, u * 0.30f)
        )
        drawOval(
            color = NoirObsidian,
            topLeft = Offset(cx - u * 0.29f, cy - u * 0.08f),
            size = Size(u * 0.16f, u * 0.16f)
        )
        // Heavy collar
        drawRoundRect(
            brush = bowBrush,
            topLeft = Offset(cx - u * 0.08f, cy - u * 0.065f),
            size = Size(u * 0.06f, u * 0.13f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        // Thick mortise shaft
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(ironLight, ironMid, ironDark)),
            topLeft = Offset(cx - u * 0.02f, cy - u * 0.036f),
            size = Size(u * 0.36f, u * 0.072f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        // Heavy mortise bit
        val bitSign = if (isBackView) -1f else 1f
        val bitPath = Path().apply {
            val bx = cx + u * 0.16f
            moveTo(bx, cy)
            lineTo(bx, cy + bitSign * u * 0.15f)
            lineTo(bx + u * 0.06f, cy + bitSign * u * 0.15f)
            lineTo(bx + u * 0.06f, cy + bitSign * u * 0.09f)
            lineTo(bx + u * 0.11f, cy + bitSign * u * 0.09f)
            lineTo(bx + u * 0.11f, cy + bitSign * u * 0.15f)
            lineTo(bx + u * 0.16f, cy + bitSign * u * 0.15f)
            lineTo(bx + u * 0.16f, cy)
            close()
        }
        drawPath(bitPath, brush = bowBrush)

        if (detailed) {
            drawMeasuredText(
                textMeasurer = textMeasurer,
                text = if (isBackView) "4B" else "STUDY",
                topLeft = Offset(cx - u * 0.30f, cy - u * 0.19f),
                maxWidth = (u * 0.25f).toInt(),
                color = ironLight,
                fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
                fontWeight = FontWeight.Bold
            )
        }
        if (uv) {
            drawCircle(
                color = UltravioletCyan.copy(alpha = 0.38f),
                radius = u * 0.09f,
                center = Offset(cx - u * 0.05f, cy),
                style = Stroke(2f)
            )
        }
    }
}

private fun DrawScope.drawCrookedPortrait(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    val fw = u * 0.62f
    val fh = u * 0.74f
    val left = cx - fw / 2f
    val top = cy - fh / 2f
    rotate(if (isBackView) 4f else -8f, pivot = Offset(cx, cy)) {
        drawRoundRect(
            color = BrassAmber,
            topLeft = Offset(left, top),
            size = Size(fw, fh),
            cornerRadius = CornerRadius(8f, 8f)
        )
        if (!isBackView) {
            drawRect(
                color = Color(0xFF1A1E26),
                topLeft = Offset(left + fw * 0.12f, top + fh * 0.11f),
                size = Size(fw * 0.76f, fh * 0.78f)
            )
            // Silhouette bust matching Living Room oil portrait
            drawCircle(
                color = Color(0xFF7B634E),
                radius = u * 0.085f,
                center = Offset(cx, top + fh * 0.38f)
            )
            drawOval(
                color = Color(0xFF2B2E36),
                topLeft = Offset(cx - fw * 0.24f, top + fh * 0.48f),
                size = Size(fw * 0.48f, fh * 0.36f)
            )
        } else {
            // Back view: canvas stretcher bars & pencil clue on wallpaper/frame!
            drawRect(
                color = Color(0xFF6B4F35),
                topLeft = Offset(left + fw * 0.10f, top + fh * 0.10f),
                size = Size(fw * 0.80f, fh * 0.80f)
            )
            drawLine(
                color = Color(0xFF473320),
                start = Offset(cx, top + fh * 0.10f),
                end = Offset(cx, top + fh * 0.90f),
                strokeWidth = u * 0.04f
            )
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = "Safe = Settlement\nTime (11:42)",
                    topLeft = Offset(left + fw * 0.16f, top + fh * 0.34f),
                    maxWidth = (fw * 0.70f).toInt(),
                    color = if (uv) UltravioletCyan else ParchmentIvory.copy(alpha = 0.88f),
                    fontSizeSp = (u * 0.034f).coerceIn(6.5f, 11.5f),
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

private fun DrawScope.drawWallSafe(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    val s = u * 0.70f
    val left = cx - s / 2f
    val top = cy - s / 2f
    drawRoundRect(
        color = Color(0xFF3A4452),
        topLeft = Offset(left, top),
        size = Size(s, s),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = FogSilver.copy(alpha = 0.45f),
        topLeft = Offset(left + 6f, top + 6f),
        size = Size(s - 12f, s - 12f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(3f)
    )
    if (!isBackView) {
        // Vault dial + 3-spoke handle matching study safe painting
        val dialCenter = Offset(cx, cy - s * 0.16f)
        drawCircle(color = BrassAmber, radius = s * 0.14f, center = dialCenter, style = Stroke(5f))
        drawCircle(color = NoirObsidian, radius = s * 0.10f, center = dialCenter)
        val hub = Offset(cx, cy + s * 0.18f)
        drawCircle(color = FogSilver, radius = s * 0.05f, center = hub)
        for (a in listOf(-90.0, 30.0, 150.0)) {
            val rad = a * PI / 180.0
            drawLine(
                color = FogSilver,
                start = hub,
                end = Offset(hub.x + (s * 0.18f * cos(rad)).toFloat(), hub.y + (s * 0.18f * sin(rad)).toFloat()),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
        if (uv && detailed) {
            drawMeasuredText(
                textMeasurer = textMeasurer,
                text = "UV: 1 · 2 · 4",
                topLeft = Offset(cx - s * 0.24f, top + s * 0.04f),
                maxWidth = (s * 0.6f).toInt(),
                color = UltravioletCyan,
                fontSizeSp = (u * 0.032f).coerceIn(6f, 10.5f),
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        // Interior steel locking bolts
        drawRect(color = FogSilver, topLeft = Offset(left + s * 0.78f, top + s * 0.22f), size = Size(s * 0.14f, s * 0.10f))
        drawRect(color = FogSilver, topLeft = Offset(left + s * 0.78f, top + s * 0.66f), size = Size(s * 0.14f, s * 0.10f))
        if (detailed) {
            drawMeasuredText(
                textMeasurer = textMeasurer,
                text = "DEADBOLT\nMECHANISM",
                topLeft = Offset(left + s * 0.14f, cy - u * 0.04f),
                maxWidth = (s * 0.56f).toInt(),
                color = ParchmentIvory,
                fontSizeSp = (u * 0.032f).coerceIn(6f, 10.5f)
            )
        }
    }
}

private fun DrawScope.drawOakDoor(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    val dw = u * 0.58f
    val dh = u * 0.78f
    val left = cx - dw / 2f
    val top = cy - dh / 2f
    drawRoundRect(
        color = Color(0xFF533622),
        topLeft = Offset(left, top),
        size = Size(dw, dh),
        cornerRadius = CornerRadius(8f, 8f)
    )
    drawRoundRect(
        color = Color(0xFF372214),
        topLeft = Offset(left + dw * 0.14f, top + dh * 0.10f),
        size = Size(dw * 0.72f, dh * 0.34f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(3f)
    )
    drawRoundRect(
        color = Color(0xFF372214),
        topLeft = Offset(left + dw * 0.14f, top + dh * 0.52f),
        size = Size(dw * 0.72f, dh * 0.36f),
        cornerRadius = CornerRadius(4f, 4f),
        style = Stroke(3f)
    )
    // Brass doorknob + deadbolt plate
    val knobX = if (isBackView) left + dw * 0.18f else left + dw * 0.82f
    drawCircle(color = BrassAmber, radius = u * 0.042f, center = Offset(knobX, cy + dh * 0.06f))
    drawRoundRect(
        color = BrassMuted,
        topLeft = Offset(knobX - u * 0.025f, cy - dh * 0.10f),
        size = Size(u * 0.05f, u * 0.09f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    if (uv) {
        drawCircle(
            color = UltravioletCyan.copy(alpha = 0.45f),
            radius = u * 0.07f,
            center = Offset(knobX, cy + dh * 0.06f),
            style = Stroke(2.5f)
        )
    }
    if (isBackView && detailed) {
        drawMeasuredText(
            textMeasurer = textMeasurer,
            text = "PRIVATE STUDY",
            topLeft = Offset(left + dw * 0.16f, top + dh * 0.24f),
            maxWidth = (dw * 0.68f).toInt(),
            color = BrassBright,
            fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
            fontWeight = FontWeight.Bold
        )
    }
}

private fun DrawScope.drawCoatPocket(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    val cw = u * 0.62f
    val ch = u * 0.74f
    val left = cx - cw / 2f
    val top = cy - ch / 2f
    drawRoundRect(
        color = Color(0xFF2D3138),
        topLeft = Offset(left, top),
        size = Size(cw, ch),
        cornerRadius = CornerRadius(12f, 12f)
    )
    if (!isBackView) {
        // Coat pocket + peeking cleaning ticket corner
        drawRoundRect(
            color = Color(0xFFEBD9B8),
            topLeft = Offset(cx - cw * 0.12f, cy - ch * 0.12f),
            size = Size(cw * 0.36f, ch * 0.22f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRect(
            color = Color(0xFF20242B),
            topLeft = Offset(left + cw * 0.16f, cy),
            size = Size(cw * 0.68f, ch * 0.26f)
        )
    } else if (detailed) {
        drawMeasuredText(
            textMeasurer = textMeasurer,
            text = if (uv) "UV: Damp storm wool" else "Charcoal Wool Coat",
            topLeft = Offset(left + cw * 0.16f, cy - u * 0.04f),
            maxWidth = (cw * 0.70f).toInt(),
            color = if (uv) UltravioletCyan else FogSilver,
            fontSizeSp = (u * 0.032f).coerceIn(6f, 10.5f)
        )
    }
}

private fun DrawScope.drawBankerLamp(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean
) {
    val shadeColor = if (isBackView) Color(0xFF135C36) else EmeraldVerified
    drawOval(
        color = shadeColor,
        topLeft = Offset(cx - u * 0.24f, cy - u * 0.24f),
        size = Size(u * 0.48f, u * 0.22f)
    )
    drawRect(
        color = BrassAmber,
        topLeft = Offset(cx - u * 0.025f, cy - u * 0.04f),
        size = Size(u * 0.05f, u * 0.28f)
    )
    drawOval(
        color = BrassMuted,
        topLeft = Offset(cx - u * 0.18f, cy + u * 0.20f),
        size = Size(u * 0.36f, u * 0.10f)
    )
    if (uv) {
        drawCircle(
            color = UltravioletCyan.copy(alpha = 0.4f),
            radius = u * 0.12f,
            center = Offset(cx, cy - u * 0.12f),
            style = Stroke(2f)
        )
    }
}

private fun DrawScope.drawVictimClues(
    cx: Float,
    cy: Float,
    u: Float,
    uv: Boolean,
    isBackView: Boolean,
    detailed: Boolean,
    textMeasurer: TextMeasurer
) {
    if (!isBackView) {
        // Non-graphic close-up of Julian's torn dress shirt cuff, wine splash & missing button
        val sleeveW = u * 0.68f
        val sleeveH = u * 0.44f
        val left = cx - sleeveW / 2f
        val top = cy - sleeveH / 2f
        rotate(-10f, pivot = Offset(cx, cy)) {
            drawRoundRect(
                color = Color(0xFF2B2F37),
                topLeft = Offset(left, top + sleeveH * 0.18f),
                size = Size(sleeveW * 0.56f, sleeveH * 0.68f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            // White dress cuff extending right
            drawRoundRect(
                color = ParchmentIvory,
                topLeft = Offset(left + sleeveW * 0.48f, top + sleeveH * 0.16f),
                size = Size(sleeveW * 0.38f, sleeveH * 0.64f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            // Wine splash across sleeve cuff
            drawOval(
                color = Color(0xFF5A1622).copy(alpha = 0.68f),
                topLeft = Offset(left + sleeveW * 0.54f, top + sleeveH * 0.28f),
                size = Size(sleeveW * 0.22f, sleeveH * 0.30f)
            )
            // Torn cuff tear notch & dangling pearl button
            drawCircle(
                color = Color(0xFFE6DFD1),
                radius = u * 0.036f,
                center = Offset(left + sleeveW * 0.72f, top + sleeveH * 0.68f)
            )
            drawCircle(
                color = NoirSlate,
                radius = u * 0.010f,
                center = Offset(left + sleeveW * 0.72f, top + sleeveH * 0.68f)
            )
            if (uv) {
                // Grey wool suit fibers & orange rust flecks visible under UV
                for (i in 0..4) {
                    val fy = top + sleeveH * (0.28f + i * 0.08f)
                    drawLine(
                        color = UltravioletCyan,
                        start = Offset(left + sleeveW * 0.74f, fy),
                        end = Offset(left + sleeveW * 0.84f, fy + 4f),
                        strokeWidth = 2.4f,
                        cap = StrokeCap.Round
                    )
                }
            }
            if (detailed) {
                drawMeasuredText(
                    textMeasurer = textMeasurer,
                    text = if (uv) "UV: Grey wool & rust dust" else "Torn Cuff & Spilled Wine",
                    topLeft = Offset(left + sleeveW * 0.06f, top + sleeveH * 0.92f),
                    maxWidth = (sleeveW * 0.9f).toInt(),
                    color = if (uv) UltravioletCyan else FogSilver,
                    fontSizeSp = (u * 0.031f).coerceIn(6f, 10.5f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    } else {
        // Reverse view: monogrammed silver collar pin & medical pulse note
        val cw = u * 0.60f
        val ch = u * 0.42f
        val left = cx - cw / 2f
        val top = cy - ch / 2f
        drawRoundRect(
            color = ParchmentPaperAged,
            topLeft = Offset(left, top),
            size = Size(cw, ch),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawRoundRect(
            color = Color(0xFFD0D6E0),
            topLeft = Offset(cx - cw * 0.24f, cy - u * 0.03f),
            size = Size(cw * 0.48f, u * 0.06f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        if (detailed) {
            drawMeasuredText(
                textMeasurer = textMeasurer,
                text = "J. MERCER · STEADY PULSE",
                topLeft = Offset(left + cw * 0.12f, top + ch * 0.18f),
                maxWidth = (cw * 0.76f).toInt(),
                color = SepiaInk,
                fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
            drawMeasuredText(
                textMeasurer = textMeasurer,
                text = "Paramedics en route",
                topLeft = Offset(left + cw * 0.18f, top + ch * 0.68f),
                maxWidth = (cw * 0.66f).toInt(),
                color = SepiaMuted,
                fontSizeSp = (u * 0.028f).coerceIn(6f, 9.5f),
                fontStyle = FontStyle.Italic
            )
        }
    }
}

