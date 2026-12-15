package com.example

import com.example.core.engine.CaseEngine
import com.example.core.engine.DeductionResult
import com.example.core.engine.HotspotInteractionResult
import com.example.core.model.DialogueTranscriptEntry
import com.example.data.cases.Case01MidnightSonataData
import com.example.data.local.CaseSaveDao
import com.example.data.local.CaseSaveEntity
import com.example.data.local.SaveRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    private class FakeCaseSaveDao : CaseSaveDao {
        private val store = MutableStateFlow<Map<String, CaseSaveEntity>>(emptyMap())

        override fun observeAllSaves(): Flow<List<CaseSaveEntity>> =
            store.map { it.values.sortedByDescending { e -> e.lastUpdatedEpochMs } }

        override fun observeSave(caseId: String): Flow<CaseSaveEntity?> =
            store.map { it[caseId] }

        override suspend fun getSaveOnce(caseId: String): CaseSaveEntity? = store.value[caseId]

        override suspend fun upsertSave(entity: CaseSaveEntity) {
            store.value = store.value + (entity.caseId to entity)
        }

        override suspend fun deleteSave(caseId: String) {
            store.value = store.value - caseId
        }
    }

    @Test
    fun `full case progression unlocks study safe and solves case`() {
        val engine = CaseEngine()
        val caseDef = Case01MidnightSonataData.definition
        var state = engine.createInitialState(caseDef)

        val livingRoom = caseDef.locations.first { it.id == "loc_living_room" }
        val studyDoor = livingRoom.hotspots.first { it.id == "hs_study_door" }

        // Study door initially locked without Iron Study Key
        val lockedDoorResult = engine.interactWithHotspot(caseDef, state, studyDoor)
        assertTrue(lockedDoorResult is HotspotInteractionResult.LockedByEvidence)

        // Collect Brass Key from Gramophone
        val gramophone = livingRoom.hotspots.first { it.id == "hs_gramophone" }
        val gramResult = engine.interactWithHotspot(caseDef, state, gramophone) as HotspotInteractionResult.Inspected
        state = gramResult.updatedState
        assertTrue("ev_brass_key" in state.collectedEvidenceIds)

        // Unlock Desk Drawer to obtain Provenance Ledger & Study Key
        val deskDrawer = livingRoom.hotspots.first { it.id == "hs_desk_drawer" }
        val drawerResult = engine.interactWithHotspot(caseDef, state, deskDrawer) as HotspotInteractionResult.Inspected
        state = drawerResult.updatedState
        assertTrue("ev_study_key" in state.collectedEvidenceIds)
        assertTrue("loc_study_balcony" in state.unlockedLocationIds)

        // Navigate to Study & crack Wall Safe 1142
        state = engine.navigateToLocation(caseDef, state, "loc_study_balcony")
        assertEquals("loc_study_balcony", state.currentLocationId)

        val studyLoc = caseDef.locations.first { it.id == "loc_study_balcony" }
        val wallSafe = studyLoc.hotspots.first { it.id == "hs_wall_safe" }
        assertTrue(engine.interactWithHotspot(caseDef, state, wallSafe) is HotspotInteractionResult.RequiresSafeCode)
        assertEquals(null, engine.tryUnlockSafe(caseDef, state, wallSafe, "0000"))

        val cracked = engine.tryUnlockSafe(caseDef, state, wallSafe, "1142") as HotspotInteractionResult.Inspected
        state = cracked.updatedState
        assertTrue("ev_police_affidavit" in state.collectedEvidenceIds)

        // Collect remaining evidence up to at least 8 items
        listOf("hs_desk_blotter", "hs_wine_glass", "hs_telephone", "hs_side_table").forEach { hsId ->
            val hs = livingRoom.hotspots.first { it.id == hsId }
            state = (engine.interactWithHotspot(caseDef, state, hs) as HotspotInteractionResult.Inspected).updatedState
        }
        val balconyAshtray = studyLoc.hotspots.first { it.id == "hs_balcony_ashtray" }
        state = (engine.interactWithHotspot(caseDef, state, balconyAshtray) as HotspotInteractionResult.Inspected).updatedState

        assertTrue(state.collectedEvidenceIds.size >= 8)
        assertTrue("suspect_marcus" in state.unlockedSuspectIds)

        // Present Turkish Cigarette to Marcus Thorne -> breaks alibi
        val marcus = caseDef.suspects.first { it.id == "suspect_marcus" }
        val confront = engine.presentEvidenceToSuspect(caseDef, state, marcus, "ev_turkish_cigarette")
        state = confront.updatedState
        assertTrue(confront.alibiBroken)
        assertTrue("suspect_marcus" in state.brokenAlibiSuspectIds)

        // Solve Case
        val deduction = engine.evaluateDeduction(
            caseDef = caseDef,
            state = state,
            culpritId = "suspect_marcus",
            motiveId = "motive_forgery",
            keyEvidenceId = "ev_turkish_cigarette"
        )
        assertTrue(deduction is DeductionResult.Solved)
        assertFalse(state.isCaseSolved)
        assertTrue((deduction as DeductionResult.Solved).updatedState.isCaseSolved)
    }

    @Test
    fun `saveRepository serializes and restores progress state`() = runTest {
        val repo = SaveRepository(FakeCaseSaveDao())
        val engine = CaseEngine()
        val caseDef = Case01MidnightSonataData.definition

        var state = engine.createInitialState(caseDef)
        val livingRoom = caseDef.locations.first { it.id == "loc_living_room" }
        val watchHs = livingRoom.hotspots.first { it.id == "hs_side_table" }
        state = (engine.interactWithHotspot(caseDef, state, watchHs) as HotspotInteractionResult.Inspected).updatedState

        repo.saveProgress(state, "Living Room", 25)
        val restored = repo.loadProgress(caseDef.id)
        assertNotNull(restored)
        assertEquals(state.collectedEvidenceIds, restored!!.collectedEvidenceIds)
        assertTrue("ev_shattered_watch" in restored.collectedEvidenceIds)
        assertEquals(state.currentLocationId, restored.currentLocationId)
    }

    @Test
    fun `legacy v1 save json deserializes cleanly with new fields defaulted`() = runTest {
        val dao = FakeCaseSaveDao()
        val legacyV1Json = """
            {
              "caseId": "case_01_midnight_sonata",
              "currentLocationId": "loc_study_balcony",
              "unlockedLocationIds": ["loc_living_room", "loc_study_balcony"],
              "inspectedHotspotIds": ["hs_gramophone", "hs_desk_drawer", "hs_wall_safe"],
              "unlockedHotspotIds": ["hs_gramophone", "hs_desk_drawer", "hs_wall_safe"],
              "uvExaminedHotspotIds": ["hs_balcony_ashtray"],
              "collectedEvidenceIds": ["ev_brass_key", "ev_study_key", "ev_police_affidavit"],
              "uvInspectedEvidenceIds": ["ev_uv_photograph"],
              "unlockedSuspectIds": ["suspect_elena", "suspect_marcus"],
              "brokenAlibiSuspectIds": ["suspect_marcus"],
              "unlockedJournalEntryIds": ["j_01", "j_02"],
              "dialogueFlags": ["flag_ledger_found"],
              "visitedDialogueNodeIds": ["elena_root", "marcus_root"],
              "isCaseSolved": false,
              "lastUpdatedEpochMs": 1734180000000
            }
        """.trimIndent()

        dao.upsertSave(
            CaseSaveEntity(
                caseId = "case_01_midnight_sonata",
                progressJson = legacyV1Json,
                currentLocationName = "Study",
                evidenceCount = 3,
                percentComplete = 40,
                isSolved = false,
                lastUpdatedEpochMs = 1734180000000L
            )
        )

        val repo = SaveRepository(dao)
        val restored = repo.loadProgress("case_01_midnight_sonata")
        assertNotNull(restored)
        restored!!

        // Verify all v1 fields preserved
        assertEquals("case_01_midnight_sonata", restored.caseId)
        assertEquals("loc_study_balcony", restored.currentLocationId)
        assertEquals(setOf("loc_living_room", "loc_study_balcony"), restored.unlockedLocationIds)
        assertEquals(setOf("hs_gramophone", "hs_desk_drawer", "hs_wall_safe"), restored.inspectedHotspotIds)
        assertEquals(listOf("ev_brass_key", "ev_study_key", "ev_police_affidavit"), restored.collectedEvidenceIds)
        assertEquals(setOf("suspect_marcus"), restored.brokenAlibiSuspectIds)
        assertEquals(setOf("flag_ledger_found"), restored.dialogueFlags)
        assertFalse(restored.isCaseSolved)
        assertNull(restored.solvedCulpritId)
        assertEquals(1734180000000L, restored.lastUpdatedEpochMs)

        // Verify all new P0 fields defaulted cleanly
        assertNull(restored.equippedItemId)
        assertTrue(restored.combinedRecipeIds.isEmpty())
        assertTrue(restored.consumedItemIds.isEmpty())
        assertTrue(restored.rotatedEvidenceIds.isEmpty())
        assertTrue(restored.revealedHintLevels.isEmpty())
        assertTrue(restored.currentDialogueNodeBySuspect.isEmpty())
        assertTrue(restored.dialogueTranscript.isEmpty())
    }

    @Test
    fun `minimal legacy v1 save json defaults all optional v1 and new fields`() = runTest {
        val dao = FakeCaseSaveDao()
        val minimalV1Json = """
            {
              "caseId": "case_01_midnight_sonata",
              "currentLocationId": "loc_living_room",
              "solvedCulpritId": null
            }
        """.trimIndent()

        dao.upsertSave(
            CaseSaveEntity(
                caseId = "case_01_midnight_sonata",
                progressJson = minimalV1Json,
                currentLocationName = "Living Room",
                evidenceCount = 0,
                percentComplete = 0,
                isSolved = false,
                lastUpdatedEpochMs = 1734180000000L
            )
        )

        val repo = SaveRepository(dao)
        val restored = repo.loadProgress("case_01_midnight_sonata")
        assertNotNull(restored)
        restored!!

        assertEquals("loc_living_room", restored.currentLocationId)
        assertTrue(restored.unlockedLocationIds.isEmpty())
        assertTrue(restored.collectedEvidenceIds.isEmpty())
        assertNull(restored.equippedItemId)
        assertTrue(restored.revealedHintLevels.isEmpty())
        assertTrue(restored.currentDialogueNodeBySuspect.isEmpty())
        assertTrue(restored.dialogueTranscript.isEmpty())
    }

    @Test
    fun `saveRepository roundtrips new forward-compatible fields`() = runTest {
        val repo = SaveRepository(FakeCaseSaveDao())
        val engine = CaseEngine()
        val caseDef = Case01MidnightSonataData.definition

        val extendedState = engine.createInitialState(caseDef).copy(
            equippedItemId = "ev_brass_key",
            combinedRecipeIds = setOf("recipe_uv_filter"),
            consumedItemIds = setOf("ev_spare_bulb"),
            rotatedEvidenceIds = setOf("ev_concert_program"),
            revealedHintLevels = mapOf("lead_wall_safe" to 2),
            currentDialogueNodeBySuspect = mapOf("suspect_elena" to "elena_piano"),
            dialogueTranscript = listOf(
                DialogueTranscriptEntry(
                    suspectId = "suspect_elena",
                    speakerName = "Elena Vance",
                    text = "I was rehearsing downstairs until midnight.",
                    moodTag = "Composed",
                    timestampEpochMs = 1734180000123L
                )
            )
        )

        repo.saveProgress(extendedState, "Living Room", 10)
        val restored = repo.loadProgress(caseDef.id)
        assertNotNull(restored)
        assertEquals(extendedState, restored)
    }

    @Test
    fun `all 13 Apartment 4B evidence items have unique artwork usable distinction and UV inspection`() {
        val engine = CaseEngine()
        val caseDef = Case01MidnightSonataData.definition
        var state = engine.createInitialState(caseDef)

        assertEquals(13, caseDef.evidenceCatalog.size)
        // Every evidence item has a distinct visual type (no repeated placeholder art)
        assertEquals(13, caseDef.evidenceCatalog.map { it.visualType }.distinct().size)

        // Check distinction between usable inventory items and evidence records
        val usableItems = caseDef.evidenceCatalog.filter { it.isUsableItem }
        val evidenceRecords = caseDef.evidenceCatalog.filterNot { it.isUsableItem }
        assertEquals(setOf("ev_brass_key", "ev_study_key"), usableItems.map { it.id }.toSet())
        assertEquals(11, evidenceRecords.size)
        assertTrue(usableItems.all { !it.usageHint.isNullOrBlank() })

        // Verify all 5 painted 2D specimen drawables resolve cleanly
        listOf(
            com.example.core.model.ForensicVisualType.CRYSTAL_GLASS,
            com.example.core.model.ForensicVisualType.VINYL_RECORD,
            com.example.core.model.ForensicVisualType.BOOT_FOOTPRINT,
            com.example.core.model.ForensicVisualType.UV_PHOTOGRAPH,
            com.example.core.model.ForensicVisualType.TURKISH_CIGARETTE
        ).forEach { visual ->
            assertNotNull(com.example.ui.assets.SceneAssetRegistry.resolveEvidenceDrawable(visual))
        }

        // Collect all 13 items across Living Room and Private Study
        val livingRoom = caseDef.locations.first { it.id == "loc_living_room" }
        val study = caseDef.locations.first { it.id == "loc_study_balcony" }

        listOf(
            "hs_desk_blotter",
            "hs_gramophone",
            "hs_desk_drawer",
            "hs_wine_glass",
            "hs_telephone",
            "hs_side_table",
            "hs_coat_rack",
            "hs_crooked_portrait",
            "hs_study_door"
        ).forEach { hsId ->
            val hs = livingRoom.hotspots.first { it.id == hsId }
            state = (engine.interactWithHotspot(caseDef, state, hs) as HotspotInteractionResult.Inspected).updatedState
        }

        state = engine.navigateToLocation(caseDef, state, "loc_study_balcony")
        val safeHs = study.hotspots.first { it.id == "hs_wall_safe" }
        state = (engine.tryUnlockSafe(caseDef, state, safeHs, "1142") as HotspotInteractionResult.Inspected).updatedState

        listOf("hs_footprints", "hs_drafting_table", "hs_balcony_ashtray").forEach { hsId ->
            val hs = study.hotspots.first { it.id == hsId }
            state = (engine.interactWithHotspot(caseDef, state, hs) as HotspotInteractionResult.Inspected).updatedState
        }

        assertEquals(13, state.collectedEvidenceIds.size)
        caseDef.evidenceCatalog.forEach { ev ->
            assertTrue("Missing evidence ${ev.id}", ev.id in state.collectedEvidenceIds)
            if (ev.uvSecretText != null) {
                state = engine.markEvidenceUvExamined(state, ev.id)
                assertTrue("UV not recorded for ${ev.id}", ev.id in state.uvInspectedEvidenceIds)
            }
        }
    }

    @Test
    fun `victim hotspot unlocks journal entry and Case 01 timeline stays consistent`() {
        val engine = CaseEngine()
        val caseDef = Case01MidnightSonataData.definition
        var state = engine.createInitialState(caseDef)

        val livingRoom = caseDef.locations.first { it.id == "loc_living_room" }
        val victimHs = livingRoom.hotspots.first { it.id == "hs_victim_julian" }
        val victimResult = engine.interactWithHotspot(caseDef, state, victimHs) as HotspotInteractionResult.Inspected
        state = victimResult.updatedState

        assertTrue(victimResult.newlyCollectedEvidence.isEmpty())
        assertTrue("jr_victim_examined" in state.unlockedJournalEntryIds)

        // Verify unified 11:42 PM formatting and corrected phone memo
        val programEv = caseDef.evidenceCatalog.first { it.id == "ev_concert_program" }
        val memoEv = caseDef.evidenceCatalog.first { it.id == "ev_telephone_memo" }
        assertTrue(programEv.summary.contains("11:42 PM"))
        assertFalse(programEv.summary.contains("23:42"))
        assertFalse(memoEv.summary.contains("11:50 PM"))
        assertTrue(memoEv.summary.contains("11:35 PM"))
    }
}
