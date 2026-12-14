package com.example

import com.example.core.engine.CaseEngine
import com.example.core.engine.DeductionResult
import com.example.core.engine.HotspotInteractionResult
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
}
