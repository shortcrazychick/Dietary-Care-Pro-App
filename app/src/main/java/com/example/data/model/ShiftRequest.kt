package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ShiftRequestType {
    TIME_OFF,
    OPEN_SHIFT_PICKUP,
    SHIFT_SWAP
}

enum class RequestStatus {
    PENDING,
    APPROVED,
    DENIED
}

@Entity(tableName = "shift_requests")
data class ShiftRequest(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val requestType: ShiftRequestType,
    val staffId: String,
    val staffName: String,
    val staffRoleTitle: String,
    val targetDate: String, // e.g. "Nov 15, 2026"
    val shiftDetails: String, // e.g. "Dinner Tray Line (4:00 PM - 8:00 PM)" or "Full Day PTO"
    val reasonOrNotes: String,
    val status: RequestStatus = RequestStatus.PENDING,
    val managerNotes: String? = null,
    val reviewedByManagerName: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "open_shifts")
data class OpenShift(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val roleTitle: String, // "Dietary Aide", "Lead Cook", "Dishwasher"
    val date: String,
    val hours: String,
    val station: String, // "Tray Line & Dish Machine", "Prep & Batch Cook"
    val urgency: String = "Normal", // "Normal", "Urgent - Short Staffed"
    val incentiveBonus: String? = null, // e.g. "+$2.50/hr Weekend Differential"
    val isClaimed: Boolean = false,
    val claimedByStaffName: String? = null,
    val claimedByStaffId: String? = null
)
