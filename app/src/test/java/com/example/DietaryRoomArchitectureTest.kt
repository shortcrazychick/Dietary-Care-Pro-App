package com.example

import com.example.data.local.PreloadedData
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.Employee
import com.example.data.model.EmployeeStatus
import com.example.data.model.SanitationLog
import com.example.data.model.SanitationStatus
import com.example.data.model.TemperatureLog
import com.example.data.model.TemperatureStatus
import com.example.data.model.TempLogType
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.WebinarTraining
import com.example.data.model.WorkScheduleItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test validating the Room database entity architecture,
 * preloaded safety data, cleaning schedules, temperature thresholds,
 * employee profile configurations, work schedules, webinars,
 * and admin edit capabilities.
 */
class DietaryRoomArchitectureTest {

    @Test
    fun `test user account entity and role separation`() {
        val manager = PreloadedData.users.first { it.role == UserRole.MANAGER }
        assertEquals(UserRole.MANAGER, manager.role)
        assertEquals("1234", manager.pin)
        assertTrue(manager.title.contains("Dietary Manager"))

        val employees = PreloadedData.users.filter { it.role == UserRole.EMPLOYEE }
        assertTrue("At least 3 employee roles must be configured", employees.size >= 3)

        // Test employee profile update semantics
        val updatedCook = employees.first().copy(
            name = "Marcus Vance, Lead Specialist",
            phone = "515-555-9999",
            avatarId = "avatar_cook",
            status = EmployeeStatus.ACTIVE
        )
        assertEquals("Marcus Vance, Lead Specialist", updatedCook.name)
        assertEquals("515-555-9999", updatedCook.phone)
        assertEquals("avatar_cook", updatedCook.avatarId)
        assertEquals(EmployeeStatus.ACTIVE, updatedCook.status)
    }

    @Test
    fun `test work schedule and webinar training structures in profile`() {
        val schedules = PreloadedData.sampleWorkSchedules
        assertTrue("Work schedules configured for staff", schedules.isNotEmpty())

        val marcusSchedule = schedules["cook_marcus"]
        assertNotNull("Marcus schedule exists", marcusSchedule)
        assertTrue("Marcus has scheduled days", marcusSchedule!!.isNotEmpty())

        // Test admin edit of a schedule item
        val firstDay = marcusSchedule.first()
        val editedDay = firstDay.copy(shiftTime = "6:00 AM - 2:30 PM", stationArea = "Lead Batch Cook Line")
        assertEquals("6:00 AM - 2:30 PM", editedDay.shiftTime)
        assertEquals("Lead Batch Cook Line", editedDay.stationArea)

        val webinars = PreloadedData.sampleWebinars
        assertTrue("Webinars preloaded", webinars.isNotEmpty())
        val dysphagiaWebinar = webinars.first { it.id == "webinar_iddsi_dysphagia" }
        assertTrue(dysphagiaWebinar.title.contains("IDDSI Texture-Modified Diets"))
        assertEquals("Dysphagia & IDDSI", dysphagiaWebinar.category)

        // Toggle webinar completion
        val completedWebinar = dysphagiaWebinar.copy(isCompleted = true, completionDate = "Nov 10, 2026")
        assertTrue(completedWebinar.isCompleted)
    }

