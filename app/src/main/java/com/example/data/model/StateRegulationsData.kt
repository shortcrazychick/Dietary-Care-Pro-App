package com.example.data.model

data class StateRegulatoryInfo(
    val stateCode: String,
    val stateName: String,
    val agencyName: String,
    val agencyAcronym: String,
    val foodSafetyCodeRef: String,
    val ltcDietaryRuleRef: String,
    val coldHotHoldRule: String,
    val surveyFocusSummary: String,
    val auditChecklist: List<String>,
    val mandatoryPrecaution: String
)

object StateRegulationsRepository {

    private data class StateEntry(
        val code: String,
        val name: String,
        val agency: String,
        val acronym: String,
        val foodCode: String,
        val ltcCode: String,
        val coldMaxF: Int = 41,
        val hotMinF: Int = 135,
        val highlight: String
    )

    private val entries = listOf(
        StateEntry("AL", "Alabama", "Alabama Dept. of Public Health (ADPH)", "ADPH", "Ala. Admin. Code r. 420-3-22", "Ala. Admin. Code r. 420-5-10-.14", 41, 135, "Bureau of Health Provider Standards LTC kitchen surveys & FDA Food Code temperatures."),
        StateEntry("AK", "Alaska", "Alaska Dept. of Health — Health Facilities Licensing", "AK DOH", "18 AAC 31 Alaska Food Code", "7 AAC 12.720 Dietary Services", 41, 135, "Remote supply cold-chain receiving logs, bare-hand contact bans, & certified food manager oversight."),
        StateEntry("AZ", "Arizona", "Arizona Dept. of Health Services (ADHS)", "ADHS", "A.A.C. Title 9, Ch. 8, Art. 1", "A.A.C. R9-10-420 Food Services", 41, 135, "LTC behavioral/nursing dietary compliance, high-temp 180°F dish rinse & therapeutic tray accuracy."),
        StateEntry("AR", "Arkansas", "Arkansas Dept. of Health & DHS Office of Long-Term Care", "AR OLTC", "AR Rules Pertaining to Food Establishments", "OLTC Rules Section 400 Dietary", 41, 135, "Qualified dietary supervisor staffing, 14-hour meal interval rule, and sanitizer PPM verification."),
        StateEntry("CA", "California", "California Dept. of Public Health (CDPH) — L&C", "CDPH", "CA Retail Food Code (CalCode)", "Title 22 CCR §72333–72351", 41, 135, "Strict Title 22 dietary staffing hours, Dietitian/CDM consultation, 7-day emergency food/water supply."),
        StateEntry("CO", "Colorado", "Colorado Dept. of Public Health & Environment (CDPHE)", "CDPHE", "6 CCR 1010-2 CO Retail Food Rules", "6 CCR 1011-1 Ch. 5 Dietary", 41, 135, "High-altitude cooking boiling-point awareness, Certified Food Protection Manager & IDDSI accuracy."),
        StateEntry("CT", "Connecticut", "Connecticut Dept. of Public Health (CT DPH)", "CT DPH", "CT Food Code (FDA Food Code)", "CT Public Health Code §19-13-D8t", 41, 135, "Qualified Food Operator (QFO) certification, chronic disease dietitian review, & infection control."),
        StateEntry("DE", "Delaware", "Delaware Division of Health Care Quality (DHCQ)", "DE DHCQ", "16 DE Admin. Code 4458", "16 DE Admin. Code 3201 §11.0", 41, 135, "Certified Food Protection Manager on-site, therapeutic menu compliance, & TCS 4-hour time-temp control."),
        StateEntry("DC", "District of Columbia", "DC Health — Health Regulation & Licensing Admin.", "DC Health", "25-A DCMR Food Code", "22-B DCMR §3218 Dietary", 41, 135, "DC Food Protection Manager ID card, allergen awareness, & nursing facility meal satisfaction audits."),
        StateEntry("FL", "Florida", "Florida Agency for Health Care Administration (AHCA)", "FL AHCA", "64E-11 FAC Food Hygiene", "59A-4.1075 FAC Dietary Services", 41, 135, "AHCA Life Safety & Dietary surveys: 14h max dinner-to-breakfast span, emergency disaster food reserves."),
        StateEntry("GA", "Georgia", "Georgia Dept. of Community Health (DCH) — HFRD", "GA DCH", "Ga. Comp. R. & Regs. 511-6-1", "Ga. Comp. R. & Regs. 111-8-56-.14", 41, 135, "Certified Food Safety Manager, pureed/modified texture verification, & sanitizer strip logs."),
        StateEntry("HI", "Hawaii", "Hawaii Dept. of Health — Office of Health Care Assurance", "HI OHCA", "HAR Title 11, Ch. 50", "HAR 11-94.1-47 Dietary Services", 41, 135, "Tropical ambient pest exclusion, shellfish/fish cold-chain receiving logs, & culturally tailored menus."),
        StateEntry("ID", "Idaho", "Idaho Dept. of Health & Welfare — Licensing & Cert.", "ID DHW", "IDAPA 16.02.19 Idaho Food Code", "IDAPA 16.03.02.220 Dietary", 41, 135, "Cold holding <= 41°F, CDM/RDN supervision, & written corrective actions on all temp deviations."),
        StateEntry("IL", "Illinois", "Illinois Dept. of Public Health (IDPH)", "IDPH", "77 Ill. Adm. Code 750", "77 Ill. Adm. Code 300 Subpart K", 41, 135, "Illinois FSSMC food sanitation manager certification, pureed food palatability, & F-Tag 812 kitchen hygiene."),
        StateEntry("IN", "Indiana", "Indiana Dept. of Health (IDOH)", "IDOH", "410 IAC 7-24 Retail Food", "410 IAC 16.2-3.1-21 Food Service", 41, 135, "Certified Food Handler rule, resident tray accuracy checks, & 3-compartment sink PPM monitoring."),
        StateEntry("IA", "Iowa", "Iowa Dept. of Inspections, Appeals, and Licensing (DIA / DIAL)", "Iowa DIA", "IAC 481-31 Food Code", "IAC 481-58.24 Dietary", 40, 140, "Strict <= 40°F cold hold & >= 140°F hot hold under Iowa Admin. Code 481-58.24, 14h meal interval, & CDM oversight."),
        StateEntry("KS", "Kansas", "Kansas Dept. for Aging and Disability Services (KDADS)", "KDADS", "KAR 4-28 KS Food Code", "KAR 28-39-158 Dietary Services", 41, 135, "KDADS unannounced LTC surveys checking cooler charts, tray temperature at end of line, & therapeutic diets."),
        StateEntry("KY", "Kentucky", "Kentucky Cabinet for Health & Family Services (CHFS)", "KY OIG", "902 KAR 45:005 KY Food Code", "902 KAR 20:300 Section 12", 41, 135, "Office of Inspector General LTC food safety inspections, dish machine >= 180°F rinse & CDM hours."),
        StateEntry("LA", "Louisiana", "Louisiana Dept. of Health — Health Standards Section", "LDH HSS", "LAC Title 51, Part XXIII", "LAC 48:I.9831–9845 Dietary", 41, 135, "Sanitary Code food handler permits, hurricane emergency water/menu planning, & hot/cold holding logs."),
        StateEntry("ME", "Maine", "Maine DHHS — Div. of Licensing & Certification", "ME DLC", "10-144 CMR Ch. 200 Food Code", "10-144 CMR Ch. 110 §16", 41, 135, "Certified Food Protection Manager on staff, allergen labeling, & documented dish machine thermal strips."),
        StateEntry("MD", "Maryland", "Maryland Dept. of Health — Office of Health Care Quality", "MD OHCQ", "COMAR 10.15.03 Food Service", "COMAR 10.07.02.21 Dietary", 41, 135, "HACCP-based food service plan, therapeutic diet consistency checks, & bare-hand contact prohibition."),
        StateEntry("MA", "Massachusetts", "Massachusetts Dept. of Public Health (MDPH)", "MA DPH", "105 CMR 590.000 Food Code", "105 CMR 150.009 Dietary", 41, 135, "ServSafe/CFPM + allergen awareness certification (MA law), Food Allergy poster, & LTC dietetic staffing."),
        StateEntry("MI", "Michigan", "Michigan Dept. of Licensing & Regulatory Affairs (LARA)", "MI LARA", "Michigan Food Law (PA 92)", "Mich. Admin. Code R 325.20801", 41, 135, "Certified Food Manager presence, hot/cold holding log retention, & emergency 3-day non-perishable stock."),
        StateEntry("MN", "Minnesota", "Minnesota Dept. of Health (MDH)", "MDH", "Minn. Rules Ch. 4626", "Minn. Rules 4658.0600–0685", 41, 135, "MN Certified Food Protection Manager (CFPM), 14-hour meal window, & strict warewash/thermometer calibration."),
        StateEntry("MS", "Mississippi", "Mississippi State Dept. of Health (MSDH)", "MSDH", "15 Miss. Admin. Code Pt. 16", "15 Miss. Admin. Code Pt. 16 Subpt. 45", 41, 135, "Grade 'A' kitchen inspection standards, CDM/RD supervision, & FIFO chemical/food storage."),
        StateEntry("MO", "Missouri", "Missouri DHSS — Section for Long-Term Care Regulation", "MO SLCR", "19 CSR 20-1.025 Food Code", "19 CSR 30-85.042 §65–72", 41, 135, "SLCR surveys of therapeutic menus, pureed presentation, staff illness exclusion, & cooler temps."),
        StateEntry("MT", "Montana", "Montana DPHHS — Quality Assurance Division", "MT QAD", "ARM 37.110.2 Retail Food", "ARM 37.106.706 Dietary", 41, 135, "Certified Food Protection Manager, date-marking 7-day RTE food limit, & remote sanitation monitoring."),
        StateEntry("NE", "Nebraska", "Nebraska DHHS — Division of Public Health", "NE DHHS", "Neb. Pure Food Act (§81-2,239)", "175 NAC 12-006.07 Dietary", 41, 135, "Strict date-marking & cooling 135°F->70°F (2h) -> 41°F (4h) curves & LTC hydration cart logs."),
        StateEntry("NV", "Nevada", "Nevada DPBH — Bureau of Health Care Quality & Compliance", "NV HCQC", "NAC 446 Food Establishments", "NAC 449.74531 Dietary", 41, 135, "Food Handler Safety Training Card requirements, high-temp dish logs, & therapeutic diet compliance."),
        StateEntry("NH", "New Hampshire", "New Hampshire DHHS — Health Facilities Admin.", "NH DHHS", "He-P 2300 Food Protection", "He-P 803.19 Food Services", 41, 135, "Person-in-Charge food safety mastery, allergen prevention, & 48-hour GI illness exclusion policy."),
        StateEntry("NJ", "New Jersey", "New Jersey Dept. of Health (NJDOH)", "NJDOH", "N.J.A.C. 8:24 Sanitation", "N.J.A.C. 8:39-17 Dietary", 41, 135, "Strict NJDOH Risk Type 3 inspection standards, Certified Food Manager, & mandatory resident choice menus."),
        StateEntry("NM", "New Mexico", "New Mexico Dept. of Health — Health Facility Licensing", "NM DOH", "7.6.2 NMAC Food Service", "7.9.2.46 NMAC Dietary", 41, 135, "Approved food handler training, dry storage elevation (6+ inches off floor), & high-altitude CCP logs."),
        StateEntry("NY", "New York", "New York State Dept. of Health (NYSDOH)", "NYSDOH", "10 NYCRR Subpart 14-1", "10 NYCRR §415.14 Dietary", 45, 140, "NYS Sanitary Code Subpart 14-1 (<= 45°F cold / >= 140°F hot in NY retail, <= 41°F best practice), CDM/RDN rules."),
        StateEntry("NC", "North Carolina", "North Carolina DHHS — Div. of Health Service Regulation", "NC DHSR", "15A NCAC 18A .2600", "10A NCAC 13D .2701 Dietary", 41, 135, "NC Food Service Sanitation Grade posting, Certified Food Protection Manager, & therapeutic diet accuracy."),
        StateEntry("ND", "North Dakota", "North Dakota Dept. of Health & Human Services", "ND HHS", "NDAC 33-33-04.1 Food Code", "NDAC 33-07-03.2-15 Dietary", 41, 135, "48-hour meal sample retention best practices, cooler <= 41°F verification, & dish sanitation logs."),
        StateEntry("OH", "Ohio", "Ohio Dept. of Health (ODH) — Bureau of Survey & Cert.", "ODH", "OAC 3717-1 OH Uniform Food Code", "OAC 3701-17-18 Food/Nutrition", 41, 135, "Ohio Manager Certification in Food Protection (Level 2), pureed food testing, & F-Tag 800–814 audits."),
        StateEntry("OK", "Oklahoma", "Oklahoma State Dept. of Health (OSDH)", "OSDH", "OAC 310:257 Food Service", "OAC 310:675-9-11.1 Dietary", 41, 135, "Certified Food Manager, dietary technician/CDM supervision hours, & daily chemical PPM test strips."),
        StateEntry("OR", "Oregon", "Oregon Health Authority & ODHS — Safety & Quality", "OR DHS", "OAR 333-150 Food Sanitation", "OAR 411-086-0250 Dietary", 41, 135, "Food handler card compliance, person-centered dining standards, & allergen/texture verification."),
        StateEntry("PA", "Pennsylvania", "Pennsylvania Dept. of Health (PA DOH)", "PA DOH", "7 Pa. Code Ch. 46", "28 Pa. Code §201.18 Dietary", 41, 135, "PA Food Employee Certification Act compliance, LTC resident weight/nutrition monitoring, & sanitation logs."),
        StateEntry("RI", "Rhode Island", "Rhode Island Dept. of Health (RIDOH)", "RIDOH", "216-RICR-50-10-1 Food Code", "216-RICR-40-10-1 §1.16.4", 41, 135, "RI Certified Manager in Food Safety on duty, tray delivery temperature checks, & chemical lockups."),
        StateEntry("SC", "South Carolina", "South Carolina Dept. of Public Health (SC DPH)", "SC DPH", "S.C. Reg. 61-25 Retail Food", "S.C. Reg. 61-17 §1400 Dietary", 41, 135, "SC Grade 'A' food permit standards, Certified Food Protection Manager, & 3-compartment sink PPM logs."),
        StateEntry("SD", "South Dakota", "South Dakota Dept. of Health (SD DOH)", "SD DOH", "ARSD 44:02:07 Food Service", "ARSD 44:73:07 Dietetic Services", 41, 135, "Qualified dietary supervisor oversight, tray line temp retention >= 135°F, & FIFO dry goods dating."),
        StateEntry("TN", "Tennessee", "Tennessee Dept. of Health — Health Care Facilities", "TN HFC", "Tenn. Comp. R. 1200-23-01", "Tenn. Comp. R. 0720-18-.12", 41, 135, "Nursing home dietary inspections, food manager certification, & pest/hair restraint enforcement."),
        StateEntry("TX", "Texas", "Texas Health & Human Services Commission (HHSC) / DSHS", "TX HHSC", "25 TAC Ch. 228 (TFER)", "26 TAC §554.1101–1113", 41, 135, "Texas Food Handler & Certified Food Manager permits, HHSC LTC food rules, & 7-day emergency water."),
        StateEntry("UT", "Utah", "Utah Dept. of Health & Human Services (DHHS)", "UT DHHS", "Utah Admin. Code R392-100", "Utah Admin. Code R432-150-24", 41, 135, "Utah Food Handler Permit & Manager Cert, cooler <= 41°F logs, & therapeutic diet chart audits."),
        StateEntry("VT", "Vermont", "Vermont Dept. of Health & DAIL — Licensing", "VT DAIL", "VT Health Regs for Food & Lodging", "VT Nursing Home Regs §7.9", 41, 135, "Time/temperature control logs, farm-to-facility local produce washing, & IDDSI texture safety."),
        StateEntry("VA", "Virginia", "Virginia Dept. of Health (VDH) — Office of Licensure", "VDH OLC", "12VAC5-421 Food Regulations", "12VAC5-371-240 Dietary", 41, 135, "Certified Food Protection Manager, 14h meal interval compliance, & no bare-hand RTE food contact."),
        StateEntry("WA", "Washington", "Washington DSHS — Residential Care Services", "WA DSHS", "WAC 246-215 WA Food Code", "WAC 388-97-1120 Dietary", 41, 135, "WA Food Worker Card + CFPM, strict date-marking, & resident dining rights/choice compliance."),
        StateEntry("WV", "West Virginia", "West Virginia DHHR — OHFLAC", "WV OHFLAC", "64 CSR 17 Food Establishments", "64 CSR 13 §10 Dietary Services", 41, 135, "County health permit + OHFLAC nursing home survey, tray line temperature audits, & sanitizer checks."),
        StateEntry("WI", "Wisconsin", "Wisconsin DHS — Division of Quality Assurance (DQA)", "WI DQA", "ATCP 75 App. WI Food Code", "Wis. Admin. Code DHS 132.63", 41, 135, "WI Certified Food Manager, therapeutic diet palatability, & strict F-Tag 812 kitchen cleaning logs."),
        StateEntry("WY", "Wyoming", "Wyoming Dept. of Health — Healthcare Licensing", "WY HLS", "Wyoming Food Safety Rule", "Wy. Rules HFL Ch. 13 §14", 41, 135, "Certified Food Protection Manager, cold-chain receiving checks, & CDM/RD dietary oversight.")
    )

