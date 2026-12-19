package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.Employee
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.OpenShift
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.TemperatureLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Employee::class,
        TemperatureLog::class,
        SanitationLog::class,
        DishMachineLog::class,
        CleaningTask::class,
        ShiftRequest::class,
        OpenShift::class,
        ChatMessage::class,
        IowaRegulationDoc::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DietaryDatabase : RoomDatabase() {

    abstract fun dietaryDao(): DietaryDao

    companion object {
        @Volatile
        private var INSTANCE: DietaryDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE employees ADD COLUMN address TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE employees ADD COLUMN credentials TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE employees ADD COLUMN education TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "UPDATE employees SET facilityName = '[enter facility name here]' " +
                        "WHERE facilityName LIKE '%Prairie Meadows%' OR facilityName LIKE '%Iowa Crest%'"
                )
                db.execSQL("UPDATE employees SET certifications = '' WHERE id = 'mgr_sarah'")
            }
        }

        fun getInstance(context: Context): DietaryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DietaryDatabase::class.java,
                    "dietary_care_pro.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Populate initial preloaded data in coroutine scope
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = getInstance(context).dietaryDao()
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
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
