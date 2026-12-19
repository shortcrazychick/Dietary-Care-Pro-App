package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.AppScreen
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.CondensedArialFamily
import com.example.ui.theme.DietaryFlatBlackElevated
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietarySalmonPinkContainer
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue
import com.example.ui.theme.TranslucentTealBlueStrong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietaryTopAppBar(
    currentScreen: AppScreen,
    currentUser: UserAccount?,
    allUsers: List<UserAccount>,
    urgentAlerts: List<ChatMessage>,
    onSwitchUser: (UserAccount) -> Unit,
    onNavigateProfile: () -> Unit,
    onNavigateSettings: () -> Unit = onNavigateProfile,
    onNavigateChat: () -> Unit,
    onNavigateKudos: () -> Unit = {},
    canAccessSettings: Boolean = true,
    canAccessKudos: Boolean = true,
    onRoleLogout: () -> Unit = {},
    onGoogleSignOut: () -> Unit = {}
) {
    var showUserSwitchDialog by remember { mutableStateOf(false) }
    var showUrgentAlertDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .carbonFiberSteelBackground(bottomBorder = true)
    ) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            title = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "DietaryCare Pro",
                            fontFamily = CondensedArialFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = DietarySalmonPink
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (currentUser?.role == UserRole.MANAGER)
                                        DietarySalmonPinkContainer
                                    else
                                        TranslucentTealBlue,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = if (currentUser?.role == UserRole.MANAGER) DietarySalmonPink else DietaryTealAccent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = when {
                                    currentUser?.id == "admin_account" -> "ADMIN"
                                    currentUser?.role == UserRole.MANAGER -> "MANAGER"
                                    else -> "STAFF"
                                },
                                fontFamily = CondensedArialFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Text(
                        text = currentUser?.facilityName ?: "[enter facility name here]",
                        fontFamily = CondensedArialFamily,
                        fontSize = 11.sp,
                        color = DietaryOnFlatBlackMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            actions = {
                if (canAccessSettings) {
                    IconButton(
                        onClick = onNavigateSettings,
                        modifier = Modifier.testTag("top_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "User Settings & Profile",
                            tint = DietaryTealAccent
                        )
                    }
                }

                if (canAccessKudos) {
                    IconButton(
                        onClick = onNavigateKudos,
                        modifier = Modifier.testTag("top_kudos_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Daily Spark & Kudos",
                            tint = DietarySalmonPink
                        )
                    }
                }

                if (urgentAlerts.isNotEmpty()) {
                    IconButton(
                        onClick = { showUrgentAlertDialog = true },
                        modifier = Modifier.testTag("urgent_alerts_button")
                    ) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = ComplianceAlertRed) {
                                    Text(urgentAlerts.size.toString(), color = Color.White)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Urgent Kitchen Alerts",
                                tint = ComplianceAlertRed
                            )
                        }
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = TranslucentTealBlue),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .border(1.dp, DietaryTealAccent, RoundedCornerShape(20.dp))
                        .clickable { showUserSwitchDialog = true }
                        .testTag("user_switch_chip")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(DietarySalmonPink),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser?.name?.take(1) ?: "U",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentUser?.name?.split(" ")?.firstOrNull() ?: "Staff",
                            fontFamily = CondensedArialFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        )
    }

    if (showUserSwitchDialog) {
        AlertDialog(
            onDismissRequest = { showUserSwitchDialog = false },
            title = {
                Text(
                    "Switch Dietary Account",
                    fontWeight = FontWeight.Bold,
                    color = DietarySalmonPink
                )
            },
            text = {
                Column {
                    Text(
                        "Select an employee or manager account to explore their dedicated permissions, logs, and shift view:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    allUsers.forEach { user ->
                        val isSelected = user.id == currentUser?.id
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected)
                                    TranslucentTealBlue
                                else
                                    DietaryFlatBlackElevated
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .border(
                                    width = if (isSelected) 1.dp else 0.5.dp,
                                    color = if (isSelected) DietaryTealAccent else CarbonSteelBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onSwitchUser(user)
                                    showUserSwitchDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        onSwitchUser(user)
                                        showUserSwitchDialog = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            user.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (user.role == UserRole.MANAGER)
                                                        DietarySalmonPinkContainer
                                                    else
                                                        TranslucentTealBlue,
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                when {
                                                    user.id == "admin_account" -> "ADMIN"
                                                    user.role == UserRole.MANAGER -> "MANAGER"
                                                    else -> "STAFF"
                                                },
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (user.role == UserRole.MANAGER) DietarySalmonPink else Color.White
                                            )
                                        }
                                    }
                                    Text(
                                        user.formattedTitleWithCredentials(),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "PIN: ${user.pin}",
                                        fontSize = 11.sp,
                                        color = DietaryTealAccent
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showUserSwitchDialog = false
                                onRoleLogout()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dialog_role_login_btn")
                        ) {
                            Text("Role Login", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                showUserSwitchDialog = false
                                onGoogleSignOut()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dialog_google_signout_btn")
                        ) {
                            Text("Sign Out", fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUserSwitchDialog = false }) {
                    Text("Close", color = DietaryTealAccent)
                }
            }
        )
    }

    if (showUrgentAlertDialog) {
        val latestAlert = urgentAlerts.firstOrNull()
        AlertDialog(
            onDismissRequest = { showUrgentAlertDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = ComplianceAlertRed
                )
            },
            title = {
                Text("Urgent Dietary Alert", color = ComplianceAlertRed, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = latestAlert?.messageText ?: "No current active alerts.",
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Broadcast by: ${latestAlert?.senderName} (${latestAlert?.senderRole})",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUrgentAlertDialog = false
                        onNavigateChat()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ComplianceAlertRed)
                ) {
                    Text("Open Team Chat", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showUrgentAlertDialog = false }) {
                    Text("Acknowledge")
                }
            }
        )
    }
}

