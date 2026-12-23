package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.FirebaseAiRepository
import com.example.ai.configureAppCheck
import com.example.data.model.FeatureModule
import com.example.data.model.UserRole
import com.example.data.remote.FirestoreDietaryDataSource
import com.example.data.repository.DietaryRepository
import com.example.ui.AppScreen
import com.example.ui.DietaryViewModel
import com.example.ui.components.DietaryBottomNavBar
import com.example.ui.components.DietaryTopAppBar
import com.example.ui.components.DEFAULT_FONT_ZOOM_SCALE
import com.example.ui.components.FloatingZoomControl
import com.example.ui.screens.CleaningScheduleScreen
import com.example.ui.screens.DailySparkKudosScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GoogleAuthScreen
import com.example.ui.screens.IowaRegulationsScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ManagerAdminScreen
import com.example.ui.screens.ModernPatternCanvas
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SanitationPpmScreen
import com.example.ui.screens.ShiftHubScreen
import com.example.ui.screens.TeamChatScreen
import com.example.ui.screens.TemperatureLogsScreen
import com.example.ui.screens.authStateFlow
import com.example.ui.screens.signOut
import com.example.ui.theme.DietaryCareTheme
import com.example.ui.theme.DietaryFlatBlackBg
import com.example.ui.theme.DietaryTealPrimary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            DietaryCareTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val authState by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val baseDensity = LocalDensity.current
    val firebaseUser = authState
    if (firebaseUser == null) {
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = baseDensity.density,
                fontScale = baseDensity.fontScale * DEFAULT_FONT_ZOOM_SCALE
            )
        ) {
            GoogleAuthScreen(onAuthSuccess = {})
        }
    } else {
        key(firebaseUser.uid) {
            val viewModel: DietaryViewModel = viewModel(
                key = firebaseUser.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val firestore = FirebaseFirestore.getInstance(
                            app.getString(R.string.firestore_database_id)
                        )
                        DietaryViewModel(
                            repository = DietaryRepository(
                                context = app,
                                remote = FirestoreDietaryDataSource(firestore)
                            ),
                            aiRepository = FirebaseAiRepository(),
                            currentUserId = firebaseUser.uid
                        )
                    }
                }
            )

            val isDepartmentLoggedIn by viewModel.isDepartmentLoggedIn.collectAsStateWithLifecycle()
            val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

            if (!isDepartmentLoggedIn) {
                CompositionLocalProvider(
                    LocalDensity provides Density(
                        density = baseDensity.density,
                        fontScale = baseDensity.fontScale * DEFAULT_FONT_ZOOM_SCALE
                    )
                ) {
                    LoginScreen(
                        allUsers = allUsers,
                        googleAccountEmail = firebaseUser.email,
                        onLoginSuccess = { selectedUser ->
                            viewModel.loginToDepartment(selectedUser)
                        },
                        onGoogleSignOut = {
                            signOut(credentialManager, scope)
                        },
                        onShowFeedback = { msg ->
                            viewModel.showFeedback(msg)
                        },
                        onSignUpAccount = { name, email, password, onError ->
                            viewModel.signUpWithEmailPassword(name, email, password, onError)
                        }
                    )
                }
            } else {
                MainContent(
                    viewModel = viewModel,
                    onRoleLogout = { viewModel.logoutDepartmentRole() },
                    onGoogleSignOut = {
                        viewModel.logoutDepartmentRole()
                        signOut(credentialManager, scope)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainContent(
    viewModel: DietaryViewModel,
    onRoleLogout: () -> Unit = {},
    onGoogleSignOut: () -> Unit = {}
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val urgentAlerts by viewModel.urgentAlerts.collectAsState()
    val tempLogs by viewModel.tempLogs.collectAsState()
    val sanitationLogs by viewModel.sanitationLogs.collectAsState()
    val dishMachineLogs by viewModel.dishMachineLogs.collectAsState()
    val cleaningTasks by viewModel.cleaningTasks.collectAsState()
    val shiftRequests by viewModel.allShiftRequests.collectAsState()
    val openShifts by viewModel.openShifts.collectAsState()
    val allRegulations by viewModel.allRegulations.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val selectedChannel by viewModel.selectedChatChannel.collectAsState()
    val feedbackMessage by viewModel.userFeedback.collectAsState()
    val workSchedules by viewModel.workSchedules.collectAsState()
    val onlineWebinars by viewModel.onlineWebinars.collectAsState()
    val teamKudos by viewModel.teamKudos.collectAsState()
    val selectedBackgroundPattern by viewModel.selectedBackgroundPattern.collectAsState()
    val isManualEditMode by viewModel.isManualEditMode.collectAsState()
    val selectedStateCode by viewModel.selectedStateCode.collectAsState()
    val profileTabIndex by viewModel.profileTabIndex.collectAsState()
    val aiUiState by viewModel.aiUiState.collectAsState()
    val aiDraftAlertState by viewModel.aiDraftAlertState.collectAsState()
    val accessPolicy by viewModel.accessPolicy.collectAsState()
    val showSetPinPrompt by viewModel.showSetPinPrompt.collectAsState()

    var fontZoomScale by rememberSaveable { mutableFloatStateOf(DEFAULT_FONT_ZOOM_SCALE) }
    val baseDensity = LocalDensity.current

    val snackbarHostState = remember { SnackbarHostState() }
    val isManager = currentUser?.role == UserRole.MANAGER
    val canAccessAdminHub = accessPolicy.canOpenAdminHub(currentUser)
    val canPostEmergencyAlerts = accessPolicy.canAccess(currentUser, FeatureModule.EMERGENCY_ALERTS_POST)
    val allowedScreens = remember(currentUser, accessPolicy) {
        AppScreen.values().filter { viewModel.canAccessScreen(it, currentUser) }.toSet()
    }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    BackHandler(enabled = currentScreen != AppScreen.DASHBOARD) {
        viewModel.handleBackPress()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DietaryFlatBlackBg)
    ) {
        ModernPatternCanvas(
            pattern = selectedBackgroundPattern,
            modifier = Modifier.fillMaxSize()
        )
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = baseDensity.density,
                fontScale = baseDensity.fontScale * fontZoomScale
            )
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                topBar = {
                    DietaryTopAppBar(
                        currentScreen = currentScreen,
                        currentUser = currentUser,
                        allUsers = allUsers,
                        urgentAlerts = urgentAlerts,
                        onSwitchUser = { viewModel.switchUser(it) },
                        onNavigateProfile = { viewModel.navigateTo(AppScreen.MY_PROFILE) },
                        onNavigateSettings = { viewModel.openUserSettings() },
                        onNavigateChat = { viewModel.navigateTo(AppScreen.TEAM_CHAT) },
                        onNavigateKudos = { viewModel.navigateTo(AppScreen.DAILY_SPARK_KUDOS) },
                        canAccessSettings = AppScreen.MY_PROFILE in allowedScreens,
                        canAccessKudos = AppScreen.DAILY_SPARK_KUDOS in allowedScreens,
                        onRoleLogout = onRoleLogout,
                        onGoogleSignOut = onGoogleSignOut
                    )
                },
                bottomBar = {
                    DietaryBottomNavBar(
                        currentScreen = currentScreen,
                        isManager = isManager,
                        urgentCount = urgentAlerts.size,
                        onNavigate = { viewModel.navigateTo(it) },
                        allowedScreens = allowedScreens
                    )
                },
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (currentScreen) {
                        AppScreen.DASHBOARD -> {
                            DashboardScreen(
                                currentUser = currentUser,
                                urgentAlerts = urgentAlerts,
                                tempLogs = tempLogs,
                                sanitationLogs = sanitationLogs,
                                dishMachineLogs = dishMachineLogs,
                                cleaningTasks = cleaningTasks,
                                openShifts = openShifts,
                                selectedBackground = selectedBackgroundPattern,
                                allowedScreens = allowedScreens,
                                canPostEmergencyAlerts = canPostEmergencyAlerts,
                                canAccessAdminHub = canAccessAdminHub,
                                onNavigate = { viewModel.navigateTo(it) },
                                onOpenSettings = { viewModel.openUserSettings() },
                                onToggleCleaningTask = { viewModel.toggleCleaningTask(it) },
                                onPostEmergencyAlert = { viewModel.postEmergencyAlert(it) }
                            )
                        }
                        AppScreen.DAILY_SPARK_KUDOS -> {
                            DailySparkKudosScreen(
                                currentUser = currentUser,
                                allUsers = allUsers,
                                kudosList = teamKudos,
                                selectedPattern = selectedBackgroundPattern,
                                onSelectPattern = { viewModel.selectBackgroundPattern(it) },
                                onAddKudo = { recipientId, recipientName, badge, message, isPinned ->
                                    viewModel.addKudo(recipientId, recipientName, badge, message, isPinned)
                                },
                                onReactKudo = { id, type ->
                                    viewModel.reactToKudo(id, type)
                                },
                                onTogglePinKudo = { id ->
                                    viewModel.togglePinKudo(id)
                                },
                                onDeleteKudo = { id ->
                                    viewModel.adminDeleteKudo(id)
                                },
                                onShowFeedback = { viewModel.showFeedback(it) }
                            )
                        }
                        AppScreen.TEMPERATURE_LOGS -> {
                            TemperatureLogsScreen(
                                tempLogs = tempLogs,
                                dishMachineLogs = dishMachineLogs,
                                isManager = isManager,
                                onAddTempLog = { type, name, temp, min, max, meal, corrective ->
                                    viewModel.recordTempLog(type, name, temp, min, max, meal, corrective)
                                },
                                onAddDishMachineLog = { type, wash, rinse, ppm, psi, passed, meal, corrective ->
                                    viewModel.recordDishMachineLog(type, wash, rinse, ppm, psi, passed, meal, corrective)
                                },
                                onAdminEditTempLog = { viewModel.adminEditTempLog(it) },
                                onAdminEditDishMachineLog = { viewModel.adminEditDishMachineLog(it) }
                            )
                        }
                        AppScreen.SANITATION_PPM -> {
                            SanitationPpmScreen(
                                sanitationLogs = sanitationLogs,
                                isManager = isManager,
                                onAddSanitationLog = { type, location, ppm, min, max, temp, corrective ->
                                    viewModel.recordSanitationLog(type, location, ppm, min, max, temp, corrective)
                                },
                                onAdminEditSanitationLog = { viewModel.adminEditSanitationLog(it) }
                            )
                        }
                        AppScreen.CLEANING_SCHEDULE -> {
                            CleaningScheduleScreen(
                                cleaningTasks = cleaningTasks,
                                userRole = currentUser?.role ?: UserRole.EMPLOYEE,
                                allUsers = allUsers,
                                onToggleTask = { viewModel.toggleCleaningTask(it) },
                                onManagerSignOff = { viewModel.managerSignOffTask(it) },
                                onResetSchedule = { viewModel.resetCleaningSchedule(it) },
                                onAdminEditCleaningTask = { viewModel.adminEditCleaningTask(it) },
                                onAssignTask = { task, employeeId -> viewModel.adminAssignCleaningTask(task, employeeId) },
                                onAddCleaningTask = { name, area, freq, chem, proc, assignedId ->
                                    viewModel.adminAddCleaningTask(name, area, freq, chem, proc, assignedId)
                                },
                                onDeleteCleaningTask = { viewModel.adminDeleteCleaningTask(it) }
                            )
                        }
                        AppScreen.SHIFT_HUB -> {
                            ShiftHubScreen(
                                currentUser = currentUser,
                                shiftRequests = shiftRequests,
                                openShifts = openShifts,
                                allUsers = allUsers,
                                workSchedules = workSchedules,
                                onSubmitTimeOff = { date, shift, reason ->
                                    viewModel.submitTimeOff(date, shift, reason)
                                },
                                onClaimShift = { viewModel.claimOpenShift(it) },
                                onApproveRequest = { req, notes -> viewModel.approveShiftRequest(req, notes) },
                                onDenyRequest = { req, notes -> viewModel.denyShiftRequest(req, notes) },
                                onAdminEditScheduleCell = { empId, index, updatedItem ->
                                    val currentList = com.example.ui.components.normalizeWeekSchedule(workSchedules[empId]).toMutableList()
                                    if (index in currentList.indices) {
                                        currentList[index] = updatedItem
                                    }
                                    viewModel.adminEditSchedule(empId, currentList)
                                }
                            )
                        }
                        AppScreen.REGULATIONS_MANUAL -> {
                            IowaRegulationsScreen(
                                regulations = allRegulations,
                                selectedStateCode = selectedStateCode,
                                onSelectState = { viewModel.selectRegulatoryState(it) },
                                isManager = isManager,
                                isManualEditMode = isManualEditMode,
                                onToggleManualEditMode = { viewModel.toggleManualEditMode(it) },
                                onAdminEditRegulation = { viewModel.adminEditRegulation(it) }
                            )
                        }
                        AppScreen.TEAM_CHAT -> {
                            TeamChatScreen(
                                currentUser = currentUser,
                                messages = chatMessages,
                                selectedChannel = selectedChannel,
                                onSelectChannel = { viewModel.selectChatChannel(it) },
                                onSendMessage = { text, isUrgent ->
                                    viewModel.sendChatMessage(text, isUrgent)
                                },
                                onPostEmergencyAlert = { viewModel.postEmergencyAlert(it) }
                            )
                        }
                        AppScreen.MY_PROFILE -> {
                            val currentEmpId = currentUser?.id ?: "cook_marcus"
                            val scheduleList = workSchedules[currentEmpId] ?: workSchedules["cook_marcus"] ?: emptyList()
                            ProfileScreen(
                                currentUser = currentUser,
                                workSchedule = scheduleList,
                                webinars = onlineWebinars,
                                allUsers = allUsers,
                                workSchedules = workSchedules,
                                selectedTabIndex = profileTabIndex,
                                onSelectTab = { viewModel.setProfileTabIndex(it) },
                                onSaveProfile = { name, title, phone, email, address, credentials, education, certifications, shiftPref, avatarId, facilityName ->
                                    viewModel.updateProfile(
                                        name = name,
                                        title = title,
                                        phone = phone,
                                        email = email,
                                        address = address,
                                        credentials = credentials,
                                        education = education,
                                        certifications = certifications,
                                        shiftPref = shiftPref,
                                        avatarId = avatarId,
                                        facilityName = facilityName
                                    )
                                },
                                onAdminUpdateFacilityName = { viewModel.adminUpdateFacilityName(it) },
                                onUpdatePin = { viewModel.updatePin(it) },
                                onAdminEditScheduleItem = { index, updatedItem ->
                                    val currentList = scheduleList.toMutableList()
                                    if (index in currentList.indices) {
                                        currentList[index] = updatedItem
                                    } else {
                                        currentList.add(updatedItem)
                                    }
                                    viewModel.adminEditSchedule(currentEmpId, currentList)
                                },
                                onAdminEditScheduleForEmployee = { empId, index, updatedItem ->
                                    val currentList = (workSchedules[empId] ?: scheduleList).toMutableList()
                                    if (index in currentList.indices) {
                                        currentList[index] = updatedItem
                                    } else {
                                        currentList.add(updatedItem)
                                    }
                                    viewModel.adminEditSchedule(empId, currentList)
                                },
                                onToggleWebinar = { webinarId -> viewModel.toggleWebinarComplete(webinarId) },
                                onMarkWebinarWatched = { webinarId -> viewModel.markWebinarWatched(webinarId) },
                                onRecordWebinarQuizResult = { webinarId, score, passed ->
                                    viewModel.recordWebinarQuizResult(webinarId, score, passed)
                                },
                                onAdminEditWebinar = { webinar -> viewModel.adminEditWebinar(webinar) },
                                onSwitchRoleLogin = onRoleLogout,
                                onGoogleSignOut = onGoogleSignOut
                            )
                        }
                        AppScreen.MANAGER_ADMIN -> {
                            ManagerAdminScreen(
                                currentUser = currentUser,
                                allUsers = allUsers,
                                tempLogs = tempLogs,
                                sanitationLogs = sanitationLogs,
                                dishMachineLogs = dishMachineLogs,
                                cleaningTasks = cleaningTasks,
                                shiftRequests = shiftRequests,
                                openShifts = openShifts,
                                webinars = onlineWebinars,
                                regulations = allRegulations,
                                urgentAlerts = urgentAlerts,
                                workSchedules = workSchedules,
                                isManualEditMode = isManualEditMode,
                                selectedStateCode = selectedStateCode,
                                aiUiState = aiUiState,
                                aiDraftAlertState = aiDraftAlertState,
                                accessPolicy = accessPolicy,
                                onSwitchUser = { viewModel.switchUser(it) },
                                onBroadcastAlert = { viewModel.broadcastUrgentAlert(it) },
                                onToggleManualEditMode = { viewModel.toggleManualEditMode(it) },
                                onAdminEditRegulation = { viewModel.adminEditRegulation(it) },
                                onAdminEditTempLog = { viewModel.adminEditTempLog(it) },
                                onAdminUpdateFacilityName = { viewModel.adminUpdateFacilityName(it) },
                                onAdminUpdateEmployee = { emp, name, title, pin, shift, phone ->
                                    viewModel.adminUpdateEmployee(emp, name, title, pin, shift, phone)
                                },
                                onAdminAddEmployee = { name, title, pin, shift ->
                                    viewModel.adminAddEmployee(name, title, pin, shift)
                                },
                                onAdminEditSchedule = { empId, updatedList ->
                                    viewModel.adminEditSchedule(empId, updatedList)
                                },
                                onAssignCleaningTask = { task, employeeId ->
                                    viewModel.adminAssignCleaningTask(task, employeeId)
                                },
                                onAddCleaningTask = { name, area, freq, chem, proc, assignedId ->
                                    viewModel.adminAddCleaningTask(name, area, freq, chem, proc, assignedId)
                                },
                                onAdminEditCleaningTask = { viewModel.adminEditCleaningTask(it) },
                                onDeleteCleaningTask = { viewModel.adminDeleteCleaningTask(it) },
                                onRunLiveAuditBrief = { viewModel.runLiveComplianceAuditBrief() },
                                onAskAiQuestion = { viewModel.askDietaryAiAdvisor(it) },
                                onDraftUrgentAlertWithAi = { hint, onReady ->
                                    viewModel.draftUrgentAlertWithAi(hint, onReady)
                                },
                                onClearAiState = { viewModel.clearAiState() },
                                onToggleRoleModuleAccess = { isMgrRole, module, enabled ->
                                    viewModel.toggleRoleModuleAccess(isMgrRole, module, enabled)
                                },
                                onToggleManagerAdminHubAccess = { enabled ->
                                    viewModel.toggleManagerAdminHubAccess(enabled)
                                },
                                onToggleUserModuleOverride = { userId, module, enabled ->
                                    viewModel.toggleUserModuleOverride(userId, module, enabled)
                                },
                                onToggleUserAdminHubOverride = { userId, enabled ->
                                    viewModel.toggleUserAdminHubOverride(userId, enabled)
                                },
                                onSetAllModulesForTarget = { targetId, enabled ->
                                    viewModel.setAllModulesForTarget(targetId, enabled)
                                },
                                onResetUserAccessOverride = { userId ->
                                    viewModel.resetUserAccessOverride(userId)
                                },
                                onShowFeedback = { viewModel.showFeedback(it) }
                            )
                        }
                    }
                }
            }
        }

        // Draggable Floating Font Zoom Widget (13pt default)
        FloatingZoomControl(
            zoomScale = fontZoomScale,
            baseDensity = baseDensity,
            onZoomChange = { fontZoomScale = it },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(start = 14.dp, bottom = 92.dp)
        )

        if (showSetPinPrompt) {
            SetPinPromptDialog(
                userName = currentUser?.name ?: "Account",
                onSavePin = { newPin -> viewModel.updatePin(newPin) },
                onSkip = { viewModel.dismissSetPinPrompt() }
            )
        }
    }
}

