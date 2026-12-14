package com.example.core.engine

import com.example.core.model.CaseDefinition
import com.example.core.model.DialogueChoice
import com.example.core.model.DialogueNode
import com.example.core.model.EvidenceDefinition
import com.example.core.model.EvidenceReaction
import com.example.core.model.GameProgressState
import com.example.core.model.HotspotCategory
import com.example.core.model.HotspotDefinition
import com.example.core.model.LocationDefinition
import com.example.core.model.SuspectDefinition
import com.example.core.model.UnlockRequirement

sealed interface HotspotInteractionResult {
    data class Inspected(
        val updatedState: GameProgressState,
        val newlyCollectedEvidence: List<EvidenceDefinition>,
        val unlockedLocationName: String?,
        val unlockedSuspectNames: List<String>,
        val unlockedJournalCount: Int
    ) : HotspotInteractionResult

    data class LockedByEvidence(
        val requiredEvidence: EvidenceDefinition?,
        val hint: String
    ) : HotspotInteractionResult

    data class RequiresSafeCode(
        val hotspot: HotspotDefinition
    ) : HotspotInteractionResult
}

data class PresentEvidenceResult(
    val updatedState: GameProgressState,
    val reactionText: String,
    val moodTag: String,
    val alibiBroken: Boolean,
    val isSpecificReaction: Boolean
)

sealed interface DeductionResult {
    data class Solved(
        val updatedState: GameProgressState,
        val closingNarrative: String
    ) : DeductionResult

    data class Incorrect(
        val feedback: String
    ) : DeductionResult

    data class InsufficientEvidence(
        val collectedCount: Int,
        val requiredCount: Int
    ) : DeductionResult
}

data class CaseCompletionSummary(
    val evidenceCollected: Int,
    val evidenceTotal: Int,
    val hotspotsInspected: Int,
    val hotspotsTotal: Int,
    val locationsUnlocked: Int,
    val locationsTotal: Int,
    val percentComplete: Int
)

class CaseEngine {

    fun createInitialState(caseDef: CaseDefinition): GameProgressState {
        val initialLocations = caseDef.locations
            .filter { it.initiallyUnlocked }
            .map { it.id }
            .toSet()
        val initialSuspects = caseDef.suspects
            .filter { it.initiallyAvailable }
            .map { it.id }
            .toSet()
        val initialJournal = caseDef.journalEntries
            .take(1)
            .map { it.id }

        return GameProgressState(
            caseId = caseDef.id,
            currentLocationId = caseDef.startingLocationId,
            unlockedLocationIds = initialLocations,
            unlockedSuspectIds = initialSuspects,
            unlockedJournalEntryIds = initialJournal,
            lastUpdatedEpochMs = System.currentTimeMillis()
        )
    }

    fun getCurrentLocation(caseDef: CaseDefinition, state: GameProgressState): LocationDefinition {
        return caseDef.locations.firstOrNull { it.id == state.currentLocationId }
            ?: caseDef.locations.first()
    }

    fun isHotspotUnlocked(hotspot: HotspotDefinition, state: GameProgressState): Boolean {
        val needsKey = hotspot.requiredEvidenceId != null
        val needsCode = hotspot.category == HotspotCategory.SAFE_KEYPAD && hotspot.safeCode != null
        if (!needsKey && !needsCode) return true
        return hotspot.id in state.unlockedHotspotIds
    }

    fun isHotspotFullyCollected(hotspot: HotspotDefinition, state: GameProgressState): Boolean {
        if (hotspot.id !in state.inspectedHotspotIds) return false
        val allEvidenceCollected = hotspot.grantsEvidenceIds.all { it in state.collectedEvidenceIds }
        val locationUnlocked = hotspot.unlocksLocationId == null || hotspot.unlocksLocationId in state.unlockedLocationIds
        return allEvidenceCollected && locationUnlocked
    }

