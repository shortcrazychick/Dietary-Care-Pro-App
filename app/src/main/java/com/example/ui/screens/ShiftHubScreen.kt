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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.OpenShift
import com.example.data.model.RequestStatus
import com.example.data.model.ShiftRequest
import com.example.data.model.ShiftRequestType
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.WorkScheduleItem
import com.example.ui.components.DietaryCarbonTabRow
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.ManagerSingleShiftDialog
import com.example.ui.components.StaffMasterScheduleChart
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.ComplianceWarningOrange
import com.example.ui.theme.ComplianceWarningOrangeBg
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietaryTealPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun ShiftHubScreen(
    currentUser: UserAccount?,
    shiftRequests: List<ShiftRequest>,
    openShifts: List<OpenShift>,
    allUsers: List<UserAccount> = emptyList(),
    workSchedules: Map<String, List<WorkScheduleItem>> = emptyMap(),
    onSubmitTimeOff: (String, String, String) -> Unit,
    onClaimShift: (OpenShift) -> Unit,
    onApproveRequest: (ShiftRequest, String?) -> Unit,
    onDenyRequest: (ShiftRequest, String?) -> Unit,
    onAdminEditScheduleCell: ((String, Int, WorkScheduleItem) -> Unit)? = null
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showTimeOffDialog by remember { mutableStateOf(false) }
    var chartEditTarget by remember { mutableStateOf<Triple<UserAccount, Int, WorkScheduleItem>?>(null) }

    val isManager = currentUser?.role == UserRole.MANAGER
    val tabs = if (isManager) {
        listOf("Team Schedule Chart", "Open Shifts Board", "Manager Approval Queue", "Staff Request History")
    } else {
        listOf("Team Schedule Chart", "Open Shifts Board", "My Shift & PTO Requests")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("shift_hub_screen")
        ) {
            DietaryCarbonTabRow(
                tabs = tabs,
                selectedIndex = selectedTabIndex.coerceIn(0, tabs.lastIndex),
                onSelectTab = { selectedTabIndex = it }
            )

            when (selectedTabIndex.coerceIn(0, tabs.lastIndex)) {
                0 -> {
                    // Master Department Work Schedule Chart
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            StaffMasterScheduleChart(
                                allUsers = allUsers,
                                currentUserId = currentUser?.id,
                                workSchedules = workSchedules,
                                isManager = isManager,
                                onEditCell = if (isManager && onAdminEditScheduleCell != null) {
                                    { emp, dayIdx, item ->
                                        chartEditTarget = Triple(emp, dayIdx, item)
                                    }
                                } else null
                            )
                        }
                    }
                }
                1 -> {
                    // Open Shift Board
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.EventAvailable, contentDescription = null, tint = DietaryTealPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Tap 'Pick Up Shift' to claim open hours. Earn extra differentials while ensuring full tray line & dish room coverage.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (openShifts.isEmpty()) {
                            item { EmptyLogsView("No open shifts posted at this time.") }
                        } else {
                            items(openShifts) { shift ->
                                OpenShiftCard(
                                    shift = shift,
                                    currentUserId = currentUser?.id,
                                    onClaim = { onClaimShift(shift) }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    if (isManager) {
                        // Manager Approval Queue
                        val pendingRequests = shiftRequests.filter { it.status == RequestStatus.PENDING }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                DietarySectionTitle(
                                    text = "Pending Review (${pendingRequests.size})",
                                    fontSize = 14.sp
                                )
                            }
                            if (pendingRequests.isEmpty()) {
                                item { EmptyLogsView("All staff shift and time-off requests have been reviewed!") }
                            } else {
                                items(pendingRequests) { request ->
                                    ManagerRequestApprovalCard(
                                        request = request,
                                        onApprove = { notes -> onApproveRequest(request, notes) },
                                        onDeny = { notes -> onDenyRequest(request, notes) }
                                    )
                                }
                            }
                        }
                    } else {
                        // Staff Member's Requests
                        val myRequests = shiftRequests.filter { it.staffId == currentUser?.id }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (myRequests.isEmpty()) {
                                item { EmptyLogsView("You haven't submitted any time-off requests yet.") }
                            } else {
                                items(myRequests) { req ->
                                    StaffRequestHistoryCard(request = req)
                                }
                            }
                        }
                    }
                }
                3 -> {
                    // Full Request History (for Manager)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (shiftRequests.isEmpty()) {
                            item { EmptyLogsView("No shift requests in system.") }
                        } else {
                            items(shiftRequests) { req ->
                                StaffRequestHistoryCard(request = req)
                            }
                        }
                    }
                }
            }
        }

        // FAB to Request Time Off
        FloatingActionButton(
            onClick = { showTimeOffDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("request_time_off_fab")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Request Time Off", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }

    if (showTimeOffDialog) {
        RequestTimeOffDialog(
            onDismiss = { showTimeOffDialog = false },
            onSubmit = { date, shift, reason ->
                onSubmitTimeOff(date, shift, reason)
                showTimeOffDialog = false
            }
        )
    }

    chartEditTarget?.let { (emp, dayIdx, item) ->
        ManagerSingleShiftDialog(
            employeeName = emp.name,
            initialItem = item,
            onDismiss = { chartEditTarget = null },
            onSave = { updated ->
                onAdminEditScheduleCell?.invoke(emp.id, dayIdx, updated)
                chartEditTarget = null
            }
        )
    }
}

@Composable
fun OpenShiftCard(
    shift: OpenShift,
    currentUserId: String?,
    onClaim: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (shift.isClaimed) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(shift.roleTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "${shift.date} • ${shift.hours}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (shift.urgency.contains("Urgent", ignoreCase = true)) {
                    Box(
                        modifier = Modifier
                            .background(ComplianceAlertRedBg, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("URGENT NEED", fontSize = 10.sp, color = ComplianceAlertRed, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Station: ${shift.station}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (shift.incentiveBonus != null) {
                Text(
                    "Differential: ${shift.incentiveBonus}",
                    fontSize = 12.sp,
                    color = ComplianceSafeGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (shift.isClaimed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ComplianceSafeGreenBg, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        "Claimed by: ${shift.claimedByStaffName ?: "Staff Member"}",
                        fontSize = 12.sp,
                        color = ComplianceSafeGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_shift_btn_${shift.id}")
                ) {
                    Text("Pick Up This Shift", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ManagerRequestApprovalCard(
    request: ShiftRequest,
    onApprove: (String?) -> Unit,
    onDeny: (String?) -> Unit
) {
    var managerNoteInput by remember { mutableStateOf("") }
    var showNoteField by remember { mutableStateOf(false) }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(request.staffName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(request.staffRoleTitle, fontSize = 11.sp, color = Color.Gray)
                }
                Box(
                    modifier = Modifier
                        .background(ComplianceWarningOrangeBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("PENDING REVIEW", fontSize = 10.sp, color = ComplianceWarningOrange, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text("Date: ${request.targetDate} (${request.shiftDetails})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("Reason: ${request.reasonOrNotes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (showNoteField) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = managerNoteInput,
                    onValueChange = { managerNoteInput = it },
                    label = { Text("Manager Note") },
                    placeholder = { Text("e.g. Approved. Relief cook scheduled.") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onApprove(managerNoteInput.ifBlank { "Approved by Dietary Manager" }) },
                    colors = ButtonDefaults.buttonColors(containerColor = ComplianceSafeGreen),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Approve", fontSize = 12.sp)
                }

                Button(
                    onClick = { onDeny(managerNoteInput.ifBlank { "Coverage unavailable for this shift" }) },
                    colors = ButtonDefaults.buttonColors(containerColor = ComplianceAlertRed),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Deny", fontSize = 12.sp)
                }

                OutlinedButton(onClick = { showNoteField = !showNoteField }) {
                    Text(if (showNoteField) "Hide Note" else "Add Note", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun StaffRequestHistoryCard(request: ShiftRequest) {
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
                Text(request.shiftDetails, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                val statusColor = when (request.status) {
                    RequestStatus.APPROVED -> ComplianceSafeGreen
                    RequestStatus.DENIED -> ComplianceAlertRed
                    RequestStatus.PENDING -> ComplianceWarningOrange
                }
                val statusBg = when (request.status) {
                    RequestStatus.APPROVED -> ComplianceSafeGreenBg
                    RequestStatus.DENIED -> ComplianceAlertRedBg
                    RequestStatus.PENDING -> ComplianceWarningOrangeBg
                }
                Box(
                    modifier = Modifier
                        .background(statusBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(request.status.name, fontSize = 10.sp, color = statusColor, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Date: ${request.targetDate} • Employee: ${request.staffName}", fontSize = 11.sp, color = Color.Gray)
            Text("Note: ${request.reasonOrNotes}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (request.managerNotes != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Manager Response: ${request.managerNotes}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun RequestTimeOffDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var dateInput by remember { mutableStateOf("Nov 28, 2026") }
    var shiftDetails by remember { mutableStateOf("Full Day PTO (Paid Time Off)") }
    var reasonInput by remember { mutableStateOf("Personal / Family Obligation") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Time Off (PTO)", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("Date(s) Requested") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = shiftDetails,
                    onValueChange = { shiftDetails = it },
                    label = { Text("Shift or Leave Type") },
                    placeholder = { Text("e.g. Morning Shift, Dinner Tray Line, or Full Day PTO") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reasonInput,
                    onValueChange = { reasonInput = it },
                    label = { Text("Reason / Coverage Arrangements") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(dateInput, shiftDetails, reasonInput) },
                enabled = dateInput.isNotBlank() && reasonInput.isNotBlank()
            ) {
                Text("Submit Request")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