    @Test
    fun `test cleaning schedule entities across all frequencies and admin edit`() {
        val tasks = PreloadedData.initialCleaningTasks

        val daily = tasks.filter { it.frequency == CleaningFrequency.DAILY }
        val weekly = tasks.filter { it.frequency == CleaningFrequency.WEEKLY }
        val monthly = tasks.filter { it.frequency == CleaningFrequency.MONTHLY }
        val asNeeded = tasks.filter { it.frequency == CleaningFrequency.AS_NEEDED }

        assertTrue("Daily tasks present", daily.isNotEmpty())
        assertTrue("Weekly tasks present", weekly.isNotEmpty())
        assertTrue("Monthly tasks present", monthly.isNotEmpty())
        assertTrue("As-needed tasks present", asNeeded.isNotEmpty())

        // Verify task completion and manager sign-off workflow
        val sampleTask = daily.first()
        val completedTask = sampleTask.copy(
            isCompleted = true,
            completedAt = System.currentTimeMillis(),
            completedByStaffName = "Tyler Briggs",
            managerSignOff = true,
            managerSignOffBy = "Sarah Jenkins"
        )
        assertTrue(completedTask.isCompleted)
        assertTrue(completedTask.managerSignOff)
        assertEquals("Sarah Jenkins", completedTask.managerSignOffBy)

        // Test admin edit of task details
        val editedTask = sampleTask.copy(
            taskName = "Customized Sanitization of 3-Compartment Sink",
            chemicalUsed = "EPA Multi-Quat Sanitizer v2",
            procedureSummary = "Drain, scrub with degreaser, rinse, sanitize with 300 PPM quat solution for 60s contact"
        )
        assertEquals("Customized Sanitization of 3-Compartment Sink", editedTask.taskName)
        assertEquals("EPA Multi-Quat Sanitizer v2", editedTask.chemicalUsed)
    }

    @Test
    fun `test temperature log entity safe range and admin editing`() {
        // Cooler safe check (<= 40 F)
        val normalCooler = TemperatureLog(
            logType = TempLogType.REFRIGERATOR,
            itemOrUnitName = "Walk-in Cooler #1",
            temperatureF = 38.0,
            safeMinF = 32.0,
            safeMaxF = 40.0,
            isOutOfRange = false,
            loggedByStaffName = "Marcus Vance",
            loggedByStaffId = "cook_marcus",
            mealOrShiftPeriod = "AM Inspection"
        )
        assertFalse(normalCooler.isOutOfRange)
        assertEquals(TemperatureStatus.COMPLIANT, normalCooler.status)

        // Cooler deviation check (> 40 F)
        val highCooler = TemperatureLog(
            logType = TempLogType.REFRIGERATOR,
            itemOrUnitName = "Tray Line Milk Cooler",
            temperatureF = 45.2,
            safeMinF = 32.0,
            safeMaxF = 40.0,
            isOutOfRange = true,
            correctiveAction = "Items relocated to Walk-in Cooler #2, thermostat serviced",
            loggedByStaffName = "Elena Rostova",
            loggedByStaffId = "aide_elena",
            mealOrShiftPeriod = "Lunch Prep"
        )
        assertTrue(highCooler.isOutOfRange)
        assertEquals(TemperatureStatus.OUT_OF_RANGE_CORRECTED, highCooler.status)
        assertNotNull(highCooler.correctiveAction)

        // Admin edit of temperature log
        val managerEditedCooler = highCooler.copy(
            temperatureF = 38.5,
            isOutOfRange = false,
            correctiveAction = "Manager audited after refrigeration mechanic serviced sensor - unit holding 38.5F"
        )
        assertEquals(38.5, managerEditedCooler.temperatureF, 0.01)
        assertFalse(managerEditedCooler.isOutOfRange)
    }

