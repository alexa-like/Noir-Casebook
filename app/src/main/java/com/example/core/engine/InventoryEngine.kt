package com.example.core.engine

import com.example.core.model.GameProgressState

class InventoryEngine {

    fun markEvidenceUvExamined(state: GameProgressState, evidenceId: String): GameProgressState {
        if (evidenceId in state.uvInspectedEvidenceIds) return state
        return state.copy(
            uvInspectedEvidenceIds = state.uvInspectedEvidenceIds + evidenceId,
            lastUpdatedEpochMs = System.currentTimeMillis()
        )
    }

    fun hasEvidence(state: GameProgressState, evidenceId: String): Boolean {
        return evidenceId in state.collectedEvidenceIds
    }
}
