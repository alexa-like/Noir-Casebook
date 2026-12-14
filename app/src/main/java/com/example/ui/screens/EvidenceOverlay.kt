package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Science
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.EvidenceCategory
import com.example.core.model.EvidenceDefinition
import com.example.ui.canvas.ForensicInspectCanvas
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.FogSilver
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirCharcoal
import com.example.ui.theme.NoirElevated
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.UltravioletCyan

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
        color = NoirObsidian.copy(alpha = 0.97f),
        modifier = Modifier
            .fillMaxSize()
            .testTag("evidence_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header + Category Chips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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
                            text = "Evidence Locker",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ParchmentIvory
                        )
                        Text(
                            text = "${collectedIds.size} of ${allEvidence.size} Exhibits Logged",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrassAmber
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
                            label = { Text("All (${collectedEvidence.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrassAmber.copy(alpha = 0.22f),
                                selectedLabelColor = BrassAmber
                            )
                        )
                    }
                    items(EvidenceCategory.entries) { cat ->
                        val count = collectedEvidence.count { it.category == cat }
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text("${cat.displayLabel()} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrassAmber.copy(alpha = 0.22f),
                                selectedLabelColor = BrassAmber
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
                            tint = FogSilver.copy(alpha = 0.5f),
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = "No Exhibits Collected Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = ParchmentIvory
                        )
                        Text(
                            text = "Tap highlighted objects in Apartment 4B to examine clues and collect forensic evidence.",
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
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Left Pane: Multi-column Evidence Grid
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 170.dp),
                                contentPadding = PaddingValues(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(0.48f)
                                    .fillMaxHeight()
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

                            // Right Pane: Detailed Forensic Inspector
                            Box(
                                modifier = Modifier
                                    .weight(0.52f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                                    .padding(bottom = 16.dp)
                            ) {
                                if (activeEvidence != null) {
                                    EvidenceDetailInspector(
                                        evidence = activeEvidence,
                                        uvModeActive = uvModeActive,
                                        uvDiscovered = activeEvidence.id in uvInspectedIds,
                                        onToggleUv = onToggleUvMode,
                                        onUvSwept = { onUvSwept(activeEvidence.id) }
                                    )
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
        color = if (isSelected) NoirElevated else NoirSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) BrassAmber else NoirOutline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("evidence_item_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = NoirCharcoal,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NoirOutline),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.category.icon(),
                            contentDescription = null,
                            tint = if (isSelected) BrassAmber else MoonlightBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.code,
                        style = MaterialTheme.typography.labelMedium,
                        color = BrassAmber
                    )
                    Text(
                        text = item.category.displayLabel().uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = FogSilver,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                color = ParchmentIvory,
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
            if (hasUvFinding && item.uvSecretText != null) {
                Text(
                    text = "UV VERIFIED",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltravioletCyan
                )
            }
        }
    }
}

@Composable
private fun EvidenceDetailInspector(
    evidence: EvidenceDefinition,
    uvModeActive: Boolean,
    uvDiscovered: Boolean,
    onToggleUv: () -> Unit,
    onUvSwept: () -> Unit
) {
    Surface(
        color = NoirSlate,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("evidence_inspector_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${evidence.code} · ${evidence.foundAtLocationName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrassAmber
                    )
                    Text(
                        text = evidence.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ParchmentIvory
                    )
                }

                if (evidence.uvSecretText != null) {
                    Button(
                        onClick = onToggleUv,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (uvModeActive) UltravioletCyan else NoirElevated,
                            contentColor = if (uvModeActive) NoirObsidian else UltravioletCyan
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("evidence_uv_toggle")
                    ) {
                        Icon(Icons.Default.Flare, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (uvModeActive) "UV On" else "UV Lamp", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            ForensicInspectCanvas(
                visualType = evidence.visualType,
                uvModeEnabled = uvModeActive,
                onUvSwept = onUvSwept,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
            )

            Text(
                text = evidence.forensicDetails,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentIvory.copy(alpha = 0.92f)
            )

            AnimatedVisibility(visible = evidence.uvSecretText != null && (uvModeActive || uvDiscovered)) {
                Surface(
                    color = UltravioletCyan.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, UltravioletCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (uvDiscovered) "UV FORENSIC ANALYSIS LOGGED" else "ULTRAVIOLET TRACE DETECTED",
                            style = MaterialTheme.typography.labelSmall,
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
    EvidenceCategory.PHYSICAL -> "Physical"
    EvidenceCategory.DOCUMENT -> "Documents"
    EvidenceCategory.FORENSIC -> "Forensics"
    EvidenceCategory.KEY_ITEM -> "Key Items"
}

private fun EvidenceCategory.icon() = when (this) {
    EvidenceCategory.PHYSICAL -> Icons.Outlined.Inventory2
    EvidenceCategory.DOCUMENT -> Icons.Outlined.Description
    EvidenceCategory.FORENSIC -> Icons.Outlined.Science
    EvidenceCategory.KEY_ITEM -> Icons.Outlined.Key
}
