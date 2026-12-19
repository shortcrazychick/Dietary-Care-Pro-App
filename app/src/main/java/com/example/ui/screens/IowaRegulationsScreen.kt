package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IowaRegulationDoc
import com.example.data.model.RegulationCategory
import com.example.data.model.StateRegulationsRepository
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.TealHighlightPill
import com.example.ui.components.highlightWordsTealBlue
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealPrimary

@Composable
fun IowaRegulationsScreen(
    regulations: List<IowaRegulationDoc>,
    selectedStateCode: String = "IA",
    onSelectState: (String) -> Unit = {},
    isManager: Boolean = false,
    isManualEditMode: Boolean = true,
    onToggleManualEditMode: (Boolean) -> Unit = {},
    onAdminEditRegulation: (IowaRegulationDoc) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var stateDirectorySearch by remember { mutableStateOf("") }
    var showAllStatesDirectory by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<RegulationCategory?>(null) }
    var editingDoc by remember { mutableStateOf<IowaRegulationDoc?>(null) }

    val selectedState = remember(selectedStateCode) {
        StateRegulationsRepository.getStateByCode(selectedStateCode)
    }
    val allStates = remember { StateRegulationsRepository.allStates }
    val filteredStates = remember(stateDirectorySearch, allStates) {
        if (stateDirectorySearch.isBlank()) {
            allStates
        } else {
            allStates.filter {
                it.stateName.contains(stateDirectorySearch, ignoreCase = true) ||
                    it.stateCode.contains(stateDirectorySearch, ignoreCase = true) ||
                    it.agencyName.contains(stateDirectorySearch, ignoreCase = true) ||
                    it.agencyAcronym.contains(stateDirectorySearch, ignoreCase = true) ||
                    it.ltcDietaryRuleRef.contains(stateDirectorySearch, ignoreCase = true)
            }
        }
    }

    val categories = RegulationCategory.values()

    val filteredList = regulations.filter { doc ->
        val matchesCategory = selectedCategory == null || doc.category == selectedCategory
        val matchesSearch = searchQuery.isBlank() ||
            doc.title.contains(searchQuery, ignoreCase = true) ||
            doc.codeReference.contains(searchQuery, ignoreCase = true) ||
            doc.summary.contains(searchQuery, ignoreCase = true) ||
            doc.detailedText.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("regulations_manual_screen"),
        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 80.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // State Dropdown Selector + Active State Code Card
        item {
            StateJurisdictionSelectorCard(
                selectedState = selectedState,
                showAllStatesDirectory = showAllStatesDirectory,
                onToggleAllStatesDirectory = { showAllStatesDirectory = !showAllStatesDirectory },
                onSelectState = onSelectState
            )
        }

        if (showAllStatesDirectory) {
            item {
                StateDirectorySearchField(
                    query = stateDirectorySearch,
                    onQueryChange = { stateDirectorySearch = it }
                )
            }

            if (filteredStates.isEmpty()) {
                item { EmptyLogsView("No states matched '$stateDirectorySearch'.") }
            } else {
                items(filteredStates, key = { it.stateCode }) { state ->
                    var expanded by remember(state.stateCode) { mutableStateOf(false) }
                    StateRegulatoryDetailCard(
                        state = state,
                        expanded = expanded,
                        onToggleExpanded = { expanded = !expanded },
                        onSelectFromDirectory = {
                            onSelectState(state.stateCode)
                            showAllStatesDirectory = false
                        }
                    )
                }
            }
        } else {
            if (isManager) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isManualEditMode) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isManualEditMode) "Manual Edit Mode: ACTIVE" else "Manual Edit Mode: LOCKED",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isManualEditMode) {
                                        MaterialTheme.colorScheme.onTertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                Text(
                                    text = if (isManualEditMode) {
                                        "Tap 'Edit Text' on any state standard or SOP to customize facility policy."
                                    } else {
                                        "Toggle on to edit manuals directly or manage from Admin Hub."
                                    },
                                    fontSize = 10.sp,
                                    color = if (isManualEditMode) {
                                        MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Switch(
                                checked = isManualEditMode,
                                onCheckedChange = onToggleManualEditMode,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onTertiary,
                                    checkedTrackColor = MaterialTheme.colorScheme.tertiary
                                ),
                                modifier = Modifier.testTag("regulations_edit_mode_switch")
                            )
                        }
                    }
                }
            }

            // Search bar for facility manuals & SOP chapters
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search ${selectedState.agencyAcronym} codes, infection control, SOPs...") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_regulations_input")
                )
            }

            // Category Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CategoryPillChip(
                            label = "All Standards",
                            isSelected = selectedCategory == null,
                            onClick = { selectedCategory = null }
                        )
                    }
                    items(categories) { cat ->
                        val label = when (cat) {
                            RegulationCategory.IOWA_DIA_FOOD_SAFETY -> "${selectedState.agencyAcronym} Food Safety"
                            RegulationCategory.INFECTION_CONTROL -> "Infection Control"
                            RegulationCategory.ATTENDANCE_POLICY -> "Attendance Policy"
                            RegulationCategory.DIETARY_PROCEDURES_MANUAL -> "Procedures Manual"
                        }
                        CategoryPillChip(
                            label = label,
                            isSelected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }

            if (filteredList.isEmpty()) {
                item { EmptyLogsView("No regulations or manual chapters matched your search.") }
            } else {
                items(filteredList, key = { it.id }) { doc ->
                    RegulationCard(
                        doc = doc,
                        agencyLabel = selectedState.agencyAcronym,
                        searchQuery = searchQuery,
                        isManager = isManager && isManualEditMode,
                        onEdit = { editingDoc = doc }
                    )
                }
            }
        }
    }

    // Admin Edit Regulation/SOP Dialog
    editingDoc?.let { doc ->
        AdminEditRegulationDialog(
            doc = doc,
            onDismiss = { editingDoc = null },
            onSave = { updated ->
                onAdminEditRegulation(updated)
                editingDoc = null
            }
        )
    }
}

