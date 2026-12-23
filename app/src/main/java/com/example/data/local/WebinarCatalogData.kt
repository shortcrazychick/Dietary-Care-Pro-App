package com.example.data.local

import com.example.data.model.WebinarQuizQuestion
import com.example.data.model.WebinarSlide
import com.example.data.model.WebinarTraining

object WebinarCatalogData {

    val categories: List<String> = listOf(
        "Food Safety",
        "Infection Control",
        "Dysphagia & IDDSI",
        "Chemical & Dish Room Safety"
    )

    val allWebinars: List<WebinarTraining> = listOf(
        // ==================== FOOD SAFETY (3) ====================
        WebinarTraining(
            id = "webinar_dia_2026",
            title = "Iowa DIA Food Safety & Health Compliance In-Service",
            accreditingBody = "Iowa Dept of Inspections and Appeals (DIA)",
            durationMinutes = 90,
            ceuCredits = 1.5,
            category = "Food Safety",
            description = "Annual mandatory in-service covering Chapter 58 food code standards, meal interval regulations (14h rule), bare-hand contact prohibitions, and surveyor mock inspection walkthrough.",
            keyTopics = listOf("Iowa Admin. Code 481-58.24", "Critical Control Points", "Bare-hand Contact Prohibitions", "Meal Interval Rules"),
            dueDate = "Dec 15, 2026",
            isCompleted = false,
            slides = listOf(
                WebinarSlide(
                    title = "Meal Interval & Timing Standards",
                    durationSeconds = 10,
                    keyPoints = listOf(
                        "No more than 14 hours may pass between a substantial evening meal and breakfast.",
                        "An evening bedtime snack must be offered if the interval exceeds 14 hours (up to 16 hours with resident council approval).",
                        "All meal service times must be posted and strictly followed."
                    ),
                    narration = "Under Iowa Administrative Code 481-58.24 and federal CMS regulations, facilities must serve at least three nutritious meals daily at regular times. The interval between a substantial evening meal and breakfast cannot exceed fourteen hours unless a nourishing snack is offered.",
                    calloutTip = "Keep written meal-time schedules posted at both the kitchen tray line and nursing stations."
                ),
                WebinarSlide(
                    title = "Critical Time & Temperature Control",
                    durationSeconds = 10,
                    keyPoints = listOf(
                        "Cold potentially hazardous foods must stay at 41°F or below.",
                        "Hot holding equipment must keep food at 135°F or above throughout service.",
                        "Log all cooler, freezer, and tray-line temperatures before every meal."
                    ),
                    narration = "Time and temperature control is one of the highest-priority survey items. Cold foods must be maintained at 41 degrees Fahrenheit or lower, and hot foods must hold at 135 degrees or higher. Immediate corrective action is required any time a reading falls in the danger zone.",
                    calloutTip = "Always re-verify food temperatures 30 minutes after adjusting steam table or cooler controls."
                ),
                WebinarSlide(
                    title = "No Bare-Hand Contact & Glove Hygiene",
                    durationSeconds = 10,
                    keyPoints = listOf(
                        "Never touch ready-to-eat foods with bare hands.",
                        "Use single-use gloves, tongs, deli tissues, or spatulas.",
                        "Wash hands for 20 seconds before putting on gloves and after every task change."
                    ),
                    narration = "Because long-term care residents are a highly susceptible population, bare-hand contact with ready-to-eat food is strictly prohibited. Gloves never replace handwashing. Staff must wash hands properly before gloving and immediately change gloves when switching tasks.",
                    calloutTip = "Torn or contaminated gloves must be discarded right away, followed by full handwashing."
                ),
                WebinarSlide(
                    title = "Surveyor Inspection Readiness",
                    durationSeconds = 10,
                    keyPoints = listOf(
                        "Keep temperature logs, sanitizer PPM checks, and cleaning sign-offs complete.",
                        "Label and date every opened container with a 7-day discard date.",
                        "Ensure hair restraints and clean aprons are worn during all prep and service."
                    ),
                    narration = "Surveyors walk the kitchen unannounced looking for safe food handling, accurate logs, and date-marked items. Every opened ready-to-eat TCS item must carry a discard date no more than seven days from opening, and cleaning schedules must show completed initials.",
                    calloutTip = "Follow the First-In, First-Out (FIFO) rule and store raw meats below ready-to-eat items."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "dia_q1",
                    question = "What is the maximum standard interval allowed between a substantial evening meal and breakfast?",
                    options = listOf("10 hours", "12 hours", "14 hours", "18 hours"),
                    correctIndex = 2,
                    explanation = "No more than 14 hours may pass between the evening meal and breakfast unless an approved nourishing bedtime snack is offered."
                ),
                WebinarQuizQuestion(
                    id = "dia_q2",
                    question = "At what temperature must hot foods be held during meal service?",
                    options = listOf("120°F or above", "135°F or above", "145°F or above", "155°F or above"),
                    correctIndex = 1,
                    explanation = "Hot holding requires keeping potentially hazardous foods at 135°F or higher to inhibit bacterial growth."
                ),
                WebinarQuizQuestion(
                    id = "dia_q3",
                    question = "When is bare-hand contact allowed with ready-to-eat foods in long-term care?",
                    options = listOf(
                        "Never — gloves or utensils are required",
                        "Only after applying hand sanitizer",
                        "Only when serving bread or fruit",
                        "When moving trays quickly"
                    ),
                    correctIndex = 0,
                    explanation = "Long-term care serves a highly susceptible population, so bare-hand contact with ready-to-eat foods is strictly prohibited."
                ),
                WebinarQuizQuestion(
                    id = "dia_q4",
                    question = "How many days maximum may an opened, ready-to-eat TCS food be kept in cold storage?",
                    options = listOf("3 days", "5 days", "7 days", "10 days"),
                    correctIndex = 2,
                    explanation = "Opened ready-to-eat TCS foods must be clearly dated and discarded within 7 days (day 1 is the day opened or prepared)."
                )
            )
        ),
        WebinarTraining(
            id = "webinar_allergen_cross_contact",
            title = "Big 9 Food Allergens & Therapeutic Diet Cross-Contact Prevention",
            accreditingBody = "National Restaurant Association / ServSafe",
            durationMinutes = 60,
            ceuCredits = 1.0,
            category = "Food Safety",
            description = "Identification of sesame and the Big 9 food allergens, color-coded purple prep board usage, resident tray card verification, and anaphylaxis emergency steps.",
            keyTopics = listOf("Big 9 Major Food Allergens", "Dedicated Allergen Stations", "Tray Ticket Double-Check Procedure"),
            dueDate = "Jan 10, 2027",
            slides = listOf(
                WebinarSlide(
                    title = "Recognizing the Big 9 Allergens",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Milk, Eggs, Fish, Shellfish, Tree Nuts, Peanuts, Wheat, Soybeans, and Sesame.",
                        "Sesame is the ninth major allergen required on U.S. food labels.",
                        "Read ingredient labels every single time a vendor substitutes a product."
                    ),
                    narration = "The FDA recognizes nine major food allergens: milk, eggs, fish, crustacean shellfish, tree nuts, peanuts, wheat, soybeans, and sesame. Even trace amounts can trigger a severe reaction, so always read every label—especially after vendor product substitutions.",
                    calloutTip = "Never assume a recipe is allergen-free without checking the actual package in hand."
                ),
                WebinarSlide(
                    title = "Preventing Cross-Contact on the Prep Line",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Use dedicated purple cutting boards, knives, and utensils for allergen-free orders.",
                        "Wash, rinse, and sanitize surfaces before prepping allergen-safe trays.",
                        "Cook allergen-free foods separately—never share fryer oil or grilling zones."
                    ),
                    narration = "Cross-contact differs from cross-contamination because cooking heat does not destroy food allergen proteins. Use dedicated purple allergen-safe tools, clean and sanitize prep surfaces thoroughly, and always keep allergen-free items covered and isolated.",
                    calloutTip = "When plating multiple orders, prepare the allergen-free resident tray first."
                ),
                WebinarSlide(
                    title = "Resident Tray Ticket Double-Check",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Verify resident name, room number, diet order, texture, and allergy flags.",
                        "Have a second staff member check high-risk allergy trays before covering.",
                        "Alert nursing immediately if a resident reports hives, swelling, or trouble breathing."
                    ),
                    narration = "Before leaving the tray line, double-check the tray card against the plated items for both allergen exclusions and therapeutic diet orders. A two-person check significantly reduces errors and protects resident safety.",
                    calloutTip = "Any suspected allergic reaction is a medical emergency—notify nursing immediately."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "alg_q1",
                    question = "Which food was most recently added as the 9th major U.S. food allergen?",
                    options = listOf("Corn", "Sesame", "Mustard", "Strawberries"),
                    correctIndex = 1,
                    explanation = "Sesame became the 9th major allergen required on U.S. packaged food labels."
                ),
                WebinarQuizQuestion(
                    id = "alg_q2",
                    question = "Why doesn't cooking eliminate the risk of food allergen cross-contact?",
                    options = listOf(
                        "Allergen proteins remain active even after high-heat cooking",
                        "Allergens only exist in frozen foods",
                        "Heat multiplies allergen proteins",
                        "Only steam tables remove allergens"
                    ),
                    correctIndex = 0,
                    explanation = "Unlike bacteria, food allergen proteins cannot be destroyed by normal cooking temperatures."
                ),
                WebinarQuizQuestion(
                    id = "alg_q3",
                    question = "Which color equipment is typically designated for allergen-free prep?",
                    options = listOf("Red", "Yellow", "Purple", "Green"),
                    correctIndex = 2,
                    explanation = "Purple cutting boards and utensils help prevent accidental cross-contact with major allergens."
                )
            )
        ),
        WebinarTraining(
            id = "webinar_receiving_storage",
            title = "Safe Receiving, Thawing, Cooling & FIFO Storage",
            accreditingBody = "ANFP / ServSafe Foodservice Essentials",
            durationMinutes = 45,
            ceuCredits = 0.75,
            category = "Food Safety",
            description = "Step-by-step cold-chain verification from loading dock receiving through approved thawing methods, two-stage cooling, and proper dry/cold storage hierarchy.",
            keyTopics = listOf("Dock Receiving Checks", "Approved Thawing Methods", "Two-Stage Cooling Rule", "Refrigerator Stacking Order"),
            dueDate = "Jan 25, 2027",
            slides = listOf(
                WebinarSlide(
                    title = "Safe Delivery & Receiving Checks",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Inspect delivery truck cleanliness and check refrigerated foods at 41°F or below.",
                        "Reject frozen items showing ice crystals or soft thawed packaging.",
                        "Refuse dented seams, swollen cans, or torn moisture-damaged boxes."
                    ),
                    narration = "Food safety begins at the receiving dock. Check temperatures of cold deliveries immediately and reject any food outside safe limits, any frozen package with thawing indicators, or any compromised canned goods.",
                    calloutTip = "Log receiving temperatures and store refrigerated and frozen items within 15 minutes."
                ),
                WebinarSlide(
                    title = "Four Approved Thawing Methods",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "In a refrigerator at 41°F or lower (safest method).",
                        "Submerged under running potable water at 70°F or lower.",
                        "In a microwave or directly as part of continuous cooking."
                    ),
                    narration = "Never thaw frozen meat or prepared food at room temperature on a counter. Only four methods are approved: under refrigeration, beneath cool running water at 70 degrees or less, in a microwave followed immediately by cooking, or straight into the cooking process.",
                    calloutTip = "Always place thawing raw meats in a leak-proof pan on the bottom shelf."
                ),
                WebinarSlide(
                    title = "Two-Stage Cooling & Storage Order",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Cool from 135°F to 70°F within 2 hours, then from 70°F to 41°F within 4 more hours.",
                        "Store top-to-bottom by minimum internal cook temp: ready-to-eat on top, poultry on bottom.",
                        "Keep dry goods at least 6 inches off the floor and away from walls."
                    ),
                    narration = "Hot leftover batches must pass through the danger zone fast: down to 70 degrees within two hours, and down to 41 degrees within six hours total. In coolers, store ready-to-eat food on top shelves and raw poultry on the very bottom.",
                    calloutTip = "Divide large pots of soup into shallow steel pans or use an ice paddle to speed cooling."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "rec_q1",
                    question = "Within how many hours must hot food cool from 135°F to 70°F?",
                    options = listOf("1 hour", "2 hours", "4 hours", "6 hours"),
                    correctIndex = 1,
                    explanation = "Stage 1 of the two-stage cooling rule requires cooling from 135°F to 70°F within 2 hours."
                ),
                WebinarQuizQuestion(
                    id = "rec_q2",
                    question = "Which shelf in the walk-in cooler must hold raw chicken/poultry?",
                    options = listOf("Top shelf", "Middle shelf", "Bottom shelf below all other foods", "Door rack"),
                    correctIndex = 2,
                    explanation = "Raw poultry has the highest internal cooking temperature (165°F) and must be stored on the lowest shelf."
                ),
                WebinarQuizQuestion(
                    id = "rec_q3",
                    question = "How high off the floor must dry storage shelving keep food containers?",
                    options = listOf("At least 2 inches", "At least 4 inches", "At least 6 inches", "Directly on pallets"),
                    correctIndex = 2,
                    explanation = "Dry storage foods must be kept at least 6 inches off the floor to prevent contamination and allow cleaning."
                )
            )
        ),

        // ==================== INFECTION CONTROL (3) ====================
        WebinarTraining(
            id = "webinar_infection_norovirus",
            title = "Infection Control in Long-Term Care: Norovirus & Outbreak Protocols",
            accreditingBody = "Iowa Department of Public Health & CDC",
            durationMinutes = 60,
            ceuCredits = 1.0,
            category = "Infection Control",
            description = "Crucial training on outbreak response, gastrointestinal symptom surveillance, bleach sanitizing ratios for GI pathogens, and resident isolation disposable tray service.",
            keyTopics = listOf("Norovirus Chlorine Ratios (1000-5000 PPM)", "48-Hour Symptom-Free Exclusion", "Disposable Tray Workflow"),
            dueDate = "Nov 30, 2026",
            isCompleted = false,
            slides = listOf(
                WebinarSlide(
                    title = "Recognizing & Stopping Norovirus Spread",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Norovirus spreads rapidly via contaminated surfaces, food, and close contact.",
                        "Alcohol-based hand sanitizers alone do NOT reliably kill norovirus.",
                        "Soap and warm running water scrubbing for 20 seconds is mandatory."
                    ),
                    narration = "Norovirus is the leading cause of gastroenteritis outbreaks in long-term care. Alcohol hand rubs are not fully effective against it, so vigorous handwashing with soap and water for at least twenty seconds is the primary defense.",
                    calloutTip = "Staff with vomiting or diarrhea must be excluded from work until symptom-free for at least 48 hours."
                ),
                WebinarSlide(
                    title = "Outbreak Disinfection Strength (Chlorine)",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Standard food-contact Quat or low bleach does not kill norovirus spores.",
                        "CDC recommends 1,000 to 5,000 PPM freshly mixed chlorine solution for outbreak surfaces.",
                        "Clean visible debris first, apply solution, and maintain full wet contact time."
                    ),
                    narration = "During a confirmed or suspected GI outbreak, switch from routine sanitizer to an EPA-registered disinfectant effective against norovirus, or a freshly diluted bleach solution between 1,000 and 5,000 PPM for non-food environmental surfaces.",
                    calloutTip = "Rinse and re-sanitize any food-contact surface with standard safe PPM strength before food returns."
                ),
                WebinarSlide(
                    title = "Isolation Room & Disposable Tray Service",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Serve residents on isolation precautions with single-use disposable dishware when ordered.",
                        "Double-bag returned waste from isolation rooms per facility infection control SOP.",
                        "Avoid bringing dietary delivery carts inside resident isolation rooms."
                    ),
                    narration = "During outbreak isolation, use disposable trays and utensils whenever directed by infection prevention. Dietary staff should hand trays to nursing at the doorway rather than rolling kitchen carts into contaminated rooms.",
                    calloutTip = "Sanitize cart handles and door push-plates after every meal delivery pass."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "noro_q1",
                    question = "How long must a foodservice employee remain symptom-free after vomiting or diarrhea before returning to work?",
                    options = listOf("12 hours", "24 hours", "At least 48 hours", "7 days"),
                    correctIndex = 2,
                    explanation = "For norovirus and GI outbreak protection, staff are excluded for at least 48 hours after symptoms completely resolve."
                ),
                WebinarQuizQuestion(
                    id = "noro_q2",
                    question = "Which hand hygiene method is most effective against norovirus?",
                    options = listOf(
                        "Alcohol-based hand sanitizer only",
                        "Soap and warm running water for 20 seconds",
                        "Cold water rinse",
                        "Wiping hands on a clean apron"
                    ),
                    correctIndex = 1,
                    explanation = "Alcohol sanitizers are less effective against norovirus; thorough soap-and-water handwashing physically removes the virus."
                ),
                WebinarQuizQuestion(
                    id = "noro_q3",
                    question = "What chlorine concentration range is recommended for outbreak disinfection of non-food surfaces?",
                    options = listOf("50–100 PPM", "200–400 PPM", "1,000–5,000 PPM", "10,000+ PPM"),
                    correctIndex = 2,
                    explanation = "CDC guidance specifies 1,000 to 5,000 PPM chlorine solution for cleaning up norovirus-contaminated surfaces."
                )
            )
        ),
        WebinarTraining(
            id = "webinar_hand_hygiene_illness",
            title = "Hand Hygiene, Glove Rules & Employee Illness Reporting",
            accreditingBody = "CDC & CMS F-Tag 880 Infection Prevention",
            durationMinutes = 40,
            ceuCredits = 0.75,
            category = "Infection Control",
            description = "Master the six critical handwashing steps, fingernails and jewelry rules, when to change single-use gloves, and mandatory symptom reporting to management.",
            keyTopics = listOf("20-Second Handwash Steps", "Big 6 Foodborne Pathogens", "Glove Change Triggers", "Jewelry & Nail Policy"),
            dueDate = "Dec 30, 2026",
            slides = listOf(
                WebinarSlide(
                    title = "Mandatory Symptoms to Report Immediately",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Report vomiting, diarrhea, jaundice, sore throat with fever, or infected wounds.",
                        "Notify your manager BEFORE clocking in or handling any kitchen equipment.",
                        "Disclose diagnoses of Norovirus, Hepatitis A, Salmonella, Shigella, or E. coli."
                    ),
                    narration = "Employee health reporting protects every resident in the building. Immediately report vomiting, diarrhea, yellowing of the skin or eyes, fever with sore throat, or uncovered infected cuts before beginning kitchen duties.",
                    calloutTip = "Minor non-infected cuts on hands must be covered with an impermeable bandage AND a single-use glove."
                ),
                WebinarSlide(
                    title = "The Proper 20-Second Handwash",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Wet hands and forearms with warm running water (100°F+).",
                        "Apply soap and scrub fronts, backs, wrists, between fingers, and under nails for 20 seconds.",
                        "Dry with a single-use paper towel and use it to turn off the faucet."
                    ),
                    narration = "Use only designated handwashing sinks—never prep sinks or three-compartment sinks. Scrub vigorously for at least 20 seconds, rinse thoroughly, and dry with disposable paper towels before turning off the tap with the towel.",
                    calloutTip = "Keep handwashing sinks completely clear of cups, sponges, or equipment at all times."
                ),
                WebinarSlide(
                    title = "Fingernails, Jewelry & Glove Triggers",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Keep nails short, clean, and free of polish or artificial acrylics.",
                        "Only a plain wedding band is permitted—no bracelets, watches, or stone rings.",
                        "Change gloves after touching face, hair, phone, trash, or raw foods."
                    ),
                    narration = "Jewelry traps bacteria and can physically fall into food. Remove watches, bracelets, and stone rings before entering the kitchen, and avoid touching your face, hair, or mobile phone while wearing prep gloves.",
                    calloutTip = "Phones are high-touch germ carriers—always wash hands after handling a device."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "hh_q1",
                    question = "Which piece of jewelry is permitted while prepping food?",
                    options = listOf("Watch", "Plain wedding band", "Medical charm bracelet", "Diamond engagement ring"),
                    correctIndex = 1,
                    explanation = "Only a plain band ring without stones or grooves is allowed during food preparation."
                ),
                WebinarQuizQuestion(
                    id = "hh_q2",
                    question = "What must you do with a small cut on your finger before preparing food?",
                    options = listOf(
                        "Rinse it and keep working",
                        "Wear a cloth bandage only",
                        "Cover with a waterproof bandage AND a single-use glove",
                        "Apply lotion and use tongs"
                    ),
                    correctIndex = 2,
                    explanation = "An impermeable bandage plus a single-use glove prevents contamination and keeps the bandage from falling into food."
                ),
                WebinarQuizQuestion(
                    id = "hh_q3",
                    question = "Which sink may be used for handwashing?",
                    options = listOf(
                        "Prep sink when empty",
                        "3-compartment sink",
                        "Designated handwashing sink only",
                        "Mop sink"
                    ),
                    correctIndex = 2,
                    explanation = "Only designated handwashing sinks stocked with soap and paper towels may be used for washing hands."
                )
            )
        ),
        WebinarTraining(
            id = "webinar_respiratory_ppe",
            title = "Respiratory Etiquette, PPE & Isolation Meal Cart Protocols",
            accreditingBody = "State Infection Prevention Collaborative",
            durationMinutes = 35,
            ceuCredits = 0.5,
            category = "Infection Control",
            description = "Practical guidance on influenza/COVID-19 kitchen safeguards, proper masking and glove removal (doffing), and clean-to-dirty tray cart circulation.",
            keyTopics = listOf("PPE Donning & Doffing", "Clean-to-Dirty Cart Flow", "Soiled Dish Return Safety"),
            dueDate = "Feb 05, 2027",
            slides = listOf(
                WebinarSlide(
                    title = "Clean-to-Dirty Meal Cart Flow",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Always keep clean outgoing meal carts separated from soiled return carts.",
                        "Never stack dirty return trays on top of clean tray covers.",
                        "Wipe and disinfect cart handles and latches before returning to the kitchen."
                    ),
                    narration = "Prevent cross-contamination during hallway delivery by separating clean delivery paths from soiled return carts. Disinfect external touchpoints before pulling any cart back into the main foodservice area.",
                    calloutTip = "Label carts clearly as CLEAN DELIVERY or SOILED RETURN."
                ),
                WebinarSlide(
                    title = "Safe Glove & Mask Removal (Doffing)",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Pinch outside of first glove near wrist and peel inside-out without snapping.",
                        "Slide ungloved finger beneath the second glove wrist to turn it inside-out over the first.",
                        "Remove masks by the ear loops—never touch the front panel—and wash hands right away."
                    ),
                    narration = "Removing PPE incorrectly can transfer germs straight onto your skin or uniform. Always peel gloves inside-out gently, handle masks strictly by the ear loops or ties, and wash your hands immediately after disposal.",
                    calloutTip = "Never wear soiled kitchen gloves into breakrooms, offices, or restrooms."
                ),
                WebinarSlide(
                    title = "Respiratory Safeguards in Dining Rooms",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Cover coughs and sneezes with your elbow—step away from open food lines.",
                        "Keep sneeze guards clean and down over buffet or tray-line hot wells.",
                        "Follow facility masking policies promptly during seasonal respiratory surges."
                    ),
                    narration = "During seasonal influenza or respiratory surges, stay vigilant around open food. Step away from tray lines if coughing or sneezing, keep sneeze guards properly positioned, and follow current facility masking guidance.",
                    calloutTip = "Swap out a damp or soiled mask immediately with a fresh one."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "resp_q1",
                    question = "How should you remove a disposable face mask after working near an isolation hall?",
                    options = listOf(
                        "Pull it off by grasping the front center",
                        "Handle it only by the ear loops or ties and wash hands",
                        "Push it down under your chin to reuse later",
                        "Fold it into your apron pocket"
                    ),
                    correctIndex = 1,
                    explanation = "The front panel may be contaminated; remove by the ear loops/ties and perform hand hygiene immediately."
                ),
                WebinarQuizQuestion(
                    id = "resp_q2",
                    question = "What is the best practice for outgoing clean trays versus returned soiled trays?",
                    options = listOf(
                        "Mix them on the same rack to save trips",
                        "Keep clean and soiled carts strictly separated",
                        "Store soiled trays beside the prep sink",
                        "Place dirty dishes inside the dry storage room"
                    ),
                    correctIndex = 1,
                    explanation = "Separating clean delivery carts from soiled return carts prevents pathogen transfer."
                ),
                WebinarQuizQuestion(
                    id = "resp_q3",
                    question = "Why should gloves be peeled inside-out gently rather than snapped off?",
                    options = listOf(
                        "To avoid tearing them for reuse",
                        "To keep droplets and germs from aerosolizing onto skin or clothing",
                        "To make them easier to count",
                        "To save space in trash bins"
                    ),
                    correctIndex = 1,
                    explanation = "Gentle inside-out removal traps contaminants inside the glove and prevents splashing pathogens."
                )
            )
        ),

        // ==================== DYSPHAGIA & IDDSI (3) ====================
        WebinarTraining(
            id = "webinar_iddsi_dysphagia",
            title = "IDDSI Texture-Modified Diets: Spoon Tilt & Fork Drip Testing",
            accreditingBody = "Association of Nutrition & Foodservice Professionals (ANFP)",
            durationMinutes = 75,
            ceuCredits = 1.25,
            category = "Dysphagia & IDDSI",
            description = "Standardized testing procedures for Level 4 Pureed, Level 5 Minced & Moist, and Level 6 Soft & Bite-Sized diets to prevent resident choking and aspiration pneumonia.",
            keyTopics = listOf("Spoon Tilt Test Protocol", "Fork Drip Measurement", "Commercial Food Thickener Ratios", "Nutrient Fortification"),
            dueDate = "Dec 01, 2026",
            slides = listOf(
                WebinarSlide(
                    title = "Understanding the IDDSI Framework (Levels 0–7)",
                    durationSeconds = 10,
                    keyPoints = listOf(
                        "Drinks run from Level 0 (Thin) to Level 4 (Extremely Thick).",
                        "Foods run from Level 3 (Liquidised) to Level 7 (Regular/Easy to Chew).",
                        "IDDSI uses universal numbers, colors, and physical tests—eliminating vague terms."
                    ),
                    narration = "The International Dysphagia Diet Standardisation Initiative provides one clear language for safe textures. Numbers and color codes replace older ambiguous terms like 'honey-thick' or 'mechanical soft' so every resident receives the exact ordered consistency.",
                    calloutTip = "Check the resident diet card color and IDDSI level number before every single meal."
                ),
                WebinarSlide(
                    title = "Level 4 Pureed: Spoon Tilt & Fork Drip Test",
                    durationSeconds = 10,
                    keyPoints = listOf(
                        "Food must sit in a smooth mound on a fork with no liquid separating out.",
                        "When the spoon is tilted sideways, the puree should slide off easily in a cohesive scoop.",
                        "Avoid lumps, skins, seeds, or sticky peanut-butter-like stiffness."
                    ),
                    narration = "For Level 4 Pureed food, perform the spoon tilt test: scoop a full spoonful and tilt it gently. The food must hold its shape briefly, then slide off cleanly with very little residue—never sticking hard to the spoon or splashing off like soup.",
                    calloutTip = "Test purees right at serving temperature—cooling or reheating can change thickness."
                ),
                WebinarSlide(
                    title = "Level 5 Minced & Moist vs. Level 6 Soft & Bite-Sized",
                    durationSeconds = 10,
                    keyPoints = listOf(
                        "Level 5 pieces must be 4 mm or smaller for adults (fit between fork prongs).",
                        "Level 6 pieces must be 15 mm (1.5 cm) or smaller and tender enough to mash with fork pressure.",
                        "Never serve mixed consistencies (like chunky broth soup) unless specifically cleared."
                    ),
                    narration = "For Level 5 Minced and Moist, adult food particles must be no larger than four millimeters—about the width of standard fork prongs. For Level 6 Soft and Bite-Sized, pieces must be no larger than 1.5 centimeters and yield easily under gentle fork pressure.",
                    calloutTip = "Use a standard metal fork as your quick built-in ruler on the tray line."
                ),
                WebinarSlide(
                    title = "Nutrient Fortification & Visual Appeal",
                    durationSeconds = 10,
                    keyPoints = listOf(
                        "Adding liquid during pureeing dilutes calories and protein—fortify smartly.",
                        "Use gravies, broths, milk, or cream instead of plain water whenever diet allows.",
                        "Pipe or mold pureed entrees neatly so meals remain appetizing and dignified."
                    ),
                    narration = "Residents on texture-modified diets are at higher risk of unintentional weight loss. Fortify purees with approved broths, dairy, or nutritional enhancers rather than plain water, and plate colors separately for dignity and appetite appeal.",
                    calloutTip = "Never blend an entire meal plate into one bowl—keep protein, starch, and vegetable distinct."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "iddsi_q1",
                    question = "During the Spoon Tilt Test for Level 4 Pureed food, what is the expected result?",
                    options = listOf(
                        "It sticks rigidly even when upside down",
                        "It runs off immediately like water",
                        "It holds shape briefly then slides off easily leaving little residue",
                        "It separates into a solid clump and thin juice"
                    ),
                    correctIndex = 2,
                    explanation = "Level 4 Pureed food must be cohesive enough to hold shape yet slide cleanly off a tilted spoon without sticking."
                ),
                WebinarQuizQuestion(
                    id = "iddsi_q2",
                    question = "What is the maximum particle size for adult Level 5 (Minced & Moist) food?",
                    options = listOf("2 mm", "4 mm", "15 mm", "25 mm"),
                    correctIndex = 1,
                    explanation = "Adult Level 5 pieces must be 4 mm or smaller, matching the gap between standard fork prongs."
                ),
                WebinarQuizQuestion(
                    id = "iddsi_q3",
                    question = "What is the maximum bite size for adult Level 6 (Soft & Bite-Sized) food?",
                    options = listOf("4 mm", "8 mm", "15 mm (1.5 cm)", "30 mm"),
                    correctIndex = 2,
                    explanation = "Adult Level 6 Soft & Bite-Sized pieces must be no larger than 15 mm (1.5 cm) and easily mashed with fork pressure."
                ),
                WebinarQuizQuestion(
                    id = "iddsi_q4",
                    question = "Why should broths, milk, or gravies be used instead of plain water when blending purees?",
                    options = listOf(
                        "They make the food colder faster",
                        "They preserve calories, protein, and flavor",
                        "Water violates OSHA rules",
                        "Plain water cannot be tested with a fork"
                    ),
                    correctIndex = 1,
                    explanation = "Nutrient-dense liquids maintain flavor and help prevent calorie/protein dilution and weight loss."
                )
            )
        ),
        WebinarTraining(
            id = "webinar_iddsi_thickened_liquids",
            title = "Thickened Liquids & IDDSI Flow Test Mastery",
            accreditingBody = "ANFP Clinical Nutrition Training",
            durationMinutes = 50,
            ceuCredits = 0.75,
            category = "Dysphagia & IDDSI",
            description = "Accurate preparation of Level 1–4 thickened beverages, 10 mL syringe flow testing, watching for melting ice/sorbet hazards, and safe supplement thickening.",
            keyTopics = listOf("10 mL Syringe Flow Test", "Hidden Thin Liquids (Ice/Jello)", "Standing Time for Thickeners"),
            dueDate = "Jan 18, 2027",
            slides = listOf(
                WebinarSlide(
                    title = "IDDSI Drink Levels (0 Through 4)",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Level 0 Thin, Level 1 Slightly Thick, Level 2 Mildly Thick (Nectar).",
                        "Level 3 Moderately Thick (Honey), Level 4 Extremely Thick (Pudding).",
                        "Never guess scoop counts—follow the exact manufacturer chart for each liquid."
                    ),
                    narration = "Coffee, juice, milk, and nutritional shakes each thicken differently. Always measure the liquid volume accurately, follow the thickener manufacturer chart, and wait the full standing time before serving.",
                    calloutTip = "Label thickened beverage pitchers clearly with the resident name, IDDSI level, and time prepared."
                ),
                WebinarSlide(
                    title = "Performing the 10 mL Syringe Flow Test",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Fill a standard 10 mL syringe to the 10 mL line while plugging the tip.",
                        "Release for exactly 10 seconds, then re-plug and read remaining liquid.",
                        "Level 1: 1–4 mL left • Level 2: 4–8 mL left • Level 3: 8–10 mL left."
                    ),
                    narration = "The IDDSI Flow Test removes guesswork using a ten-milliliter slip-tip syringe. After letting the drink flow for exactly ten seconds, the remaining volume tells you precisely whether it is Level 1, 2, or 3.",
                    calloutTip = "Test a random sample batch whenever switching thickener brands or heating beverages."
                ),
                WebinarSlide(
                    title = "Hidden Thin Liquids to Avoid",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Ice chips, gelatin (Jell-O), ice cream, and sherbet melt into THIN liquid (Level 0) in the mouth!",
                        "Never serve regular milk on cereal for residents requiring thickened liquids.",
                        "Watch hot soups—temperature changes can thin thickened sauces quickly."
                    ),
                    narration = "A common choking and aspiration hazard is the hidden thin liquid. Gelatin, ice cream, popsicles, and ice chips all melt rapidly at body temperature into thin liquid. Keep them strictly off thickened-liquid resident trays unless approved.",
                    calloutTip = "Remove ice packets and extra condiments that could dilute a resident's drink."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "liq_q1",
                    question = "After a 10-second flow test, how much liquid remains in the 10 mL syringe for Level 2 (Mildly Thick)?",
                    options = listOf("0–1 mL", "1–4 mL", "4–8 mL", "More than 10 mL"),
                    correctIndex = 2,
                    explanation = "Level 2 (Mildly Thick / Nectar) leaves between 4 and 8 mL in the syringe after 10 seconds."
                ),
                WebinarQuizQuestion(
                    id = "liq_q2",
                    question = "Why are gelatin and ice cream hazardous for residents on thickened liquids?",
                    options = listOf(
                        "They melt into thin liquid (Level 0) inside the mouth",
                        "They contain too much fiber",
                        "They stain utensils permanently",
                        "They thicken further when warmed"
                    ),
                    correctIndex = 0,
                    explanation = "Foods that melt at body temperature become thin liquid and pose an aspiration risk."
                ),
                WebinarQuizQuestion(
                    id = "liq_q3",
                    question = "Why must you wait the specified standing time after mixing commercial thickener?",
                    options = listOf(
                        "To let the drink cool to freezing",
                        "So the thickener finishes hydrating to its final safe viscosity",
                        "To let carbonation return",
                        "To remove all flavor"
                    ),
                    correctIndex = 1,
                    explanation = "Thickener continues expanding briefly after stirring; serving too early risks a drink that is too thin."
                )
            )
        ),
        WebinarTraining(
            id = "webinar_choking_dining_safety",
            title = "Dining Room Safety, Choking Prevention & High-Risk Foods",
            accreditingBody = "LTC Safety & Speech-Language Partnership",
            durationMinutes = 40,
            ceuCredits = 0.75,
            category = "Dysphagia & IDDSI",
            description = "Recognizing high-risk food shapes, safe tray setup for upright dining, checking adaptive utensils, and alerting nursing immediately to silent aspiration signs.",
            keyTopics = listOf("High-Risk Choking Foods", "Adaptive Equipment Check", "Signs of Aspiration", "Post-Meal Alertness"),
            dueDate = "Feb 14, 2027",
            slides = listOf(
                WebinarSlide(
                    title = "High-Risk Foods & Texture Substitutions",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Avoid whole grapes, tough meats, crusty bread, dry rice, nuts, and stringy celery for dysphagia diets.",
                        "Swap risky items with approved soft, moist alternatives listed on the menu extension.",
                        "Always verify bread rules—dry bread is often restricted on Level 5/6 diets."
                    ),
                    narration = "Round, hard, stringy, dry, and crumbly foods account for the majority of resident choking incidents. Always follow the facility diet extension spreadsheet when modifying recipes for dysphagia safety.",
                    calloutTip = "If an item feels rubbery, chewy, or dry, check with the cook or Dietary Manager before plating."
                ),
                WebinarSlide(
                    title = "Tray Setup & Adaptive Utensils",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Double-check weighted forks, built-up spoons, nosey cups, and plate guards on every tray.",
                        "Place food within easy visual and physical reach without clutter.",
                        "Check straws: do NOT provide straws unless specifically cleared by Speech Therapy."
                    ),
                    narration = "The right adaptive tool preserves resident independence and safety. Always check the tray ticket for nosey cups, scoop plates, or built-up utensils—and never automatically drop a straw onto a dysphagia tray.",
                    calloutTip = "Verify assistive device lists with nursing after every care-plan update."
                ),
                WebinarSlide(
                    title = "Warning Signs to Report Immediately",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Coughing, throat clearing, wet/gurgly voice, or tearing eyes during meals.",
                        "Food pocketing in cheeks or sudden refusal to eat favorite foods.",
                        "Report concerns right away to the nurse—never force a bite or offer thin water to 'wash it down'."
                    ),
                    narration = "Dietary staff are vital eyes and ears in the dining room. If you hear a wet gurgly voice, repeated coughing, or notice food held in the cheeks, alert nursing promptly so Speech Therapy can evaluate.",
                    calloutTip = "Never give thin water to a coughing resident—let nursing intervene."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "chk_q1",
                    question = "Which food is considered high-risk for choking on a texture-modified diet?",
                    options = listOf("Smooth applesauce", "Whole grapes or dry tough meat", "Whipped mashed potatoes", "Warm oatmeal"),
                    correctIndex = 1,
                    explanation = "Round, firm, tough, or stringy foods like whole grapes and dry meats pose major choking hazards."
                ),
                WebinarQuizQuestion(
                    id = "chk_q2",
                    question = "What should dietary staff do before placing a drinking straw on a dysphagia resident's tray?",
                    options = listOf(
                        "Always put two straws",
                        "Verify straws are permitted on the resident's diet ticket",
                        "Cut the straw in half",
                        "Tape the straw to the cup"
                    ),
                    correctIndex = 1,
                    explanation = "Straws shoot liquid toward the back of the throat and may be restricted by Speech Therapy."
                ),
                WebinarQuizQuestion(
                    id = "chk_q3",
                    question = "Which observation is a key warning sign of possible aspiration during meals?",
                    options = listOf("Finishing dessert", "Wet, gurgly voice or frequent coughing", "Asking for napkins", "Smiling at tablemates"),
                    correctIndex = 1,
                    explanation = "A wet/gurgly voice, repeated coughing, or food pocketing should be reported to nursing right away."
                )
            )
        ),

        // ==================== CHEMICAL & DISH ROOM SAFETY (3) ====================
        WebinarTraining(
            id = "webinar_chemical_safety_osha",
            title = "Chemical HazCom, SDS & Commercial Warewashing Safety",
            accreditingBody = "OSHA Healthcare Compliance Training",
            durationMinutes = 45,
            ceuCredits = 0.75,
            category = "Chemical & Dish Room Safety",
            description = "Safe handling of dish machine descalers, Quat vs. Chlorine sanitizers, chemical personal protective equipment (PPE), and eye wash station protocols.",
            keyTopics = listOf("Safety Data Sheets (SDS)", "Proper PPE for Chemical Deliming", "Eye Wash Station Operation", "PPM Test Strip Chemistry"),
            dueDate = "Dec 20, 2026",
            slides = listOf(
                WebinarSlide(
                    title = "Never Mix Chemicals & Secondary Labeling",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "NEVER mix chlorine bleach with ammonia, vinegar, or acid delimers—toxic gas forms instantly.",
                        "Every secondary spray bottle or bucket MUST carry a legible GHS label.",
                        "Store chemicals on bottom shelves below food, paper goods, and clean dishes."
                    ),
                    narration = "Mixing cleaning products can produce lethal chlorine or chloramine vapors in seconds. Only use approved dispensers, never pour chemicals into food containers, and keep every chemical clearly labeled and stored away from food.",
                    calloutTip = "Unlabeled spray bottles must be safely emptied and discarded immediately."
                ),
                WebinarSlide(
                    title = "Using Safety Data Sheets (SDS) & PPE",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "The SDS binder must remain accessible 24/7 in the kitchen—no locks or passwords.",
                        "Wear chemical-resistant gloves, splash goggles, and apron when changing soap jugs or deliming.",
                        "Know Section 4 (First Aid) and Section 8 (Required PPE) on every SDS."
                    ),
                    narration = "Every chemical used in the facility has a 16-section Safety Data Sheet explaining hazards, required protective gear, and first aid steps. Always wear splash goggles and chemical-resistant gloves when connecting concentrated dish machine drums.",
                    calloutTip = "Check the SDS binder location during your very first shift so you can find it fast in an emergency."
                ),
                WebinarSlide(
                    title = "Eye Wash Station Emergency Response",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "If chemical splashes into eyes, flush immediately at the eye wash station for 15 full minutes.",
                        "Keep lids held open and roll eyes gently while lukewarm water flushes them.",
                        "Keep the path to the eye wash station completely clear and flush it weekly."
                    ),
                    narration = "Eye wash stations save eyesight only when unobstructed and maintained. Flush splashed eyes immediately for at least fifteen continuous minutes while calling for a manager and emergency medical assistance.",
                    calloutTip = "Never store brooms, buckets, or deliveries in front of an eye wash station."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "chem_q1",
                    question = "What happens if chlorine bleach is mixed with ammonia or acid delimers?",
                    options = listOf(
                        "It creates a stronger safe sanitizer",
                        "It releases hazardous toxic gas immediately",
                        "It neutralizes into plain water",
                        "It turns bright blue for easy mopping"
                    ),
                    correctIndex = 1,
                    explanation = "Mixing bleach with ammonia or acids creates dangerous, potentially fatal gases."
                ),
                WebinarQuizQuestion(
                    id = "chem_q2",
                    question = "How long must eyes be flushed at an eye wash station after a chemical splash?",
                    options = listOf("2 minutes", "5 minutes", "At least 15 continuous minutes", "30 seconds"),
                    correctIndex = 2,
                    explanation = "OSHA requires flushing affected eyes continuously for at least 15 minutes."
                ),
                WebinarQuizQuestion(
                    id = "chem_q3",
                    question = "Where must chemical Safety Data Sheets (SDS) be kept?",
                    options = listOf(
                        "Locked inside the corporate office",
                        "Readily accessible to all staff during every shift",
                        "Inside the walk-in freezer",
                        "Only online with the vendor"
                    ),
                    correctIndex = 1,
                    explanation = "SDS sheets must be immediately accessible to all employees working with chemicals on every shift."
                )
            )
        ),
        WebinarTraining(
            id = "webinar_dish_machine_temp_ppm",
            title = "Dish Machine High-Temp vs. Low-Temp Verification & Logs",
            accreditingBody = "Commercial Warewashing & Health Code Academy",
            durationMinutes = 40,
            ceuCredits = 0.75,
            category = "Chemical & Dish Room Safety",
            description = "How to read dish machine wash/rinse gauges, apply irreversible temperature strips (160°F dish surface), test chlorine/quat PPM strips, and handle failed cycles.",
            keyTopics = listOf("High-Temp 180°F Rinse Rule", "Irreversible Thermo-Labels", "3-Compartment Sink Setup", "Corrective Action Logs"),
            dueDate = "Jan 12, 2027",
            slides = listOf(
                WebinarSlide(
                    title = "High-Temp Sanitizing Machine Standards",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Wash tank temperature must reach at least 150°F (check machine manufacturer plate).",
                        "Final sanitizing rinse manifold must hit at least 180°F (pressure 15–25 PSI).",
                        "Dish surface must reach 160°F—verified daily using irreversible thermo-labels."
                    ),
                    narration = "High-temp machines rely on heat to destroy pathogens. Confirm both the final rinse gauge hits 180 degrees Fahrenheit and an irreversible thermal strip turns black at 160 degrees on the dish surface.",
                    calloutTip = "Never unload and serve dishes from a machine that failed its temperature or pressure check."
                ),
                WebinarSlide(
                    title = "Low-Temp Chemical Machine Standards",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Wash water temperature must be at least 120°F.",
                        "Chemical sanitizer (usually chlorine) must read 50–100 PPM on the final rinse test strip.",
                        "Prime chemical lines every morning and check for kinked tubing or empty jugs."
                    ),
                    narration = "Low-temp machines sanitize chemically instead of thermally. Test the final rinse water with the exact matching test strip—typically chlorine at 50 to 100 PPM—and visually check chemical feed tubes before each meal service.",
                    calloutTip = "Keep test strips dry and capped; discard any expired strips immediately."
                ),
                WebinarSlide(
                    title = "3-Compartment Sink Backup Procedure",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Sink 1: Wash (110°F+ soapy water) • Sink 2: Rinse (clean warm water).",
                        "Sink 3: Sanitize (Quat 200–400 PPM or Chlorine 50–100 PPM for required contact time).",
                        "Air dry all wares inverted on clean racks—NEVER towel dry!"
                    ),
                    narration = "Whenever the dish machine is down or being serviced, switch to the three-compartment sink: wash, rinse, sanitize, then air dry completely. Towel drying re-contaminates clean dishes and is prohibited.",
                    calloutTip = "Log corrective actions immediately when a machine cycle fails and re-wash after repair."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "dish_q1",
                    question = "What minimum final rinse manifold temperature is required on a high-temp commercial dish machine?",
                    options = listOf("140°F", "160°F", "180°F", "212°F"),
                    correctIndex = 2,
                    explanation = "High-temp stationary rack and conveyor machines require a final rinse manifold reading of at least 180°F (yielding 160°F on the dish surface)."
                ),
                WebinarQuizQuestion(
                    id = "dish_q2",
                    question = "How must washed and sanitized dishes be dried?",
                    options = listOf(
                        "Wiped with a clean cotton towel",
                        "Air-dried completely on clean racks",
                        "Dried using paper napkins",
                        "Stacked wet inside cabinets"
                    ),
                    correctIndex = 1,
                    explanation = "Health codes strictly require air drying so clean dishes are never re-contaminated by towels."
                ),
                WebinarQuizQuestion(
                    id = "dish_q3",
                    question = "What is the typical compliant PPM range for Quaternary Ammonium (Quat) sanitizer?",
                    options = listOf("10–25 PPM", "50–100 PPM", "200–400 PPM", "1000–2000 PPM"),
                    correctIndex = 2,
                    explanation = "Standard Quat sanitizer buckets and sinks typically require 200–400 PPM (always confirm the manufacturer label)."
                )
            )
        ),
        WebinarTraining(
            id = "webinar_ergonomics_slips_sharps",
            title = "Dish Room Ergonomics, Slip Prevention, Burns & Sharps Safety",
            accreditingBody = "OSHA Healthcare Kitchen Safety Series",
            durationMinutes = 35,
            ceuCredits = 0.5,
            category = "Chemical & Dish Room Safety",
            description = "Preventing the top kitchen injuries: wet floor slips, dish-rack lifting strains, steam burns, broken glass cleanup, and safe knife handling.",
            keyTopics = listOf("Slip-Resistant Footwear", "Proper Lifting & Carts", "Steam & Hot-Pan Burns", "Safe Broken Glass & Knife Rules"),
            dueDate = "Feb 22, 2027",
            slides = listOf(
                WebinarSlide(
                    title = "Slip, Trip & Fall Prevention",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Wear closed-toe, oil- and slip-resistant shoes at all times.",
                        "Clean spills immediately and place bright wet-floor signs while drying.",
                        "Keep floor drains covered, unclogged, and anti-fatigue mats laid flat."
                    ),
                    narration = "Slips and falls are the number-one injury in commercial dish rooms. Wipe up grease and water right away, keep drain grates flush, and wear properly maintained slip-resistant shoes every shift.",
                    calloutTip = "Announce 'Behind!' or 'Corner!' when turning near dish-room doorways."
                ),
                WebinarSlide(
                    title = "Safe Lifting & Burn Prevention",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "Lift heavy dish racks with bent knees, straight back, and load close to your body.",
                        "Use dry oven mitts or pot holders—wet towels conduct boiling steam instantly!",
                        "Open steamer and dish machine doors standing back so steam vents away from your face."
                    ),
                    narration = "Never grab hot pans with damp towels because moisture flashes into steam and causes severe burns. Let dish machines finish venting steam before opening doors, and ask for a team lift on heavy bulk stockpots.",
                    calloutTip = "Use wheeled utility carts instead of carrying stacked full racks across the kitchen."
                ),
                WebinarSlide(
                    title = "Knives & Broken Glassware Rules",
                    durationSeconds = 9,
                    keyPoints = listOf(
                        "NEVER soak loose knives in opaque soapy sink water!",
                        "Sweep broken glass with a broom and dustpan—never pick up shards with bare hands.",
                        "Dispose of broken glass in a rigid labeled sharps/glass container."
                    ),
                    narration = "Hidden sharp knives in cloudy sink water cause serious lacerations. Keep knives washed separately and stored safely on magnetic strips or racks. Always use a broom, dustpan, and wet paper towel to pick up broken glass.",
                    calloutTip = "If a knife falls, step back and let it drop—never try to catch a falling blade."
                )
            ),
            quizQuestions = listOf(
                WebinarQuizQuestion(
                    id = "erg_q1",
                    question = "Why should sharp knives NEVER be placed into a soapy, filled dish sink?",
                    options = listOf(
                        "Soap dulls the handle color",
                        "Hidden blades in cloudy water cause severe cuts to coworkers",
                        "Knives float out of the sink",
                        "Soaking makes blades heavier"
                    ),
                    correctIndex = 1,
                    explanation = "Submerging knives hides sharp blades from view, creating a severe laceration hazard."
                ),
                WebinarQuizQuestion(
                    id = "erg_q2",
                    question = "Why must you NEVER use a damp or wet towel to grab a hot steam-table pan?",
                    options = listOf(
                        "It scratches stainless steel",
                        "Water turns to steam inside the towel and rapidly transfers severe burns to your hands",
                        "It cools the soup too fast",
                        "It leaves soap residue"
                    ),
                    correctIndex = 1,
                    explanation = "Wet cloth conducts heat and flashes to steam instantly; always use dry heat-resistant mitts."
                ),
                WebinarQuizQuestion(
                    id = "erg_q3",
                    question = "What should you do if a knife starts falling off a prep counter?",
                    options = listOf(
                        "Grab the handle quickly mid-air",
                        "Catch it with your apron",
                        "Step back immediately and let it fall safely to the floor",
                        "Block it with your foot"
                    ),
                    correctIndex = 2,
                    explanation = "A falling knife has no handle—always step back clear and pick it up safely once it lands."
                )
            )
        )
    )
}