@Composable
fun UrgentAlertBanner(
    alert: ChatMessage,
    onViewAlerts: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ComplianceAlertRedBg),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(1.dp, ComplianceAlertRed.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable { onViewAlerts() }
            .testTag("urgent_alert_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ComplianceAlertRed),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "URGENT STAFF BROADCAST",
                    color = DietarySalmonPink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = alert.messageText,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun AddEmergencyAlertDialog(
    onDismiss: () -> Unit,
    onPost: (String) -> Unit
) {
    var alertText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = ComplianceAlertRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Add Emergency Alert",
                    fontWeight = FontWeight.Bold,
                    color = DietarySalmonPink
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = alertText,
                    onValueChange = { alertText = it },
                    placeholder = { Text("[Insert alert here]") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("emergency_alert_input")
                )
                Button(
                    onClick = {
                        if (alertText.isNotBlank()) {
                            onPost(alertText.trim())
                        }
                    },
                    enabled = alertText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = ComplianceAlertRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("post_emergency_alert_btn")
                ) {
                    Text("Post", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DietaryBottomNavBar(
    currentScreen: AppScreen,
    isManager: Boolean,
    urgentCount: Int,
    onNavigate: (AppScreen) -> Unit,
    allowedScreens: Set<AppScreen> = AppScreen.values().toSet()
) {
    val baseItems = if (isManager) {
        listOf(
            Triple(AppScreen.DASHBOARD, Icons.Default.Dashboard, "Home"),
            Triple(AppScreen.DAILY_SPARK_KUDOS, Icons.Default.AutoAwesome, "Spark"),
            Triple(AppScreen.TEMPERATURE_LOGS, Icons.Default.Thermostat, "Temps"),
            Triple(AppScreen.CLEANING_SCHEDULE, Icons.Default.CleaningServices, "Cleaning"),
            Triple(AppScreen.SHIFT_HUB, Icons.Default.CalendarMonth, "Shifts"),
            Triple(AppScreen.MANAGER_ADMIN, Icons.Default.AdminPanelSettings, "Admin")
        )
    } else {
        listOf(
            Triple(AppScreen.DASHBOARD, Icons.Default.Dashboard, "Home"),
            Triple(AppScreen.DAILY_SPARK_KUDOS, Icons.Default.AutoAwesome, "Spark"),
            Triple(AppScreen.TEMPERATURE_LOGS, Icons.Default.Thermostat, "Temps"),
            Triple(AppScreen.CLEANING_SCHEDULE, Icons.Default.CleaningServices, "Cleaning"),
            Triple(AppScreen.SHIFT_HUB, Icons.Default.CalendarMonth, "Shifts"),
            Triple(AppScreen.TEAM_CHAT, Icons.Default.QuestionAnswer, "Chat")
        )
    }
    val displayItems = baseItems.filter { (screen, _, _) ->
        screen == AppScreen.DASHBOARD || screen in allowedScreens
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .carbonFiberSteelBackground(topBorder = true)
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            displayItems.forEach { (screen, icon, label) ->
                val isSelected = currentScreen == screen
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onNavigate(screen) },
                    icon = {
                        if (screen == AppScreen.TEAM_CHAT && urgentCount > 0) {
                            BadgedBox(badge = { Badge(containerColor = ComplianceAlertRed) { Text(urgentCount.toString(), color = Color.White) } }) {
                                Icon(imageVector = icon, contentDescription = label)
                            }
                        } else {
                            Icon(imageVector = icon, contentDescription = label)
                        }
                    },
                    label = {
                        Text(
                            label,
                            fontFamily = CondensedArialFamily,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = DietaryTealAccent,
                        indicatorColor = TranslucentTealBlueStrong,
                        unselectedIconColor = DietaryOnFlatBlackMuted,
                        unselectedTextColor = DietaryOnFlatBlackMuted
                    ),
                    modifier = Modifier.testTag("nav_${label.lowercase()}")
                )
            }
        }
    }
}
