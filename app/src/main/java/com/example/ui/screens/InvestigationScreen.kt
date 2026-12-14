package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.DialogueChoice
import com.example.core.model.EvidenceDefinition
import com.example.core.model.HotspotDefinition
import com.example.ui.ActiveOverlay
import com.example.ui.InvestigationUiState
import com.example.ui.LockedHotspotUi
import com.example.ui.canvas.ForensicInspectCanvas
import com.example.ui.canvas.InteractiveSceneCanvas
import com.example.ui.canvas.SceneHotspotUiState
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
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
import com.example.ui.theme.UltravioletCyan
import java.util.Locale

@Composable
fun InvestigationScreen(
    uiState: InvestigationUiState,
    hotspots: List<SceneHotspotUiState>,
    onBackToTitle: () -> Unit,
    onHotspotTapped: (HotspotDefinition) -> Unit,
    onSubmitSafeCode: (String) -> Unit,
    onToggleUvMode: () -> Unit,
    onUvSweptHotspot: (String) -> Unit,
    onUvSweptEvidence: (String) -> Unit,
    onToggleClueMarkers: () -> Unit,
    onRequestZoom: (Float) -> Unit,
    onResetCamera: () -> Unit,
    onZoomChanged: (Float) -> Unit,
    onOpenOverlay: (ActiveOverlay) -> Unit,
    onCloseOverlay: () -> Unit,
    onNavigateLocation: (String) -> Unit,
    onSelectEvidence: (String) -> Unit,
    onSelectSuspect: (String) -> Unit,
    onResetDialogue: () -> Unit,
    onChooseDialogue: (DialogueChoice) -> Unit,
    isChoiceAvailable: (DialogueChoice) -> Boolean,
    onToggleEvidencePicker: () -> Unit,
    onPresentEvidence: (String) -> Unit,
    onSubmitDeduction: (String, String, String) -> Unit,
    onSaveNow: () -> Unit
) {
    val progress = uiState.progress ?: return
    val caseDef = uiState.activeCase
    val currentLocation = caseDef.locations.firstOrNull { it.id == progress.currentLocationId }
        ?: caseDef.locations.first()

    BackHandler(enabled = uiState.activeOverlay == ActiveOverlay.NONE) {
        onSaveNow()
        onBackToTitle()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian)
            .testTag("investigation_screen")
    ) {
        // 1. Full-bleed Interactive 2D Environment Canvas
        InteractiveSceneCanvas(
            sceneAssetId = currentLocation.sceneAssetId,
            ambientMood = currentLocation.ambientMood,
            hotspots = hotspots,
            selectedHotspotId = uiState.selectedHotspot?.id,
            showClueMarkers = uiState.showClueMarkers,
            zoomRequestCounter = uiState.zoomRequestCounter,
            zoomDirection = uiState.zoomDirection,
            resetCameraCounter = uiState.resetCameraCounter,
            onHotspotTapped = onHotspotTapped,
            onZoomChanged = onZoomChanged,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Landscape Safe-Inset HUD Overlay (respects display cutouts, status bar, and nav bar)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            // Top-Left: Back/Save + Location Switcher Pill
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Surface(
                    color = NoirCharcoal.copy(alpha = 0.90f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, NoirOutline)
                ) {
                    IconButton(
                        onClick = {
                            onSaveNow()
                            onBackToTitle()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hud_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Save and return to Casebook",
                            tint = ParchmentIvory,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    color = NoirCharcoal.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .clickable { onOpenOverlay(ActiveOverlay.LOCATIONS) }
                        .testTag("hud_location_chip")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = currentLocation.shortLabel,
                            style = MaterialTheme.typography.titleSmall,
                            color = ParchmentIvory,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${uiState.completion.evidenceCollected}/${uiState.completion.evidenceTotal} Clues · ${uiState.completion.percentComplete}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassAmber
                        )
                    }
                }
            }

            // Bottom-Left: Landscape Camera Zoom & Clue Lens Toolbar
            Surface(
                color = NoirCharcoal.copy(alpha = 0.90f),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, NoirOutline),
                modifier = Modifier.align(Alignment.BottomStart)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    IconButton(
                        onClick = onToggleClueMarkers,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hud_toggle_pins")
                    ) {
                        Icon(
                            imageVector = if (uiState.showClueMarkers) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = "Toggle clue pins",
                            tint = if (uiState.showClueMarkers) BrassAmber else FogSilver,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    IconButton(
                        onClick = { onRequestZoom(-0.4f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("camera_zoom_out")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = ParchmentIvory, modifier = Modifier.size(18.dp))
                    }

                    Text(
                        text = "${String.format(Locale.US, "%.1f", uiState.currentZoom)}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrassAmber,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    IconButton(
                        onClick = { onRequestZoom(0.4f) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("camera_zoom_in")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = ParchmentIvory, modifier = Modifier.size(18.dp))
                    }

                    IconButton(
                        onClick = onResetCamera,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("camera_reset")
                    ) {
                        Icon(Icons.Default.CenterFocusStrong, contentDescription = "Reset view", tint = MoonlightBlue, modifier = Modifier.size(18.dp))
                    }

                    IconButton(
                        onClick = onSaveNow,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hud_save_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save progress", tint = MoonlightBlue, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Right-Edge: Vertical Detective Action Rail
            Surface(
                color = NoirCharcoal.copy(alpha = 0.92f),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, NoirOutline),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    RailTabButton(
                        icon = Icons.Outlined.Inventory2,
                        label = "Evidence",
                        badgeCount = progress.collectedEvidenceIds.size,
                        onClick = { onOpenOverlay(ActiveOverlay.EVIDENCE) },
                        testTag = "dock_evidence"
                    )
                    RailTabButton(
                        icon = Icons.Outlined.People,
                        label = "Suspects",
                        badgeCount = progress.unlockedSuspectIds.size,
                        onClick = { onOpenOverlay(ActiveOverlay.SUSPECTS) },
                        testTag = "dock_suspects"
                    )
                    RailTabButton(
                        icon = Icons.Outlined.AutoStories,
                        label = if (progress.isCaseSolved) "Solved" else "Journal",
                        badgeCount = progress.unlockedJournalEntryIds.size,
                        onClick = { onOpenOverlay(ActiveOverlay.JOURNAL) },
                        testTag = "dock_journal"
                    )
                    RailTabButton(
                        icon = Icons.Outlined.Map,
                        label = "Rooms",
                        badgeCount = progress.unlockedLocationIds.size,
                        onClick = { onOpenOverlay(ActiveOverlay.LOCATIONS) },
                        testTag = "dock_locations"
                    )
                }
            }

            // Discovery Toast Banner (Top Center)
            AnimatedVisibility(
                visible = uiState.discoveryBanner != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 4.dp, start = 80.dp, end = 80.dp)
            ) {
                uiState.discoveryBanner?.let { banner ->
                    Surface(
                        color = NoirElevated.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrassBright),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = BrassBright, modifier = Modifier.size(18.dp))
                            Column {
                                Text(banner.title, style = MaterialTheme.typography.labelMedium, color = BrassBright)
                                Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = ParchmentIvory)
                            }
                        }
                    }
                }
            }
        }

        // 3. Object Inspection Modal (Landscape-adaptive side-by-side)
        if (uiState.activeOverlay == ActiveOverlay.INSPECT_HOTSPOT && uiState.selectedHotspot != null) {
            HotspotInspectionModal(
                hotspot = uiState.selectedHotspot,
                grantedEvidence = uiState.selectedHotspot.grantsEvidenceIds.mapNotNull { id ->
                    caseDef.evidenceCatalog.firstOrNull { it.id == id }
                },
                unlockedLocationName = uiState.selectedHotspot.unlocksLocationId?.let { locId ->
                    caseDef.locations.firstOrNull { it.id == locId }?.name
                },
                uvModeActive = uiState.uvModeActive,
                uvExamined = uiState.selectedHotspot.id in progress.uvExaminedHotspotIds,
                onToggleUv = onToggleUvMode,
                onUvSwept = { onUvSweptHotspot(uiState.selectedHotspot.id) },
                onEnterUnlockedLocation = {
                    uiState.selectedHotspot.unlocksLocationId?.let(onNavigateLocation)
                },
                onInspectEvidence = { evId ->
                    onSelectEvidence(evId)
                    onOpenOverlay(ActiveOverlay.EVIDENCE)
                },
                onDismiss = onCloseOverlay
            )
        }

        // 4. Locked Object Modal
        if (uiState.activeOverlay == ActiveOverlay.LOCKED_HOTSPOT && uiState.lockedHotspotUi != null) {
            LockedHotspotModal(
                locked = uiState.lockedHotspotUi,
                onDismiss = onCloseOverlay
            )
        }

        // 5. Safe Keypad Modal (Landscape-adaptive split)
        if (uiState.activeOverlay == ActiveOverlay.SAFE_KEYPAD && uiState.selectedHotspot != null) {
            SafeKeypadModal(
                hotspot = uiState.selectedHotspot,
                errorText = uiState.safeCodeError,
                onSubmitCode = onSubmitSafeCode,
                onDismiss = onCloseOverlay
            )
        }

        // 6. Full Overlays (Evidence, Suspects, Journal, Locations)
        when (uiState.activeOverlay) {
            ActiveOverlay.EVIDENCE -> {
                EvidenceOverlay(
                    allEvidence = caseDef.evidenceCatalog,
                    collectedIds = progress.collectedEvidenceIds,
                    uvInspectedIds = progress.uvInspectedEvidenceIds,
                    selectedEvidenceId = uiState.selectedEvidenceId,
                    uvModeActive = uiState.uvModeActive,
                    onSelectEvidence = onSelectEvidence,
                    onToggleUvMode = onToggleUvMode,
                    onUvSwept = onUvSweptEvidence,
                    onDismiss = onCloseOverlay
                )
            }
            ActiveOverlay.SUSPECTS -> {
                SuspectsOverlay(
                    suspects = caseDef.suspects,
                    evidenceCatalog = caseDef.evidenceCatalog,
                    progress = progress,
                    selectedSuspectId = uiState.selectedSuspectId,
                    activeDialogueNodeId = uiState.activeDialogueNodeId,
                    lastEvidenceReaction = uiState.lastEvidenceReaction,
                    showEvidencePicker = uiState.showEvidencePickerInInterview,
                    isChoiceAvailable = isChoiceAvailable,
                    onSelectSuspect = onSelectSuspect,
                    onChooseDialogue = onChooseDialogue,
                    onResetDialogue = onResetDialogue,
                    onToggleEvidencePicker = onToggleEvidencePicker,
                    onPresentEvidence = onPresentEvidence,
                    onDismiss = onCloseOverlay
                )
            }
            ActiveOverlay.JOURNAL -> {
                JournalOverlay(
                    caseDef = caseDef,
                    progress = progress,
                    deductionError = uiState.deductionError,
                    onSubmitDeduction = onSubmitDeduction,
                    onDismiss = onCloseOverlay
                )
            }
            ActiveOverlay.LOCATIONS -> {
                LocationSheet(
                    locations = caseDef.locations,
                    progress = progress,
                    onSelectLocation = onNavigateLocation,
                    onDismiss = onCloseOverlay
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun RailTabButton(
    icon: ImageVector,
    label: String,
    badgeCount: Int,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .widthIn(min = 60.dp)
            .heightIn(min = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge(
                        containerColor = BrassAmber,
                        contentColor = NoirObsidian
                    ) {
                        Text(badgeCount.toString(), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ParchmentIvory,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = FogSilver,
            maxLines = 1
        )
    }
}

@Composable
private fun HotspotInspectionModal(
    hotspot: HotspotDefinition,
    grantedEvidence: List<EvidenceDefinition>,
    unlockedLocationName: String?,
    uvModeActive: Boolean,
    uvExamined: Boolean,
    onToggleUv: () -> Unit,
    onUvSwept: () -> Unit,
    onEnterUnlockedLocation: () -> Unit,
    onInspectEvidence: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = true) { onDismiss() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian.copy(alpha = 0.68f))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val isWide = maxWidth >= 560.dp

        Surface(
            color = NoirSlate,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.6f)),
            modifier = Modifier
                .widthIn(max = 820.dp)
                .heightIn(max = (maxHeight * 0.92f))
                .fillMaxWidth()
                .clickable(enabled = false) {}
                .testTag("hotspot_inspection_modal")
        ) {
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Left column: Forensic Canvas + UV Toggle
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ForensicInspectCanvas(
                            visualType = hotspot.forensicVisualType,
                            uvModeEnabled = uvModeActive,
                            onUvSwept = onUvSwept,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        if (hotspot.uvRevealNote != null) {
                            Button(
                                onClick = onToggleUv,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uvModeActive) UltravioletCyan else NoirElevated,
                                    contentColor = if (uvModeActive) NoirObsidian else UltravioletCyan
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("hotspot_uv_toggle")
                            ) {
                                Icon(Icons.Default.Flare, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (uvModeActive) "UV Lens Active" else "Scan with UV Lamp")
                            }
                        }
                    }

                    // Right column: Details, UV finding, Evidence & Actions
                    Column(
                        modifier = Modifier
                            .weight(0.55f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        InspectionHeaderRow(hotspot = hotspot, onDismiss = onDismiss)
                        InspectionDetailsBody(
                            hotspot = hotspot,
                            grantedEvidence = grantedEvidence,
                            unlockedLocationName = unlockedLocationName,
                            uvModeActive = uvModeActive,
                            uvExamined = uvExamined,
                            onEnterUnlockedLocation = onEnterUnlockedLocation,
                            onInspectEvidence = onInspectEvidence
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InspectionHeaderRow(hotspot = hotspot, onDismiss = onDismiss)
                    ForensicInspectCanvas(
                        visualType = hotspot.forensicVisualType,
                        uvModeEnabled = uvModeActive,
                        onUvSwept = onUvSwept,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    )
                    if (hotspot.uvRevealNote != null) {
                        Button(
                            onClick = onToggleUv,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uvModeActive) UltravioletCyan else NoirElevated,
                                contentColor = if (uvModeActive) NoirObsidian else UltravioletCyan
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("hotspot_uv_toggle")
                        ) {
                            Icon(Icons.Default.Flare, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (uvModeActive) "UV Lens Active" else "Scan with UV Lamp")
                        }
                    }
                    InspectionDetailsBody(
                        hotspot = hotspot,
                        grantedEvidence = grantedEvidence,
                        unlockedLocationName = unlockedLocationName,
                        uvModeActive = uvModeActive,
                        uvExamined = uvExamined,
                        onEnterUnlockedLocation = onEnterUnlockedLocation,
                        onInspectEvidence = onInspectEvidence
                    )
                }
            }
        }
    }
}

