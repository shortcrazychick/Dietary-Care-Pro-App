package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.CleaningFrequency
import com.example.data.model.CleaningTask
import com.example.data.model.DishMachineLog
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.OpenShift
import com.example.data.model.RegulationCategory
import com.example.data.model.SanitationLog
import com.example.data.model.ShiftRequest
import com.example.data.model.StateRegulatoryInfo
import com.example.data.model.TempLog
import com.example.data.model.UserAccount
import com.example.data.model.WebinarTraining
import com.example.data.model.WorkScheduleItem
import com.example.ui.components.normalizeWeekSchedule
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PrintDocumentContext(
    val facilityName: String,
    val preparedByName: String,
    val preparedByRole: String,
    val stateInfo: StateRegulatoryInfo
)

object DietaryPrintHelper {

    private var activeWebView: WebView? = null

    fun escapeHtml(input: String?): String {
        if (input == null) return ""
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                '&' -> sb.append("&amp;")
                '<' -> sb.append("&lt;")
                '>' -> sb.append("&gt;")
                '"' -> sb.append("&quot;")
                '\'' -> sb.append("&#39;")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun formatTimestamp(timestamp: Long): String {
        return SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()).format(Date(timestamp))
    }

    private fun formatNow(): String {
        return SimpleDateFormat("MMMM d, yyyy 'at' h:mm a", Locale.getDefault()).format(Date())
    }