    fun interactWithHotspot(
        caseDef: CaseDefinition,
        state: GameProgressState,
        hotspot: HotspotDefinition
    ): HotspotInteractionResult {
        if (!isHotspotUnlocked(hotspot, state)) {
            if (hotspot.category == HotspotCategory.SAFE_KEYPAD && hotspot.safeCode != null) {
                return HotspotInteractionResult.RequiresSafeCode(hotspot)
            }
            val reqId = hotspot.requiredEvidenceId
            if (reqId != null && reqId !in state.collectedEvidenceIds) {
                val requiredEvidence = caseDef.evidenceCatalog.firstOrNull { it.id == reqId }
                return HotspotInteractionResult.LockedByEvidence(
                    requiredEvidence = requiredEvidence,
                    hint = hotspot.lockedHint ?: "Locked. Requires a specific item to open."
                )
            }
        }

        return applyHotspotDiscovery(caseDef, state, hotspot, unlockHotspotId = true)
    }

    fun tryUnlockSafe(
        caseDef: CaseDefinition,
        state: GameProgressState,
        hotspot: HotspotDefinition,
        enteredCode: String
    ): HotspotInteractionResult? {
        val expected = hotspot.safeCode ?: return null
        if (enteredCode.trim() != expected) return null
        return applyHotspotDiscovery(caseDef, state, hotspot, unlockHotspotId = true)
    }

    private fun applyHotspotDiscovery(
        caseDef: CaseDefinition,
        state: GameProgressState,
        hotspot: HotspotDefinition,
        unlockHotspotId: Boolean
    ): HotspotInteractionResult.Inspected {
        val newInspected = state.inspectedHotspotIds + hotspot.id
        val newUnlockedHotspots = if (unlockHotspotId) {
            state.unlockedHotspotIds + hotspot.id
        } else {
            state.unlockedHotspotIds
        }

        val newlyCollected = mutableListOf<EvidenceDefinition>()
        val updatedEvidenceIds = state.collectedEvidenceIds.toMutableList()
        for (evId in hotspot.grantsEvidenceIds) {
            if (evId !in updatedEvidenceIds) {
                updatedEvidenceIds.add(evId)
                caseDef.evidenceCatalog.firstOrNull { it.id == evId }?.let { newlyCollected.add(it) }
            }
        }

        val updatedLocations = state.unlockedLocationIds.toMutableSet()
        var unlockedLocationName: String? = null
        hotspot.unlocksLocationId?.let { locId ->
            if (locId !in updatedLocations) {
                updatedLocations.add(locId)
                unlockedLocationName = caseDef.locations.firstOrNull { it.id == locId }?.name
            }
        }

        val updatedSuspects = state.unlockedSuspectIds.toMutableSet()
        val unlockedSuspectNames = mutableListOf<String>()
        for (suspectId in hotspot.unlocksSuspectIds) {
            if (suspectId !in updatedSuspects) {
                updatedSuspects.add(suspectId)
                caseDef.suspects.firstOrNull { it.id == suspectId }?.let {
                    unlockedSuspectNames.add(it.name)
                }
            }
        }

        val updatedJournal = state.unlockedJournalEntryIds.toMutableList()
        var addedJournalCount = 0
        for (entryId in hotspot.unlocksJournalEntryIds) {
            if (entryId !in updatedJournal) {
                updatedJournal.add(entryId)
                addedJournalCount++
            }
        }

        val updatedFlags = if (hotspot.setsFlag != null) {
            state.dialogueFlags + hotspot.setsFlag
        } else {
            state.dialogueFlags
        }

        val provisionalState = state.copy(
            inspectedHotspotIds = newInspected,
            unlockedHotspotIds = newUnlockedHotspots,
            collectedEvidenceIds = updatedEvidenceIds,
            unlockedLocationIds = updatedLocations,
            unlockedSuspectIds = updatedSuspects,
            unlockedJournalEntryIds = updatedJournal,
            dialogueFlags = updatedFlags,
            lastUpdatedEpochMs = System.currentTimeMillis()
        )

        val evaluatedState = evaluateDynamicUnlocks(caseDef, provisionalState)

        return HotspotInteractionResult.Inspected(
            updatedState = evaluatedState,
            newlyCollectedEvidence = newlyCollected,
            unlockedLocationName = unlockedLocationName,
            unlockedSuspectNames = unlockedSuspectNames,
            unlockedJournalCount = addedJournalCount
        )
    }

