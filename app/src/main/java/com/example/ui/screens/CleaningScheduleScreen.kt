package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.components.DietaryCarbonTabRow
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.TealHighlightPill
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.DietaryFlatBlackElevated
import com.example.ui.theme.DietaryNavySecondary
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleaningScheduleScreen(
    cleaningTasks: List<CleaningTask>,
    userRole: UserRole,
    allUsers: List<UserAccount> = emptyList(),
    onToggleTask: (CleaningTask) -> Unit,
    onManagerSignOff: (CleaningTask) -> Unit,
    onResetSchedule: (CleaningFrequency) -> Unit,
    onAdminEditCleaningTask: (CleaningTask) -> Unit = {},
    onAssignTask: (CleaningTask, String?) -> Unit = { _, _ -> },
    onAddCleaningTask: (String, String, CleaningFrequency, String, String, String?) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteCleaningTask: (CleaningTask) -> Unit = {}
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var editingTask by remember { mutableStateOf<CleaningTask?>(null) }
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var assigningTask by remember { mutableStateOf<CleaningTask?>(null) }
    var taskPendingDelete by remember { mutableStateOf<CleaningTask?>(null) }
    var staffFilterId by remember { mutableStateOf<String?>(null) }

    val isManager = userRole == UserRole.MANAGER
    val frequencies = listOf(
        CleaningFrequency.DAILY,
        CleaningFrequency.WEEKLY,
        CleaningFrequency.MONTHLY,
        CleaningFrequency.AS_NEEDED
    )
    val tabLabels = listOf("Daily", "Weekly", "Monthly", "As Needed")

    val currentFrequency = frequencies[selectedTabIndex]
    val frequencyTasks = cleaningTasks.filter { it.frequency == currentFrequency }
    val filteredTasks = if (staffFilterId == null) {
        frequencyTasks
    } else if (staffFilterId == "UNASSIGNED") {
        frequencyTasks.filter { it.assignedEmployeeId.isNullOrBlank() }
    } else {
        frequencyTasks.filter { it.assignedEmployeeId == staffFilterId }
    }
    val completedCount = filteredTasks.count { it.isCompleted }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("cleaning_schedule_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            DietaryCarbonTabRow(
                tabs = tabLabels,
                selectedIndex = selectedTabIndex,
                onSelectTab = { selectedTabIndex = it }
            )

            // Header Card with Progress & Manager Controls
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            DietarySectionTitle(
                                text = "${currentFrequency.name.replace("_", " ")} Facility Tasks" +
                                    if (isManager) " [Admin Customizable]" else "",
                                fontSize = 13.sp
                            )
                            Text(
                                "$completedCount of ${filteredTasks.size} tasks completed",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isManager) {
                            OutlinedButton(
                                onClick = { onResetSchedule(currentFrequency) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reset_schedule_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestartAlt,
                                    contentDescription = "Reset Period",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset", fontSize = 11.sp)
                            }
                        }
                    }

                    if (allUsers.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                TealHighlightPill(
                                    label = "All Tasks",
                                    isSelected = staffFilterId == null,
                                    onClick = { staffFilterId = null }
                                )
                            }
                            item {
                                TealHighlightPill(
                                    label = "Unassigned",
                                    isSelected = staffFilterId == "UNASSIGNED",
                                    onClick = { staffFilterId = "UNASSIGNED" }
                                )
                            }
                            items(allUsers, key = { it.id }) { staff ->
                                val shortName = staff.name.split(" ").firstOrNull() ?: staff.name
                                TealHighlightPill(
                                    label = shortName,
                                    isSelected = staffFilterId == staff.id,
                                    onClick = { staffFilterId = staff.id }
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredTasks.isEmpty()) {
                    item { EmptyLogsView("No tasks found for this schedule category or staff filter.") }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        val assigneeName = allUsers.firstOrNull { it.id == task.assignedEmployeeId }?.name
                        CleaningTaskExpandableCard(
                            task = task,
                            assigneeName = assigneeName,
                            isManager = isManager,
                            onToggle = { onToggleTask(task) },
                            onSignOff = { onManagerSignOff(task) },
                            onAssignClick = { assigningTask = task },
                            onEdit = { editingTask = task },
                            onDelete = { taskPendingDelete = task }
                        )
                    }
                }
            }
        }

        if (isManager) {
            ExtendedFloatingActionButton(
                onClick = { showAddTaskDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Facility Duty", fontWeight = FontWeight.Bold) },
                containerColor = DietaryTealPrimary,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 16.dp)
                    .testTag("admin_add_cleaning_task_btn")
            )
        }
    }

    // Modal: Admin Add New Facility Job Task / Duty
    if (showAddTaskDialog) {
        AdminTaskEditorDialog(
            initialTask = null,
            defaultFrequency = currentFrequency,
            allUsers = allUsers,
            onDismiss = { showAddTaskDialog = false },
            onSaveNew = { name, area, freq, chem, proc, assignedId ->
                onAddCleaningTask(name, area, freq, chem, proc, assignedId)
                showAddTaskDialog = false
            },
            onSaveEdit = {},
            onDelete = {}
        )
    }

    // Modal: Admin Edit Existing Facility Job Task / Duty
    editingTask?.let { task ->
        AdminTaskEditorDialog(
            initialTask = task,
            defaultFrequency = task.frequency,
            allUsers = allUsers,
            onDismiss = { editingTask = null },
            onSaveNew = { _, _, _, _, _, _ -> },
            onSaveEdit = { updated ->
                onAdminEditCleaningTask(updated)
                editingTask = null
            },
            onDelete = {
                editingTask = null
                taskPendingDelete = task
            }
        )
    }

    // Modal: Admin Quick Assign Task to Staff Member
    assigningTask?.let { task ->
        AssignTaskToStaffDialog(
            task = task,
            allUsers = allUsers,
            onDismiss = { assigningTask = null },
            onSelectAssignee = { employeeId ->
                onAssignTask(task, employeeId)
                assigningTask = null
            }
        )
    }

    // Modal: Confirm Delete Task
    taskPendingDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskPendingDelete = null },
            title = { Text("Delete Facility Task?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove \"${task.taskName}\" (${task.area}) from your facility job duties list?",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCleaningTask(task)
                        taskPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ComplianceAlertRed),
                    modifier = Modifier.testTag("confirm_delete_task_btn")
                ) {
                    Text("Delete Task", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { taskPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun CleaningTaskExpandableCard(
    task: CleaningTask,
    assigneeName: String?,
    isManager: Boolean,
    onToggle: () -> Unit,
    onSignOff: () -> Unit,
    onAssignClick: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cleaning_task_card_${task.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = { onToggle() },
                    modifier = Modifier.testTag("task_checkbox_${task.id}")
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { isExpanded = !isExpanded }
                ) {
                    Text(
                        text = task.taskName,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = if (task.isCompleted) DietaryOnFlatBlackMuted else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${task.area} • ${task.chemicalUsed}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (task.managerSignOff) {
                    Box(
                        modifier = Modifier
                            .background(ComplianceSafeGreenBg, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = ComplianceSafeGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Signed", fontSize = 10.sp, color = ComplianceSafeGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (isManager && task.isCompleted) {
                    Button(
                        onClick = onSignOff,
                        colors = ButtonDefaults.buttonColors(containerColor = DietaryNavySecondary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Sign Off", fontSize = 11.sp)
                    }
                }

                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.testTag("expand_task_btn_${task.id}")
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse Task Details" else "Expand Task Details",
                        tint = Color.Gray
                    )
                }
            }

            // Assignment & Admin Action Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 42.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .background(
                            if (assigneeName != null) TranslucentTealBlue else MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            0.8.dp,
                            if (assigneeName != null) DietaryTealAccent else CarbonSteelBorder.copy(alpha = 0.6f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(enabled = isManager) { onAssignClick() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("assign_task_btn_${task.id}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (assigneeName != null) Icons.Default.AssignmentInd else Icons.Default.PersonOutline,
                            contentDescription = "Task Assignment",
                            tint = if (assigneeName != null) Color.White else DietaryOnFlatBlackMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (assigneeName != null) {
                                "Assigned: $assigneeName"
                            } else if (isManager) {
                                "Assign to Staff"
                            } else {
                                "Unassigned (Team)"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (assigneeName != null) Color.White else DietaryOnFlatBlackMuted
                        )
                    }
                }

                if (isManager) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("edit_task_btn_${task.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Facility Task",
                                tint = DietaryTealAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_task_btn_${task.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete Facility Task",
                                tint = ComplianceAlertRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Expanded Procedure Details
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(
                                "Standard Duty & Sanitation Procedure:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = DietaryTealAccent
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                task.procedureSummary,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (task.isCompleted && task.completedByStaffName != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                val dateStr = task.completedAt?.let {
                                    SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(it))
                                } ?: ""
                                Text(
                                    "Completed by: ${task.completedByStaffName} at $dateStr",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ComplianceSafeGreen
                                )
                            }
                            if (task.managerSignOff && task.managerSignOffBy != null) {
                                Text(
                                    "Verified by Manager: ${task.managerSignOffBy}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DietaryNavySecondary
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
fun AssignTaskToStaffDialog(
    task: CleaningTask,
    allUsers: List<UserAccount>,
    onDismiss: () -> Unit,
    onSelectAssignee: (String?) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Assign Task to Staff", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(task.taskName, fontSize = 12.sp, color = DietaryTealAccent)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val unassignedSelected = task.assignedEmployeeId.isNullOrBlank()
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (unassignedSelected) TranslucentTealBlue else DietaryFlatBlackElevated
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { onSelectAssignee(null) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = unassignedSelected, onClick = { onSelectAssignee(null) })
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text("Unassigned (Open to All Staff)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color.White)
                            Text("Any scheduled staff member can complete", fontSize = 11.sp, color = DietaryOnFlatBlackMuted)
                        }
                    }
                }

                allUsers.forEach { user ->
                    val isSelected = task.assignedEmployeeId == user.id
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) TranslucentTealBlue else DietaryFlatBlackElevated
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onSelectAssignee(user.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = { onSelectAssignee(user.id) })
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                Text(user.formattedTitleWithCredentials(), fontSize = 11.sp, color = DietaryOnFlatBlackMuted)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun AdminTaskEditorDialog(
    initialTask: CleaningTask?,
    defaultFrequency: CleaningFrequency,
    allUsers: List<UserAccount>,
    onDismiss: () -> Unit,
    onSaveNew: (String, String, CleaningFrequency, String, String, String?) -> Unit,
    onSaveEdit: (CleaningTask) -> Unit,
    onDelete: () -> Unit
) {
    val isEditing = initialTask != null
    var nameInput by remember(initialTask) { mutableStateOf(initialTask?.taskName ?: "") }
    var areaInput by remember(initialTask) { mutableStateOf(initialTask?.area ?: "") }
    var frequencyInput by remember(initialTask) { mutableStateOf(initialTask?.frequency ?: defaultFrequency) }
    var chemInput by remember(initialTask) { mutableStateOf(initialTask?.chemicalUsed ?: "Facility Approved Sanitizer") }
    var procInput by remember(initialTask) { mutableStateOf(initialTask?.procedureSummary ?: "") }
    var assignedEmployeeId by remember(initialTask) { mutableStateOf(initialTask?.assignedEmployeeId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) "Edit Facility Job Task" else "Add Custom Facility Job Duty",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Task / Job Duty Name") },
                    modifier = Modifier.fillMaxWidth().testTag("task_editor_name_input")
                )
                OutlinedTextField(
                    value = areaInput,
                    onValueChange = { areaInput = it },
                    label = { Text("Kitchen Area / Station") },
                    modifier = Modifier.fillMaxWidth().testTag("task_editor_area_input")
                )

                Text("Schedule Frequency:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CleaningFrequency.values()) { freq ->
                        TealHighlightPill(
                            label = freq.name.replace("_", " "),
                            isSelected = frequencyInput == freq,
                            onClick = { frequencyInput = freq }
                        )
                    }
                }

                OutlinedTextField(
                    value = chemInput,
                    onValueChange = { chemInput = it },
                    label = { Text("Chemical / Equipment Used") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = procInput,
                    onValueChange = { procInput = it },
                    label = { Text("Step-by-Step Procedure / Duty Instructions") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )

                Text("Assign to Staff Member:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        TealHighlightPill(
                            label = "Unassigned",
                            isSelected = assignedEmployeeId.isNullOrBlank(),
                            onClick = { assignedEmployeeId = null }
                        )
                    }
                    items(allUsers, key = { it.id }) { staff ->
                        TealHighlightPill(
                            label = staff.name.split(" ").firstOrNull() ?: staff.name,
                            isSelected = assignedEmployeeId == staff.id,
                            onClick = { assignedEmployeeId = staff.id }
                        )
                    }
                }

                if (isEditing) {
                    OutlinedButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ComplianceAlertRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("task_editor_delete_btn")
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Remove This Task from Facility")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (isEditing && initialTask != null) {
                        onSaveEdit(
                            initialTask.copy(
                                taskName = nameInput.trim().ifBlank { initialTask.taskName },
                                area = areaInput.trim().ifBlank { initialTask.area },
                                frequency = frequencyInput,
                                chemicalUsed = chemInput.trim().ifBlank { "Facility Sanitizer" },
                                procedureSummary = procInput.trim(),
                                assignedEmployeeId = assignedEmployeeId
                            )
                        )
                    } else {
                        onSaveNew(
                            nameInput.trim(),
                            areaInput.trim(),
                            frequencyInput,
                            chemInput.trim(),
                            procInput.trim(),
                            assignedEmployeeId
                        )
                    }
                },
                enabled = nameInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                modifier = Modifier.testTag("task_editor_save_btn")
            ) {
                Text(if (isEditing) "Save Task" else "Add Task")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
