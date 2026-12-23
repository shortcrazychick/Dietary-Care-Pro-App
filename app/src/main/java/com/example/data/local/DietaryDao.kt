package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ChatMessage
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.Employee
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.OpenShift
import com.example.data.model.RegulationCategory
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.TempLogType
import com.example.data.model.TemperatureLog
import kotlinx.coroutines.flow.Flow

@Dao
interface DietaryDao {
    // Employee Profiles
    @Query("SELECT * FROM employees ORDER BY role ASC, name ASC")
    fun getAllEmployees(): Flow<List<Employee>>

    fun getAllUsers(): Flow<List<Employee>> = getAllEmployees()

    @Query("SELECT * FROM employees WHERE id = :employeeId LIMIT 1")
    suspend fun getEmployeeById(employeeId: String): Employee?

    suspend fun getUserById(userId: String): Employee? = getEmployeeById(userId)

    @Query("SELECT * FROM employees WHERE id = :employeeId LIMIT 1")
    fun observeEmployeeById(employeeId: String): Flow<Employee?>

    fun observeUserById(userId: String): Flow<Employee?> = observeEmployeeById(userId)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee)

    suspend fun insertUser(user: Employee) = insertEmployee(user)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployees(employees: List<Employee>)

    suspend fun insertUsers(users: List<Employee>) = insertEmployees(users)

    @Update
    suspend fun updateEmployee(employee: Employee)

    suspend fun updateUser(user: Employee) = updateEmployee(user)

    @Query("UPDATE employees SET facilityName = :facilityName")
    suspend fun updateAllFacilityNames(facilityName: String)

    @Query("UPDATE employees SET phone = '' WHERE phone IN (:legacyPhones)")
    suspend fun clearLegacySeededPhones(legacyPhones: List<String>)

    @Query("UPDATE employees SET pin = '1234'")
    suspend fun resetAllPinsTo1234()

    // Temperature Logs
    @Query("SELECT * FROM temperature_logs ORDER BY timestamp DESC")
    fun getAllTemperatureLogs(): Flow<List<TemperatureLog>>

    fun getAllTempLogs(): Flow<List<TemperatureLog>> = getAllTemperatureLogs()

    @Query("SELECT * FROM temperature_logs WHERE logType = :type ORDER BY timestamp DESC")
    fun getTempLogsByType(type: TempLogType): Flow<List<TemperatureLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemperatureLog(log: TemperatureLog)

    suspend fun insertTempLog(log: TemperatureLog) = insertTemperatureLog(log)

    @Delete
    suspend fun deleteTemperatureLog(log: TemperatureLog)

    suspend fun deleteTempLog(log: TemperatureLog) = deleteTemperatureLog(log)

    @Update
    suspend fun updateTemperatureLog(log: TemperatureLog)

    suspend fun updateTempLog(log: TemperatureLog) = updateTemperatureLog(log)

    @Query("DELETE FROM temperature_logs")
    suspend fun clearAllTemperatureLogs()

    // Sanitation PPM Logs
    @Query("SELECT * FROM sanitation_logs ORDER BY timestamp DESC")
    fun getAllSanitationLogs(): Flow<List<SanitationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSanitationLog(log: SanitationLog)

    @Update
    suspend fun updateSanitationLog(log: SanitationLog)

    // Dish Machine Logs
    @Query("SELECT * FROM dish_machine_logs ORDER BY timestamp DESC")
    fun getAllDishMachineLogs(): Flow<List<DishMachineLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDishMachineLog(log: DishMachineLog)

    @Update
    suspend fun updateDishMachineLog(log: DishMachineLog)

    @Query("DELETE FROM dish_machine_logs WHERE machineType = 'High-Temperature Commercial Warewasher' AND loggedByStaffId = 'aide_tyler' AND mealService IN ('Breakfast Tray Dishes', 'Lunch Tray Dishes')")
    suspend fun clearSeededDishMachineLogs()

    // Cleaning Tasks
    @Query("SELECT * FROM cleaning_tasks ORDER BY area ASC, taskName ASC")
    fun getAllCleaningTasks(): Flow<List<CleaningTask>>

    @Query("SELECT * FROM cleaning_tasks WHERE frequency = :frequency ORDER BY area ASC, taskName ASC")
    fun getCleaningTasksByFrequency(frequency: CleaningFrequency): Flow<List<CleaningTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCleaningTask(task: CleaningTask)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCleaningTasks(tasks: List<CleaningTask>)

    @Update
    suspend fun updateCleaningTask(task: CleaningTask)

    @Delete
    suspend fun deleteCleaningTask(task: CleaningTask)

    @Query("UPDATE cleaning_tasks SET isCompleted = 0, completedAt = NULL, completedByStaffName = NULL, completedByStaffId = NULL, managerSignOff = 0, managerSignOffBy = NULL, managerSignOffAt = NULL WHERE frequency = :frequency")
    suspend fun resetCleaningSchedule(frequency: CleaningFrequency)

    @Query("DELETE FROM cleaning_tasks WHERE taskName IN (:legacyNames)")
    suspend fun deleteCleaningTasksByName(legacyNames: List<String>)

    @Query("UPDATE cleaning_tasks SET isCompleted = 0, completedAt = NULL, completedByStaffName = NULL, completedByStaffId = NULL, managerSignOff = 0, managerSignOffBy = NULL, managerSignOffAt = NULL")
    suspend fun resetAllCleaningTasksCompletionAndSignOff()

    // Shift Requests
    @Query("SELECT * FROM shift_requests ORDER BY createdAt DESC")
    fun getAllShiftRequests(): Flow<List<ShiftRequest>>

    @Query("SELECT * FROM shift_requests WHERE staffId = :staffId ORDER BY createdAt DESC")
    fun getShiftRequestsByStaff(staffId: String): Flow<List<ShiftRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShiftRequest(request: ShiftRequest)

    @Update
    suspend fun updateShiftRequest(request: ShiftRequest)

    @Query("DELETE FROM shift_requests WHERE targetDate = 'Nov 24 - Nov 26, 2026' AND shiftDetails = 'Full 3-Day PTO Request'")
    suspend fun clearSeededShiftRequests()

    // Open Shifts
    @Query("SELECT * FROM open_shifts ORDER BY isClaimed ASC, date ASC")
    fun getAllOpenShifts(): Flow<List<OpenShift>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpenShift(shift: OpenShift)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOpenShifts(shifts: List<OpenShift>)

    @Update
    suspend fun updateOpenShift(shift: OpenShift)

    @Query("DELETE FROM open_shifts WHERE (roleTitle = 'Dietary Aide - Evening Tray Line' AND hours = '3:30 PM - 7:30 PM') OR (roleTitle = 'Lead Cook - Weekend Breakfast & Lunch' AND hours = '6:00 AM - 2:30 PM') OR (roleTitle = 'Dishwasher & Sanitation Aide' AND hours = '12:00 PM - 8:30 PM')")
    suspend fun clearSeededOpenShifts()

    // Chat & Urgent Alerts
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE channel = :channel ORDER BY timestamp ASC")
    fun getMessagesByChannel(channel: String): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE isUrgentAlert = 1 ORDER BY timestamp DESC LIMIT 5")
    fun getUrgentAlerts(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages WHERE isUrgentAlert = 1")
    suspend fun clearUrgentAlerts()

    @Query("DELETE FROM chat_messages WHERE channel = 'Shift Coverage' AND senderId = 'aide_elena' AND messageText = 'Looking for someone who can cover the evening tray line on Thursday if possible! Will trade for Saturday morning.'")
    suspend fun clearSeededShiftCoverageMessages()

    // Iowa Regulations & Manuals
    @Query("SELECT * FROM regulation_documents ORDER BY category ASC, id ASC")
    fun getAllRegulations(): Flow<List<IowaRegulationDoc>>

    @Query("SELECT * FROM regulation_documents WHERE category = :category ORDER BY id ASC")
    fun getRegulationsByCategory(category: RegulationCategory): Flow<List<IowaRegulationDoc>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegulations(docs: List<IowaRegulationDoc>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegulation(doc: IowaRegulationDoc)

    @Update
    suspend fun updateRegulation(doc: IowaRegulationDoc)

    @Query("SELECT COUNT(*) FROM regulation_documents")
    suspend fun getRegulationsCount(): Int
}
