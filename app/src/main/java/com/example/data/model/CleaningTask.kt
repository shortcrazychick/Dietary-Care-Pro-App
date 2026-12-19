package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CleaningFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    AS_NEEDED
}

enum class CleaningTaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    VERIFIED_BY_MANAGER
}

@Entity(tableName = "cleaning_tasks")
data class CleaningTask(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val taskName: String,
    val area: String,
    val frequency: CleaningFrequency,
    val procedureSummary: String,
    val chemicalUsed: String,
    val isCompleted: Boolean = false,
    val status: CleaningTaskStatus = if (isCompleted) CleaningTaskStatus.COMPLETED else CleaningTaskStatus.PENDING,
    val completedAt: Long? = null,
    val completedByStaffName: String? = null,
    val completedByStaffId: String? = null,
    val assignedEmployeeId: String? = null,
    val managerSignOff: Boolean = false,
    val managerSignOffBy: String? = null,
    val managerSignOffAt: Long? = null,
    val createdAtTimestamp: Long = System.currentTimeMillis()
) {
    // User association aliases
    val completedByEmployeeName: String? get() = completedByStaffName
    val completedByEmployeeId: String? get() = completedByStaffId
}
