package com.example.core.model

data class NormalizedPoint(
    val x: Float,
    val y: Float
)

data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    fun contains(nx: Float, ny: Float): Boolean =
        nx in left..right && ny in top..bottom

    val center: NormalizedPoint
        get() = NormalizedPoint((left + right) / 2f, (top + bottom) / 2f)
}

enum class AmbientMood {
    RAINY_LAMPLIGHT,
    STUDY_MOONLIGHT
}

enum class HotspotCategory {
    OBJECT,
    LOCKED_CONTAINER,
    SAFE_KEYPAD,
    DOORWAY,
    FORENSIC_TRACE
}

enum class HotspotOverlayStyle {
    BRASS_PULSE,
    FORENSIC_TRACE,
    LOCK_GLYPH,
    DOOR_ARROW
}

enum class EvidenceCategory {
    PHYSICAL,
    DOCUMENT,
    FORENSIC,
    KEY_ITEM
}

enum class ForensicVisualType {
    CONCERT_PROGRAM,
    VINYL_RECORD,
    BRASS_KEY,
    PROVENANCE_LEDGER,
    CRYSTAL_GLASS,
    SHATTERED_WATCH,
    TELEPHONE_MEMO,
    CLEANING_STUB,
    STUDY_KEY,
    WALL_SAFE,
    POLICE_AFFIDAVIT,
    BOOT_FOOTPRINT,
    UV_PHOTOGRAPH,
    TURKISH_CIGARETTE,
    COAT_RACK,
    CROOKED_PORTRAIT,
    DESK_LAMP,
    OAK_DOOR,
    VICTIM_SCENE
}

data class UnlockRequirement(
    val requiredEvidenceId: String? = null,
    val requiredHotspotIds: Set<String> = emptySet(),
    val requiredFlags: Set<String> = emptySet(),
    val hintText: String = ""
)

data class HotspotDefinition(
    val id: String,
    val title: String,
    val category: HotspotCategory,
    val normalizedBounds: NormalizedRect,
    val anchorPoint: NormalizedPoint,
    val overlayStyle: HotspotOverlayStyle,
    val forensicVisualType: ForensicVisualType,
    val initialDescription: String,
    val inspectionDetail: String,
    val uvRevealNote: String? = null,
    val requiredEvidenceId: String? = null,
    val lockedHint: String? = null,
    val safeCode: String? = null,
    val grantsEvidenceIds: List<String> = emptyList(),
    val unlocksLocationId: String? = null,
    val unlocksJournalEntryIds: List<String> = emptyList(),
    val unlocksSuspectIds: List<String> = emptyList(),
    val setsFlag: String? = null,
    val postCollectionDescription: String
)

data class LocationDefinition(
    val id: String,
    val name: String,
    val shortLabel: String,
    val zoneLabel: String,
    val description: String,
    val sceneAssetId: String,
    val ambientMood: AmbientMood,
    val initiallyUnlocked: Boolean,
    val unlockRequirement: UnlockRequirement? = null,
    val mapCoordinates: NormalizedPoint,
    val hotspots: List<HotspotDefinition>
)

data class EvidenceDefinition(
    val id: String,
    val code: String,
    val name: String,
    val category: EvidenceCategory,
    val summary: String,
    val forensicDetails: String,
    val uvSecretText: String? = null,
    val visualType: ForensicVisualType,
    val foundAtLocationName: String,
    val linkedSuspectId: String? = null,
    val usageHint: String? = null
) {
    val isUsableItem: Boolean
        get() = category == EvidenceCategory.KEY_ITEM
}

data class SuspectTraitDefinition(
    val id: String,
    val label: String,
    val detail: String,
    val requiredFlag: String? = null,
    val requiredEvidenceId: String? = null
)

data class DialogueChoice(
    val id: String,
    val label: String,
    val nextNodeId: String,
    val requiredEvidenceId: String? = null,
    val requiredFlag: String? = null
)

data class DialogueNode(
    val id: String,
    val speakerName: String,
    val moodTag: String,
    val text: String,
    val choices: List<DialogueChoice>,
    val unlocksJournalEntryId: String? = null,
    val setsFlag: String? = null
)

data class EvidenceReaction(
    val responseText: String,
    val moodTag: String,
    val setsFlag: String? = null,
    val unlocksJournalEntryId: String? = null,
    val breaksAlibi: Boolean = false
)

data class SuspectDefinition(
    val id: String,
    val name: String,
    val role: String,
    val age: Int,
    val portraitAssetId: String,
    val alibiSummary: String,
    val initiallyAvailable: Boolean,
    val unlockRequirement: UnlockRequirement? = null,
    val traits: List<SuspectTraitDefinition>,
    val rootDialogueNodeId: String,
    val dialogueNodes: Map<String, DialogueNode>,
    val evidenceReactions: Map<String, EvidenceReaction>,
    val defaultEvidenceReaction: String
)

data class JournalEntryDefinition(
    val id: String,
    val timestampLabel: String,
    val title: String,
    val body: String,
    val categoryTag: String
)

data class DeductionOption(
    val id: String,
    val label: String,
    val subtitle: String
)

data class DeductionPuzzleDefinition(
    val prompt: String,
    val minEvidenceRequired: Int,
    val culpritOptions: List<DeductionOption>,
    val motiveOptions: List<DeductionOption>,
    val keyEvidenceOptions: List<DeductionOption>,
    val correctCulpritId: String,
    val correctMotiveId: String,
    val correctKeyEvidenceId: String,
    val closingNarrative: String
)

data class CaseDefinition(
    val id: String,
    val caseNumber: String,
    val title: String,
    val subtitle: String,
    val synopsis: String,
    val victimName: String,
    val victimBio: String,
    val incidentTime: String,
    val startingLocationId: String,
    val locations: List<LocationDefinition>,
    val evidenceCatalog: List<EvidenceDefinition>,
    val suspects: List<SuspectDefinition>,
    val journalEntries: List<JournalEntryDefinition>,
    val deductionPuzzle: DeductionPuzzleDefinition
)