@Composable
private fun InspectionHeaderRow(
    hotspot: HotspotDefinition,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "OBJECT INSPECTION",
                style = MaterialTheme.typography.labelSmall,
                color = BrassAmber
            )
            Text(
                text = hotspot.title,
                style = MaterialTheme.typography.headlineMedium,
                color = ParchmentIvory
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(48.dp)
                .testTag("hotspot_close_button")
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close inspection", tint = FogSilver)
        }
    }
}

@Composable
private fun InspectionDetailsBody(
    hotspot: HotspotDefinition,
    grantedEvidence: List<EvidenceDefinition>,
    unlockedLocationName: String?,
    uvModeActive: Boolean,
    uvExamined: Boolean,
    onEnterUnlockedLocation: () -> Unit,
    onInspectEvidence: (String) -> Unit
) {
    Text(
        text = hotspot.inspectionDetail,
        style = MaterialTheme.typography.bodyMedium,
        color = ParchmentIvory
    )

    AnimatedVisibility(visible = hotspot.uvRevealNote != null && (uvModeActive || uvExamined)) {
        Surface(
            color = UltravioletCyan.copy(alpha = 0.12f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, UltravioletCyan.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "ULTRAVIOLET FORENSIC DISCOVERY",
                    style = MaterialTheme.typography.labelSmall,
                    color = UltravioletCyan
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = hotspot.uvRevealNote.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentIvory
                )
            }
        }
    }

    if (grantedEvidence.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "EVIDENCE LOGGED",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldVerified
            )
            grantedEvidence.forEach { ev ->
                Surface(
                    color = NoirCharcoal,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onInspectEvidence(ev.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${ev.code} · ${ev.name}", style = MaterialTheme.typography.titleSmall, color = ParchmentIvory)
                            Text(ev.summary, style = MaterialTheme.typography.bodySmall, color = FogSilver)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("INSPECT", style = MaterialTheme.typography.labelMedium, color = BrassAmber)
                    }
                }
            }
        }
    }

    if (unlockedLocationName != null) {
        Button(
            onClick = onEnterUnlockedLocation,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = NoirObsidian),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("enter_unlocked_location_button")
        ) {
            Text("Enter $unlockedLocationName", fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun LockedHotspotModal(
    locked: LockedHotspotUi,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = true) { onDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian.copy(alpha = 0.7f))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = NoirSlate,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, CrimsonClue.copy(alpha = 0.7f)),
            modifier = Modifier
                .widthIn(max = 480.dp)
                .clickable(enabled = false) {}
                .testTag("locked_hotspot_modal")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Lock, null, tint = CrimsonClue, modifier = Modifier.size(24.dp))
                    Column {
                        Text("ACCESS RESTRICTED", style = MaterialTheme.typography.labelSmall, color = CrimsonClue)
                        Text(locked.hotspot.title, style = MaterialTheme.typography.headlineMedium, color = ParchmentIvory)
                    }
                }
                Text(
                    text = locked.hotspot.initialDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FogSilver
                )
                Surface(
                    color = NoirCharcoal,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, NoirOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = locked.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = BrassAmber,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = NoirElevated, contentColor = ParchmentIvory),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Keep Investigating")
                }
            }
        }
    }
}