    @Test
    fun `test sanitation log ppm entity and admin edit`() {
        val normalSanitation = SanitationLog(
            sanitizerType = "Quaternary Ammonium (Quat)",
            stationLocation = "3-Compartment Sink",
            ppmLevel = 300,
            targetMinPpm = 200,
            targetMaxPpm = 400,
            isCompliant = true,
            loggedByStaffName = "Tyler Briggs",
            loggedByStaffId = "aide_tyler"
        )
        assertTrue(normalSanitation.isCompliant)
        assertEquals(SanitationStatus.PASSED, normalSanitation.status)

        val lowSanitation = SanitationLog(
            sanitizerType = "Chlorine (Bleach)",
            stationLocation = "Dish Room Prep Bucket",
            ppmLevel = 25,
            targetMinPpm = 50,
            targetMaxPpm = 100,
            isCompliant = false,
            correctiveAction = "Emptied bucket, refilled with fresh lukewarm water and 1 cap bleach, retested 75 PPM",
            loggedByStaffName = "Elena Rostova",
            loggedByStaffId = "aide_elena"
        )
        assertFalse(lowSanitation.isCompliant)
        assertEquals(SanitationStatus.CORRECTED_RETESTED, lowSanitation.status)

        // Admin edit
        val adminEdited = lowSanitation.copy(
            ppmLevel = 75,
            isCompliant = true,
            stationLocation = "Dish Room Station #1"
        )
        assertTrue(adminEdited.isCompliant)
        assertEquals("Dish Room Station #1", adminEdited.stationLocation)
    }

    @Test
    fun `test daily quotes and modern patterns starting with plaid`() {
        val quotes = com.example.data.model.DailyInspirationRepository.quotes
        assertTrue("Quotes repository has daily uplifting quotes", quotes.size >= 7)

        val day1Quote = quotes.first()
        assertEquals(com.example.data.model.ModernPattern.PLAID, day1Quote.defaultPattern)
        assertTrue(day1Quote.quoteText.contains("Nourishing the body"))
        assertTrue(day1Quote.dailyAffirmation.isNotEmpty())

        // Test modern patterns list (Plaid without "Healthcare" + multiple plaid options)
        val patterns = com.example.data.model.ModernPattern.values()
        assertEquals("PLAID must be first pattern", com.example.data.model.ModernPattern.PLAID, patterns.first())
        assertEquals("Plaid", com.example.data.model.ModernPattern.PLAID.displayName)
        assertTrue(patterns.none { it.displayName.contains("Healthcare", ignoreCase = true) })
        assertTrue(
            "Multiple plaid designs must be available in Background Changer",
            patterns.count { it.displayName.contains("Plaid", ignoreCase = true) } >= 6
        )
    }

    @Test
    fun `test cleared initial kudos, 350-char comment limit, and manager spotlight pinning`() {
        val kudos = com.example.data.local.PreloadedData.initialTeamKudos
        assertTrue("Initial kudos comments must be cleared", kudos.isEmpty())

        // Add new kudo with topic/employee name and <= 350 char comment
        val longMessage = "A".repeat(400)
        val clampedMessage = longMessage.take(350)
        assertEquals(350, clampedMessage.length)

        val newKudo = com.example.data.model.TeamKudo(
            id = 999L,
            senderId = "aide_tyler",
            senderName = "Employee 3",
            senderRole = "Dish Room Specialist",
            recipientName = "Employee 1 — Hot Line Prep",
            badgeType = com.example.data.model.KudoBadgeType.CULINARY_MASTER,
            messageText = clampedMessage,
            reactionHearts = 1,
            reactionClaps = 2,
            reactionFires = 3,
            isPinnedByManager = false
        )
        assertEquals(350, newKudo.messageText.length)
        assertEquals(1, newKudo.reactionHearts)
        assertEquals(2, newKudo.reactionClaps)
        assertEquals(3, newKudo.reactionFires)

        // Manager pins kudo
        val pinnedKudo = newKudo.copy(isPinnedByManager = true)
        assertTrue(pinnedKudo.isPinnedByManager)

        // All staff members normalize to 7-day weekly schedules for the chart
        PreloadedData.users.forEach { user ->
            val week = com.example.ui.components.normalizeWeekSchedule(PreloadedData.sampleWorkSchedules[user.id])
            assertEquals(7, week.size)
        }
    }