    fun markHotspotUvExamined(state: GameProgressState, hotspotId: String): GameProgressState {
        if (hotspotId in state.uvExaminedHotspotIds) return state
        return state.copy(
            uvExaminedHotspotIds = state.uvExaminedHotspotIds + hotspotId,
            lastUpdatedEpochMs = System.currentTimeMillis()
        )
    }

    fun markEvidenceUvExamined(state: GameProgressState, evidenceId: String): GameProgressState {
        if (evidenceId in state.uvInspectedEvidenceIds) return state
        return state.copy(
            uvInspectedEvidenceIds = state.uvInspectedEvidenceIds + evidenceId,
            lastUpdatedEpochMs = System.currentTimeMillis()
        )
    }

    fun navigateToLocation(
        caseDef: CaseDefinition,
        state: GameProgressState,
        locationId: String
    ): GameProgressState {
        if (locationId !in state.unlockedLocationIds) return state
        if (caseDef.locations.none { it.id == locationId }) return state
        return state.copy(
            currentLocationId = locationId,
            lastUpdatedEpochMs = System.currentTimeMillis()
        )
    }

    fun isChoiceAvailable(choice: DialogueChoice, state: GameProgressState): Boolean {
        val hasEvidence = choice.requiredEvidenceId == null || choice.requiredEvidenceId in state.collectedEvidenceIds
        val hasFlag = choice.requiredFlag == null || choice.requiredFlag in state.dialogueFlags
        return hasEvidence && hasFlag
    }

    fun selectDialogueNode(
        caseDef: CaseDefinition,
        state: GameProgressState,
        node: DialogueNode
    ): GameProgressState {
        val updatedJournal = state.unlockedJournalEntryIds.toMutableList()
        node.unlocksJournalEntryId?.let { entryId ->
            if (entryId !in updatedJournal) updatedJournal.add(entryId)
        }
        val updatedFlags = if (node.setsFlag != null) {
            state.dialogueFlags + node.setsFlag
        } else {
            state.dialogueFlags
        }
        val provisional = state.copy(
            visitedDialogueNodeIds = state.visitedDialogueNodeIds + node.id,
            unlockedJournalEntryIds = updatedJournal,
            dialogueFlags = updatedFlags,
            lastUpdatedEpochMs = System.currentTimeMillis()
        )
        return evaluateDynamicUnlocks(caseDef, provisional)
    }

    fun presentEvidenceToSuspect(
        caseDef: CaseDefinition,
        state: GameProgressState,
        suspect: SuspectDefinition,
        evidenceId: String
    ): PresentEvidenceResult {
        val reaction: EvidenceReaction? = suspect.evidenceReactions[evidenceId]
        if (reaction == null) {
            return PresentEvidenceResult(
                updatedState = state,
                reactionText = suspect.defaultEvidenceReaction,
                moodTag = "Dismissive",
                alibiBroken = false,
                isSpecificReaction = false
            )
        }

        val updatedJournal = state.unlockedJournalEntryIds.toMutableList()
        reaction.unlocksJournalEntryId?.let { entryId ->
            if (entryId !in updatedJournal) updatedJournal.add(entryId)
        }
        val updatedFlags = if (reaction.setsFlag != null) {
            state.dialogueFlags + reaction.setsFlag
        } else {
            state.dialogueFlags
        }
        val updatedBroken = if (reaction.breaksAlibi) {
            state.brokenAlibiSuspectIds + suspect.id
        } else {
            state.brokenAlibiSuspectIds
        }

        val provisional = state.copy(
            unlockedJournalEntryIds = updatedJournal,
            dialogueFlags = updatedFlags,
            brokenAlibiSuspectIds = updatedBroken,
            lastUpdatedEpochMs = System.currentTimeMillis()
        )
        val evaluated = evaluateDynamicUnlocks(caseDef, provisional)

        return PresentEvidenceResult(
            updatedState = evaluated,
            reactionText = reaction.responseText,
            moodTag = reaction.moodTag,
            alibiBroken = reaction.breaksAlibi,
            isSpecificReaction = true
        )
    }

