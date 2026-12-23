package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiRepository
import com.example.ai.AiUiState
import com.example.data.model.ChatMessage
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.Employee
import com.example.data.model.FeatureModule
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.KudoBadgeType
import com.example.data.model.ModernPattern
import com.example.data.model.OpenShift
import com.example.data.model.RequestStatus
import com.example.data.model.RoleAccessPolicy
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.StateRegulationsRepository
import com.example.data.model.TeamKudo
import com.example.data.model.TempLog
import com.example.data.model.TempLogType
import com.example.data.model.TemperatureLog
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.WebinarTraining
import com.example.data.model.WorkScheduleItem
import com.example.data.model.isAdminAccount
import com.example.data.repository.DietaryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen(val title: String) {
    DASHBOARD("Dashboard"),
    DAILY_SPARK_KUDOS("Daily Spark & Kudos"),
    TEMPERATURE_LOGS("Temperature Logs"),
    SANITATION_PPM("Sanitation PPM Logs"),
    CLEANING_SCHEDULE("Cleaning Schedule"),
    SHIFT_HUB("Shifts & Time-Off"),
    REGULATIONS_MANUAL("State Health & Regulations"),
    TEAM_CHAT("Team Chat & Alerts"),
    MY_PROFILE("My Profile & Settings"),
    MANAGER_ADMIN("Manager Admin Hub")
}

