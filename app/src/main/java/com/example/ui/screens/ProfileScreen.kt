package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.WebinarTraining
import com.example.data.model.WorkScheduleItem
import com.example.ui.components.DietaryCarbonTabRow
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.StaffMasterScheduleChart
import com.example.ui.components.TealHighlightPill
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.ComplianceWarningOrange
import com.example.ui.theme.ComplianceWarningOrangeBg
import com.example.ui.theme.DietaryFlatBlackElevated
import com.example.ui.theme.DietaryNavySecondary
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun ProfileScreen(
    currentUser: UserAccount?,
    workSchedule: List<WorkScheduleItem>,
    webinars: List<WebinarTraining>,
    allUsers: List<UserAccount> = emptyList(),
    workSchedules: Map<String, List<WorkScheduleItem>> = emptyMap(),
    selectedTabIndex: Int = 0,
    onSelectTab: (Int) -> Unit = {},
    onSaveProfile: (
        name: String,
        title: String,
        phone: String,
        email: String,
        address: String,
        credentials: String,
        education: String,
        certifications: String,
        shiftPref: String,
        avatarId: String,
        facilityName: String?
    ) -> Unit,
    onAdminUpdateFacilityName: (String) -> Unit = {},
    onUpdatePin: (String) -> Unit,
    onAdminEditScheduleItem: (Int, WorkScheduleItem) -> Unit,
    onAdminEditScheduleForEmployee: ((String, Int, WorkScheduleItem) -> Unit)? = null,
    onToggleWebinar: (String) -> Unit,
    onMarkWebinarWatched: (String) -> Unit = {},
    onRecordWebinarQuizResult: (String, Int, Boolean) -> Unit = { _, _, _ -> },
    onAdminEditWebinar: (WebinarTraining) -> Unit,
    onSwitchRoleLogin: () -> Unit = {},
    onGoogleSignOut: () -> Unit = {}
) {
    val sectionTabs = listOf("Settings & Profile", "Work Schedule", "Webinars & Training")

    val isManager = currentUser?.role == UserRole.MANAGER
    var selectedScheduleEmployeeId by remember(currentUser?.id) {
        mutableStateOf(currentUser?.id ?: allUsers.firstOrNull()?.id ?: "cook_marcus")
    }
    val activeScheduleEmployee = allUsers.firstOrNull { it.id == selectedScheduleEmployeeId } ?: currentUser
    val activeScheduleList = if (isManager && workSchedules.containsKey(selectedScheduleEmployeeId)) {
        workSchedules[selectedScheduleEmployeeId] ?: emptyList()
    } else if (isManager && selectedScheduleEmployeeId != currentUser?.id) {
        workSchedules[selectedScheduleEmployeeId] ?: workSchedule
    } else {
        workSchedule
    }

    var editingScheduleIndex by remember { mutableStateOf<Int?>(null) }
    var editingScheduleItem by remember { mutableStateOf<WorkScheduleItem?>(null) }
    var editingWebinar by remember { mutableStateOf<WebinarTraining?>(null) }
    var viewingWebinarId by remember { mutableStateOf<String?>(null) }
    var startWebinarInQuiz by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen")
    ) {
        DietaryCarbonTabRow(
            tabs = sectionTabs,
            selectedIndex = selectedTabIndex.coerceIn(0, sectionTabs.lastIndex),
            onSelectTab = onSelectTab
        )

        when (selectedTabIndex.coerceIn(0, sectionTabs.lastIndex)) {
            0 -> {
                ProfileSettingsTab(
                    currentUser = currentUser,
                    onSaveProfile = onSaveProfile,
                    onAdminUpdateFacilityName = onAdminUpdateFacilityName,
                    onUpdatePin = onUpdatePin,
                    onSwitchRoleLogin = onSwitchRoleLogin,
                    onGoogleSignOut = onGoogleSignOut
                )
            }
            1 -> {
                WorkScheduleTab(
                    currentUser = activeScheduleEmployee,
                    loggedInUserId = currentUser?.id,
                    allUsers = allUsers,
                    workSchedules = workSchedules,
                    selectedEmployeeId = selectedScheduleEmployeeId,
                    onSelectEmployee = { selectedScheduleEmployeeId = it },
                    schedule = activeScheduleList,
                    isManager = isManager,
                    onEditShift = { index, item ->
                        if (isManager) {
                            editingScheduleIndex = index
                            editingScheduleItem = item
                        }
                    },
                    onEditChartCell = { emp, dayIdx, item ->
                        if (isManager) {
                            selectedScheduleEmployeeId = emp.id
                            editingScheduleIndex = dayIdx
                            editingScheduleItem = item
                        }
                    }
                )
            }
            2 -> {
                WebinarsTab(
                    webinars = webinars,
                    isManager = isManager,
                    onWatchWebinar = { web ->
                        startWebinarInQuiz = false
                        viewingWebinarId = web.id
                    },
                    onOpenQuiz = { web ->
                        startWebinarInQuiz = true
                        viewingWebinarId = web.id
                    },
                    onEditWebinar = { editingWebinar = it }
                )
            }
        }
    }

    // Modal: Admin Edit Shift Dialog
    if (editingScheduleItem != null && editingScheduleIndex != null) {
        val item = editingScheduleItem!!
        val index = editingScheduleIndex!!
        var dayInput by remember { mutableStateOf(item.dayOfWeek) }
        var dateInput by remember { mutableStateOf(item.dateLabel) }
        var timeInput by remember { mutableStateOf(item.shiftTime) }
        var stationInput by remember { mutableStateOf(item.stationArea) }
        var isOffDay by remember { mutableStateOf(item.isOff) }

        AlertDialog(
            onDismissRequest = { editingScheduleItem = null },
            title = { Text("Admin: Edit Work Schedule Shift", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = dayInput,
                        onValueChange = { dayInput = it },
                        label = { Text("Day of Week") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        label = { Text("Date (e.g. Nov 12)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = timeInput,
                        onValueChange = { timeInput = it },
                        label = { Text("Shift Hours (e.g. 5:30 AM - 2:00 PM or OFF)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = stationInput,
                        onValueChange = { stationInput = it },
                        label = { Text("Assigned Kitchen Station") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {
                                isOffDay = !isOffDay
                                if (isOffDay) {
                                    timeInput = "OFF"
                                    stationInput = "Scheduled Rest Day"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isOffDay) DietaryNavySecondary else Color.LightGray
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (isOffDay) "Status: SCHEDULED OFF" else "Set as Scheduled OFF", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = item.copy(
                            dayOfWeek = dayInput,
                            dateLabel = dateInput,
                            shiftTime = timeInput,
                            stationArea = stationInput,
                            isOff = isOffDay
                        )
                        if (onAdminEditScheduleForEmployee != null) {
                            onAdminEditScheduleForEmployee(selectedScheduleEmployeeId, index, updated)
                        } else {
                            onAdminEditScheduleItem(index, updated)
                        }
                        editingScheduleItem = null
                    }
                ) {
                    Text("Save Shift")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingScheduleItem = null }) { Text("Cancel") }
            }
        )
    }

    // Modal: Admin Edit Webinar Dialog
    if (editingWebinar != null) {
        val web = editingWebinar!!
        var titleInput by remember { mutableStateOf(web.title) }
        var providerInput by remember { mutableStateOf(web.accreditingBody) }
        var ceuInput by remember { mutableStateOf(web.ceuCredits.toString()) }
        var descInput by remember { mutableStateOf(web.description) }
        var dueInput by remember { mutableStateOf(web.dueDate) }

        AlertDialog(
            onDismissRequest = { editingWebinar = null },
            title = { Text("Admin: Edit In-Service Webinar", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Training Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = providerInput,
                        onValueChange = { providerInput = it },
                        label = { Text("Accrediting Body") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ceuInput,
                        onValueChange = { ceuInput = it },
                        label = { Text("CEU Credits (Hours)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = dueInput,
                        onValueChange = { dueInput = it },
                        label = { Text("Mandatory Due Date") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        label = { Text("Course Description") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 4
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = web.copy(
                            title = titleInput,
                            accreditingBody = providerInput,
                            ceuCredits = ceuInput.toDoubleOrNull() ?: web.ceuCredits,
                            dueDate = dueInput,
                            description = descInput
                        )
                        onAdminEditWebinar(updated)
                        editingWebinar = null
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingWebinar = null }) { Text("Cancel") }
            }
        )
    }

    // Modal: Interactive Watchable Webinar Player & Post-View Quiz
    val activeWebinar = viewingWebinarId?.let { id -> webinars.firstOrNull { it.id == id } }
    if (activeWebinar != null) {
        WebinarPlayerAndQuizDialog(
            webinar = activeWebinar,
            startInQuiz = startWebinarInQuiz,
            onDismiss = { viewingWebinarId = null },
            onMarkWatched = onMarkWebinarWatched,
            onQuizCompleted = { id, scorePercent, passed ->
                onRecordWebinarQuizResult(id, scorePercent, passed)
            }
        )
    }
}

@Composable
fun WorkScheduleTab(
    currentUser: UserAccount?,
    loggedInUserId: String? = currentUser?.id,
    allUsers: List<UserAccount> = emptyList(),
    workSchedules: Map<String, List<WorkScheduleItem>> = emptyMap(),
    selectedEmployeeId: String = "",
    onSelectEmployee: (String) -> Unit = {},
    schedule: List<WorkScheduleItem>,
    isManager: Boolean,
    onEditShift: (Int, WorkScheduleItem) -> Unit,
    onEditChartCell: (UserAccount, Int, WorkScheduleItem) -> Unit = { _, _, _ -> }
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Master Department Schedule Chart (Shows user + all coworkers in chart format)
        if (allUsers.isNotEmpty()) {
            item {
                StaffMasterScheduleChart(
                    allUsers = allUsers,
                    currentUserId = loggedInUserId,
                    workSchedules = workSchedules,
                    isManager = isManager,
                    onEditCell = if (isManager) onEditChartCell else null
                )
            }
        }

        if (isManager && allUsers.isNotEmpty()) {
            item {
                Column {
                    Text(
                        text = "Manager Schedule Selector:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DietaryTealAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(allUsers, key = { it.id }) { emp ->
                            TealHighlightPill(
                                label = emp.name,
                                isSelected = emp.id == selectedEmployeeId,
                                onClick = { onSelectEmployee(emp.id) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = DietaryTealPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        DietarySectionTitle(
                            text = if (isManager) "Individual Shift List: ${currentUser?.name}" else "My Weekly Shifts",
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isManager) {
                                "Tap any shift below or any cell in the chart above to edit."
                            } else {
                                "View-only schedule for ${currentUser?.name}. Only the Dietary Manager can modify schedules."
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        itemsIndexed(schedule) { index, shift ->
            val cardModifier = if (isManager) {
                Modifier
                    .fillMaxWidth()
                    .clickable { onEditShift(index, shift) }
            } else {
                Modifier.fillMaxWidth()
            }
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (shift.isOff) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = cardModifier
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(shift.dayOfWeek, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(shift.dateLabel, fontSize = 12.sp, color = DietaryOnFlatBlackMuted)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            shift.stationArea,
                            fontSize = 12.sp,
                            color = if (shift.isOff) DietaryOnFlatBlackMuted else DietaryTealAccent,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(
                                    if (shift.isOff) DietaryFlatBlackElevated else ComplianceSafeGreenBg,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                shift.shiftTime,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (shift.isOff) DietaryOnFlatBlackMuted else ComplianceSafeGreen
                            )
                        }

                        if (isManager) {
                            IconButton(onClick = { onEditShift(index, shift) }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Shift",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WebinarsTab(
    webinars: List<WebinarTraining>,
    isManager: Boolean,
    onWatchWebinar: (WebinarTraining) -> Unit,
    onOpenQuiz: (WebinarTraining) -> Unit,
    onEditWebinar: (WebinarTraining) -> Unit
) {
    val topics = remember(webinars) {
        listOf("All Topics") + webinars.map { it.category }.distinct()
    }
    var selectedTopic by remember { mutableStateOf("All Topics") }
    val filteredWebinars = remember(webinars, selectedTopic) {
        if (selectedTopic == "All Topics") webinars else webinars.filter { it.category == selectedTopic }
    }
    val completedCount = webinars.count { it.isCompleted }
    val totalCeusEarned = webinars.filter { it.isCompleted }.sumOf { it.ceuCredits }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = DietaryTealAccent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            DietarySectionTitle(
                                text = "Watchable Webinars & Quizzes",
                                fontSize = 14.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(ComplianceSafeGreenBg, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "$completedCount/${webinars.size} Passed",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ComplianceSafeGreen
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Watch each topic's narrated training slides to unlock its quiz. Score 70% or higher to earn your certificate ($totalCeusEarned CEUs earned).",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Topic Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(topics, key = { it }) { topic ->
                    val count = if (topic == "All Topics") webinars.size else webinars.count { it.category == topic }
                    TealHighlightPill(
                        label = "$topic ($count)",
                        isSelected = selectedTopic == topic,
                        onClick = { selectedTopic = topic }
                    )
                }
            }
        }

        items(filteredWebinars, key = { it.id }) { webinar ->
            val quizUnlocked = webinar.isWatched || webinar.isCompleted
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("webinar_card_${webinar.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "${webinar.ceuCredits} CEU • ${webinar.slides.size} slides",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(DietaryFlatBlackElevated, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    webinar.category,
                                    fontSize = 10.sp,
                                    color = DietaryTealAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        when {
                                            webinar.isCompleted -> ComplianceSafeGreenBg
                                            webinar.isWatched -> MaterialTheme.colorScheme.primaryContainer
                                            else -> ComplianceWarningOrangeBg
                                        },
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = when {
                                        webinar.isCompleted && webinar.quizScorePercent != null -> "PASSED ${webinar.quizScorePercent}%"
                                        webinar.isCompleted -> "COMPLETED"
                                        webinar.isWatched -> "QUIZ READY"
                                        else -> "DUE: ${webinar.dueDate}"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        webinar.isCompleted -> ComplianceSafeGreen
                                        webinar.isWatched -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> ComplianceWarningOrange
                                    }
                                )
                            }

                            if (isManager) {
                                IconButton(onClick = { onEditWebinar(webinar) }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Webinar",
                                        tint = DietaryOnFlatBlackMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(webinar.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        "Provider: ${webinar.accreditingBody}",
                        fontSize = 11.sp,
                        color = DietaryTealAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        webinar.description,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )

                    if (webinar.isCompleted && webinar.certificateNumber != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Certificate #${webinar.certificateNumber} • ${webinar.completionDate ?: "Recorded"}",
                            fontSize = 11.sp,
                            color = ComplianceSafeGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onWatchWebinar(webinar) },
                            colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("watch_webinar_btn_${webinar.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (webinar.isWatched) "Rewatch" else "Watch", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { onOpenQuiz(webinar) },
                            enabled = quizUnlocked,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("quiz_webinar_btn_${webinar.id}")
                        ) {
                            Icon(
                                imageVector = if (webinar.isCompleted) Icons.Default.CheckCircle else Icons.Default.Quiz,
                                contentDescription = null,
                                tint = when {
                                    webinar.isCompleted -> ComplianceSafeGreen
                                    quizUnlocked -> DietaryTealAccent
                                    else -> Color.Gray
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    webinar.isCompleted -> "Retake Quiz"
                                    quizUnlocked -> "Take Quiz"
                                    else -> "Quiz Locked"
                                },
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
