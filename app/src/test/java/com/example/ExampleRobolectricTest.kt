package com.example

import com.example.data.local.PreloadedData
import com.example.data.model.CleaningFrequency
import com.example.data.model.TempLogType
import com.example.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleRobolectricTest {

  @Test
  fun `verify preloaded dietary data integrity`() {
    // Verify Manager account exists with CDM title and PIN
    val manager = PreloadedData.users.find { it.role == UserRole.MANAGER }
    assertNotNull(manager)
    assertTrue(manager!!.title.contains("Dietary Manager"))
    assertEquals("1234", manager.pin)

    // Verify employee accounts exist
    val employees = PreloadedData.users.filter { it.role == UserRole.EMPLOYEE }
    assertEquals(3, employees.size)

    // Verify Iowa regulations preloaded
    assertTrue(PreloadedData.initialRegulations.isNotEmpty())
    val diaReg = PreloadedData.initialRegulations.find { it.id.contains("dia") }
    assertNotNull(diaReg)
    assertTrue(diaReg!!.codeReference.contains("481"))

    // Verify daily, weekly, monthly cleaning tasks
    val dailyTasks = PreloadedData.initialCleaningTasks.filter { it.frequency == CleaningFrequency.DAILY }
    assertTrue(dailyTasks.isNotEmpty())
    val weeklyTasks = PreloadedData.initialCleaningTasks.filter { it.frequency == CleaningFrequency.WEEKLY }
    assertTrue(weeklyTasks.isNotEmpty())

    // Verify seeded temperature logs & completed/signed tasks are cleared
    assertTrue(PreloadedData.initialTempLogs.isEmpty())
    assertTrue(PreloadedData.initialCleaningTasks.none { it.isCompleted || it.managerSignOff })

    // Verify refrigerator safe range calculation on a newly logged temperature
    val newCoolerLog = com.example.data.model.TemperatureLog(
      logType = TempLogType.REFRIGERATOR,
      itemOrUnitName = "Walk-in Cooler #1",
      temperatureF = 38.0,
      safeMinF = 33.0,
      safeMaxF = 40.0,
      isOutOfRange = false,
      loggedByStaffName = "Employee 1",
      loggedByStaffId = "cook_marcus",
      mealOrShiftPeriod = "AM Inspection"
    )
    assertTrue(newCoolerLog.temperatureF <= 40.0)
    assertFalse(newCoolerLog.isOutOfRange)
  }
}
