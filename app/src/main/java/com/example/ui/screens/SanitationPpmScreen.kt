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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SanitationLog
import com.example.ui.components.DietarySectionTitle
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietaryTealPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SanitationPpmScreen(
    sanitationLogs: List<SanitationLog>,
    isManager: Boolean = false,
    onAddSanitationLog: (String, String, Int, Int, Int, Double, String?) -> Unit,
    onAdminEditSanitationLog: (SanitationLog) -> Unit = {}
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingLog by remember { mutableStateOf<SanitationLog?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("sanitation_ppm_screen"),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = DietaryTealPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            DietarySectionTitle(
                                text = "Chemical Sanitizer PPM Standards" + if (isManager) " [Admin Edit Enabled]" else "",
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "• Quaternary Ammonium (Quat): 200 to 400 PPM (Target: 200 PPM). Water temp >= 75°F.\n" +
                            "• Chlorine (Bleach): 50 to 100 PPM (Target: 50-75 PPM). Water temp 75°F-100°F.\n" +
                            "• Submerge test strip for 10s (Quat) or instant dip (Chlorine). Test every 2 hours or when water becomes cloudy.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (sanitationLogs.isEmpty()) {
                item { EmptyLogsView("No sanitation test strips logged today.") }
            } else {
                items(sanitationLogs) { log ->
                    SanitationLogCard(
                        log = log,
                        isManager = isManager,
                        onEdit = { editingLog = log }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_sanitation_fab")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Log PPM Level", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }

    if (showAddDialog) {
        AddSanitationDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { type, location, ppm, min, max, temp, corrective ->
                onAddSanitationLog(type, location, ppm, min, max, temp, corrective)
                showAddDialog = false
            }
        )
    }

    // Modal: Admin Edit Sanitation Log
    if (editingLog != null) {
        val sLog = editingLog!!
        var locationInput by remember { mutableStateOf(sLog.stationLocation) }
        var typeInput by remember { mutableStateOf(sLog.sanitizerType) }
        var ppmInput by remember { mutableStateOf(sLog.ppmLevel.toString()) }
        var waterTempInput by remember { mutableStateOf(sLog.waterTempF.toString()) }
        var correctiveInput by remember { mutableStateOf(sLog.correctiveAction ?: "") }

        val isQuat = typeInput.contains("Quat", ignoreCase = true)
        val minPpm = if (isQuat) 200 else 50
        val maxPpm = if (isQuat) 400 else 100

        AlertDialog(
            onDismissRequest = { editingLog = null },
            title = { Text("Admin: Edit Sanitation PPM Log", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = locationInput,
                        onValueChange = { locationInput = it },
                        label = { Text("Station Location") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = ppmInput,
                        onValueChange = { ppmInput = it },
                        label = { Text("PPM Test Strip Value") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = waterTempInput,
                        onValueChange = { waterTempInput = it },
                        label = { Text("Water Temperature (°F)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = correctiveInput,
                        onValueChange = { correctiveInput = it },
                        label = { Text("Corrective Action Taken") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newPpm = ppmInput.toIntOrNull() ?: sLog.ppmLevel
                        val isPass = newPpm in minPpm..maxPpm
                        val updated = sLog.copy(
                            stationLocation = locationInput,
                            ppmLevel = newPpm,
                            waterTempF = waterTempInput.toDoubleOrNull() ?: sLog.waterTempF,
                            isCompliant = isPass,
                            correctiveAction = if (!isPass) correctiveInput.ifBlank { "Supervisor amended entry" } else null
                        )
                        onAdminEditSanitationLog(updated)
                        editingLog = null
                    }
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingLog = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun SanitationLogCard(
    log: SanitationLog,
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
                    Text(log.stationLocation, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(
                        "${log.sanitizerType} • $dateStr",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (log.isCompliant) ComplianceSafeGreenBg else ComplianceAlertRedBg,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            "${log.ppmLevel} PPM",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = if (log.isCompliant) ComplianceSafeGreen else ComplianceAlertRed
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Standard: ${log.targetMinPpm}-${log.targetMaxPpm} PPM | Water: ${log.waterTempF}°F",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Staff: ${log.loggedByStaffName}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (!log.isCompliant) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ComplianceAlertRedBg, RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = ComplianceAlertRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("NON-COMPLIANT SANITIZER PPM", color = ComplianceAlertRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Text(
                            "Corrective Action: ${log.correctiveAction ?: "Remade sanitizer solution with correct chemical ratio"}",
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddSanitationDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, Int, Int, Double, String?) -> Unit
) {
    var sanitizerType by remember { mutableStateOf("Quaternary Ammonium (Quat)") }
    var location by remember { mutableStateOf("3-Compartment Sink (Sanitizer Bay 3)") }
    var ppmInput by remember { mutableStateOf("300") }
    var waterTempInput by remember { mutableStateOf("77.0") }
    var correctiveAction by remember { mutableStateOf("") }

    val isQuat = sanitizerType.contains("Quat", ignoreCase = true)
    val minPpm = if (isQuat) 200 else 50
    val maxPpm = if (isQuat) 400 else 100

    val ppmVal = ppmInput.toIntOrNull() ?: 0
    val isCompliant = ppmVal in minPpm..maxPpm

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Sanitizer PPM Level", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TempTypeChip("Quat (200-400 PPM)", isQuat) {
                        sanitizerType = "Quaternary Ammonium (Quat)"
                        ppmInput = "300"
                    }
                    TempTypeChip("Chlorine (50-100 PPM)", !isQuat) {
                        sanitizerType = "Chlorine (Bleach)"
                        ppmInput = "75"
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Station / Bucket Location") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = ppmInput,
                    onValueChange = { ppmInput = it },
                    label = { Text("PPM Test Strip Reading") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = waterTempInput,
                    onValueChange = { waterTempInput = it },
                    label = { Text("Water Temperature (°F)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Target: $minPpm-$maxPpm PPM", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        if (isCompliant) "COMPLIANT" else "NON-COMPLIANT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCompliant) ComplianceSafeGreen else ComplianceAlertRed
                    )
                }

                if (!isCompliant) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = correctiveAction,
                        onValueChange = { correctiveAction = it },
                        label = { Text("Corrective Action Taken") },
                        placeholder = { Text("e.g. Added chemical concentrate to reach 200 PPM") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        sanitizerType,
                        location,
                        ppmVal,
                        minPpm,
                        maxPpm,
                        waterTempInput.toDoubleOrNull() ?: 75.0,
                        if (!isCompliant) correctiveAction.ifBlank { "Solution emptied and remade with accurate chemical dosage" } else null
                    )
                },
                enabled = location.isNotBlank() && ppmInput.isNotBlank()
            ) {
                Text("Save PPM Log")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
