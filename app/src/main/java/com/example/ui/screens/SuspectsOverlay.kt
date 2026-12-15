package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.QuestionAnswer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.engine.PresentEvidenceResult
import com.example.core.model.DialogueChoice
import com.example.core.model.DialogueNode
import com.example.core.model.EvidenceDefinition
import com.example.core.model.GameProgressState
import com.example.core.model.SuspectDefinition
import com.example.core.model.SuspectTraitDefinition
import com.example.ui.assets.SceneAssetRegistry
import com.example.ui.canvas.ArtifactThumbnailCanvas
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

@Composable
fun SuspectsOverlay(
    suspects: List<SuspectDefinition>,
    evidenceCatalog: List<EvidenceDefinition>,
    progress: GameProgressState,
    selectedSuspectId: String?,
    activeDialogueNodeId: String?,
    lastEvidenceReaction: PresentEvidenceResult?,
    showEvidencePicker: Boolean,
    isChoiceAvailable: (DialogueChoice) -> Boolean,
    onSelectSuspect: (String) -> Unit,
    onChooseDialogue: (DialogueChoice) -> Unit,
    onResetDialogue: () -> Unit,
    onToggleEvidencePicker: () -> Unit,
    onPresentEvidence: (String) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = true) { onDismiss() }

    val activeSuspect = suspects.firstOrNull {
        it.id == selectedSuspectId && it.id in progress.unlockedSuspectIds
    } ?: suspects.firstOrNull { it.id in progress.unlockedSuspectIds }

    val collectedEvidence = progress.collectedEvidenceIds.mapNotNull { id ->
        evidenceCatalog.firstOrNull { it.id == id }
    }

    Surface(
        color = NoirObsidian.copy(alpha = 0.97f),
        modifier = Modifier
            .fillMaxSize()
            .testTag("suspects_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Header + Suspect Tabs Strip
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
                            .testTag("suspects_close_button")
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
                            text = "Suspects",
                            style = MaterialTheme.typography.headlineMedium,
                            color = ParchmentIvory
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(horizontal = 12.dp)
                ) {
                    items(suspects, key = { it.id }) { suspect ->
                        val unlocked = suspect.id in progress.unlockedSuspectIds
                        val isSelected = suspect.id == activeSuspect?.id
                        val alibiBroken = suspect.id in progress.brokenAlibiSuspectIds

                        Surface(
                            color = if (isSelected) NoirElevated else NoirSlate,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = when {
                                    !unlocked -> NoirOutline.copy(alpha = 0.5f)
                                    alibiBroken -> CrimsonClue
                                    isSelected -> BrassAmber
                                    else -> NoirOutline
                                }
                            ),
                            modifier = Modifier
                                .clickable(enabled = unlocked) { onSelectSuspect(suspect.id) }
                                .testTag("suspect_tab_${suspect.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (unlocked) {
                                    Image(
                                        painter = painterResource(
                                            id = SceneAssetRegistry.resolvePortraitDrawable(suspect.portraitAssetId)
                                        ),
                                        contentDescription = suspect.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(NoirCharcoal),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Lock, null, tint = FogSilver, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Column {
                                    Text(
                                        text = if (unlocked) suspect.name else "Unknown",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (unlocked) ParchmentIvory else FogSilver
                                    )
                                    Text(
                                        text = when {
                                            !unlocked -> "Keep searching"
                                            alibiBroken -> "Caught in a Lie"
                                            else -> suspect.role
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (alibiBroken) CrimsonClue else BrassAmber,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close Suspects", tint = FogSilver)
                }
            }

            AnimatedContent(
                targetState = activeSuspect,
                transitionSpec = {
                    fadeIn(tween(200)).togetherWith(fadeOut(tween(150)))
                },
                label = "suspect_dossier_switch"
            ) { targetSuspect ->
                if (targetSuspect != null) {
                    val alibiBroken = targetSuspect.id in progress.brokenAlibiSuspectIds
                    val currentNode = targetSuspect.dialogueNodes[
                        activeDialogueNodeId ?: targetSuspect.rootDialogueNodeId
                    ] ?: targetSuspect.dialogueNodes[targetSuspect.rootDialogueNodeId]

                    val unlockedTraits = targetSuspect.traits.filter { trait ->
                        val evOk = trait.requiredEvidenceId == null || trait.requiredEvidenceId in progress.collectedEvidenceIds
                        val flagOk = trait.requiredFlag == null || trait.requiredFlag in progress.dialogueFlags
                        evOk && flagOk
                    }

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
                                // Left Pane: Portrait, Alibi Status & Discovered Intel
                                Column(
                                    modifier = Modifier
                                        .weight(0.42f)
                                        .fillMaxHeight()
                                        .verticalScroll(rememberScrollState())
                                        .padding(bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    SuspectProfileCard(
                                        suspect = targetSuspect,
                                        alibiBroken = alibiBroken
                                    )
                                    SuspectTraitsSection(
                                        unlockedTraits = unlockedTraits,
                                        totalTraits = targetSuspect.traits.size
                                    )
                                }

                                // Right Pane: Live Interrogation & Evidence Confrontation
                                Column(
                                    modifier = Modifier
                                        .weight(0.58f)
                                        .fillMaxHeight()
                                        .verticalScroll(rememberScrollState())
                                        .padding(bottom = 16.dp)
                                ) {
                                    if (currentNode != null) {
                                        InterrogationPanel(
                                            suspect = targetSuspect,
                                            currentNode = currentNode,
                                            lastEvidenceReaction = lastEvidenceReaction,
                                            showEvidencePicker = showEvidencePicker,
                                            collectedEvidence = collectedEvidence,
                                            uvInspectedEvidenceIds = progress.uvInspectedEvidenceIds,
                                            isChoiceAvailable = isChoiceAvailable,
                                            onChooseDialogue = onChooseDialogue,
                                            onResetDialogue = onResetDialogue,
                                            onToggleEvidencePicker = onToggleEvidencePicker,
                                            onPresentEvidence = onPresentEvidence
                                        )
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                item {
                                    SuspectProfileCard(suspect = targetSuspect, alibiBroken = alibiBroken)
                                }
                                item {
                                    SuspectTraitsSection(
                                        unlockedTraits = unlockedTraits,
                                        totalTraits = targetSuspect.traits.size
                                    )
                                }
                                if (currentNode != null) {
                                    item {
                                        InterrogationPanel(
                                            suspect = targetSuspect,
                                            currentNode = currentNode,
                                            lastEvidenceReaction = lastEvidenceReaction,
                                            showEvidencePicker = showEvidencePicker,
                                            collectedEvidence = collectedEvidence,
                                            uvInspectedEvidenceIds = progress.uvInspectedEvidenceIds,
                                            isChoiceAvailable = isChoiceAvailable,
                                            onChooseDialogue = onChooseDialogue,
                                            onResetDialogue = onResetDialogue,
                                            onToggleEvidencePicker = onToggleEvidencePicker,
                                            onPresentEvidence = onPresentEvidence
                                        )
                                    }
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
private fun SuspectProfileCard(
    suspect: SuspectDefinition,
    alibiBroken: Boolean
) {
    Surface(
        color = NoirSlate,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (alibiBroken) CrimsonClue.copy(alpha = 0.7f) else NoirOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Image(
                painter = painterResource(
                    id = SceneAssetRegistry.resolvePortraitDrawable(suspect.portraitAssetId)
                ),
                contentDescription = suspect.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 96.dp, height = 128.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = suspect.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ParchmentIvory
                )
                Text(
                    text = "${suspect.role} · Age ${suspect.age}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrassAmber
                )
                Surface(
                    color = if (alibiBroken) CrimsonClue.copy(alpha = 0.18f) else EmeraldVerified.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, if (alibiBroken) CrimsonClue else EmeraldVerified)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (alibiBroken) Icons.Default.Warning else Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = if (alibiBroken) CrimsonClue else EmeraldVerified,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (alibiBroken) "Caught in a Lie" else "Story",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (alibiBroken) CrimsonClue else EmeraldVerified
                        )
                    }
                }
                Text(
                    text = suspect.alibiSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = FogSilver
                )
            }
        }
    }
}

@Composable
private fun SuspectTraitsSection(
    unlockedTraits: List<SuspectTraitDefinition>,
    totalTraits: Int
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "What You Know",
            style = MaterialTheme.typography.labelMedium,
            color = FogSilver
        )
        if (unlockedTraits.isEmpty()) {
            Surface(
                color = NoirCharcoal,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, NoirOutline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ask questions or show evidence to learn more.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FogSilver,
                    modifier = Modifier.padding(12.dp)
                )
            }
        } else {
            unlockedTraits.forEach { trait ->
                Surface(
                    color = NoirCharcoal,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, BrassAmber.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = trait.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = BrassAmber
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = trait.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentIvory
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InterrogationPanel(
    suspect: SuspectDefinition,
    currentNode: DialogueNode,
    lastEvidenceReaction: PresentEvidenceResult?,
    showEvidencePicker: Boolean,
    collectedEvidence: List<EvidenceDefinition>,
    uvInspectedEvidenceIds: Set<String>,
    isChoiceAvailable: (DialogueChoice) -> Boolean,
    onChooseDialogue: (DialogueChoice) -> Unit,
    onResetDialogue: () -> Unit,
    onToggleEvidencePicker: () -> Unit,
    onPresentEvidence: (String) -> Unit
) {
    Surface(
        color = NoirElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MoonlightBlue.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("interview_box")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.QuestionAnswer, null, tint = MoonlightBlue, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Talking to ${suspect.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MoonlightBlue
                    )
                }
                Surface(
                    color = NoirCharcoal,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NoirOutline)
                ) {
                    Text(
                        text = lastEvidenceReaction?.moodTag ?: currentNode.moodTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (lastEvidenceReaction?.alibiBroken == true) CrimsonClue else BrassAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = "\"${lastEvidenceReaction?.reactionText ?: currentNode.text}\"",
                style = MaterialTheme.typography.bodyLarge,
                color = ParchmentIvory
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                currentNode.choices.forEach { choice ->
                    val available = isChoiceAvailable(choice)
                    OutlinedButton(
                        onClick = { onChooseDialogue(choice) },
                        enabled = available,
                        border = BorderStroke(
                            1.dp,
                            if (available) BrassAmber.copy(alpha = 0.65f) else NoirOutline.copy(alpha = 0.4f)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = ParchmentIvory,
                            disabledContentColor = FogSilver.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dialogue_choice_${choice.id}")
                    ) {
                        Text(
                            text = if (available) choice.label else "${choice.label} (Need Clue)",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onToggleEvidencePicker,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassAmber,
                        contentColor = NoirObsidian
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("present_evidence_button")
                ) {
                    Icon(Icons.Default.Gavel, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (showEvidencePicker) "Hide Evidence" else "Show Evidence",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (lastEvidenceReaction != null || currentNode.id != suspect.rootDialogueNodeId) {
                    OutlinedButton(
                        onClick = onResetDialogue,
                        border = BorderStroke(1.dp, NoirOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FogSilver),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Questions")
                    }
                }
            }

            AnimatedVisibility(visible = showEvidencePicker) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text(
                        text = "Choose evidence to show:",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassAmber
                    )
                    if (collectedEvidence.isEmpty()) {
                        Text(
                            text = "Find clues in the room first.",
                            style = MaterialTheme.typography.bodySmall,
                            color = FogSilver
                        )
                    } else {
                        val ordered = collectedEvidence.sortedBy { it.isUsableItem }
                        ordered.forEach { ev ->
                            Surface(
                                color = NoirCharcoal,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NoirOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPresentEvidence(ev.id) }
                                .testTag("present_ev_${ev.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtifactThumbnailCanvas(
                                    visualType = ev.visualType,
                                    uvVerified = ev.id in uvInspectedEvidenceIds && ev.uvSecretText != null,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (ev.isUsableItem) "${ev.name} · Usable Item" else ev.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ParchmentIvory
                                    )
                                    Text(
                                        text = ev.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = FogSilver,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "Show",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrassAmber
                                )
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}
