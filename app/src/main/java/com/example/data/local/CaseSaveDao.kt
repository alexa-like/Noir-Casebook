package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseSaveDao {
    @Query("SELECT * FROM case_saves ORDER BY lastUpdatedEpochMs DESC")
    fun observeAllSaves(): Flow<List<CaseSaveEntity>>

    @Query("SELECT * FROM case_saves WHERE caseId = :caseId LIMIT 1")
    fun observeSave(caseId: String): Flow<CaseSaveEntity?>

    @Query("SELECT * FROM case_saves WHERE caseId = :caseId LIMIT 1")
    suspend fun getSaveOnce(caseId: String): CaseSaveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSave(entity: CaseSaveEntity)

    @Query("DELETE FROM case_saves WHERE caseId = :caseId")
    suspend fun deleteSave(caseId: String)
}
