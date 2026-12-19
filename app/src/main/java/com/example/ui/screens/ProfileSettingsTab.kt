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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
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
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.components.DietarySectionTitle
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceWarningOrange
import com.example.ui.theme.ComplianceWarningOrangeBg
import com.example.ui.theme.DietaryNavySecondary
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue

@Composable
fun ProfileSettingsTab(
    currentUser: UserAccount?,
    onSaveProfile: (
        name: String,
        title: String,
        phone: String,
        email: String,
        address: String,
        credentials: String,
        education: String,
        certifications: String,
        shiftPref: String,
        avatarId: String,
        facilityName: String?
    ) -> Unit,
    onAdminUpdateFacilityName: (String) -> Unit = {},
    onUpdatePin: (String) -> Unit,
    onSwitchRoleLogin: () -> Unit = {},
    onGoogleSignOut: () -> Unit = {}
) {
    val isManager = currentUser?.role == UserRole.MANAGER
    var nameInput by remember(currentUser) { mutableStateOf(currentUser?.name ?: "") }
    var titleInput by remember(currentUser) { mutableStateOf(currentUser?.title ?: "") }
    var phoneInput by remember(currentUser) { mutableStateOf(currentUser?.phone ?: "") }
    var emailInput by remember(currentUser) { mutableStateOf(currentUser?.email ?: "") }
    var addressInput by remember(currentUser) { mutableStateOf(currentUser?.address ?: "") }
    var credentialsInput by remember(currentUser) { mutableStateOf(currentUser?.credentials ?: "") }
    var educationInput by remember(currentUser) { mutableStateOf(currentUser?.education ?: "") }
    var certificationsInput by remember(currentUser) { mutableStateOf(currentUser?.certifications ?: "") }
    var shiftPrefInput by remember(currentUser) { mutableStateOf(currentUser?.shiftPreference ?: "") }
    var facilityInput by remember(currentUser) {
        mutableStateOf(currentUser?.facilityName ?: "[enter facility name here]")
    }
    var selectedAvatarId by remember(currentUser) {
        mutableStateOf(currentUser?.avatarId ?: "avatar_manager")
    }
    var newPinInput by remember { mutableStateOf("") }

    val avatarOptions = listOf(
        Pair("avatar_manager", "Manager"),
        Pair("avatar_cook", "Lead Cook"),
        Pair("avatar_aide", "Dietary Aide"),
        Pair("avatar_sanitation", "Dish / QA"),
        Pair("avatar_clinical", "Clinical Dietitian")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("user_settings_list"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = nameInput.take(2).uppercase().ifBlank { "DC" },
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(nameInput.ifBlank { "Dietary Team Member" }, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    val displayTitleWithCreds = listOf(titleInput.trim(), credentialsInput.trim())
                        .filter { it.isNotEmpty() }
                        .joinToString(", ")
                    Text(
                        displayTitleWithCreds,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = currentUser?.facilityName ?: "[enter facility name here]",
                        fontSize = 11.sp,
                        color = DietaryOnFlatBlackMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                if (isManager) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isManager) "DIETARY MANAGER (ADMIN ACCESS)" else "HEALTHCARE DIETARY STAFF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isManager) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            }
                        )
                    }
                }
            }
        }

        // Manager Profile Setup Prompt when certifications or credentials are blank
        if (isManager && (currentUser?.certifications.isNullOrBlank() || currentUser?.facilityName == "[enter facility name here]")) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ComplianceWarningOrangeBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ComplianceWarningOrange.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .testTag("manager_profile_setup_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = ComplianceWarningOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Complete Dietary Manager Profile Setup",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = ComplianceWarningOrange
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Add your facility name, credentials, education, and certificates below to customize your admin profile for inspections.",
                                fontSize = 11.sp,
                                color = Color.White,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        // Avatar / Picture Selection
        item {
            DietarySectionTitle(text = "Profile Role Badge", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(avatarOptions) { (id, label) ->
                    val isSelected = selectedAvatarId == id
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) TranslucentTealBlue else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { selectedAvatarId = id }
                            .border(
                                width = if (isSelected) 1.5.dp else 0.5.dp,
                                color = if (isSelected) DietaryTealAccent else CarbonSteelBorder.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = DietaryTealAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // User Settings: Personal Info, Address, Phone, Credentials, Education & Certificates
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("user_settings_form_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DietarySectionTitle(text = "Account & Personal Settings", fontSize = 15.sp)
                    Text(
                        text = "Update your personal contact details, address, credentials, education, and certificates.",
                        fontSize = 11.sp,
                        color = DietaryOnFlatBlackMuted
                    )

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_name_input"),
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Job Title / Department Role") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_title_input"),
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) }
                    )

                    if (isManager) {
                        OutlinedTextField(
                            value = facilityInput,
                            onValueChange = { facilityInput = it },
                            label = { Text("Facility Name (Applies to All Staff)") },
                            placeholder = { Text("[enter facility name here]") },
                            modifier = Modifier.fillMaxWidth().testTag("settings_facility_input"),
                            leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) }
                        )
                        OutlinedButton(
                            onClick = { onAdminUpdateFacilityName(facilityInput) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_apply_facility_btn")
                        ) {
                            Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Apply Facility Name for All Users", fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email Address") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth().testTag("settings_email_input"),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Phone Number") },
                        placeholder = { Text("[Add phone number]") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("settings_phone_input"),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = addressInput,
                        onValueChange = { addressInput = it },
                        label = { Text("Street / Mailing Address") },
                        placeholder = { Text("123 Main St, City, State ZIP") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_address_input"),
                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                        maxLines = 2
                    )

                    OutlinedTextField(
                        value = credentialsInput,
                        onValueChange = { credentialsInput = it },
                        label = { Text("Credentials & Licenses") },
                        placeholder = { Text("e.g. CDM, CFPP, RDN, Food Protection Mgr") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_credentials_input"),
                        leadingIcon = { Icon(Icons.Default.VerifiedUser, contentDescription = null) },
                        maxLines = 2
                    )

                    OutlinedTextField(
                        value = educationInput,
                        onValueChange = { educationInput = it },
                        label = { Text("Education & Coursework") },
                        placeholder = { Text("e.g. B.S. Nutrition, Dietary Manager Program") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_education_input"),
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                        maxLines = 2
                    )

                    OutlinedTextField(
                        value = certificationsInput,
                        onValueChange = { certificationsInput = it },
                        label = { Text("Certificates & Certifications") },
                        placeholder = { Text("e.g. ServSafe Manager, Allergen Awareness, HACCP") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_certifications_input"),
                        leadingIcon = { Icon(Icons.Default.WorkspacePremium, contentDescription = null) },
                        maxLines = 3
                    )

                    OutlinedTextField(
                        value = shiftPrefInput,
                        onValueChange = { shiftPrefInput = it },
                        label = { Text("Shift Preference") },
                        modifier = Modifier.fillMaxWidth().testTag("settings_shift_input"),
                        leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            onSaveProfile(
                                nameInput,
                                titleInput,
                                phoneInput,
                                emailInput,
                                addressInput,
                                credentialsInput,
                                educationInput,
                                certificationsInput,
                                shiftPrefInput,
                                selectedAvatarId,
                                if (isManager) facilityInput else null
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("save_profile_button")
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Settings & Profile", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Security PIN / Password Update Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DietarySectionTitle(text = "Security Credentials & PIN", fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Your quick-login PIN is currently set to: ${currentUser?.pin}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newPinInput,
                            onValueChange = { if (it.length <= 6) newPinInput = it.filter { ch -> ch.isDigit() } },
                            label = { Text("New 4-6 Digit PIN") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.weight(1f),
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                if (newPinInput.length in 4..6) {
                                    onUpdatePin(newPinInput)
                                    newPinInput = ""
                                }
                            },
                            enabled = newPinInput.length in 4..6,
                            colors = ButtonDefaults.buttonColors(containerColor = DietaryNavySecondary),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Update PIN")
                        }
                    }
                }
            }
        }

        // Facility & Qualifications Summary Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DietarySectionTitle(text = "Saved Record Summary", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Facility: ${currentUser?.facilityName ?: "[enter facility name here]"}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(
                        "Address: ${currentUser?.address?.ifBlank { "Not set yet — enter in settings above" }}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Credentials: ${currentUser?.credentials?.ifBlank { "Not set yet" }}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Education: ${currentUser?.education?.ifBlank { "Not set yet" }}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Certificates: ${currentUser?.certifications?.ifBlank { "None listed — add in settings above" }}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Hire Date: ${currentUser?.hireDate}", fontSize = 11.sp, color = DietaryOnFlatBlackMuted)
                }
            }
        }

        // Session & Role Login Controls
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DietarySectionTitle(text = "Department Login & Account", fontSize = 14.sp)
                    OutlinedButton(
                        onClick = onSwitchRoleLogin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("profile_role_login_btn")
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Switch Employee / Admin Login", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onGoogleSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("profile_google_sign_out_btn")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out of Google Account")
                    }
                }
            }
        }
    }
}
