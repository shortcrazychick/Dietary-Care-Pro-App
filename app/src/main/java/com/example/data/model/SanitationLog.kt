package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SanitationStatus {
    PASSED,
    FAILED,
    CORRECTED_RETESTED
}

@Entity(tableName = "sanitation_logs")
data class SanitationLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val sanitizerType: String, // "Quaternary Ammonium (Quat)", "Chlorine (Bleach)"
    val stationLocation: String, // "3-Compartment Sink", "Cook Line Prep Bucket", "Tray Line Sanitizer", "Dish Room Station"
    val ppmLevel: Int,
    val targetMinPpm: Int,
    val targetMaxPpm: Int,
    val waterTempF: Double = 75.0,
    val isCompliant: Boolean,
    val correctiveAction: String? = null,
    val status: SanitationStatus = if (isCompliant) {
        SanitationStatus.PASSED
    } else if (!correctiveAction.isNullOrBlank()) {
        SanitationStatus.CORRECTED_RETESTED
    } else {
        SanitationStatus.FAILED
    },
    val loggedByStaffName: String,
    val loggedByStaffId: String,
    val shiftPeriod: String = "Morning Shift"
) {
    // User association aliases
    val loggedByEmployeeName: String get() = loggedByStaffName
    val loggedByEmployeeId: String get() = loggedByStaffId
}
