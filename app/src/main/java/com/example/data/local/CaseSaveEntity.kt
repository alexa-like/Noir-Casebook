package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "case_saves")
data class CaseSaveEntity(
    @PrimaryKey val caseId: String,
    val progressJson: String,
    val currentLocationName: String,
    val evidenceCount: Int,
    val percentComplete: Int,
    val isSolved: Boolean,
    val lastUpdatedEpochMs: Long
)
