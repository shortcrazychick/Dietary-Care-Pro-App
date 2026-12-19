package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.ai.AiUiState
import com.example.data.model.ChatMessage
import com.example.ui.components.AddEmergencyAlertDialog
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.StateRegulationsRepository
import com.example.data.model.StateRegulatoryInfo
import com.example.data.model.TempLog
import com.example.data.model.TempLogType
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.DietaryNavySecondary
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UrgentPushAlertComposerCard(
    broadcastInput: String,
    onInputChange: (String) -> Unit,
    aiDraftState: AiUiState,
    urgentAlerts: List<ChatMessage>,
    onBroadcastAlert: (String) -> Unit,
    onDraftWithAi: (String) -> Unit
) {
    var showAddEmergencyAlertDialog by remember { mutableStateOf(false) }
    val quickTemplates = listOf(
        "State Health Surveyor is on-site. Verify all coolers <= 40F & sanitize logs now.",
        "Walk-In Cooler #1 door seal check: confirm temp <= 40F immediately.",
        "Isolation Wing Norovirus Protocol: switch to disposable trays & 1000 PPM bleach.",
        "Boil Water Advisory active: halt ice machines & use bottled water for prep."
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_urgent_broadcast_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = ComplianceAlertRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Broadcast Urgent Push Alert",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = DietarySalmonPink
                    )
                }
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "${urgentAlerts.size} Active",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                "Push emergency notices directly to all active employee screens and pin them in Team Chat.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("Quick Compliance Templates:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickTemplates) { template ->
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .clickable { onInputChange(template) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(template.take(36) + "...", fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = broadcastInput,
                onValueChange = onInputChange,
                label = { Text("Urgent Push Alert Message") },
                placeholder = { Text("Type urgent alert or enter a short topic for Gemini AI to draft...") },
                modifier = Modifier.fillMaxWidth().testTag("admin_broadcast_input"),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Powered by Firebase AI Logic: tap Draft with AI to turn a short topic into a clear floor alert.",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (aiDraftState is AiUiState.Error) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = aiDraftState.message,
                    fontSize = 11.sp,
                    color = ComplianceAlertRed
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onDraftWithAi(broadcastInput) },
                    enabled = aiDraftState !is AiUiState.Loading && aiDraftState !is AiUiState.Streaming,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.tertiary
                    ),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_ai_draft_alert_btn")
                ) {
                    if (aiDraftState is AiUiState.Loading || aiDraftState is AiUiState.Streaming) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Drafting...", fontSize = 12.sp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Draft with AI", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Button(
                    onClick = {
                        if (broadcastInput.isNotBlank()) {
                            onBroadcastAlert(broadcastInput)
                            onInputChange("")
                        }
                    },
                    enabled = broadcastInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ComplianceAlertRed),
                    modifier = Modifier.weight(1.1f).heightIn(min = 48.dp).testTag("broadcast_alert_btn")
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Push Alert Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showAddEmergencyAlertDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("admin_add_emergency_alert_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = ComplianceAlertRed)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Emergency Alert", fontWeight = FontWeight.Bold, color = ComplianceAlertRed)
            }

            if (urgentAlerts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Recent Active Broadcasts:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                urgentAlerts.take(3).forEach { alert ->
                    val timeStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(alert.timestamp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .background(ComplianceAlertRedBg.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = ComplianceAlertRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(alert.messageText, fontSize = 11.sp, color = Color.White, lineHeight = 14.sp)
                            Text("${alert.senderName} • $timeStr", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showAddEmergencyAlertDialog) {
        AddEmergencyAlertDialog(
            onDismiss = { showAddEmergencyAlertDialog = false },
            onPost = { alertBody ->
                onBroadcastAlert(alertBody)
                showAddEmergencyAlertDialog = false
            }
        )
    }
}

@Composable
fun RealTimeTempLogAdminCard(
    log: TempLog,
    onEditLog: () -> Unit
) {
    val timeStr = SimpleDateFormat("h:mm a, MMM d", Locale.getDefault()).format(Date(log.timestamp))
    val typeLabel = when (log.logType) {
        TempLogType.REFRIGERATOR -> "Cooler"
        TempLogType.FREEZER -> "Freezer"
        TempLogType.COOKING_CCP -> "Cook CCP"
        TempLogType.HOT_HOLDING -> "Hot Hold"
        TempLogType.COLD_HOLDING -> "Cold Hold"
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (log.isOutOfRange) ComplianceAlertRedBg.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_realtime_temp_${log.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (log.isOutOfRange) ComplianceAlertRed else DietaryTealPrimary,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(typeLabel, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = log.itemOrUnitName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Text(
                    text = "${log.temperatureF}°F",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = if (log.isOutOfRange) ComplianceAlertRed else ComplianceSafeGreen
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${log.loggedByStaffName} • ${log.mealOrShiftPeriod}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(timeStr, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (!log.correctiveAction.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Corrective Action: ${log.correctiveAction}",
                    fontSize = 11.sp,
                    color = ComplianceAlertRed,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val safeRange = when {
                    log.safeMinF != null && log.safeMaxF != null -> "${log.safeMinF}°F – ${log.safeMaxF}°F"
                    log.safeMinF != null -> ">= ${log.safeMinF}°F"
                    log.safeMaxF != null -> "<= ${log.safeMaxF}°F"
                    else -> "Standard"
                }
                Text("Target Range: $safeRange", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(
                    onClick = onEditLog,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("admin_edit_temp_btn_${log.id}")
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Temp", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Edit", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun AdminInlineEditTempDialog(
    log: TempLog,
    onDismiss: () -> Unit,
    onSave: (TempLog) -> Unit
) {
    var unitName by remember { mutableStateOf(log.itemOrUnitName) }
    var tempText by remember { mutableStateOf(log.temperatureF.toString()) }
    var mealPeriod by remember { mutableStateOf(log.mealOrShiftPeriod) }
    var correctiveAction by remember { mutableStateOf(log.correctiveAction ?: "") }

    val parsedTemp = tempText.toDoubleOrNull() ?: log.temperatureF
    val outOfRange = (log.safeMinF != null && parsedTemp < log.safeMinF) ||
            (log.safeMaxF != null && parsedTemp > log.safeMaxF)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Thermostat, contentDescription = null, tint = DietaryTealPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Employee Temp Log", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Logged by ${log.loggedByStaffName}. Manager edits adjust compliance status automatically.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = unitName,
                    onValueChange = { unitName = it },
                    label = { Text("Unit / Food Item") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it },
                    label = { Text("Temperature (°F)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = mealPeriod,
                    onValueChange = { mealPeriod = it },
                    label = { Text("Meal / Shift Period") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = correctiveAction,
                    onValueChange = { correctiveAction = it },
                    label = { Text("Corrective Action / Manager Note") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        log.copy(
                            itemOrUnitName = unitName.trim(),
                            temperatureF = parsedTemp,
                            isOutOfRange = outOfRange,
                            mealOrShiftPeriod = mealPeriod.trim(),
                            correctiveAction = correctiveAction.trim().ifBlank { null }
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ManualEditModeBannerCard(
    isManualEditMode: Boolean,
    totalDocsCount: Int,
    onToggleEditMode: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isManualEditMode) {
                MaterialTheme.colorScheme.tertiaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("admin_manual_edit_toggle_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isManualEditMode) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.outline
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isManualEditMode) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (isManualEditMode) "Manual Edit Mode: ON" else "Manual Edit Mode: LOCKED",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isManualEditMode) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = if (isManualEditMode) {
                            "$totalDocsCount State Health & Dietary SOP chapters unlocked for text editing."
                        } else {
                            "Manuals locked for staff read-only safety review."
                        },
                        fontSize = 11.sp,
                        color = if (isManualEditMode) {
                            MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            Switch(
                checked = isManualEditMode,
                onCheckedChange = onToggleEditMode,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onTertiary,
                    checkedTrackColor = MaterialTheme.colorScheme.tertiary
                ),
                modifier = Modifier.testTag("admin_manual_edit_mode_switch")
            )
        }
    }
}

@Composable
fun GeminiDietaryAdvisorPanel(
    aiUiState: AiUiState,
    stateInfo: StateRegulatoryInfo = StateRegulationsRepository.getStateByCode("IA"),
    onRunLiveAuditBrief: () -> Unit,
    onAskQuestion: (String) -> Unit,
    onClear: () -> Unit
) {
    var questionInput by remember { mutableStateOf("") }
    val presetPrompts = listOf(
        "What corrective action is required if Walk-In Cooler #1 reads 44°F under ${stateInfo.stateName} (${stateInfo.ltcDietaryRuleRef})?",
        "Summarize IDDSI Level 4 Pureed Spoon Tilt & Fork Drip inspection criteria.",
        "Outline Norovirus dietary tray isolation and 1000 PPM chlorine sanitation steps."
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().testTag("gemini_ai_advisor_panel")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            "Dietary Compliance AI Advisor",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            "Live Gemini AI • Firebase AI Logic",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("ai_firebase_notice_banner")
            ) {
                Text(
                    text = "Live Gemini AI analyzes your kitchen temperature, sanitizer, and cleaning logs against ${stateInfo.stateName} (${stateInfo.agencyAcronym}) & CMS standards.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    lineHeight = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRunLiveAuditBrief,
                enabled = aiUiState !is AiUiState.Loading && aiUiState !is AiUiState.Streaming,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("ai_live_audit_brief_btn")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate Live Kitchen Audit Brief", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Quick Compliance Prompts:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(presetPrompts) { prompt ->
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                            .clickable {
                                questionInput = prompt
                                onAskQuestion(prompt)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            prompt.take(36) + "...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = questionInput,
                onValueChange = { questionInput = it },
                label = { Text("Ask about ${stateInfo.agencyAcronym} codes, HACCP, IDDSI...") },
                modifier = Modifier.fillMaxWidth().testTag("ai_question_input"),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onAskQuestion(questionInput) },
                    enabled = questionInput.isNotBlank() && aiUiState !is AiUiState.Loading && aiUiState !is AiUiState.Streaming,
                    colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("ai_ask_submit_btn")
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Ask Gemini AI", fontWeight = FontWeight.Bold)
                }
                if (aiUiState !is AiUiState.Idle) {
                    OutlinedButton(onClick = onClear, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Clear")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            when (aiUiState) {
                is AiUiState.Idle -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            "Tap 'Generate Live Kitchen Audit Brief' or pick a prompt to receive real-time ${stateInfo.stateName} (${stateInfo.agencyAcronym}) compliance guidance from Gemini AI.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is AiUiState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Analyzing compliance guidance with Gemini AI...", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
                is AiUiState.Streaming -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text(aiUiState.text, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
                is AiUiState.Success -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ComplianceSafeGreenBg, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ComplianceSafeGreen, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Gemini AI Compliance Guidance", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ComplianceSafeGreen)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(aiUiState.text, fontSize = 12.sp, lineHeight = 18.sp, color = Color.White)
                        }
                    }
                }
                is AiUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ComplianceAlertRedBg, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = ComplianceAlertRed, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("AI Advisor Notice", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = ComplianceAlertRed)
                                Text(aiUiState.message, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