@Composable
private fun SafeKeypadModal(
    hotspot: HotspotDefinition,
    errorText: String?,
    onSubmitCode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = true) { onDismiss() }

    var digits by remember { mutableStateOf("") }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian.copy(alpha = 0.75f))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val isWide = maxWidth >= 560.dp

        Surface(
            color = NoirSlate,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.65f)),
            modifier = Modifier
                .widthIn(max = if (isWide) 640.dp else 380.dp)
                .fillMaxWidth()
                .clickable(enabled = false) {}
                .testTag("safe_keypad_modal")
        ) {
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(0.46f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("4-DIGIT COMBINATION", style = MaterialTheme.typography.labelSmall, color = BrassAmber)
                                Text(hotspot.title, style = MaterialTheme.typography.titleLarge, color = ParchmentIvory)
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close keypad", tint = FogSilver)
                            }
                        }

                        Text(
                            text = hotspot.lockedHint ?: "Enter the 4-digit safe combination.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FogSilver
                        )

                        Surface(
                            color = NoirObsidian,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NoirOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = digits.padEnd(4, '·').chunked(1).joinToString("  "),
                                style = MaterialTheme.typography.displayMedium,
                                color = BrassBright,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                                    .testTag("safe_code_display")
                            )
                        }

                        if (errorText != null) {
                            Text(
                                text = errorText,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrimsonClue
                            )
                        }

                        Button(
                            onClick = { onSubmitCode(digits) },
                            enabled = digits.length == 4,
                            colors = ButtonDefaults.buttonColors(containerColor = BrassAmber, contentColor = NoirObsidian),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("safe_unlock_button")
                        ) {
                            Text("Turn Dial & Unlock", fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(modifier = Modifier.weight(0.54f)) {
                        NumericKeypadGrid(
                            digits = digits,
                            onDigitsChanged = { digits = it }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("4-DIGIT COMBINATION", style = MaterialTheme.typography.labelSmall, color = BrassAmber)
                            Text(hotspot.title, style = MaterialTheme.typography.titleLarge, color = ParchmentIvory)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close keypad", tint = FogSilver)
                        }
                    }

                    Text(
                        text = hotspot.lockedHint ?: "Enter the 4-digit safe combination.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FogSilver
                    )

                    Surface(
                        color = NoirObsidian,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NoirOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = digits.padEnd(4, '·').chunked(1).joinToString("  "),
                            style = MaterialTheme.typography.displayMedium,
                            color = BrassBright,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .testTag("safe_code_display")
                        )
                    }

                    if (errorText != null) {
                        Text(text = errorText, style = MaterialTheme.typography.bodySmall, color = CrimsonClue)
                    }

                    NumericKeypadGrid(
                        digits = digits,
                        onDigitsChanged = { digits = it }
                    )

                    Button(
                        onClick = { onSubmitCode(digits) },
                        enabled = digits.length == 4,
                        colors = ButtonDefaults.buttonColors(containerColor = BrassAmber, contentColor = NoirObsidian),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("safe_unlock_button")
                    ) {
                        Text("Turn Dial & Unlock", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericKeypadGrid(
    digits: String,
    onDigitsChanged: (String) -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { d ->
                    OutlinedButton(
                        onClick = { if (digits.length < 4) onDigitsChanged(digits + d) },
                        border = BorderStroke(1.dp, NoirOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("safe_key_$d")
                    ) {
                        Text(d, style = MaterialTheme.typography.titleMedium, color = ParchmentIvory)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onDigitsChanged("") },
                border = BorderStroke(1.dp, NoirOutline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("CLR", style = MaterialTheme.typography.labelMedium, color = FogSilver)
            }
            OutlinedButton(
                onClick = { if (digits.length < 4) onDigitsChanged(digits + "0") },
                border = BorderStroke(1.dp, NoirOutline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("safe_key_0")
            ) {
                Text("0", style = MaterialTheme.typography.titleMedium, color = ParchmentIvory)
            }
            OutlinedButton(
                onClick = { if (digits.isNotEmpty()) onDigitsChanged(digits.dropLast(1)) },
                border = BorderStroke(1.dp, NoirOutline),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Default.Backspace, contentDescription = "Backspace", tint = FogSilver, modifier = Modifier.size(18.dp))
            }
        }
    }
}
