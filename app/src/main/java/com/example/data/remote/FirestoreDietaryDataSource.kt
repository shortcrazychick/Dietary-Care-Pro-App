package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.Employee
import com.example.data.model.KudoBadgeType
import com.example.data.model.RequestStatus
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.ShiftRequestType
import com.example.data.model.TeamKudo
import com.example.data.model.TempLogType
import com.example.data.model.TemperatureLog
import com.example.data.model.UserRole
import com.example.data.model.WorkScheduleItem
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class FirestoreDietaryDataSource(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> observeSubcollection(
        subcollection: String,
        clazz: Class<T>
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/$subcollection"
        emitAll(
            db.collection("users").document(uid).collection(subcollection)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTemperatureLogs(): Flow<List<FsTemperatureLog>> =
        observeSubcollection("temperature_logs", FsTemperatureLog::class.java)

    fun observeSanitationLogs(): Flow<List<FsSanitationLog>> =
        observeSubcollection("sanitation_logs", FsSanitationLog::class.java)

    fun observeDishMachineLogs(): Flow<List<FsDishMachineLog>> =
        observeSubcollection("dish_machine_logs", FsDishMachineLog::class.java)

    fun observeCleaningTasks(): Flow<List<FsCleaningTask>> =
        observeSubcollection("cleaning_tasks", FsCleaningTask::class.java)

    fun observeShiftRequests(): Flow<List<FsShiftRequest>> =
        observeSubcollection("shift_requests", FsShiftRequest::class.java)

    fun observeChatMessages(): Flow<List<FsChatMessage>> =
        observeSubcollection("chat_messages", FsChatMessage::class.java)

    fun observeTeamKudos(): Flow<List<FsTeamKudo>> =
        observeSubcollection("team_kudos", FsTeamKudo::class.java)

    fun observeStaffRoster(): Flow<List<FsStaffMember>> =
        observeSubcollection("staff_roster", FsStaffMember::class.java)

    fun observeWorkSchedules(): Flow<List<FsWorkScheduleDoc>> =
        observeSubcollection("work_schedules", FsWorkScheduleDoc::class.java)

    suspend fun ensureWorkspaceSeeded(
        defaultFacilityName: String,
        staff: List<Employee>,
        schedules: Map<String, List<WorkScheduleItem>>,
        tempLogs: List<TemperatureLog>,
        sanitationLogs: List<SanitationLog>,
        dishMachineLogs: List<DishMachineLog>,
        cleaningTasks: List<CleaningTask>,
        shiftRequests: List<ShiftRequest>,
        chatMessages: List<ChatMessage>,
        teamKudos: List<TeamKudo>
    ): Result<Unit> {
        var currentPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            currentPath = userRef.path
            val snapshot = userRef.get().await()
            if (!snapshot.exists()) {
                val googleUser = auth.currentUser
                val profilePayload = mapOf(
                    "userId" to uid,
                    "displayName" to (googleUser?.displayName?.take(100)?.ifBlank { null } ?: "Dietary Manager"),
                    "email" to googleUser?.email?.take(200),
                    "facilityName" to defaultFacilityName.take(150).ifBlank { "[enter facility name here]" },
                    "activeRole" to "MANAGER",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(profilePayload).await()

                staff.forEach { emp ->
                    createStaffMember(emp)
                }
                schedules.forEach { (empId, items) ->
                    createWorkSchedule(empId, items)
                }
                tempLogs.forEachIndexed { idx, log ->
                    createTemperatureLog("seed_temp_${idx + 1}", log)
                }
                sanitationLogs.forEachIndexed { idx, log ->
                    createSanitationLog("seed_san_${idx + 1}", log)
                }
                dishMachineLogs.forEachIndexed { idx, log ->
                    createDishMachineLog("seed_dish_${idx + 1}", log)
                }
                cleaningTasks.forEachIndexed { idx, task ->
                    createCleaningTask("seed_task_${idx + 1}", task)
                }
                shiftRequests.forEachIndexed { idx, req ->
                    createShiftRequest("seed_req_${idx + 1}", req)
                }
                chatMessages.forEachIndexed { idx, msg ->
                    createChatMessage("seed_msg_${idx + 1}", msg)
                }
                teamKudos.forEachIndexed { idx, kudo ->
                    createTeamKudo("seed_kudo_${idx + 1}", kudo)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun updateActiveRole(role: UserRole): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            path = ref.path
            ref.update(
                mapOf(
                    "activeRole" to if (role == UserRole.MANAGER) "MANAGER" else "EMPLOYEE",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWorkspaceFacilityName(newFacilityName: String, staffIds: List<String>): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = newFacilityName.trim().take(150).ifBlank { "[enter facility name here]" }
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "facilityName" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            staffIds.forEach { staffId ->
                val safeId = sanitizeDocId(staffId)
                val memberRef = userRef.collection("staff_roster").document(safeId)
                path = memberRef.path
                val snap = memberRef.get().await()
                if (snap.exists()) {
                    memberRef.update(
                        mapOf(
                            "facilityName" to cleanName,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createStaffMember(emp: Employee): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/staff_roster/${emp.id}"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(emp.id)
            val ref = db.collection("users").document(uid).collection("staff_roster").document(safeId)
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "staffId" to safeId.take(64),
                "name" to emp.name.trim().take(100).ifBlank { "Employee" },
                "role" to if (emp.role == UserRole.MANAGER) "MANAGER" else "EMPLOYEE",
                "title" to emp.title.trim().take(120).ifBlank { "Dietary Staff" },
                "pin" to emp.pin.filter { it.isDigit() }.take(6).padEnd(4, '0'),
                "avatarId" to emp.avatarId.take(64).ifBlank { "avatar_aide" },
                "facilityName" to emp.facilityName.trim().take(150).ifBlank { "[enter facility name here]" },
                "phone" to emp.phone.take(40),
                "email" to emp.email.take(200),
                "address" to emp.address.take(300),
                "credentials" to emp.credentials.take(300),
                "education" to emp.education.take(300),
                "hireDate" to emp.hireDate.take(40),
                "certifications" to emp.certifications.take(500),
                "shiftPreference" to emp.shiftPreference.take(150),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateStaffMember(emp: Employee): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/staff_roster/${emp.id}"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(emp.id)
            val ref = db.collection("users").document(uid).collection("staff_roster").document(safeId)
            path = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                return createStaffMember(emp)
            }
            ref.update(
                mapOf(
                    "name" to emp.name.trim().take(100).ifBlank { "Employee" },
                    "role" to if (emp.role == UserRole.MANAGER) "MANAGER" else "EMPLOYEE",
                    "title" to emp.title.trim().take(120).ifBlank { "Dietary Staff" },
                    "pin" to emp.pin.filter { it.isDigit() }.take(6).padEnd(4, '0'),
                    "avatarId" to emp.avatarId.take(64).ifBlank { "avatar_aide" },
                    "facilityName" to emp.facilityName.trim().take(150).ifBlank { "[enter facility name here]" },
                    "phone" to emp.phone.take(40),
                    "email" to emp.email.take(200),
                    "address" to emp.address.take(300),
                    "credentials" to emp.credentials.take(300),
                    "education" to emp.education.take(300),
                    "certifications" to emp.certifications.take(500),
                    "shiftPreference" to emp.shiftPreference.take(150),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createWorkSchedule(employeeId: String, items: List<WorkScheduleItem>): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/work_schedules/$employeeId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(employeeId)
            val ref = db.collection("users").document(uid).collection("work_schedules").document(safeId)
            path = ref.path
            val shiftsJson = serializeWorkSchedule(items).take(16000)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "employeeId" to safeId.take(64),
                    "shiftsJson" to shiftsJson,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWorkSchedule(employeeId: String, items: List<WorkScheduleItem>): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/work_schedules/$employeeId"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(employeeId)
            val ref = db.collection("users").document(uid).collection("work_schedules").document(safeId)
            path = ref.path
            val existing = ref.get().await()
            if (!existing.exists()) {
                return createWorkSchedule(employeeId, items)
            }
            ref.update(
                mapOf(
                    "shiftsJson" to serializeWorkSchedule(items).take(16000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createTemperatureLog(docId: String?, log: TemperatureLog): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/temperature_logs"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("temperature_logs")
            val ref = if (docId.isNullOrBlank()) colRef.document() else colRef.document(sanitizeDocId(docId))
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "logType" to log.logType.name,
                "itemOrUnitName" to log.itemOrUnitName.trim().take(120).ifBlank { "Unit" },
                "temperatureF" to log.temperatureF.coerceIn(-100.0, 500.0),
                "safeMinF" to log.safeMinF?.coerceIn(-100.0, 500.0),
                "safeMaxF" to log.safeMaxF?.coerceIn(-100.0, 500.0),
                "outOfRange" to log.isOutOfRange,
                "correctiveAction" to log.correctiveAction?.trim()?.take(500)?.ifBlank { null },
                "loggedByStaffName" to log.loggedByStaffName.take(100).ifBlank { "Dietary Staff" },
                "loggedByStaffId" to log.loggedByStaffId.take(64).ifBlank { "staff" },
                "mealOrShiftPeriod" to log.mealOrShiftPeriod.take(80).ifBlank { "Inspection" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTemperatureLog(docId: String, log: TemperatureLog): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/temperature_logs/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("temperature_logs").document(sanitizeDocId(docId))
            path = ref.path
            val updateMap = mutableMapOf<String, Any>(
                "itemOrUnitName" to log.itemOrUnitName.trim().take(120).ifBlank { "Unit" },
                "temperatureF" to log.temperatureF.coerceIn(-100.0, 500.0),
                "outOfRange" to log.isOutOfRange,
                "mealOrShiftPeriod" to log.mealOrShiftPeriod.take(80).ifBlank { "Inspection" },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val action = log.correctiveAction?.trim()?.take(500)?.ifBlank { null }
            updateMap["correctiveAction"] = action ?: FieldValue.delete()
            ref.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createSanitationLog(docId: String?, log: SanitationLog): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sanitation_logs"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("sanitation_logs")
            val ref = if (docId.isNullOrBlank()) colRef.document() else colRef.document(sanitizeDocId(docId))
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "sanitizerType" to log.sanitizerType.take(100).ifBlank { "Quat" },
                "stationLocation" to log.stationLocation.take(120).ifBlank { "3-Compartment Sink" },
                "ppmLevel" to log.ppmLevel.coerceIn(0, 10000),
                "targetMinPpm" to log.targetMinPpm.coerceIn(0, 10000),
                "targetMaxPpm" to log.targetMaxPpm.coerceIn(0, 10000),
                "waterTempF" to log.waterTempF.coerceIn(0.0, 250.0),
                "compliant" to log.isCompliant,
                "correctiveAction" to log.correctiveAction?.trim()?.take(500)?.ifBlank { null },
                "loggedByStaffName" to log.loggedByStaffName.take(100).ifBlank { "Dietary Staff" },
                "loggedByStaffId" to log.loggedByStaffId.take(64).ifBlank { "staff" },
                "shiftPeriod" to log.shiftPeriod.take(80).ifBlank { "Morning Shift" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSanitationLog(docId: String, log: SanitationLog): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/sanitation_logs/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("sanitation_logs").document(sanitizeDocId(docId))
            path = ref.path
            val updateMap = mutableMapOf<String, Any>(
                "stationLocation" to log.stationLocation.take(120).ifBlank { "3-Compartment Sink" },
                "ppmLevel" to log.ppmLevel.coerceIn(0, 10000),
                "waterTempF" to log.waterTempF.coerceIn(0.0, 250.0),
                "compliant" to log.isCompliant,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val action = log.correctiveAction?.trim()?.take(500)?.ifBlank { null }
            updateMap["correctiveAction"] = action ?: FieldValue.delete()
            ref.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createDishMachineLog(docId: String?, log: DishMachineLog): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/dish_machine_logs"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("dish_machine_logs")
            val ref = if (docId.isNullOrBlank()) colRef.document() else colRef.document(sanitizeDocId(docId))
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "machineType" to log.machineType.take(120).ifBlank { "High-Temperature Warewasher" },
                "washTempF" to log.washTempF.coerceIn(0.0, 300.0),
                "rinseTempF" to log.rinseTempF.coerceIn(0.0, 300.0),
                "sanitizerPpm" to log.sanitizerPpm?.coerceIn(0, 10000),
                "pressurePsi" to log.pressurePsi.coerceIn(0, 200),
                "thermoLabelPassed" to log.thermoLabelPassed,
                "compliant" to log.isCompliant,
                "correctiveAction" to log.correctiveAction?.trim()?.take(500)?.ifBlank { null },
                "loggedByStaffName" to log.loggedByStaffName.take(100).ifBlank { "Dietary Staff" },
                "loggedByStaffId" to log.loggedByStaffId.take(64).ifBlank { "staff" },
                "mealService" to log.mealService.take(80).ifBlank { "Lunch Run" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDishMachineLog(docId: String, log: DishMachineLog): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/dish_machine_logs/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("dish_machine_logs").document(sanitizeDocId(docId))
            path = ref.path
            val updateMap = mutableMapOf<String, Any>(
                "washTempF" to log.washTempF.coerceIn(0.0, 300.0),
                "rinseTempF" to log.rinseTempF.coerceIn(0.0, 300.0),
                "pressurePsi" to log.pressurePsi.coerceIn(0, 200),
                "thermoLabelPassed" to log.thermoLabelPassed,
                "compliant" to log.isCompliant,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            updateMap["sanitizerPpm"] = log.sanitizerPpm?.coerceIn(0, 10000) ?: FieldValue.delete()
            updateMap["correctiveAction"] = log.correctiveAction?.trim()?.take(500)?.ifBlank { null } ?: FieldValue.delete()
            ref.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createCleaningTask(docId: String?, task: CleaningTask): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cleaning_tasks"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("cleaning_tasks")
            val ref = if (docId.isNullOrBlank()) colRef.document() else colRef.document(sanitizeDocId(docId))
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "taskName" to task.taskName.take(160).ifBlank { "Cleaning Task" },
                "area" to task.area.take(100).ifBlank { "Kitchen" },
                "frequency" to task.frequency.name,
                "procedureSummary" to task.procedureSummary.take(600).ifBlank { "Sanitize surface." },
                "chemicalUsed" to task.chemicalUsed.take(120).ifBlank { "Quat Sanitizer" },
                "completed" to task.isCompleted,
                "completedByStaffName" to task.completedByStaffName?.take(100),
                "assignedEmployeeId" to task.assignedEmployeeId?.take(64)?.ifBlank { null },
                "managerSignOff" to task.managerSignOff,
                "managerSignOffBy" to task.managerSignOffBy?.take(100),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCleaningTaskStatus(docId: String, task: CleaningTask): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cleaning_tasks/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("cleaning_tasks").document(sanitizeDocId(docId))
            path = ref.path
            val updateMap = mutableMapOf<String, Any>(
                "completed" to task.isCompleted,
                "completedByStaffName" to (task.completedByStaffName?.take(100) ?: FieldValue.delete()),
                "managerSignOff" to task.managerSignOff,
                "managerSignOffBy" to (task.managerSignOffBy?.take(100) ?: FieldValue.delete()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCleaningTaskDetails(docId: String, task: CleaningTask): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cleaning_tasks/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("cleaning_tasks").document(sanitizeDocId(docId))
            path = ref.path
            ref.update(
                mapOf(
                    "taskName" to task.taskName.take(160).ifBlank { "Cleaning Task" },
                    "area" to task.area.take(100).ifBlank { "Kitchen" },
                    "frequency" to task.frequency.name,
                    "procedureSummary" to task.procedureSummary.take(600).ifBlank { "Sanitize surface." },
                    "chemicalUsed" to task.chemicalUsed.take(120).ifBlank { "Quat Sanitizer" },
                    "assignedEmployeeId" to (task.assignedEmployeeId?.take(64)?.ifBlank { null } ?: FieldValue.delete()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun assignCleaningTask(docId: String, employeeId: String?): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cleaning_tasks/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("cleaning_tasks").document(sanitizeDocId(docId))
            path = ref.path
            ref.update(
                mapOf(
                    "assignedEmployeeId" to (employeeId?.take(64)?.ifBlank { null } ?: FieldValue.delete()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCleaningTask(docId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cleaning_tasks/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("cleaning_tasks").document(sanitizeDocId(docId))
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createShiftRequest(docId: String?, request: ShiftRequest): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shift_requests"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("shift_requests")
            val ref = if (docId.isNullOrBlank()) colRef.document() else colRef.document(sanitizeDocId(docId))
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "requestType" to request.requestType.name,
                "staffId" to request.staffId.take(64).ifBlank { "emp" },
                "staffName" to request.staffName.take(100).ifBlank { "Staff Member" },
                "staffRoleTitle" to request.staffRoleTitle.take(100).ifBlank { "Dietary Staff" },
                "targetDate" to request.targetDate.take(60).ifBlank { "Upcoming" },
                "shiftDetails" to request.shiftDetails.take(200).ifBlank { "Shift" },
                "reasonOrNotes" to request.reasonOrNotes.take(500).ifBlank { "Request submitted" },
                "status" to request.status.name,
                "managerNotes" to request.managerNotes?.take(500)?.ifBlank { null },
                "reviewedByManagerName" to request.reviewedByManagerName?.take(100)?.ifBlank { null },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewShiftRequest(
        docId: String,
        newStatus: RequestStatus,
        managerNotes: String?,
        reviewedByManagerName: String?
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shift_requests/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("shift_requests").document(sanitizeDocId(docId))
            path = ref.path
            val updateMap = mutableMapOf<String, Any>(
                "status" to newStatus.name,
                "managerNotes" to (managerNotes?.take(500)?.ifBlank { null } ?: FieldValue.delete()),
                "reviewedByManagerName" to (reviewedByManagerName?.take(100)?.ifBlank { null } ?: FieldValue.delete()),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createChatMessage(docId: String?, msg: ChatMessage): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chat_messages"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("chat_messages")
            val ref = if (docId.isNullOrBlank()) colRef.document() else colRef.document(sanitizeDocId(docId))
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "channel" to msg.channel.take(80).ifBlank { "General Kitchen" },
                "senderId" to msg.senderId.take(64).ifBlank { "emp" },
                "senderName" to msg.senderName.take(100).ifBlank { "Dietary Staff" },
                "senderRole" to msg.senderRole.take(100).ifBlank { "Staff" },
                "messageText" to msg.messageText.take(1000).ifBlank { "Update" },
                "urgentAlert" to msg.isUrgentAlert,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createTeamKudo(docId: String?, kudo: TeamKudo): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/team_kudos"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("team_kudos")
            val ref = if (docId.isNullOrBlank()) colRef.document() else colRef.document(sanitizeDocId(docId))
            path = ref.path
            val payload = mapOf(
                "userId" to uid,
                "senderId" to kudo.senderId.take(64).ifBlank { "emp" },
                "senderName" to kudo.senderName.take(100).ifBlank { "Teammate" },
                "senderRole" to kudo.senderRole.take(100).ifBlank { "Staff" },
                "recipientName" to kudo.recipientName.take(100).ifBlank { "Dietary Team" },
                "badgeType" to kudo.badgeType.name,
                "messageText" to kudo.messageText.take(350).ifBlank { "Great work!" },
                "reactionHearts" to kudo.reactionHearts.coerceIn(0, 1_000_000),
                "reactionClaps" to kudo.reactionClaps.coerceIn(0, 1_000_000),
                "reactionFires" to kudo.reactionFires.coerceIn(0, 1_000_000),
                "reactionStars" to kudo.reactionStars.coerceIn(0, 1_000_000),
                "pinnedByManager" to kudo.isPinnedByManager,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSeededTeamKudos(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/team_kudos"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("team_kudos")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents
                .filter { doc ->
                    val sender = doc.getString("senderName").orEmpty()
                    val isPinned = doc.getBoolean("pinnedByManager") == true
                    doc.id.startsWith("seed_kudo_") ||
                        (isPinned && (sender.contains("Sarah Jenkins", ignoreCase = true) ||
                            sender.contains("CDM", ignoreCase = true)))
                }
                .forEach { doc ->
                    path = doc.reference.path
                    doc.reference.delete().await()
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSeededTemperatureLogs(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/temperature_logs"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("temperature_logs")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents
                .filter { it.id.startsWith("seed_temp_") }
                .forEach { doc ->
                    path = doc.reference.path
                    doc.reference.delete().await()
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSeededShiftRequests(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/shift_requests"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("shift_requests")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents
                .filter { doc ->
                    val targetDate = doc.getString("targetDate").orEmpty()
                    val shiftDetails = doc.getString("shiftDetails").orEmpty()
                    doc.id.startsWith("seed_req_") ||
                        (targetDate == "Nov 24 - Nov 26, 2026" && shiftDetails == "Full 3-Day PTO Request")
                }
                .forEach { doc ->
                    path = doc.reference.path
                    doc.reference.delete().await()
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSeededDishMachineLogs(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/dish_machine_logs"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("dish_machine_logs")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents
                .filter { doc ->
                    val machineType = doc.getString("machineType").orEmpty()
                    val staffId = doc.getString("loggedByStaffId").orEmpty()
                    val mealService = doc.getString("mealService").orEmpty()
                    doc.id.startsWith("seed_dish_") ||
                        (machineType == "High-Temperature Commercial Warewasher" &&
                            staffId == "aide_tyler" &&
                            mealService in setOf("Breakfast Tray Dishes", "Lunch Tray Dishes"))
                }
                .forEach { doc ->
                    path = doc.reference.path
                    doc.reference.delete().await()
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun ensureStaffMemberExists(emp: Employee): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/staff_roster/${emp.id}"
        return try {
            val uid = requireUserId()
            val safeId = sanitizeDocId(emp.id)
            val ref = db.collection("users").document(uid).collection("staff_roster").document(safeId)
            path = ref.path
            val snap = ref.get().await()
            if (!snap.exists()) {
                return createStaffMember(emp)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resetAllStaffPinsTo1234(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/staff_roster"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("staff_roster")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents.forEach { doc ->
                if (doc.getString("pin") != "1234") {
                    path = doc.reference.path
                    doc.reference.update(
                        mapOf(
                            "pin" to "1234",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSeededCompletedAndSignedTasks(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cleaning_tasks"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("cleaning_tasks")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents
                .filter { doc ->
                    val isCompleted = doc.getBoolean("completed") == true
                    val isSigned = doc.getBoolean("managerSignOff") == true
                    doc.id.startsWith("seed_task_") && (isCompleted || isSigned)
                }
                .forEach { doc ->
                    path = doc.reference.path
                    doc.reference.update(
                        mapOf(
                            "completed" to false,
                            "completedByStaffName" to FieldValue.delete(),
                            "managerSignOff" to false,
                            "managerSignOffBy" to FieldValue.delete(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSeededUrgentAlerts(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chat_messages"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("chat_messages")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents
                .filter { doc ->
                    val isUrgent = doc.getBoolean("urgentAlert") == true
                    val text = doc.getString("messageText") ?: ""
                    isUrgent && (doc.id.startsWith("seed_msg_") || text.startsWith("ATTENTION ALL DIETARY STAFF: State health inspectors"))
                }
                .forEach { doc ->
                    path = doc.reference.path
                    doc.reference.delete().await()
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearSeededShiftCoverageMessages(): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chat_messages"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("chat_messages")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents
                .filter { doc ->
                    val channel = doc.getString("channel").orEmpty()
                    val text = doc.getString("messageText").orEmpty()
                    channel == "Shift Coverage" &&
                        (doc.id.startsWith("seed_msg_") ||
                            text.startsWith("Looking for someone who can cover the evening tray line"))
                }
                .forEach { doc ->
                    path = doc.reference.path
                    doc.reference.delete().await()
                }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun clearLegacySeededStaffData(legacyPhones: Set<String>): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/staff_roster"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("staff_roster")
            path = colRef.path
            val snapshot = colRef.get().await()
            snapshot.documents.forEach { doc ->
                val updates = mutableMapOf<String, Any>()
                val phone = doc.getString("phone").orEmpty()
                if (phone in legacyPhones) {
                    updates["phone"] = ""
                }
                if (doc.id == "mgr_sarah") {
                    val title = doc.getString("title").orEmpty()
                    val name = doc.getString("name").orEmpty()
                    if (title == "Dietary Services Director" || title.contains("CDM", ignoreCase = true)) {
                        updates["title"] = "Dietary Manager"
                    }
                    if (name == "Dietary Manager, CDM" || name == "Sarah Jenkins, CDM, CFPP") {
                        updates["name"] = "Dietary Manager"
                    }
                }
                if (updates.isNotEmpty()) {
                    updates["updatedAt"] = FieldValue.serverTimestamp()
                    path = doc.reference.path
                    doc.reference.update(updates).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun refreshGenericSeededTasks(
        legacyTaskNames: Set<String>,
        genericTasks: List<CleaningTask>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/cleaning_tasks"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("cleaning_tasks")
            path = colRef.path
            val snapshot = colRef.get().await()
            val legacySeedDocs = snapshot.documents.filter { doc ->
                val name = doc.getString("taskName").orEmpty()
                doc.id.startsWith("seed_task_") && name in legacyTaskNames
            }
            if (legacySeedDocs.isNotEmpty()) {
                legacySeedDocs.forEach { doc ->
                    path = doc.reference.path
                    doc.reference.delete().await()
                }
                genericTasks.forEachIndexed { idx, task ->
                    createCleaningTask("seed_task_${idx + 1}", task)
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTeamKudoField(docId: String, field: String, value: Any): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/team_kudos/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("team_kudos").document(sanitizeDocId(docId))
            path = ref.path
            ref.update(
                mapOf(
                    field to value,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTeamKudo(docId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/team_kudos/$docId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("team_kudos").document(sanitizeDocId(docId))
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun sanitizeDocId(raw: String): String =
            raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128).ifBlank { "doc_1" }

        fun serializeWorkSchedule(items: List<WorkScheduleItem>): String {
            val array = JSONArray()
            items.forEach { item ->
                array.put(
                    JSONObject().apply {
                        put("day", item.dayOfWeek)
                        put("date", item.dateLabel)
                        put("time", item.shiftTime)
                        put("area", item.stationArea)
                        put("off", item.isOff)
                    }
                )
            }
            return array.toString()
        }

        fun deserializeWorkSchedule(json: String): List<WorkScheduleItem> {
            return try {
                val array = JSONArray(json)
                (0 until array.length()).map { idx ->
                    val obj = array.getJSONObject(idx)
                    WorkScheduleItem(
                        dayOfWeek = obj.optString("day", "Monday"),
                        dateLabel = obj.optString("date", ""),
                        shiftTime = obj.optString("time", "OFF"),
                        stationArea = obj.optString("area", "Dietary"),
                        isOff = obj.optBoolean("off", false)
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        inline fun <reified T : Enum<T>> safeEnum(raw: String, default: T): T =
            enumValues<T>().firstOrNull { it.name == raw } ?: default
    }
}
