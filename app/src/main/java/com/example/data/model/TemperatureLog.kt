package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TempLogType {
    REFRIGERATOR,
    FREEZER,
    COOKING_CCP,
    HOT_HOLDING,
    COLD_HOLDING
}

enum class TemperatureStatus {
    COMPLIANT,
    OUT_OF_RANGE_CORRECTED,
    OUT_OF_RANGE_CRITICAL
}

@Entity(tableName = "temperature_logs")
data class TemperatureLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val logType: TempLogType,
    val itemOrUnitName: String,
    val temperatureF: Double,
    val safeMinF: Double?,
    val safeMaxF: Double?,
    val isOutOfRange: Boolean,
    val correctiveAction: String? = null,
    val status: TemperatureStatus = if (!isOutOfRange) {
        TemperatureStatus.COMPLIANT
    } else if (!correctiveAction.isNullOrBlank()) {
        TemperatureStatus.OUT_OF_RANGE_CORRECTED
    } else {
        TemperatureStatus.OUT_OF_RANGE_CRITICAL
    },
    val loggedByStaffName: String,
    val loggedByStaffId: String,
    val mealOrShiftPeriod: String
) {
    // User association aliases
    val loggedByEmployeeName: String get() = loggedByStaffName
    val loggedByEmployeeId: String get() = loggedByStaffId
}

// Backward-compatible alias
typealias TempLog = TemperatureLog