    @Test
    fun `test gray teal theme salmon pink translucent teal and 13pt default font`() {
        assertEquals(12f, com.example.ui.theme.BASE_BODY_FONT_PT, 0.01f)
        assertEquals(13f, com.example.ui.theme.BASE_BODY_FONT_PT * com.example.ui.components.DEFAULT_FONT_ZOOM_SCALE, 0.01f)
        assertEquals(12f, com.example.ui.theme.Typography.bodyLarge.fontSize.value, 0.01f)
        assertEquals(12f, com.example.ui.theme.Typography.bodyMedium.fontSize.value, 0.01f)

        // White-blended light gray-teal background has green/blue > red and lighter luminance
        val bg = com.example.ui.theme.DietaryFlatBlackBg
        assertTrue(
            "Gray-teal background must have green and blue higher than red and be lightened with white",
            bg.green > bg.red && bg.blue > bg.red && bg.red in 0.35f..0.75f
        )

        // Salmon pink title accent has strong red/pink channel
        val salmon = com.example.ui.theme.DietarySalmonPink
        assertTrue("Salmon pink must be warm rose/pink", salmon.red > 0.9f && salmon.green > 0.35f && salmon.blue > 0.4f)

        // Translucent teal blue must be translucent (alpha < 1f) with teal-blue channels
        val tealHighlight = com.example.ui.theme.TranslucentTealBlue
        assertTrue("Selected word highlight must be translucent", tealHighlight.alpha in 0.2f..0.7f)
        assertTrue("Selected word highlight must be teal blue", tealHighlight.blue > tealHighlight.red && tealHighlight.green > tealHighlight.red)
    }

    @Test
    fun `test facility name placeholder, blank manager certs, state catalog, and task assignment`() {
        // 1. All default users use [enter facility name here]
        assertTrue(PreloadedData.users.all { it.facilityName == "[enter facility name here]" })

        // 2. Dietary Manager starts with blank certifications for profile setup
        val manager = PreloadedData.users.first { it.role == UserRole.MANAGER }
        assertEquals("", manager.certifications)

        // 3. Employee personal settings fields & manager certification updates
        val updatedManager = manager.copy(
            address = "100 Main St, Des Moines, IA 50309",
            credentials = "CDM, CFPP",
            education = "B.S. Dietetics",
            certifications = "ServSafe Food Protection Manager",
            facilityName = "Sunrise Care Center"
        )
        assertEquals("100 Main St, Des Moines, IA 50309", updatedManager.address)
        assertEquals("CDM, CFPP", updatedManager.credentials)
        assertEquals("B.S. Dietetics", updatedManager.education)
        assertEquals("ServSafe Food Protection Manager", updatedManager.certifications)
        assertEquals("Sunrise Care Center", updatedManager.facilityName)

        // 4. All 50 US States + DC accessible
        val states = com.example.data.model.StateRegulationsRepository.allStates
        assertEquals(51, states.size)
        val california = com.example.data.model.StateRegulationsRepository.getStateByCode("CA")
        assertEquals("California", california.stateName)
        assertTrue(california.agencyAcronym.contains("CDPH"))
        val texas = com.example.data.model.StateRegulationsRepository.getStateByCode("TX")
        assertEquals("Texas", texas.stateName)

        // 5. CleaningTask staff assignment
        val task = PreloadedData.initialCleaningTasks.first()
        val assignedTask = task.copy(assignedEmployeeId = "cook_marcus")
        assertEquals("cook_marcus", assignedTask.assignedEmployeeId)
    }

