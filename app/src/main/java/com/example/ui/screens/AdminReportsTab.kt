package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.OpenShift
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.StateRegulatoryInfo
import com.example.data.model.TempLog
import com.example.data.model.UserAccount
import com.example.data.model.WebinarTraining
import com.example.data.model.WorkScheduleItem
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.TealHighlightPill
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietarySalmonPinkContainer
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue
import com.example.util.DietaryPrintHelper
import com.example.util.PrintDocumentContext
import java.util.Locale

private val reportFilterCategories = listOf("All", "Reports", "Education", "Manuals & Policies")

fun LazyListScope.adminReportsTabContent(
    context: Context,
    printMeta: PrintDocumentContext,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    allUsers: List<UserAccount>,
    tempLogs: List<TempLog>,
    sanitationLogs: List<SanitationLog>,
    dishMachineLogs: List<DishMachineLog>,
    cleaningTasks: List<CleaningTask>,
    shiftRequests: List<ShiftRequest>,
    openShifts: List<OpenShift>,
    workSchedules: Map<String, List<WorkScheduleItem>>,
    webinars: List<WebinarTraining>,
    regulations: List<IowaRegulationDoc>,
    onShowFeedback: (String) -> Unit
) {
    val stateInfo: StateRegulatoryInfo = printMeta.stateInfo
    val totalLogEntries = tempLogs.size + sanitationLogs.size + dishMachineLogs.size
    val totalCeus = webinars.sumOf { it.ceuCredits }
    val showReports = selectedCategory == "All" || selectedCategory == "Reports"
    val showEducation = selectedCategory == "All" || selectedCategory == "Education"
    val showManuals = selectedCategory == "All" || selectedCategory == "Manuals & Policies"

    fun triggerPrint(jobName: String, html: String) {
        DietaryPrintHelper.printHtmlDocument(
            context = context,
            jobName = jobName,
            htmlContent = html,
            onStarted = { onShowFeedback("Opened print preview for $jobName.") },
            onError = { msg -> onShowFeedback(msg) }
        )
    }

    // Header Card
    item {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DietaryTealAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .testTag("admin_reports_header")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(TranslucentTealBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Print,
                                contentDescription = null,
                                tint = DietaryTealAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            DietarySectionTitle(text = "Reports & Print Center", fontSize = 15.sp)
                            Text(
                                text = "Manager & Admin printable PDF hub",
                                fontSize = 11.sp,
                                color = DietaryTealAccent
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(DietarySalmonPinkContainer)
                            .border(0.8.dp, DietarySalmonPink.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stateInfo.agencyAcronym,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietarySalmonPink
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Print or save PDF copies of compliance logs, staff schedules, education packets, state regulatory guides, manuals, and department policies.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReportCountChip(
                        value = "$totalLogEntries",
                        label = "Log Entries",
                        accent = DietaryTealAccent,
                        modifier = Modifier.weight(1f)
                    )
                    ReportCountChip(
                        value = "${webinars.size}",
                        label = "Edu Items",
                        accent = ComplianceSafeGreen,
                        modifier = Modifier.weight(1f)
                    )
                    ReportCountChip(
                        value = "${regulations.size}",
                        label = "Policies/SOPs",
                        accent = DietarySalmonPink,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // Category Filter Pills
    item {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(reportFilterCategories, key = { it }) { category ->
                TealHighlightPill(
                    label = category,
                    isSelected = selectedCategory == category,
                    onClick = { onSelectCategory(category) },
                    modifier = Modifier.testTag("reports_filter_${category.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                )
            }
        }
    }

    // --- SECTION 1: OPERATIONAL & COMPLIANCE REPORTS ---
    if (showReports) {
        item {
            DietarySectionTitle(text = "Operational & Compliance Reports", fontSize = 14.sp)
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.Assessment,
                title = "Compliance Audit Summary Report",
                subtitle = "Overall QA score, ${stateInfo.agencyAcronym} readiness snapshot, alerts & signature block.",
                badgeText = "$totalLogEntries logs • ${cleaningTasks.size} tasks",
                accentColor = DietarySalmonPink,
                primaryStyle = true,
                testTag = "print_audit_summary_btn",
                onPrint = {
                    triggerPrint(
                        "Compliance Audit Summary",
                        DietaryPrintHelper.buildComplianceAuditHtml(
                            meta = printMeta,
                            tempLogs = tempLogs,
                            sanitationLogs = sanitationLogs,
                            dishMachineLogs = dishMachineLogs,
                            cleaningTasks = cleaningTasks,
                            shiftRequests = shiftRequests
                        )
                    )
                }
            )
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.Thermostat,
                title = "Temperature & Cold Storage Logs",
                subtitle = "Coolers, freezers, cooking CCP, hot & cold holding readings with corrective actions.",
                badgeText = "${tempLogs.size} entries",
                accentColor = DietaryTealAccent,
                testTag = "print_temp_logs_btn",
                onPrint = {
                    triggerPrint(
                        "Temperature Log Report",
                        DietaryPrintHelper.buildTemperatureReportHtml(printMeta, tempLogs)
                    )
                }
            )
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.LocalLaundryService,
                title = "Dish Machine Sanitizing Logs",
                subtitle = "Wash/final rinse temperatures, PSI, thermo-label checks & service actions.",
                badgeText = "${dishMachineLogs.size} entries",
                accentColor = DietaryTealAccent,
                testTag = "print_dish_logs_btn",
                onPrint = {
                    triggerPrint(
                        "Dish Machine Log Report",
                        DietaryPrintHelper.buildDishMachineReportHtml(printMeta, dishMachineLogs)
                    )
                }
            )
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.Science,
                title = "Sanitation PPM Verification Report",
                subtitle = "Quat & chlorine test strip readings, water temps & station compliance.",
                badgeText = "${sanitationLogs.size} entries",
                accentColor = DietaryTealAccent,
                testTag = "print_sanitation_logs_btn",
                onPrint = {
                    triggerPrint(
                        "Sanitation PPM Report",
                        DietaryPrintHelper.buildSanitationReportHtml(printMeta, sanitationLogs)
                    )
                }
            )
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.CleaningServices,
                title = "Cleaning Schedule & Sign-Off Sheet",
                subtitle = "Grouped by Daily, Weekly, Monthly & As-Needed with print checkboxes & initials.",
                badgeText = "${cleaningTasks.size} tasks",
                accentColor = DietaryTealAccent,
                testTag = "print_cleaning_schedule_btn",
                onPrint = {
                    triggerPrint(
                        "Cleaning Schedule Sheet",
                        DietaryPrintHelper.buildCleaningScheduleReportHtml(printMeta, cleaningTasks, allUsers)
                    )
                }
            )
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.CalendarMonth,
                title = "Master Staff Work Schedule",
                subtitle = "Printable 7-day weekly shift grid & station assignments for the full roster.",
                badgeText = "${allUsers.size} staff",
                accentColor = DietaryTealAccent,
                testTag = "print_work_schedule_btn",
                onPrint = {
                    triggerPrint(
                        "Master Work Schedule",
                        DietaryPrintHelper.buildWorkSchedulesReportHtml(printMeta, allUsers, workSchedules)
                    )
                }
            )
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.Schedule,
                title = "Shift & Time-Off Requests Report",
                subtitle = "Submitted PTO/pickup requests, manager decisions & open shift board.",
                badgeText = "${shiftRequests.size} requests • ${openShifts.size} open",
                accentColor = DietaryTealAccent,
                testTag = "print_shift_requests_btn",
                onPrint = {
                    triggerPrint(
                        "Shift Requests Report",
                        DietaryPrintHelper.buildShiftRequestsReportHtml(printMeta, shiftRequests, openShifts)
                    )
                }
            )
        }
    }

    // --- SECTION 2: EDUCATION & TRAINING MATERIALS ---
    if (showEducation) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            DietarySectionTitle(text = "Education & Training Materials", fontSize = 14.sp)
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.School,
                title = "Complete Education & CEU Training Packet",
                subtitle = "All training modules, key topics, due dates & completion records in one printable packet.",
                badgeText = "${webinars.size} trainings • ${String.format(Locale.US, "%.1f", totalCeus)} CEUs",
                accentColor = ComplianceSafeGreen,
                primaryStyle = true,
                buttonLabel = "Print All",
                testTag = "print_education_packet_btn",
                onPrint = {
                    triggerPrint(
                        "Education Training Packet",
                        DietaryPrintHelper.buildEducationPacketHtml(printMeta, webinars, singleOnly = false)
                    )
                }
            )
        }

        items(webinars, key = { "edu_${it.id}" }) { webinar ->
            PrintableDocumentCard(
                icon = Icons.Default.Description,
                title = webinar.title,
                subtitle = "${webinar.category} • ${webinar.durationMinutes} min • ${webinar.accreditingBody}",
                badgeText = if (webinar.isCompleted) "Completed • ${webinar.ceuCredits} CEU" else "${webinar.ceuCredits} CEU • Due ${webinar.dueDate}",
                accentColor = ComplianceSafeGreen,
                testTag = "print_webinar_${webinar.id}",
                onPrint = {
                    triggerPrint(
                        webinar.title.take(40),
                        DietaryPrintHelper.buildEducationPacketHtml(printMeta, listOf(webinar), singleOnly = true)
                    )
                }
            )
        }
    }

    // --- SECTION 3: MANUALS, POLICIES & SOPs ---
    if (showManuals) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            DietarySectionTitle(text = "Manuals, Policies & SOPs", fontSize = 14.sp)
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.MenuBook,
                title = "Complete Manuals, Policies & SOP Binder",
                subtitle = "Table of contents plus all chapters, checklists, mandatory precautions & sign-off page.",
                badgeText = "${regulations.size} chapters",
                accentColor = DietarySalmonPink,
                primaryStyle = true,
                buttonLabel = "Print Binder",
                testTag = "print_manuals_binder_btn",
                onPrint = {
                    triggerPrint(
                        "Dietary Manuals and Policies Binder",
                        DietaryPrintHelper.buildManualsBinderHtml(printMeta, regulations)
                    )
                }
            )
        }

        item {
            PrintableDocumentCard(
                icon = Icons.Default.Gavel,
                title = "${stateInfo.stateName} Regulatory Quick-Reference",
                subtitle = "${stateInfo.agencyName} codes, holding standards & survey audit checklist.",
                badgeText = stateInfo.agencyAcronym,
                accentColor = DietaryTealAccent,
                testTag = "print_state_reference_btn",
                onPrint = {
                    triggerPrint(
                        "${stateInfo.stateName} Compliance Guide",
                        DietaryPrintHelper.buildStateQuickReferenceHtml(printMeta)
                    )
                }
            )
        }

        items(regulations, key = { "reg_${it.id}" }) { doc ->
            PrintableDocumentCard(
                icon = Icons.Default.Description,
                title = doc.title,
                subtitle = doc.summary,
                badgeText = "${doc.codeReference} • ${doc.category.displayName}",
                accentColor = DietaryTealAccent,
                testTag = "print_regulation_${doc.id}",
                onPrint = {
                    triggerPrint(
                        doc.title.take(40),
                        DietaryPrintHelper.buildSingleRegulationHtml(printMeta, doc)
                    )
                }
            )
        }
    }
}

@Composable
private fun ReportCountChip(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(0.8.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(text = label, fontSize = 10.sp, color = accent, maxLines = 1)
    }
}

@Composable
private fun PrintableDocumentCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String,
    accentColor: Color,
    testTag: String,
    primaryStyle: Boolean = false,
    buttonLabel: String = "Print",
    onPrint: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (primaryStyle) accentColor.copy(alpha = 0.6f) else CarbonSteelBorder.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = badgeText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DietaryOnFlatBlackMuted
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (primaryStyle) {
                Button(
                    onClick = onPrint,
                    colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(testTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = "Print $title",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(buttonLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                OutlinedButton(
                    onClick = onPrint,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(testTag)
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = "Print $title",
                        tint = DietaryTealAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(buttonLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}
