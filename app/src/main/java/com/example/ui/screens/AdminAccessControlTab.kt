package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FeatureModule
import com.example.data.model.RoleAccessPolicy
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.isAdminAccount
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.TealHighlightPill
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietarySalmonPinkContainer
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue

private const val TARGET_ALL_EMPLOYEES = "__role_employees__"
private const val TARGET_ALL_MANAGERS = "__role_managers__"

fun LazyListScope.adminAccessControlTabContent(
    allUsers: List<UserAccount>,
    accessPolicy: RoleAccessPolicy,
    selectedTargetId: String,
    onSelectTarget: (String) -> Unit,
    onToggleRoleModule: (isManagerRole: Boolean, module: FeatureModule, enabled: Boolean) -> Unit,
    onToggleManagerAdminHub: (enabled: Boolean) -> Unit,
    onToggleUserModuleOverride: (userId: String, module: FeatureModule, enabled: Boolean) -> Unit,
    onToggleUserAdminHubOverride: (userId: String, enabled: Boolean) -> Unit,
    onSetAllModulesForTarget: (targetId: String, enabled: Boolean) -> Unit,
    onResetUserOverride: (userId: String) -> Unit
) {
    val nonAdminUsers = allUsers.filterNot { it.isAdminAccount }
    val selectedUser = nonAdminUsers.firstOrNull { it.id == selectedTargetId }
    val isRoleEmployees = selectedTargetId == TARGET_ALL_EMPLOYEES
    val isRoleManagers = selectedTargetId == TARGET_ALL_MANAGERS

    val effectiveModules: Set<FeatureModule> = when {
        isRoleEmployees -> accessPolicy.employeeAllowed
        isRoleManagers -> accessPolicy.managerAllowed
        selectedUser != null -> accessPolicy.effectiveModulesForUser(selectedUser)
        else -> accessPolicy.employeeAllowed
    }

    val isManagerAdminHubEnabled: Boolean = when {
        isRoleManagers -> accessPolicy.managerCanOpenAdminHub
        selectedUser != null && selectedUser.role == UserRole.MANAGER ->
            accessPolicy.userAdminHubOverrides[selectedUser.id] ?: accessPolicy.managerCanOpenAdminHub
        else -> false
    }

    val totalToggleCount = FeatureModule.values().size +
        if (isRoleManagers || selectedUser?.role == UserRole.MANAGER) 1 else 0
    val enabledCount = effectiveModules.size +
        if ((isRoleManagers || selectedUser?.role == UserRole.MANAGER) && isManagerAdminHubEnabled) 1 else 0

    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DietarySalmonPink.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .testTag("admin_access_control_header")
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
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(DietarySalmonPinkContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = DietarySalmonPink,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            DietarySectionTitle(
                                text = "User Access Control",
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Admin-only permissions manager",
                                fontSize = 11.sp,
                                color = DietarySalmonPink
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TranslucentTealBlue)
                            .border(0.8.dp, DietaryTealAccent, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$enabledCount / $totalToggleCount On",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Choose which app sections all employees, the Dietary Manager, or any individual staff member can open. The Admin account always keeps full access.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 17.sp
                )
            }
        }
    }

    // Target Selector: Role defaults + individual users
    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CarbonSteelBorder.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Configure Access For",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        TealHighlightPill(
                            label = "All Employees",
                            isSelected = isRoleEmployees,
                            onClick = { onSelectTarget(TARGET_ALL_EMPLOYEES) },
                            modifier = Modifier.testTag("access_target_all_employees")
                        )
                    }
                    item {
                        TealHighlightPill(
                            label = "Manager Role",
                            isSelected = isRoleManagers,
                            onClick = { onSelectTarget(TARGET_ALL_MANAGERS) },
                            modifier = Modifier.testTag("access_target_manager_role")
                        )
                    }
                    items(nonAdminUsers, key = { it.id }) { user ->
                        val hasOverride = accessPolicy.hasCustomOverride(user.id)
                        TealHighlightPill(
                            label = if (hasOverride) "${user.name} *" else user.name,
                            isSelected = selectedTargetId == user.id,
                            onClick = { onSelectTarget(user.id) },
                            modifier = Modifier.testTag("access_target_${user.id}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val targetDescription = when {
                    isRoleEmployees -> "Editing default access for all employees without a custom override."
                    isRoleManagers -> "Editing default access for Dietary Manager logins."
                    selectedUser != null && accessPolicy.hasCustomOverride(selectedUser.id) ->
                        "Custom override active for ${selectedUser.name} (${selectedUser.formattedTitleWithCredentials()})."
                    selectedUser != null ->
                        "Currently following role default for ${selectedUser.name}. Flip any switch to customize."
                    else -> ""
                }
                Text(
                    text = targetDescription,
                    fontSize = 11.sp,
                    color = if (selectedUser != null && accessPolicy.hasCustomOverride(selectedUser.id)) {
                        DietarySalmonPink
                    } else {
                        DietaryOnFlatBlackMuted
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onSetAllModulesForTarget(selectedTargetId, true) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("access_enable_all_btn")
                    ) {
                        Text("Allow All", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ComplianceSafeGreen)
                    }
                    OutlinedButton(
                        onClick = { onSetAllModulesForTarget(selectedTargetId, false) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("access_restrict_all_btn")
                    ) {
                        Text("Restrict All", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DietarySalmonPink)
                    }
                }

                if (selectedUser != null && accessPolicy.hasCustomOverride(selectedUser.id)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = { onResetUserOverride(selectedUser.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = DietaryTealAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("access_reset_override_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset ${selectedUser.name} to Role Default", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // Special toggle for Manager Admin Hub access when editing Manager Role or a Manager user
    if (isRoleManagers || selectedUser?.role == UserRole.MANAGER) {
        item {
            AccessToggleCard(
                icon = Icons.Default.AdminPanelSettings,
                title = "Manager Admin Hub",
                description = "Allow access to Overview, Schedules, Facility Tasks, Manual Editing & AI Advisor",
                badgeText = "Leadership",
                accentColor = DietarySalmonPink,
                checked = isManagerAdminHubEnabled,
                testTag = "access_toggle_manager_admin_hub",
                onToggle = { enabled ->
                    if (isRoleManagers) {
                        onToggleManagerAdminHub(enabled)
                    } else if (selectedUser != null) {
                        onToggleUserAdminHubOverride(selectedUser.id, enabled)
                    }
                }
            )
        }
    }

    // Feature Module Toggles
    items(FeatureModule.values().toList(), key = { it.name }) { module ->
        val isEnabled = module in effectiveModules
        val tagSuffix = when {
            isRoleEmployees -> "employees"
            isRoleManagers -> "managers"
            else -> selectedUser?.id ?: "user"
        }
        AccessToggleCard(
            icon = moduleIcon(module),
            title = module.displayName,
            description = module.description,
            badgeText = module.category,
            accentColor = if (isEnabled) DietaryTealAccent else DietaryOnFlatBlackMuted,
            checked = isEnabled,
            testTag = "access_toggle_${tagSuffix}_${module.name.lowercase()}",
            onToggle = { enabled ->
                when {
                    isRoleEmployees -> onToggleRoleModule(false, module, enabled)
                    isRoleManagers -> onToggleRoleModule(true, module, enabled)
                    selectedUser != null -> onToggleUserModuleOverride(selectedUser.id, module, enabled)
                }
            }
        )
    }

    // Safety footer note
    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CarbonSteelBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = DietaryTealAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Home Dashboard stays visible for every signed-in user. The Admin account can never be locked out of Access Control.",
                    fontSize = 11.sp,
                    color = DietaryOnFlatBlackMuted,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

@Composable
private fun AccessToggleCard(
    icon: ImageVector,
    title: String,
    description: String,
    badgeText: String,
    accentColor: Color,
    checked: Boolean,
    testTag: String,
    onToggle: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (checked) accentColor.copy(alpha = 0.45f) else CarbonSteelBorder.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onToggle(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (checked) Color.White else DietaryOnFlatBlackMuted
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DietaryOnFlatBlackMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = checked,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = DietaryTealPrimary
                ),
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

private fun moduleIcon(module: FeatureModule): ImageVector = when (module) {
    FeatureModule.DAILY_SPARK_KUDOS -> Icons.Default.AutoAwesome
    FeatureModule.TEMPERATURE_LOGS -> Icons.Default.Thermostat
    FeatureModule.SANITATION_PPM -> Icons.Default.Science
    FeatureModule.CLEANING_SCHEDULE -> Icons.Default.CleaningServices
    FeatureModule.SHIFT_HUB -> Icons.Default.CalendarMonth
    FeatureModule.REGULATIONS_MANUAL -> Icons.Default.MenuBook
    FeatureModule.TEAM_CHAT -> Icons.Default.QuestionAnswer
    FeatureModule.EMERGENCY_ALERTS_POST -> Icons.Default.NotificationsActive
    FeatureModule.MY_PROFILE -> Icons.Default.Person
}