@Composable
private fun SetPinPromptDialog(
    userName: String,
    onSavePin: (String) -> Unit,
    onSkip: () -> Unit
) {
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onSkip,
        modifier = Modifier.testTag("set_pin_prompt_dialog"),
        icon = {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Set personal PIN",
                tint = DietaryTealPrimary
            )
        },
        title = {
            Text(
                text = "Set Your Personal PIN",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Welcome, $userName. Your default PIN is 1234. Please choose a new 4 to 6 digit PIN for future sign-ins.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { input ->
                        if (input.length <= 6 && input.all { it.isDigit() }) {
                            newPin = input
                            validationError = null
                        }
                    },
                    label = { Text("New PIN (4-6 digits)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_pin_new_input")
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { input ->
                        if (input.length <= 6 && input.all { it.isDigit() }) {
                            confirmPin = input
                            validationError = null
                        }
                    },
                    label = { Text("Confirm New PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("set_pin_confirm_input")
                )
                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        newPin.length !in 4..6 -> validationError = "PIN must be 4 to 6 digits."
                        newPin != confirmPin -> validationError = "PINs do not match."
                        else -> onSavePin(newPin)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("set_pin_save_button")
            ) {
                Text("Save PIN", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("set_pin_skip_button")
            ) {
                Text("Skip for Now")
            }
        }
    )
}
