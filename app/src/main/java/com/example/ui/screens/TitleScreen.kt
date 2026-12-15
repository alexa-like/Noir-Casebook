package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.CaseDefinition
import com.example.data.local.CaseSaveEntity
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.FogSilver
import com.example.ui.theme.LeatherCover
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirCharcoal
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WaxCrimson
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TitleScreen(
    cases: List<CaseDefinition>,
    savedSummaries: Map<String, CaseSaveEntity>,
    onStartNewCase: (String) -> Unit,
    onResumeCase: (String) -> Unit,
    onResetCase: (String) -> Unit
) {
    var selectedCaseId by remember(cases) { mutableStateOf(cases.firstOrNull()?.id.orEmpty()) }
    var casePendingReset by remember { mutableStateOf<CaseDefinition?>(null) }

    val activeCase = cases.firstOrNull { it.id == selectedCaseId } ?: cases.first()
    val activeSave = savedSummaries[activeCase.id]
    val activeSceneDrawable = SceneAssetRegistry.resolveSceneDrawable(activeCase.locations.first().sceneAssetId)

    val infiniteTransition = rememberInfiniteTransition(label = "menu_atmosphere")
    val dustPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "menu_dust"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian)
            .testTag("title_screen")
    ) {
        // Atmospheric full-bleed backdrop crossfading with active case art
        AnimatedContent(
            targetState = activeSceneDrawable,
            transitionSpec = { fadeIn(tween(450)) togetherWith fadeOut(tween(450)) },
            label = "backdrop_art"
        ) { resId ->
            Image(
                painter = painterResource(id = resId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.40f,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Directional noir scrim + subtle floating dust motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        NoirObsidian.copy(alpha = 0.96f),
                        NoirObsidian.copy(alpha = 0.80f),
                        NoirObsidian.copy(alpha = 0.62f),
                        NoirObsidian.copy(alpha = 0.88f)
                    )
                )
            )
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NoirObsidian.copy(alpha = 0.55f),
                        Color.Transparent,
                        NoirObsidian.copy(alpha = 0.82f)
                    )
                )
            )

            for (i in 0 until 18) {
                val bx = ((i * 67) % 100) / 100f
                val by = ((i * 43) % 100) / 100f
                val dx = sin(dustPhase + i * 0.6f) * 0.01f
                val dy = cos(dustPhase * 0.7f + i * 0.9f) * 0.012f
                drawCircle(
                    color = BrassBright.copy(alpha = 0.14f + (i % 3) * 0.04f),
                    radius = 1.5f + (i % 3),
                    center = Offset(w * (bx + dx), h * (by + dy))
                )
            }
        }

        // Fixed landscape two-stage viewport (no outer page scrolling)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            val isCompactHeight = maxHeight < 410.dp

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Stage: Brand Crest, Tagline & Story Case Selector
                Column(
                    modifier = Modifier
                        .weight(0.37f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Bespoke brass emblem
                            Canvas(modifier = Modifier.size(28.dp)) {
                                val r = size.minDimension / 2f
                                drawCircle(
                                    color = BrassAmber,
                                    radius = r * 0.88f,
                                    style = Stroke(width = 1.8.dp.toPx())
                                )
                                drawCircle(
                                    color = BrassBright,
                                    radius = r * 0.22f,
                                    center = Offset(center.x, center.y - r * 0.14f)
                                )
                                drawLine(
                                    color = BrassBright,
                                    start = Offset(center.x, center.y - r * 0.02f),
                                    end = Offset(center.x, center.y + r * 0.36f),
                                    strokeWidth = 2.dp.toPx()
                                )
                            }
                            Text(
                                text = "CASES",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrassAmber
                            )
                        }

                        Text(
                            text = "Noir Casebook",
                            style = if (isCompactHeight) {
                                MaterialTheme.typography.displayMedium
                            } else {
                                MaterialTheme.typography.displayLarge
                            },
                            color = ParchmentIvory
                        )

                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(BrassAmber, Color.Transparent)
                                    )
                                )
                        )

                        Text(
                            text = "Search quiet rooms, find hidden clues, and catch the killer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FogSilver,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Case Archive Selector Index
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = if (isCompactHeight) 8.dp else 14.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "CHOOSE A CASE",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassMuted,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(cases, key = { it.id }) { item ->
                                val itemSave = savedSummaries[item.id]
                                val isSelected = item.id == activeCase.id
                                CaseIndexTab(
                                    caseDef = item,
                                    save = itemSave,
                                    isSelected = isSelected,
                                    onClick = { selectedCaseId = item.id }
                                )
                            }
                        }
                    }

                    // Quiet auto-save reassurance footer
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = BrassAmber.copy(alpha = 0.75f),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Progress saves automatically",
                            style = MaterialTheme.typography.bodySmall,
                            color = FogSilver.copy(alpha = 0.8f)
                        )
                    }
                }

                // Right Stage: Featured Case Dossier Card with Artwork & Primary Action
                Box(
                    modifier = Modifier
                        .weight(0.63f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = activeCase,
                        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) },
                        label = "featured_case_dossier"
                    ) { caseItem ->
                        val caseSave = savedSummaries[caseItem.id]
                        FeaturedCaseDossier(
                            caseDef = caseItem,
                            save = caseSave,
                            compactHeight = isCompactHeight,
                            onStartNew = { onStartNewCase(caseItem.id) },
                            onResume = { onResumeCase(caseItem.id) },
                            onRequestReset = { casePendingReset = caseItem }
                        )
                    }
                }
            }
        }
    }

    casePendingReset?.let { target ->
        AlertDialog(
            onDismissRequest = { casePendingReset = null },
            containerColor = WalnutDark,
            titleContentColor = ParchmentIvory,
            textContentColor = FogSilver,
            title = { Text("Restart Case?", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Text(
                    "Starting \"${target.title}\" over clears your clues and notes for this case.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetCase(target.id)
                        casePendingReset = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonClue, contentColor = ParchmentIvory)
                ) {
                    Text("Restart")
                }
            },
            dismissButton = {
                TextButton(onClick = { casePendingReset = null }) {
                    Text("Cancel", color = BrassAmber)
                }
            }
        )
    }
}

