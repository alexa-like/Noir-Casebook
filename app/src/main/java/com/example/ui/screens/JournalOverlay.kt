package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.model.CaseDefinition
import com.example.core.model.DeductionOption
import com.example.core.model.GameProgressState
import com.example.core.model.JournalEntryDefinition
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.FogSilver
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirCharcoal
import com.example.ui.theme.NoirElevated
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.NoirSlate
import com.example.ui.theme.ParchmentIvory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalOverlay(
    caseDef: CaseDefinition,
    progress: GameProgressState,
    deductionError: String?,
    onSubmitDeduction: (culpritId: String, motiveId: String, keyEvidenceId: String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = true) { onDismiss() }

    var selectedTab by remember { mutableIntStateOf(0) }
    var chosenCulprit by remember { mutableStateOf(caseDef.deductionPuzzle.culpritOptions.first().id) }
    var chosenMotive by remember { mutableStateOf(caseDef.deductionPuzzle.motiveOptions.first().id) }
    var chosenEvidence by remember { mutableStateOf(caseDef.deductionPuzzle.keyEvidenceOptions.first().id) }

    val unlockedEntries = remember(caseDef, progress.unlockedJournalEntryIds) {
        progress.unlockedJournalEntryIds.mapNotNull { id ->
            caseDef.journalEntries.firstOrNull { it.id == id }
        }.reversed()
    }

    Surface(
        color = NoirObsidian.copy(alpha = 0.97f),
        modifier = Modifier
            .fillMaxSize()
            .testTag("journal_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header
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
                            .testTag("journal_close_button")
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
                            text = "Case Journal & Deduction Board",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ParchmentIvory
                        )
                        Text(
                            text = "${unlockedEntries.size} Leads Recorded · ${progress.collectedEvidenceIds.size}/${caseDef.evidenceCatalog.size} Clues",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrassAmber
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close Journal", tint = FogSilver)
                }
            }

            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = NoirCharcoal,
                contentColor = BrassAmber
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Case Notes (${unlockedEntries.size})") },
                    icon = { Icon(Icons.Outlined.AutoStories, null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("journal_tab_notes")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(if (progress.isCaseSolved) "Case Closed" else "Deduction Board") },
                    icon = { Icon(Icons.Outlined.Psychology, null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("journal_tab_deduction")
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                val isLandscapeSplit = maxWidth >= 600.dp

                if (selectedTab == 0) {
                    if (isLandscapeSplit) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Left: Victim & Case Summary
                            Column(
                                modifier = Modifier
                                    .weight(0.34f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                VictimDossierCard(caseDef = caseDef, progress = progress)
                            }

                            // Right: 2-Column Grid of Case Notes
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 220.dp),
                                contentPadding = PaddingValues(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .weight(0.66f)
                                    .fillMaxHeight()
                            ) {
                                items(unlockedEntries, key = { it.id }) { entry ->
                                    JournalEntryCard(entry = entry)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item { VictimDossierCard(caseDef = caseDef, progress = progress) }
                            items(unlockedEntries, key = { it.id }) { entry ->
                                JournalEntryCard(entry = entry)
                            }
                        }
                    }
                } else {
                    if (progress.isCaseSolved) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            contentAlignment = Alignment.Center
                        ) {
                            CaseSolvedBanner(caseDef = caseDef)
                        }
                    } else if (isLandscapeSplit) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = caseDef.deductionPuzzle.prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FogSilver,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "Evidence: ${progress.collectedEvidenceIds.size}/${caseDef.deductionPuzzle.minEvidenceRequired} min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (progress.collectedEvidenceIds.size >= caseDef.deductionPuzzle.minEvidenceRequired) {
                                        EmeraldVerified
                                    } else {
                                        BrassAmber
                                    }
                                )
                            }

                            // 3-Column Landscape Deduction Matrix
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    DeductionGroup(
                                        title = "1. CULPRIT",
                                        options = caseDef.deductionPuzzle.culpritOptions,
                                        selectedId = chosenCulprit,
                                        onSelect = { chosenCulprit = it }
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    DeductionGroup(
                                        title = "2. MOTIVE",
                                        options = caseDef.deductionPuzzle.motiveOptions,
                                        selectedId = chosenMotive,
                                        onSelect = { chosenMotive = it }
                                    )
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    DeductionGroup(
                                        title = "3. DECISIVE PROOF",
                                        options = caseDef.deductionPuzzle.keyEvidenceOptions,
                                        selectedId = chosenEvidence,
                                        onSelect = { chosenEvidence = it }
                                    )
                                }
                            }

                            if (deductionError != null) {
                                Surface(
                                    color = CrimsonClue.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CrimsonClue),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = deductionError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ParchmentIvory,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = { onSubmitDeduction(chosenCulprit, chosenMotive, chosenEvidence) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrassAmber,
                                    contentColor = NoirObsidian
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("submit_deduction_button")
                            ) {
                                Icon(Icons.Default.Gavel, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("File Arrest Warrant", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item {
                                Text(
                                    text = caseDef.deductionPuzzle.prompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FogSilver
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Evidence readiness: ${progress.collectedEvidenceIds.size}/${caseDef.deductionPuzzle.minEvidenceRequired} minimum exhibits",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (progress.collectedEvidenceIds.size >= caseDef.deductionPuzzle.minEvidenceRequired) {
                                        EmeraldVerified
                                    } else {
                                        BrassAmber
                                    }
                                )
                            }
                            item {
                                DeductionGroup(
                                    title = "1. IDENTIFY THE CULPRIT",
                                    options = caseDef.deductionPuzzle.culpritOptions,
                                    selectedId = chosenCulprit,
                                    onSelect = { chosenCulprit = it }
                                )
                            }
                            item {
                                DeductionGroup(
                                    title = "2. ESTABLISH PRIMARY MOTIVE",
                                    options = caseDef.deductionPuzzle.motiveOptions,
                                    selectedId = chosenMotive,
                                    onSelect = { chosenMotive = it }
                                )
                            }
                            item {
                                DeductionGroup(
                                    title = "3. DECISIVE PHYSICAL PROOF",
                                    options = caseDef.deductionPuzzle.keyEvidenceOptions,
                                    selectedId = chosenEvidence,
                                    onSelect = { chosenEvidence = it }
                                )
                            }
                            if (deductionError != null) {
                                item {
                                    Surface(
                                        color = CrimsonClue.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CrimsonClue),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = deductionError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ParchmentIvory,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                            item {
                                Button(
                                    onClick = { onSubmitDeduction(chosenCulprit, chosenMotive, chosenEvidence) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrassAmber,
                                        contentColor = NoirObsidian
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("submit_deduction_button")
                                ) {
                                    Icon(Icons.Default.Gavel, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("File Arrest Warrant", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VictimDossierCard(
    caseDef: CaseDefinition,
    progress: GameProgressState
) {
    Surface(
        color = NoirSlate,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NoirOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("VICTIM DOSSIER", style = MaterialTheme.typography.labelSmall, color = BrassAmber)
            Text(caseDef.victimName, style = MaterialTheme.typography.titleMedium, color = ParchmentIvory)
            Text(caseDef.victimBio, style = MaterialTheme.typography.bodySmall, color = FogSilver)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Incident: ${caseDef.incidentTime} · ${progress.inspectedHotspotIds.size} hotspots examined",
                style = MaterialTheme.typography.labelSmall,
                color = MoonlightBlue
            )
        }
    }
}

@Composable
private fun JournalEntryCard(entry: JournalEntryDefinition) {
    Surface(
        color = NoirCharcoal,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, NoirOutline.copy(alpha = 0.8f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = BrassAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(5.dp)
                ) {
                    Text(
                        text = entry.categoryTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassAmber,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = entry.timestampLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MoonlightBlue
                )
            }
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                color = ParchmentIvory
            )
            Text(
                text = entry.body,
                style = MaterialTheme.typography.bodySmall,
                color = FogSilver
            )
        }
    }
}

@Composable
private fun CaseSolvedBanner(caseDef: CaseDefinition) {
    Surface(
        color = EmeraldVerified.copy(alpha = 0.14f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, EmeraldVerified),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = EmeraldVerified)
                Text(
                    text = "CASE #01 SOLVED",
                    style = MaterialTheme.typography.headlineMedium,
                    color = EmeraldVerified
                )
            }
            Text(
                text = caseDef.deductionPuzzle.closingNarrative,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentIvory
            )
        }
    }
}

@Composable
private fun DeductionGroup(
    title: String,
    options: List<DeductionOption>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = BrassAmber
        )
        options.forEach { option ->
            val selected = option.id == selectedId
            Surface(
                color = if (selected) NoirElevated else NoirSlate,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) BrassAmber else NoirOutline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(option.id) }
                    .testTag("deduction_opt_${option.id}")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (selected) BrassAmber else ParchmentIvory
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = option.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = FogSilver
                    )
                }
            }
        }
    }
}
