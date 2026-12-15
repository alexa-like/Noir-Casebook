package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import com.example.core.model.CaseDefinition
import com.example.core.model.DialogueChoice
import com.example.core.model.EvidenceDefinition
import com.example.core.model.HotspotDefinition
import com.example.ui.ActiveOverlay
import com.example.ui.InvestigationUiState
import com.example.ui.LockedHotspotUi
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.canvas.ArtifactThumbnailCanvas
import com.example.ui.canvas.ForensicInspectCanvas
import com.example.ui.canvas.InteractiveSceneCanvas
import com.example.ui.canvas.SceneHotspotUiState
import com.example.ui.components.IllustratedInventoryTray
import com.example.ui.theme.BrassAmber
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassMuted
import com.example.ui.theme.CrimsonClue
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.FogSilver
import com.example.ui.theme.LeatherCover
import com.example.ui.theme.MoonlightBlue
import com.example.ui.theme.NoirElevated
import com.example.ui.theme.NoirObsidian
import com.example.ui.theme.NoirOutline
import com.example.ui.theme.ParchmentIvory
import com.example.ui.theme.UltravioletCyan
import com.example.ui.theme.WalnutDark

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
    onDismissBriefing: () -> Unit = {},
    onSaveNow: () -> Unit
) {
    val progress = uiState.progress ?: return
    val caseDef = uiState.activeCase
    val currentLocation = caseDef.locations.firstOrNull { it.id == progress.currentLocationId }
        ?: caseDef.locations.first()

    val collectedEvidence = remember(caseDef.evidenceCatalog, progress.collectedEvidenceIds) {
        progress.collectedEvidenceIds.mapNotNull { id ->
            caseDef.evidenceCatalog.firstOrNull { it.id == id }
        }.reversed()
    }

    // Temporary location title banner when entering an area (wait until opening briefing is dismissed)
    var locationToastTitle by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(currentLocation.id, uiState.showOpeningBriefing) {
        if (!uiState.showOpeningBriefing) {
            locationToastTitle = currentLocation.shortLabel
            delay(2200L)
            locationToastTitle = null
        } else {
            locationToastTitle = null
        }
    }

    var cachedHotspot by remember { mutableStateOf<HotspotDefinition?>(null) }
    if (uiState.selectedHotspot != null) {
        cachedHotspot = uiState.selectedHotspot
    }
    var cachedLocked by remember { mutableStateOf<LockedHotspotUi?>(null) }
    if (uiState.lockedHotspotUi != null) {
        cachedLocked = uiState.lockedHotspotUi
    }

    BackHandler(enabled = uiState.activeOverlay == ActiveOverlay.NONE && !uiState.showOpeningBriefing) {
        onSaveNow()
        onBackToTitle()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian)
            .testTag("investigation_screen")
    ) {
        // 1. Full-bleed Interactive 2D Environment Canvas (pinch-to-zoom, pan & invisible hotspot discovery)
        InteractiveSceneCanvas(
            sceneAssetId = currentLocation.sceneAssetId,
            ambientMood = currentLocation.ambientMood,
            hotspots = hotspots,
            selectedHotspotId = uiState.selectedHotspot?.id,
            zoomRequestCounter = uiState.zoomRequestCounter,
            zoomDirection = uiState.zoomDirection,
            resetCameraCounter = uiState.resetCameraCounter,
            onHotspotTapped = onHotspotTapped,
            onZoomChanged = onZoomChanged,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Minimal, Unobtrusive Landscape HUD
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            val compactHud = maxWidth < 700.dp

            // Top-Left: Quiet Back Button + Contextual Reset Zoom (when zoomed in)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable {
                            onSaveNow()
                            onBackToTitle()
                        }
                        .testTag("hud_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = WalnutDark.copy(alpha = 0.82f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.55f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ParchmentIvory,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                RecenterCameraPill(
                    visible = uiState.currentZoom > 1.08f,
                    onResetCamera = onResetCamera
                )
            }

            // Top-Right: Compact Suspects & Journal Controls (no Rooms button, no counters)
            Surface(
                color = WalnutDark.copy(alpha = 0.82f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.50f)),
                shadowElevation = 4.dp,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    HudActionChip(
                        icon = Icons.Outlined.People,
                        label = "Suspects",
                        showLabel = !compactHud,
                        accent = false,
                        onClick = { onOpenOverlay(ActiveOverlay.SUSPECTS) },
                        testTag = "dock_suspects"
                    )

                    HudActionChip(
                        icon = Icons.Outlined.AutoStories,
                        label = if (progress.isCaseSolved) "Solved" else "Journal",
                        showLabel = !compactHud,
                        accent = progress.collectedEvidenceIds.size >= caseDef.deductionPuzzle.minEvidenceRequired,
                        onClick = { onOpenOverlay(ActiveOverlay.JOURNAL) },
                        testTag = "dock_journal"
                    )
                }
            }

            // Contextual natural doorway return pill only when exploring secondary rooms
            if (currentLocation.id != caseDef.startingLocationId && uiState.activeOverlay == ActiveOverlay.NONE) {
                val startRoom = caseDef.locations.firstOrNull { it.id == caseDef.startingLocationId }
                if (startRoom != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .minimumInteractiveComponentSize()
                            .clickable { onNavigateLocation(startRoom.id) }
                            .testTag("door_return_living_room"),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Surface(
                            color = WalnutDark.copy(alpha = 0.80f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.50f)),
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Go back to ${startRoom.shortLabel}",
                                    tint = BrassBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = startRoom.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ParchmentIvory
                                )
                            }
                        }
                    }
                }
            }

            // Bottom-Center: Compact Illustrated Inventory Tray
            AnimatedVisibility(
                visible = uiState.activeOverlay == ActiveOverlay.NONE,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                IllustratedInventoryTray(
                    collectedEvidence = collectedEvidence,
                    uvInspectedIds = progress.uvInspectedEvidenceIds,
                    selectedEvidenceId = uiState.selectedEvidenceId,
                    onInspectItem = { evId ->
                        onSelectEvidence(evId)
                        onOpenOverlay(ActiveOverlay.EVIDENCE)
                    },
                    onOpenLocker = { onOpenOverlay(ActiveOverlay.EVIDENCE) }
                )
            }

            // Temporary Area Title when entering a room
            AnimatedVisibility(
                visible = locationToastTitle != null && uiState.discoveryBanner == null && uiState.activeOverlay == ActiveOverlay.NONE,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(500)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                locationToastTitle?.let { title ->
                    Surface(
                        color = WalnutDark.copy(alpha = 0.80f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.45f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier.testTag("temporary_location_title")
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = ParchmentIvory,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Quiet Discovery Banner
            AnimatedVisibility(
                visible = uiState.discoveryBanner != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                uiState.discoveryBanner?.let { banner ->
                    Surface(
                        color = LeatherCover.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BrassBright.copy(alpha = 0.8f)),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = BrassBright, modifier = Modifier.size(16.dp))
                            Column {
                                Text(banner.title, style = MaterialTheme.typography.labelMedium, color = BrassBright)
                                Text(banner.subtitle, style = MaterialTheme.typography.bodySmall, color = ParchmentIvory)
                            }
                        }
                    }
                }
            }
        }

        // 3. Smoothly animated Modals & Full Overlays
        AnimatedContent(
            targetState = uiState.activeOverlay,
            transitionSpec = {
                (fadeIn(tween(240)) + scaleIn(initialScale = 0.97f, animationSpec = tween(240)))
                    .togetherWith(fadeOut(tween(180)) + scaleOut(targetScale = 0.98f, animationSpec = tween(180)))
            },
            label = "overlay_transition"
        ) { overlay ->
            when (overlay) {
                ActiveOverlay.INSPECT_HOTSPOT -> {
                    val activeHotspot = uiState.selectedHotspot ?: cachedHotspot
                    if (activeHotspot != null) {
                        HotspotInspectionModal(
                            hotspot = activeHotspot,
                            grantedEvidence = activeHotspot.grantsEvidenceIds.mapNotNull { id ->
                                caseDef.evidenceCatalog.firstOrNull { it.id == id }
                            },
                            unlockedLocationName = activeHotspot.unlocksLocationId?.let { locId ->
                                caseDef.locations.firstOrNull { it.id == locId }?.shortLabel
                            },
                            uvModeActive = uiState.uvModeActive,
                            uvExamined = activeHotspot.id in progress.uvExaminedHotspotIds,
                            onToggleUv = onToggleUvMode,
                            onUvSwept = { onUvSweptHotspot(activeHotspot.id) },
                            onEnterUnlockedLocation = {
                                activeHotspot.unlocksLocationId?.let(onNavigateLocation)
                            },
                            onInspectEvidence = { evId ->
                                onSelectEvidence(evId)
                                onOpenOverlay(ActiveOverlay.EVIDENCE)
                            },
                            onDismiss = onCloseOverlay
                        )
                    }
                }
                ActiveOverlay.LOCKED_HOTSPOT -> {
                    val activeLocked = uiState.lockedHotspotUi ?: cachedLocked
                    if (activeLocked != null) {
                        LockedHotspotModal(
                            locked = activeLocked,
                            onDismiss = onCloseOverlay
                        )
                    }
                }
                ActiveOverlay.SAFE_KEYPAD -> {
                    val activeSafeHotspot = uiState.selectedHotspot ?: cachedHotspot
                    if (activeSafeHotspot != null) {
                        SafeKeypadModal(
                            hotspot = activeSafeHotspot,
                            errorText = uiState.safeCodeError,
                            onSubmitCode = onSubmitSafeCode,
                            onDismiss = onCloseOverlay
                        )
                    }
                }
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
                ActiveOverlay.LOCATIONS,
                ActiveOverlay.NONE -> Unit
            }
        }

        // 4. Atmospheric Opening Case Briefing (shown on starting a new case)
        AnimatedVisibility(
            visible = uiState.showOpeningBriefing,
            enter = fadeIn(tween(300)) + scaleIn(initialScale = 0.96f, animationSpec = tween(300)),
            exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.97f, animationSpec = tween(220))
        ) {
            OpeningBriefingModal(
                caseDef = caseDef,
                onBegin = onDismissBriefing
            )
        }
    }
}

