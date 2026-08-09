package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AssuredWorkload
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Scheme
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchemeFinderScreen(
    schemes: List<Scheme>,
    isMsme: Boolean,
    turnover: String,
    sector: String,
    yearsInOp: String,
    onMsmeChange: (Boolean) -> Unit,
    onTurnoverChange: (String) -> Unit,
    onSectorChange: (String) -> Unit,
    onYearsChange: (String) -> Unit,
    onSchemeSelect: (Scheme) -> Unit
) {
    var expandedTurnover by remember { mutableStateOf(false) }
    var expandedSector by remember { mutableStateOf(false) }
    var selectedDetailScheme by remember { mutableStateOf<Scheme?>(null) }

    val turnoverOptions = listOf(
        "Under 1 Crore",
        "1 Crore - 5 Crore",
        "Over 5 Crore"
    )

    val sectorOptions = listOf(
        "Manufacturing",
        "Services",
        "Trading"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("scheme_finder_screen"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Section
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "Scheme Eligibility Finder",
                    style = MaterialTheme.typography.headlineLarge,
                    color = LuminousPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Complete this quick questionnaire to discover financial schemes you qualify for.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceVariant
                )
            }
        }

        // Questionnaire Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Quiz,
                            contentDescription = null,
                            tint = LuminousPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Your Profile",
                            style = MaterialTheme.typography.titleLarge,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Question 1: MSME Radio Toggle
                    Text(
                        text = "Are you an MSME?",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (isMsme) LuminousPrimary else OutlineVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onMsmeChange(true) }
                                .testTag("msme_yes_radio"),
                            color = SurfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RadioButton(
                                    selected = isMsme,
                                    onClick = { onMsmeChange(true) },
                                    colors = RadioButtonDefaults.colors(selectedColor = LuminousPrimary)
                                )
                                Text(
                                    text = "Yes",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurface
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (!isMsme) LuminousPrimary else OutlineVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onMsmeChange(false) }
                                .testTag("msme_no_radio"),
                            color = SurfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RadioButton(
                                    selected = !isMsme,
                                    onClick = { onMsmeChange(false) },
                                    colors = RadioButtonDefaults.colors(selectedColor = LuminousPrimary)
                                )
                                Text(
                                    text = "No",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Question 2: Annual Turnover Dropdown
                    Text(
                        text = "Annual Turnover (INR)",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedTurnover,
                        onExpandedChange = { expandedTurnover = !expandedTurnover },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = turnover.replace("_", " "),
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("turnover_dropdown"),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTurnover)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LuminousPrimary,
                                unfocusedBorderColor = OutlineVariant,
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedTextColor = OnSurface,
                                unfocusedTextColor = OnSurface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = expandedTurnover,
                            onDismissRequest = { expandedTurnover = false },
                            modifier = Modifier.background(SurfaceContainerHigh)
                        ) {
                            turnoverOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(text = option, color = OnSurface) },
                                    onClick = {
                                        onTurnoverChange(option)
                                        expandedTurnover = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Question 3: Industry Sector
                    Text(
                        text = "Industry Sector",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedSector,
                        onExpandedChange = { expandedSector = !expandedSector },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = sector.replaceFirstChar { it.uppercase() },
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("sector_dropdown"),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSector)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LuminousPrimary,
                                unfocusedBorderColor = OutlineVariant,
                                focusedContainerColor = SurfaceContainerLow,
                                unfocusedContainerColor = SurfaceContainerLow,
                                focusedTextColor = OnSurface,
                                unfocusedTextColor = OnSurface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = expandedSector,
                            onDismissRequest = { expandedSector = false },
                            modifier = Modifier.background(SurfaceContainerHigh)
                        ) {
                            sectorOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(text = option, color = OnSurface) },
                                    onClick = {
                                        onSectorChange(option)
                                        expandedSector = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Question 4: Years in Operation
                    Text(
                        text = "Years in Operation",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = yearsInOp,
                        onValueChange = onYearsChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("years_in_operation_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminousPrimary,
                            unfocusedBorderColor = OutlineVariant,
                            focusedContainerColor = SurfaceContainerLow,
                            unfocusedContainerColor = SurfaceContainerLow,
                            focusedTextColor = OnSurface,
                            unfocusedTextColor = OnSurface
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Find Matches Button
                    Button(
                        onClick = { /* Recalculate matches */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("find_matches_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryContainer,
                            contentColor = OnPrimaryContainer
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Search, contentDescription = null)
                            Text(
                                text = "Find Matches",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Matching Schemes Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Matching Schemes (${schemes.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnSurface
                )
                Surface(
                    shape = CircleShape,
                    color = SurfaceContainerHigh
                ) {
                    Text(
                        text = "Updated Today",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Matching Schemes List
        items(schemes) { scheme ->
            SchemeCard(
                scheme = scheme,
                onCheckDetails = { selectedDetailScheme = scheme }
            )
        }

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }

    // Detail Dialog Modal
    if (selectedDetailScheme != null) {
        AlertDialog(
            onDismissRequest = { selectedDetailScheme = null },
            title = {
                Text(
                    text = selectedDetailScheme!!.code,
                    style = MaterialTheme.typography.headlineMedium,
                    color = LuminousPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = selectedDetailScheme!!.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = OnSurface
                    )
                    Divider(color = OutlineVariant)
                    Text(
                        text = "Match Level: ${selectedDetailScheme!!.matchLevel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuminousTertiary
                    )
                    Text(
                        text = "Max Guarantee / Subsidy: ${selectedDetailScheme!!.maxGuaranteeOrSubsidy}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurface
                    )
                    Text(
                        text = "Coverage / Project Cost: ${selectedDetailScheme!!.coverageOrCost}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurface
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedDetailScheme = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer)
                ) {
                    Text("Close", color = OnPrimaryContainer)
                }
            },
            containerColor = SurfaceContainerHigh
        )
    }
}

@Composable
private fun SchemeCard(
    scheme: Scheme,
    onCheckDetails: () -> Unit
) {
    val isHighMatch = scheme.matchLevel.contains("High")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = if (isHighMatch) LuminousPrimary else OutlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onCheckDetails)
            .testTag("scheme_card_${scheme.id}"),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = scheme.code,
                            style = MaterialTheme.typography.titleLarge,
                            color = OnSurface,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isHighMatch) PrimaryContainer.copy(alpha = 0.2f) else SurfaceContainerHigh,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isHighMatch) PrimaryContainer else OutlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isHighMatch) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = LuminousPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = scheme.matchLevel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isHighMatch) LuminousPrimary else OnSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = scheme.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceContainerHigh)
                        .border(1.dp, OutlineVariant, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = if (scheme.iconType == "factory") Icons.Outlined.Factory else Icons.Outlined.AssuredWorkload
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = OnSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = OutlineVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            // Details Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (scheme.code == "PMEGP") "Max Subsidy" else "Max Guarantee",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = scheme.maxGuaranteeOrSubsidy,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Text(
                        text = if (scheme.code == "PMEGP") "Project Cost" else "Coverage",
                        style = MaterialTheme.typography.labelMedium,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = scheme.coverageOrCost,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                        color = OnSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onCheckDetails,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "Check Details", style = MaterialTheme.typography.labelLarge)
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
