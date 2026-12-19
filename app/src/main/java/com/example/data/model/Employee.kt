package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EmployeeStatus {
    ACTIVE,
    ON_LEAVE,
    OFF_DUTY
}

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey
    val id: String,
    val name: String,
    val role: UserRole, // MANAGER, EMPLOYEE
    val title: String,
    val pin: String,
    val password: String = "",
    val avatarId: String = "avatar_1",
    val facilityName: String = "[enter facility name here]",
    val phone: String = "",
    val email: String = "dietary@cresthealth.org",
    val address: String = "",
    val credentials: String = "",
    val education: String = "",
    val hireDate: String = "2023-04-12",
    val createdAtTimestamp: Long = System.currentTimeMillis(),
    val status: EmployeeStatus = EmployeeStatus.ACTIVE,
    val certifications: String = "",
    val shiftPreference: String = "Morning Tray Line & Prep (6:00 AM - 2:30 PM)",
    val weeklyScheduleSummary: String = "Mon-Fri: 6:00 AM - 2:30 PM (Sat/Sun Rotational)",
    val completedWebinarCount: Int = 3
) {
    fun formattedTitleWithCredentials(): String {
        val cleanTitle = title.trim()
        val cleanCreds = credentials.trim()
        return when {
            cleanTitle.isEmpty() -> cleanCreds
            cleanCreds.isEmpty() -> cleanTitle
            else -> "$cleanTitle, $cleanCreds"
        }
    }
}

// Backward-compatible alias for existing codebase
typealias UserAccount = Employee
