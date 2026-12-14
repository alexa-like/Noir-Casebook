package com.example.core.engine

import com.example.core.model.CaseDefinition
import com.example.core.model.DialogueChoice
import com.example.core.model.DialogueNode
import com.example.core.model.GameProgressState
import com.example.core.model.HotspotDefinition
import com.example.core.model.LocationDefinition
import com.example.core.model.SuspectDefinition

class CaseEngine(
    private val progressionEvaluator: ProgressionEvaluator = ProgressionEvaluator(),
    private val sceneEngine: SceneEngine = SceneEngine(progressionEvaluator),
    private val inventoryEngine: InventoryEngine = InventoryEngine(),
    private val dialogueEngine: DialogueEngine = DialogueEngine(progressionEvaluator),
    private val deductionEngine: DeductionEngine = DeductionEngine()
) {

    fun createInitialState(caseDef: CaseDefinition): GameProgressState =
        progressionEvaluator.createInitialState(caseDef)

    fun getCurrentLocation(caseDef: CaseDefinition, state: GameProgressState): LocationDefinition =
        sceneEngine.getCurrentLocation(caseDef, state)

    fun isHotspotUnlocked(hotspot: HotspotDefinition, state: GameProgressState): Boolean =
        sceneEngine.isHotspotUnlocked(hotspot, state)

    fun isHotspotFullyCollected(hotspot: HotspotDefinition, state: GameProgressState): Boolean =
        sceneEngine.isHotspotFullyCollected(hotspot, state)

    fun interactWithHotspot(
        caseDef: CaseDefinition,
        state: GameProgressState,
        hotspot: HotspotDefinition
    ): HotspotInteractionResult =
        sceneEngine.interactWithHotspot(caseDef, state, hotspot)

    fun tryUnlockSafe(
        caseDef: CaseDefinition,
        state: GameProgressState,
        hotspot: HotspotDefinition,
        enteredCode: String
    ): HotspotInteractionResult? =
        sceneEngine.tryUnlockSafe(caseDef, state, hotspot, enteredCode)

    fun markHotspotUvExamined(state: GameProgressState, hotspotId: String): GameProgressState =
        sceneEngine.markHotspotUvExamined(state, hotspotId)

    fun markEvidenceUvExamined(state: GameProgressState, evidenceId: String): GameProgressState =
        inventoryEngine.markEvidenceUvExamined(state, evidenceId)

    fun navigateToLocation(
        caseDef: CaseDefinition,
        state: GameProgressState,
        locationId: String
    ): GameProgressState =
        sceneEngine.navigateToLocation(caseDef, state, locationId)

    fun isChoiceAvailable(choice: DialogueChoice, state: GameProgressState): Boolean =
        dialogueEngine.isChoiceAvailable(choice, state)

    fun selectDialogueNode(
        caseDef: CaseDefinition,
        state: GameProgressState,
        node: DialogueNode
    ): GameProgressState =
        dialogueEngine.selectDialogueNode(caseDef, state, node)

    fun presentEvidenceToSuspect(
        caseDef: CaseDefinition,
        state: GameProgressState,
        suspect: SuspectDefinition,
        evidenceId: String
    ): PresentEvidenceResult =
        dialogueEngine.presentEvidenceToSuspect(caseDef, state, suspect, evidenceId)

    fun evaluateDeduction(
        caseDef: CaseDefinition,
        state: GameProgressState,
        culpritId: String,
        motiveId: String,
        keyEvidenceId: String
    ): DeductionResult =
        deductionEngine.evaluateDeduction(caseDef, state, culpritId, motiveId, keyEvidenceId)

    fun computeCompletion(caseDef: CaseDefinition, state: GameProgressState): CaseCompletionSummary =
        progressionEvaluator.computeCompletion(caseDef, state)
}
