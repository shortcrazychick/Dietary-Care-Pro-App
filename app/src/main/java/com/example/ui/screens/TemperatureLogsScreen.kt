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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DishMachineLog
import com.example.data.model.TempLog
import com.example.data.model.TempLogType
import com.example.ui.components.DietaryCarbonTabRow
import com.example.ui.components.DietaryFoodThemeBanner
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.TealHighlightPill
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemperatureLogsScreen(
    tempLogs: List<TempLog>,
    dishMachineLogs: List<DishMachineLog>,
    isManager: Boolean = false,
    onAddTempLog: (TempLogType, String, Double, Double?, Double?, String, String?) -> Unit,
    onAddDishMachineLog: (String, Double, Double, Int?, Int, Boolean, String, String?) -> Unit,
    onAdminEditTempLog: (TempLog) -> Unit = {},
    onAdminEditDishMachineLog: (DishMachineLog) -> Unit = {}
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showAddTempDialog by remember { mutableStateOf(false) }
    var showAddDishDialog by remember { mutableStateOf(false) }

    // Admin edit state
    var editingTempLog by remember { mutableStateOf<TempLog?>(null) }
    var editingDishMachineLog by remember { mutableStateOf<DishMachineLog?>(null) }

    val tabs = listOf("Coolers & Freezers", "Food Temperatures", "Dish Machine")

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            DietaryCarbonTabRow(
                tabs = tabs,
                selectedIndex = selectedTabIndex,
                onSelectTab = { selectedTabIndex = it }
            )

            when (selectedTabIndex) {
                0 -> {
                    // Refrigerator & Freezer Logs
                    val coolerLogs = tempLogs.filter {
                        it.logType == TempLogType.REFRIGERATOR || it.logType == TempLogType.FREEZER
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("cooler_logs_list"),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            DietaryFoodThemeBanner(
                                imageRes = R.drawable.img_dietary_kitchen_prep,
                                imageDescription = "Stainless steel commercial dietary prep station and cold storage",
                                eyebrow = "CRITICAL CONTROL POINT",
                                title = "Cold Storage & Prep Line Safety",
                                subtitle = "Real-time temperature logs enforced to Iowa DIA 481-58 mandates.",
                                heightDp = 104
                            )
                        }
                        item {
                            ComplianceStandardInfoBox(
                                title = "Iowa DIA Cold Storage Standards" + if (isManager) " [Admin Edit Enabled]" else "",
                                details = "Refrigerators & Walk-in Coolers: <= 40°F | Freezers: <= 0°F (solidly frozen). Logged at start of every shift."
                            )
                        }
                        if (coolerLogs.isEmpty()) {
                            item { EmptyLogsView("No cooler or freezer temperatures logged yet.") }
                        } else {
                            items(coolerLogs) { log ->
                                TempLogCard(
                                    log = log,
                                    isManager = isManager,
                                    onEdit = { editingTempLog = log }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    // Food Temperature Logs (Cooking CCP, Hot Hold, Cold Hold)
                    val foodLogs = tempLogs.filter {
                        it.logType == TempLogType.COOKING_CCP || it.logType == TempLogType.HOT_HOLDING || it.logType == TempLogType.COLD_HOLDING
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("food_logs_list"),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            ComplianceStandardInfoBox(
                                title = "FDA & Iowa Food Temperature Rules" + if (isManager) " [Admin Edit Enabled]" else "",
                                details = "Poultry/Stuffed: >= 165°F | Ground Meats: >= 155°F | Hot Holding Steam Table: >= 135°F | Cold Line Holding: <= 41°F."
                            )
                        }
                        if (foodLogs.isEmpty()) {
                            item { EmptyLogsView("No food temperatures logged yet.") }
                        } else {
                            items(foodLogs) { log ->
                                TempLogCard(
                                    log = log,
                                    isManager = isManager,
                                    onEdit = { editingTempLog = log }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    // Dish Machine Logs
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("dish_machine_logs_list"),
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isManager) {
                            item {
                                ComplianceStandardInfoBox(
                                    title = "Dish Machine Sanitizing Mandates [Admin Edit Enabled]",
                                    details = "High-Temp: Wash >= 150°F / 160°F, Final Rinse >= 180°F (160°F thermo-label). Low-Temp Chemical: Wash >= 120°F, Rinse >= 120°F with 50-100 PPM Chlorine."
                                )
                            }
                        }
                        if (dishMachineLogs.isEmpty()) {
                            item { EmptyLogsView("No dish machine wash runs recorded yet.") }
                        } else {
                            items(dishMachineLogs) { log ->
                                DishMachineLogCard(
                                    log = log,
                                    isManager = isManager,
                                    onEdit = { editingDishMachineLog = log }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = {
                if (selectedTabIndex == 2) showAddDishDialog = true else showAddTempDialog = true
            },
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_log_fab")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (selectedTabIndex == 2) "Log Dish Machine" else "Log Temperature",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }

    // Modal: Record Temperature
    if (showAddTempDialog) {
        AddTempLogDialog(
            initialType = if (selectedTabIndex == 0) TempLogType.REFRIGERATOR else TempLogType.COOKING_CCP,
            onDismiss = { showAddTempDialog = false },
            onConfirm = { type, name, temp, min, max, meal, corrective ->
                onAddTempLog(type, name, temp, min, max, meal, corrective)
                showAddTempDialog = false
            }
        )
    }

    // Modal: Record Dish Machine Run
    if (showAddDishDialog) {
        AddDishMachineDialog(
            onDismiss = { showAddDishDialog = false },
            onConfirm = { type, wash, rinse, ppm, psi, passed, meal, corrective ->
                onAddDishMachineLog(type, wash, rinse, ppm, psi, passed, meal, corrective)
                showAddDishDialog = false
            }
        )
    }

    // Modal: Admin Edit Temperature Log
    if (editingTempLog != null) {
        val log = editingTempLog!!
        var nameInput by remember { mutableStateOf(log.itemOrUnitName) }
        var tempInput by remember { mutableStateOf(log.temperatureF.toString()) }
        var mealInput by remember { mutableStateOf(log.mealOrShiftPeriod) }
        var correctiveInput by remember { mutableStateOf(log.correctiveAction ?: "") }

        AlertDialog(
            onDismissRequest = { editingTempLog = null },
            title = { Text("Admin: Edit Temperature Log", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Item / Equipment Unit Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = tempInput,
                        onValueChange = { tempInput = it },
                        label = { Text("Recorded Temperature (°F)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = mealInput,
                        onValueChange = { mealInput = it },
                        label = { Text("Shift / Meal Period") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = correctiveInput,
                        onValueChange = { correctiveInput = it },
                        label = { Text("Corrective Action (if out of range)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newTemp = tempInput.toDoubleOrNull() ?: log.temperatureF
                        val isOut = (log.safeMinF != null && newTemp < log.safeMinF) || (log.safeMaxF != null && newTemp > log.safeMaxF)
                        val updated = log.copy(
                            itemOrUnitName = nameInput,
                            temperatureF = newTemp,
                            mealOrShiftPeriod = mealInput,
                            isOutOfRange = isOut,
                            correctiveAction = if (isOut) correctiveInput.ifBlank { "Supervisor amended entry" } else null
                        )
                        onAdminEditTempLog(updated)
                        editingTempLog = null
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTempLog = null }) { Text("Cancel") }
            }
        )
    }

    // Modal: Admin Edit Dish Machine Log
    if (editingDishMachineLog != null) {
        val dLog = editingDishMachineLog!!
        var washInput by remember { mutableStateOf(dLog.washTempF.toString()) }
        var rinseInput by remember { mutableStateOf(dLog.rinseTempF.toString()) }
        var pressureInput by remember { mutableStateOf(dLog.pressurePsi.toString()) }
        var passedLabel by remember { mutableStateOf(dLog.thermoLabelPassed) }
        var mealInput by remember { mutableStateOf(dLog.mealService) }
        var correctiveInput by remember { mutableStateOf(dLog.correctiveAction ?: "") }

        AlertDialog(
            onDismissRequest = { editingDishMachineLog = null },
            title = { Text("Admin: Edit Dish Machine Log", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = washInput,
                        onValueChange = { washInput = it },
                        label = { Text("Wash Tank Temp (°F)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rinseInput,
                        onValueChange = { rinseInput = it },
                        label = { Text("Final Rinse Temp (°F)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = mealInput,
                        onValueChange = { mealInput = it },
                        label = { Text("Meal Service / Dish Run") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("160°F Thermo-Label Changed to Black?", fontSize = 12.sp)
                        Button(
                            onClick = { passedLabel = !passedLabel },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (passedLabel) ComplianceSafeGreen else ComplianceAlertRed
                            )
                        ) {
                            Text(if (passedLabel) "YES" else "NO", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val wash = washInput.toDoubleOrNull() ?: dLog.washTempF
                        val rinse = rinseInput.toDoubleOrNull() ?: dLog.rinseTempF
                        val isPass = wash >= 150.0 && rinse >= 180.0 && passedLabel
                        val updated = dLog.copy(
                            washTempF = wash,
                            rinseTempF = rinse,
                            pressurePsi = pressureInput.toIntOrNull() ?: dLog.pressurePsi,
                            thermoLabelPassed = passedLabel,
                            mealService = mealInput,
                            isCompliant = isPass,
                            correctiveAction = if (!isPass) correctiveInput.ifBlank { "Serviced machine" } else null
                        )
                        onAdminEditDishMachineLog(updated)
                        editingDishMachineLog = null
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingDishMachineLog = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun TempLogCard(
    log: TempLog,
    isManager: Boolean = false,
    onEdit: () -> Unit = {}
) {
    val dateStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(log.timestamp))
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
                    Text(log.itemOrUnitName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        "${log.logType.name.replace("_", " ")} • $dateStr",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (log.isOutOfRange) ComplianceAlertRedBg else ComplianceSafeGreenBg,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "${log.temperatureF}°F",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = if (log.isOutOfRange) ComplianceAlertRed else ComplianceSafeGreen
                        )
                    }

                    if (isManager) {
                        IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Admin Edit",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Logged by: ${log.loggedByStaffName} (${log.mealOrShiftPeriod})",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (log.isOutOfRange) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ComplianceAlertRedBg, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ComplianceAlertRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "CRITICAL CONTROL POINT DEVIATION",
                                color = ComplianceAlertRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                        Text(
                            text = "Corrective Action: ${log.correctiveAction ?: "None recorded"}",
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DishMachineLogCard(
    log: DishMachineLog,
    isManager: Boolean = false,
    onEdit: () -> Unit = {}
) {
    val dateStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(log.timestamp))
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
                    Text(log.machineType, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("$dateStr • ${log.mealService}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (log.isCompliant) ComplianceSafeGreenBg else ComplianceAlertRedBg,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            if (log.isCompliant) "PASSED" else "NEEDS SERVICE",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (log.isCompliant) ComplianceSafeGreen else ComplianceAlertRed
                        )
                    }

                    if (isManager) {
                        IconButton(onClick = onEdit) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Admin Edit",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Wash: ${log.washTempF}°F", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Final Rinse: ${log.rinseTempF}°F", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("Pressure: ${log.pressurePsi} PSI", fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "160°F Thermo-Label Turned Black: ${if (log.thermoLabelPassed) "YES (Compliant)" else "NO"} • Operator: ${log.loggedByStaffName}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!log.isCompliant && log.correctiveAction != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Corrective Action: ${log.correctiveAction}",
                    color = ComplianceAlertRed,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ComplianceStandardInfoBox(title: String, details: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                DietarySectionTitle(text = title, fontSize = 13.sp)
                Text(details, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
            }
        }
    }
}

@Composable
fun EmptyLogsView(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = DietaryOnFlatBlackMuted, fontSize = 12.sp)
    }
}

@Composable
fun AddTempLogDialog(
    initialType: TempLogType,
    onDismiss: () -> Unit,
    onConfirm: (TempLogType, String, Double, Double?, Double?, String, String?) -> Unit
) {
    var selectedType by remember { mutableStateOf(initialType) }
    var itemOrUnitName by remember {
        mutableStateOf(
            if (initialType == TempLogType.REFRIGERATOR) "Walk-in Cooler #1"
            else if (initialType == TempLogType.FREEZER) "Walk-in Freezer #1"
            else "Roasted Turkey Breast"
        )
    }
    var tempInput by remember {
        mutableStateOf(
            if (initialType == TempLogType.REFRIGERATOR) "37.0"
            else if (initialType == TempLogType.FREEZER) "-2.0"
            else "168.0"
        )
    }
    var mealPeriod by remember { mutableStateOf("Lunch Service") }
    var correctiveAction by remember { mutableStateOf("") }

    val safeMin: Double? = when (selectedType) {
        TempLogType.REFRIGERATOR -> 32.0
        TempLogType.FREEZER -> -20.0
        TempLogType.COOKING_CCP -> 165.0
        TempLogType.HOT_HOLDING -> 135.0
        TempLogType.COLD_HOLDING -> 32.0
    }
    val safeMax: Double? = when (selectedType) {
        TempLogType.REFRIGERATOR -> 40.0
        TempLogType.FREEZER -> 0.0
        TempLogType.COOKING_CCP -> null
        TempLogType.HOT_HOLDING -> null
        TempLogType.COLD_HOLDING -> 41.0
    }

    val tempVal = tempInput.toDoubleOrNull() ?: 0.0
    val isOutOfRange = (safeMin != null && tempVal < safeMin) || (safeMax != null && tempVal > safeMax)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Temperature", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TempTypeChip("Cooler", selectedType == TempLogType.REFRIGERATOR) {
                        selectedType = TempLogType.REFRIGERATOR
                        itemOrUnitName = "Walk-in Cooler #1"
                        tempInput = "37.0"
                    }
                    TempTypeChip("Freezer", selectedType == TempLogType.FREEZER) {
                        selectedType = TempLogType.FREEZER
                        itemOrUnitName = "Main Walk-in Freezer"
                        tempInput = "-2.0"
                    }
                    TempTypeChip("Cooking", selectedType == TempLogType.COOKING_CCP) {
                        selectedType = TempLogType.COOKING_CCP
                        itemOrUnitName = "Baked Chicken Breast"
                        tempInput = "168.0"
                    }
                    TempTypeChip("Hot Hold", selectedType == TempLogType.HOT_HOLDING) {
                        selectedType = TempLogType.HOT_HOLDING
                        itemOrUnitName = "Steam Table Soup Well"
                        tempInput = "150.0"
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = itemOrUnitName,
                    onValueChange = { itemOrUnitName = it },
                    label = { Text("Item / Equipment Unit Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = tempInput,
                    onValueChange = { tempInput = it },
                    label = { Text("Temperature (°F)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                val rangeText = if (safeMax != null && safeMin != null) "$safeMin°F to $safeMax°F"
                else if (safeMin != null) ">= $safeMin°F" else "<= $safeMax°F"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Iowa DIA Safe Range: $rangeText", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        if (isOutOfRange) "OUT OF RANGE" else "SAFE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOutOfRange) ComplianceAlertRed else ComplianceSafeGreen
                    )
                }

                if (isOutOfRange) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = correctiveAction,
                        onValueChange = { correctiveAction = it },
                        label = { Text("Mandatory Corrective Action") },
                        placeholder = { Text("e.g. Returned to oven to reach 165°F") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalTemp = tempInput.toDoubleOrNull() ?: 0.0
                    onConfirm(
                        selectedType,
                        itemOrUnitName,
                        finalTemp,
                        safeMin,
                        safeMax,
                        mealPeriod,
                        if (isOutOfRange) correctiveAction.ifBlank { "Immediate supervisor notified & corrective action initiated" } else null
                    )
                },
                enabled = tempInput.isNotBlank() && itemOrUnitName.isNotBlank()
            ) {
                Text("Save Log")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun TempTypeChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    TealHighlightPill(
        label = label,
        isSelected = isSelected,
        onClick = onClick
    )
}

@Composable
fun AddDishMachineDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Double, Int?, Int, Boolean, String, String?) -> Unit
) {
    var machineType by remember { mutableStateOf("") }
    var washTempInput by remember { mutableStateOf("") }
    var rinseTempInput by remember { mutableStateOf("") }
    var pressureInput by remember { mutableStateOf("") }
    var labelPassed by remember { mutableStateOf(true) }
    var mealService by remember { mutableStateOf("") }
    var correctiveAction by remember { mutableStateOf("") }

    val washTemp = washTempInput.toDoubleOrNull()
    val rinseTemp = rinseTempInput.toDoubleOrNull()
    val pressurePsi = pressureInput.toIntOrNull()
    val canSave = washTemp != null && rinseTemp != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Commercial Dish Machine", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = machineType,
                    onValueChange = { machineType = it },
                    label = { Text("Machine Type / Station") },
                    placeholder = { Text("Enter machine name or type") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = mealService,
                    onValueChange = { mealService = it },
                    label = { Text("Meal Service / Run") },
                    placeholder = { Text("Enter meal period") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = washTempInput,
                    onValueChange = { washTempInput = it },
                    label = { Text("Wash Tank Temp (°F)") },
                    placeholder = { Text("Enter temperature") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rinseTempInput,
                    onValueChange = { rinseTempInput = it },
                    label = { Text("Final Rinse Temp (°F)") },
                    placeholder = { Text("Enter temperature") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = pressureInput,
                    onValueChange = { pressureInput = it },
                    label = { Text("Rinse Pressure (PSI)") },
                    placeholder = { Text("Enter PSI") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Thermo-Label Passed?", fontSize = 12.sp)
                    Button(
                        onClick = { labelPassed = !labelPassed },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (labelPassed) ComplianceSafeGreen else ComplianceAlertRed
                        )
                    ) {
                        Text(if (labelPassed) "YES" else "NO", fontSize = 11.sp)
                    }
                }
                if (!labelPassed) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = correctiveAction,
                        onValueChange = { correctiveAction = it },
                        label = { Text("Corrective Action") },
                        placeholder = { Text("Describe action taken") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    onConfirm(
                        machineType.trim().ifBlank { "Dish Machine" },
                        washTemp ?: 0.0,
                        rinseTemp ?: 0.0,
                        null,
                        pressurePsi ?: 0,
                        labelPassed,
                        mealService.trim().ifBlank { "Unlisted Run" },
                        if (!labelPassed) correctiveAction.trim().ifBlank { null } else null
                    )
                }
            ) {
                Text("Save Cycle")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