@Composable
private fun OpeningBriefingModal(
    caseDef: CaseDefinition,
    onBegin: () -> Unit
) {
    BackHandler(enabled = true) { onBegin() }

    val sceneDrawable = SceneAssetRegistry.resolveSceneDrawable(
        caseDef.locations.first().sceneAssetId
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(NoirObsidian.copy(alpha = 0.84f))
            .clickable(onClick = onBegin)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val isWide = maxWidth >= 560.dp

        Surface(
            color = WalnutDark,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.2.dp, BrassAmber.copy(alpha = 0.70f)),
            shadowElevation = 20.dp,
            modifier = Modifier
                .widthIn(max = 820.dp)
                .heightIn(max = maxHeight * 0.92f)
                .fillMaxWidth()
                .clickable(enabled = false) {}
                .testTag("opening_briefing_modal")
        ) {
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(0.44f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        Image(
                            painter = painterResource(id = sceneDrawable),
                            contentDescription = caseDef.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            NoirObsidian.copy(alpha = 0.20f),
                                            Color.Transparent,
                                            NoirObsidian.copy(alpha = 0.86f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                color = NoirObsidian.copy(alpha = 0.82f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "${caseDef.caseNumber} · ${caseDef.incidentTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = caseDef.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ParchmentIvory
                            )
                            Text(
                                text = "${caseDef.victimName} · ${caseDef.victimBio}",
                                style = MaterialTheme.typography.bodySmall,
                                color = FogSilver,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.56f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "TONIGHT'S CALL",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrassAmber
                        )
                        Text(
                            text = "Inside Apartment 4B",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ParchmentIvory
                        )
                        Text(
                            text = "At 11:50 PM, neighbor Elena Vance heard shouting and breaking glass in Apartment 4B and called the building super. Nobody answered the door, and the inside hallway chain was latched.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentIvory.copy(alpha = 0.92f)
                        )
                        Text(
                            text = "The super cut the door chain and called you in while an ambulance heads up the street. Art dealer Julian Mercer lies unconscious beside the rug—alive and breathing, amid signs of a sudden struggle.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FogSilver
                        )
                        Surface(
                            color = LeatherCover.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "YOUR GOAL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassBright
                                )
                                Text(
                                    text = "Search the room by tapping objects, talk to suspects, and find out who hurt Julian, why, and how they escaped a chained apartment.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentIvory
                                )
                            }
                        }
                        Button(
                            onClick = onBegin,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrassAmber,
                                contentColor = NoirObsidian
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("opening_briefing_start_button")
                        ) {
                            Text("Start Searching", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${caseDef.caseNumber} · ${caseDef.incidentTime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassAmber
                    )
                    Text(
                        text = caseDef.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = ParchmentIvory
                    )
                    Text(
                        text = caseDef.synopsis,
                        style = MaterialTheme.typography.bodySmall,
                        color = ParchmentIvory.copy(alpha = 0.92f)
                    )
                    Button(
                        onClick = onBegin,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrassAmber,
                            contentColor = NoirObsidian
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("opening_briefing_start_button")
                    ) {
                        Text("Start Searching", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecenterCameraPill(
    visible: Boolean,
    onResetCamera: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(180))
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(onClick = onResetCamera)
                .testTag("camera_recenter_pill"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                color = WalnutDark.copy(alpha = 0.82f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MoonlightBlue.copy(alpha = 0.50f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CenterFocusStrong,
                        contentDescription = "Reset zoom",
                        tint = MoonlightBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Reset zoom",
                        style = MaterialTheme.typography.labelMedium,
                        color = ParchmentIvory
                    )
                }
            }
        }
    }
}

@Composable
private fun HudActionChip(
    icon: ImageVector,
    label: String,
    showLabel: Boolean,
    accent: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = if (accent) BrassAmber.copy(alpha = 0.18f) else NoirObsidian.copy(alpha = 0.42f),
            shape = RoundedCornerShape(14.dp),
            border = if (accent) BorderStroke(1.dp, BrassAmber.copy(alpha = 0.55f)) else null
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.padding(horizontal = if (showLabel) 10.dp else 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (accent) BrassBright else ParchmentIvory,
                    modifier = Modifier.size(16.dp)
                )
                if (showLabel) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (accent) BrassBright else ParchmentIvory,
                        maxLines = 1
                    )
                }
            }
        }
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
            .background(NoirObsidian.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val isWide = maxWidth >= 560.dp

        Surface(
            color = WalnutDark,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.2.dp, BrassAmber.copy(alpha = 0.6f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .widthIn(max = 840.dp)
                .heightIn(max = (maxHeight * 0.90f))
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
                                    containerColor = if (uvModeActive) UltravioletCyan else LeatherCover,
                                    contentColor = if (uvModeActive) NoirObsidian else UltravioletCyan
                                ),
                                border = BorderStroke(1.dp, UltravioletCyan.copy(alpha = 0.55f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("hotspot_uv_toggle")
                            ) {
                                Icon(Icons.Default.Flare, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (uvModeActive) "UV Light On" else "Use UV Light")
                            }
                        }
                    }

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
                                containerColor = if (uvModeActive) UltravioletCyan else LeatherCover,
                                contentColor = if (uvModeActive) NoirObsidian else UltravioletCyan
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("hotspot_uv_toggle")
                        ) {
                            Icon(Icons.Default.Flare, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (uvModeActive) "UV Light On" else "Use UV Light")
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
        Text(
            text = hotspot.title,
            style = MaterialTheme.typography.headlineMedium,
            color = ParchmentIvory,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(48.dp)
                .testTag("hotspot_close_button")
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = FogSilver)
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
                    text = "UV Clue",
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
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            grantedEvidence.forEach { ev ->
                Text(
                    text = if (ev.isUsableItem) "Found Usable Item" else "Found Evidence",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (ev.isUsableItem) BrassBright else EmeraldVerified
                )
                Surface(
                    color = LeatherCover.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (ev.isUsableItem) BrassAmber.copy(alpha = 0.7f) else EmeraldVerified.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onInspectEvidence(ev.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArtifactThumbnailCanvas(
                            visualType = ev.visualType,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.name, style = MaterialTheme.typography.titleSmall, color = ParchmentIvory)
                            Text(
                                text = ev.usageHint ?: ev.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = FogSilver,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text("Look", style = MaterialTheme.typography.labelMedium, color = BrassBright)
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
            Text("Go to $unlockedLocationName", fontWeight = FontWeight.Bold)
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
            .background(NoirObsidian.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = WalnutDark,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, CrimsonClue.copy(alpha = 0.7f)),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .clickable(enabled = false) {}
                .testTag("locked_hotspot_modal")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Lock, null, tint = CrimsonClue, modifier = Modifier.size(22.dp))
                    Column {
                        Text("Locked", style = MaterialTheme.typography.labelSmall, color = CrimsonClue)
                        Text(locked.hotspot.title, style = MaterialTheme.typography.headlineMedium, color = ParchmentIvory)
                    }
                }
                Text(
                    text = locked.hotspot.initialDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FogSilver
                )
                Surface(
                    color = LeatherCover,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = locked.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = BrassBright,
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
                    Text("Close")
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
            .background(NoirObsidian.copy(alpha = 0.76f))
            .clickable(onClick = onDismiss)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val isWide = maxWidth >= 560.dp

        Surface(
            color = WalnutDark,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.2.dp, BrassAmber.copy(alpha = 0.65f)),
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
                                Text("Number Lock", style = MaterialTheme.typography.labelSmall, color = BrassAmber)
                                Text(hotspot.title, style = MaterialTheme.typography.titleLarge, color = ParchmentIvory)
                            }
                            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = FogSilver)
                            }
                        }

                        Text(
                            text = hotspot.lockedHint ?: "Enter the 4-digit code.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FogSilver
                        )

                        Surface(
                            color = NoirObsidian,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BrassCombinationDial(
                                    digits = digits,
                                    modifier = Modifier.size(54.dp)
                                )
                                Text(
                                    text = digits.padEnd(4, '·').chunked(1).joinToString("  "),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = BrassBright,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("safe_code_display")
                                )
                            }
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
                            Text("Unlock", fontWeight = FontWeight.Bold)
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
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Number Lock", style = MaterialTheme.typography.labelSmall, color = BrassAmber)
                            Text(hotspot.title, style = MaterialTheme.typography.titleLarge, color = ParchmentIvory)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = FogSilver)
                        }
                    }

                    Surface(
                        color = NoirObsidian,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BrassMuted.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = digits.padEnd(4, '·').chunked(1).joinToString("  "),
                            style = MaterialTheme.typography.displayMedium,
                            color = BrassBright,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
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
                        Text("Unlock", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrassCombinationDial(
    digits: String,
    modifier: Modifier = Modifier
) {
    val targetAngle = digits.fold(0f) { acc, c ->
        acc + 54f + (c.digitToIntOrNull() ?: 0) * 36f
    }
    val animatedAngle by animateFloatAsState(
        targetValue = targetAngle,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "safe_dial_rotation"
    )

    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.45f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = LeatherCover,
            radius = r,
            center = center
        )
        drawCircle(
            color = BrassAmber,
            radius = r,
            center = center,
            style = Stroke(width = 3.dp.toPx())
        )
        rotate(animatedAngle, pivot = center) {
            for (tick in 0 until 10) {
                val rad = (tick * 36.0) * PI / 180.0
                val inner = r * 0.68f
                val outer = r * 0.90f
                drawLine(
                    color = if (tick == 0) BrassBright else FogSilver.copy(alpha = 0.55f),
                    start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat()),
                    end = Offset(center.x + (outer * cos(rad)).toFloat(), center.y + (outer * sin(rad)).toFloat()),
                    strokeWidth = if (tick == 0) 2.5.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawLine(
                color = BrassBright,
                start = center,
                end = Offset(center.x, center.y - r * 0.62f),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        drawCircle(
            color = BrassAmber,
            radius = r * 0.18f,
            center = center
        )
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
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Backspace,
                    contentDescription = "Backspace",
                    tint = FogSilver,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