@Composable
fun RegulationCard(
    doc: IowaRegulationDoc,
    agencyLabel: String = "State Health",
    searchQuery: String = "",
    isManager: Boolean = false,
    onEdit: () -> Unit = {}
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .clickable { isExpanded = !isExpanded }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        highlightWordsTealBlue(doc.codeReference, searchQuery),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isManager) {
                        OutlinedButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("admin_edit_regulation_btn_${doc.id}"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Manual", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit Text", fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = DietaryOnFlatBlackMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = highlightWordsTealBlue(doc.title, searchQuery),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DietarySalmonPink
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = highlightWordsTealBlue(doc.summary, searchQuery),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp
            )

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            highlightWordsTealBlue(doc.detailedText, searchQuery),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    DietarySectionTitle(
                        text = "$agencyLabel Inspection Audit Checklist:",
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val checklistItems = doc.auditChecklist.split("|")
                    checklistItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = ComplianceSafeGreen,
                                modifier = Modifier
                                    .size(14.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(item.trim(), fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ComplianceAlertRedBg, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ComplianceAlertRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    "MANDATORY HEALTH PRECAUTION",
                                    color = ComplianceAlertRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                                Text(
                                    doc.mandatoryPrecautions,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminEditRegulationDialog(
    doc: IowaRegulationDoc,
    onDismiss: () -> Unit,
    onSave: (IowaRegulationDoc) -> Unit
) {
    var codeReference by remember { mutableStateOf(doc.codeReference) }
    var title by remember { mutableStateOf(doc.title) }
    var summary by remember { mutableStateOf(doc.summary) }
    var detailedText by remember { mutableStateOf(doc.detailedText) }
    var auditChecklist by remember { mutableStateOf(doc.auditChecklist) }
    var mandatoryPrecautions by remember { mutableStateOf(doc.mandatoryPrecautions) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = DietaryTealPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Policy / Manual Chapter", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Dietary Managers have full authority to customize facility policies, state health references, and procedural checklists.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                OutlinedTextField(
                    value = codeReference,
                    onValueChange = { codeReference = it },
                    label = { Text("Code / Section Reference") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_reg_code_input")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Chapter / Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_reg_title_input")
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Quick Summary") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("admin_reg_summary_input")
                )
                OutlinedTextField(
                    value = detailedText,
                    onValueChange = { detailedText = it },
                    label = { Text("Detailed Regulatory & Procedure Text") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth().testTag("admin_reg_detail_input")
                )
                OutlinedTextField(
                    value = auditChecklist,
                    onValueChange = { auditChecklist = it },
                    label = { Text("Inspection Checklist (separate with |)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("admin_reg_checklist_input")
                )
                OutlinedTextField(
                    value = mandatoryPrecautions,
                    onValueChange = { mandatoryPrecautions = it },
                    label = { Text("Mandatory Health Precautions") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("admin_reg_precaution_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        doc.copy(
                            codeReference = codeReference.trim(),
                            title = title.trim(),
                            summary = summary.trim(),
                            detailedText = detailedText.trim(),
                            auditChecklist = auditChecklist.trim(),
                            mandatoryPrecautions = mandatoryPrecautions.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                modifier = Modifier.testTag("admin_save_regulation_btn")
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CategoryPillChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    TealHighlightPill(
        label = label,
        isSelected = isSelected,
        onClick = onClick
    )
}
