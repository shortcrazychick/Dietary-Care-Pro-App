package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserAccount
import com.example.data.model.WorkScheduleItem
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.ComplianceWarningOrange
import com.example.ui.theme.ComplianceWarningOrangeBg
import com.example.ui.theme.DietaryFlatBlackCard
import com.example.ui.theme.DietaryFlatBlackElevated
import com.example.ui.theme.DietaryNavySecondary
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue

private val DEFAULT_DAY_NAMES = listOf(
    "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
)

fun normalizeWeekSchedule(raw: List<WorkScheduleItem>?): List<WorkScheduleItem> {
    if (!raw.isNullOrEmpty() && raw.size >= 7) return raw.take(7)
    val existingByDay = (raw ?: emptyList()).associateBy { it.dayOfWeek.take(3).lowercase() }
    return DEFAULT_DAY_NAMES.mapIndexed { idx, fullDay ->
        val found = existingByDay[fullDay.take(3).lowercase()] ?: raw?.getOrNull(idx)
        found ?: WorkScheduleItem(
            dayOfWeek = fullDay,
            dateLabel = "Day ${idx + 1}",
            shiftTime = "OFF",
            stationArea = "Scheduled Rest Day",
            isOff = true
        )
    }
}

/**
 * Chart/matrix view showing the current user's schedule alongside all employees' weekly schedules.
 * Employees can only view (read-only); only the Dietary Manager can tap cells to edit.
 */
