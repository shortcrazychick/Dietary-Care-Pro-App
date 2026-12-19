package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dish_machine_logs")
data class DishMachineLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val machineType: String, // "High-Temperature Sanitizing Machine" or "Chemical Low-Temperature Machine"
    val washTempF: Double, // High-temp >= 150°F or 160°F; Low-temp >= 120°F
    val rinseTempF: Double, // High-temp >= 180°F; Low-temp >= 120°F
    val sanitizerPpm: Int? = null, // Used if chemical low-temp (>= 50 PPM)
    val pressurePsi: Int = 20, // 15-25 PSI typical
    val thermoLabelPassed: Boolean = true, // 160°F thermo plate test label turned black
    val isCompliant: Boolean,
    val correctiveAction: String? = null,
    val loggedByStaffName: String,
    val loggedByStaffId: String,
    val mealService: String // "Breakfast Run", "Lunch Run", "Dinner Run"
)
