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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.OpenShift
import com.example.data.model.SanitationLog
import com.example.data.model.TempLog
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.AppScreen
import androidx.compose.foundation.border
import com.example.R
import com.example.data.model.DailyInspirationRepository
import com.example.data.model.ModernPattern
import com.example.ui.components.AddEmergencyAlertDialog
import com.example.ui.components.DietaryFoodThemeBanner
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.UrgentAlertBanner
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.ComplianceWarningOrange
import com.example.ui.theme.DietaryFlatBlackElevated
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietarySalmonPinkContainer
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue

@Composable
fun DashboardScreen(
    currentUser: UserAccount?,
    urgentAlerts: List<ChatMessage>,
    tempLogs: List<TempLog>,
    sanitationLogs: List<SanitationLog>,
    dishMachineLogs: List<DishMachineLog>,
    cleaningTasks: List<CleaningTask>,
    openShifts: List<OpenShift>,
    selectedBackground: ModernPattern = ModernPattern.PLAID,
    allowedScreens: Set<AppScreen> = AppScreen.values().toSet(),
    canPostEmergencyAlerts: Boolean = true,
    canAccessAdminHub: Boolean = currentUser?.role == UserRole.MANAGER,
    onNavigate: (AppScreen) -> Unit,
    onOpenSettings: () -> Unit = { onNavigate(AppScreen.MY_PROFILE) },
    onToggleCleaningTask: (CleaningTask) -> Unit,
    onPostEmergencyAlert: (String) -> Unit = {}
) {
    val dailyTasks = cleaningTasks.filter { it.frequency == CleaningFrequency.DAILY }
    val completedDaily = dailyTasks.count { it.isCompleted }
    val outOfRangeTemps = tempLogs.count { it.isOutOfRange }
    var showAddEmergencyAlertDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // Emergency Alerts Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .border(
                        width = 1.dp,
                        color = if (urgentAlerts.isNotEmpty()) ComplianceAlertRed else CarbonSteelBorder.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .testTag("dashboard_emergency_alert_section")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = ComplianceAlertRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            DietarySectionTitle(
                                text = "Emergency Alerts",
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = if (urgentAlerts.isEmpty()) "None Active" else "${urgentAlerts.size} Active",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (urgentAlerts.isEmpty()) DietaryOnFlatBlackMuted else ComplianceAlertRed
                        )
                    }

                    if (urgentAlerts.isNotEmpty()) {
                        UrgentAlertBanner(
                            alert = urgentAlerts.first(),
                            onViewAlerts = { onNavigate(AppScreen.TEAM_CHAT) }
                        )
                    } else {
                        Text(
                            text = "No active emergency alerts.",
                            fontSize = 12.sp,
                            color = DietaryOnFlatBlackMuted
                        )
                    }

                    if (canPostEmergencyAlerts) {
                        Button(
                            onClick = { showAddEmergencyAlertDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ComplianceAlertRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("dashboard_add_emergency_alert_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Emergency Alert", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Food & Healthcare Dietary Theme Hero Image Banner
        item {
            DietaryFoodThemeBanner(
                imageRes = R.drawable.img_dietary_hero_food,
                imageDescription = "Balanced therapeutic hospital meal with grilled salmon, quinoa, and steamed asparagus",
                eyebrow = "THERAPEUTIC CULINARY & NUTRITION",
                title = "DietaryCare Quality & Food Safety",
                subtitle = "Zero-compromise clinical meal prep, IDDSI accuracy & state health compliance.",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Welcome & Compliance Status Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .border(1.dp, CarbonSteelBorder.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Welcome, ${currentUser?.name ?: "Dietary Staff"}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = currentUser?.formattedTitleWithCredentials()?.ifBlank { "Dietary Department" } ?: "Dietary Department",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (outOfRangeTemps == 0) ComplianceSafeGreenBg else ComplianceAlertRedBg)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (outOfRangeTemps == 0) Icons.Default.VerifiedUser else Icons.Default.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (outOfRangeTemps == 0) ComplianceSafeGreen else ComplianceAlertRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (outOfRangeTemps == 0) "Audit Compliant" else "$outOfRangeTemps Temp Alerts",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (outOfRangeTemps == 0) ComplianceSafeGreen else ComplianceAlertRed
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Metrics Summary Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricMiniCard(
                            label = "Daily Cleaning",
                            value = "$completedDaily / ${dailyTasks.size}",
                            subtext = "Tasks Done",
                            color = DietaryTealAccent,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniCard(
                            label = "Today's Temps",
                            value = "${tempLogs.size}",
                            subtext = "Readings Logged",
                            color = DietarySalmonPink,
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniCard(
                            label = "Open Shifts",
                            value = "${openShifts.count { !it.isClaimed }}",
                            subtext = "Available to Claim",
                            color = ComplianceWarningOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Daily Spark & Kudos Teaser Banner
        if (AppScreen.DAILY_SPARK_KUDOS in allowedScreens) item {
            val todayQuote = DailyInspirationRepository.getTodayQuote()
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .border(1.dp, DietarySalmonPink.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .clickable { onNavigate(AppScreen.DAILY_SPARK_KUDOS) }
                    .testTag("dashboard_kudos_banner")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✨", fontSize = 15.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            DietarySectionTitle(
                                text = "DAILY SPARK & KUDOS",
                                fontSize = 13.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(TranslucentTealBlue, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "${selectedBackground.emoji} ${selectedBackground.displayName}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "\"${todayQuote.quoteText}\"",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "— ${todayQuote.author}",
                            fontSize = 11.sp,
                            color = DietaryTealAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Open Kudos Board ➡️",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietarySalmonPink
                        )
                    }
                }
            }
        }

        // Quick Action Shortcuts Grid
        item {
            DietarySectionTitle(
                text = "Dietary Operations & Logging",
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 8.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (AppScreen.DAILY_SPARK_KUDOS in allowedScreens) {
                    item {
                        QuickActionTile(
                            icon = Icons.Default.AutoAwesome,
                            title = "Daily Spark & Kudos",
                            badge = "Fun ✨",
                            color = DietarySalmonPink,
                            onClick = { onNavigate(AppScreen.DAILY_SPARK_KUDOS) }
                        )
                    }
                }
                if (AppScreen.TEMPERATURE_LOGS in allowedScreens) {
                    item {
                        QuickActionTile(
                            icon = Icons.Default.Thermostat,
                            title = "Cooler/Freezer & Food Temps",
                            badge = "CCP",
                            color = DietaryTealAccent,
                            onClick = { onNavigate(AppScreen.TEMPERATURE_LOGS) }
                        )
                    }
                }
                if (AppScreen.SANITATION_PPM in allowedScreens) {
                    item {
                        QuickActionTile(
                            icon = Icons.Default.Science,
                            title = "Sanitizer PPM & Dish Machine",
                            badge = "QA",
                            color = ComplianceSafeGreen,
                            onClick = { onNavigate(AppScreen.SANITATION_PPM) }
                        )
                    }
                }
                if (AppScreen.CLEANING_SCHEDULE in allowedScreens) {
                    item {
                        QuickActionTile(
                            icon = Icons.Default.CleaningServices,
                            title = "Cleaning Schedules",
                            badge = "Daily",
                            color = Color(0xFF4ADE80),
                            onClick = { onNavigate(AppScreen.CLEANING_SCHEDULE) }
                        )
                    }
                }
                if (AppScreen.SHIFT_HUB in allowedScreens) {
                    item {
                        QuickActionTile(
                            icon = Icons.Default.CalendarMonth,
                            title = "Shifts & PTO Requests",
                            badge = "Staffing",
                            color = ComplianceWarningOrange,
                            onClick = { onNavigate(AppScreen.SHIFT_HUB) }
                        )
                    }
                }
                if (AppScreen.REGULATIONS_MANUAL in allowedScreens) {
                    item {
                        QuickActionTile(
                            icon = Icons.Default.MenuBook,
                            title = "State Health & SOP Manuals",
                            badge = "50 States",
                            color = Color(0xFFA78BFA),
                            onClick = { onNavigate(AppScreen.REGULATIONS_MANUAL) }
                        )
                    }
                }
                if (AppScreen.MY_PROFILE in allowedScreens) {
                    item {
                        QuickActionTile(
                            icon = Icons.Default.Settings,
                            title = "Settings & Credentials",
                            badge = "Profile",
                            color = DietaryTealAccent,
                            onClick = onOpenSettings
                        )
                    }
                }
                if (canAccessAdminHub) {
                    item {
                        QuickActionTile(
                            icon = Icons.Default.AdminPanelSettings,
                            title = "Manager Admin Oversight",
                            badge = "Admin",
                            color = DietarySalmonPink,
                            onClick = { onNavigate(AppScreen.MANAGER_ADMIN) }
                        )
                    }
                }
            }
        }

        // Today's Daily Cleaning Tasks Preview
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DietarySectionTitle(text = "Daily Kitchen Cleaning Checklist")
                if (AppScreen.CLEANING_SCHEDULE in allowedScreens) {
                    Text(
                        text = "View All",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DietaryTealAccent,
                        modifier = Modifier.clickable { onNavigate(AppScreen.CLEANING_SCHEDULE) }
                    )
                }
            }
        }

        items(dailyTasks.take(4)) { task ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = task.isCompleted,
                        onCheckedChange = { onToggleCleaningTask(task) },
                        modifier = Modifier.testTag("task_check_${task.id}")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.taskName,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = if (task.isCompleted) DietaryOnFlatBlackMuted else MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${task.area} • ${task.chemicalUsed}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (task.managerSignOff) {
                        Box(
                            modifier = Modifier
                                .background(ComplianceSafeGreenBg, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Signed", fontSize = 10.sp, color = ComplianceSafeGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Recent Temperature Logs Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DietarySectionTitle(text = "Recent Safety Logs")
                if (AppScreen.TEMPERATURE_LOGS in allowedScreens) {
                    Text(
                        text = "Open Logs",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DietaryTealAccent,
                        modifier = Modifier.clickable { onNavigate(AppScreen.TEMPERATURE_LOGS) }
                    )
                }
            }
        }

        items(tempLogs.take(3)) { log ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(log.itemOrUnitName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            "Logged by ${log.loggedByStaffName} • ${log.mealOrShiftPeriod}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (log.isOutOfRange) ComplianceAlertRedBg else ComplianceSafeGreenBg,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${log.temperatureF}°F",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (log.isOutOfRange) ComplianceAlertRed else ComplianceSafeGreen
                        )
                    }
                }
            }
        }

        // Open Shifts Quick Peek
        val unClaimedShifts = openShifts.filter { !it.isClaimed }
        if (unClaimedShifts.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Extra Shifts Available",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "${unClaimedShifts.size} open shift(s) eligible for pickup with differentials.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Button(
                            onClick = { onNavigate(AppScreen.SHIFT_HUB) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.testTag("view_open_shifts_btn")
                        ) {
                            Text("View", fontSize = 12.sp)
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
                onPostEmergencyAlert(alertBody)
                showAddEmergencyAlertDialog = false
            }
        )
    }
}

@Composable
fun MetricMiniCard(
    label: String,
    value: String,
    subtext: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.border(0.8.dp, CarbonSteelBorder.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(label, fontSize = 10.sp, color = DietaryOnFlatBlackMuted, maxLines = 1)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = color)
            Text(subtext, fontSize = 9.sp, color = DietaryOnFlatBlackMuted, maxLines = 1)
        }
    }
}

@Composable
fun QuickActionTile(
    icon: ImageVector,
    title: String,
    badge: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .width(142.dp)
            .border(0.8.dp, CarbonSteelBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .background(TranslucentTealBlue, RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(badge, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
