package com.example.data.local

import com.example.data.model.ChatMessage
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.OpenShift
import com.example.data.model.RegulationCategory
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.TempLog
import com.example.data.model.TempLogType
import com.example.data.model.UserAccount
import com.example.data.model.UserRole

object PreloadedData {

    val users = listOf(
        UserAccount(
            id = "mgr_sarah",
            name = "Dietary Manager",
            role = UserRole.MANAGER,
            title = "Dietary Manager",
            pin = "1234",
            password = "manager",
            avatarId = "avatar_manager",
            facilityName = "[enter facility name here]",
            phone = "",
            email = "manager@facilityhealth.org",
            hireDate = "2021-02-15",
            certifications = "",
            credentials = "",
            education = "",
            shiftPreference = "Administrative Day (7:00 AM - 3:30 PM)"
        ),
        UserAccount(
            id = "admin_account",
            name = "Admin",
            role = UserRole.MANAGER,
            title = "System Administrator",
            pin = "9090",
            password = "admin",
            avatarId = "avatar_manager",
            facilityName = "[enter facility name here]",
            phone = "",
            email = "admin@facilityhealth.org",
            hireDate = "2021-01-01",
            certifications = "",
            credentials = "",
            education = "",
            shiftPreference = "Full Administrative Access"
        ),
        UserAccount(
            id = "cook_marcus",
            name = "Employee 1",
            role = UserRole.EMPLOYEE,
            title = "Lead Production Cook",
            pin = "2233",
            password = "cook",
            avatarId = "avatar_cook",
            facilityName = "[enter facility name here]",
            phone = "",
            email = "employee1@facilityhealth.org",
            hireDate = "2022-08-10",
            certifications = "ServSafe Food Handler, Pureed & Texture-Modified Foods Specialist",
            shiftPreference = "Morning Prep & Cooking (5:30 AM - 2:00 PM)"
        ),
        UserAccount(
            id = "aide_elena",
            name = "Employee 2",
            role = UserRole.EMPLOYEE,
            title = "Dietary Aide & Tray Line Lead",
            pin = "3344",
            password = "aide",
            avatarId = "avatar_aide",
            facilityName = "[enter facility name here]",
            phone = "",
            email = "employee2@facilityhealth.org",
            hireDate = "2023-05-19",
            certifications = "IDDSI Dysphagia Diet Level Certified, ServSafe Food Handler",
            shiftPreference = "Tray Line & Service (11:00 AM - 7:30 PM)"
        ),
        UserAccount(
            id = "aide_tyler",
            name = "Employee 3",
            role = UserRole.EMPLOYEE,
            title = "Sanitation & Dish Machine Aide",
            pin = "4455",
            password = "dish",
            avatarId = "avatar_sanitation",
            facilityName = "[enter facility name here]",
            phone = "",
            email = "employee3@facilityhealth.org",
            hireDate = "2024-01-08",
            certifications = "Chemical Safety & Bloodborne Pathogen Certified",
            shiftPreference = "Closing Dish Room & Sanitation (12:00 PM - 8:30 PM)"
        )
    )

    val initialTempLogs: List<TempLog> = emptyList()

    val initialSanitationLogs = listOf(
        SanitationLog(
            sanitizerType = "Quaternary Ammonium (Quat)",
            stationLocation = "3-Compartment Sink (Sanitizer Basin 3)",
            ppmLevel = 300,
            targetMinPpm = 200,
            targetMaxPpm = 400,
            waterTempF = 78.0,
            isCompliant = true,
            loggedByStaffName = "Employee 3",
            loggedByStaffId = "aide_tyler",
            shiftPeriod = "Morning Setup"
        ),
        SanitationLog(
            sanitizerType = "Quaternary Ammonium (Quat)",
            stationLocation = "Cook Line Red Sanitizer Bucket",
            ppmLevel = 250,
            targetMinPpm = 200,
            targetMaxPpm = 400,
            waterTempF = 76.5,
            isCompliant = true,
            loggedByStaffName = "Employee 1",
            loggedByStaffId = "cook_marcus",
            shiftPeriod = "Lunch Prep"
        ),
        SanitationLog(
            sanitizerType = "Chlorine (Bleach)",
            stationLocation = "Dish Room Warewash Sanitizer Spray",
            ppmLevel = 75,
            targetMinPpm = 50,
            targetMaxPpm = 100,
            waterTempF = 82.0,
            isCompliant = true,
            loggedByStaffName = "Employee 3",
            loggedByStaffId = "aide_tyler",
            shiftPeriod = "Morning Setup"
        )
    )

    val initialDishMachineLogs: List<DishMachineLog> = emptyList()