@Composable
fun StaffMasterScheduleChart(
    allUsers: List<UserAccount>,
    currentUserId: String?,
    workSchedules: Map<String, List<WorkScheduleItem>>,
    isManager: Boolean,
    modifier: Modifier = Modifier,
    onEditCell: ((employee: UserAccount, dayIndex: Int, item: WorkScheduleItem) -> Unit)? = null
) {
    val sortedUsers = remember(allUsers, currentUserId) {
        allUsers.sortedWith(
            compareByDescending<UserAccount> { it.id == currentUserId }
                .thenBy { it.name }
        )
    }
    val horizontalScrollState = rememberScrollState()

    val columnHeaders = remember(sortedUsers, workSchedules) {
        val sample = sortedUsers
            .mapNotNull { workSchedules[it.id] }
            .firstOrNull { it.isNotEmpty() }
        DEFAULT_DAY_NAMES.mapIndexed { idx, day ->
            val dateLabel = sample?.getOrNull(idx)?.dateLabel.orEmpty()
            day.take(3).uppercase() to dateLabel
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CarbonSteelBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .testTag("staff_master_schedule_chart")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.TableChart,
                        contentDescription = null,
                        tint = DietaryTealAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        DietarySectionTitle(
                            text = "Department Master Schedule Chart",
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isManager) {
                                "All staff Mon–Sun view • Tap any cell to edit a shift"
                            } else {
                                "Your schedule & all coworkers (View-Only)"
                            },
                            fontSize = 11.sp,
                            color = DietaryOnFlatBlackMuted
                        )
                    }
                }

                if (!isManager) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(DietaryFlatBlackElevated, RoundedCornerShape(8.dp))
                            .border(0.8.dp, CarbonSteelBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Read-only schedule",
                            tint = DietaryOnFlatBlackMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "READ-ONLY",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietaryOnFlatBlackMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Legend Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScheduleLegendDot(color = ComplianceSafeGreen, label = "Scheduled Shift")
                ScheduleLegendDot(color = ComplianceWarningOrange, label = "On Call")
                ScheduleLegendDot(color = DietaryOnFlatBlackMuted, label = "OFF")
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Table Header Row: Frozen Staff column + horizontally scrollable Mon-Sun columns
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .background(DietaryFlatBlackElevated)
                    .border(0.8.dp, CarbonSteelBorder, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .height(IntrinsicSize.Min)
            ) {
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "EMPLOYEE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DietarySalmonPink
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(horizontalScrollState)
                ) {
                    columnHeaders.forEach { (shortDay, dateLabel) ->
                        Column(
                            modifier = Modifier
                                .width(114.dp)
                                .border(0.5.dp, CarbonSteelBorder.copy(alpha = 0.45f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = shortDay,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DietaryTealAccent
                            )
                            if (dateLabel.isNotBlank()) {
                                Text(
                                    text = dateLabel,
                                    fontSize = 9.sp,
                                    color = DietaryOnFlatBlackMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Employee Rows
            sortedUsers.forEachIndexed { rowIdx, emp ->
                val isSelf = emp.id == currentUserId
                val normalizedWeek = normalizeWeekSchedule(workSchedules[emp.id])

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .background(if (isSelf) TranslucentTealBlue.copy(alpha = 0.22f) else DietaryFlatBlackCard)
                        .border(
                            width = if (isSelf) 1.dp else 0.5.dp,
                            color = if (isSelf) DietaryTealAccent else CarbonSteelBorder.copy(alpha = 0.55f)
                        )
                        .testTag("schedule_chart_row_${emp.id}")
                ) {
                    // Frozen Employee Name & Role Column
                    Column(
                        modifier = Modifier
                            .width(116.dp)
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = emp.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelf) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        if (isSelf) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .background(DietaryTealPrimary, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "YOU",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = emp.formattedTitleWithCredentials(),
                            fontSize = 9.sp,
                            color = DietaryOnFlatBlackMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 11.sp
                        )
                    }

                    // Horizontally Scrollable Day Cells (Synced with Header)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(horizontalScrollState)
                    ) {
                        normalizedWeek.forEachIndexed { dayIndex, shift ->
                            val isOnCall = !shift.isOff && shift.shiftTime.contains("CALL", ignoreCase = true)
                            val cellBg = when {
                                shift.isOff -> DietaryFlatBlackElevated.copy(alpha = 0.55f)
                                isOnCall -> ComplianceWarningOrangeBg
                                else -> ComplianceSafeGreenBg
                            }
                            val timeColor = when {
                                shift.isOff -> DietaryOnFlatBlackMuted
                                isOnCall -> ComplianceWarningOrange
                                else -> ComplianceSafeGreen
                            }

                            val baseCellModifier = Modifier
                                .width(114.dp)
                                .fillMaxHeight()
                                .border(0.5.dp, CarbonSteelBorder.copy(alpha = 0.4f))
                                .padding(4.dp)

                            val interactiveCellModifier = if (isManager && onEditCell != null) {
                                baseCellModifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellBg)
                                    .clickable { onEditCell(emp, dayIndex, shift) }
                                    .padding(6.dp)
                            } else {
                                baseCellModifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cellBg)
                                    .padding(6.dp)
                            }

                            Column(
                                modifier = interactiveCellModifier
                                    .testTag("chart_cell_${emp.id}_$dayIndex"),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = shift.shiftTime,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = timeColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 12.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = shift.stationArea,
                                    fontSize = 9.sp,
                                    color = if (shift.isOff) DietaryOnFlatBlackMuted.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.88f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 11.sp
                                )
                            }
                        }
                    }
                }
                if (rowIdx < sortedUsers.lastIndex) {
                    HorizontalDivider(color = CarbonSteelBorder.copy(alpha = 0.35f), thickness = 0.5.dp)
                }
            }

            if (!isManager) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Need a schedule adjustment? Contact the Dietary Manager or submit a request in Shifts & Time-Off.",
                    fontSize = 11.sp,
                    color = DietaryOnFlatBlackMuted
                )
            }
        }
    }
}

@Composable
private fun ScheduleLegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 10.sp, color = DietaryOnFlatBlackMuted)
    }
}

/**
 * Dedicated Dietary Manager section for inputting and saving each employee's full 7-day work schedule.
 */
