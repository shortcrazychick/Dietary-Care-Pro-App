package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.model.StateRegulationsRepository
import com.example.data.model.StateRegulatoryInfo
import com.example.ui.components.DietarySectionTitle
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.DietaryFlatBlackElevated
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StateJurisdictionSelectorCard(
    selectedState: StateRegulatoryInfo,
    showAllStatesDirectory: Boolean,
    onToggleAllStatesDirectory: () -> Unit,
    onSelectState: (String) -> Unit
) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    var stateDetailExpanded by remember { mutableStateOf(true) }
    val allStates = remember { StateRegulationsRepository.allStates }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DietaryTealAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .testTag("state_jurisdiction_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = DietaryTealAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        DietarySectionTitle(
                            text = "State Health Jurisdiction",
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Select your state from dropdown or browse all 50 states + DC",
                            fontSize = 10.sp,
                            color = DietaryOnFlatBlackMuted
                        )
                    }
                }

                OutlinedButton(
                    onClick = onToggleAllStatesDirectory,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("browse_all_states_btn")
                ) {
                    Text(
                        text = if (showAllStatesDirectory) "Selected State" else "All 51 States",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DietaryTealAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Material 3 Choosable State Dropdown Menu
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = "${selectedState.stateName} (${selectedState.stateCode}) — ${selectedState.agencyAcronym}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Choose State Health Agency") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                        .testTag("state_selector_dropdown")
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false },
                    modifier = Modifier.heightIn(max = 360.dp)
                ) {
                    allStates.forEach { state ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = "${state.stateName} (${state.stateCode})",
                                        fontWeight = if (state.stateCode == selectedState.stateCode) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = if (state.stateCode == selectedState.stateCode) DietaryTealAccent else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${state.agencyAcronym} • ${state.ltcDietaryRuleRef}",
                                        fontSize = 10.sp,
                                        color = DietaryOnFlatBlackMuted
                                    )
                                }
                            },
                            onClick = {
                                onSelectState(state.stateCode)
                                dropdownExpanded = false
                            },
                            modifier = Modifier.testTag("state_option_${state.stateCode}")
                        )
                    }
                }
            }

            if (!showAllStatesDirectory) {
                Spacer(modifier = Modifier.height(10.dp))
                StateRegulatoryDetailCard(
                    state = selectedState,
                    expanded = stateDetailExpanded,
                    onToggleExpanded = { stateDetailExpanded = !stateDetailExpanded }
                )
            }
        }
    }
}

@Composable
fun StateRegulatoryDetailCard(
    state: StateRegulatoryInfo,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectFromDirectory: (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(0.8.dp, CarbonSteelBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable { onToggleExpanded() }
            .testTag("state_detail_card_${state.stateCode}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .background(TranslucentTealBlue, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = state.stateCode,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${state.stateName} — ${state.agencyAcronym}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = DietarySalmonPink
                        )
                        Text(
                            text = state.agencyName,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse State Info" else "Expand State Info",
                    tint = DietaryOnFlatBlackMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Codes: ${state.ltcDietaryRuleRef} • ${state.foodSafetyCodeRef}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = DietaryTealAccent
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = state.coldHotHoldRule,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DietaryFlatBlackElevated, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = state.surveyFocusSummary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${state.agencyAcronym} Dietary Survey Checklist:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DietaryTealAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    state.auditChecklist.forEach { item ->
                        Row(
                            modifier = Modifier.padding(vertical = 2.dp),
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
                            Text(item, fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ComplianceAlertRedBg, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ComplianceAlertRed,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = state.mandatoryPrecaution,
                                fontSize = 11.sp,
                                color = Color.White,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    if (onSelectFromDirectory != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onSelectFromDirectory,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Set ${state.stateName} as Active Facility State", color = DietaryTealPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StateDirectorySearchField(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Filter all 50 states + DC (name, code, or agency)...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear State Filter")
                }
            }
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("all_states_search_input")
    )
}