    private fun wrapDocument(
        docTitle: String,
        subtitle: String,
        meta: PrintDocumentContext,
        bodyHtml: String,
        includeSignatureBlock: Boolean = true
    ): String {
        val facility = meta.facilityName.ifBlank { "Dietary Department" }
        val signatureHtml = if (includeSignatureBlock) {
            """
            <div class="sig-block">
              <div class="sig-line">Prepared / Reviewed By (Signature)</div>
              <div class="sig-line">Printed Name &amp; Title</div>
              <div class="sig-line">Date / Time</div>
            </div>
            """.trimIndent()
        } else {
            ""
        }
        return """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="UTF-8" />
          <title>${escapeHtml(docTitle)}</title>
          <style>
            @page { margin: 0.45in; }
            body {
              font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Arial, sans-serif;
              color: #1A2328;
              font-size: 10.5pt;
              line-height: 1.4;
              margin: 0;
              padding: 0;
            }
            .header {
              border-top: 5px solid #00695C;
              border-bottom: 1.5px solid #CFD8DC;
              padding: 10px 0 10px 0;
              margin-bottom: 14px;
            }
            .eyebrow {
              font-size: 8.5pt;
              font-weight: 700;
              letter-spacing: 0.08em;
              text-transform: uppercase;
              color: #00695C;
              margin-bottom: 2px;
            }
            h1 {
              font-size: 17pt;
              margin: 2px 0 4px 0;
              color: #0D1F24;
            }
            .subtitle {
              font-size: 10pt;
              color: #455A64;
              margin: 0 0 8px 0;
            }
            .meta-row {
              display: flex;
              flex-wrap: wrap;
              gap: 14px;
              font-size: 8.5pt;
              color: #37474F;
            }
            h2 {
              font-size: 12.5pt;
              color: #004D40;
              border-bottom: 1px solid #B2DFDB;
              padding-bottom: 3px;
              margin: 16px 0 8px 0;
              page-break-after: avoid;
            }
            h3 {
              font-size: 10.5pt;
              color: #102027;
              margin: 10px 0 4px 0;
              page-break-after: avoid;
            }
            .kpi-grid {
              display: flex;
              gap: 10px;
              margin: 10px 0 14px 0;
              page-break-inside: avoid;
            }
            .kpi-card {
              flex: 1;
              border: 1px solid #CFD8DC;
              border-left: 4px solid #00695C;
              padding: 8px 10px;
              background: #F7FAFA;
            }
            .kpi-card.alert { border-left-color: #C62828; background: #FFF8F8; }
            .kpi-value { font-size: 16pt; font-weight: 700; color: #0D1F24; }
            .kpi-label { font-size: 8pt; text-transform: uppercase; color: #546E7A; letter-spacing: 0.04em; }
            table {
              width: 100%;
              border-collapse: collapse;
              margin: 8px 0 12px 0;
              font-size: 8.8pt;
            }
            th {
              background: #004D40;
              color: #FFFFFF;
              text-align: left;
              padding: 6px 7px;
              font-weight: 600;
              border: 1px solid #004D40;
            }
            td {
              padding: 5.5px 7px;
              border: 1px solid #CFD8DC;
              vertical-align: top;
            }
            tr:nth-child(even) td { background: #F8FAFB; }
            tr { page-break-inside: avoid; }
            .badge-ok {
              display: inline-block;
              padding: 1px 6px;
              border-radius: 4px;
              font-size: 7.5pt;
              font-weight: 700;
              background: #E8F5E9;
              color: #1B5E20;
              border: 1px solid #A5D6A7;
            }
            .badge-bad {
              display: inline-block;
              padding: 1px 6px;
              border-radius: 4px;
              font-size: 7.5pt;
              font-weight: 700;
              background: #FFEBEE;
              color: #B71C1C;
              border: 1px solid #EF9A9A;
            }
            .badge-neutral {
              display: inline-block;
              padding: 1px 6px;
              border-radius: 4px;
              font-size: 7.5pt;
              font-weight: 700;
              background: #ECEFF1;
              color: #37474F;
              border: 1px solid #B0BEC5;
            }
            .box {
              border: 1px solid #CFD8DC;
              background: #F7FAFA;
              padding: 9px 11px;
              margin: 8px 0;
              page-break-inside: avoid;
            }
            .box.warn {
              border-left: 4px solid #C62828;
              background: #FFF8F8;
            }
            .chapter {
              page-break-inside: avoid;
              margin-bottom: 16px;
            }
            .page-break { page-break-after: always; }
            ul.checklist {
              list-style: none;
              padding-left: 0;
              margin: 6px 0;
            }
            ul.checklist li {
              margin: 3px 0;
              padding-left: 18px;
              position: relative;
            }
            ul.checklist li::before {
              content: "☐";
              position: absolute;
              left: 0;
              top: 0;
              font-size: 11pt;
              color: #004D40;
            }
            .sig-block {
              display: flex;
              gap: 18px;
              margin-top: 26px;
              page-break-inside: avoid;
            }
            .sig-line {
              flex: 1;
              border-top: 1px solid #37474F;
              padding-top: 4px;
              font-size: 8pt;
              color: #546E7A;
            }
            .empty-note {
              padding: 10px;
              border: 1px dashed #B0BEC5;
              color: #546E7A;
              font-style: italic;
              background: #FAFAFA;
            }
            .footer {
              margin-top: 18px;
              border-top: 1px solid #CFD8DC;
              padding-top: 6px;
              font-size: 7.5pt;
              color: #607D8B;
            }
          </style>
        </head>
        <body>
          <div class="header">
            <div class="eyebrow">${escapeHtml(facility)} &bull; ${escapeHtml(meta.stateInfo.stateName)} (${escapeHtml(meta.stateInfo.agencyAcronym)})</div>
            <h1>${escapeHtml(docTitle)}</h1>
            <p class="subtitle">${escapeHtml(subtitle)}</p>
            <div class="meta-row">
              <span><strong>Prepared By:</strong> ${escapeHtml(meta.preparedByName)} (${escapeHtml(meta.preparedByRole)})</span>
              <span><strong>Generated:</strong> ${escapeHtml(formatNow())}</span>
              <span><strong>Agency:</strong> ${escapeHtml(meta.stateInfo.agencyName)}</span>
            </div>
          </div>
          $bodyHtml
          $signatureHtml
          <div class="footer">
            DietaryCare Pro &bull; Official Department Printable Record &bull; Retain according to facility &amp; ${escapeHtml(meta.stateInfo.agencyAcronym)} record-retention policies.
          </div>
        </body>
        </html>
        """.trimIndent()
    }

