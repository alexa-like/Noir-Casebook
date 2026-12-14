package com.example.data.local

import com.example.core.model.GameProgressState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

class SaveRepository(
    private val dao: CaseSaveDao
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val progressAdapter = moshi.adapter(GameProgressState::class.java)

    val allSaves: Flow<List<CaseSaveEntity>> = dao.observeAllSaves()

    fun observeCaseSave(caseId: String): Flow<CaseSaveEntity?> = dao.observeSave(caseId)

    suspend fun loadProgress(caseId: String): GameProgressState? {
        val entity = dao.getSaveOnce(caseId) ?: return null
        return runCatching { progressAdapter.fromJson(entity.progressJson) }.getOrNull()
    }

    suspend fun saveProgress(
        state: GameProgressState,
        currentLocationName: String,
        percentComplete: Int
    ) {
        val json = progressAdapter.toJson(state)
        val entity = CaseSaveEntity(
            caseId = state.caseId,
            progressJson = json,
            currentLocationName = currentLocationName,
            evidenceCount = state.collectedEvidenceIds.size,
            percentComplete = percentComplete,
            isSolved = state.isCaseSolved,
            lastUpdatedEpochMs = state.lastUpdatedEpochMs
        )
        dao.upsertSave(entity)
    }

    suspend fun deleteProgress(caseId: String) {
        dao.deleteSave(caseId)
    }
}
