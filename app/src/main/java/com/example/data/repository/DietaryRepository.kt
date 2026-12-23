package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.DietaryDatabase
import com.example.data.local.PreloadedData
import com.example.data.model.ChatMessage
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.Employee
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.KudoBadgeType
import com.example.data.model.ModernPattern
import com.example.data.model.OpenShift
import com.example.data.model.RegulationCategory
import com.example.data.model.RequestStatus
import com.example.data.model.RoleAccessPolicy
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.ShiftRequestType
import com.example.data.model.TeamKudo
import com.example.data.model.TempLog
import com.example.data.model.TempLogType
import com.example.data.model.TemperatureLog
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.WebinarTraining
import com.example.data.model.WorkScheduleItem
import com.example.data.remote.FirestoreDietaryDataSource
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.absoluteValue

class DietaryRepository(
    context: Context,
    private val remote: FirestoreDietaryDataSource? = null
) {

    private val prefs = context.applicationContext.getSharedPreferences("dietary_prefs", Context.MODE_PRIVATE)
    private val db = DietaryDatabase.getInstance(context.applicationContext)
    private val dao = db.dietaryDao()
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val tempDocIds = ConcurrentHashMap<Long, String>()
    private val sanDocIds = ConcurrentHashMap<Long, String>()
    private val dishDocIds = ConcurrentHashMap<Long, String>()
    private val taskDocIds = ConcurrentHashMap<Long, String>()
    private val shiftReqDocIds = ConcurrentHashMap<Long, String>()
    private val kudoDocIds = ConcurrentHashMap<Long, String>()

    // Currently logged-in dietary role user state
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    // Surface Firestore sync/write errors cleanly to ViewModel UI
    private val _syncErrors = MutableSharedFlow<String>(extraBufferCapacity = 12)
    val syncErrors: SharedFlow<String> = _syncErrors.asSharedFlow()

    private val _remoteUsers = MutableStateFlow<List<UserAccount>?>(null)
    private val _remoteTempLogs = MutableStateFlow<List<TempLog>?>(null)
    private val _remoteSanitationLogs = MutableStateFlow<List<SanitationLog>?>(null)
    private val _remoteDishMachineLogs = MutableStateFlow<List<DishMachineLog>?>(null)
    private val _remoteCleaningTasks = MutableStateFlow<List<CleaningTask>?>(null)
    private val _remoteShiftRequests = MutableStateFlow<List<ShiftRequest>?>(null)
    private val _remoteChatMessages = MutableStateFlow<List<ChatMessage>?>(null)

    private val _workSchedules = MutableStateFlow<Map<String, List<WorkScheduleItem>>>(
        PreloadedData.sampleWorkSchedules
    )
    val workSchedules: StateFlow<Map<String, List<WorkScheduleItem>>> = _workSchedules.asStateFlow()

    private val _onlineWebinars = MutableStateFlow<List<WebinarTraining>>(
        PreloadedData.sampleWebinars
    )
    val onlineWebinars: StateFlow<List<WebinarTraining>> = _onlineWebinars.asStateFlow()

    private val _teamKudos = MutableStateFlow<List<TeamKudo>>(
        PreloadedData.initialTeamKudos
    )
    val teamKudos: StateFlow<List<TeamKudo>> = _teamKudos.asStateFlow()

    private val _selectedBackgroundPattern = MutableStateFlow(ModernPattern.PLAID)
    val selectedBackgroundPattern: StateFlow<ModernPattern> = _selectedBackgroundPattern.asStateFlow()

    private val _accessPolicy = MutableStateFlow(
        RoleAccessPolicy.fromJson(prefs.getString(PREF_ACCESS_POLICY_JSON, null))
    )
    val accessPolicy: StateFlow<RoleAccessPolicy> = _accessPolicy.asStateFlow()

    fun updateAccessPolicy(newPolicy: RoleAccessPolicy) {
        _accessPolicy.value = newPolicy
        prefs.edit().putString(PREF_ACCESS_POLICY_JSON, newPolicy.toJson()).apply()
    }

    init {
        repoScope.launch {
            if (dao.getRegulationsCount() == 0) {
                dao.insertUsers(PreloadedData.users)
                PreloadedData.initialTempLogs.forEach { dao.insertTempLog(it) }
                PreloadedData.initialSanitationLogs.forEach { dao.insertSanitationLog(it) }
                PreloadedData.initialDishMachineLogs.forEach { dao.insertDishMachineLog(it) }
                dao.insertCleaningTasks(PreloadedData.initialCleaningTasks)
                PreloadedData.initialShiftRequests.forEach { dao.insertShiftRequest(it) }
                dao.insertOpenShifts(PreloadedData.initialOpenShifts)
                PreloadedData.initialChatMessages.forEach { dao.insertMessage(it) }
                dao.insertRegulations(PreloadedData.initialRegulations)
            }
            if (!prefs.getBoolean(PREF_CLEARED_SEEDED_PHONES_V1, false)) {
                dao.clearLegacySeededPhones(LEGACY_SEEDED_PHONES.toList())
                if (remote == null) {
                    prefs.edit().putBoolean(PREF_CLEARED_SEEDED_PHONES_V1, true).apply()
                }
            }
            if (!prefs.getBoolean(PREF_CLEARED_SEEDED_ALERTS_V1, false)) {
                dao.clearUrgentAlerts()
                if (remote == null) {
                    prefs.edit().putBoolean(PREF_CLEARED_SEEDED_ALERTS_V1, true).apply()
                }
            }
            if (!prefs.getBoolean(PREF_GENERIC_TASKS_V1, false)) {
                dao.deleteCleaningTasksByName(LEGACY_SEEDED_TASK_NAMES.toList())
                if (remote == null) {
                    dao.insertCleaningTasks(PreloadedData.initialCleaningTasks)
                    prefs.edit().putBoolean(PREF_GENERIC_TASKS_V1, true).apply()
                }
            }
            if (!prefs.getBoolean(PREF_CLEARED_SEEDED_TEMP_LOGS_V1, false)) {
                dao.clearAllTemperatureLogs()
                if (remote == null) {
                    prefs.edit().putBoolean(PREF_CLEARED_SEEDED_TEMP_LOGS_V1, true).apply()
                }
            }
            if (!prefs.getBoolean(PREF_RESET_SEEDED_TASKS_V2, false)) {
                dao.resetAllCleaningTasksCompletionAndSignOff()
                if (remote == null) {
                    prefs.edit().putBoolean(PREF_RESET_SEEDED_TASKS_V2, true).apply()
                }
            }
            if (!prefs.getBoolean(PREF_CLEARED_SEEDED_SHIFT_REQUESTS_V1, false)) {
                dao.clearSeededShiftRequests()
                if (remote == null) {
                    prefs.edit().putBoolean(PREF_CLEARED_SEEDED_SHIFT_REQUESTS_V1, true).apply()
                }
            }
            if (!prefs.getBoolean(PREF_CLEARED_SEEDED_OPEN_SHIFTS_V1, false)) {
                dao.clearSeededOpenShifts()
                prefs.edit().putBoolean(PREF_CLEARED_SEEDED_OPEN_SHIFTS_V1, true).apply()
            }
            if (!prefs.getBoolean(PREF_CLEARED_SEEDED_DISH_LOGS_V1, false)) {
                dao.clearSeededDishMachineLogs()
                if (remote == null) {
                    prefs.edit().putBoolean(PREF_CLEARED_SEEDED_DISH_LOGS_V1, true).apply()
                }
            }
            if (!prefs.getBoolean(PREF_CLEARED_SEEDED_SHIFT_COVERAGE_V1, false)) {
                dao.clearSeededShiftCoverageMessages()
                if (remote == null) {
                    prefs.edit().putBoolean(PREF_CLEARED_SEEDED_SHIFT_COVERAGE_V1, true).apply()
                }
            }
            if (!prefs.getBoolean(PREF_RESET_ALL_PINS_TO_1234_V1, false)) {
                dao.resetAllPinsTo1234()
                if (remote == null) {
                    prefs.edit().putBoolean(PREF_RESET_ALL_PINS_TO_1234_V1, true).apply()
                }
            }
            val separateAdmin = PreloadedData.users.firstOrNull { it.id == "admin_account" }
            if (separateAdmin != null && dao.getUserById(separateAdmin.id) == null) {
                dao.insertUser(separateAdmin)
            }
            // Ensure existing manager account gets its separate default password if blank/old
            dao.getUserById("mgr_sarah")?.let { existingMgr ->
                if (existingMgr.password == "admin" || existingMgr.password.isBlank()) {
                    dao.updateUser(existingMgr.copy(password = "manager"))
                }
            }
            val defaultMgr = dao.getUserById("mgr_sarah") ?: PreloadedData.users.first()
            _currentUser.value = defaultMgr
            _selectedBackgroundPattern.value = loadUserBackgroundPattern(defaultMgr.id)
            loadWebinarsForUser(defaultMgr.id)

            if (remote != null) {
                val seedResult = remote.ensureWorkspaceSeeded(
                    defaultFacilityName = defaultMgr.facilityName,
                    staff = PreloadedData.users,
                    schedules = PreloadedData.sampleWorkSchedules,
                    tempLogs = PreloadedData.initialTempLogs,
                    sanitationLogs = PreloadedData.initialSanitationLogs,
                    dishMachineLogs = PreloadedData.initialDishMachineLogs,
                    cleaningTasks = PreloadedData.initialCleaningTasks,
                    shiftRequests = PreloadedData.initialShiftRequests,
                    chatMessages = PreloadedData.initialChatMessages,
                    teamKudos = PreloadedData.initialTeamKudos
                )
                seedResult.onFailure { err ->
                    _syncErrors.tryEmit(err.localizedMessage ?: "Failed to sync dietary workspace.")
                }
                if (!prefs.getBoolean(PREF_CLEARED_SEEDED_KUDOS_V1, false) ||
                    !prefs.getBoolean(PREF_CLEARED_SEEDED_SPOTLIGHTS_V2, false)
                ) {
                    remote.clearSeededTeamKudos().onSuccess {
                        prefs.edit()
                            .putBoolean(PREF_CLEARED_SEEDED_KUDOS_V1, true)
                            .putBoolean(PREF_CLEARED_SEEDED_SPOTLIGHTS_V2, true)
                            .apply()
                    }
                }
                if (!prefs.getBoolean(PREF_CLEARED_SEEDED_TEMP_LOGS_V1, false)) {
                    remote.clearSeededTemperatureLogs().onSuccess {
                        prefs.edit().putBoolean(PREF_CLEARED_SEEDED_TEMP_LOGS_V1, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_RESET_SEEDED_TASKS_V2, false)) {
                    remote.clearSeededCompletedAndSignedTasks().onSuccess {
                        prefs.edit().putBoolean(PREF_RESET_SEEDED_TASKS_V2, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_CLEARED_SEEDED_ALERTS_V1, false)) {
                    remote.clearSeededUrgentAlerts().onSuccess {
                        prefs.edit().putBoolean(PREF_CLEARED_SEEDED_ALERTS_V1, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_CLEARED_SEEDED_PHONES_V1, false)) {
                    remote.clearLegacySeededStaffData(LEGACY_SEEDED_PHONES).onSuccess {
                        prefs.edit().putBoolean(PREF_CLEARED_SEEDED_PHONES_V1, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_GENERIC_TASKS_V1, false)) {
                    remote.refreshGenericSeededTasks(
                        legacyTaskNames = LEGACY_SEEDED_TASK_NAMES,
                        genericTasks = PreloadedData.initialCleaningTasks
                    ).onSuccess {
                        prefs.edit().putBoolean(PREF_GENERIC_TASKS_V1, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_CLEARED_SEEDED_SHIFT_REQUESTS_V1, false)) {
                    remote.clearSeededShiftRequests().onSuccess {
                        prefs.edit().putBoolean(PREF_CLEARED_SEEDED_SHIFT_REQUESTS_V1, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_CLEARED_SEEDED_DISH_LOGS_V1, false)) {
                    remote.clearSeededDishMachineLogs().onSuccess {
                        prefs.edit().putBoolean(PREF_CLEARED_SEEDED_DISH_LOGS_V1, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_CLEARED_SEEDED_SHIFT_COVERAGE_V1, false)) {
                    remote.clearSeededShiftCoverageMessages().onSuccess {
                        prefs.edit().putBoolean(PREF_CLEARED_SEEDED_SHIFT_COVERAGE_V1, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_ADDED_SEPARATE_ADMIN_V1, false) && separateAdmin != null) {
                    remote.ensureStaffMemberExists(
                        separateAdmin.copy(facilityName = defaultMgr.facilityName)
                    ).onSuccess {
                        prefs.edit().putBoolean(PREF_ADDED_SEPARATE_ADMIN_V1, true).apply()
                    }
                }
                if (!prefs.getBoolean(PREF_RESET_ALL_PINS_TO_1234_V1, false)) {
                    remote.resetAllStaffPinsTo1234().onSuccess {
                        prefs.edit().putBoolean(PREF_RESET_ALL_PINS_TO_1234_V1, true).apply()
                    }
                }
                startFirestoreObservers(remote)
            }
        }
    }

    private fun startFirestoreObservers(ds: FirestoreDietaryDataSource) {
        launchObserved(ds.observeStaffRoster(), "staff roster") { docs ->
            if (docs.isNotEmpty()) {
                val mapped = docs.map { fs ->
                    val staffId = fs.staffId.ifBlank { fs.id }
                    val normalizedFacility = when (fs.facilityName.trim()) {
                        "", "Prairie Meadows Care Center - Long Term Care", "Prairie Meadows Care Center",
                        "Iowa Crest Healthcare - Long Term Care" -> "[enter facility name here]"
                        else -> fs.facilityName
                    }
                    val normalizedCerts = if (
                        staffId == "mgr_sarah" &&
                        fs.certifications == "Certified Dietary Manager (CDM, CFPP), ServSafe Food Protection Manager Instructor, Iowa DIA Health Standards Certified"
                    ) {
                        ""
                    } else {
                        fs.certifications ?: ""
                    }
                    val normalizedName = if (
                        staffId == "mgr_sarah" &&
                        (fs.name == "Dietary Manager, CDM" || fs.name == "Sarah Jenkins, CDM, CFPP")
                    ) {
                        "Dietary Manager"
                    } else {
                        fs.name
                    }
                    val normalizedTitle = if (
                        staffId == "mgr_sarah" &&
                        (fs.title == "Dietary Services Director" || fs.title == "Dietary Manager, CDM")
                    ) {
                        "Dietary Manager"
                    } else {
                        fs.title
                    }
                    val rawPhone = fs.phone?.trim().orEmpty()
                    val normalizedPhone = if (rawPhone in LEGACY_SEEDED_PHONES) "" else rawPhone
                    val existingPassword = dao.getEmployeeById(staffId)?.password?.ifBlank { null }
                        ?: PreloadedData.users.firstOrNull { it.id == staffId }?.password
                        ?: ""
                    Employee(
                        id = staffId,
                        name = normalizedName,
                        role = FirestoreDietaryDataSource.safeEnum(fs.role, UserRole.EMPLOYEE),
                        title = normalizedTitle,
                        pin = fs.pin,
                        password = existingPassword,
                        avatarId = fs.avatarId,
                        facilityName = normalizedFacility,
                        phone = normalizedPhone,
                        email = fs.email ?: "",
                        address = fs.address ?: "",
                        credentials = fs.credentials ?: "",
                        education = fs.education ?: "",
                        hireDate = fs.hireDate ?: "2024-01-01",
                        certifications = normalizedCerts,
                        shiftPreference = fs.shiftPreference ?: "Day Shift"
                    )
                }.sortedWith(compareBy<Employee> { it.role != UserRole.MANAGER }.thenBy { it.id == "admin_account" }.thenBy { it.name })
                _remoteUsers.value = mapped
                dao.insertEmployees(mapped)
                val activeId = _currentUser.value?.id
                if (activeId != null) {
                    mapped.firstOrNull { it.id == activeId }?.let { _currentUser.value = it }
                }
            }
        }

        launchObserved(ds.observeWorkSchedules(), "work schedules") { docs ->
            if (docs.isNotEmpty()) {
                val updatedMap = _workSchedules.value.toMutableMap()
                docs.forEach { fs ->
                    val empId = fs.employeeId.ifBlank { fs.id }
                    val parsed = FirestoreDietaryDataSource.deserializeWorkSchedule(fs.shiftsJson)
                    if (parsed.isNotEmpty()) {
                        updatedMap[empId] = parsed
                    }
                }
                _workSchedules.value = updatedMap
            }
        }

        launchObserved(ds.observeTemperatureLogs(), "temperature logs") { docs ->
            val mapped = docs.map { fs ->
                val localId = stableId(fs.id)
                tempDocIds[localId] = fs.id
                TemperatureLog(
                    id = localId,
                    timestamp = fs.createdAt.toMillisOrNow(),
                    logType = FirestoreDietaryDataSource.safeEnum(fs.logType, TempLogType.REFRIGERATOR),
                    itemOrUnitName = fs.itemOrUnitName,
                    temperatureF = fs.temperatureF,
                    safeMinF = fs.safeMinF,
                    safeMaxF = fs.safeMaxF,
                    isOutOfRange = fs.outOfRange,
                    correctiveAction = fs.correctiveAction,
                    loggedByStaffName = fs.loggedByStaffName,
                    loggedByStaffId = fs.loggedByStaffId,
                    mealOrShiftPeriod = fs.mealOrShiftPeriod
                )
            }.sortedByDescending { it.timestamp }
            _remoteTempLogs.value = mapped
        }

        launchObserved(ds.observeSanitationLogs(), "sanitation logs") { docs ->
            val mapped = docs.map { fs ->
                val localId = stableId(fs.id)
                sanDocIds[localId] = fs.id
                SanitationLog(
                    id = localId,
                    timestamp = fs.createdAt.toMillisOrNow(),
                    sanitizerType = fs.sanitizerType,
                    stationLocation = fs.stationLocation,
                    ppmLevel = fs.ppmLevel.toInt(),
                    targetMinPpm = fs.targetMinPpm.toInt(),
                    targetMaxPpm = fs.targetMaxPpm.toInt(),
                    waterTempF = fs.waterTempF,
                    isCompliant = fs.compliant,
                    correctiveAction = fs.correctiveAction,
                    loggedByStaffName = fs.loggedByStaffName,
                    loggedByStaffId = fs.loggedByStaffId,
                    shiftPeriod = fs.shiftPeriod
                )
            }.sortedByDescending { it.timestamp }
            _remoteSanitationLogs.value = mapped
        }

        launchObserved(ds.observeDishMachineLogs(), "dish machine logs") { docs ->
            val mapped = docs.map { fs ->
                val localId = stableId(fs.id)
                dishDocIds[localId] = fs.id
                DishMachineLog(
                    id = localId,
                    timestamp = fs.createdAt.toMillisOrNow(),
                    machineType = fs.machineType,
                    washTempF = fs.washTempF,
                    rinseTempF = fs.rinseTempF,
                    sanitizerPpm = fs.sanitizerPpm?.toInt(),
                    pressurePsi = fs.pressurePsi.toInt(),
                    thermoLabelPassed = fs.thermoLabelPassed,
                    isCompliant = fs.compliant,
                    correctiveAction = fs.correctiveAction,
                    loggedByStaffName = fs.loggedByStaffName,
                    loggedByStaffId = fs.loggedByStaffId,
                    mealService = fs.mealService
                )
            }.sortedByDescending { it.timestamp }
            _remoteDishMachineLogs.value = mapped
        }

        launchObserved(ds.observeCleaningTasks(), "cleaning tasks") { docs ->
            val mapped = docs.map { fs ->
                val localId = stableId(fs.id)
                taskDocIds[localId] = fs.id
                CleaningTask(
                    id = localId,
                    taskName = fs.taskName,
                    area = fs.area,
                    frequency = FirestoreDietaryDataSource.safeEnum(fs.frequency, CleaningFrequency.DAILY),
                    procedureSummary = fs.procedureSummary,
                    chemicalUsed = fs.chemicalUsed,
                    isCompleted = fs.completed,
                    completedAt = if (fs.completed) fs.updatedAt.toMillisOrNow() else null,
                    completedByStaffName = fs.completedByStaffName,
                    assignedEmployeeId = fs.assignedEmployeeId?.ifBlank { null },
                    managerSignOff = fs.managerSignOff,
                    managerSignOffBy = fs.managerSignOffBy,
                    createdAtTimestamp = fs.createdAt.toMillisOrNow()
                )
            }.sortedWith(compareBy<CleaningTask> { it.area }.thenBy { it.taskName })
            _remoteCleaningTasks.value = mapped
        }

        launchObserved(ds.observeShiftRequests(), "shift requests") { docs ->
            val mapped = docs.map { fs ->
                val localId = stableId(fs.id)
                shiftReqDocIds[localId] = fs.id
                ShiftRequest(
                    id = localId,
                    requestType = FirestoreDietaryDataSource.safeEnum(fs.requestType, ShiftRequestType.TIME_OFF),
                    staffId = fs.staffId,
                    staffName = fs.staffName,
                    staffRoleTitle = fs.staffRoleTitle,
                    targetDate = fs.targetDate,
                    shiftDetails = fs.shiftDetails,
                    reasonOrNotes = fs.reasonOrNotes,
                    status = FirestoreDietaryDataSource.safeEnum(fs.status, RequestStatus.PENDING),
                    managerNotes = fs.managerNotes,
                    reviewedByManagerName = fs.reviewedByManagerName,
                    createdAt = fs.createdAt.toMillisOrNow()
                )
            }.sortedByDescending { it.createdAt }
            _remoteShiftRequests.value = mapped
        }

        launchObserved(ds.observeChatMessages(), "team chat") { docs ->
            val mapped = docs.map { fs ->
                ChatMessage(
                    id = stableId(fs.id),
                    channel = fs.channel,
                    senderId = fs.senderId,
                    senderName = fs.senderName,
                    senderRole = fs.senderRole,
                    messageText = fs.messageText,
                    isUrgentAlert = fs.urgentAlert,
                    timestamp = fs.createdAt.toMillisOrNow()
                )
            }.sortedBy { it.timestamp }
            _remoteChatMessages.value = mapped
        }

        launchObserved(ds.observeTeamKudos(), "team kudos") { docs ->
            val mapped = docs.map { fs ->
                val localId = stableId(fs.id)
                kudoDocIds[localId] = fs.id
                TeamKudo(
                    id = localId,
                    senderId = fs.senderId,
                    senderName = fs.senderName,
                    senderRole = fs.senderRole,
                    recipientName = fs.recipientName,
                    badgeType = FirestoreDietaryDataSource.safeEnum(fs.badgeType, KudoBadgeType.TEAM_PLAYER),
                    messageText = fs.messageText,
                    timestamp = fs.createdAt.toMillisOrNow(),
                    reactionHearts = fs.reactionHearts.toInt(),
                    reactionClaps = fs.reactionClaps.toInt(),
                    reactionFires = fs.reactionFires.toInt(),
                    reactionStars = fs.reactionStars.toInt(),
                    isPinnedByManager = fs.pinnedByManager
                )
            }.sortedByDescending { it.timestamp }
            _teamKudos.value = mapped
        }
    }

    private fun <T> launchObserved(
        flow: Flow<List<T>>,
        label: String,
        onValue: suspend (List<T>) -> Unit
    ) {
        repoScope.launch {
            flow
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing $label", rootError)
                    _syncErrors.tryEmit(rootError.localizedMessage ?: "Failed to sync $label")
                }
                .collect { onValue(it) }
        }
    }

    fun close() {
        repoScope.cancel()
    }

    // Auth & Session
    fun switchActiveUser(user: UserAccount) {
        _currentUser.value = user
        _selectedBackgroundPattern.value = loadUserBackgroundPattern(user.id)
        loadWebinarsForUser(user.id)
        if (remote != null) {
            repoScope.launch {
                remote.updateActiveRole(user.role).onFailure {
                    _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update role")
                }
            }
        }
    }

    fun setBackgroundPattern(pattern: ModernPattern) {
        val userId = _currentUser.value?.id ?: "default"
        prefs.edit().putString("$PREF_BG_PATTERN_PREFIX$userId", pattern.name).apply()
        _selectedBackgroundPattern.value = pattern
    }

    fun loadUserBackgroundPattern(userId: String): ModernPattern {
        val stored = prefs.getString("$PREF_BG_PATTERN_PREFIX$userId", null)
        return ModernPattern.values().firstOrNull { it.name == stored } ?: ModernPattern.PLAID
    }

    fun hasCompletedPinSetup(userId: String): Boolean =
        prefs.getBoolean("$PREF_CUSTOM_PIN_SET_PREFIX$userId", false)

    fun markPinSetupCompleted(userId: String) {
        prefs.edit().putBoolean("$PREF_CUSTOM_PIN_SET_PREFIX$userId", true).apply()
    }

    suspend fun updateCurrentUser(updatedUser: UserAccount) {
        dao.updateUser(updatedUser)
        _currentUser.value = updatedUser
        _remoteUsers.value = _remoteUsers.value?.map {
            if (it.id == updatedUser.id) updatedUser else it
        }
        remote?.updateStaffMember(updatedUser)?.onFailure {
            _syncErrors.tryEmit(it.localizedMessage ?: "Failed to save profile to cloud")
        }
    }

    suspend fun updateFacilityNameForAll(newFacilityName: String) {
        val cleanName = newFacilityName.trim().ifBlank { "[enter facility name here]" }
        dao.updateAllFacilityNames(cleanName)
        _currentUser.value = _currentUser.value?.copy(facilityName = cleanName)
        val currentRoster = _remoteUsers.value ?: PreloadedData.users
        _remoteUsers.value = _remoteUsers.value?.map { it.copy(facilityName = cleanName) }
        val staffIds = currentRoster.map { it.id }.distinct()
        remote?.updateWorkspaceFacilityName(cleanName, staffIds)?.onFailure {
            _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update facility name across roster")
        }
    }

    suspend fun adminUpdateEmployee(updatedEmployee: Employee) {
        dao.updateEmployee(updatedEmployee)
        if (_currentUser.value?.id == updatedEmployee.id) {
            _currentUser.value = updatedEmployee
        }
        _remoteUsers.value = _remoteUsers.value?.map {
            if (it.id == updatedEmployee.id) updatedEmployee else it
        }
        remote?.updateStaffMember(updatedEmployee)?.onFailure {
            _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update staff member")
        }
    }

    suspend fun adminAddEmployee(
        name: String,
        title: String,
        pin: String,
        shiftPreference: String
    ) {
        val currentFacility = _currentUser.value?.facilityName ?: "[enter facility name here]"
        val existingCount = (_remoteUsers.value?.count { it.role == UserRole.EMPLOYEE }
            ?: PreloadedData.users.count { it.role == UserRole.EMPLOYEE }) + 1
        val newEmp = Employee(
            id = "emp_${System.currentTimeMillis()}",
            name = name.trim().ifBlank { "Employee $existingCount" },
            role = UserRole.EMPLOYEE,
            title = title.trim().ifBlank { "Dietary Aide" },
            pin = pin.filter { it.isDigit() }.take(6).ifBlank { "1234" }.padEnd(4, '0'),
            avatarId = "avatar_aide",
            facilityName = currentFacility,
            email = "employee$existingCount@facilityhealth.org",
            shiftPreference = shiftPreference.trim().ifBlank { "Day Shift (6:00 AM - 2:30 PM)" }
        )
        val defaultSchedule = listOf(
            WorkScheduleItem("Monday", "Week 1", newEmp.shiftPreference, "Dietary Line"),
            WorkScheduleItem("Tuesday", "Week 1", newEmp.shiftPreference, "Dietary Line"),
            WorkScheduleItem("Wednesday", "Week 1", newEmp.shiftPreference, "Dietary Line"),
            WorkScheduleItem("Thursday", "Week 1", "OFF", "Scheduled Rest Day", isOff = true),
            WorkScheduleItem("Friday", "Week 1", newEmp.shiftPreference, "Dietary Line"),
            WorkScheduleItem("Saturday", "Week 1", newEmp.shiftPreference, "Weekend Tray Line"),
            WorkScheduleItem("Sunday", "Week 1", "OFF", "Scheduled Rest Day", isOff = true)
        )
        dao.insertEmployee(newEmp)
        updateEmployeeSchedule(newEmp.id, defaultSchedule)
        remote?.createStaffMember(newEmp)?.onFailure {
            _syncErrors.tryEmit(it.localizedMessage ?: "Failed to add employee")
        }
    }

    suspend fun registerAccountWithEmailPassword(
        name: String,
        email: String,
        password: String
    ): Result<Employee> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = password.trim()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your full name."))
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (cleanPassword.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        val localUsers = dao.getAllUsers().first()
        val allKnown = (localUsers + _remoteUsers.value.orEmpty()).distinctBy { it.id }
        if (allKnown.any { it.email.trim().equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }
        val currentFacility = _currentUser.value?.facilityName ?: "[enter facility name here]"
        val newEmp = Employee(
            id = "emp_${System.currentTimeMillis()}",
            name = cleanName,
            role = UserRole.EMPLOYEE,
            title = "Dietary Staff",
            pin = "1234",
            password = cleanPassword,
            avatarId = "avatar_aide",
            facilityName = currentFacility,
            email = cleanEmail,
            shiftPreference = "Day Shift (6:00 AM - 2:30 PM)"
        )
        val defaultSchedule = listOf(
            WorkScheduleItem("Monday", "Week 1", newEmp.shiftPreference, "Dietary Line"),
            WorkScheduleItem("Tuesday", "Week 1", newEmp.shiftPreference, "Dietary Line"),
            WorkScheduleItem("Wednesday", "Week 1", newEmp.shiftPreference, "Dietary Line"),
            WorkScheduleItem("Thursday", "Week 1", "OFF", "Scheduled Rest Day", isOff = true),
            WorkScheduleItem("Friday", "Week 1", newEmp.shiftPreference, "Dietary Line"),
            WorkScheduleItem("Saturday", "Week 1", newEmp.shiftPreference, "Weekend Tray Line"),
            WorkScheduleItem("Sunday", "Week 1", "OFF", "Scheduled Rest Day", isOff = true)
        )
        dao.insertEmployee(newEmp)
        _remoteUsers.value = _remoteUsers.value?.let { it + newEmp }
        updateEmployeeSchedule(newEmp.id, defaultSchedule)
        // Only non-sensitive profile metadata is synced; password stays local-only in Room.
        remote?.createStaffMember(newEmp)?.onFailure {
            _syncErrors.tryEmit(it.localizedMessage ?: "Failed to sync new account to cloud")
        }
        return Result.success(newEmp)
    }

    fun getAllUsers(): Flow<List<UserAccount>> =
        kotlinx.coroutines.flow.combine(dao.getAllUsers(), _remoteUsers) { local, remoteList ->
            if (!remoteList.isNullOrEmpty()) remoteList else local
        }

    // Temperature Logs
    fun getAllTempLogs(): Flow<List<TempLog>> =
        kotlinx.coroutines.flow.combine(dao.getAllTempLogs(), _remoteTempLogs) { local, remoteList ->
            remoteList ?: local
        }

    suspend fun addTempLog(
        logType: TempLogType,
        itemOrUnitName: String,
        temperatureF: Double,
        safeMinF: Double?,
        safeMaxF: Double?,
        mealOrShift: String,
        correctiveAction: String?
    ) {
        val user = _currentUser.value
        val isOutOfRange = (safeMinF != null && temperatureF < safeMinF) || (safeMaxF != null && temperatureF > safeMaxF)
        val log = TempLog(
            logType = logType,
            itemOrUnitName = itemOrUnitName,
            temperatureF = temperatureF,
            safeMinF = safeMinF,
            safeMaxF = safeMaxF,
            isOutOfRange = isOutOfRange,
            correctiveAction = if (isOutOfRange) correctiveAction else null,
            loggedByStaffName = user?.name ?: "Dietary Staff",
            loggedByStaffId = user?.id ?: "unknown",
            mealOrShiftPeriod = mealOrShift
        )
        if (remote != null) {
            remote.createTemperatureLog(null, log).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to save temperature log")
            }
        } else {
            dao.insertTempLog(log)
        }
    }

    // Sanitation Logs
    fun getAllSanitationLogs(): Flow<List<SanitationLog>> =
        kotlinx.coroutines.flow.combine(dao.getAllSanitationLogs(), _remoteSanitationLogs) { local, remoteList ->
            remoteList ?: local
        }

    suspend fun addSanitationLog(
        sanitizerType: String,
        stationLocation: String,
        ppmLevel: Int,
        targetMinPpm: Int,
        targetMaxPpm: Int,
        waterTempF: Double,
        correctiveAction: String?
    ) {
        val user = _currentUser.value
        val isCompliant = ppmLevel in targetMinPpm..targetMaxPpm
        val log = SanitationLog(
            sanitizerType = sanitizerType,
            stationLocation = stationLocation,
            ppmLevel = ppmLevel,
            targetMinPpm = targetMinPpm,
            targetMaxPpm = targetMaxPpm,
            waterTempF = waterTempF,
            isCompliant = isCompliant,
            correctiveAction = if (!isCompliant) correctiveAction else null,
            loggedByStaffName = user?.name ?: "Dietary Staff",
            loggedByStaffId = user?.id ?: "unknown"
        )
        if (remote != null) {
            remote.createSanitationLog(null, log).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to save sanitation log")
            }
        } else {
            dao.insertSanitationLog(log)
        }
    }

    // Dish Machine Logs
    fun getAllDishMachineLogs(): Flow<List<DishMachineLog>> =
        kotlinx.coroutines.flow.combine(dao.getAllDishMachineLogs(), _remoteDishMachineLogs) { local, remoteList ->
            remoteList ?: local
        }

    suspend fun addDishMachineLog(
        machineType: String,
        washTempF: Double,
        rinseTempF: Double,
        sanitizerPpm: Int?,
        pressurePsi: Int,
        thermoLabelPassed: Boolean,
        mealService: String,
        correctiveAction: String?
    ) {
        val user = _currentUser.value
        val isHighTemp = machineType.contains("High-Temp", ignoreCase = true)
        val isCompliant = if (isHighTemp) {
            washTempF >= 150.0 && rinseTempF >= 180.0 && thermoLabelPassed
        } else {
            washTempF >= 120.0 && (sanitizerPpm ?: 0) >= 50
        }
        val log = DishMachineLog(
            machineType = machineType,
            washTempF = washTempF,
            rinseTempF = rinseTempF,
            sanitizerPpm = sanitizerPpm,
            pressurePsi = pressurePsi,
            thermoLabelPassed = thermoLabelPassed,
            isCompliant = isCompliant,
            correctiveAction = if (!isCompliant) correctiveAction else null,
            loggedByStaffName = user?.name ?: "Dietary Staff",
            loggedByStaffId = user?.id ?: "unknown",
            mealService = mealService
        )
        if (remote != null) {
            remote.createDishMachineLog(null, log).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to save dish machine log")
            }
        } else {
            dao.insertDishMachineLog(log)
        }
    }

    // Cleaning Schedule
    fun getAllCleaningTasks(): Flow<List<CleaningTask>> =
        kotlinx.coroutines.flow.combine(dao.getAllCleaningTasks(), _remoteCleaningTasks) { local, remoteList ->
            remoteList ?: local
        }

    suspend fun toggleCleaningTaskComplete(task: CleaningTask) {
        val user = _currentUser.value
        val newStatus = !task.isCompleted
        val updated = task.copy(
            isCompleted = newStatus,
            completedAt = if (newStatus) System.currentTimeMillis() else null,
            completedByStaffName = if (newStatus) user?.name else null,
            completedByStaffId = if (newStatus) user?.id else null,
            managerSignOff = if (!newStatus) false else task.managerSignOff,
            managerSignOffBy = if (!newStatus) null else task.managerSignOffBy
        )
        val docId = taskDocIds[task.id]
        if (remote != null && docId != null) {
            remote.updateCleaningTaskStatus(docId, updated).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update cleaning task")
            }
        } else {
            dao.updateCleaningTask(updated)
        }
    }

    suspend fun managerSignOffCleaningTask(task: CleaningTask) {
        val user = _currentUser.value
        if (user?.role == UserRole.MANAGER) {
            val updated = task.copy(
                managerSignOff = true,
                managerSignOffBy = user.name,
                managerSignOffAt = System.currentTimeMillis()
            )
            val docId = taskDocIds[task.id]
            if (remote != null && docId != null) {
                remote.updateCleaningTaskStatus(docId, updated).onFailure {
                    _syncErrors.tryEmit(it.localizedMessage ?: "Failed to sign off cleaning task")
                }
            } else {
                dao.updateCleaningTask(updated)
            }
        }
    }

    suspend fun resetCleaningSchedule(frequency: CleaningFrequency) {
        if (remote != null) {
            val current = _remoteCleaningTasks.value.orEmpty().filter { it.frequency == frequency }
            current.forEach { task ->
                val docId = taskDocIds[task.id] ?: return@forEach
                val resetTask = task.copy(
                    isCompleted = false,
                    completedAt = null,
                    completedByStaffName = null,
                    completedByStaffId = null,
                    managerSignOff = false,
                    managerSignOffBy = null,
                    managerSignOffAt = null
                )
                remote.updateCleaningTaskStatus(docId, resetTask).onFailure {
                    _syncErrors.tryEmit(it.localizedMessage ?: "Failed to reset cleaning task")
                }
            }
        } else {
            dao.resetCleaningSchedule(frequency)
        }
    }

    // Shift Requests & Open Shifts
    fun getAllShiftRequests(): Flow<List<ShiftRequest>> =
        kotlinx.coroutines.flow.combine(dao.getAllShiftRequests(), _remoteShiftRequests) { local, remoteList ->
            remoteList ?: local
        }

    suspend fun submitTimeOffRequest(targetDate: String, shiftDetails: String, reason: String) {
        val user = _currentUser.value
        val request = ShiftRequest(
            requestType = ShiftRequestType.TIME_OFF,
            staffId = user?.id ?: "emp_unknown",
            staffName = user?.name ?: "Staff Member",
            staffRoleTitle = user?.title ?: "Dietary Staff",
            targetDate = targetDate,
            shiftDetails = shiftDetails,
            reasonOrNotes = reason,
            status = RequestStatus.PENDING
        )
        if (remote != null) {
            remote.createShiftRequest(null, request).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to submit shift request")
            }
        } else {
            dao.insertShiftRequest(request)
        }
    }

    suspend fun updateShiftRequestStatus(request: ShiftRequest, newStatus: RequestStatus, managerNotes: String?) {
        val user = _currentUser.value
        val updated = request.copy(
            status = newStatus,
            managerNotes = managerNotes,
            reviewedByManagerName = user?.name
        )
        val docId = shiftReqDocIds[request.id]
        if (remote != null && docId != null) {
            remote.reviewShiftRequest(docId, newStatus, managerNotes, user?.name).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update shift request")
            }
        } else {
            dao.updateShiftRequest(updated)
        }
    }

    fun getAllOpenShifts(): Flow<List<OpenShift>> = dao.getAllOpenShifts()

    suspend fun claimOpenShift(openShift: OpenShift) {
        val user = _currentUser.value
        val updated = openShift.copy(
            isClaimed = true,
            claimedByStaffName = user?.name,
            claimedByStaffId = user?.id
        )
        dao.updateOpenShift(updated)

        val request = ShiftRequest(
            requestType = ShiftRequestType.OPEN_SHIFT_PICKUP,
            staffId = user?.id ?: "emp_unknown",
            staffName = user?.name ?: "Staff Member",
            staffRoleTitle = user?.title ?: "Dietary Staff",
            targetDate = openShift.date,
            shiftDetails = "${openShift.roleTitle} - ${openShift.hours} (${openShift.station})",
            reasonOrNotes = "Shift pickup requested by ${user?.name}. Incentive: ${openShift.incentiveBonus ?: "None"}",
            status = RequestStatus.APPROVED,
            reviewedByManagerName = "Auto-Reserved / Manager Confirmation"
        )
        if (remote != null) {
            remote.createShiftRequest(null, request).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to record open shift pickup")
            }
        } else {
            dao.insertShiftRequest(request)
        }
    }

    // Team Chat & Urgent Broadcasts
    fun getAllChatMessages(): Flow<List<ChatMessage>> =
        kotlinx.coroutines.flow.combine(dao.getAllMessages(), _remoteChatMessages) { local, remoteList ->
            remoteList ?: local
        }

    fun getUrgentAlerts(): Flow<List<ChatMessage>> =
        kotlinx.coroutines.flow.combine(dao.getUrgentAlerts(), _remoteChatMessages) { local, remoteList ->
            remoteList?.filter { it.isUrgentAlert }?.sortedByDescending { it.timestamp }?.take(5) ?: local
        }

    suspend fun sendMessage(channel: String, text: String, isUrgent: Boolean = false) {
        val user = _currentUser.value
        val msg = ChatMessage(
            channel = channel,
            senderId = user?.id ?: "emp",
            senderName = user?.name ?: "Dietary Staff",
            senderRole = user?.formattedTitleWithCredentials()?.ifBlank { "Staff" } ?: "Staff",
            messageText = text,
            isUrgentAlert = isUrgent
        )
        if (remote != null) {
            remote.createChatMessage(null, msg).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to send message")
            }
        } else {
            dao.insertMessage(msg)
        }
    }

    // Admin Log & Manual Editing
    suspend fun updateTempLog(log: TemperatureLog) {
        val docId = tempDocIds[log.id]
        if (remote != null && docId != null) {
            remote.updateTemperatureLog(docId, log).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update temp log")
            }
        } else {
            dao.updateTemperatureLog(log)
        }
    }

    suspend fun updateSanitationLog(log: SanitationLog) {
        val docId = sanDocIds[log.id]
        if (remote != null && docId != null) {
            remote.updateSanitationLog(docId, log).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update sanitation log")
            }
        } else {
            dao.updateSanitationLog(log)
        }
    }

    suspend fun updateDishMachineLog(log: DishMachineLog) {
        val docId = dishDocIds[log.id]
        if (remote != null && docId != null) {
            remote.updateDishMachineLog(docId, log).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update dish machine log")
            }
        } else {
            dao.updateDishMachineLog(log)
        }
    }

    suspend fun updateCleaningTask(task: CleaningTask) {
        val docId = taskDocIds[task.id]
        if (remote != null && docId != null) {
            remote.updateCleaningTaskDetails(docId, task).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update cleaning task")
            }
        } else {
            dao.updateCleaningTask(task)
        }
    }

    suspend fun addCleaningTask(
        taskName: String,
        area: String,
        frequency: CleaningFrequency,
        chemicalUsed: String,
        procedureSummary: String,
        assignedEmployeeId: String? = null
    ) {
        val task = CleaningTask(
            taskName = taskName.trim().ifBlank { "Custom Facility Duty" },
            area = area.trim().ifBlank { "Main Kitchen" },
            frequency = frequency,
            chemicalUsed = chemicalUsed.trim().ifBlank { "Approved Sanitizer" },
            procedureSummary = procedureSummary.trim().ifBlank { "Follow facility sanitation SOP." },
            assignedEmployeeId = assignedEmployeeId?.ifBlank { null }
        )
        if (remote != null) {
            remote.createCleaningTask(null, task).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to add facility task")
            }
        } else {
            dao.insertCleaningTask(task)
        }
    }

    suspend fun assignCleaningTask(task: CleaningTask, employeeId: String?) {
        val cleanId = employeeId?.ifBlank { null }
        val updated = task.copy(assignedEmployeeId = cleanId)
        val docId = taskDocIds[task.id]
        if (remote != null && docId != null) {
            remote.assignCleaningTask(docId, cleanId).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to assign task")
            }
        } else {
            dao.updateCleaningTask(updated)
        }
    }

    suspend fun deleteCleaningTask(task: CleaningTask) {
        val docId = taskDocIds[task.id]
        if (remote != null && docId != null) {
            remote.deleteCleaningTask(docId).onFailure {
                _syncErrors.tryEmit(it.localizedMessage ?: "Failed to remove task")
            }
        } else {
            dao.deleteCleaningTask(task)
        }
    }

    suspend fun updateRegulation(doc: IowaRegulationDoc) {
        dao.updateRegulation(doc)
    }

    // Work Schedules
    fun updateEmployeeSchedule(employeeId: String, newSchedule: List<WorkScheduleItem>) {
        val current = _workSchedules.value.toMutableMap()
        current[employeeId] = newSchedule
        _workSchedules.value = current
        if (remote != null) {
            repoScope.launch {
                remote.updateWorkSchedule(employeeId, newSchedule).onFailure {
                    _syncErrors.tryEmit(it.localizedMessage ?: "Failed to update schedule")
                }
            }
        }
    }

    private fun webinarPrefKey(userId: String, webinarId: String, field: String): String =
        "webinar_${userId}_${webinarId}_$field"

    private fun loadWebinarsForUser(userId: String) {
        _onlineWebinars.value = PreloadedData.sampleWebinars.map { base ->
            val watched = prefs.getBoolean(webinarPrefKey(userId, base.id, "watched"), base.isWatched)
            val completed = prefs.getBoolean(webinarPrefKey(userId, base.id, "completed"), base.isCompleted)
            val passed = prefs.getBoolean(webinarPrefKey(userId, base.id, "passed"), base.quizPassed)
            val scoreVal = prefs.getInt(webinarPrefKey(userId, base.id, "score"), -1)
            val compDate = prefs.getString(webinarPrefKey(userId, base.id, "date"), base.completionDate)
            val cert = prefs.getString(webinarPrefKey(userId, base.id, "cert"), base.certificateNumber)
            base.copy(
                isWatched = watched || completed,
                isCompleted = completed,
                quizPassed = passed,
                quizScorePercent = if (scoreVal >= 0) scoreVal else base.quizScorePercent,
                completionDate = compDate,
                certificateNumber = cert
            )
        }
    }

    private fun persistWebinarState(userId: String, webinar: WebinarTraining) {
        prefs.edit()
            .putBoolean(webinarPrefKey(userId, webinar.id, "watched"), webinar.isWatched)
            .putBoolean(webinarPrefKey(userId, webinar.id, "completed"), webinar.isCompleted)
            .putBoolean(webinarPrefKey(userId, webinar.id, "passed"), webinar.quizPassed)
            .putInt(webinarPrefKey(userId, webinar.id, "score"), webinar.quizScorePercent ?: -1)
            .putString(webinarPrefKey(userId, webinar.id, "date"), webinar.completionDate)
            .putString(webinarPrefKey(userId, webinar.id, "cert"), webinar.certificateNumber)
            .apply()
    }

    fun updateWebinar(updated: WebinarTraining) {
        val userId = _currentUser.value?.id ?: "default"
        _onlineWebinars.value = _onlineWebinars.value.map {
            if (it.id == updated.id) {
                persistWebinarState(userId, updated)
                updated
            } else it
        }
    }

    fun markWebinarWatched(webinarId: String) {
        val userId = _currentUser.value?.id ?: "default"
        _onlineWebinars.value = _onlineWebinars.value.map { w ->
            if (w.id == webinarId && !w.isWatched) {
                val updated = w.copy(isWatched = true)
                persistWebinarState(userId, updated)
                updated
            } else w
        }
    }

    fun recordWebinarQuizResult(webinarId: String, scorePercent: Int, passed: Boolean) {
        val userId = _currentUser.value?.id ?: "default"
        val todayLabel = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.US)
            .format(java.util.Date())
        _onlineWebinars.value = _onlineWebinars.value.map { w ->
            if (w.id == webinarId) {
                val updated = if (passed) {
                    w.copy(
                        isWatched = true,
                        quizScorePercent = scorePercent,
                        quizPassed = true,
                        isCompleted = true,
                        completionDate = todayLabel,
                        certificateNumber = w.certificateNumber ?: "CERT-${System.currentTimeMillis().toString().takeLast(6)}"
                    )
                } else {
                    w.copy(
                        isWatched = true,
                        quizScorePercent = scorePercent
                    )
                }
                persistWebinarState(userId, updated)
                updated
            } else w
        }
    }

    fun toggleWebinarComplete(webinarId: String) {
        val userId = _currentUser.value?.id ?: "default"
        val todayLabel = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.US)
            .format(java.util.Date())
        _onlineWebinars.value = _onlineWebinars.value.map { w ->
            if (w.id == webinarId) {
                val newStatus = !w.isCompleted
                val updated = w.copy(
                    isCompleted = newStatus,
                    isWatched = if (newStatus) true else w.isWatched,
                    completionDate = if (newStatus) todayLabel else null,
                    certificateNumber = if (newStatus) "CERT-${System.currentTimeMillis().toString().takeLast(6)}" else null
                )
                persistWebinarState(userId, updated)
                updated
            } else w
        }
    }

    // Iowa Regulations & Manuals
    fun getAllRegulations(): Flow<List<IowaRegulationDoc>> = dao.getAllRegulations()
    fun getRegulationsByCategory(category: RegulationCategory): Flow<List<IowaRegulationDoc>> =
        dao.getRegulationsByCategory(category)

    // Team Kudos & Daily Shout-Outs
    fun addKudo(
        recipientId: String?,
        recipientName: String,
        badgeType: KudoBadgeType,
        messageText: String,
        isPinnedByManager: Boolean = false
    ) {
        val user = _currentUser.value
        val newKudo = TeamKudo(
            id = System.currentTimeMillis(),
            senderId = user?.id ?: "emp",
            senderName = user?.name ?: "Dietary Teammate",
            senderRole = user?.formattedTitleWithCredentials()?.ifBlank { "Staff" } ?: "Staff",
            recipientId = recipientId,
            recipientName = recipientName,
            badgeType = badgeType,
            messageText = messageText.take(350),
            timestamp = System.currentTimeMillis(),
            isPinnedByManager = isPinnedByManager
        )
        if (remote != null) {
            repoScope.launch {
                remote.createTeamKudo(null, newKudo).onFailure {
                    _syncErrors.tryEmit(it.localizedMessage ?: "Failed to post kudo")
                }
            }
        } else {
            _teamKudos.value = listOf(newKudo) + _teamKudos.value
        }
    }

    fun reactToKudo(kudoId: Long, reactionType: String) {
        val target = _teamKudos.value.firstOrNull { it.id == kudoId } ?: return
        val (field, nextCount) = when (reactionType.lowercase()) {
            "heart" -> "reactionHearts" to (target.reactionHearts + 1)
            "clap" -> "reactionClaps" to (target.reactionClaps + 1)
            "fire" -> "reactionFires" to (target.reactionFires + 1)
            "star" -> "reactionStars" to (target.reactionStars + 1)
            else -> "reactionHearts" to (target.reactionHearts + 1)
        }
        val docId = kudoDocIds[kudoId]
        if (remote != null && docId != null) {
            repoScope.launch {
                remote.updateTeamKudoField(docId, field, nextCount).onFailure {
                    _syncErrors.tryEmit(it.localizedMessage ?: "Failed to record reaction")
                }
            }
        } else {
            _teamKudos.value = _teamKudos.value.map { kudo ->
                if (kudo.id == kudoId) {
                    when (field) {
                        "reactionHearts" -> kudo.copy(reactionHearts = nextCount)
                        "reactionClaps" -> kudo.copy(reactionClaps = nextCount)
                        "reactionFires" -> kudo.copy(reactionFires = nextCount)
                        else -> kudo.copy(reactionStars = nextCount)
                    }
                } else kudo
            }
        }
    }

    fun togglePinKudo(kudoId: Long) {
        val target = _teamKudos.value.firstOrNull { it.id == kudoId } ?: return
        val nextPinned = !target.isPinnedByManager
        val docId = kudoDocIds[kudoId]
        if (remote != null && docId != null) {
            repoScope.launch {
                remote.updateTeamKudoField(docId, "pinnedByManager", nextPinned).onFailure {
                    _syncErrors.tryEmit(it.localizedMessage ?: "Failed to pin kudo")
                }
            }
        } else {
            _teamKudos.value = _teamKudos.value.map { kudo ->
                if (kudo.id == kudoId) kudo.copy(isPinnedByManager = nextPinned) else kudo
            }
        }
    }

    fun deleteKudo(kudoId: Long) {
        val docId = kudoDocIds[kudoId]
        _teamKudos.value = _teamKudos.value.filterNot { it.id == kudoId }
        if (remote != null && docId != null) {
            repoScope.launch {
                remote.deleteTeamKudo(docId).onFailure {
                    _syncErrors.tryEmit(it.localizedMessage ?: "Failed to remove kudo")
                }
            }
        }
    }

    private fun stableId(docId: String): Long {
        val hash = docId.hashCode().toLong().absoluteValue
        return if (hash == 0L) 1L else hash
    }

    private fun Timestamp?.toMillisOrNow(): Long =
        this?.toDate()?.time ?: System.currentTimeMillis()

    companion object {
        private const val TAG = "DietaryRepository"
        private const val PREF_CLEARED_SEEDED_KUDOS_V1 = "cleared_seeded_kudos_v1"
        private const val PREF_CLEARED_SEEDED_SPOTLIGHTS_V2 = "cleared_seeded_spotlights_v2"
        private const val PREF_CLEARED_SEEDED_TEMP_LOGS_V1 = "cleared_seeded_temp_logs_v1"
        private const val PREF_RESET_SEEDED_TASKS_V2 = "reset_seeded_tasks_v2"
        private const val PREF_CLEARED_SEEDED_ALERTS_V1 = "cleared_seeded_alerts_v1"
        private const val PREF_CLEARED_SEEDED_PHONES_V1 = "cleared_seeded_phones_v1"
        private const val PREF_GENERIC_TASKS_V1 = "generic_tasks_v1"
        private const val PREF_CLEARED_SEEDED_SHIFT_REQUESTS_V1 = "cleared_seeded_shift_requests_v1"
        private const val PREF_CLEARED_SEEDED_OPEN_SHIFTS_V1 = "cleared_seeded_open_shifts_v1"
        private const val PREF_CLEARED_SEEDED_DISH_LOGS_V1 = "cleared_seeded_dish_logs_v1"
        private const val PREF_CLEARED_SEEDED_SHIFT_COVERAGE_V1 = "cleared_seeded_shift_coverage_v1"
        private const val PREF_ADDED_SEPARATE_ADMIN_V1 = "added_separate_admin_v1"
        private const val PREF_RESET_ALL_PINS_TO_1234_V1 = "reset_all_pins_to_1234_v1"
        private const val PREF_CUSTOM_PIN_SET_PREFIX = "custom_pin_set_"
        private const val PREF_ACCESS_POLICY_JSON = "access_policy_json_v1"
        private const val PREF_BG_PATTERN_PREFIX = "bg_pattern_"

        val LEGACY_SEEDED_PHONES = setOf(
            "515-555-8821",
            "515-555-4309",
            "515-555-9182",
            "515-555-1204",
            "515-555-0100",
            "515-555-0142"
        )

        val LEGACY_SEEDED_TASK_NAMES = setOf(
            "Disinfect Food Prep Stainless Tables & Sinks",
            "Empty, Clean & Delime 3-Compartment Sink",
            "Clean Steam Table Wells & Drains",
            "Scrub & Mop Kitchen Floors with Enzyme Degreaser",
            "Trash Receptacles Disinfection & Relining",
            "Deep Clean & Delime Commercial Dish Machine",
            "Wash & Sanitize Range Hood Grease Filters",
            "Walk-in Cooler Shelving & Floor Drains Scrub",
            "Tray Line Food Delivery Carts Interior & Wheels",
            "Empty, Sanitize & Descale Commercial Ice Machine",
            "Convection Ovens & Steamer Boiler Blowdown",
            "Dry Storage Overhead Lights, Vents & High Dusting",
            "Emergency Blood / Body Fluid Spill Kit Protocol",
            "Allergen Station Wash & Dedicated Utensil Sanitizing"
        )
    }
}
