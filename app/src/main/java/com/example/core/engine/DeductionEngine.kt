package com.example.core.engine

import com.example.core.model.CaseDefinition
import com.example.core.model.GameProgressState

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

class DeductionEngine {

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
}