@Composable
private fun CaseIndexTab(
    caseDef: CaseDefinition,
    save: CaseSaveEntity?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) LeatherCover.copy(alpha = 0.94f) else NoirCharcoal.copy(alpha = 0.72f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = when {
                isSelected -> BrassAmber
                save?.isSolved == true -> EmeraldVerified.copy(alpha = 0.55f)
                else -> NoirOutline.copy(alpha = 0.7f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("case_index_${caseDef.id}")
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = caseDef.caseNumber,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) BrassBright else BrassAmber
                )
                Text(
                    text = caseDef.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = ParchmentIvory,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            when {
                save?.isSolved == true -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Solved",
                        tint = EmeraldVerified,
                        modifier = Modifier.size(18.dp)
                    )
                }
                save != null -> {
                    Surface(
                        color = BrassAmber.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "OPEN",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassBright,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                else -> {
                    Text(
                        text = "NEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlightBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedCaseDossier(
    caseDef: CaseDefinition,
    save: CaseSaveEntity?,
    compactHeight: Boolean,
    onStartNew: () -> Unit,
    onResume: () -> Unit,
    onRequestReset: () -> Unit
) {
    val startDrawable = SceneAssetRegistry.resolveSceneDrawable(
        caseDef.locations.first().sceneAssetId
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = WalnutDark.copy(alpha = 0.94f),
        border = BorderStroke(
            width = 1.2.dp,
            color = if (save?.isSolved == true) EmeraldVerified.copy(alpha = 0.65f) else BrassAmber.copy(alpha = 0.55f)
        ),
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxSize()
            .testTag("case_card_${caseDef.id}")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Artwork Stage (flexes gracefully to fill remaining height without scrolling)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Image(
                    painter = painterResource(id = startDrawable),
                    contentDescription = caseDef.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                )

                // Atmospheric fade into lower walnut panel
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    NoirObsidian.copy(alpha = 0.28f),
                                    Color.Transparent,
                                    WalnutDark.copy(alpha = 0.85f),
                                    WalnutDark
                                )
                            )
                        )
                )

                // Subtle brass corner brackets
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val m = 10.dp.toPx()
                    val len = 18.dp.toPx()
                    val stroke = 1.6.dp.toPx()
                    val c = BrassAmber.copy(alpha = 0.55f)
                    // Top-left
                    drawLine(c, Offset(m, m), Offset(m + len, m), stroke)
                    drawLine(c, Offset(m, m), Offset(m, m + len), stroke)
                    // Top-right
                    drawLine(c, Offset(size.width - m, m), Offset(size.width - m - len, m), stroke)
                    drawLine(c, Offset(size.width - m, m), Offset(size.width - m, m + len), stroke)
                }

                // Brass corner accents + Case stamp pills
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = NoirObsidian.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = caseDef.caseNumber,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrassBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    if (save?.isSolved == true) {
                        Surface(
                            color = WaxCrimson.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, BrassBright.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, null, tint = BrassBright, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "SOLVED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentIvory
                                )
                            }
                        }
                    }
                }

                // Title overlaid neatly along bottom of artwork
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 18.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = caseDef.subtitle.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassAmber
                    )
                    Text(
                        text = caseDef.title,
                        style = if (compactHeight) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
                        color = ParchmentIvory
                    )
                }
            }

            // Lower Dossier Info & Action Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = if (compactHeight) 10.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 7.dp else 10.dp)
            ) {
                Text(
                    text = caseDef.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = FogSilver,
                    maxLines = if (compactHeight) 2 else 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetadataPill(icon = Icons.Outlined.Person, text = caseDef.victimName)
                    MetadataPill(icon = Icons.Outlined.Schedule, text = caseDef.incidentTime)
                    MetadataPill(
                        icon = Icons.Outlined.LocationOn,
                        text = "Apartment 4B"
                    )
                }

                if (save != null) {
                    Surface(
                        color = NoirSlate.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "In progress · ${save.currentLocationName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ParchmentIvory
                            )
                            LinearProgressIndicator(
                                progress = { save.percentComplete / 100f },
                                color = if (save.isSolved) EmeraldVerified else BrassAmber,
                                trackColor = NoirObsidian,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onResume,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassAmber,
                                contentColor = NoirObsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("resume_case_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Continue", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onRequestReset,
                            border = BorderStroke(1.dp, NoirOutline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FogSilver),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_case_button")
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Restart")
                        }
                    }
                } else {
                    Button(
                        onClick = onStartNew,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassAmber,
                            contentColor = NoirObsidian
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_case_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Start Case", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = MoonlightBlue, modifier = Modifier.size(14.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = FogSilver,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