    val initialCleaningTasks = listOf(
        // Daily Kitchen & Cleaning Tasks
        CleaningTask(
            taskName = "Sanitize Food Prep Tables & Cutting Boards",
            area = "Prep Area",
            frequency = CleaningFrequency.DAILY,
            procedureSummary = "Wash surfaces with detergent, rinse with clean water, apply approved sanitizer, and allow to air dry.",
            chemicalUsed = "Approved Kitchen Sanitizer",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Clean & Sanitize 3-Compartment Sink",
            area = "Dish Room",
            frequency = CleaningFrequency.DAILY,
            procedureSummary = "Drain and scrub all three wash, rinse, and sanitize basins, clean faucets and drains, and test sanitizer strength.",
            chemicalUsed = "Dish Detergent & Sanitizer",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Clean Steam Table, Wells & Sneeze Guards",
            area = "Serving Line",
            frequency = CleaningFrequency.DAILY,
            procedureSummary = "Drain water wells after service, wipe stainless steel surfaces and wells clean, and polish glass sneeze guards.",
            chemicalUsed = "Multi-Purpose Cleaner & Glass Cleaner",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Wipe Down Stoves, Ovens & Flat-Top Grills",
            area = "Cook Line",
            frequency = CleaningFrequency.DAILY,
            procedureSummary = "Remove grease buildup from cooking grates, drip pans, oven doors, and surrounding stainless steel panels.",
            chemicalUsed = "Kitchen Surface Degreaser",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Sweep & Mop Kitchen & Dish Room Floors",
            area = "Main Kitchen & Dish Room",
            frequency = CleaningFrequency.DAILY,
            procedureSummary = "Sweep all food debris, scrub grease-prone walkways, squeegee toward floor drains, and mop with floor cleaner.",
            chemicalUsed = "Kitchen Floor Cleaner & Degreaser",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Empty, Wash & Reline Trash Cans",
            area = "All Kitchen Zones",
            frequency = CleaningFrequency.DAILY,
            procedureSummary = "Empty trash receptacles before end of shift, wipe down lids and interiors with sanitizer, and install fresh liners.",
            chemicalUsed = "Approved Sanitizer Spray",
            isCompleted = false
        ),

        // Weekly Kitchen & Cleaning Tasks
        CleaningTask(
            taskName = "Clean & Delime Dish Machine & Spray Arms",
            area = "Dish Room",
            frequency = CleaningFrequency.WEEKLY,
            procedureSummary = "Remove wash and rinse arms, clear spray nozzles, run a commercial descaler cycle, and rinse thoroughly.",
            chemicalUsed = "Commercial Descaler",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Wash Range Hood Grease Filters",
            area = "Cook Line",
            frequency = CleaningFrequency.WEEKLY,
            procedureSummary = "Remove hood baffle filters, soak in degreaser solution, run through the dish machine, dry, and reinstall.",
            chemicalUsed = "Heavy Duty Kitchen Degreaser",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Clean Walk-In & Reach-In Cooler Shelves & Gaskets",
            area = "Cold Storage",
            frequency = CleaningFrequency.WEEKLY,
            procedureSummary = "Wipe down cooler shelving, clean door handles and rubber gaskets, and check food dates for FIFO rotation.",
            chemicalUsed = "Food-Safe Sanitizer",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Sanitize Food Transport Carts & Tray Racks",
            area = "Serving & Delivery Area",
            frequency = CleaningFrequency.WEEKLY,
            procedureSummary = "Wash cart interiors, shelves, doors, and latches, and remove debris from cart wheels and casters.",
            chemicalUsed = "Approved Kitchen Disinfectant",
            isCompleted = false
        ),

        // Monthly Kitchen & Cleaning Tasks
        CleaningTask(
            taskName = "Clean & Sanitize Ice Machine Bin",
            area = "Beverage Station",
            frequency = CleaningFrequency.MONTHLY,
            procedureSummary = "Empty ice bin, run cleaner and sanitizer cycle per manufacturer directions, rinse, and discard first ice batch.",
            chemicalUsed = "Ice Machine Cleaner & Sanitizer",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Deep Clean Convection Ovens & Steamers",
            area = "Cook Line",
            frequency = CleaningFrequency.MONTHLY,
            procedureSummary = "Clean oven racks, interior walls, door seals, and steamer chambers using approved oven cleaning solution.",
            chemicalUsed = "Oven & Grill Cleaner",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "High Dusting, Vents & Dry Storage Shelving",
            area = "Dry Storage",
            frequency = CleaningFrequency.MONTHLY,
            procedureSummary = "Dust air vents, light fixtures, and upper shelving, and sweep beneath lower storage racks.",
            chemicalUsed = "Microfiber Cloth & Vacuum",
            isCompleted = false
        ),

        // As-Needed Tasks
        CleaningTask(
            taskName = "Allergen Prep Surface Wash & Utensil Reset",
            area = "Prep Area",
            frequency = CleaningFrequency.AS_NEEDED,
            procedureSummary = "Wash, rinse, and sanitize prep boards, knives, and counters before and after allergen-sensitive meal prep.",
            chemicalUsed = "Approved Kitchen Sanitizer",
            isCompleted = false
        ),
        CleaningTask(
            taskName = "Spill Cleanup & Floor Sanitization",
            area = "All Kitchen Zones",
            frequency = CleaningFrequency.AS_NEEDED,
            procedureSummary = "Block off wet area, absorb and discard spill safely, clean floor with disinfectant, and dry before reopening walkway.",
            chemicalUsed = "Approved Disinfectant & Floor Cleaner",
            isCompleted = false
        )
    )

