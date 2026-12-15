package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.EvidenceCategory
import com.example.core.model.EvidenceDefinition
import com.example.ui.canvas.ArtifactThumbnailCanvas
import com.example.ui.canvas.ForensicInspectCanvas
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.FogSilver
import com.example.ui.theme.LeatherCover
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.UltravioletCyan
import com.example.ui.theme.WalnutDark

@Composable
fun EvidenceOverlay(
    allEvidence: List<EvidenceDefinition>,
    collectedIds: List<String>,
    uvInspectedIds: Set<String>,
    selectedEvidenceId: String?,
    uvModeActive: Boolean,
    onSelectEvidence: (String) -> Unit,
    onToggleUvMode: () -> Unit,
    onUvSwept: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = true) { onDismiss() }

    var selectedCategory by remember { mutableStateOf<EvidenceCategory?>(null) }

    val collectedEvidence = remember(allEvidence, collectedIds) {
        collectedIds.mapNotNull { id -> allEvidence.firstOrNull { it.id == id } }.reversed()
    }
    val filteredEvidence = remember(collectedEvidence, selectedCategory) {
        if (selectedCategory == null) collectedEvidence
        else collectedEvidence.filter { it.category == selectedCategory }
    }
    val activeEvidence = collectedEvidence.firstOrNull { it.id == selectedEvidenceId }
        ?: filteredEvidence.firstOrNull()

    Surface(
        color = NoirObsidian.copy(alpha = 0.96f),
        modifier = Modifier
            .fillMaxSize()
            .testTag("evidence_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header & Category Tray Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("evidence_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return to scene",
                            tint = ParchmentIvory
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Evidence",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ParchmentIvory
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(horizontal = 12.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LeatherCover,
                                selectedLabelColor = BrassBright
                            )
                        )
                    }
                    items(EvidenceCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text(cat.displayLabel()) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LeatherCover,
                                selectedLabelColor = BrassBright
                            )
                        )
                    }
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close Evidence", tint = FogSilver)
                }
            }

            if (collectedEvidence.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Inventory2,
                            contentDescription = null,
                            tint = BrassMuted,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "No Evidence Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = ParchmentIvory
                        )
                        Text(
                            text = "Tap objects in the room to look for clues.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = FogSilver
                        )
                    }
                }
            } else {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    val isLandscapeSplit = maxWidth >= 600.dp

                    if (isLandscapeSplit) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Left Tray: Velvet-lined Specimen Grid with Illustrated Thumbnails
                            Surface(
                                color = WalnutDark.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(0.48f)
                                    .fillMaxHeight()
                            ) {
                                if (filteredEvidence.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Nothing here yet",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ParchmentIvory
                                            )
                                            Button(
                                                onClick = { selectedCategory = null },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = BrassAmber,
                                                    contentColor = NoirObsidian
                                                ),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Show All")
                                            }
                                        }
                                    }
                                } else {
                                    LazyVerticalGrid(
                                        columns = GridCells.Adaptive(minSize = 156.dp),
                                        contentPadding = PaddingValues(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(filteredEvidence, key = { it.id }) { item ->
                                            EvidenceGridCard(
                                                item = item,
                                                isSelected = item.id == activeEvidence?.id,
                                                hasUvFinding = item.id in uvInspectedIds,
                                                onClick = { onSelectEvidence(item.id) }
                                            )
                                        }
                                    }
                                }
                            }

                            // Right Bench: Detailed Forensic Inspector with smooth crossfade
                            Box(
                                modifier = Modifier
                                    .weight(0.52f)
                                    .fillMaxHeight()
                            ) {
                                AnimatedContent(
                                    targetState = activeEvidence,
                                    transitionSpec = {
                                        fadeIn(tween(190)).togetherWith(fadeOut(tween(150)))
                                    },
                                    label = "evidence_bench_switch"
                                ) { targetEvidence ->
                                    if (targetEvidence != null) {
                                        EvidenceDetailInspector(
                                            evidence = targetEvidence,
                                            uvModeActive = uvModeActive,
                                            uvDiscovered = targetEvidence.id in uvInspectedIds,
                                            onToggleUv = onToggleUvMode,
                                            onUvSwept = { onUvSwept(targetEvidence.id) },
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            if (activeEvidence != null) {
                                item(key = "inspector_${activeEvidence.id}") {
                                    EvidenceDetailInspector(
                                        evidence = activeEvidence,
                                        uvModeActive = uvModeActive,
                                        uvDiscovered = activeEvidence.id in uvInspectedIds,
                                        onToggleUv = onToggleUvMode,
                                        onUvSwept = { onUvSwept(activeEvidence.id) }
                                    )
                                }
                            }
                            items(filteredEvidence, key = { it.id }) { item ->
                                EvidenceGridCard(
                                    item = item,
                                    isSelected = item.id == activeEvidence?.id,
                                    hasUvFinding = item.id in uvInspectedIds,
                                    onClick = { onSelectEvidence(item.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EvidenceGridCard(
    item: EvidenceDefinition,
    isSelected: Boolean,
    hasUvFinding: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) LeatherCover else NoirSlate.copy(alpha = 0.72f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) BrassBright else NoirOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("evidence_item_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(86.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NoirObsidian)
            ) {
                ArtifactThumbnailCanvas(
                    visualType = item.visualType,
                    uvVerified = hasUvFinding && item.uvSecretText != null,
                    modifier = Modifier.fillMaxSize()
                )
                if (item.isUsableItem) {
                    Surface(
                        color = LeatherCover.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "Usable Item",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassBright,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (hasUvFinding && item.uvSecretText != null) {
                    Surface(
                        color = UltravioletCyan.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(5.dp),
                        border = BorderStroke(1.dp, UltravioletCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = "UV",
                            style = MaterialTheme.typography.labelSmall,
                            color = UltravioletCyan,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) BrassBright else ParchmentIvory,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.summary,
                style = MaterialTheme.typography.bodySmall,
                color = FogSilver,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EvidenceDetailInspector(
    evidence: EvidenceDefinition,
    uvModeActive: Boolean,
    uvDiscovered: Boolean,
    onToggleUv: () -> Unit,
    onUvSwept: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = WalnutDark,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.55f)),
        modifier = modifier.testTag("evidence_inspector_card")
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Physical evidence tag header
            Surface(
                color = ParchmentPaper,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (evidence.isUsableItem) {
                                "Usable Item · ${evidence.foundAtLocationName}"
                            } else {
                                "Evidence · ${evidence.foundAtLocationName}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = SepiaMuted
                        )
                        Text(
                            text = evidence.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SepiaInk
                        )
                    }
                    if (evidence.uvSecretText != null) {
                        Button(
                            onClick = onToggleUv,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uvModeActive) UltravioletCyan else WalnutDark,
                                contentColor = if (uvModeActive) NoirObsidian else UltravioletCyan
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("evidence_uv_toggle")
                        ) {
                            Icon(Icons.Default.Flare, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (uvModeActive) "UV On" else "Use UV", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            ForensicInspectCanvas(
                visualType = evidence.visualType,
                uvModeEnabled = uvModeActive,
                onUvSwept = onUvSwept,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(195.dp)
            )

            evidence.usageHint?.let { hint ->
                Surface(
                    color = LeatherCover.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.65f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Use in room: $hint",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrassBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Text(
                text = evidence.forensicDetails,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentIvory.copy(alpha = 0.94f)
            )

            evidence.linkedSuspectId?.let { suspectId ->
                val linkedName = when (suspectId) {
                    "suspect_marcus" -> "Marcus Thorne"
                    "suspect_elena" -> "Elena Vance"
                    else -> "Suspect"
                }
                Surface(
                    color = LeatherCover.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "Links to: $linkedName",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            AnimatedVisibility(visible = evidence.uvSecretText != null && (uvModeActive || uvDiscovered)) {
                Surface(
                    color = UltravioletCyan.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, UltravioletCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "UV Clue",
                            style = MaterialTheme.typography.labelMedium,
                            color = UltravioletCyan
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = evidence.uvSecretText.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentIvory
                        )
                    }
                }
            }
        }
    }
}

private fun EvidenceCategory.displayLabel(): String = when (this) {
    EvidenceCategory.PHYSICAL -> "Objects"
    EvidenceCategory.DOCUMENT -> "Papers"
    EvidenceCategory.FORENSIC -> "Clues"
    EvidenceCategory.KEY_ITEM -> "Usable Items"
}