    fun printHtmlDocument(
        context: Context,
        jobName: String,
        htmlContent: String,
        onStarted: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                onError("Printing service is unavailable on this device.")
                return
            }
            val webView = WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
            }
            activeWebView = webView
            webView.webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = true

                override fun onPageFinished(view: WebView?, url: String?) {
                    try {
                        val safeJobName = jobName.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifBlank { "DietaryCare Document" }
                        val adapter = (view ?: webView).createPrintDocumentAdapter(safeJobName)
                        val attributes = PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.NA_LETTER)
                            .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                            .build()
                        printManager.print(safeJobName, adapter, attributes)
                        onStarted()
                    } catch (e: Exception) {
                        activeWebView = null
                        onError("Unable to open print preview: ${e.message ?: "unknown error"}")
                    }
                }
            }
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
        } catch (e: Exception) {
            activeWebView = null
            onError("Printing failed to initialize: ${e.message ?: "unknown error"}")
        }
    }

    // --- 1. Compliance Audit Summary ---
    fun buildComplianceAuditHtml(
        meta: PrintDocumentContext,
        tempLogs: List<TempLog>,
        sanitationLogs: List<SanitationLog>,
        dishMachineLogs: List<DishMachineLog>,
        cleaningTasks: List<CleaningTask>,
        shiftRequests: List<ShiftRequest>
    ): String {
        val tempAlerts = tempLogs.filter { it.isOutOfRange }
        val ppmAlerts = sanitationLogs.filter { !it.isCompliant }
        val dishAlerts = dishMachineLogs.filter { !it.isCompliant }
        val totalLogs = tempLogs.size + sanitationLogs.size + dishMachineLogs.size
        val compliantLogs = (tempLogs.size - tempAlerts.size) +
            (sanitationLogs.size - ppmAlerts.size) +
            (dishMachineLogs.size - dishAlerts.size)
        val compliancePct = if (totalLogs > 0) (compliantLogs * 100) / totalLogs else 100
        val completedTasks = cleaningTasks.count { it.isCompleted }
        val signedOffTasks = cleaningTasks.count { it.managerSignOff }
        val pendingRequests = shiftRequests.count { it.status.name == "PENDING" }

        val alertsBody = buildString {
            if (tempAlerts.isEmpty() && ppmAlerts.isEmpty() && dishAlerts.isEmpty()) {
                append("""<div class="empty-note">No out-of-range temperature, sanitation PPM, or dish machine alerts recorded.</div>""")
            } else {
                append("""<table><thead><tr><th>Category</th><th>Equipment / Station</th><th>Reading</th><th>Recorded</th><th>Corrective Action</th></tr></thead><tbody>""")
                tempAlerts.forEach { log ->
                    append("<tr><td>Temp Alert</td><td>${escapeHtml(log.itemOrUnitName)}</td><td>${log.temperatureF}°F</td><td>${escapeHtml(formatTimestamp(log.timestamp))}</td><td>${escapeHtml(log.correctiveAction ?: "Action required")}</td></tr>")
                }
                ppmAlerts.forEach { log ->
                    append("<tr><td>PPM Alert</td><td>${escapeHtml(log.stationLocation)} (${escapeHtml(log.sanitizerType)})</td><td>${log.ppmLevel} PPM</td><td>${escapeHtml(formatTimestamp(log.timestamp))}</td><td>${escapeHtml(log.correctiveAction ?: "Action required")}</td></tr>")
                }
                dishAlerts.forEach { log ->
                    append("<tr><td>Dish Failure</td><td>${escapeHtml(log.machineType)}</td><td>Wash ${log.washTempF}°F / Rinse ${log.rinseTempF}°F</td><td>${escapeHtml(formatTimestamp(log.timestamp))}</td><td>${escapeHtml(log.correctiveAction ?: "Service / retest required")}</td></tr>")
                }
                append("</tbody></table>")
            }
        }

        val body = """
          <div class="kpi-grid">
            <div class="kpi-card"><div class="kpi-value">$compliancePct%</div><div class="kpi-label">Overall Compliance</div></div>
            <div class="kpi-card ${if (tempAlerts.isNotEmpty()) "alert" else ""}"><div class="kpi-value">${tempAlerts.size}</div><div class="kpi-label">Temp Alerts (${tempLogs.size} total)</div></div>
            <div class="kpi-card ${if (ppmAlerts.isNotEmpty()) "alert" else ""}"><div class="kpi-value">${ppmAlerts.size}</div><div class="kpi-label">PPM Violations (${sanitationLogs.size} total)</div></div>
            <div class="kpi-card ${if (dishAlerts.isNotEmpty()) "alert" else ""}"><div class="kpi-value">${dishAlerts.size}</div><div class="kpi-label">Dish Failures (${dishMachineLogs.size} total)</div></div>
          </div>
          <h2>Department Readiness Snapshot</h2>
          <table>
            <thead><tr><th>Area</th><th>Metric</th><th>Current Status</th></tr></thead>
            <tbody>
              <tr><td>Food Safety Codes</td><td>${escapeHtml(meta.stateInfo.foodSafetyCodeRef)}</td><td>${escapeHtml(meta.stateInfo.coldHotHoldRule)}</td></tr>
              <tr><td>LTC Dietary Rule</td><td>${escapeHtml(meta.stateInfo.ltcDietaryRuleRef)}</td><td>Active Monitoring</td></tr>
              <tr><td>Cleaning Checklist</td><td>$completedTasks of ${cleaningTasks.size} completed</td><td>$signedOffTasks manager sign-offs</td></tr>
              <tr><td>Shift &amp; PTO Requests</td><td>${shiftRequests.size} total requests</td><td>$pendingRequests pending review</td></tr>
            </tbody>
          </table>
          <h2>Exceptions &amp; Corrective Actions</h2>
          $alertsBody
        """.trimIndent()

        return wrapDocument(
            docTitle = "Compliance Audit Summary Report",
            subtitle = "Executive QA & ${meta.stateInfo.agencyAcronym} survey readiness packet",
            meta = meta,
            bodyHtml = body
        )
    }

    // --- 2. Temperature & Cold Storage Logs ---
    fun buildTemperatureReportHtml(meta: PrintDocumentContext, tempLogs: List<TempLog>): String {
        val rows = if (tempLogs.isEmpty()) {
            """<div class="empty-note">No temperature logs have been recorded yet.</div>"""
        } else {
            buildString {
                append("""<table><thead><tr><th>Date / Time</th><th>Type</th><th>Equipment / Food Item</th><th>Temp (°F)</th><th>Safe Range</th><th>Meal / Period</th><th>Staff</th><th>Status / Corrective Action</th></tr></thead><tbody>""")
                tempLogs.sortedByDescending { it.timestamp }.forEach { log ->
                    val range = buildString {
                        if (log.safeMinF != null) append("≥${log.safeMinF}°F")
                        if (log.safeMinF != null && log.safeMaxF != null) append(" – ")
                        if (log.safeMaxF != null) append("≤${log.safeMaxF}°F")
                        if (isEmpty()) append("—")
                    }
                    val badge = if (!log.isOutOfRange) """<span class="badge-ok">PASS</span>""" else """<span class="badge-bad">ALERT</span>"""
                    val action = log.correctiveAction?.takeIf { it.isNotBlank() }?.let { "<br/><em>${escapeHtml(it)}</em>" } ?: ""
                    append(
                        "<tr>" +
                            "<td>${escapeHtml(formatTimestamp(log.timestamp))}</td>" +
                            "<td>${escapeHtml(log.logType.name.replace('_', ' '))}</td>" +
                            "<td><strong>${escapeHtml(log.itemOrUnitName)}</strong></td>" +
                            "<td><strong>${log.temperatureF}°F</strong></td>" +
                            "<td>$range</td>" +
                            "<td>${escapeHtml(log.mealOrShiftPeriod)}</td>" +
                            "<td>${escapeHtml(log.loggedByStaffName)}</td>" +
                            "<td>$badge$action</td>" +
                            "</tr>"
                    )
                }
                append("</tbody></table>")
            }
        }
        return wrapDocument(
            docTitle = "Temperature & Cold Storage Log Report",
            subtitle = "Coolers, freezers, cooking CCP, hot holding, and cold holding verification records",
            meta = meta,
            bodyHtml = "<div class=\"box\"><strong>${escapeHtml(meta.stateInfo.agencyAcronym)} Holding Standard:</strong> ${escapeHtml(meta.stateInfo.coldHotHoldRule)}</div>$rows"
        )
    }

    // --- 3. Dish Machine Sanitizing Logs ---
    fun buildDishMachineReportHtml(meta: PrintDocumentContext, dishMachineLogs: List<DishMachineLog>): String {
        val rows = if (dishMachineLogs.isEmpty()) {
            """<div class="empty-note">No dish machine cycles have been recorded yet.</div>"""
        } else {
            buildString {
                append("""<table><thead><tr><th>Date / Time</th><th>Machine / Type</th><th>Meal Run</th><th>Wash (°F)</th><th>Rinse (°F)</th><th>PSI</th><th>Thermo-Label</th><th>Operator</th><th>Status / Action</th></tr></thead><tbody>""")
                dishMachineLogs.sortedByDescending { it.timestamp }.forEach { log ->
                    val badge = if (log.isCompliant) """<span class="badge-ok">PASS</span>""" else """<span class="badge-bad">FAIL</span>"""
                    val action = log.correctiveAction?.takeIf { it.isNotBlank() }?.let { "<br/><em>${escapeHtml(it)}</em>" } ?: ""
                    append(
                        "<tr>" +
                            "<td>${escapeHtml(formatTimestamp(log.timestamp))}</td>" +
                            "<td>${escapeHtml(log.machineType)}</td>" +
                            "<td>${escapeHtml(log.mealService)}</td>" +
                            "<td>${log.washTempF}°F</td>" +
                            "<td>${log.rinseTempF}°F</td>" +
                            "<td>${log.pressurePsi}</td>" +
                            "<td>${if (log.thermoLabelPassed) "YES" else "NO"}</td>" +
                            "<td>${escapeHtml(log.loggedByStaffName)}</td>" +
                            "<td>$badge$action</td>" +
                            "</tr>"
                    )
                }
                append("</tbody></table>")
            }
        }
        return wrapDocument(
            docTitle = "Dish Machine Sanitizing Log Report",
            subtitle = "Commercial warewasher wash/rinse temperatures, pressure, and thermal verification strips",
            meta = meta,
            bodyHtml = rows
        )
    }

    // --- 4. Sanitation PPM Logs ---
    fun buildSanitationReportHtml(meta: PrintDocumentContext, sanitationLogs: List<SanitationLog>): String {
        val rows = if (sanitationLogs.isEmpty()) {
            """<div class="empty-note">No sanitation PPM test strip logs have been recorded yet.</div>"""
        } else {
            buildString {
                append("""<table><thead><tr><th>Date / Time</th><th>Station</th><th>Sanitizer</th><th>PPM Reading</th><th>Target Range</th><th>Water (°F)</th><th>Staff</th><th>Status / Action</th></tr></thead><tbody>""")
                sanitationLogs.sortedByDescending { it.timestamp }.forEach { log ->
                    val badge = if (log.isCompliant) """<span class="badge-ok">PASS</span>""" else """<span class="badge-bad">FAIL</span>"""
                    val action = log.correctiveAction?.takeIf { it.isNotBlank() }?.let { "<br/><em>${escapeHtml(it)}</em>" } ?: ""
                    append(
                        "<tr>" +
                            "<td>${escapeHtml(formatTimestamp(log.timestamp))}</td>" +
                            "<td><strong>${escapeHtml(log.stationLocation)}</strong></td>" +
                            "<td>${escapeHtml(log.sanitizerType)}</td>" +
                            "<td><strong>${log.ppmLevel} PPM</strong></td>" +
                            "<td>${log.targetMinPpm}–${log.targetMaxPpm} PPM</td>" +
                            "<td>${log.waterTempF}°F</td>" +
                            "<td>${escapeHtml(log.loggedByStaffName)}</td>" +
                            "<td>$badge$action</td>" +
                            "</tr>"
                    )
                }
                append("</tbody></table>")
            }
        }
        return wrapDocument(
            docTitle = "Sanitation PPM Verification Report",
            subtitle = "Chemical sanitizer concentration strip tests for sinks, buckets, and prep stations",
            meta = meta,
            bodyHtml = """<div class="box"><strong>Standard Reference Ranges:</strong> Quaternary Ammonium (Quat): 200–400 PPM (water ≥ 75°F) &bull; Chlorine (Bleach): 50–100 PPM (water 75°F–100°F).</div>$rows"""
        )
    }

    // --- 5. Cleaning Schedule & Sign-Off Sheet ---
    fun buildCleaningScheduleReportHtml(
        meta: PrintDocumentContext,
        tasks: List<CleaningTask>,
        users: List<UserAccount>
    ): String {
        val userLookup = users.associateBy({ it.id }, { it.name })
        val body = if (tasks.isEmpty()) {
            """<div class="empty-note">No cleaning tasks are currently configured.</div>"""
        } else {
            buildString {
                CleaningFrequency.values().forEach { freq ->
                    val group = tasks.filter { it.frequency == freq }
                    if (group.isNotEmpty()) {
                        append("<h2>${escapeHtml(freq.name.replace('_', ' '))} Cleaning Tasks (${group.size})</h2>")
                        append("""<table><thead><tr><th>Done</th><th>Task &amp; Area</th><th>Chemical</th><th>Procedure Summary</th><th>Assigned / Completed By</th><th>Mgr Sign-Off</th></tr></thead><tbody>""")
                        group.forEach { task ->
                            val assignee = task.assignedEmployeeId?.let { userLookup[it] } ?: "Unassigned"
                            val completedInfo = if (task.isCompleted) {
                                "Done by ${escapeHtml(task.completedByStaffName ?: "Staff")}" +
                                    (task.completedAt?.let { "<br/>${escapeHtml(formatTimestamp(it))}" } ?: "")
                            } else {
                                "Assigned: ${escapeHtml(assignee)}"
                            }
                            val signOff = if (task.managerSignOff) {
                                """<span class="badge-ok">SIGNED</span><br/>${escapeHtml(task.managerSignOffBy ?: "")}"""
                            } else {
                                "________"
                            }
                            append(
                                "<tr>" +
                                    "<td style='text-align:center;font-size:12pt;'>${if (task.isCompleted) "☑" else "☐"}</td>" +
                                    "<td><strong>${escapeHtml(task.taskName)}</strong><br/><span style='color:#546E7A;'>${escapeHtml(task.area)}</span></td>" +
                                    "<td>${escapeHtml(task.chemicalUsed)}</td>" +
                                    "<td>${escapeHtml(task.procedureSummary)}</td>" +
                                    "<td>$completedInfo</td>" +
                                    "<td>$signOff</td>" +
                                    "</tr>"
                            )
                        }
                        append("</tbody></table>")
                    }
                }
            }
        }
        return wrapDocument(
            docTitle = "Cleaning Schedule & Sign-Off Sheet",
            subtitle = "Master sanitation & deep-cleaning checklist with staff initials and manager verification",
            meta = meta,
            bodyHtml = body
        )
    }

    // --- 6. Staff Master Work Schedule ---
    fun buildWorkSchedulesReportHtml(
        meta: PrintDocumentContext,
        users: List<UserAccount>,
        workSchedules: Map<String, List<WorkScheduleItem>>
    ): String {
        val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val body = if (users.isEmpty()) {
            """<div class="empty-note">No staff members found in the roster.</div>"""
        } else {
            buildString {
                append("""<table><thead><tr><th>Staff Member</th>""")
                dayLabels.forEach { append("<th>$it</th>") }
                append("</tr></thead><tbody>")
                users.forEach { user ->
                    val week = normalizeWeekSchedule(workSchedules[user.id])
                    append("<tr><td><strong>${escapeHtml(user.name)}</strong><br/><span style='font-size:7.5pt;color:#546E7A;'>${escapeHtml(user.title)}</span></td>")
                    week.forEach { item ->
                        if (item.isOff) {
                            append("<td style='text-align:center;color:#78909C;'><em>OFF</em></td>")
                        } else {
                            append("<td><strong>${escapeHtml(item.shiftTime)}</strong><br/><span style='font-size:7.2pt;color:#455A64;'>${escapeHtml(item.stationArea)}</span></td>")
                        }
                    }
                    append("</tr>")
                }
                append("</tbody></table>")
            }
        }
        return wrapDocument(
            docTitle = "Master Staff Work Schedule",
            subtitle = "Weekly 7-day shift coverage and station assignments",
            meta = meta,
            bodyHtml = body
        )
    }

    // --- 7. Shift & Time-Off Requests Report ---
    fun buildShiftRequestsReportHtml(
        meta: PrintDocumentContext,
        requests: List<ShiftRequest>,
        openShifts: List<OpenShift>
    ): String {
        val reqHtml = if (requests.isEmpty()) {
            """<div class="empty-note">No shift pickup or time-off requests currently on file.</div>"""
        } else {
            buildString {
                append("""<table><thead><tr><th>Staff Member</th><th>Type</th><th>Date</th><th>Shift Details</th><th>Reason</th><th>Status</th><th>Manager Notes</th></tr></thead><tbody>""")
                requests.sortedByDescending { it.createdAt }.forEach { req ->
                    val badgeClass = when (req.status.name) {
                        "APPROVED" -> "badge-ok"
                        "DENIED" -> "badge-bad"
                        else -> "badge-neutral"
                    }
                    append(
                        "<tr>" +
                            "<td><strong>${escapeHtml(req.staffName)}</strong><br/><span style='font-size:7.5pt;color:#546E7A;'>${escapeHtml(req.staffRoleTitle)}</span></td>" +
                            "<td>${escapeHtml(req.requestType.name.replace('_', ' '))}</td>" +
                            "<td>${escapeHtml(req.targetDate)}</td>" +
                            "<td>${escapeHtml(req.shiftDetails)}</td>" +
                            "<td>${escapeHtml(req.reasonOrNotes)}</td>" +
                            "<td><span class='$badgeClass'>${escapeHtml(req.status.name)}</span></td>" +
                            "<td>${escapeHtml(req.managerNotes ?: "—")}</td>" +
                            "</tr>"
                    )
                }
                append("</tbody></table>")
            }
        }

        val openHtml = if (openShifts.isEmpty()) {
            """<div class="empty-note">No open shifts are currently posted.</div>"""
        } else {
            buildString {
                append("""<table><thead><tr><th>Role</th><th>Date</th><th>Hours</th><th>Station</th><th>Urgency / Incentive</th><th>Status</th></tr></thead><tbody>""")
                openShifts.forEach { shift ->
                    val statusText = if (shift.isClaimed) "Claimed by ${escapeHtml(shift.claimedByStaffName ?: "Staff")}" else "OPEN"
                    val urgency = listOfNotNull(shift.urgency, shift.incentiveBonus).joinToString(" • ")
                    append(
                        "<tr>" +
                            "<td><strong>${escapeHtml(shift.roleTitle)}</strong></td>" +
                            "<td>${escapeHtml(shift.date)}</td>" +
                            "<td>${escapeHtml(shift.hours)}</td>" +
                            "<td>${escapeHtml(shift.station)}</td>" +
                            "<td>${escapeHtml(urgency)}</td>" +
                            "<td>$statusText</td>" +
                            "</tr>"
                    )
                }
                append("</tbody></table>")
            }
        }

        return wrapDocument(
            docTitle = "Shift & Time-Off Requests Report",
            subtitle = "Submitted staff requests, approvals, and posted open shift coverage",
            meta = meta,
            bodyHtml = "<h2>Time-Off &amp; Shift Requests (${requests.size})</h2>$reqHtml<h2>Open Shifts Board (${openShifts.size})</h2>$openHtml"
        )
    }

    // --- 8. Education & Training Materials ---
    fun buildEducationPacketHtml(
        meta: PrintDocumentContext,
        webinars: List<WebinarTraining>,
        singleOnly: Boolean = false
    ): String {
        val totalCeu = webinars.sumOf { it.ceuCredits }
        val completedCount = webinars.count { it.isCompleted }
        val docTitle = if (singleOnly && webinars.size == 1) {
            webinars.first().title
        } else {
            "Staff Education & CEU Training Packet"
        }
        val subtitle = if (singleOnly && webinars.size == 1) {
            "${webinars.first().category} • ${webinars.first().ceuCredits} CEU Credits"
        } else {
            "$completedCount of ${webinars.size} completed • ${String.format(Locale.US, "%.1f", totalCeu)} total CEU credits"
        }

        val body = if (webinars.isEmpty()) {
            """<div class="empty-note">No education or webinar materials are currently loaded.</div>"""
        } else {
            buildString {
                webinars.forEachIndexed { idx, w ->
                    val statusBadge = if (w.isCompleted) """<span class="badge-ok">COMPLETED</span>""" else """<span class="badge-neutral">PENDING</span>"""
                    val topics = w.keyTopics.joinToString("") { "<li>${escapeHtml(it)}</li>" }
                    append(
                        """
                        <div class="chapter">
                          <h2>${escapeHtml(w.title)} $statusBadge</h2>
                          <div class="box">
                            <strong>Category:</strong> ${escapeHtml(w.category)} &nbsp;|&nbsp;
                            <strong>Accrediting Body:</strong> ${escapeHtml(w.accreditingBody)} &nbsp;|&nbsp;
                            <strong>Duration:</strong> ${w.durationMinutes} min &nbsp;|&nbsp;
                            <strong>CEUs:</strong> ${w.ceuCredits} &nbsp;|&nbsp;
                            <strong>Due:</strong> ${escapeHtml(w.dueDate)}
                            ${if (!w.certificateNumber.isNullOrBlank()) "<br/><strong>Certificate #:</strong> ${escapeHtml(w.certificateNumber)} (${escapeHtml(w.completionDate ?: "")})" else ""}
                          </div>
                          <p>${escapeHtml(w.description)}</p>
                          <h3>Key Learning Topics</h3>
                          <ul class="checklist">$topics</ul>
                        </div>
                        """.trimIndent()
                    )
                    if (!singleOnly && idx < webinars.lastIndex && (idx + 1) % 2 == 0) {
                        append("""<div class="page-break"></div>""")
                    }
                }
            }
        }
        return wrapDocument(
            docTitle = docTitle,
            subtitle = subtitle,
            meta = meta,
            bodyHtml = body
        )
    }

    // --- 9. Manuals, Policies & SOPs ---
    private fun renderRegulationChapter(doc: IowaRegulationDoc): String {
        val checklistItems = doc.auditChecklist
            .split("|", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("") { "<li>${escapeHtml(it)}</li>" }

        val paragraphs = doc.detailedText
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("") { "<p>${escapeHtml(it)}</p>" }

        return """
        <div class="chapter">
          <h2>${escapeHtml(doc.title)}</h2>
          <div class="box">
            <strong>Category:</strong> ${escapeHtml(doc.category.displayName)} &nbsp;|&nbsp;
            <strong>Code Reference:</strong> ${escapeHtml(doc.codeReference)}
          </div>
          <p><strong>Summary:</strong> ${escapeHtml(doc.summary)}</p>
          <h3>Detailed Policy / Procedure</h3>
          $paragraphs
          <h3>Audit &amp; Verification Checklist</h3>
          <ul class="checklist">$checklistItems</ul>
          <div class="box warn">
            <strong>Mandatory Precautions:</strong> ${escapeHtml(doc.mandatoryPrecautions)}
          </div>
        </div>
        """.trimIndent()
    }

    fun buildSingleRegulationHtml(meta: PrintDocumentContext, doc: IowaRegulationDoc): String {
        return wrapDocument(
            docTitle = doc.title,
            subtitle = "${doc.category.displayName} • ${doc.codeReference}",
            meta = meta,
            bodyHtml = renderRegulationChapter(doc)
        )
    }

    fun buildManualsBinderHtml(meta: PrintDocumentContext, regulations: List<IowaRegulationDoc>): String {
        val body = if (regulations.isEmpty()) {
            """<div class="empty-note">No manuals, policies, or SOP chapters are currently available.</div>"""
        } else {
            buildString {
                append("""<div class="box"><h3>Table of Contents (${regulations.size} Chapters)</h3><ol>""")
                regulations.forEach { doc ->
                    append("<li><strong>${escapeHtml(doc.title)}</strong> — ${escapeHtml(doc.codeReference)} <em>(${escapeHtml(doc.category.displayName)})</em></li>")
                }
                append("</ol></div>")
                RegulationCategory.values().forEach { category ->
                    val group = regulations.filter { it.category == category }
                    if (group.isNotEmpty()) {
                        append("<h1>${escapeHtml(category.displayName)}</h1>")
                        group.forEachIndexed { idx, doc ->
                            append(renderRegulationChapter(doc))
                            if (idx < group.lastIndex) {
                                append("""<div class="page-break"></div>""")
                            }
                        }
                        append("""<div class="page-break"></div>""")
                    }
                }
            }
        }
        return wrapDocument(
            docTitle = "Department Manuals, Policies & SOP Binder",
            subtitle = "Complete printable compliance reference for staff training & ${meta.stateInfo.agencyAcronym} inspection",
            meta = meta,
            bodyHtml = body
        )
    }

    // --- 10. State Regulatory Quick-Reference Guide ---
    fun buildStateQuickReferenceHtml(meta: PrintDocumentContext): String {
        val info = meta.stateInfo
        val checklistHtml = info.auditChecklist.joinToString("") { "<li>${escapeHtml(it)}</li>" }
        val body = """
          <table>
            <tbody>
              <tr><th style="width:28%;">State</th><td><strong>${escapeHtml(info.stateName)} (${escapeHtml(info.stateCode)})</strong></td></tr>
              <tr><th>Regulatory Agency</th><td>${escapeHtml(info.agencyName)} (${escapeHtml(info.agencyAcronym)})</td></tr>
              <tr><th>Food Safety Code</th><td>${escapeHtml(info.foodSafetyCodeRef)}</td></tr>
              <tr><th>LTC Dietary Rule</th><td>${escapeHtml(info.ltcDietaryRuleRef)}</td></tr>
              <tr><th>Cold / Hot Holding Rule</th><td><strong>${escapeHtml(info.coldHotHoldRule)}</strong></td></tr>
            </tbody>
          </table>
          <h2>Survey Focus Summary</h2>
          <p>${escapeHtml(info.surveyFocusSummary)}</p>
          <h2>${escapeHtml(info.agencyAcronym)} Audit Checklist</h2>
          <ul class="checklist">$checklistHtml</ul>
          <div class="box warn">
            <strong>Mandatory Precaution:</strong> ${escapeHtml(info.mandatoryPrecaution)}
          </div>
        """.trimIndent()
        return wrapDocument(
            docTitle = "${info.stateName} Dietary Compliance Quick-Reference",
            subtitle = "${info.agencyAcronym} survey guide and holding-temperature standards",
            meta = meta,
            bodyHtml = body
        )
    }
}