    val initialOpenShifts: List<OpenShift> = emptyList()

    val initialShiftRequests: List<ShiftRequest> = emptyList()

    val initialChatMessages = listOf(
        ChatMessage(
            channel = "General Kitchen",
            senderId = "mgr_sarah",
            senderName = "Dietary Manager",
            senderRole = "Dietary Manager",
            messageText = "Good morning team! Menu review today: Lunch entree is Herb Roasted Turkey with IDDSI Level 4 Pureed Turkey for residents in Wing 200. Check diet tickets carefully.",
            isUrgentAlert = false,
            timestamp = System.currentTimeMillis() - 10800000
        ),
        ChatMessage(
            channel = "General Kitchen",
            senderId = "cook_marcus",
            senderName = "Employee 1",
            senderRole = "Lead Cook",
            messageText = "Morning Manager. Turkey is in the convection oven now, probed at 172°F. Texture-modified trays are ready for dietary aide inspection.",
            isUrgentAlert = false,
            timestamp = System.currentTimeMillis() - 7200000
        ),
        ChatMessage(
            channel = "General Kitchen",
            senderId = "aide_tyler",
            senderName = "Employee 3",
            senderRole = "Sanitation Aide",
            messageText = "Dish machine delime was completed this morning. Final rinse gauge reached 184°F and thermo-label turned completely black. 3-compartment sink Quat test is 300 PPM.",
            isUrgentAlert = false,
            timestamp = System.currentTimeMillis() - 3600000
        ),
        ChatMessage(
            channel = "Shift Coverage",
            senderId = "aide_elena",
            senderName = "Employee 2",
            senderRole = "Dietary Aide",
            messageText = "Looking for someone who can cover the evening tray line on Thursday if possible! Will trade for Saturday morning.",
            isUrgentAlert = false,
            timestamp = System.currentTimeMillis() - 1800000
        )
    )