    @Test
    fun `test generic tasks, no seeded cdm title, credentials after title, cleared phones and alerts`() {
        // 1. All seeded phone numbers cleared
        assertTrue(PreloadedData.users.all { it.phone.isEmpty() })

        // 2. Manager has Dietary Manager title without CDM and empty seeded credentials
        val manager = PreloadedData.users.first { it.role == UserRole.MANAGER }
        assertEquals("Dietary Manager", manager.name)
        assertEquals("Dietary Manager", manager.title)
        assertFalse(manager.title.contains("CDM"))
        assertEquals("Dietary Manager", manager.formattedTitleWithCredentials())

        // 3. Credentials viewable after manager title once added
        val managerWithCreds = manager.copy(credentials = "CDM, CFPP")
        assertEquals("Dietary Manager, CDM, CFPP", managerWithCreds.formattedTitleWithCredentials())

        // 4. Generic cleaning & kitchen tasks without proprietary chemical brands
        val tasks = PreloadedData.initialCleaningTasks
        assertTrue(tasks.none { it.chemicalUsed.contains("Oasis", ignoreCase = true) })
        assertTrue(tasks.none { it.chemicalUsed.contains("Ecolab", ignoreCase = true) })
        assertTrue(tasks.none { it.chemicalUsed.contains("Lime-A-Way", ignoreCase = true) })
        assertTrue(tasks.any { it.taskName.contains("Prep Tables", ignoreCase = true) })

        // 5. Seeded emergency alerts cleared
        assertTrue(PreloadedData.initialChatMessages.none { it.isUrgentAlert })
    }

    @Test
    fun `test cleared seeded temps, completed tasks, signed tasks, shift requests, and manager spotlights`() {
        assertTrue("Seeded temperature logs must be cleared", PreloadedData.initialTempLogs.isEmpty())
        assertTrue("Seeded shift requests & approval queue must be cleared", PreloadedData.initialShiftRequests.isEmpty())
        assertTrue("Seeded open shifts must be cleared", PreloadedData.initialOpenShifts.isEmpty())
        assertTrue("Seeded dishwasher logs must be cleared", PreloadedData.initialDishMachineLogs.isEmpty())
        assertTrue(
            "Seeded cleaning tasks must start uncompleted",
            PreloadedData.initialCleaningTasks.none { it.isCompleted }
        )
        assertTrue(
            "Seeded cleaning tasks must start unsigned by manager",
            PreloadedData.initialCleaningTasks.none { it.managerSignOff }
        )
        assertTrue(
            "Seeded manager spotlight comments must be cleared",
            PreloadedData.initialTeamKudos.none { it.isPinnedByManager } && PreloadedData.initialTeamKudos.isEmpty()
        )
    }

    @Test
    fun `test 366 unique daily quotes and fun facts rotating every day`() {
        val quotes = com.example.data.model.DailyInspirationRepository.quotes
        assertEquals("Must have 366 daily quotes for every day including leap year", 366, quotes.size)
        assertEquals(
            "All daily quote texts must be distinct",
            quotes.size,
            quotes.map { it.quoteText }.toSet().size
        )

        val funFacts = com.example.data.model.DailyFunFactRepository.funFacts
        assertEquals("Must have 366 daily fun facts for every day including leap year", 366, funFacts.size)
        assertEquals(
            "All daily fun fact texts must be distinct",
            funFacts.size,
            funFacts.map { it.factText }.toSet().size
        )

        val day1 = java.util.Calendar.getInstance().apply { set(java.util.Calendar.DAY_OF_YEAR, 1) }
        val day2 = java.util.Calendar.getInstance().apply { set(java.util.Calendar.DAY_OF_YEAR, 2) }
        assertTrue(
            "Quote must change from day 1 to day 2",
            com.example.data.model.DailyInspirationRepository.getTodayQuote(day1).id !=
                com.example.data.model.DailyInspirationRepository.getTodayQuote(day2).id
        )
        assertTrue(
            "Fun fact must change from day 1 to day 2",
            com.example.data.model.DailyFunFactRepository.getTodayFunFact(day1).id !=
                com.example.data.model.DailyFunFactRepository.getTodayFunFact(day2).id
        )
    }