    fun evaluateDeduction(
        caseDef: CaseDefinition,
        state: GameProgressState,
        culpritId: String,
        motiveId: String,
        keyEvidenceId: String
    ): DeductionResult {
        val puzzle = caseDef.deductionPuzzle
        if (state.collectedEvidenceIds.size < puzzle.minEvidenceRequired) {
            return DeductionResult.InsufficientEvidence(
                collectedCount = state.collectedEvidenceIds.size,
                requiredCount = puzzle.minEvidenceRequired
            )
        }

        val culpritCorrect = culpritId == puzzle.correctCulpritId
        val motiveCorrect = motiveId == puzzle.correctMotiveId
        val evidenceCorrect = keyEvidenceId == puzzle.correctKeyEvidenceId

        return if (culpritCorrect && motiveCorrect && evidenceCorrect) {
            val solvedState = state.copy(
                isCaseSolved = true,
                solvedCulpritId = culpritId,
                lastUpdatedEpochMs = System.currentTimeMillis()
            )
            DeductionResult.Solved(
                updatedState = solvedState,
                closingNarrative = puzzle.closingNarrative
            )
        } else {
            val mismatchCount = listOf(culpritCorrect, motiveCorrect, evidenceCorrect).count { !it }
            val hint = when {
                !culpritCorrect -> "Your accused culprit doesn't align with the physical footprints, alibi timeline, and motive in the ledger."
                !motiveCorrect -> "You have the right suspect, but review the financial documents and safe affidavit to establish the true motive."
                else -> "Culprit and motive match, but select the decisive physical or sworn evidence that proves their guilt beyond doubt ($mismatchCount detail off)."
            }
            DeductionResult.Incorrect(hint)
        }
    }

    fun computeCompletion(caseDef: CaseDefinition, state: GameProgressState): CaseCompletionSummary {
        val totalEvidence = caseDef.evidenceCatalog.size
        val totalHotspots = caseDef.locations.sumOf { it.hotspots.size }
        val totalLocations = caseDef.locations.size
        val evidenceCollected = state.collectedEvidenceIds.size
        val hotspotsInspected = state.inspectedHotspotIds.size
        val locationsUnlocked = state.unlockedLocationIds.size

        val totalPoints = (totalEvidence + totalHotspots + totalLocations).coerceAtLeast(1)
        val earnedPoints = evidenceCollected + hotspotsInspected + locationsUnlocked
        val pct = ((earnedPoints.toFloat() / totalPoints.toFloat()) * 100f).toInt().coerceIn(0, 100)

        return CaseCompletionSummary(
            evidenceCollected = evidenceCollected,
            evidenceTotal = totalEvidence,
            hotspotsInspected = hotspotsInspected,
            hotspotsTotal = totalHotspots,
            locationsUnlocked = locationsUnlocked,
            locationsTotal = totalLocations,
            percentComplete = if (state.isCaseSolved) 100 else pct
        )
    }

    private fun evaluateDynamicUnlocks(
        caseDef: CaseDefinition,
        state: GameProgressState
    ): GameProgressState {
        val unlockedSuspects = state.unlockedSuspectIds.toMutableSet()
        for (suspect in caseDef.suspects) {
            if (suspect.id !in unlockedSuspects && isRequirementMet(suspect.unlockRequirement, state)) {
                unlockedSuspects.add(suspect.id)
            }
        }
        val unlockedLocations = state.unlockedLocationIds.toMutableSet()
        for (location in caseDef.locations) {
            if (location.id !in unlockedLocations && isRequirementMet(location.unlockRequirement, state)) {
                unlockedLocations.add(location.id)
            }
        }
        return state.copy(
            unlockedSuspectIds = unlockedSuspects,
            unlockedLocationIds = unlockedLocations
        )
    }

    private fun isRequirementMet(req: UnlockRequirement?, state: GameProgressState): Boolean {
        if (req == null) return false
        val evOk = req.requiredEvidenceId == null || req.requiredEvidenceId in state.collectedEvidenceIds
        val hsOk = req.requiredHotspotIds.all { it in state.inspectedHotspotIds }
        val flagOk = req.requiredFlags.all { it in state.dialogueFlags }
        return evOk && hsOk && flagOk
    }
}