    val initialRegulations = listOf(
        IowaRegulationDoc(
            id = "dia_481_58_24_staffing",
            category = RegulationCategory.IOWA_DIA_FOOD_SAFETY,
            title = "Dietary Services Supervision & Staffing (Iowa Code)",
            codeReference = "Iowa Admin. Code r. 481-58.24(1)",
            summary = "Mandates qualified dietary supervision by a Certified Dietary Manager (CDM) or Registered Dietitian in Iowa healthcare and nursing facilities.",
            detailedText = """
                In accordance with Iowa Department of Inspections and Appeals (DIA) Health Facilities Division:
                
                1. Qualified Supervision: The dietary department in any long-term care or nursing facility must be under the full-time supervision of a Certified Dietary Manager (CDM, CFPP) or a qualified Food Service Director consulting with a licensed Registered Dietitian.
                
                2. Employee Health & Hygiene:
                   - All dietary employees must maintain clean hygiene, wear clean outer garments, hair restraints (hair nets/caps covering all hair, beard restraints for facial hair > 1/4 inch).
                   - Hands must be washed thoroughly for at least 20 seconds before starting work, after touching raw poultry/meat, after handling soiled dishes, coughing, sneezing, eating, or using the restroom.
                   - Bare-hand contact with ready-to-eat (RTE) foods is strictly prohibited. Utensils, deli tissue, spatulas, or single-use disposable food gloves must be used.
                
                3. Meal Intervals:
                   - At least three meals or their equivalent must be served daily at regular times.
                   - Not more than 14 hours may elapse between the substantial evening meal and breakfast the following day, unless a nourishing bedtime snack is offered, which extends the window to no more than 16 hours.
            """.trimIndent(),
            auditChecklist = "Qualified CDM on duty or documented RD consultant hours|All staff wearing effective hair nets and beard restraints|Zero bare-hand contact with ready-to-eat foods|Evening to breakfast meal interval <= 14 hours (or <= 16 hours with documented bedtime snack)|Valid food handler certifications on file",
            mandatoryPrecautions = "Immediate exclusion of any food worker exhibiting jaundice, fever with sore throat, vomiting, or diarrhea."
        ),
        IowaRegulationDoc(
            id = "dia_481_food_temperatures",
            category = RegulationCategory.IOWA_DIA_FOOD_SAFETY,
            title = "Temperature Standards & Critical Control Points (CCP)",
            codeReference = "Iowa Food Code / FDA Model Code / CMS F-812",
            summary = "Critical safety standards for cold storage, cooking, hot holding, cooling, and meal tray transport to healthcare residents.",
            detailedText = """
                Strict temperature controls to prevent foodborne illness among vulnerable resident populations:
                
                1. Cold Storage:
                   - Refrigerator / Walk-in Cooler units must maintain ambient air temperature of 40°F (4.4°C) or below. Internal food temp <= 41°F.
                   - Freezers must keep foods solidly frozen (0°F / -18°C or below).
                   - Milk coolers must keep milk cartons at or below 41°F.
                
                2. Minimum Internal Cooking Temperatures (Hold for 15 seconds):
                   - Poultry, stuffing containing meat, stuffed meats: 165°F (74°C).
                   - Ground beef, ground pork, mechanical tenderized meats: 155°F (68°C).
                   - Whole cuts of beef, pork, veal, lamb, and seafood: 145°F (63°C).
                   - Plant foods for hot holding: 135°F (57°C).
                   - Reheating leftover foods for hot holding: 165°F within 2 hours.
                
                3. Hot Holding & Tray Line Service:
                   - Hot foods on steam table or delivery carts must be held at 135°F (57°C) or higher.
                   - Cold foods on tray line must be held at 41°F (5°C) or colder.
                   - Food must reach resident bedside at palatable temperatures (hot foods >= 120°F, cold foods <= 50°F).
                
                4. Two-Stage Cooling Protocol:
                   - Cooked TCS foods must be cooled from 135°F to 70°F within 2 hours.
                   - Cooled from 70°F down to 41°F or below within an additional 4 hours (total 6 hours).
            """.trimIndent(),
            auditChecklist = "Walk-in coolers at <= 40°F verified with calibrated thermometer|Poultry cooked to internal >= 165°F|Hot holding steam table maintained >= 135°F|Cold holding units <= 41°F|Two-stage cooling log maintained with timestamps|Thermometers calibrated daily in ice water (32°F)",
            mandatoryPrecautions = "Any food held between 41°F and 135°F (Temperature Danger Zone) for more than 4 hours must be immediately discarded."
        ),
        IowaRegulationDoc(
            id = "dia_481_sanitation_warewashing",
            category = RegulationCategory.IOWA_DIA_FOOD_SAFETY,
            title = "Sanitation & Commercial Warewasher Regulations",
            codeReference = "IAC 481-58.24(3) & FDA Food Code §4-501",
            summary = "Sanitizer concentrations, 3-compartment sink procedures, and commercial dish machine operational requirements.",
            detailedText = """
                Proper sanitizing reduces pathogenic organisms to safe levels:
                
                1. 3-Compartment Manual Sink:
                   - Bay 1 (Wash): Clean hot water with detergent at minimum 110°F (43°C).
                   - Bay 2 (Rinse): Clean warm water to remove detergent residue.
                   - Bay 3 (Sanitize):
                     * Quaternary Ammonium (Quat): 200 PPM to 400 PPM (per label) in water >= 75°F. Immersion time minimum 30 seconds.
                     * Chlorine (Bleach): 50 PPM to 100 PPM in water 75°F - 100°F. Immersion time minimum 10 seconds.
                   - Air dry all dishes on clean sloped racks. Towel drying is strictly prohibited.
                
                2. Mechanical Dish Machines:
                   - High-Temperature Machines:
                     * Wash tank: Minimum 150°F (stationary rack) or 160°F (conveyor).
                     * Final Sanitizing Rinse: Minimum 180°F at the manifold (maximum 194°F). Surface temperature must reach 160°F verified with irreversibly registering thermo-label or maximum registering thermometer.
                     * Rinse pressure: 15 to 25 PSI.
                   - Chemical Low-Temperature Machines:
                     * Wash tank: Minimum 120°F.
                     * Rinse water: Minimum 120°F with Chlorine sanitizer concentration 50 to 100 PPM.
            """.trimIndent(),
            auditChecklist = "Test strips available and in date for Quat and Chlorine|3-compartment sink bay 3 at 200-400 PPM (Quat) or 50-100 PPM (Chlorine)|High-temp dish machine wash >= 150°F, final rinse >= 180°F|Thermo-label turning black indicating 160°F dish surface contact|Dishes air dried completely with zero towel wiping",
            mandatoryPrecautions = "Never mix quaternary ammonium compounds with chlorine bleach. Toxic gas and neutralization will occur."
        ),
        IowaRegulationDoc(
            id = "inf_control_outbreak_protocols",
            category = RegulationCategory.INFECTION_CONTROL,
            title = "Infection Control in Healthcare Kitchens (Norovirus & Outbreaks)",
            codeReference = "CDC Guidelines & Iowa Dept of Public Health / DIA 481-58.23",
            summary = "Protocols for managing Norovirus, gastroenteritis, respiratory outbreaks, and quarantine tray service in short and long-term care.",
            detailedText = """
                Healthcare dietary departments are the primary line of defense against foodborne outbreaks among medically frail residents:
                
                1. Norovirus Prevention Protocol:
                   - Norovirus is extremely contagious with a low infectious dose. Routine quaternary ammonium sanitizers are INEFFECTIVE against Norovirus.
                   - During suspected or confirmed gastrointestinal illness in the facility, all kitchen contact surfaces, door handles, and cart handles must be disinfected with an EPA-registered hospital disinfectant or freshly prepared 1000-5000 PPM chlorine bleach solution (1/3 cup to 1 cup regular bleach per gallon water) with a 5-minute contact dwell time.
                   - Fruit and vegetables must be washed thoroughly in running potable water.
                
                2. Staff Illness Exclusion:
                   - Any dietary worker who reports vomiting or diarrhea must be EXCLUDED from the kitchen immediately.
                   - The worker cannot return to food handling until at least 48 hours after all symptoms have completely resolved.
                   - Report suspected clusters of 2+ ill kitchen employees immediately to the Infection Preventionist and DIA.
                
                3. Resident Isolation Meal Service:
                   - Residents on Contact or Droplet Precautions (e.g. C. diff, Norovirus, Influenza, COVID-19) must receive meals on disposable single-use trays with disposable plastic flatware.
                   - Dietary staff must NOT enter active isolation rooms unless trained in PPE. Trays are handed off to nursing personnel at the doorway.
                   - Returned isolation items must be bagged in the resident room and discarded directly into biohazard/soiled utility bins—never brought back into the clean dish room.
            """.trimIndent(),
            auditChecklist = "Bleach disinfectant ready for GI outbreaks with 5-minute dwell time|48-hour symptom-free exclusion policy strictly enforced for GI illness|Disposable paper tray service for active isolation rooms|Dish carts cleaned and disinfected before and after each tray run|Proper PPE worn during chemical preparation and warewashing",
            mandatoryPrecautions = "Hand sanitizer is NOT an acceptable substitute for soap and water handwashing when handling food or after managing gastrointestinal cases."
        ),
        IowaRegulationDoc(
            id = "att_dietary_policy",
            category = RegulationCategory.ATTENDANCE_POLICY,
            title = "Dietary Department Attendance, Tardy & Call-In Policy",
            codeReference = "Facility HR Dietary Supplement Section 4.2",
            summary = "Attendance standards, emergency call-in notification windows, shift trades, and weekend/holiday commitments.",
            detailedText = """
                Reliable attendance is vital because resident nutrition and hydration depend on strict meal schedules:
                
                1. Call-In Notice Requirements:
                   - For Morning Shifts (5:30 AM - 7:00 AM start times): Employees must call the Dietary Manager or Cook-in-Charge at least 2 hours prior to scheduled shift start (no later than 3:30 AM / 4:00 AM).
                   - For Afternoon / Evening Shifts: At least 4 hours advance notice is mandatory.
                   - Text messages or messages left with non-supervisory staff are UNACCEPTABLE for official call-ins. Staff must speak directly with the Dietary Manager or on-duty supervisor.
                
                2. Unexcused Absences & No-Call / No-Show:
                   - Failure to notify the department within the required window will result in a formal written counseling.
                   - A 'No-Call / No-Show' (failure to report and failure to call within 2 hours of shift start) is classified as job abandonment and grounds for immediate termination.
                
                3. Shift Trades & Open Shift Pickups:
                   - Employees may trade shifts with qualified peers with identical skill credentials (e.g. Cook for Cook).
                   - All shift swaps must be submitted through the DietaryCare Pro app and approved by the Dietary Manager at least 24 hours in advance.
                   - The employee who agrees to pick up an open shift assumes full responsibility for reporting.
                
                4. Medical Release:
                   - Absences of 3 consecutive work days or any absence due to a communicable condition (vomiting, fever, rash, persistent productive cough) require a physician's written medical clearance to return to food handling.
            """.trimIndent(),
            auditChecklist = "2-hour minimum call-in notice for morning shifts documented|Manager approval obtained for all shift swaps prior to execution|Physician clearance verified before return from communicable illness|Overtime pre-authorized by Dietary Manager",
            mandatoryPrecautions = "Never report to work with active fever (> 100.4°F), vomiting, or diarrhea. Resident safety supersedes staffing shortages."
        ),
        IowaRegulationDoc(
            id = "sop_therapeutic_textures",
            category = RegulationCategory.DIETARY_PROCEDURES_MANUAL,
            title = "IDDSI Texture-Modified Diets & Dysphagia Preparation",
            codeReference = "SOP-DIET-08 / IDDSI International Standards",
            summary = "Standard operating procedures for preparing, testing, and verifying pureed, minced & moist, and thickened liquid diets for residents.",
            detailedText = """
                Residents with dysphagia (swallowing difficulties) face severe choking and aspiration risks if food textures are inconsistent:
                
                1. IDDSI Framework Levels:
                   - Level 7: Regular / Easy to Chew.
                   - Level 6: Soft & Bite-Sized (maximum 15mm bite sizes for adults).
                   - Level 5: Minced & Moist (maximum 4mm particle size, lumps easily squashed with fork).
                   - Level 4: Pureed (smooth, uniform consistency, no lumps, falls off tilted spoon in a cohesive mound).
                   - Level 3: Moderately Thick Liquids / Liquidized.
                   - Level 2: Mildly Thick (nectar-like).
                   - Level 1: Slightly Thick.
                   - Level 0: Thin (standard water/coffee/juice).
                
                2. Fork Drip & Spoon Tilt Testing:
                   - For Pureed (Level 4): Place sample on spoon. Tilt spoon gently. Food must slide off easily with little remaining on spoon. Must NOT be runny or thin like soup.
                   - For Minced & Moist (Level 5): Must pass through the tines of a standard dinner fork without dripping continuously.
                
                3. Tray Line Verification:
                   - Match resident meal ticket to dietary card: Verify Resident Name, Room Number, Diet Order (e.g. 'Pureed Diet with Honey-Thick Liquids'), and Food Allergies.
                   - Never substitute an unauthorized food texture without Dietary Manager or Speech-Language Pathologist approval.
            """.trimIndent(),
            auditChecklist = "Spoon tilt test performed on every batch of pureed meats and vegetables|Commercial food thickener measured according to chart specifications|Resident tray ticket double-checked for diet consistency and allergies|Color-coded allergen covers used on trays",
            mandatoryPrecautions = "Never thin pureed meat with water, which dilutes nutrients. Use hot broth, gravy, or fortified milk."
        ),
        IowaRegulationDoc(
            id = "sop_thermometer_calibration",
            category = RegulationCategory.DIETARY_PROCEDURES_MANUAL,
            title = "Bimetallic & Digital Thermometer Calibration (Ice Bath Method)",
            codeReference = "SOP-DIET-02 / ServSafe Protocol",
            summary = "Daily protocol for testing and calibrating food probes and refrigeration monitoring instruments.",
            detailedText = """
                Accurate temperature logging requires properly calibrated food probes:
                
                1. Calibration Frequency:
                   - Every food thermometer must be calibrated daily at the start of the morning shift, or immediately after being dropped or exposed to extreme temperature shock.
                
                2. Ice Bath Method (32°F / 0°C):
                   - Fill a large insulated cup completely with crushed ice.
                   - Add clean cold tap water until the water level reaches just below the ice surface (50% water, 50% ice slurry). Stir thoroughly.
                   - Submerge thermometer stem or probe at least 2 inches into the slush without touching the bottom or sides of the cup.
                   - Wait 30 seconds until the reading stabilizes.
                   - If reading is 32°F (± 2°F) or 0°C, the instrument is in calibration.
                   - If out of calibration:
                     * Bimetallic dial: Hold hex calibration nut with a wrench and rotate thermometer dial until pointer reads 32°F.
                     * Digital: Press reset/calibrate button according to manufacturer instructions.
                
                3. Cleaning & Sanitizing Probes:
                   - Thermometer stem must be sanitized with an alcohol wipe or dipped in approved sanitizer solution before and after inserting into each separate food item.
            """.trimIndent(),
            auditChecklist = "Daily ice bath calibration documented on log sheet|Thermometer stem sanitized between testing chicken and beef|Probe inserted into thickest geometric center of food",
            mandatoryPrecautions = "Never measure temperature against bones or hot pan surfaces. Only probe the thickest part of the food."
        )
    )

