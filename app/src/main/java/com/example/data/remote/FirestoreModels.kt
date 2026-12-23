package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FsUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val facilityName: String = "",
    val activeRole: String = "EMPLOYEE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsTemperatureLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val logType: String = "REFRIGERATOR",
    val itemOrUnitName: String = "",
    val temperatureF: Double = 0.0,
    val safeMinF: Double? = null,
    val safeMaxF: Double? = null,
    val outOfRange: Boolean = false,
    val correctiveAction: String? = null,
    val loggedByStaffName: String = "",
    val loggedByStaffId: String = "",
    val mealOrShiftPeriod: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsSanitationLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sanitizerType: String = "",
    val stationLocation: String = "",
    val ppmLevel: Long = 0L,
    val targetMinPpm: Long = 200L,
    val targetMaxPpm: Long = 400L,
    val waterTempF: Double = 75.0,
    val compliant: Boolean = true,
    val correctiveAction: String? = null,
    val loggedByStaffName: String = "",
    val loggedByStaffId: String = "",
    val shiftPeriod: String = "Morning Shift",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsDishMachineLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val machineType: String = "",
    val washTempF: Double = 150.0,
    val rinseTempF: Double = 180.0,
    val sanitizerPpm: Long? = null,
    val pressurePsi: Long = 20L,
    val thermoLabelPassed: Boolean = true,
    val compliant: Boolean = true,
    val correctiveAction: String? = null,
    val loggedByStaffName: String = "",
    val loggedByStaffId: String = "",
    val mealService: String = "Lunch Run",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsCleaningTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val taskName: String = "",
    val area: String = "",
    val frequency: String = "DAILY",
    val procedureSummary: String = "",
    val chemicalUsed: String = "",
    val completed: Boolean = false,
    val completedByStaffName: String? = null,
    val assignedEmployeeId: String? = null,
    val managerSignOff: Boolean = false,
    val managerSignOffBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsShiftRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val requestType: String = "TIME_OFF",
    val staffId: String = "",
    val staffName: String = "",
    val staffRoleTitle: String = "",
    val targetDate: String = "",
    val shiftDetails: String = "",
    val reasonOrNotes: String = "",
    val status: String = "PENDING",
    val managerNotes: String? = null,
    val reviewedByManagerName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val channel: String = "General Kitchen",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = "",
    val messageText: String = "",
    val urgentAlert: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsTeamKudo(
    @DocumentId val id: String = "",
    val userId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: String = "",
    val recipientName: String = "",
    val badgeType: String = "TEAM_PLAYER",
    val messageText: String = "",
    val reactionHearts: Long = 0L,
    val reactionClaps: Long = 0L,
    val reactionFires: Long = 0L,
    val reactionStars: Long = 0L,
    val pinnedByManager: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsStaffMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val staffId: String = "",
    val name: String = "",
    val role: String = "EMPLOYEE",
    val title: String = "",
    val pin: String = "1234",
    val avatarId: String = "avatar_cook",
    val facilityName: String = "",
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val credentials: String? = null,
    val education: String? = null,
    val hireDate: String? = null,
    val certifications: String? = null,
    val shiftPreference: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsWorkScheduleDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val employeeId: String = "",
    val shiftsJson: String = "[]",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