    @Test
    fun `test separate manager and admin accounts with equal full access`() {
        val manager = PreloadedData.users.firstOrNull { it.id == com.example.data.model.MANAGER_ACCOUNT_ID }
        val admin = PreloadedData.users.firstOrNull { it.id == com.example.data.model.ADMIN_ACCOUNT_ID }
        assertNotNull("Dietary Manager account must exist", manager)
        assertNotNull("Separate Admin account must exist", admin)
        assertEquals(UserRole.MANAGER, manager!!.role)
        assertEquals(UserRole.MANAGER, admin!!.role)
        assertTrue("Manager and Admin IDs must differ", manager.id != admin.id)
        assertTrue("Manager and Admin passwords must differ", manager.password != admin.password)
        assertTrue("All preloaded accounts must default to PIN 1234", PreloadedData.users.all { it.pin == "1234" })
    }

    @Test
    fun `test admin role access policy controls and lockout protection`() {
        val admin = PreloadedData.users.first { it.id == com.example.data.model.ADMIN_ACCOUNT_ID }
        val manager = PreloadedData.users.first { it.id == com.example.data.model.MANAGER_ACCOUNT_ID }
        val emp1 = PreloadedData.users.first { it.id == "cook_marcus" }
        val emp2 = PreloadedData.users.first { it.id == "aide_elena" }

        val restrictedEmpPolicy = com.example.data.model.RoleAccessPolicy(
            employeeAllowed = setOf(com.example.data.model.FeatureModule.CLEANING_SCHEDULE),
            managerAllowed = com.example.data.model.RoleAccessPolicy.ALL_MODULES - com.example.data.model.FeatureModule.SHIFT_HUB,
            managerCanOpenAdminHub = false,
            userOverrides = mapOf(
                emp1.id to setOf(
                    com.example.data.model.FeatureModule.CLEANING_SCHEDULE,
                    com.example.data.model.FeatureModule.TEMPERATURE_LOGS
                )
            ),
            userAdminHubOverrides = emptyMap()
        )

        // Admin always keeps full access regardless of policy
        assertTrue(
            com.example.data.model.FeatureModule.values().all { restrictedEmpPolicy.canAccess(admin, it) }
        )
        assertTrue(restrictedEmpPolicy.canOpenAdminHub(admin))

        // Manager honors role permissions and Admin Hub toggle
        assertFalse(restrictedEmpPolicy.canAccess(manager, com.example.data.model.FeatureModule.SHIFT_HUB))
        assertTrue(restrictedEmpPolicy.canAccess(manager, com.example.data.model.FeatureModule.CLEANING_SCHEDULE))
        assertFalse(restrictedEmpPolicy.canOpenAdminHub(manager))

        // Employee 2 follows role default; Employee 1 uses custom override
        assertTrue(restrictedEmpPolicy.canAccess(emp2, com.example.data.model.FeatureModule.CLEANING_SCHEDULE))
        assertFalse(restrictedEmpPolicy.canAccess(emp2, com.example.data.model.FeatureModule.TEMPERATURE_LOGS))
        assertTrue(restrictedEmpPolicy.canAccess(emp1, com.example.data.model.FeatureModule.TEMPERATURE_LOGS))
        assertTrue(restrictedEmpPolicy.hasCustomOverride(emp1.id))
        assertFalse(restrictedEmpPolicy.hasCustomOverride(emp2.id))
    }