    val sampleWorkSchedules = mapOf(
        "cook_marcus" to listOf(
            com.example.data.model.WorkScheduleItem("Monday", "Nov 10", "5:30 AM - 2:00 PM", "Cook Line & Therapeutic Diets"),
            com.example.data.model.WorkScheduleItem("Tuesday", "Nov 11", "5:30 AM - 2:00 PM", "Cook Line & Batch Baking"),
            com.example.data.model.WorkScheduleItem("Wednesday", "Nov 12", "OFF", "Scheduled Rest Day", isOff = true),
            com.example.data.model.WorkScheduleItem("Thursday", "Nov 13", "5:30 AM - 2:00 PM", "Cook Line & Pureed Meat Prep"),
            com.example.data.model.WorkScheduleItem("Friday", "Nov 14", "5:30 AM - 2:00 PM", "Cook Line & Weekend Inventory"),
            com.example.data.model.WorkScheduleItem("Saturday", "Nov 15", "OFF", "Scheduled Rest Day", isOff = true),
            com.example.data.model.WorkScheduleItem("Sunday", "Nov 16", "5:30 AM - 2:00 PM", "Lead Sunday Cook & Steam Table")
        ),
        "aide_elena" to listOf(
            com.example.data.model.WorkScheduleItem("Monday", "Nov 10", "11:00 AM - 7:30 PM", "Tray Line Lead & Nourishment Cart"),
            com.example.data.model.WorkScheduleItem("Tuesday", "Nov 11", "11:00 AM - 7:30 PM", "Dinner Tray Line & Dining Room"),
            com.example.data.model.WorkScheduleItem("Wednesday", "Nov 12", "11:00 AM - 7:30 PM", "Tray Line & Bedtime Snack Prep"),
            com.example.data.model.WorkScheduleItem("Thursday", "Nov 13", "OFF", "Scheduled Rest Day", isOff = true),
            com.example.data.model.WorkScheduleItem("Friday", "Nov 14", "11:00 AM - 7:30 PM", "Tray Line & Special Texture Service"),
            com.example.data.model.WorkScheduleItem("Saturday", "Nov 15", "11:00 AM - 7:30 PM", "Weekend Dinner Tray Line"),
            com.example.data.model.WorkScheduleItem("Sunday", "Nov 16", "OFF", "Scheduled Rest Day", isOff = true)
        ),
        "aide_tyler" to listOf(
            com.example.data.model.WorkScheduleItem("Monday", "Nov 10", "12:00 PM - 8:30 PM", "Dish Room Warewash & Floor Sanitation"),
            com.example.data.model.WorkScheduleItem("Tuesday", "Nov 11", "OFF", "Scheduled Rest Day", isOff = true),
            com.example.data.model.WorkScheduleItem("Wednesday", "Nov 12", "12:00 PM - 8:30 PM", "Dish Machine & Pot Sink Scrub"),
            com.example.data.model.WorkScheduleItem("Thursday", "Nov 13", "12:00 PM - 8:30 PM", "Dish Room & Range Hood Filter Soak"),
            com.example.data.model.WorkScheduleItem("Friday", "Nov 14", "12:00 PM - 8:30 PM", "Warewash & Floor Drain Deep Scrub"),
            com.example.data.model.WorkScheduleItem("Saturday", "Nov 15", "12:00 PM - 8:30 PM", "Weekend Warewasher & Trash Compact"),
            com.example.data.model.WorkScheduleItem("Sunday", "Nov 16", "OFF", "Scheduled Rest Day", isOff = true)
        ),
        "mgr_sarah" to listOf(
            com.example.data.model.WorkScheduleItem("Monday", "Nov 10", "7:00 AM - 3:30 PM", "Administrative & Iowa DIA Audits"),
            com.example.data.model.WorkScheduleItem("Tuesday", "Nov 11", "7:00 AM - 3:30 PM", "Therapeutic Diet Reviews & Ordering"),
            com.example.data.model.WorkScheduleItem("Wednesday", "Nov 12", "7:00 AM - 3:30 PM", "Staff In-Services & QA Meeting"),
            com.example.data.model.WorkScheduleItem("Thursday", "Nov 13", "7:00 AM - 3:30 PM", "Nutrition Committee & Temperature Reviews"),
            com.example.data.model.WorkScheduleItem("Friday", "Nov 14", "7:00 AM - 3:30 PM", "Scheduling, Payroll & Cart Sanitation"),
            com.example.data.model.WorkScheduleItem("Saturday", "Nov 15", "ON CALL", "Manager On-Call"),
            com.example.data.model.WorkScheduleItem("Sunday", "Nov 16", "ON CALL", "Manager On-Call")
        ),
        "admin_account" to listOf(
            com.example.data.model.WorkScheduleItem("Monday", "Nov 10", "8:00 AM - 4:30 PM", "System Administration & Department Oversight"),
            com.example.data.model.WorkScheduleItem("Tuesday", "Nov 11", "8:00 AM - 4:30 PM", "Compliance Reviews & Staff Access"),
            com.example.data.model.WorkScheduleItem("Wednesday", "Nov 12", "8:00 AM - 4:30 PM", "Audit Readiness & Policy Updates"),
            com.example.data.model.WorkScheduleItem("Thursday", "Nov 13", "8:00 AM - 4:30 PM", "Department Reporting & Scheduling"),
            com.example.data.model.WorkScheduleItem("Friday", "Nov 14", "8:00 AM - 4:30 PM", "Operations Oversight & Sign-Offs"),
            com.example.data.model.WorkScheduleItem("Saturday", "Nov 15", "ON CALL", "Admin On-Call"),
            com.example.data.model.WorkScheduleItem("Sunday", "Nov 16", "ON CALL", "Admin On-Call")
        )
    )

