package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.model.CaseDefinition
import com.example.data.local.CaseSaveEntity
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.FogSilver
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirCharcoal
import com.example.ui.theme.NoirElevated
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory

@Composable
fun TitleScreen(
    cases: List<CaseDefinition>,
    savedSummaries: Map<String, CaseSaveEntity>,
    onStartNewCase: (String) -> Unit,
    onResumeCase: (String) -> Unit,
    onResetCase: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_scene_apartment_main),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.36f,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NoirObsidian.copy(alpha = 0.94f),
                            NoirObsidian.copy(alpha = 0.70f),
                            NoirObsidian.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            val isLandscapeSplit = maxWidth >= 600.dp && maxWidth > maxHeight
            val isCompactHeight = maxHeight < 430.dp

            if (isLandscapeSplit) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Pane: Noir Branding & Local Persistence Info
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.Center
                    ) {
                        TitleHeroHeader()
                        Spacer(Modifier.height(16.dp))
                        LocalArchiveNoteCard()
                    }

                    // Right Pane: Case Dossier Cards
                    Column(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                    ) {
                        cases.forEach { caseDef ->
                            val save = savedSummaries[caseDef.id]
                            CaseDossierCard(
                                caseDef = caseDef,
                                save = save,
                                compactBanner = isCompactHeight,
                                onStartNew = { onStartNewCase(caseDef.id) },
                                onResume = { onResumeCase(caseDef.id) },
                                onReset = { onResetCase(caseDef.id) }
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier.widthIn(max = 640.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        TitleHeroHeader()
                        cases.forEach { caseDef ->
                            val save = savedSummaries[caseDef.id]
                            CaseDossierCard(
                                caseDef = caseDef,
                                save = save,
                                compactBanner = false,
                                onStartNew = { onStartNewCase(caseDef.id) },
                                onResume = { onResumeCase(caseDef.id) },
                                onReset = { onResetCase(caseDef.id) }
                            )
                        }
                        LocalArchiveNoteCard()
                    }
                }
            }
        }
    }
}

@Composable
private fun TitleHeroHeader() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            color = BrassAmber.copy(alpha = 0.14f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.45f))
        ) {
            Text(
                text = "DETECTIVE ARCHIVE · LANDSCAPE EDITION",
                style = MaterialTheme.typography.labelSmall,
                color = BrassAmber,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        Text(
            text = "Noir Casebook",
            style = MaterialTheme.typography.displayLarge,
            color = ParchmentIvory
        )

        Text(
            text = "Inspect 2D crime scenes, sweep artifacts under UV light, interrogate suspects, and expose the truth.",
            style = MaterialTheme.typography.bodyLarge,
            color = FogSilver
        )
    }
}

@Composable
private fun LocalArchiveNoteCard() {
    Surface(
        color = NoirCharcoal.copy(alpha = 0.76f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NoirOutline.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.FolderOpen,
                contentDescription = null,
                tint = MoonlightBlue,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = "Offline Case Persistence",
                    style = MaterialTheme.typography.titleSmall,
                    color = ParchmentIvory
                )
                Text(
                    text = "Clues, unlocked rooms, and suspect contradictions are saved automatically on your device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FogSilver
                )
            }
        }
    }
}

@Composable
private fun CaseDossierCard(
    caseDef: CaseDefinition,
    save: CaseSaveEntity?,
    compactBanner: Boolean,
    onStartNew: () -> Unit,
    onResume: () -> Unit,
    onReset: () -> Unit
) {
    val startDrawable = SceneAssetRegistry.resolveSceneDrawable(
        caseDef.locations.first().sceneAssetId
    )
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NoirSlate.copy(alpha = 0.94f)),
        border = BorderStroke(
            width = 1.dp,
            color = if (save?.isSolved == true) EmeraldVerified.copy(alpha = 0.7f) else BrassAmber.copy(alpha = 0.45f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("case_card_${caseDef.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compactBanner) 108.dp else 148.dp)
            ) {
                Image(
                    painter = painterResource(id = startDrawable),
                    contentDescription = caseDef.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, NoirSlate)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = NoirObsidian.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = caseDef.caseNumber,
                            style = MaterialTheme.typography.labelMedium,
                            color = BrassAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    if (save?.isSolved == true) {
                        Surface(
                            color = EmeraldVerified.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, EmeraldVerified)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldVerified,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "SOLVED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldVerified
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = caseDef.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ParchmentIvory
                )
                Text(
                    text = caseDef.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassAmber
                )
                Text(
                    text = caseDef.synopsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = FogSilver,
                    maxLines = if (compactBanner) 2 else 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.Schedule, null, tint = MoonlightBlue, modifier = Modifier.size(15.dp))
                        Text(caseDef.incidentTime, style = MaterialTheme.typography.bodySmall, color = FogSilver)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.LocationOn, null, tint = MoonlightBlue, modifier = Modifier.size(15.dp))
                        Text("${caseDef.locations.size} Locations · ${caseDef.evidenceCatalog.size} Clues", style = MaterialTheme.typography.bodySmall, color = FogSilver)
                    }
                }

                if (save != null) {
                    Surface(
                        color = NoirElevated.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NoirOutline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Saved at ${save.currentLocationName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ParchmentIvory
                                )
                                Text(
                                    text = "${save.evidenceCount}/${caseDef.evidenceCatalog.size} Clues · ${save.percentComplete}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrassAmber
                                )
                            }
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
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("resume_case_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Resume", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onReset,
                            border = BorderStroke(1.dp, NoirOutline),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FogSilver),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_case_button")
                        ) {
                            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset")
                        }
                    }
                } else {
                    Button(
                        onClick = onStartNew,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassAmber,
                            contentColor = NoirObsidian
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_case_button")
                    ) {
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Begin Investigation", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
