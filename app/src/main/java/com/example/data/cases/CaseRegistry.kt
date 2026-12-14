package com.example.data.cases

import com.example.core.model.CaseDefinition

object CaseRegistry {
    val allCases: List<CaseDefinition> = listOf(
        Case01MidnightSonataData.definition
    )

    fun getCaseById(caseId: String): CaseDefinition {
        return allCases.firstOrNull { it.id == caseId } ?: allCases.first()
    }
}
