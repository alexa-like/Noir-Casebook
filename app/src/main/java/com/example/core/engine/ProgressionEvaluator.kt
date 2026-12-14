package com.example.core.engine

import com.example.core.model.CaseDefinition
import com.example.core.model.GameProgressState
import com.example.core.model.UnlockRequirement

data class CaseCompletionSummary(
    val evidenceCollected: Int,
    val evidenceTotal: Int,
    val hotspotsInspected: Int,
    val hotspotsTotal: Int,
    val locationsUnlocked: Int,
    val locationsTotal: Int,
    val percentComplete: Int
)

class ProgressionEvaluator {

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

    fun evaluateDynamicUnlocks(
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

    fun isRequirementMet(req: UnlockRequirement?, state: GameProgressState): Boolean {
        if (req == null) return false
        val evOk = req.requiredEvidenceId == null || req.requiredEvidenceId in state.collectedEvidenceIds
        val hsOk = req.requiredHotspotIds.all { it in state.inspectedHotspotIds }
        val flagOk = req.requiredFlags.all { it in state.dialogueFlags }
        return evOk && hsOk && flagOk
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
}
