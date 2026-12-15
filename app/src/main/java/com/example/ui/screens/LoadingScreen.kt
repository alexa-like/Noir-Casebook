package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.FogSilver
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirCharcoal
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.WalnutDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LoadingScreen(
    onLoadingComplete: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleShiftY = remember { Animatable(18f) }

    val infiniteTransition = rememberInfiniteTransition(label = "loading_atmosphere")
    val rainPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loading_rain"
    )
    val lampPulse by infiniteTransition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "loading_lamp"
    )
    val dustPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loading_dust"
    )

    LaunchedEffect(Unit) {
        launch {
            titleAlpha.animateTo(1f, animationSpec = tween(durationMillis = 520))
        }
        launch {
            titleShiftY.animateTo(0f, animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing))
        }
        progress.animateTo(
            targetValue = 0.38f,
            animationSpec = tween(durationMillis = 440, easing = FastOutSlowInEasing)
        )
        progress.animateTo(
            targetValue = 0.78f,
            animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
        )
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
        )
        delay(180)
        onLoadingComplete()
    }

    val statusText = when {
        progress.value < 0.38f -> "Opening files..."
        progress.value < 0.80f -> "Setting the scene..."
        else -> "Ready..."
    }

    val kenBurnsScale = 1.0f + progress.value * 0.06f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian)
            .testTag("loading_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_loading_noir_desk),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = kenBurnsScale
                    scaleY = kenBurnsScale
                }
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Breathing banker's lamp glow pool
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x3CF3BA58),
                        Color(0x1842B872),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.27f, h * 0.36f),
                    radius = w * 0.28f * lampPulse
                ),
                center = Offset(w * 0.27f, h * 0.36f),
                radius = w * 0.28f * lampPulse,
                blendMode = BlendMode.Screen
            )

            // Storm rain streaks across the arched window
            for (i in 0 until 28) {
                val rx = w * (0.46f + (i % 11) * 0.021f)
                val ry = h * (((rainPhase + i * 0.14f) % 1f) * 0.48f + 0.04f)
                drawLine(
                    color = MoonlightBlue.copy(alpha = 0.25f),
                    start = Offset(rx, ry),
                    end = Offset(rx - w * 0.005f, ry + h * 0.045f),
                    strokeWidth = 1.6f
                )
            }

            // Drifting warm dust motes in the lamplight
            for (i in 0 until 16) {
                val bx = ((i * 59) % 100) / 100f
                val by = ((i * 37) % 100) / 100f
                val dx = sin(dustPhase + i * 0.7f) * 0.012f
                val dy = cos(dustPhase * 0.8f + i * 0.9f) * 0.014f
                drawCircle(
                    color = BrassBright.copy(alpha = 0.16f + (i % 3) * 0.05f),
                    radius = 1.6f + (i % 3),
                    center = Offset(w * (bx + dx), h * (by + dy))
                )
            }

            // Cinematic vertical & edge vignette
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NoirObsidian.copy(alpha = 0.32f),
                        Color.Transparent,
                        NoirObsidian.copy(alpha = 0.80f),
                        NoirObsidian.copy(alpha = 0.96f)
                    )
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Bottom,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp, vertical = 20.dp)
                .graphicsLayer {
                    alpha = titleAlpha.value
                    translationY = titleShiftY.value
                }
        ) {
            // Bespoke detective keyhole crest
            Canvas(modifier = Modifier.size(36.dp)) {
                val r = size.minDimension / 2f
                drawCircle(
                    color = BrassAmber,
                    radius = r * 0.88f,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = BrassAmber.copy(alpha = 0.3f),
                    radius = r * 0.68f,
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = BrassBright,
                    radius = r * 0.20f,
                    center = Offset(center.x, center.y - r * 0.14f)
                )
                drawLine(
                    color = BrassBright,
                    start = Offset(center.x, center.y - r * 0.04f),
                    end = Offset(center.x, center.y + r * 0.34f),
                    strokeWidth = 2.2.dp.toPx()
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "NOIR CASEBOOK",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                color = ParchmentIvory
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = "MYSTERY GAME",
                style = MaterialTheme.typography.labelSmall,
                color = BrassAmber
            )

            Spacer(Modifier.height(14.dp))

            Surface(
                color = WalnutDark.copy(alpha = 0.88f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.45f)),
                shadowElevation = 10.dp,
                modifier = Modifier.widthIn(max = 430.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.bodySmall,
                            color = FogSilver
                        )
                        Text(
                            text = "${(progress.value * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrassBright
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(NoirCharcoal)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(BrassAmber, BrassBright)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}
