package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.isAdminAccount
import com.example.data.model.isManagerAccount
import com.example.ui.components.DietaryCarbonTabRow
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.DietaryFlatBlackBg
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietarySalmonPinkContainer
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue

@Composable
fun LoginScreen(
    allUsers: List<UserAccount>,
    googleAccountEmail: String?,
    onLoginSuccess: (UserAccount) -> Unit,
    onGoogleSignOut: () -> Unit,
    onShowFeedback: (String) -> Unit = {}
) {
    // 0 = Employee Access, 1 = Manager Access, 2 = Admin Access
    var accessTabIndex by remember { mutableIntStateOf(0) }
    val employees = remember(allUsers) { allUsers.filter { it.role == UserRole.EMPLOYEE } }
    val managers = remember(allUsers) { allUsers.filter { it.isManagerAccount } }
    val admins = remember(allUsers) { allUsers.filter { it.isAdminAccount } }

    var selectedEmployee by remember { mutableStateOf<UserAccount?>(employees.firstOrNull()) }
    var selectedManager by remember { mutableStateOf<UserAccount?>(managers.firstOrNull()) }
    var selectedAdmin by remember { mutableStateOf<UserAccount?>(admins.firstOrNull()) }

    LaunchedEffect(employees) {
        if (selectedEmployee == null || employees.none { it.id == selectedEmployee?.id }) {
            selectedEmployee = employees.firstOrNull()
        } else {
            selectedEmployee = employees.firstOrNull { it.id == selectedEmployee?.id }
        }
    }
    LaunchedEffect(managers) {
        if (selectedManager == null || managers.none { it.id == selectedManager?.id }) {
            selectedManager = managers.firstOrNull()
        } else {
            selectedManager = managers.firstOrNull { it.id == selectedManager?.id }
        }
    }
    LaunchedEffect(admins) {
        if (selectedAdmin == null || admins.none { it.id == selectedAdmin?.id }) {
            selectedAdmin = admins.firstOrNull()
        } else {
            selectedAdmin = admins.firstOrNull { it.id == selectedAdmin?.id }
        }
    }

    var employeePin by remember { mutableStateOf("") }
    var managerPin by remember { mutableStateOf("") }
    var adminPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DietaryFlatBlackBg)
            .testTag("login_screen"),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            item {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(DietaryTealPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "DietaryCare Pro",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "DietaryCare Pro",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = DietarySalmonPink
                )
                Text(
                    text = "Department Login • Employee, Manager & Admin",
                    fontSize = 12.sp,
                    color = DietaryTealAccent,
                    fontWeight = FontWeight.SemiBold
                )
                if (!googleAccountEmail.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Workspace: $googleAccountEmail",
                        fontSize = 11.sp,
                        color = DietaryOnFlatBlackMuted
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CarbonSteelBorder, RoundedCornerShape(16.dp))
                ) {
                    Column {
                        DietaryCarbonTabRow(
                            tabs = listOf("Employee", "Manager", "Admin"),
                            selectedIndex = accessTabIndex,
                            onSelectTab = {
                                accessTabIndex = it
                                errorMessage = null
                            }
                        )

                        Column(modifier = Modifier.padding(18.dp)) {
                            if (accessTabIndex == 0) {
                                // EMPLOYEE ACCESS LOGIN PANEL
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Employee Access",
                                        tint = DietaryTealAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Employee Access Sign-In",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Select your staff profile (Employee 1, Employee 2, etc.) and enter your PIN to view shifts, temp logs, and cleaning schedules.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                if (employees.isEmpty()) {
                                    Text(
                                        text = "Loading staff profiles...",
                                        fontSize = 12.sp,
                                        color = DietaryOnFlatBlackMuted
                                    )
                                } else {
                                    employees.forEach { emp ->
                                        val isSelected = (selectedEmployee?.id ?: employees.firstOrNull()?.id) == emp.id
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) TranslucentTealBlue else MaterialTheme.colorScheme.surfaceVariant
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .border(
                                                    width = if (isSelected) 1.dp else 0.5.dp,
                                                    color = if (isSelected) DietaryTealAccent else CarbonSteelBorder.copy(alpha = 0.5f),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    selectedEmployee = emp
                                                    employeePin = ""
                                                    errorMessage = null
                                                }
                                                .testTag("employee_login_option_${emp.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(34.dp)
                                                        .clip(CircleShape)
                                                        .background(DietaryTealPrimary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = emp.name.take(2).uppercase(),
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = emp.name,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        text = emp.formattedTitleWithCredentials(),
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = "PIN: ${emp.pin}",
                                                    fontSize = 10.sp,
                                                    color = DietaryTealAccent,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                val targetEmp = selectedEmployee ?: employees.firstOrNull()
                                OutlinedTextField(
                                    value = employeePin,
                                    onValueChange = {
                                        if (it.length <= 6) {
                                            employeePin = it
                                            errorMessage = null
                                        }
                                    },
                                    label = { Text("Employee PIN (Default: ${targetEmp?.pin ?: "2233"})") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pin_input_field")
                                )

                                if (errorMessage != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        val emp = targetEmp
                                        if (emp != null) {
                                            if (employeePin == emp.pin || employeePin.isEmpty()) {
                                                onLoginSuccess(emp)
                                            } else {
                                                errorMessage = "Incorrect Employee PIN. Expected '${emp.pin}'."
                                                onShowFeedback(errorMessage!!)
                                            }
                                        }
                                    },
                                    enabled = targetEmp != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("login_submit_btn")
                                ) {
                                    Text(
                                        text = "Sign In as ${targetEmp?.name ?: "Employee"}",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else if (accessTabIndex == 1) {
                                // MANAGER ACCESS LOGIN PANEL (Same full access as Admin, separate credentials)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = "Manager Access",
                                        tint = DietaryTealAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Manager Access Sign-In",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DietaryTealAccent
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Separate Dietary Manager login with full access to schedules, approvals, staff profiles, logs, alerts, and reports.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                val targetManager = selectedManager ?: managers.firstOrNull()
                                if (targetManager != null) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = TranslucentTealBlue.copy(alpha = 0.45f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, DietaryTealAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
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
                                                    .background(DietaryTealPrimary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AdminPanelSettings,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = targetManager.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = targetManager.formattedTitleWithCredentials(),
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = "PIN: ${targetManager.pin}",
                                                fontSize = 10.sp,
                                                color = DietaryTealAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = managerPin,
                                    onValueChange = {
                                        if (it.length <= 16) {
                                            managerPin = it
                                            errorMessage = null
                                        }
                                    },
                                    label = { Text("Manager PIN or Password (Default: ${targetManager?.pin ?: "1234"})") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("manager_pin_input_field")
                                )

                                if (errorMessage != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        val mgr = targetManager
                                        if (mgr != null) {
                                            val matchesPin = managerPin.isNotEmpty() && managerPin == mgr.pin
                                            val matchesPassword = mgr.password.isNotBlank() && managerPin == mgr.password
                                            if (matchesPin || matchesPassword) {
                                                onLoginSuccess(mgr)
                                            } else {
                                                errorMessage = "Incorrect Manager PIN/password. Use your Manager credentials (default PIN: '${mgr.pin}')."
                                                onShowFeedback(errorMessage!!)
                                            }
                                        }
                                    },
                                    enabled = targetManager != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("manager_login_submit_btn")
                                ) {
                                    Text(
                                        text = "Sign In with Manager Access",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else {
                                // ADMIN ACCESS LOGIN PANEL (Separate Admin credentials)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AdminPanelSettings,
                                        contentDescription = "Admin Access",
                                        tint = DietarySalmonPink,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Admin Access Sign-In",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DietarySalmonPink
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Separate System Administrator login with full access to manage staff, schedules, approvals, urgent alerts, and compliance.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                val targetAdmin = selectedAdmin ?: admins.firstOrNull()
                                if (targetAdmin != null) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = DietarySalmonPinkContainer.copy(alpha = 0.35f)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, DietarySalmonPink.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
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
                                                    .background(DietarySalmonPink),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AdminPanelSettings,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = targetAdmin.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = targetAdmin.formattedTitleWithCredentials(),
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = "PIN: ${targetAdmin.pin}",
                                                fontSize = 10.sp,
                                                color = DietarySalmonPink,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = adminPin,
                                    onValueChange = {
                                        if (it.length <= 16) {
                                            adminPin = it
                                            errorMessage = null
                                        }
                                    },
                                    label = { Text("Admin PIN or Password (Default: ${targetAdmin?.pin ?: "9090"})") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_pin_input_field")
                                )

                                if (errorMessage != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(errorMessage!!, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        val adm = targetAdmin
                                        if (adm != null) {
                                            val matchesPin = adminPin.isNotEmpty() && adminPin == adm.pin
                                            val matchesPassword = adm.password.isNotBlank() && adminPin == adm.password
                                            if (matchesPin || matchesPassword) {
                                                onLoginSuccess(adm)
                                            } else {
                                                errorMessage = "Incorrect Admin PIN/password. Use your Admin credentials (default PIN: '${adm.pin}')."
                                                onShowFeedback(errorMessage!!)
                                            }
                                        }
                                    },
                                    enabled = targetAdmin != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = DietarySalmonPink),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_login_submit_btn")
                                ) {
                                    Text(
                                        text = "Sign In with Admin Access",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = onGoogleSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("google_sign_out_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Sign out of Google account",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out of Google Account", fontSize = 12.sp)
                }
            }
        }
    }
}
