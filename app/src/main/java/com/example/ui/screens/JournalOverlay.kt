package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.PersonSearch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.CaseDefinition
import com.example.core.model.DeductionOption
import com.example.core.model.GameProgressState
import com.example.core.model.JournalEntryDefinition
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.canvas.ArtifactThumbnailCanvas
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.CorkBoard
import com.example.ui.theme.CorkBoardLight
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.FogSilver
import com.example.ui.theme.LeatherCover
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.ParchmentPaper
import com.example.ui.theme.ParchmentPaperAged
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.WalnutDark
import com.example.ui.theme.WaxCrimson
import com.example.ui.theme.YarnRed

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
        color = NoirObsidian.copy(alpha = 0.96f),
        modifier = Modifier
            .fillMaxSize()
            .testTag("journal_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header + Leather Ribbon Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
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
                            text = "Journal",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ParchmentIvory
                        )
                    }
                }

                Box(modifier = Modifier.width(300.dp)) {
                    PrimaryTabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = WalnutDark,
                        contentColor = BrassBright,
                        modifier = Modifier.clip(RoundedCornerShape(12.dp))
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Notes") },
                            icon = { Icon(Icons.Outlined.AutoStories, null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("journal_tab_notes")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text(if (progress.isCaseSolved) "Case Solved" else "Solve Case") },
                            icon = { Icon(Icons.Outlined.Psychology, null, modifier = Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("journal_tab_deduction")
                        )
                    }
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close Journal", tint = FogSilver)
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                val isLandscapeSplit = maxWidth >= 600.dp
                val compactHeight = maxHeight < 410.dp

                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(200)).togetherWith(fadeOut(tween(150)))
                    },
                    label = "journal_tab_switch"
                ) { tab ->
                    if (tab == 0) {
                        PhysicalNotebookView(
                            caseDef = caseDef,
                            progress = progress,
                            unlockedEntries = unlockedEntries,
                            isLandscapeSplit = isLandscapeSplit
                        )
                    } else {
                        if (progress.isCaseSolved) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CaseSolvedBanner(caseDef = caseDef)
                            }
                        } else {
                            InteractiveDeductionBoard(
                                caseDef = caseDef,
                                progress = progress,
                                chosenCulprit = chosenCulprit,
                                chosenMotive = chosenMotive,
                                chosenEvidence = chosenEvidence,
                                deductionError = deductionError,
                                isLandscapeSplit = isLandscapeSplit,
                                compactHeight = compactHeight,
                                onSelectCulprit = { chosenCulprit = it },
                                onSelectMotive = { chosenMotive = it },
                                onSelectEvidence = { chosenEvidence = it },
                                onSubmitDeduction = { onSubmitDeduction(chosenCulprit, chosenMotive, chosenEvidence) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhysicalNotebookView(
    caseDef: CaseDefinition,
    progress: GameProgressState,
    unlockedEntries: List<JournalEntryDefinition>,
    isLandscapeSplit: Boolean
) {
    // Leather-bound open notebook resting on dark walnut desk
    Surface(
        color = LeatherCover,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, BrassMuted.copy(alpha = 0.7f)),
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 8.dp)
    ) {
        if (isLandscapeSplit) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                // Left Page: Case Dossier & Victim Profile
                RuledParchmentPage(
                    isLeftPage = true,
                    modifier = Modifier
                        .weight(0.40f)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = caseDef.caseNumber,
                                style = MaterialTheme.typography.labelMedium,
                                color = WaxCrimson
                            )
                            Text(
                                text = caseDef.incidentTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = SepiaMuted
                            )
                        }

                        Text(
                            text = caseDef.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SepiaInk
                        )

                        // Framed sepia crime-scene snapshot pinned into the notebook
                        val sepiaFilter = remember {
                            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.28f) })
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer(rotationZ = -1.1f)
                        ) {
                            Surface(
                                color = ParchmentIvory,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SepiaMuted.copy(alpha = 0.4f)),
                                shadowElevation = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(6.dp)) {
                                    Image(
                                        painter = painterResource(
                                            id = SceneAssetRegistry.resolveSceneDrawable(
                                                caseDef.locations.first().sceneAssetId
                                            )
                                        ),
                                        contentDescription = "Apartment 4B crime scene snapshot",
                                        contentScale = ContentScale.Crop,
                                        colorFilter = sepiaFilter,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(5.dp))
                                    )
                                    Surface(
                                        color = WaxCrimson.copy(alpha = 0.9f),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                    ) {
                                        Text(
                                            text = "Apartment 4B",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ParchmentIvory,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = "About the Case",
                            style = MaterialTheme.typography.labelSmall,
                            color = SepiaMuted
                        )
                        Text(
                            text = "${caseDef.victimName} — ${caseDef.victimBio}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SepiaInk
                        )
                    }
                }

                // Stitched leather central spine
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF18110C),
                                    LeatherCover,
                                    Color(0xFF140E0A)
                                )
                            )
                        )
                )

                // Right Page: Chronological Field Notes
                RuledParchmentPage(
                    isLeftPage = false,
                    modifier = Modifier
                        .weight(0.60f)
                        .fillMaxHeight()
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            Text(
                                text = "Notes",
                                style = MaterialTheme.typography.labelMedium,
                                color = WaxCrimson
                            )
                        }
                        items(unlockedEntries, key = { it.id }) { entry ->
                            JournalEntryCard(entry = entry)
                        }
                    }
                }
            }
        } else {
            RuledParchmentPage(
                isLeftPage = false,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Text(caseDef.title, style = MaterialTheme.typography.headlineMedium, color = SepiaInk)
                        Text("${caseDef.victimName} · ${caseDef.incidentTime}", style = MaterialTheme.typography.bodySmall, color = SepiaMuted)
                    }
                    items(unlockedEntries, key = { it.id }) { entry ->
                        JournalEntryCard(entry = entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun RuledParchmentPage(
    isLeftPage: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val cornerShape = if (isLeftPage) {
        RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = 4.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 12.dp, bottomEnd = 12.dp)
    }

    Box(
        modifier = modifier
            .clip(cornerShape)
            .background(ParchmentPaper)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 28.dp.toPx()
            var y = step * 1.4f
            while (y < size.height) {
                drawLine(
                    color = SepiaMuted.copy(alpha = 0.14f),
                    start = Offset(16.dp.toPx(), y),
                    end = Offset(size.width - 16.dp.toPx(), y),
                    strokeWidth = 1f
                )
                y += step
            }
            // Subtle vertical red notebook margin line
            val marginX = if (isLeftPage) size.width - 28.dp.toPx() else 28.dp.toPx()
            drawLine(
                color = WaxCrimson.copy(alpha = 0.18f),
                start = Offset(marginX, 12.dp.toPx()),
                end = Offset(marginX, size.height - 12.dp.toPx()),
                strokeWidth = 1.4f
            )
            // Page spine shadow
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = if (isLeftPage) {
                        listOf(Color.Transparent, Color(0x28000000))
                    } else {
                        listOf(Color(0x28000000), Color.Transparent)
                    },
                    startX = if (isLeftPage) size.width - 22.dp.toPx() else 0f,
                    endX = if (isLeftPage) size.width else 22.dp.toPx()
                )
            )
        }
        content()
    }
}

