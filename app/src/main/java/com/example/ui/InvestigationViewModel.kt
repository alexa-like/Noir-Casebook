package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.engine.CaseCompletionSummary
import com.example.core.engine.CaseEngine
import com.example.core.engine.DeductionResult
import com.example.core.engine.HotspotInteractionResult
import com.example.core.engine.PresentEvidenceResult
import com.example.core.model.CaseDefinition
import com.example.core.model.DialogueChoice
import com.example.core.model.EvidenceDefinition
import com.example.core.model.GameProgressState
import com.example.core.model.HotspotDefinition
import com.example.data.cases.CaseRegistry
import com.example.data.local.CaseSaveEntity
import com.example.data.local.DetectiveDatabase
import com.example.data.local.SaveRepository
import com.example.ui.canvas.SceneHotspotUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveOverlay {
    NONE,
    INSPECT_HOTSPOT,
    LOCKED_HOTSPOT,
    SAFE_KEYPAD,
    EVIDENCE,
    SUSPECTS,
    JOURNAL,
    LOCATIONS
}

data class LockedHotspotUi(
    val hotspot: HotspotDefinition,
    val requiredEvidence: EvidenceDefinition?,
    val hint: String
)

data class DiscoveryBanner(
    val title: String,
    val subtitle: String,
    val id: Long = System.currentTimeMillis()
)

data class InvestigationUiState(
    val availableCases: List<CaseDefinition> = CaseRegistry.allCases,
    val savedSummaries: Map<String, CaseSaveEntity> = emptyMap(),
    val activeCase: CaseDefinition = CaseRegistry.allCases.first(),
    val progress: GameProgressState? = null,
    val completion: CaseCompletionSummary = CaseCompletionSummary(0, 13, 0, 13, 1, 2, 0),
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val selectedHotspot: HotspotDefinition? = null,
    val lockedHotspotUi: LockedHotspotUi? = null,
    val safeCodeError: String? = null,
    val selectedEvidenceId: String? = null,
    val selectedSuspectId: String? = null,
    val activeDialogueNodeId: String? = null,
    val lastEvidenceReaction: PresentEvidenceResult? = null,
    val showEvidencePickerInInterview: Boolean = false,
    val deductionError: String? = null,
    val uvModeActive: Boolean = false,
    val showClueMarkers: Boolean = true,
    val currentZoom: Float = 1.0f,
    val zoomRequestCounter: Int = 0,
    val zoomDirection: Float = 0f,
    val resetCameraCounter: Int = 0,
    val discoveryBanner: DiscoveryBanner? = null,
    val showOpeningBriefing: Boolean = false
)

class InvestigationViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val engine = CaseEngine()
    private val saveRepository: SaveRepository

    private val _uiState = MutableStateFlow(InvestigationUiState())
    val uiState: StateFlow<InvestigationUiState> = _uiState.asStateFlow()

    init {
        val db = DetectiveDatabase.getInstance(application)
        saveRepository = SaveRepository(db.caseSaveDao())

        viewModelScope.launch {
            saveRepository.allSaves.collect { entities ->
                _uiState.update { state ->
                    state.copy(savedSummaries = entities.associateBy { it.caseId })
                }
            }
        }
    }

    fun startNewCase(caseId: String, onReady: () -> Unit) {
        val caseDef = CaseRegistry.getCaseById(caseId)
        val initial = engine.createInitialState(caseDef)
        viewModelScope.launch {
            val completion = engine.computeCompletion(caseDef, initial)
            val locName = engine.getCurrentLocation(caseDef, initial).shortLabel
            saveRepository.saveProgress(initial, locName, completion.percentComplete)
            _uiState.update {
                it.copy(
                    activeCase = caseDef,
                    progress = initial,
                    completion = completion,
                    activeOverlay = ActiveOverlay.NONE,
                    selectedHotspot = null,
                    lockedHotspotUi = null,
                    selectedEvidenceId = null,
                    selectedSuspectId = caseDef.suspects.firstOrNull { s -> s.id in initial.unlockedSuspectIds }?.id,
                    activeDialogueNodeId = null,
                    lastEvidenceReaction = null,
                    deductionError = null,
                    uvModeActive = false,
                    showOpeningBriefing = true
                )
            }
            onReady()
        }
    }

    fun resumeCase(caseId: String, onReady: () -> Unit) {
        val caseDef = CaseRegistry.getCaseById(caseId)
        viewModelScope.launch {
            val loaded = saveRepository.loadProgress(caseId) ?: engine.createInitialState(caseDef)
            val completion = engine.computeCompletion(caseDef, loaded)
            _uiState.update {
                it.copy(
                    activeCase = caseDef,
                    progress = loaded,
                    completion = completion,
                    activeOverlay = ActiveOverlay.NONE,
                    selectedHotspot = null,
                    lockedHotspotUi = null,
                    selectedEvidenceId = loaded.collectedEvidenceIds.firstOrNull(),
                    selectedSuspectId = caseDef.suspects.firstOrNull { s -> s.id in loaded.unlockedSuspectIds }?.id,
                    activeDialogueNodeId = null,
                    lastEvidenceReaction = null,
                    deductionError = null,
                    uvModeActive = false,
                    showOpeningBriefing = false
                )
            }
            onReady()
        }
    }

    fun dismissOpeningBriefing() {
        _uiState.update { it.copy(showOpeningBriefing = false) }
    }

    fun resetCaseSave(caseId: String) {
        viewModelScope.launch {
            saveRepository.deleteProgress(caseId)
        }
    }

    fun getCurrentLocationHotspots(): List<SceneHotspotUiState> {
        val state = _uiState.value
        val progress = state.progress ?: return emptyList()
        val loc = engine.getCurrentLocation(state.activeCase, progress)
        return loc.hotspots.map { hs ->
            SceneHotspotUiState(
                definition = hs,
                isUnlocked = engine.isHotspotUnlocked(hs, progress),
                isInspected = hs.id in progress.inspectedHotspotIds,
                isFullyCollected = engine.isHotspotFullyCollected(hs, progress)
            )
        }
    }

    fun onHotspotTapped(hotspot: HotspotDefinition) {
        val current = _uiState.value
        val progress = current.progress ?: return
        val caseDef = current.activeCase

        when (val result = engine.interactWithHotspot(caseDef, progress, hotspot)) {
            is HotspotInteractionResult.LockedByEvidence -> {
                _uiState.update {
                    it.copy(
                        selectedHotspot = hotspot,
                        lockedHotspotUi = LockedHotspotUi(
                            hotspot = hotspot,
                            requiredEvidence = result.requiredEvidence,
                            hint = result.hint
                        ),
                        activeOverlay = ActiveOverlay.LOCKED_HOTSPOT
                    )
                }
            }

            is HotspotInteractionResult.RequiresSafeCode -> {
                _uiState.update {
                    it.copy(
                        selectedHotspot = hotspot,
                        safeCodeError = null,
                        activeOverlay = ActiveOverlay.SAFE_KEYPAD
                    )
                }
            }

            is HotspotInteractionResult.Inspected -> {
                val updated = result.updatedState
                commitProgress(caseDef, updated)
                _uiState.update {
                    it.copy(
                        selectedHotspot = hotspot,
                        uvModeActive = false,
                        activeOverlay = ActiveOverlay.INSPECT_HOTSPOT
                    )
                }
                if (result.newlyCollectedEvidence.isNotEmpty()) {
                    val names = result.newlyCollectedEvidence.joinToString(" & ") { it.name }
                    showBanner("Found Evidence", names)
                } else if (result.unlockedLocationName != null) {
                    showBanner("Room Unlocked", result.unlockedLocationName)
                }
                if (result.unlockedSuspectNames.isNotEmpty()) {
                    showBanner("New Suspect", result.unlockedSuspectNames.joinToString(", "))
                }
            }
        }
    }

    fun submitSafeCode(code: String) {
        val current = _uiState.value
        val progress = current.progress ?: return
        val hotspot = current.selectedHotspot ?: return
        val result = engine.tryUnlockSafe(current.activeCase, progress, hotspot, code)
        if (result == null) {
            _uiState.update { it.copy(safeCodeError = "Wrong code. Check your clues.") }
            return
        }
        if (result is HotspotInteractionResult.Inspected) {
            commitProgress(current.activeCase, result.updatedState)
            _uiState.update {
                it.copy(
                    safeCodeError = null,
                    uvModeActive = false,
                    activeOverlay = ActiveOverlay.INSPECT_HOTSPOT
                )
            }
            if (result.newlyCollectedEvidence.isNotEmpty()) {
                showBanner("Safe Opened", result.newlyCollectedEvidence.first().name)
            }
        }
    }

    fun toggleUvMode() {
        _uiState.update { it.copy(uvModeActive = !it.uvModeActive) }
    }

    fun onUvSweptOverHotspot(hotspotId: String) {
        val current = _uiState.value
        val progress = current.progress ?: return
        if (hotspotId !in progress.uvExaminedHotspotIds) {
            val updated = engine.markHotspotUvExamined(progress, hotspotId)
            commitProgress(current.activeCase, updated)
        }
    }

    fun onUvSweptOverEvidence(evidenceId: String) {
        val current = _uiState.value
        val progress = current.progress ?: return
        if (evidenceId !in progress.uvInspectedEvidenceIds) {
            val updated = engine.markEvidenceUvExamined(progress, evidenceId)
            commitProgress(current.activeCase, updated)
        }
    }

    fun toggleClueMarkers() {
        _uiState.update { it.copy(showClueMarkers = !it.showClueMarkers) }
    }

    fun requestZoom(delta: Float) {
        _uiState.update {
            it.copy(
                zoomRequestCounter = it.zoomRequestCounter + 1,
                zoomDirection = delta
            )
        }
    }

    fun requestResetCamera() {
        _uiState.update { it.copy(resetCameraCounter = it.resetCameraCounter + 1) }
    }

    fun onZoomChanged(scale: Float) {
        _uiState.update { it.copy(currentZoom = scale) }
    }

    fun openOverlay(overlay: ActiveOverlay) {
        _uiState.update { state ->
            val progress = state.progress
            val defaultEvidence = state.selectedEvidenceId
                ?: progress?.collectedEvidenceIds?.lastOrNull()
            val defaultSuspect = state.selectedSuspectId
                ?: state.activeCase.suspects.firstOrNull {
                    progress == null || it.id in progress.unlockedSuspectIds
                }?.id
            state.copy(
                activeOverlay = overlay,
                selectedEvidenceId = defaultEvidence,
                selectedSuspectId = defaultSuspect,
                uvModeActive = false,
                showEvidencePickerInInterview = false,
                deductionError = null
            )
        }
    }

    fun closeOverlay() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.NONE,
                selectedHotspot = null,
                lockedHotspotUi = null,
                safeCodeError = null,
                showEvidencePickerInInterview = false,
                uvModeActive = false
            )
        }
    }

    fun navigateToLocation(locationId: String) {
        val current = _uiState.value
        val progress = current.progress ?: return
        val updated = engine.navigateToLocation(current.activeCase, progress, locationId)
        if (updated.currentLocationId != progress.currentLocationId) {
            commitProgress(current.activeCase, updated)
            _uiState.update {
                it.copy(
                    activeOverlay = ActiveOverlay.NONE,
                    selectedHotspot = null,
                    resetCameraCounter = it.resetCameraCounter + 1
                )
            }
        }
    }

    fun selectEvidence(evidenceId: String) {
        _uiState.update { it.copy(selectedEvidenceId = evidenceId, uvModeActive = false) }
    }

    fun selectSuspect(suspectId: String) {
        val caseDef = _uiState.value.activeCase
        val suspect = caseDef.suspects.firstOrNull { it.id == suspectId } ?: return
        _uiState.update {
            it.copy(
                selectedSuspectId = suspectId,
                activeDialogueNodeId = suspect.rootDialogueNodeId,
                lastEvidenceReaction = null,
                showEvidencePickerInInterview = false
            )
        }
    }

    fun startOrResetInterview() {
        val current = _uiState.value
        val suspect = current.activeCase.suspects.firstOrNull { it.id == current.selectedSuspectId } ?: return
        val progress = current.progress ?: return
        val rootNode = suspect.dialogueNodes[suspect.rootDialogueNodeId]
        if (rootNode != null) {
            val updated = engine.selectDialogueNode(current.activeCase, progress, rootNode)
            commitProgress(current.activeCase, updated)
        }
        _uiState.update {
            it.copy(
                activeDialogueNodeId = suspect.rootDialogueNodeId,
                lastEvidenceReaction = null,
                showEvidencePickerInInterview = false
            )
        }
    }

    fun isDialogueChoiceAvailable(choice: DialogueChoice): Boolean {
        val progress = _uiState.value.progress ?: return false
        return engine.isChoiceAvailable(choice, progress)
    }

    fun chooseDialogueOption(choice: DialogueChoice) {
        val current = _uiState.value
        val progress = current.progress ?: return
        val suspect = current.activeCase.suspects.firstOrNull { it.id == current.selectedSuspectId } ?: return
        val nextNode = suspect.dialogueNodes[choice.nextNodeId] ?: return
        val updated = engine.selectDialogueNode(current.activeCase, progress, nextNode)
        commitProgress(current.activeCase, updated)
        _uiState.update {
            it.copy(
                activeDialogueNodeId = nextNode.id,
                lastEvidenceReaction = null,
                showEvidencePickerInInterview = false
            )
        }
    }

    fun toggleInterviewEvidencePicker() {
        _uiState.update { it.copy(showEvidencePickerInInterview = !it.showEvidencePickerInInterview) }
    }

    fun presentEvidenceToSuspect(evidenceId: String) {
        val current = _uiState.value
        val progress = current.progress ?: return
        val suspect = current.activeCase.suspects.firstOrNull { it.id == current.selectedSuspectId } ?: return
        val result = engine.presentEvidenceToSuspect(current.activeCase, progress, suspect, evidenceId)
        commitProgress(current.activeCase, result.updatedState)
        _uiState.update {
            it.copy(
                lastEvidenceReaction = result,
                showEvidencePickerInInterview = false
            )
        }
        if (result.alibiBroken) {
            showBanner("Caught in a Lie", "${suspect.name}'s story doesn't match the clues.")
        }
    }

    fun submitDeduction(culpritId: String, motiveId: String, keyEvidenceId: String) {
        val current = _uiState.value
        val progress = current.progress ?: return
        when (val result = engine.evaluateDeduction(current.activeCase, progress, culpritId, motiveId, keyEvidenceId)) {
            is DeductionResult.InsufficientEvidence -> {
                _uiState.update {
                    it.copy(
                        deductionError = "Find at least ${result.requiredCount} clues before naming the killer."
                    )
                }
            }
            is DeductionResult.Incorrect -> {
                _uiState.update { it.copy(deductionError = result.feedback) }
            }
            is DeductionResult.Solved -> {
                commitProgress(current.activeCase, result.updatedState)
                _uiState.update { it.copy(deductionError = null) }
                showBanner("Case Solved", current.activeCase.title)
            }
        }
    }

    fun saveProgressNow() {
        val current = _uiState.value
        val progress = current.progress ?: return
        commitProgress(current.activeCase, progress)
    }

    private fun commitProgress(caseDef: CaseDefinition, newProgress: GameProgressState) {
        val completion = engine.computeCompletion(caseDef, newProgress)
        val locName = engine.getCurrentLocation(caseDef, newProgress).shortLabel
        _uiState.update {
            it.copy(
                progress = newProgress,
                completion = completion
            )
        }
        viewModelScope.launch {
            saveRepository.saveProgress(newProgress, locName, completion.percentComplete)
        }
    }

    private fun showBanner(title: String, subtitle: String) {
        val banner = DiscoveryBanner(title, subtitle)
        _uiState.update { it.copy(discoveryBanner = banner) }
        viewModelScope.launch {
            delay(3200)
            _uiState.update { state ->
                if (state.discoveryBanner?.id == banner.id) {
                    state.copy(discoveryBanner = null)
                } else state
            }
        }
    }
}