    @Test
    fun `test printable reports education and manuals html generation and escaping`() {
        val stateInfo = com.example.data.model.StateRegulationsRepository.getStateByCode("IA")
        val meta = com.example.util.PrintDocumentContext(
            facilityName = "Oakridge <Care> & Dietary",
            preparedByName = "Sarah Jenkins",
            preparedByRole = "Manager",
            stateInfo = stateInfo
        )

        val auditHtml = com.example.util.DietaryPrintHelper.buildComplianceAuditHtml(
            meta = meta,
            tempLogs = PreloadedData.initialTempLogs,
            sanitationLogs = PreloadedData.initialSanitationLogs,
            dishMachineLogs = PreloadedData.initialDishMachineLogs,
            cleaningTasks = PreloadedData.initialCleaningTasks,
            shiftRequests = PreloadedData.initialShiftRequests
        )
        assertTrue(auditHtml.contains("Compliance Audit Summary Report"))
        assertTrue(auditHtml.contains("Oakridge &lt;Care&gt; &amp; Dietary"))
        assertFalse("Raw HTML tag must be escaped", auditHtml.contains("Oakridge <Care>"))
        assertTrue(auditHtml.contains(stateInfo.agencyAcronym))

        val maliciousTemp = com.example.data.model.TemperatureLog(
            logType = TempLogType.REFRIGERATOR,
            itemOrUnitName = "<script>alert(1)</script>Cooler",
            temperatureF = 38.0,
            safeMinF = null,
            safeMaxF = 40.0,
            isOutOfRange = false,
            loggedByStaffName = "Employee 1",
            loggedByStaffId = "cook_marcus",
            mealOrShiftPeriod = "Breakfast"
        )
        val tempHtml = com.example.util.DietaryPrintHelper.buildTemperatureReportHtml(meta, listOf(maliciousTemp))
        assertFalse(tempHtml.contains("<script>"))
        assertTrue(tempHtml.contains("&lt;script&gt;alert(1)&lt;/script&gt;Cooler"))

        val eduHtml = com.example.util.DietaryPrintHelper.buildEducationPacketHtml(
            meta = meta,
            webinars = PreloadedData.sampleWebinars
        )
        assertTrue(eduHtml.contains("Staff Education &amp; CEU Training Packet") || eduHtml.contains("Staff Education & CEU Training Packet"))
        assertTrue(
            eduHtml.contains(
                com.example.util.DietaryPrintHelper.escapeHtml(PreloadedData.sampleWebinars.first().title)
            )
        )

        val binderHtml = com.example.util.DietaryPrintHelper.buildManualsBinderHtml(
            meta = meta,
            regulations = PreloadedData.initialRegulations
        )
        assertTrue(binderHtml.contains("Table of Contents"))
        assertTrue(binderHtml.contains(PreloadedData.initialRegulations.first().codeReference))

        val stateHtml = com.example.util.DietaryPrintHelper.buildStateQuickReferenceHtml(meta)
        assertTrue(stateHtml.contains(stateInfo.stateName))
        assertTrue(stateHtml.contains(stateInfo.ltcDietaryRuleRef))

        assertTrue("Seeded dish machine logs must stay cleared", PreloadedData.initialDishMachineLogs.isEmpty())
        assertTrue(
            "Seeded Shift Coverage chat messages must be cleared",
            PreloadedData.initialChatMessages.none { it.channel == "Shift Coverage" }
        )
    }

    @Test
    fun `test webinar catalog has watchable slides and valid quizzes for every topic`() {
        val webinars = PreloadedData.sampleWebinars
        val categories = com.example.data.local.WebinarCatalogData.categories
        assertEquals(4, categories.size)
        assertEquals(12, webinars.size)

        categories.forEach { topic ->
            val topicWebinars = webinars.filter { it.category == topic }
            assertEquals("Topic '$topic' must have 3 webinars", 3, topicWebinars.size)
            topicWebinars.forEach { web ->
                assertTrue("Webinar ${web.id} must have >= 3 watchable slides", web.slides.size >= 3)
                assertTrue("Webinar ${web.id} must have >= 3 quiz questions", web.quizQuestions.size >= 3)
                web.slides.forEach { slide ->
                    assertTrue(slide.title.isNotBlank())
                    assertTrue(slide.keyPoints.isNotEmpty())
                    assertTrue(slide.narration.isNotBlank())
                }
                web.quizQuestions.forEach { q ->
                    assertTrue(q.question.isNotBlank())
                    assertTrue(q.options.size >= 3)
                    assertTrue("Valid answer index required for ${q.id}", q.correctIndex in q.options.indices)
                    assertTrue(q.explanation.isNotBlank())
                }
            }
        }
    }
}