@Composable
private fun JournalEntryCard(entry: JournalEntryDefinition) {
    Surface(
        color = ParchmentPaperAged.copy(alpha = 0.85f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SepiaMuted.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = WaxCrimson.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = entry.categoryTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = WaxCrimson,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = entry.timestampLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = SepiaMuted
                )
            }
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                color = SepiaInk
            )
            Text(
                text = entry.body,
                style = MaterialTheme.typography.bodySmall,
                color = SepiaInk.copy(alpha = 0.86f)
            )
        }
    }
}

@Composable
private fun InteractiveDeductionBoard(
    caseDef: CaseDefinition,
    progress: GameProgressState,
    chosenCulprit: String,
    chosenMotive: String,
    chosenEvidence: String,
    deductionError: String?,
    isLandscapeSplit: Boolean,
    compactHeight: Boolean,
    onSelectCulprit: (String) -> Unit,
    onSelectMotive: (String) -> Unit,
    onSelectEvidence: (String) -> Unit,
    onSubmitDeduction: () -> Unit
) {
    // Track coordinates of the 3 selected pin cards relative to the pinboard container to draw red yarn threads
    var boardOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var pinOffsetsInRoot by remember { mutableStateOf<Map<String, Offset>>(emptyMap()) }

    Surface(
        color = CorkBoard,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, LeatherCover),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    boardOriginInRoot = coords.boundsInRoot().topLeft
                }
        ) {
            // Corkboard texture + live red-yarn connections
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(CorkBoardLight, CorkBoard),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = maxOf(size.width, size.height) * 0.72f
                    )
                )

                val p1 = pinOffsetsInRoot[chosenCulprit]?.minus(boardOriginInRoot)
                val p2 = pinOffsetsInRoot[chosenMotive]?.minus(boardOriginInRoot)
                val p3 = pinOffsetsInRoot[chosenEvidence]?.minus(boardOriginInRoot)
                if (p1 != null && p2 != null) {
                    drawYarnThread(p1, p2, YarnRed)
                }
                if (p2 != null && p3 != null) {
                    drawYarnThread(p2, p3, YarnRed)
                }
            }

            if (isLandscapeSplit) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (compactHeight) 10.dp else 14.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compactHeight) 7.dp else 10.dp)
                ) {
                    // Top Pinboard Prompt
                    Text(
                        text = caseDef.deductionPuzzle.prompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentIvory,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 3 Pinned Theory Columns (fit in viewport without page-level scrolling)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DeductionPinColumn(
                            title = "Who did it?",
                            options = caseDef.deductionPuzzle.culpritOptions,
                            selectedId = chosenCulprit,
                            caseDef = caseDef,
                            progress = progress,
                            compactHeight = compactHeight,
                            onSelect = onSelectCulprit,
                            onPinPositioned = { id, offset -> pinOffsetsInRoot = pinOffsetsInRoot + (id to offset) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        DeductionPinColumn(
                            title = "Why?",
                            options = caseDef.deductionPuzzle.motiveOptions,
                            selectedId = chosenMotive,
                            caseDef = caseDef,
                            progress = progress,
                            compactHeight = compactHeight,
                            onSelect = onSelectMotive,
                            onPinPositioned = { id, offset -> pinOffsetsInRoot = pinOffsetsInRoot + (id to offset) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        DeductionPinColumn(
                            title = "Key clue",
                            options = caseDef.deductionPuzzle.keyEvidenceOptions,
                            selectedId = chosenEvidence,
                            caseDef = caseDef,
                            progress = progress,
                            compactHeight = compactHeight,
                            onSelect = onSelectEvidence,
                            onPinPositioned = { id, offset -> pinOffsetsInRoot = pinOffsetsInRoot + (id to offset) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    // Bottom Action Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (deductionError != null) {
                            Surface(
                                color = CrimsonClue.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, CrimsonClue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = deductionError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentIvory,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "Pick the killer, the reason, and the proof.",
                                style = MaterialTheme.typography.bodySmall,
                                color = FogSilver,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = onSubmitDeduction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassAmber,
                                contentColor = NoirObsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("submit_deduction_button")
                        ) {
                            Icon(Icons.Default.Gavel, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Accuse Suspect", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Text(caseDef.deductionPuzzle.prompt, style = MaterialTheme.typography.bodySmall, color = ParchmentIvory)
                    }
                    item {
                        DeductionPinColumn(
                            title = "Who did it?",
                            options = caseDef.deductionPuzzle.culpritOptions,
                            selectedId = chosenCulprit,
                            caseDef = caseDef,
                            progress = progress,
                            compactHeight = compactHeight,
                            onSelect = onSelectCulprit,
                            onPinPositioned = { id, offset -> pinOffsetsInRoot = pinOffsetsInRoot + (id to offset) }
                        )
                    }
                    item {
                        DeductionPinColumn(
                            title = "Why?",
                            options = caseDef.deductionPuzzle.motiveOptions,
                            selectedId = chosenMotive,
                            caseDef = caseDef,
                            progress = progress,
                            compactHeight = compactHeight,
                            onSelect = onSelectMotive,
                            onPinPositioned = { id, offset -> pinOffsetsInRoot = pinOffsetsInRoot + (id to offset) }
                        )
                    }
                    item {
                        DeductionPinColumn(
                            title = "Key clue",
                            options = caseDef.deductionPuzzle.keyEvidenceOptions,
                            selectedId = chosenEvidence,
                            caseDef = caseDef,
                            progress = progress,
                            compactHeight = compactHeight,
                            onSelect = onSelectEvidence,
                            onPinPositioned = { id, offset -> pinOffsetsInRoot = pinOffsetsInRoot + (id to offset) }
                        )
                    }
                    if (deductionError != null) {
                        item {
                            Text(deductionError, style = MaterialTheme.typography.bodySmall, color = CrimsonClue)
                        }
                    }
                    item {
                        Button(
                            onClick = onSubmitDeduction,
                            colors = ButtonDefaults.buttonColors(containerColor = BrassAmber, contentColor = NoirObsidian),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("submit_deduction_button")
                        ) {
                            Icon(Icons.Default.Gavel, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Accuse Suspect", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawYarnThread(
    start: Offset,
    end: Offset,
    color: Color
) {
    val mid = Offset((start.x + end.x) / 2f, maxOf(start.y, end.y) + 28f)
    val path = Path().apply {
        moveTo(start.x, start.y)
        quadraticTo(mid.x, mid.y, end.x, end.y)
    }
    drawPath(
        path = path,
        color = Color(0x55000000),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )
    drawPath(
        path = path,
        color = color.copy(alpha = 0.88f),
        style = Stroke(width = 2.6f, cap = StrokeCap.Round)
    )
}

@Composable
private fun DeductionPinColumn(
    title: String,
    options: List<DeductionOption>,
    selectedId: String,
    caseDef: CaseDefinition,
    progress: GameProgressState,
    compactHeight: Boolean,
    onSelect: (String) -> Unit,
    onPinPositioned: (String, Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (compactHeight) 5.dp else 7.dp)
    ) {
        Surface(
            color = WalnutDark.copy(alpha = 0.88f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.5f))
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = BrassBright,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 8.dp)
        ) {
            options.forEach { option ->
                val selected = option.id == selectedId
                val matchedSuspect = remember(option.id, caseDef.suspects) {
                    caseDef.suspects.firstOrNull { it.id == option.id }
                }
                val matchedEvidence = remember(option.id, caseDef.evidenceCatalog) {
                    caseDef.evidenceCatalog.firstOrNull { it.id == option.id }
                }

                Surface(
                    color = if (selected) ParchmentPaper else ParchmentPaperAged.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) YarnRed else SepiaMuted.copy(alpha = 0.45f)
                    ),
                    shadowElevation = if (selected) 8.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(option.id) }
                        .onGloballyPositioned { coords ->
                            val rect = coords.boundsInRoot()
                            onPinPositioned(option.id, Offset(rect.left + 22f, rect.top + 18f))
                        }
                        .testTag("deduction_opt_${option.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = if (compactHeight) 6.dp else 9.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Brass or crimson pushpin
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (selected) YarnRed else BrassMuted)
                        )

                        // Illustrated thumbnail for suspect portrait, artifact specimen, or fallback badge
                        when {
                            matchedSuspect != null -> {
                                Image(
                                    painter = painterResource(
                                        id = SceneAssetRegistry.resolvePortraitDrawable(matchedSuspect.portraitAssetId)
                                    ),
                                    contentDescription = matchedSuspect.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(if (compactHeight) 28.dp else 34.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                )
                            }
                            matchedEvidence != null -> {
                                ArtifactThumbnailCanvas(
                                    visualType = matchedEvidence.visualType,
                                    uvVerified = matchedEvidence.id in progress.uvInspectedEvidenceIds,
                                    modifier = Modifier
                                        .size(if (compactHeight) 28.dp else 34.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                )
                            }
                            option.id.startsWith("unknown") -> {
                                Surface(
                                    color = WalnutDark.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(7.dp),
                                    modifier = Modifier.size(if (compactHeight) 28.dp else 34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.PersonSearch,
                                            contentDescription = null,
                                            tint = BrassMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = SepiaInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = option.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = SepiaMuted,
                                maxLines = if (compactHeight) 1 else 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CaseSolvedBanner(caseDef: CaseDefinition) {
    Surface(
        color = ParchmentPaper,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, EmeraldVerified),
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth(0.86f)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = WaxCrimson,
                    shape = CircleShape,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CheckCircle, null, tint = BrassBright)
                    }
                }
                Column {
                    Text(
                        text = "Case Solved",
                        style = MaterialTheme.typography.headlineMedium,
                        color = WaxCrimson
                    )
                    Text(
                        text = caseDef.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = SepiaMuted
                    )
                }
            }
            Text(
                text = caseDef.deductionPuzzle.closingNarrative,
                style = MaterialTheme.typography.bodyLarge,
                color = SepiaInk
            )
        }
    }
}