    val allStates: List<StateRegulatoryInfo> = entries.map { entry ->
        val tempText = "Cold Holding <= ${entry.coldMaxF}°F (32°F–${entry.coldMaxF}°F), Freezer <= 0°F, " +
            "Hot Holding >= ${entry.hotMinF}°F, Poultry/Reheat >= 165°F for 15s, Ground Meat >= 155°F."
        StateRegulatoryInfo(
            stateCode = entry.code,
            stateName = entry.name,
            agencyName = entry.agency,
            agencyAcronym = entry.acronym,
            foodSafetyCodeRef = "${entry.foodCode} & CMS 42 CFR §483.60 (F-Tags 800–814)",
            ltcDietaryRuleRef = entry.ltcCode,
            coldHotHoldRule = tempText,
            surveyFocusSummary = "${entry.highlight} Aligned with federal CMS F-Tag 812 (Food Procurement, Store/Prepare/Serve Sanitary) and Certified Dietary Manager / Registered Dietitian supervision rules.",
            auditChecklist = listOf(
                "Cold units verified <= ${entry.coldMaxF}°F and freezers <= 0°F twice daily under ${entry.acronym}",
                "Hot-held entrees maintained >= ${entry.hotMinF}°F; poultry & leftovers reheated to >= 165°F",
                "3-compartment sink Quat (200–400 PPM) or Chlorine (50–100 PPM) strip logs documented",
                "High-temp dish machine final rinse >= 180°F (manifold) / 160°F (plate surface) verified",
                "7-day ready-to-eat TCS food date-marking and FIFO rotation enforced",
                "14-hour maximum interval between evening meal and breakfast; snacks available"
            ),
            mandatoryPrecaution = "Zero bare-hand contact with ready-to-eat foods (${entry.ltcCode}). Exclude dietary staff with vomiting, diarrhea, jaundice, or sore throat with fever (>= 100.4°F) for 48 hours symptom-free."
        )
    }

    fun getStateByCode(code: String): StateRegulatoryInfo =
        allStates.firstOrNull { it.stateCode.equals(code, ignoreCase = true) }
            ?: allStates.first { it.stateCode == "IA" }
}