class DietaryViewModel(
    val repository: DietaryRepository,
    private val aiRepository: AiRepository,
    private val currentUserId: String
) : ViewModel() {

    // Department Access Gate (Employee Access vs Admin Access login page)
    private val _isDepartmentLoggedIn = MutableStateFlow(false)
    val isDepartmentLoggedIn: StateFlow<Boolean> = _isDepartmentLoggedIn.asStateFlow()

    // Automatic prompt to set a personal PIN on login until completed
    private val _showSetPinPrompt = MutableStateFlow(false)
    val showSetPinPrompt: StateFlow<Boolean> = _showSetPinPrompt.asStateFlow()

    // Current Screen
    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Navigation back stack for BackHandler
    private val backStack = mutableListOf<AppScreen>()

    // Current User
    val currentUser: StateFlow<UserAccount?> = repository.currentUser
    val allUsers: StateFlow<List<UserAccount>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Urgent Alerts (broadcasts from manager)
    val urgentAlerts: StateFlow<List<ChatMessage>> = repository.getUrgentAlerts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Temp Logs
    val tempLogs: StateFlow<List<TempLog>> = repository.getAllTempLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Sanitation Logs
    val sanitationLogs: StateFlow<List<SanitationLog>> = repository.getAllSanitationLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dish Machine Logs
    val dishMachineLogs: StateFlow<List<DishMachineLog>> = repository.getAllDishMachineLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cleaning Tasks
    val cleaningTasks: StateFlow<List<CleaningTask>> = repository.getAllCleaningTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Shift Requests & Open Shifts
    val allShiftRequests: StateFlow<List<ShiftRequest>> = repository.getAllShiftRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val openShifts: StateFlow<List<OpenShift>> = repository.getAllOpenShifts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Regulations & Manuals
    val allRegulations: StateFlow<List<IowaRegulationDoc>> = repository.getAllRegulations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Chat Channel
    private val _selectedChatChannel = MutableStateFlow("General Kitchen")
    val selectedChatChannel: StateFlow<String> = _selectedChatChannel.asStateFlow()

    val chatMessages: StateFlow<List<ChatMessage>> = combine(
        repository.getAllChatMessages(),
        _selectedChatChannel
    ) { messages, channel ->
        if (channel == "All Channels") messages else messages.filter { it.channel == channel }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Feedback Toast / Snackbar Message
    private val _userFeedback = MutableStateFlow<String?>(null)
    val userFeedback: StateFlow<String?> = _userFeedback.asStateFlow()

    // Team Kudos & Shout-outs
    val teamKudos: StateFlow<List<TeamKudo>> = repository.teamKudos

    // Per-user Background Changer selection (accessible to both employees and manager)
    val selectedBackgroundPattern: StateFlow<ModernPattern> = repository.selectedBackgroundPattern

    // Admin-controlled User Access Policy (role-level + individual user overrides)
    val accessPolicy: StateFlow<RoleAccessPolicy> = repository.accessPolicy

    // Central Admin Dashboard: Manual Edit Mode Toggle
    private val _isManualEditMode = MutableStateFlow(true)
    val isManualEditMode: StateFlow<Boolean> = _isManualEditMode.asStateFlow()

    // Selected State for State Health Regulatory Info (All 50 US States + DC)
    private val _selectedStateCode = MutableStateFlow("IA")
    val selectedStateCode: StateFlow<String> = _selectedStateCode.asStateFlow()

    // Active tab index inside Profile & Settings screen (0 = Profile & Settings, 1 = Work Schedule, 2 = Webinars)
    private val _profileTabIndex = MutableStateFlow(0)
    val profileTabIndex: StateFlow<Int> = _profileTabIndex.asStateFlow()

    // AI Compliance Advisor backed by Firebase AI Logic
    private val _aiUiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiUiState: StateFlow<AiUiState> = _aiUiState.asStateFlow()

    private val _aiDraftAlertState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiDraftAlertState: StateFlow<AiUiState> = _aiDraftAlertState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.syncErrors.collect { errMsg ->
                _userFeedback.value = errMsg
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.close()
    }

    fun loginToDepartment(user: UserAccount) {
        repository.switchActiveUser(user)
        backStack.clear()
        _currentScreen.value = AppScreen.DASHBOARD
        _showSetPinPrompt.value = !repository.hasCompletedPinSetup(user.id)
        _isDepartmentLoggedIn.value = true
        showFeedback("Signed in as ${user.name} (${when { user.id == "admin_account" -> "Admin Access"; user.role == UserRole.MANAGER -> "Manager Access"; else -> "Employee Access" }})")
    }

    fun dismissSetPinPrompt() {
        _showSetPinPrompt.value = false
    }

    fun signUpWithEmailPassword(
        name: String,
        email: String,
        password: String,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.registerAccountWithEmailPassword(name, email, password)
            result.onSuccess { newEmployee ->
                loginToDepartment(newEmployee)
            }.onFailure { err ->
                val message = err.localizedMessage ?: "Unable to create account."
                onError(message)
                showFeedback(message)
            }
        }
    }

    fun logoutDepartmentRole() {
        backStack.clear()
        _currentScreen.value = AppScreen.DASHBOARD
        _showSetPinPrompt.value = false
        _isDepartmentLoggedIn.value = false
    }

    fun moduleForScreen(screen: AppScreen): FeatureModule? = when (screen) {
        AppScreen.DASHBOARD -> null
        AppScreen.DAILY_SPARK_KUDOS -> FeatureModule.DAILY_SPARK_KUDOS
        AppScreen.TEMPERATURE_LOGS -> FeatureModule.TEMPERATURE_LOGS
        AppScreen.SANITATION_PPM -> FeatureModule.SANITATION_PPM
        AppScreen.CLEANING_SCHEDULE -> FeatureModule.CLEANING_SCHEDULE
        AppScreen.SHIFT_HUB -> FeatureModule.SHIFT_HUB
        AppScreen.REGULATIONS_MANUAL -> FeatureModule.REGULATIONS_MANUAL
        AppScreen.TEAM_CHAT -> FeatureModule.TEAM_CHAT
        AppScreen.MY_PROFILE -> FeatureModule.MY_PROFILE
        AppScreen.MANAGER_ADMIN -> null
    }

    fun canAccessScreen(screen: AppScreen, user: UserAccount? = currentUser.value): Boolean {
        if (screen == AppScreen.DASHBOARD) return true
        if (screen == AppScreen.MANAGER_ADMIN) return accessPolicy.value.canOpenAdminHub(user)
        val module = moduleForScreen(screen) ?: return true
        return accessPolicy.value.canAccess(user, module)
    }

    fun navigateTo(screen: AppScreen) {
        if (screen == AppScreen.MANAGER_ADMIN && !accessPolicy.value.canOpenAdminHub(currentUser.value)) {
            showFeedback("Admin access is restricted for this account.")
            return
        }
        if (!canAccessScreen(screen)) {
            showFeedback("Access to ${screen.title} is restricted by Admin.")
            return
        }
        if (_currentScreen.value != screen) {
            backStack.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun handleBackPress(): Boolean {
        if (backStack.isNotEmpty()) {
            _currentScreen.value = backStack.removeAt(backStack.size - 1)
            return true
        } else if (_currentScreen.value != AppScreen.DASHBOARD) {
            _currentScreen.value = AppScreen.DASHBOARD
            return true
        }
        return false
    }

    fun clearFeedback() {
        _userFeedback.value = null
    }

    fun showFeedback(message: String) {
        _userFeedback.value = message
    }

    // Role / User Switcher
    fun switchUser(user: UserAccount) {
        repository.switchActiveUser(user)
        if (!canAccessScreen(_currentScreen.value, user)) {
            _currentScreen.value = AppScreen.DASHBOARD
        }
        showFeedback("Switched to ${user.name} (${user.formattedTitleWithCredentials()})")
    }

    // Admin-only User Access Control mutations
    fun toggleRoleModuleAccess(isManagerRole: Boolean, module: FeatureModule, enabled: Boolean) {
        if (currentUser.value?.isAdminAccount != true) {
            showFeedback("Only the Admin account can change user access settings.")
            return
        }
        val current = accessPolicy.value
        val updatedSet = (if (isManagerRole) current.managerAllowed else current.employeeAllowed).toMutableSet()
        if (enabled) updatedSet.add(module) else updatedSet.remove(module)
        val next = if (isManagerRole) {
            current.copy(managerAllowed = updatedSet)
        } else {
            current.copy(employeeAllowed = updatedSet)
        }
        repository.updateAccessPolicy(next)
        showFeedback("${if (isManagerRole) "Manager" else "Employee"} access to ${module.displayName}: ${if (enabled) "Allowed" else "Restricted"}.")
    }

    fun toggleManagerAdminHubAccess(enabled: Boolean) {
        if (currentUser.value?.isAdminAccount != true) {
            showFeedback("Only the Admin account can change user access settings.")
            return
        }
        val next = accessPolicy.value.copy(managerCanOpenAdminHub = enabled)
        repository.updateAccessPolicy(next)
        showFeedback("Manager Admin Hub access: ${if (enabled) "Allowed" else "Restricted"}.")
    }

    fun toggleUserModuleOverride(userId: String, module: FeatureModule, enabled: Boolean) {
        if (currentUser.value?.isAdminAccount != true) {
            showFeedback("Only the Admin account can change user access settings.")
            return
        }
        val targetUser = allUsers.value.firstOrNull { it.id == userId } ?: return
        if (targetUser.isAdminAccount) return
        val current = accessPolicy.value
        val updatedSet = current.effectiveModulesForUser(targetUser).toMutableSet()
        if (enabled) updatedSet.add(module) else updatedSet.remove(module)
        val updatedOverrides = current.userOverrides.toMutableMap().apply { put(userId, updatedSet) }
        repository.updateAccessPolicy(current.copy(userOverrides = updatedOverrides))
        showFeedback("${targetUser.name}: ${module.displayName} ${if (enabled) "enabled" else "restricted"}.")
    }

    fun toggleUserAdminHubOverride(userId: String, enabled: Boolean) {
        if (currentUser.value?.isAdminAccount != true) {
            showFeedback("Only the Admin account can change user access settings.")
            return
        }
        val targetUser = allUsers.value.firstOrNull { it.id == userId } ?: return
        if (targetUser.isAdminAccount || targetUser.role != UserRole.MANAGER) return
        val current = accessPolicy.value
        val updatedAdminOverrides = current.userAdminHubOverrides.toMutableMap().apply { put(userId, enabled) }
        repository.updateAccessPolicy(current.copy(userAdminHubOverrides = updatedAdminOverrides))
        showFeedback("${targetUser.name}: Admin Hub ${if (enabled) "enabled" else "restricted"}.")
    }

    fun setAllModulesForTarget(targetId: String, enabled: Boolean) {
        if (currentUser.value?.isAdminAccount != true) {
            showFeedback("Only the Admin account can change user access settings.")
            return
        }
        val targetSet = if (enabled) RoleAccessPolicy.ALL_MODULES else emptySet()
        val current = accessPolicy.value
        val next = when (targetId) {
            "__role_employees__" -> current.copy(employeeAllowed = targetSet)
            "__role_managers__" -> current.copy(
                managerAllowed = targetSet,
                managerCanOpenAdminHub = enabled
            )
            else -> {
                val targetUser = allUsers.value.firstOrNull { it.id == targetId } ?: return
                if (targetUser.isAdminAccount) return
                val updatedOverrides = current.userOverrides.toMutableMap().apply { put(targetId, targetSet) }
                val updatedAdminOverrides = if (targetUser.role == UserRole.MANAGER) {
                    current.userAdminHubOverrides.toMutableMap().apply { put(targetId, enabled) }
                } else {
                    current.userAdminHubOverrides
                }
                current.copy(
                    userOverrides = updatedOverrides,
                    userAdminHubOverrides = updatedAdminOverrides
                )
            }
        }
        repository.updateAccessPolicy(next)
        showFeedback(if (enabled) "All permissions enabled for selected target." else "All optional permissions restricted for selected target.")
    }

    fun resetUserAccessOverride(userId: String) {
        if (currentUser.value?.isAdminAccount != true) {
            showFeedback("Only the Admin account can change user access settings.")
            return
        }
        val current = accessPolicy.value
        val updatedOverrides = current.userOverrides.toMutableMap().apply { remove(userId) }
        val updatedAdminOverrides = current.userAdminHubOverrides.toMutableMap().apply { remove(userId) }
        repository.updateAccessPolicy(
            current.copy(
                userOverrides = updatedOverrides,
                userAdminHubOverrides = updatedAdminOverrides
            )
        )
        val userName = allUsers.value.firstOrNull { it.id == userId }?.name ?: "User"
        showFeedback("Reset $userName to role default permissions.")
    }

    fun setProfileTabIndex(index: Int) {
        _profileTabIndex.value = index.coerceIn(0, 2)
    }

    fun selectBackgroundPattern(pattern: ModernPattern) {
        repository.setBackgroundPattern(pattern)
        showFeedback("Background changed to ${pattern.displayName} ${pattern.emoji}")
    }

    fun openUserSettings() {
        _profileTabIndex.value = 0
        navigateTo(AppScreen.MY_PROFILE)
    }

    fun selectRegulatoryState(stateCode: String) {
        _selectedStateCode.value = stateCode
        val info = StateRegulationsRepository.getStateByCode(stateCode)
        showFeedback("Viewing ${info.stateName} (${info.agencyAcronym}) regulations.")
    }

    fun updateProfile(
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
        facilityName: String? = null
    ) {
        val user = currentUser.value ?: return
        val nextFacility = if (user.role == UserRole.MANAGER && !facilityName.isNullOrBlank()) {
            facilityName.trim()
        } else {
            user.facilityName
        }
        val updated = user.copy(
            name = name.trim().ifBlank { user.name },
            title = title.trim().ifBlank { user.title },
            phone = phone.trim(),
            email = email.trim(),
            address = address.trim(),
            credentials = credentials.trim(),
            education = education.trim(),
            certifications = certifications.trim(),
            shiftPreference = shiftPref.trim().ifBlank { user.shiftPreference },
            avatarId = avatarId,
            facilityName = nextFacility
        )
        viewModelScope.launch {
            repository.updateCurrentUser(updated)
            if (user.role == UserRole.MANAGER && !facilityName.isNullOrBlank() && nextFacility != user.facilityName) {
                repository.updateFacilityNameForAll(nextFacility)
            }
            showFeedback("Settings & profile saved successfully!")
        }
    }

    fun adminUpdateFacilityName(newFacilityName: String) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Only Dietary Manager can update the facility name.")
            return
        }
        val clean = newFacilityName.trim().ifBlank { "[enter facility name here]" }
        viewModelScope.launch {
            repository.updateFacilityNameForAll(clean)
            showFeedback("Facility name updated to '$clean' for all users.")
        }
    }

    fun adminUpdateEmployee(
        employee: Employee,
        newName: String,
        newTitle: String,
        newPin: String,
        newShiftPref: String,
        newPhone: String
    ) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Manager authorization required to edit employee profiles.")
            return
        }
        val cleanPin = newPin.filter { it.isDigit() }.take(6)
        if (cleanPin.length !in 4..6) {
            showFeedback("PIN must be 4 to 6 digits.")
            return
        }
        val updated = employee.copy(
            name = newName.trim().ifBlank { employee.name },
            title = newTitle.trim().ifBlank { employee.title },
            pin = cleanPin,
            shiftPreference = newShiftPref.trim().ifBlank { employee.shiftPreference },
            phone = newPhone.trim()
        )
        viewModelScope.launch {
            repository.adminUpdateEmployee(updated)
            showFeedback("Updated ${updated.name} successfully!")
        }
    }

    fun adminAddEmployee(name: String, title: String, pin: String, shiftPref: String) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Manager authorization required to add employees.")
            return
        }
        viewModelScope.launch {
            repository.adminAddEmployee(name, title, pin, shiftPref)
            showFeedback("Added ${name.ifBlank { "new employee" }} to staff roster.")
        }
    }

    fun updatePin(newPin: String) {
        val user = currentUser.value ?: return
        val cleanPin = newPin.filter { it.isDigit() }
        if (cleanPin.length in 4..6) {
            viewModelScope.launch {
                repository.updateCurrentUser(user.copy(pin = cleanPin))
                repository.markPinSetupCompleted(user.id)
                _showSetPinPrompt.value = false
                showFeedback("Security PIN updated.")
            }
        } else {
            showFeedback("PIN must be 4 to 6 digits.")
        }
    }

    // Temperature Logging
    fun recordTempLog(
        type: TempLogType,
        itemOrUnitName: String,
        temperatureF: Double,
        safeMinF: Double?,
        safeMaxF: Double?,
        mealOrShift: String,
        correctiveAction: String?
    ) {
        viewModelScope.launch {
            repository.addTempLog(
                logType = type,
                itemOrUnitName = itemOrUnitName,
                temperatureF = temperatureF,
                safeMinF = safeMinF,
                safeMaxF = safeMaxF,
                mealOrShift = mealOrShift,
                correctiveAction = correctiveAction
            )
            val isOutOfRange = (safeMinF != null && temperatureF < safeMinF) || (safeMaxF != null && temperatureF > safeMaxF)
            if (isOutOfRange) {
                showFeedback("Warning: Out-of-range temperature recorded with corrective action.")
            } else {
                showFeedback("Temperature logged: ${temperatureF}°F (Safe compliant)")
            }
        }
    }

    // Sanitation Logging
    fun recordSanitationLog(
        sanitizerType: String,
        stationLocation: String,
        ppmLevel: Int,
        targetMinPpm: Int,
        targetMaxPpm: Int,
        waterTempF: Double,
        correctiveAction: String?
    ) {
        viewModelScope.launch {
            repository.addSanitationLog(
                sanitizerType = sanitizerType,
                stationLocation = stationLocation,
                ppmLevel = ppmLevel,
                targetMinPpm = targetMinPpm,
                targetMaxPpm = targetMaxPpm,
                waterTempF = waterTempF,
                correctiveAction = correctiveAction
            )
            val isCompliant = ppmLevel in targetMinPpm..targetMaxPpm
            if (!isCompliant) {
                showFeedback("Non-compliant PPM level logged with corrective action.")
            } else {
                showFeedback("Sanitation test logged: $ppmLevel PPM (Compliant)")
            }
        }
    }

    // Dish Machine Logging
    fun recordDishMachineLog(
        machineType: String,
        washTempF: Double,
        rinseTempF: Double,
        sanitizerPpm: Int?,
        pressurePsi: Int,
        thermoLabelPassed: Boolean,
        mealService: String,
        correctiveAction: String?
    ) {
        viewModelScope.launch {
            repository.addDishMachineLog(
                machineType = machineType,
                washTempF = washTempF,
                rinseTempF = rinseTempF,
                sanitizerPpm = sanitizerPpm,
                pressurePsi = pressurePsi,
                thermoLabelPassed = thermoLabelPassed,
                mealService = mealService,
                correctiveAction = correctiveAction
            )
            showFeedback("Dish machine cycle logged (${washTempF}°F wash / ${rinseTempF}°F rinse)")
        }
    }

    // Cleaning Schedule Actions
    fun toggleCleaningTask(task: CleaningTask) {
        viewModelScope.launch {
            repository.toggleCleaningTaskComplete(task)
            if (!task.isCompleted) {
                showFeedback("Marked complete: ${task.taskName}")
            }
        }
    }

    fun managerSignOffTask(task: CleaningTask) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Manager authorization required for audit sign-off.")
            return
        }
        viewModelScope.launch {
            repository.managerSignOffCleaningTask(task)
            showFeedback("Manager sign-off recorded for ${task.taskName}")
        }
    }

    fun resetCleaningSchedule(frequency: CleaningFrequency) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Only Dietary Manager can reset schedules.")
            return
        }
        viewModelScope.launch {
            repository.resetCleaningSchedule(frequency)
            showFeedback("${frequency.name} cleaning schedule reset for new period.")
        }
    }

    // Shift & Time-Off Actions
    fun submitTimeOff(targetDate: String, shiftDetails: String, reason: String) {
        viewModelScope.launch {
            repository.submitTimeOffRequest(targetDate, shiftDetails, reason)
            showFeedback("Time-off request submitted to Dietary Manager for review.")
        }
    }

    fun claimOpenShift(openShift: OpenShift) {
        viewModelScope.launch {
            repository.claimOpenShift(openShift)
            showFeedback("Claimed ${openShift.roleTitle} shift on ${openShift.date}!")
        }
    }

    fun approveShiftRequest(request: ShiftRequest, managerNotes: String?) {
        if (currentUser.value?.role != UserRole.MANAGER) return
        viewModelScope.launch {
            repository.updateShiftRequestStatus(request, RequestStatus.APPROVED, managerNotes)
            showFeedback("Request from ${request.staffName} approved.")
        }
    }

    fun denyShiftRequest(request: ShiftRequest, managerNotes: String?) {
        if (currentUser.value?.role != UserRole.MANAGER) return
        viewModelScope.launch {
            repository.updateShiftRequestStatus(request, RequestStatus.DENIED, managerNotes)
            showFeedback("Request from ${request.staffName} denied.")
        }
    }

    // Chat & Messaging
    fun selectChatChannel(channel: String) {
        _selectedChatChannel.value = channel
    }

    fun sendChatMessage(text: String, isUrgent: Boolean = false) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(_selectedChatChannel.value, text.trim(), isUrgent)
            if (isUrgent) {
                showFeedback("URGENT Broadcast Alert sent to all dietary staff!")
            }
        }
    }

    fun broadcastUrgentAlert(alertMessage: String) {
        if (!accessPolicy.value.canAccess(currentUser.value, FeatureModule.EMERGENCY_ALERTS_POST)) {
            showFeedback("Emergency alert posting is restricted by Admin.")
            return
        }
        if (alertMessage.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage("Urgent Alerts", alertMessage.trim(), isUrgent = true)
            showFeedback("Emergency alert broadcast successfully.")
        }
    }

    fun postEmergencyAlert(alertMessage: String) {
        if (!accessPolicy.value.canAccess(currentUser.value, FeatureModule.EMERGENCY_ALERTS_POST)) {
            showFeedback("Emergency alert posting is restricted by Admin.")
            return
        }
        val cleanAlert = alertMessage.trim()
        if (cleanAlert.isBlank()) {
            showFeedback("Enter an emergency alert message before posting.")
            return
        }
        viewModelScope.launch {
            repository.sendMessage("Urgent Alerts", cleanAlert, isUrgent = true)
            showFeedback("Emergency alert posted to Urgent Alerts.")
        }
    }

    // Work Schedules & Webinars
    val workSchedules: StateFlow<Map<String, List<WorkScheduleItem>>> = repository.workSchedules
    val onlineWebinars: StateFlow<List<WebinarTraining>> = repository.onlineWebinars

    fun adminEditTempLog(log: TemperatureLog) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to edit logs.")
            return
        }
        viewModelScope.launch {
            repository.updateTempLog(log)
            showFeedback("Temperature log updated by Manager.")
        }
    }

    fun adminEditSanitationLog(log: SanitationLog) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to edit logs.")
            return
        }
        viewModelScope.launch {
            repository.updateSanitationLog(log)
            showFeedback("Sanitation log updated by Manager.")
        }
    }

    fun adminEditDishMachineLog(log: DishMachineLog) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to edit logs.")
            return
        }
        viewModelScope.launch {
            repository.updateDishMachineLog(log)
            showFeedback("Dish machine log updated by Manager.")
        }
    }

    fun adminEditCleaningTask(task: CleaningTask) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to edit cleaning schedules.")
            return
        }
        viewModelScope.launch {
            repository.updateCleaningTask(task)
            showFeedback("Facility job task '${task.taskName}' updated.")
        }
    }

    fun adminAddCleaningTask(
        taskName: String,
        area: String,
        frequency: CleaningFrequency,
        chemicalUsed: String,
        procedureSummary: String,
        assignedEmployeeId: String?
    ) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to add facility job duties.")
            return
        }
        if (taskName.isBlank()) {
            showFeedback("Enter a task or job duty name first.")
            return
        }
        viewModelScope.launch {
            repository.addCleaningTask(
                taskName = taskName,
                area = area,
                frequency = frequency,
                chemicalUsed = chemicalUsed,
                procedureSummary = procedureSummary,
                assignedEmployeeId = assignedEmployeeId
            )
            showFeedback("Added '${taskName.trim()}' to facility tasks.")
        }
    }

    fun adminAssignCleaningTask(task: CleaningTask, employeeId: String?) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to assign tasks to staff.")
            return
        }
        viewModelScope.launch {
            repository.assignCleaningTask(task, employeeId)
            val assigneeName = allUsers.value.firstOrNull { it.id == employeeId }?.name
            showFeedback(
                if (assigneeName != null) "Assigned '${task.taskName}' to $assigneeName."
                else "Cleared staff assignment on '${task.taskName}'."
            )
        }
    }

    fun adminDeleteCleaningTask(task: CleaningTask) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to delete facility tasks.")
            return
        }
        viewModelScope.launch {
            repository.deleteCleaningTask(task)
            showFeedback("Removed '${task.taskName}' from facility tasks.")
        }
    }

    fun adminEditRegulation(doc: IowaRegulationDoc) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to edit regulations and procedures.")
            return
        }
        viewModelScope.launch {
            repository.updateRegulation(doc)
            showFeedback("Manual chapter '${doc.title}' updated.")
        }
    }

    fun adminEditSchedule(employeeId: String, newSchedule: List<WorkScheduleItem>) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to edit work schedules.")
            return
        }
        repository.updateEmployeeSchedule(employeeId, newSchedule)
        showFeedback("Work schedule updated by Manager.")
    }

    fun adminEditWebinar(webinar: WebinarTraining) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Admin authorization required to edit training modules.")
            return
        }
        repository.updateWebinar(webinar)
        showFeedback("Webinar details updated.")
    }

    fun toggleWebinarComplete(webinarId: String) {
        repository.toggleWebinarComplete(webinarId)
        showFeedback("Webinar completion status updated.")
    }

    fun markWebinarWatched(webinarId: String) {
        repository.markWebinarWatched(webinarId)
        showFeedback("Webinar viewed! Quiz unlocked.")
    }

    fun recordWebinarQuizResult(webinarId: String, scorePercent: Int, passed: Boolean) {
        repository.recordWebinarQuizResult(webinarId, scorePercent, passed)
        showFeedback(
            if (passed) "Quiz passed ($scorePercent%)! Certificate saved."
            else "Quiz score: $scorePercent%. Review and retake to pass (70%+)."
        )
    }

    // Team Kudos Actions
    fun addKudo(
        recipientId: String?,
        recipientName: String,
        badgeType: KudoBadgeType,
        messageText: String,
        isPinnedByManager: Boolean = false
    ) {
        if (messageText.isBlank()) {
            showFeedback("Please write a cheer or shout-out message!")
            return
        }
        val isManagerPin = isPinnedByManager && currentUser.value?.role == UserRole.MANAGER
        repository.addKudo(
            recipientId = recipientId,
            recipientName = recipientName.ifBlank { "Entire Dietary Team" },
            badgeType = badgeType,
            messageText = messageText.trim().take(350),
            isPinnedByManager = isManagerPin
        )
        showFeedback("🎉 Shout-out posted to the Team Kudos board!")
    }

    fun reactToKudo(kudoId: Long, reactionType: String) {
        repository.reactToKudo(kudoId, reactionType)
    }

    fun togglePinKudo(kudoId: Long) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Only Dietary Managers can pin spotlights to top.")
            return
        }
        repository.togglePinKudo(kudoId)
        showFeedback("Spotlight pin status updated.")
    }

    fun adminDeleteKudo(kudoId: Long) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Only Admins can remove comments from the kudos board.")
            return
        }
        repository.deleteKudo(kudoId)
        showFeedback("Comment removed from kudos board.")
    }

    // Central Admin Dashboard: Toggle Edit Mode for Manuals
    fun toggleManualEditMode(enabled: Boolean? = null) {
        if (currentUser.value?.role != UserRole.MANAGER) {
            showFeedback("Only Dietary Manager can toggle manual edit mode.")
            return
        }
        val next = enabled ?: !_isManualEditMode.value
        _isManualEditMode.value = next
        showFeedback(
            if (next) "Manual Edit Mode ENABLED — SOPs & regulatory chapters are editable."
            else "Manual Edit Mode LOCKED — Manuals set to read-only review."
        )
    }

    // Dietary Compliance AI Advisor (Firebase AI Logic)
    fun askDietaryAiAdvisor(userPrompt: String) {
        if (userPrompt.isBlank()) {
            showFeedback("Enter a dietary compliance or SOP question first.")
            return
        }
        viewModelScope.launch {
            _aiUiState.value = AiUiState.Loading
            try {
                val fullText = aiRepository.streamComplianceAdvice(userPrompt.trim()) { partial ->
                    _aiUiState.value = AiUiState.Streaming(partial)
                }
                if (fullText.isNotBlank()) {
                    _aiUiState.value = AiUiState.Success(fullText)
                } else {
                    _aiUiState.value = AiUiState.Error("Gemini returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("DietaryViewModel", "AI request timed out", e)
                _aiUiState.value = AiUiState.Error("AI request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DietaryViewModel", "AI request failed", e)
                _aiUiState.value = AiUiState.Error(e.localizedMessage ?: "Failed to generate AI response.")
            }
        }
    }

    fun runLiveComplianceAuditBrief() {
        val currentTemps = tempLogs.value
        val outOfRangeTemps = currentTemps.filter { it.isOutOfRange }
        val nonCompliantSan = sanitationLogs.value.filter { !it.isCompliant }
        val failedDish = dishMachineLogs.value.filter { !it.isCompliant }
        val pendingTasks = cleaningTasks.value.count { !it.isCompleted }
        val stateInfo = StateRegulationsRepository.getStateByCode(_selectedStateCode.value)

        val prompt = buildString {
            append("Provide a concise 4-bullet ${stateInfo.stateName} (${stateInfo.agencyAcronym}) Compliance & Kitchen Readiness Brief based on live facility logs:\n")
            append("- Total temp logs: ${currentTemps.size}, Out-of-range alerts: ${outOfRangeTemps.size}\n")
            outOfRangeTemps.take(3).forEach {
                append("  * Alert: ${it.itemOrUnitName} at ${it.temperatureF}F (${it.mealOrShiftPeriod}) by ${it.loggedByStaffName}, Corrective: ${it.correctiveAction ?: "NONE"}\n")
            }
            append("- Non-compliant sanitizer PPM logs: ${nonCompliantSan.size}\n")
            append("- Failed dish machine cycles: ${failedDish.size}\n")
            append("- Pending cleaning tasks: $pendingTasks\n")
            append("Highlight immediate corrective actions required under ${stateInfo.ltcDietaryRuleRef} & CMS F-Tag 812 and prioritize staff assignments.")
        }
        askDietaryAiAdvisor(prompt)
    }

    fun draftUrgentAlertWithAi(topicHint: String, onDraftReady: (String) -> Unit) {
        viewModelScope.launch {
            _aiDraftAlertState.value = AiUiState.Loading
            try {
                val fullText = aiRepository.draftUrgentAlert(topicHint) { partial ->
                    _aiDraftAlertState.value = AiUiState.Streaming(partial)
                }
                if (fullText.isNotBlank()) {
                    _aiDraftAlertState.value = AiUiState.Success(fullText)
                    onDraftReady(fullText.trim())
                } else {
                    _aiDraftAlertState.value = AiUiState.Error("Gemini returned an empty alert draft.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("DietaryViewModel", "Alert draft timed out", e)
                _aiDraftAlertState.value = AiUiState.Error("Alert drafting timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DietaryViewModel", "Alert draft failed", e)
                _aiDraftAlertState.value = AiUiState.Error(e.localizedMessage ?: "Failed to draft alert.")
            }
        }
    }

    fun clearAiState() {
        _aiUiState.value = AiUiState.Idle
        _aiDraftAlertState.value = AiUiState.Idle
    }
}
