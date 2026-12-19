package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class RegulationCategory(val displayName: String) {
    IOWA_DIA_FOOD_SAFETY("State Health & Food Safety"),
    INFECTION_CONTROL("Healthcare Infection Control (Short & Long-Term)"),
    ATTENDANCE_POLICY("Dietary Attendance & Call-In Policy"),
    DIETARY_PROCEDURES_MANUAL("Dietary Standard Operating Procedures (SOP)")
}

@Entity(tableName = "regulation_documents")
data class IowaRegulationDoc(
    @PrimaryKey
    val id: String,
    val category: RegulationCategory,
    val title: String,
    val codeReference: String, // e.g., "IAC 481-58.24(1)", "CMS F-Tag 812", "IAC 481-58.23"
    val summary: String,
    val detailedText: String,
    val auditChecklist: String, // pipe or newline separated checklist items for inspectors
    val mandatoryPrecautions: String
)
