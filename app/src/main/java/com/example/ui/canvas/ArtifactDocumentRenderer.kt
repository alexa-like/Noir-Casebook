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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.sp
import com.example.core.model.ForensicVisualType
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.ParchmentPaperAged
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.UltravioletCyan
import com.example.ui.theme.WaxCrimson

internal fun DrawScope.drawDocumentArtifact(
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
        ForensicVisualType.CONCERT_PROGRAM -> {
            val pw = u * 0.68f
            val ph = u * 0.80f
            val left = cx - pw / 2f
            val top = cy - ph / 2f
            rotate(if (isBackView) 2.5f else -3f, pivot = Offset(cx, cy)) {
                // Soft drop shadow
                drawTornProgramPath(
                    left = left + 5f,
                    top = top + 6f,
                    pw = pw,
                    ph = ph,
                    color = Color(0x58000000),
                    isBackView = isBackView
                )
                // Cream brochure sheet with torn bottom-right corner
                drawTornProgramPath(
                    left = left,
                    top = top,
                    pw = pw,
                    ph = ph,
                    color = if (isBackView) ParchmentPaperAged else ParchmentPaper,
                    isBackView = isBackView
                )

                // Fold crease down middle
                drawLine(
                    color = SepiaMuted.copy(alpha = 0.22f),
                    start = Offset(left + pw * 0.04f, cy),
                    end = Offset(left + pw * 0.96f, cy),
                    strokeWidth = 1.5f
                )

                if (!isBackView) {
                    // Gold/navy concert header border
                    drawRect(
                        color = Color(0xFF1F2A3A),
                        topLeft = Offset(left + pw * 0.09f, top + ph * 0.09f),
                        size = Size(pw * 0.82f, ph * 0.14f)
                    )
                    drawRect(
                        color = BrassAmber.copy(alpha = 0.75f),
                        topLeft = Offset(left + pw * 0.09f, top + ph * 0.09f),
                        size = Size(pw * 0.82f, ph * 0.14f),
                        style = Stroke(width = 1.5f)
                    )

                    if (detailed) {
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "SYMPHONY HALL · OCT 14",
                            topLeft = Offset(left + pw * 0.14f, top + ph * 0.125f),
                            maxWidth = (pw * 0.72f).toInt(),
                            color = BrassBright,
                            fontSizeSp = (u * 0.036f).coerceIn(7f, 12f),
                            fontWeight = FontWeight.Bold
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "CHOPIN · NOCTURNE OP. 9 NO. 2",
                            topLeft = Offset(left + pw * 0.10f, top + ph * 0.28f),
                            maxWidth = (pw * 0.80f).toInt(),
                            color = SepiaInk,
                            fontSizeSp = (u * 0.034f).coerceIn(6.5f, 11f),
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.SemiBold
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "Box Seat 4B · Evening Gala",
                            topLeft = Offset(left + pw * 0.10f, top + ph * 0.37f),
                            maxWidth = (pw * 0.80f).toInt(),
                            color = SepiaMuted,
                            fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
                            fontFamily = FontFamily.Serif
                        )
                        // Handwritten margin ink note matching Case 01
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "11:42 PM — Don't leave\nbefore we settle this.\n   — J.M.",
                            topLeft = Offset(left + pw * 0.11f, top + ph * 0.54f),
                            maxWidth = (pw * 0.76f).toInt(),
                            color = Color(0xFF1A2B52),
                            fontSizeSp = (u * 0.036f).coerceIn(7f, 12f),
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        for (i in 0..3) {
                            val ly = top + ph * (0.32f + i * 0.11f)
                            drawLine(
                                color = if (i >= 2) Color(0xFF1A2B52) else SepiaInk.copy(alpha = 0.6f),
                                start = Offset(left + pw * 0.14f, ly),
                                end = Offset(left + pw * if (i == 3) 0.56f else 0.78f, ly),
                                strokeWidth = 2.5f
                            )
                        }
                    }
                } else {
                    // Back panel: Hall crest + indented UV debt note
                    drawCircle(
                        color = BrassMuted.copy(alpha = 0.5f),
                        radius = u * 0.085f,
                        center = Offset(cx, top + ph * 0.24f),
                        style = Stroke(2f)
                    )
                    if (detailed) {
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "SYMPHONY HALL ARCHIVE",
                            topLeft = Offset(left + pw * 0.16f, top + ph * 0.36f),
                            maxWidth = (pw * 0.68f).toInt(),
                            color = SepiaMuted.copy(alpha = 0.75f),
                            fontSizeSp = (u * 0.028f).coerceIn(6f, 9.5f),
                            fontFamily = FontFamily.Serif
                        )
                        val indentColor = if (uv) UltravioletCyan else SepiaMuted.copy(alpha = 0.26f)
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "M.T. owes $180,000\nby midnight.",
                            topLeft = Offset(left + pw * 0.14f, top + ph * 0.54f),
                            maxWidth = (pw * 0.72f).toInt(),
                            color = indentColor,
                            fontSizeSp = (u * 0.036f).coerceIn(7f, 12f),
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = if (uv) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                if (uv) {
                    drawLine(
                        color = UltravioletCyan.copy(alpha = 0.65f),
                        start = Offset(left + pw * 0.12f, top + ph * 0.72f),
                        end = Offset(left + pw * 0.72f, top + ph * 0.72f),
                        strokeWidth = 3f
                    )
                }
            }
        }

        ForensicVisualType.PROVENANCE_LEDGER -> {
            if (!isBackView) {
                // Open oxblood leather-bound valuation ledger with brass clasps
                val bw = u * 0.84f
                val bh = u * 0.72f
                val left = cx - bw / 2f
                val top = cy - bh / 2f

                // Shadow + Leather Cover
                drawRoundRect(
                    color = Color(0x55000000),
                    topLeft = Offset(left + 4f, top + 6f),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRoundRect(
                    color = Color(0xFF4C1418),
                    topLeft = Offset(left, top),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Brass corner plates
                listOf(
                    Offset(left, top),
                    Offset(left + bw - u * 0.08f, top),
                    Offset(left, top + bh - u * 0.08f),
                    Offset(left + bw - u * 0.08f, top + bh - u * 0.08f)
                ).forEach { corner ->
                    drawRoundRect(
                        color = BrassAmber,
                        topLeft = corner,
                        size = Size(u * 0.08f, u * 0.08f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
                // Cream spread pages
                val pad = u * 0.045f
                drawRoundRect(
                    color = ParchmentPaper,
                    topLeft = Offset(left + pad, top + pad),
                    size = Size(bw - pad * 2f, bh - pad * 2f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Center stitched spine shadow
                drawLine(
                    color = SepiaMuted.copy(alpha = 0.45f),
                    start = Offset(cx, top + pad),
                    end = Offset(cx, top + bh - pad),
                    strokeWidth = 3f
                )
                // Ruled accounting lines
                for (r in 1..5) {
                    val ry = top + pad + bh * (0.18f + r * 0.11f)
                    drawLine(
                        color = Color(0xFF7B93A8).copy(alpha = 0.35f),
                        start = Offset(left + pad * 1.4f, ry),
                        end = Offset(left + bw - pad * 1.4f, ry),
                        strokeWidth = 1f
                    )
                }
                if (detailed) {
                    drawMeasuredText(
                        textMeasurer = textMeasurer,
                        text = "MERCER &\nTHORNE\n\nLot 14  $65k\nLot 22  $55k\nLot 31  $60k",
                        topLeft = Offset(left + pad * 1.5f, top + pad * 1.5f),
                        maxWidth = (bw * 0.40f).toInt(),
                        color = SepiaInk,
                        fontSizeSp = (u * 0.031f).coerceIn(6f, 10.5f),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Medium
                    )
                    drawMeasuredText(
                        textMeasurer = textMeasurer,
                        text = "FAKE\nPROVENANCE\n\nConfront M.T.\nOct 14\nTotal: $180,000",
                        topLeft = Offset(cx + pad * 0.7f, top + pad * 1.8f),
                        maxWidth = (bw * 0.40f).toInt(),
                        color = WaxCrimson,
                        fontSizeSp = (u * 0.031f).coerceIn(6f, 10.5f),
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Back view: closed crimson leather spine with brass strap clasp & UV turpentine smears
                val lw = u * 0.62f
                val lh = u * 0.78f
                val left = cx - lw / 2f
                val top = cy - lh / 2f
                drawRoundRect(
                    color = Color(0xFF471216),
                    topLeft = Offset(left, top),
                    size = Size(lw, lh),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawRect(
                    color = BrassAmber,
                    topLeft = Offset(left + lw * 0.05f, top),
                    size = Size(lw * 0.09f, lh)
                )
                drawRoundRect(
                    color = BrassMuted,
                    topLeft = Offset(left + lw * 0.06f, top + lh * 0.06f),
                    size = Size(lw * 0.88f, lh * 0.88f),
                    cornerRadius = CornerRadius(6f, 6f),
                    style = Stroke(1.5f)
                )
                // Leather strap & brass snap clasp
                drawRoundRect(
                    color = Color(0xFF2D0B0D),
                    topLeft = Offset(left + lw * 0.72f, cy - lh * 0.09f),
                    size = Size(lw * 0.30f, lh * 0.18f),
                    cornerRadius = CornerRadius(5f, 5f)
                )
                drawCircle(color = BrassBright, radius = u * 0.035f, center = Offset(left + lw * 0.86f, cy))

                if (detailed) {
                    drawMeasuredText(
                        textMeasurer = textMeasurer,
                        text = "VALUATIONS\nLEDGER · 4B",
                        topLeft = Offset(left + lw * 0.24f, top + lh * 0.30f),
                        maxWidth = (lw * 0.62f).toInt(),
                        color = BrassBright,
                        fontSizeSp = (u * 0.034f).coerceIn(6.5f, 11f),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (uv) {
                    drawOval(
                        color = UltravioletCyan.copy(alpha = 0.38f),
                        topLeft = Offset(left + lw * 0.28f, top + lh * 0.56f),
                        size = Size(lw * 0.44f, lh * 0.22f)
                    )
                }
            }
        }

        ForensicVisualType.TELEPHONE_MEMO -> {
            val pw = u * 0.68f
            val ph = u * 0.80f
            val left = cx - pw / 2f
            val top = cy - ph / 2f
            rotate(if (isBackView) -2f else 2f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = Color(0x55000000),
                    topLeft = Offset(left + 4f, top + 6f),
                    size = Size(pw, ph),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = if (isBackView) Color(0xFF9C9486) else ParchmentIvory,
                    topLeft = Offset(left, top),
                    size = Size(pw, ph),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                // Top metal spiral binding rings
                val ringCount = 8
                for (i in 0 until ringCount) {
                    val rx = left + pw * (0.11f + i * (0.78f / (ringCount - 1)))
                    drawCircle(
                        color = Color(0xFF6B737E),
                        radius = u * 0.028f,
                        center = Offset(rx, top + ph * 0.04f),
                        style = Stroke(width = 2.6f)
                    )
                }
                if (!isBackView) {
                    // Pale blue ruled lines + red margin
                    for (r in 0..6) {
                        val ry = top + ph * (0.20f + r * 0.105f)
                        drawLine(
                            color = Color(0xFF6B93B8).copy(alpha = 0.32f),
                            start = Offset(left + pw * 0.06f, ry),
                            end = Offset(left + pw * 0.94f, ry),
                            strokeWidth = 1f
                        )
                    }
                    drawLine(
                        color = CrimsonClue.copy(alpha = 0.35f),
                        start = Offset(left + pw * 0.15f, top + ph * 0.11f),
                        end = Offset(left + pw * 0.15f, top + ph * 0.94f),
                        strokeWidth = 1.5f
                    )
                    // Subtle coffee cup ring stain
                    drawCircle(
                        color = Color(0xFF6C4A2C).copy(alpha = 0.22f),
                        radius = u * 0.10f,
                        center = Offset(left + pw * 0.78f, top + ph * 0.80f),
                        style = Stroke(width = 3f)
                    )
                    if (detailed) {
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "MESSAGE LOG · OCT 14",
                            topLeft = Offset(left + pw * 0.18f, top + ph * 0.14f),
                            maxWidth = (pw * 0.74f).toInt(),
                            color = SepiaMuted,
                            fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
                            fontWeight = FontWeight.Bold
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "11:15 PM — M.T.\ndownstairs, buzz\nhim up.\n\n11:35 PM — M.T.\nwon't pay. Call D.A.",
                            topLeft = Offset(left + pw * 0.18f, top + ph * 0.27f),
                            maxWidth = (pw * 0.74f).toInt(),
                            color = Color(0xFF1F2A44),
                            fontSizeSp = (u * 0.034f).coerceIn(6.5f, 11.5f),
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic
                        )
                    }
                } else {
                    if (detailed) {
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "APT 4B · STAND PAD",
                            topLeft = Offset(left + pw * 0.18f, top + ph * 0.22f),
                            maxWidth = (pw * 0.68f).toInt(),
                            color = Color(0xFF2B2823),
                            fontSizeSp = (u * 0.032f).coerceIn(6f, 11f),
                            fontWeight = FontWeight.SemiBold
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = if (uv) "UV: Receiver wiped\nclean of prints" else "Faint carbon sheet\nimpressions...",
                            topLeft = Offset(left + pw * 0.16f, top + ph * 0.44f),
                            maxWidth = (pw * 0.70f).toInt(),
                            color = if (uv) UltravioletCyan else Color(0xFF474139),
                            fontSizeSp = (u * 0.032f).coerceIn(6f, 11f),
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            }
        }

        ForensicVisualType.CLEANING_STUB -> {
            val sw = u * 0.78f
            val sh = u * 0.56f
            val left = cx - sw / 2f
            val top = cy - sh / 2f
            rotate(if (isBackView) 3f else -4f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = Color(0x55000000),
                    topLeft = Offset(left + 4f, top + 5f),
                    size = Size(sw, sh),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = if (isBackView) Color(0xFFD5C3A3) else Color(0xFFEBD9B8),
                    topLeft = Offset(left, top),
                    size = Size(sw, sh),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Perforated stub tear line
                val tearX = left + sw * 0.24f
                for (d in 0..8) {
                    val dy = top + sh * (0.08f + d * 0.105f)
                    drawCircle(color = NoirObsidian.copy(alpha = 0.45f), radius = 2.2f, center = Offset(tearX, dy))
                }
                if (!isBackView) {
                    // Crimson ticket number + PAID stamp
                    drawRoundRect(
                        color = WaxCrimson.copy(alpha = 0.85f),
                        topLeft = Offset(left + sw * 0.62f, top + sh * 0.56f),
                        size = Size(sw * 0.28f, sh * 0.22f),
                        cornerRadius = CornerRadius(4f, 4f),
                        style = Stroke(2f)
                    )
                    // Damp storm-water smudge
                    drawOval(
                        color = Color(0xFF4D6278).copy(alpha = if (uv) 0.35f else 0.18f),
                        topLeft = Offset(left + sw * 0.05f, top + sh * 0.55f),
                        size = Size(sw * 0.30f, sh * 0.34f)
                    )
                    if (detailed) {
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "NO.\n4821",
                            topLeft = Offset(left + sw * 0.04f, top + sh * 0.16f),
                            maxWidth = (sw * 0.18f).toInt(),
                            color = WaxCrimson,
                            fontSizeSp = (u * 0.032f).coerceIn(6f, 10.5f),
                            fontWeight = FontWeight.Bold
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "VANCE CONSERVATORY\nCLEANERS",
                            topLeft = Offset(left + sw * 0.29f, top + sh * 0.10f),
                            maxWidth = (sw * 0.66f).toInt(),
                            color = SepiaInk,
                            fontSizeSp = (u * 0.031f).coerceIn(6f, 10.5f),
                            fontWeight = FontWeight.Bold
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "Elena Vance · Oct 14\nCharcoal Trench Coat",
                            topLeft = Offset(left + sw * 0.29f, top + sh * 0.36f),
                            maxWidth = (sw * 0.64f).toInt(),
                            color = SepiaMuted,
                            fontSizeSp = (u * 0.029f).coerceIn(6f, 9.8f)
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "PAID",
                            topLeft = Offset(left + sw * 0.68f, top + sh * 0.60f),
                            maxWidth = (sw * 0.24f).toInt(),
                            color = WaxCrimson,
                            fontSizeSp = (u * 0.034f).coerceIn(6.5f, 11f),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                } else {
                    if (detailed) {
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "CLAIM CHECK · #4821\nPRESENT FOR PICKUP",
                            topLeft = Offset(left + sw * 0.30f, top + sh * 0.24f),
                            maxWidth = (sw * 0.62f).toInt(),
                            color = SepiaInk,
                            fontSizeSp = (u * 0.031f).coerceIn(6f, 10.5f),
                            fontWeight = FontWeight.SemiBold
                        )
                        if (uv) {
                            drawMeasuredText(
                                textMeasurer = textMeasurer,
                                text = "UV: Fresh 9:30 PM rain",
                                topLeft = Offset(left + sw * 0.30f, top + sh * 0.60f),
                                maxWidth = (sw * 0.62f).toInt(),
                                color = UltravioletCyan,
                                fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        ForensicVisualType.POLICE_AFFIDAVIT -> {
            val pw = u * 0.70f
            val ph = u * 0.82f
            val left = cx - pw / 2f
            val top = cy - ph / 2f
            rotate(if (isBackView) -1.5f else 1.5f, pivot = Offset(cx, cy)) {
                drawRoundRect(
                    color = Color(0x55000000),
                    topLeft = Offset(left + 5f, top + 6f),
                    size = Size(pw, ph),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = if (isBackView) ParchmentPaperAged else ParchmentIvory,
                    topLeft = Offset(left, top),
                    size = Size(pw, ph),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                // Legal double margin rule
                drawLine(
                    color = WaxCrimson.copy(alpha = 0.45f),
                    start = Offset(left + pw * 0.11f, top + ph * 0.05f),
                    end = Offset(left + pw * 0.11f, top + ph * 0.95f),
                    strokeWidth = 1.5f
                )
                if (!isBackView) {
                    // Wax notary seal bottom-right
                    val sealCenter = Offset(left + pw * 0.77f, top + ph * 0.81f)
                    drawCircle(color = WaxCrimson, radius = u * 0.075f, center = sealCenter)
                    drawCircle(color = BrassAmber, radius = u * 0.052f, center = sealCenter, style = Stroke(1.8f))
                    if (detailed) {
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "SWORN AFFIDAVIT",
                            topLeft = Offset(left + pw * 0.17f, top + ph * 0.09f),
                            maxWidth = (pw * 0.76f).toInt(),
                            color = SepiaInk,
                            fontSizeSp = (u * 0.038f).coerceIn(7f, 12.5f),
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "TO: DISTRICT ATTORNEY\nRE: MARCUS THORNE\n\nThree gallery paintings\ncarry forged provenance\ncertificates ($180,000).",
                            topLeft = Offset(left + pw * 0.17f, top + ph * 0.21f),
                            maxWidth = (pw * 0.76f).toInt(),
                            color = SepiaInk,
                            fontSizeSp = (u * 0.031f).coerceIn(6f, 10.5f),
                            fontFamily = FontFamily.Serif
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "NOTARIZED · OCT 14",
                            topLeft = Offset(left + pw * 0.17f, top + ph * 0.65f),
                            maxWidth = (pw * 0.56f).toInt(),
                            color = WaxCrimson,
                            fontSizeSp = (u * 0.030f).coerceIn(6f, 10f),
                            fontWeight = FontWeight.Bold
                        )
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "Julian Mercer",
                            topLeft = Offset(left + pw * 0.17f, top + ph * 0.78f),
                            maxWidth = (pw * 0.48f).toInt(),
                            color = Color(0xFF1A2847),
                            fontSizeSp = (u * 0.038f).coerceIn(7f, 12.5f),
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic
                        )
                    }
                } else {
                    // Folded legal backing + pried wax seal smudge
                    drawLine(
                        color = SepiaMuted.copy(alpha = 0.35f),
                        start = Offset(left, top + ph * 0.34f),
                        end = Offset(left + pw, top + ph * 0.34f),
                        strokeWidth = 2f
                    )
                    val sealCenter = Offset(cx, top + ph * 0.34f)
                    drawCircle(color = WaxCrimson, radius = u * 0.07f, center = sealCenter)
                    if (uv) {
                        drawCircle(
                            color = UltravioletCyan.copy(alpha = 0.5f),
                            radius = u * 0.10f,
                            center = Offset(sealCenter.x + u * 0.05f, sealCenter.y),
                            style = Stroke(3f)
                        )
                    }
                    if (detailed) {
                        drawMeasuredText(
                            textMeasurer = textMeasurer,
                            text = "CONFIDENTIAL · D.A. BRIEF\nCASE: THORNE GALLERY",
                            topLeft = Offset(left + pw * 0.17f, top + ph * 0.50f),
                            maxWidth = (pw * 0.72f).toInt(),
                            color = SepiaInk,
                            fontSizeSp = (u * 0.032f).coerceIn(6f, 11f),
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        else -> Unit
    }
}

private fun DrawScope.drawTornProgramPath(
    left: Float,
    top: Float,
    pw: Float,
    ph: Float,
    color: Color,
    isBackView: Boolean
) {
    val path = Path().apply {
        moveTo(left, top)
        lineTo(left + pw, top)
        if (!isBackView) {
            lineTo(left + pw, top + ph * 0.80f)
            lineTo(left + pw * 0.86f, top + ph * 0.87f)
            lineTo(left + pw * 0.80f, top + ph * 0.94f)
            lineTo(left + pw * 0.66f, top + ph)
            lineTo(left, top + ph)
        } else {
            lineTo(left + pw, top + ph)
            lineTo(left + pw * 0.34f, top + ph)
            lineTo(left + pw * 0.20f, top + ph * 0.94f)
            lineTo(left + pw * 0.14f, top + ph * 0.87f)
            lineTo(left, top + ph * 0.80f)
        }
        close()
    }
    drawPath(path = path, color = color)
}

internal fun DrawScope.drawMeasuredText(
    textMeasurer: TextMeasurer,
    text: String,
    topLeft: Offset,
    maxWidth: Int,
    color: Color,
    fontSizeSp: Float,
    fontFamily: FontFamily = FontFamily.SansSerif,
    fontStyle: FontStyle = FontStyle.Normal,
    fontWeight: FontWeight = FontWeight.Normal
) {
    if (maxWidth <= 8) return
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            color = color,
            fontSize = fontSizeSp.sp,
            fontFamily = fontFamily,
            fontStyle = fontStyle,
            fontWeight = fontWeight,
            lineHeight = (fontSizeSp * 1.24f).sp
        ),
        overflow = TextOverflow.Ellipsis,
        constraints = Constraints(maxWidth = maxWidth)
    )
    drawText(
        textLayoutResult = result,
        topLeft = topLeft
    )
}