@Composable
fun ManagerScheduleInputPanel(
    allUsers: List<UserAccount>,
    workSchedules: Map<String, List<WorkScheduleItem>>,
    onSaveEmployeeSchedule: (employeeId: String, updatedSchedule: List<WorkScheduleItem>) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedEmployeeId by remember(allUsers) {
        mutableStateOf(
            allUsers.firstOrNull { it.id != "mgr_sarah" }?.id
                ?: allUsers.firstOrNull()?.id
                ?: "cook_marcus"
        )
    }
    val selectedEmployee = allUsers.firstOrNull { it.id == selectedEmployeeId } ?: allUsers.firstOrNull()

    val draftWeek = remember { mutableStateListOf<WorkScheduleItem>() }
    val savedWeek = normalizeWeekSchedule(workSchedules[selectedEmployeeId])

    LaunchedEffect(selectedEmployeeId, workSchedules[selectedEmployeeId]) {
        draftWeek.clear()
        draftWeek.addAll(normalizeWeekSchedule(workSchedules[selectedEmployeeId]))
    }

    val quickShiftTemplates = listOf(
        "5:30 AM - 2:00 PM" to "Cook Line",
        "6:00 AM - 2:30 PM" to "Main Kitchen",
        "11:00 AM - 7:30 PM" to "Tray Line",
        "12:00 PM - 8:30 PM" to "Dish Room",
        "7:00 AM - 3:30 PM" to "Dietary Office"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CarbonSteelBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .testTag("manager_schedule_input_panel")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = DietarySalmonPink,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    DietarySectionTitle(
                        text = "Manager Work Schedule Input",
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Select an employee, enter shift hours & stations for Mon–Sun, and save to update all staff charts.",
                        fontSize = 11.sp,
                        color = DietaryOnFlatBlackMuted
                    )
                }
            }

            // Step 1: Select Employee
            Text(
                text = "1. Select Staff Member",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = DietaryTealAccent
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allUsers, key = { it.id }) { emp ->
                    TealHighlightPill(
                        label = emp.name,
                        isSelected = emp.id == selectedEmployeeId,
                        onClick = { selectedEmployeeId = emp.id },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("schedule_input_select_${emp.id}")
                    )
                }
            }

            // Step 2: Quick-Fill Shift Presets for Working Days
            Text(
                text = "2. Quick-Fill Working Days (Optional)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = DietaryTealAccent
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickShiftTemplates) { (hours, defaultStation) ->
                    OutlinedButton(
                        onClick = {
                            for (i in draftWeek.indices) {
                                if (!draftWeek[i].isOff) {
                                    draftWeek[i] = draftWeek[i].copy(
                                        shiftTime = hours,
                                        stationArea = draftWeek[i].stationArea.takeIf {
                                            it.isNotBlank() && it != "Scheduled Rest Day"
                                        } ?: defaultStation
                                    )
                                }
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("$hours ($defaultStation)", fontSize = 10.sp)
                    }
                }
            }

            // Step 3: Mon-Sun Schedule Inputs
            Text(
                text = "3. Weekly Shift Inputs for ${selectedEmployee?.name ?: "Employee"}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = DietaryTealAccent
            )

            draftWeek.forEachIndexed { index, item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (item.isOff) DietaryFlatBlackElevated.copy(alpha = 0.55f)
                            else DietaryFlatBlackElevated
                        )
                        .border(0.8.dp, CarbonSteelBorder.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.dayOfWeek,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (item.isOff) DietaryOnFlatBlackMuted else Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (item.isOff) "OFF Day" else "Working",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (item.isOff) DietaryOnFlatBlackMuted else ComplianceSafeGreen
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = !item.isOff,
                                onCheckedChange = { working ->
                                    draftWeek[index] = if (working) {
                                        val previousWork = savedWeek.getOrNull(index)
                                            ?.takeIf { !it.isOff && it.shiftTime != "OFF" }
                                        item.copy(
                                            isOff = false,
                                            shiftTime = previousWork?.shiftTime ?: "6:00 AM - 2:30 PM",
                                            stationArea = previousWork?.stationArea ?: "Main Kitchen"
                                        )
                                    } else {
                                        item.copy(
                                            isOff = true,
                                            shiftTime = "OFF",
                                            stationArea = "Scheduled Rest Day"
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("schedule_working_switch_$index")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = item.dateLabel,
                            onValueChange = { draftWeek[index] = item.copy(dateLabel = it) },
                            label = { Text("Date", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(0.34f)
                        )
                        OutlinedTextField(
                            value = item.shiftTime,
                            onValueChange = {
                                draftWeek[index] = item.copy(
                                    shiftTime = it,
                                    isOff = it.trim().equals("OFF", ignoreCase = true)
                                )
                            },
                            label = { Text("Shift Hours", fontSize = 10.sp) },
                            placeholder = { Text("6:00 AM - 2:30 PM") },
                            singleLine = true,
                            enabled = !item.isOff,
                            modifier = Modifier
                                .weight(0.66f)
                                .testTag("schedule_hours_input_$index")
                        )
                    }

                    OutlinedTextField(
                        value = item.stationArea,
                        onValueChange = { draftWeek[index] = item.copy(stationArea = it) },
                        label = { Text("Assigned Station / Area", fontSize = 10.sp) },
                        singleLine = true,
                        enabled = !item.isOff,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    val cleaned = draftWeek.map { day ->
                        val off = day.isOff || day.shiftTime.trim().equals("OFF", ignoreCase = true)
                        day.copy(
                            shiftTime = if (off) "OFF" else day.shiftTime.trim().ifBlank { "6:00 AM - 2:30 PM" },
                            stationArea = if (off) "Scheduled Rest Day" else day.stationArea.trim().ifBlank { "Main Kitchen" },
                            dateLabel = day.dateLabel.trim(),
                            isOff = off
                        )
                    }
                    onSaveEmployeeSchedule(selectedEmployeeId, cleaned)
                },
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("manager_save_schedule_btn")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Save Schedule for ${selectedEmployee?.name ?: "Employee"}",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Reusable single-cell shift editor dialog for Manager taps on the Master Schedule Chart.
 */
@Composable
fun ManagerSingleShiftDialog(
    employeeName: String,
    initialItem: WorkScheduleItem,
    onDismiss: () -> Unit,
    onSave: (WorkScheduleItem) -> Unit
) {
    var dayInput by remember(initialItem) { mutableStateOf(initialItem.dayOfWeek) }
    var dateInput by remember(initialItem) { mutableStateOf(initialItem.dateLabel) }
    var timeInput by remember(initialItem) { mutableStateOf(initialItem.shiftTime) }
    var stationInput by remember(initialItem) { mutableStateOf(initialItem.stationArea) }
    var isOffDay by remember(initialItem) { mutableStateOf(initialItem.isOff) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit $employeeName — ${initialItem.dayOfWeek}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dateInput,
                    onValueChange = { dateInput = it },
                    label = { Text("Date Label (e.g. Nov 12)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timeInput,
                    onValueChange = { timeInput = it },
                    label = { Text("Shift Hours (e.g. 5:30 AM - 2:00 PM or OFF)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = stationInput,
                    onValueChange = { stationInput = it },
                    label = { Text("Assigned Kitchen Station") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        isOffDay = !isOffDay
                        if (isOffDay) {
                            timeInput = "OFF"
                            stationInput = "Scheduled Rest Day"
                        } else if (timeInput == "OFF") {
                            timeInput = "6:00 AM - 2:30 PM"
                            stationInput = "Main Kitchen"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isOffDay) DietaryNavySecondary else Color.Gray
                    ),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = if (isOffDay) "Status: SCHEDULED OFF" else "Set as Scheduled OFF",
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val off = isOffDay || timeInput.trim().equals("OFF", ignoreCase = true)
                    onSave(
                        initialItem.copy(
                            dayOfWeek = dayInput,
                            dateLabel = dateInput.trim(),
                            shiftTime = if (off) "OFF" else timeInput.trim().ifBlank { "6:00 AM - 2:30 PM" },
                            stationArea = if (off) "Scheduled Rest Day" else stationInput.trim().ifBlank { "Main Kitchen" },
                            isOff = off
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Save Shift")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
