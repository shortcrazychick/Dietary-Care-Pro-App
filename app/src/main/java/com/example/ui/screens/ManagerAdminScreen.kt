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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import com.example.R
import com.example.ai.AiUiState
import com.example.data.model.ChatMessage
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.Employee
import com.example.data.model.FeatureModule
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.OpenShift
import com.example.data.model.RoleAccessPolicy
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.StateRegulationsRepository
import com.example.data.model.TempLog
import com.example.data.model.TempLogType
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.WebinarTraining
import com.example.data.model.WorkScheduleItem
import com.example.data.model.accessRoleLabel
import com.example.data.model.isAdminAccount
import com.example.ui.components.DietaryCarbonTabRow
import com.example.ui.components.DietaryFoodThemeBanner
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.ManagerScheduleInputPanel
import com.example.ui.components.ManagerSingleShiftDialog
import com.example.ui.components.StaffMasterScheduleChart
import com.example.ui.components.TealHighlightPill
import com.example.ui.components.normalizeWeekSchedule
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.DietaryNavySecondary
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue
import com.example.util.DietaryPrintHelper
import com.example.util.PrintDocumentContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerAdminScreen(
    currentUser: UserAccount?,
    allUsers: List<UserAccount>,
    tempLogs: List<TempLog>,
    sanitationLogs: List<SanitationLog>,
    dishMachineLogs: List<DishMachineLog>,
    cleaningTasks: List<CleaningTask>,
    shiftRequests: List<ShiftRequest>,
    openShifts: List<OpenShift> = emptyList(),
    webinars: List<WebinarTraining> = emptyList(),
    regulations: List<IowaRegulationDoc> = emptyList(),
    urgentAlerts: List<ChatMessage> = emptyList(),
    workSchedules: Map<String, List<WorkScheduleItem>> = emptyMap(),
    isManualEditMode: Boolean = true,
    selectedStateCode: String = "IA",
    aiUiState: AiUiState = AiUiState.Idle,
    aiDraftAlertState: AiUiState = AiUiState.Idle,
    accessPolicy: RoleAccessPolicy = RoleAccessPolicy(),
    onSwitchUser: (UserAccount) -> Unit,
    onBroadcastAlert: (String) -> Unit,
    onToggleManualEditMode: (Boolean) -> Unit = {},
    onAdminEditRegulation: (IowaRegulationDoc) -> Unit = {},
    onAdminEditTempLog: (TempLog) -> Unit = {},
    onAdminUpdateFacilityName: (String) -> Unit = {},
    onAdminUpdateEmployee: (Employee, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onAdminAddEmployee: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    onAdminEditSchedule: (String, List<WorkScheduleItem>) -> Unit = { _, _ -> },
    onAssignCleaningTask: (CleaningTask, String?) -> Unit = { _, _ -> },
    onAddCleaningTask: (String, String, CleaningFrequency, String, String, String?) -> Unit = { _, _, _, _, _, _ -> },
    onAdminEditCleaningTask: (CleaningTask) -> Unit = {},
    onDeleteCleaningTask: (CleaningTask) -> Unit = {},
    onRunLiveAuditBrief: () -> Unit = {},
    onAskAiQuestion: (String) -> Unit = {},
    onDraftUrgentAlertWithAi: (String, (String) -> Unit) -> Unit = { _, _ -> },
    onClearAiState: () -> Unit = {},
    onToggleRoleModuleAccess: (Boolean, FeatureModule, Boolean) -> Unit = { _, _, _ -> },
    onToggleManagerAdminHubAccess: (Boolean) -> Unit = {},
    onToggleUserModuleOverride: (String, FeatureModule, Boolean) -> Unit = { _, _, _ -> },
    onToggleUserAdminHubOverride: (String, Boolean) -> Unit = { _, _ -> },
    onSetAllModulesForTarget: (String, Boolean) -> Unit = { _, _ -> },
    onResetUserAccessOverride: (String) -> Unit = {},
    onShowFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val isAdmin = currentUser?.isAdminAccount == true
    var selectedAdminTab by remember { mutableIntStateOf(0) }
    var selectedAccessTargetId by remember { mutableStateOf("__role_employees__") }
    var selectedReportCategory by remember { mutableStateOf("All") }
    val adminTabs = remember(isAdmin) {
        buildList {
            add("Overview & Staff")
            add("Staff Schedules")
            add("Facility Tasks")
            add("Live Temp Logs")
            add("Manuals & Edit")
            add("AI Advisor")
            add("Reports & Print")
            if (isAdmin) add("Access Control")
        }
    }
    if (selectedAdminTab >= adminTabs.size) {
        selectedAdminTab = 0
    }

    val stateInfo = remember(selectedStateCode) {
        StateRegulationsRepository.getStateByCode(selectedStateCode)
    }
    val printMeta = remember(currentUser?.name, currentUser?.facilityName, currentUser?.id, currentUser?.role, stateInfo) {
        PrintDocumentContext(
            facilityName = currentUser?.facilityName?.takeUnless { it == "[enter facility name here]" }
                ?.ifBlank { "Dietary Department" } ?: "Dietary Department",
            preparedByName = currentUser?.name ?: "Dietary Manager",
            preparedByRole = currentUser?.accessRoleLabel ?: "Manager",
            stateInfo = stateInfo
        )
    }

    var facilityNameInput by remember(currentUser?.facilityName) {
        mutableStateOf(currentUser?.facilityName ?: "[enter facility name here]")
    }
    var broadcastInput by remember { mutableStateOf("") }
    var tempFilter by remember { mutableStateOf("All") }
    var editingTempLog by remember { mutableStateOf<TempLog?>(null) }
    var editingRegulation by remember { mutableStateOf<IowaRegulationDoc?>(null) }
    var editingEmployee by remember { mutableStateOf<Employee?>(null) }
    var showAddEmployeeDialog by remember { mutableStateOf(false) }
    var scheduleEmployeeTarget by remember { mutableStateOf<Employee?>(null) }
    var chartEditTarget by remember { mutableStateOf<Triple<Employee, Int, WorkScheduleItem>?>(null) }
    var editingAdminTask by remember { mutableStateOf<CleaningTask?>(null) }
    var showAddAdminTaskDialog by remember { mutableStateOf(false) }
    var assigningAdminTask by remember { mutableStateOf<CleaningTask?>(null) }
    var deletingAdminTask by remember { mutableStateOf<CleaningTask?>(null) }

    val nonCompliantTemps = tempLogs.filter { it.isOutOfRange }
    val nonCompliantSanitation = sanitationLogs.filter { !it.isCompliant }
    val failedDishRuns = dishMachineLogs.filter { !it.isCompliant }

    val totalLogs = tempLogs.size + sanitationLogs.size + dishMachineLogs.size
    val totalCompliant = (tempLogs.size - nonCompliantTemps.size) +
            (sanitationLogs.size - nonCompliantSanitation.size) +
            (dishMachineLogs.size - failedDishRuns.size)
    val compliancePercent = if (totalLogs > 0) (totalCompliant * 100) / totalLogs else 100

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("manager_admin_screen")
    ) {
        DietaryCarbonTabRow(
            tabs = adminTabs,
            selectedIndex = selectedAdminTab,
            onSelectTab = { selectedAdminTab = it }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Food & Kitchen Prep Oversight Banner
            item {
                DietaryFoodThemeBanner(
                    imageRes = R.drawable.img_dietary_kitchen_prep,
                    imageDescription = "Clean stainless steel commercial hospital kitchen tray prep line",
                    eyebrow = "$compliancePercent% ${stateInfo.agencyAcronym.uppercase()} COMPLIANCE",
                    title = "Central Admin Control",
                    subtitle = "Manage facility name, assign staff duties, edit manuals & monitor logs live.",
                    heightDp = 116
                )
            }

            when (selectedAdminTab) {
                // TAB 0: Overview, Quick Manual Edit Switch, Urgent Push Alerts & Staff Directory
                0 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_facility_name_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Business, contentDescription = null, tint = DietaryTealAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    DietarySectionTitle(
                                        text = "Facility Name Setup (All Users)",
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = facilityNameInput,
                                    onValueChange = { facilityNameInput = it },
                                    label = { Text("Facility Name") },
                                    placeholder = { Text("[enter facility name here]") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_facility_name_input")
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onAdminUpdateFacilityName(facilityNameInput) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_save_facility_name_btn")
                                ) {
                                    Text("Update Facility Name for All Staff", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        ManualEditModeBannerCard(
                            isManualEditMode = isManualEditMode,
                            totalDocsCount = regulations.size,
                            onToggleEditMode = onToggleManualEditMode
                        )
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                DietarySectionTitle(
                                    text = "Real-Time QA & Inspection Readiness",
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AuditStatBox(
                                        "Temp Alerts",
                                        "${nonCompliantTemps.size}",
                                        nonCompliantTemps.isEmpty(),
                                        Modifier.weight(1f).clickable { selectedAdminTab = 3 }
                                    )
                                    AuditStatBox(
                                        "PPM Violations",
                                        "${nonCompliantSanitation.size}",
                                        nonCompliantSanitation.isEmpty(),
                                        Modifier.weight(1f)
                                    )
                                    AuditStatBox(
                                        "Dish Failures",
                                        "${failedDishRuns.size}",
                                        failedDishRuns.isEmpty(),
                                        Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        val html = DietaryPrintHelper.buildComplianceAuditHtml(
                                            meta = printMeta,
                                            tempLogs = tempLogs,
                                            sanitationLogs = sanitationLogs,
                                            dishMachineLogs = dishMachineLogs,
                                            cleaningTasks = cleaningTasks,
                                            shiftRequests = shiftRequests
                                        )
                                        DietaryPrintHelper.printHtmlDocument(
                                            context = context,
                                            jobName = "${stateInfo.agencyAcronym} Inspection Quality Report",
                                            htmlContent = html,
                                            onStarted = {
                                                onShowFeedback("Opened print preview for ${stateInfo.agencyAcronym} Inspection Quality Report.")
                                            },
                                            onError = { msg -> onShowFeedback(msg) }
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Export ${stateInfo.agencyAcronym} Inspection Quality Report")
                                }
                            }
                        }
                    }

                    item {
                        UrgentPushAlertComposerCard(
                            broadcastInput = broadcastInput,
                            onInputChange = { broadcastInput = it },
                            aiDraftState = aiDraftAlertState,
                            urgentAlerts = urgentAlerts,
                            onBroadcastAlert = onBroadcastAlert,
                            onDraftWithAi = { hint ->
                                onDraftUrgentAlertWithAi(hint) { generated ->
                                    broadcastInput = generated
                                }
                            }
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            DietarySectionTitle(
                                text = "Dietary Roster & Schedule Manager",
                                fontSize = 14.sp
                            )
                            OutlinedButton(
                                onClick = { showAddEmployeeDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("admin_add_employee_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Employee", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Staff", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    items(allUsers, key = { it.id }) { user ->
                        val isActiveUser = user.id == currentUser?.id
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActiveUser) TranslucentTealBlue else MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isActiveUser) 1.dp else 0.5.dp,
                                    color = if (isActiveUser) DietaryTealAccent else CarbonSteelBorder.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (user.role == UserRole.MANAGER) DietarySalmonPink else DietaryTealPrimary
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            user.name.take(2).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(user.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Color.White)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                when {
                                                    user.id == "admin_account" -> "(Admin)"
                                                    user.role == UserRole.MANAGER -> "(Manager)"
                                                    else -> "(Staff)"
                                                },
                                                fontSize = 11.sp,
                                                color = DietaryOnFlatBlackMuted
                                            )
                                        }
                                        Text(
                                            user.formattedTitleWithCredentials(),
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            "PIN: ${user.pin} • Shift: ${user.shiftPreference}",
                                            fontSize = 10.sp,
                                            color = DietaryTealAccent
                                        )
                                    }
                                    Button(
                                        onClick = { onSwitchUser(user) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isActiveUser) DietaryTealPrimary else MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Text(
                                            if (isActiveUser) "Active" else "Switch",
                                            fontSize = 11.sp,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { editingEmployee = user },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("admin_edit_employee_${user.id}")
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Name & Info", modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Edit Name / PIN", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { scheduleEmployeeTarget = user },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("admin_edit_schedule_${user.id}")
                                    ) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = "Edit Schedule", modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Edit Schedule", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 1: Manager Work Schedule Input & All-Staff Master Schedule Chart
                1 -> {
                    item {
                        ManagerScheduleInputPanel(
                            allUsers = allUsers,
                            workSchedules = workSchedules,
                            onSaveEmployeeSchedule = { empId, updatedWeek ->
                                onAdminEditSchedule(empId, updatedWeek)
                            }
                        )
                    }

                    item {
                        StaffMasterScheduleChart(
                            allUsers = allUsers,
                            currentUserId = currentUser?.id,
                            workSchedules = workSchedules,
                            isManager = true,
                            onEditCell = { emp, dayIdx, item ->
                                chartEditTarget = Triple(emp, dayIdx, item)
                            }
                        )
                    }
                }

                // TAB 2: Facility Job Tasks & Staff Assignments
                2 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_facility_tasks_header")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        DietarySectionTitle(
                                            text = "Facility Job Tasks & Duties",
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            "Assign duties to staff and customize tasks for your facility.",
                                            fontSize = 11.sp,
                                            color = DietaryOnFlatBlackMuted
                                        )
                                    }
                                    Button(
                                        onClick = { showAddAdminTaskDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("admin_hub_add_task_btn")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Add Duty", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    items(cleaningTasks, key = { it.id }) { task ->
                        val assigneeName = allUsers.firstOrNull { it.id == task.assignedEmployeeId }?.name
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_task_card_${task.id}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(task.taskName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            "${task.frequency.name.replace("_", " ")} • ${task.area}",
                                            fontSize = 11.sp,
                                            color = DietaryTealAccent
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = { editingAdminTask = task },
                                            modifier = Modifier.testTag("admin_hub_edit_task_${task.id}")
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Task", tint = DietaryTealAccent, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = { deletingAdminTask = task },
                                            modifier = Modifier.testTag("admin_hub_delete_task_${task.id}")
                                        ) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Task", tint = ComplianceAlertRed, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = { assigningAdminTask = task },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_hub_assign_task_${task.id}")
                                ) {
                                    Icon(Icons.Default.AssignmentInd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (assigneeName != null) "Assigned to: $assigneeName (Change)" else "Assign to Staff Member",
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // TAB 3: Real-Time Employee Temperature Logs Monitor
                3 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("admin_realtime_temp_header")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.RadioButtonChecked,
                                            contentDescription = null,
                                            tint = ComplianceSafeGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "LIVE EMPLOYEE TEMP FEED",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = ComplianceSafeGreen
                                        )
                                    }
                                    Text(
                                        "${tempLogs.size} total • ${nonCompliantTemps.size} alerts",
                                        fontSize = 11.sp,
                                        color = if (nonCompliantTemps.isEmpty()) ComplianceSafeGreen else ComplianceAlertRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf("All", "Alerts Only", "Coolers & Freezers", "Food CCP & Holding")) { filter ->
                                        TealHighlightPill(
                                            label = filter,
                                            isSelected = tempFilter == filter,
                                            onClick = { tempFilter = filter }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val filteredTemps = when (tempFilter) {
                        "Alerts Only" -> tempLogs.filter { it.isOutOfRange }
                        "Coolers & Freezers" -> tempLogs.filter {
                            it.logType == TempLogType.REFRIGERATOR || it.logType == TempLogType.FREEZER
                        }
                        "Food CCP & Holding" -> tempLogs.filter {
                            it.logType == TempLogType.COOKING_CCP ||
                                    it.logType == TempLogType.HOT_HOLDING ||
                                    it.logType == TempLogType.COLD_HOLDING
                        }
                        else -> tempLogs
                    }

                    if (filteredTemps.isEmpty()) {
                        item {
                            EmptyLogsView("No temperature logs match this filter.")
                        }
                    } else {
                        items(filteredTemps, key = { it.id }) { log ->
                            RealTimeTempLogAdminCard(
                                log = log,
                                onEditLog = { editingTempLog = log }
                            )
                        }
                    }
                }

                // TAB 4: Manual Edit Mode Controller & Direct Chapter Editor
                4 -> {
                    item {
                        ManualEditModeBannerCard(
                            isManualEditMode = isManualEditMode,
                            totalDocsCount = regulations.size,
                            onToggleEditMode = onToggleManualEditMode
                        )
                    }

                    items(regulations, key = { it.id }) { doc ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            doc.codeReference,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    if (isManualEditMode) {
                                        Button(
                                            onClick = { editingRegulation = doc },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("admin_hub_edit_doc_${doc.id}")
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Edit Manual", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Text("Locked", fontSize = 11.sp, color = DietaryOnFlatBlackMuted)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(doc.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(doc.summary, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // TAB 5: Gemini AI Compliance & Dietary Advisor
                5 -> {
                    item {
                        GeminiDietaryAdvisorPanel(
                            aiUiState = aiUiState,
                            stateInfo = stateInfo,
                            onRunLiveAuditBrief = onRunLiveAuditBrief,
                            onAskQuestion = onAskAiQuestion,
                            onClear = onClearAiState
                        )
                    }
                }

                // TAB 6: Reports & Print Center (Manager & Admin Accounts)
                6 -> {
                    adminReportsTabContent(
                        context = context,
                        printMeta = printMeta,
                        selectedCategory = selectedReportCategory,
                        onSelectCategory = { selectedReportCategory = it },
                        allUsers = allUsers,
                        tempLogs = tempLogs,
                        sanitationLogs = sanitationLogs,
                        dishMachineLogs = dishMachineLogs,
                        cleaningTasks = cleaningTasks,
                        shiftRequests = shiftRequests,
                        openShifts = openShifts,
                        workSchedules = workSchedules,
                        webinars = webinars,
                        regulations = regulations,
                        onShowFeedback = onShowFeedback
                    )
                }

                // TAB 7: User Access Control (Admin Account Only)
                7 -> if (isAdmin) {
                    adminAccessControlTabContent(
                        allUsers = allUsers,
                        accessPolicy = accessPolicy,
                        selectedTargetId = selectedAccessTargetId,
                        onSelectTarget = { selectedAccessTargetId = it },
                        onToggleRoleModule = onToggleRoleModuleAccess,
                        onToggleManagerAdminHub = onToggleManagerAdminHubAccess,
                        onToggleUserModuleOverride = onToggleUserModuleOverride,
                        onToggleUserAdminHubOverride = onToggleUserAdminHubOverride,
                        onSetAllModulesForTarget = onSetAllModulesForTarget,
                        onResetUserOverride = onResetUserAccessOverride
                    )
                }
            }
        }
    }

    editingTempLog?.let { log ->
        AdminInlineEditTempDialog(
            log = log,
            onDismiss = { editingTempLog = null },
            onSave = { updated ->
                onAdminEditTempLog(updated)
                editingTempLog = null
            }
        )
    }

    editingRegulation?.let { doc ->
        AdminEditRegulationDialog(
            doc = doc,
            onDismiss = { editingRegulation = null },
            onSave = { updated ->
                onAdminEditRegulation(updated)
                editingRegulation = null
            }
        )
    }

    editingEmployee?.let { emp ->
        AdminEditEmployeeDialog(
            employee = emp,
            onDismiss = { editingEmployee = null },
            onSave = { newName, newTitle, newPin, newShift, newPhone ->
                onAdminUpdateEmployee(emp, newName, newTitle, newPin, newShift, newPhone)
                editingEmployee = null
            }
        )
    }

    if (showAddEmployeeDialog) {
        AdminAddEmployeeDialog(
            onDismiss = { showAddEmployeeDialog = false },
            onAdd = { name, title, pin, shiftPref ->
                onAdminAddEmployee(name, title, pin, shiftPref)
                showAddEmployeeDialog = false
            }
        )
    }

    scheduleEmployeeTarget?.let { targetEmp ->
        val empSchedule = workSchedules[targetEmp.id] ?: emptyList()
        AdminEmployeeScheduleDialog(
            employee = targetEmp,
            schedule = empSchedule,
            onDismiss = { scheduleEmployeeTarget = null },
            onSaveSchedule = { updatedList ->
                onAdminEditSchedule(targetEmp.id, updatedList)
            }
        )
    }

    chartEditTarget?.let { (emp, dayIdx, item) ->
        ManagerSingleShiftDialog(
            employeeName = emp.name,
            initialItem = item,
            onDismiss = { chartEditTarget = null },
            onSave = { updated ->
                val mutable = normalizeWeekSchedule(workSchedules[emp.id]).toMutableList()
                if (dayIdx in mutable.indices) {
                    mutable[dayIdx] = updated
                }
                onAdminEditSchedule(emp.id, mutable)
                chartEditTarget = null
            }
        )
    }

    if (showAddAdminTaskDialog) {
        AdminTaskEditorDialog(
            initialTask = null,
            defaultFrequency = CleaningFrequency.DAILY,
            allUsers = allUsers,
            onDismiss = { showAddAdminTaskDialog = false },
            onSaveNew = { name, area, freq, chem, proc, assignedId ->
                onAddCleaningTask(name, area, freq, chem, proc, assignedId)
                showAddAdminTaskDialog = false
            },
            onSaveEdit = {},
            onDelete = {}
        )
    }

    editingAdminTask?.let { task ->
        AdminTaskEditorDialog(
            initialTask = task,
            defaultFrequency = task.frequency,
            allUsers = allUsers,
            onDismiss = { editingAdminTask = null },
            onSaveNew = { _, _, _, _, _, _ -> },
            onSaveEdit = { updated ->
                onAdminEditCleaningTask(updated)
                editingAdminTask = null
            },
            onDelete = {
                editingAdminTask = null
                deletingAdminTask = task
            }
        )
    }

    assigningAdminTask?.let { task ->
        AssignTaskToStaffDialog(
            task = task,
            allUsers = allUsers,
            onDismiss = { assigningAdminTask = null },
            onSelectAssignee = { employeeId ->
                onAssignCleaningTask(task, employeeId)
                assigningAdminTask = null
            }
        )
    }

    deletingAdminTask?.let { task ->
        AlertDialog(
            onDismissRequest = { deletingAdminTask = null },
            title = { Text("Delete Facility Task?", fontWeight = FontWeight.Bold) },
            text = { Text("Remove \"${task.taskName}\" (${task.area}) from your facility duties?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCleaningTask(task)
                        deletingAdminTask = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ComplianceAlertRed)
                ) {
                    Text("Delete Task", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingAdminTask = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AdminEditEmployeeDialog(
    employee: Employee,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var nameInput by remember(employee) { mutableStateOf(employee.name) }
    var titleInput by remember(employee) { mutableStateOf(employee.title) }
    var pinInput by remember(employee) { mutableStateOf(employee.pin) }
    var shiftInput by remember(employee) { mutableStateOf(employee.shiftPreference) }
    var phoneInput by remember(employee) { mutableStateOf(employee.phone) }
    val pinValid = pinInput.filter { it.isDigit() }.length in 4..6

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Employee Name & Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Employee Name (e.g. Employee 1)") },
                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_employee_name_input")
                )
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Role / Job Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 6) pinInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Login PIN (4-6 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shiftInput,
                    onValueChange = { shiftInput = it },
                    label = { Text("Shift Preference") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = { Text("Contact Phone") },
                    placeholder = { Text("[Add phone number]") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (!pinValid) {
                    Text("PIN must be 4 to 6 numeric digits.", fontSize = 11.sp, color = ComplianceAlertRed)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nameInput, titleInput, pinInput, shiftInput, phoneInput) },
                enabled = nameInput.isNotBlank() && pinValid,
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                modifier = Modifier.testTag("admin_save_employee_btn")
            ) {
                Text("Save Employee")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminAddEmployeeDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("Dietary Aide") }
    var pinInput by remember { mutableStateOf("1234") }
    var shiftInput by remember { mutableStateOf("AM Shift (6:00 AM - 2:30 PM)") }
    val pinValid = pinInput.filter { it.isDigit() }.length in 4..6

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Dietary Employee", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Employee Name (e.g. Employee 4)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text("Job Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 6) pinInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Login PIN (4-6 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shiftInput,
                    onValueChange = { shiftInput = it },
                    label = { Text("Default Shift") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(nameInput, titleInput, pinInput, shiftInput) },
                enabled = nameInput.isNotBlank() && pinValid,
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary)
            ) {
                Text("Add Employee")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AdminEmployeeScheduleDialog(
    employee: Employee,
    schedule: List<WorkScheduleItem>,
    onDismiss: () -> Unit,
    onSaveSchedule: (List<WorkScheduleItem>) -> Unit
) {
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var editingItem by remember { mutableStateOf<WorkScheduleItem?>(null) }

    val activeSchedule = if (schedule.isNotEmpty()) {
        schedule
    } else {
        listOf(
            WorkScheduleItem("Mon", "Day 1", "6:00 AM - 2:30 PM", "Main Kitchen", false),
            WorkScheduleItem("Tue", "Day 2", "6:00 AM - 2:30 PM", "Main Kitchen", false),
            WorkScheduleItem("Wed", "Day 3", "OFF", "Scheduled Rest Day", true),
            WorkScheduleItem("Thu", "Day 4", "6:00 AM - 2:30 PM", "Tray Line", false),
            WorkScheduleItem("Fri", "Day 5", "6:00 AM - 2:30 PM", "Tray Line", false),
            WorkScheduleItem("Sat", "Day 6", "6:00 AM - 2:30 PM", "Main Kitchen", false),
            WorkScheduleItem("Sun", "Day 7", "OFF", "Scheduled Rest Day", true)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Weekly Schedule: ${employee.name}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Tap any day below to edit shift hours or station.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeSchedule.forEachIndexed { index, shift ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (shift.isOff) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingIndex = index
                                editingItem = shift
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${shift.dayOfWeek} (${shift.dateLabel})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(shift.stationArea, fontSize = 11.sp, color = DietaryTealAccent)
                            }
                            Text(
                                shift.shiftTime,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (shift.isOff) DietaryOnFlatBlackMuted else ComplianceSafeGreen
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )

    if (editingItem != null && editingIndex != null) {
        val currentItem = editingItem!!
        val targetIndex = editingIndex!!
        var timeInput by remember(currentItem) { mutableStateOf(currentItem.shiftTime) }
        var stationInput by remember(currentItem) { mutableStateOf(currentItem.stationArea) }
        var isOffDay by remember(currentItem) { mutableStateOf(currentItem.isOff) }

        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Edit ${currentItem.dayOfWeek} (${employee.name})", fontWeight = FontWeight.Bold, fontSize = 15.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = timeInput,
                        onValueChange = { timeInput = it },
                        label = { Text("Shift Hours (e.g. 6:00 AM - 2:30 PM or OFF)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = stationInput,
                        onValueChange = { stationInput = it },
                        label = { Text("Station Assignment") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            isOffDay = !isOffDay
                            if (isOffDay) {
                                timeInput = "OFF"
                                stationInput = "Scheduled Rest Day"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isOffDay) DietaryNavySecondary else Color.Gray
                        )
                    ) {
                        Text(if (isOffDay) "Status: SCHEDULED OFF" else "Mark as OFF Day", fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mutable = activeSchedule.toMutableList()
                        mutable[targetIndex] = currentItem.copy(
                            shiftTime = timeInput.trim().ifBlank { "OFF" },
                            stationArea = stationInput.trim().ifBlank { "Main Kitchen" },
                            isOff = isOffDay
                        )
                        onSaveSchedule(mutable)
                        editingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary)
                ) {
                    Text("Save Shift")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AuditStatBox(label: String, count: String, isOk: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                if (isOk) ComplianceSafeGreenBg else ComplianceAlertRedBg,
                RoundedCornerShape(8.dp)
            )
            .padding(8.dp)
    ) {
        Column {
            Text(
                count,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (isOk) ComplianceSafeGreen else ComplianceAlertRed
            )
            Text(
                label,
                fontSize = 10.sp,
                color = if (isOk) ComplianceSafeGreen else ComplianceAlertRed,
                lineHeight = 13.sp
            )
        }
    }
}
