package com.example.core.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DialogueTranscriptEntry(
    val suspectId: String,
    val speakerName: String,
    val text: String,
    val moodTag: String = "",
    val timestampEpochMs: Long = 0L
)

@JsonClass(generateAdapter = true)
data class GameProgressState(
    val caseId: String,
    val currentLocationId: String,
    val unlockedLocationIds: Set<String> = emptySet(),
    val inspectedHotspotIds: Set<String> = emptySet(),
    val unlockedHotspotIds: Set<String> = emptySet(),
    val uvExaminedHotspotIds: Set<String> = emptySet(),
    val collectedEvidenceIds: List<String> = emptyList(),
    val uvInspectedEvidenceIds: Set<String> = emptySet(),
    val unlockedSuspectIds: Set<String> = emptySet(),
    val brokenAlibiSuspectIds: Set<String> = emptySet(),
    val unlockedJournalEntryIds: List<String> = emptyList(),
    val dialogueFlags: Set<String> = emptySet(),
    val visitedDialogueNodeIds: Set<String> = emptySet(),
    val isCaseSolved: Boolean = false,
    val solvedCulpritId: String? = null,
    val lastUpdatedEpochMs: Long = System.currentTimeMillis(),
    // Forward-compatible fields for inventory, progressive hints, and dialogue persistence
    val equippedItemId: String? = null,
    val combinedRecipeIds: Set<String> = emptySet(),
    val consumedItemIds: Set<String> = emptySet(),
    val rotatedEvidenceIds: Set<String> = emptySet(),
    val revealedHintLevels: Map<String, Int> = emptyMap(),
    val currentDialogueNodeBySuspect: Map<String, String> = emptyMap(),
    val dialogueTranscript: List<DialogueTranscriptEntry> = emptyList()
)