    val sampleWebinars = listOf(
        com.example.data.model.WebinarTraining(
            id = "webinar_dia_2026",
            title = "Iowa DIA Food Safety & Health Compliance In-Service",
            accreditingBody = "Iowa Dept of Inspections and Appeals (DIA)",
            durationMinutes = 90,
            ceuCredits = 1.5,
            category = "Food Safety",
            description = "Annual mandatory in-service covering Chapter 58 food code standards, meal interval regulations (14h rule), bare-hand contact prohibitions, and surveyor mock inspection walkthrough.",
            keyTopics = listOf("Iowa Admin. Code 481-58.24", "Critical Control Points", "Bare-hand Contact Prohibitions", "Meal Interval Rules"),
            dueDate = "Dec 15, 2026",
            isCompleted = true,
            completionDate = "Oct 28, 2026",
            certificateNumber = "IA-DIA-2026-88192"
        ),
        com.example.data.model.WebinarTraining(
            id = "webinar_infection_norovirus",
            title = "Infection Control in Long-Term Care: Norovirus & Outbreak Protocols",
            accreditingBody = "Iowa Department of Public Health & CDC",
            durationMinutes = 60,
            ceuCredits = 1.0,
            category = "Infection Control",
            description = "Crucial training on outbreak response, gastrointestinal symptom surveillance, bleach sanitizing ratios for GI pathogens, and resident isolation disposable tray service.",
            keyTopics = listOf("Norovirus Chlorine Ratios (1000-5000 PPM)", "48-Hour Symptom-Free Exclusion", "Disposable Tray Workflow"),
            dueDate = "Nov 30, 2026",
            isCompleted = true,
            completionDate = "Nov 02, 2026",
            certificateNumber = "IDPH-IC-49102"
        ),
        com.example.data.model.WebinarTraining(
            id = "webinar_iddsi_dysphagia",
            title = "IDDSI Texture-Modified Diets: Spoon Tilt & Fork Drip Testing",
            accreditingBody = "Association of Nutrition & Foodservice Professionals (ANFP)",
            durationMinutes = 75,
            ceuCredits = 1.25,
            category = "Dysphagia & IDDSI",
            description = "Standardized testing procedures for Level 4 Pureed, Level 5 Minced & Moist, and Level 6 Soft & Bite-Sized diets to prevent resident choking and aspiration pneumonia.",
            keyTopics = listOf("Spoon Tilt Test Protocol", "Fork Drip Measurement", "Commercial Food Thickener Ratios", "Nutrient Fortification"),
            dueDate = "Dec 01, 2026",
            isCompleted = false
        ),
        com.example.data.model.WebinarTraining(
            id = "webinar_chemical_safety_osha",
            title = "Chemical HazCom, SDS & Commercial Warewashing Safety",
            accreditingBody = "OSHA Healthcare Compliance Training",
            durationMinutes = 45,
            ceuCredits = 0.75,
            category = "Chemical & Dish Room Safety",
            description = "Safe handling of dish machine descalers, Quat vs. Chlorine sanitizers, chemical personal protective equipment (PPE), and eye wash station protocols.",
            keyTopics = listOf("Safety Data Sheets (SDS)", "Proper PPE for Chemical Deliming", "Eye Wash Station Operation", "PPM Test Strip Chemistry"),
            dueDate = "Dec 20, 2026",
            isCompleted = false
        ),
        com.example.data.model.WebinarTraining(
            id = "webinar_allergen_cross_contact",
            title = "Big 9 Food Allergens & Therapeutic Diet Cross-Contact Prevention",
            accreditingBody = "National Restaurant Association / ServSafe",
            durationMinutes = 60,
            ceuCredits = 1.0,
            category = "Food Safety",
            description = "Identification of sesame and the Big 9 food allergens, color-coded purple prep board usage, resident tray card verification, and anaphylaxis emergency steps.",
            keyTopics = listOf("Big 9 Major Food Allergens", "Dedicated Allergen Stations", "Tray Ticket Double-Check Procedure"),
            dueDate = "Jan 10, 2027",
            isCompleted = false
        )
    )

    val initialTeamKudos: List<com.example.data.model.TeamKudo> = emptyList()
}

