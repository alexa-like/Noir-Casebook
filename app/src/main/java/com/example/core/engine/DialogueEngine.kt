package com.example.core.engine

import com.example.core.model.CaseDefinition
import com.example.core.model.DialogueChoice
import com.example.core.model.DialogueNode
import com.example.core.model.EvidenceReaction
import com.example.core.model.GameProgressState
import com.example.core.model.SuspectDefinition

data class PresentEvidenceResult(
    val updatedState: GameProgressState,
    val reactionText: String,
    val moodTag: String,
    val alibiBroken: Boolean,
    val isSpecificReaction: Boolean
)

class DialogueEngine(
    private val progressionEvaluator: ProgressionEvaluator = ProgressionEvaluator()
) {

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
        return progressionEvaluator.evaluateDynamicUnlocks(caseDef, provisional)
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
        val evaluated = progressionEvaluator.evaluateDynamicUnlocks(caseDef, provisional)

        return PresentEvidenceResult(
            updatedState = evaluated,
            reactionText = reaction.responseText,
            moodTag = reaction.moodTag,
            alibiBroken = reaction.breaksAlibi,
            isSpecificReaction = true
        )
    }
}
