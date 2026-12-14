package com.example.core.engine

import com.example.core.model.CaseDefinition
import com.example.core.model.EvidenceDefinition
import com.example.core.model.GameProgressState
import com.example.core.model.HotspotCategory
import com.example.core.model.HotspotDefinition
import com.example.core.model.LocationDefinition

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

class SceneEngine(
    private val progressionEvaluator: ProgressionEvaluator = ProgressionEvaluator()
) {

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

    fun markHotspotUvExamined(state: GameProgressState, hotspotId: String): GameProgressState {
        if (hotspotId in state.uvExaminedHotspotIds) return state
        return state.copy(
            uvExaminedHotspotIds = state.uvExaminedHotspotIds + hotspotId,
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

        val evaluatedState = progressionEvaluator.evaluateDynamicUnlocks(caseDef, provisionalState)

        return HotspotInteractionResult.Inspected(
            updatedState = evaluatedState,
            newlyCollectedEvidence = newlyCollected,
            unlockedLocationName = unlockedLocationName,
            unlockedSuspectNames = unlockedSuspectNames,
            unlockedJournalCount = addedJournalCount
        )
    }
}
