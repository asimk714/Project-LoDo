package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewIntentScreen(
    onCreateIntent: (String, String, Double, Int, String) -> Unit,
    onSaveDraft: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var loanAmountText by remember { mutableStateOf("500000") }
    var selectedPurpose by remember { mutableStateOf("Equipment Financing") }
    var tenureMonths by remember { mutableFloatStateOf(36f) }
    var descriptionText by remember { mutableStateOf("") }
    var expandedPurposeDropdown by remember { mutableStateOf(false) }

    val purposeOptions = listOf(
        "Equipment Financing",
        "Working Capital",
        "Commercial Real Estate",
        "Business Expansion"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("new_intent_screen"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title & Description
        item {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "New Credit Intent",
                    style = MaterialTheme.typography.headlineLarge,
                    color = LuminousPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Initialize a new loan request for marketplace auction.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = OnSurfaceVariant
                )
            }
        }

        // Stepper Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepCircle(stepNumber = 1, label = "Details", isActive = step == 1, isCompleted = step > 1)
                Divider(
                    color = if (step > 1) LuminousPrimary else OutlineVariant,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    thickness = 2.dp
                )
                StepCircle(stepNumber = 2, label = "Collateral", isActive = step == 2, isCompleted = step > 2)
                Divider(
                    color = if (step > 2) LuminousPrimary else OutlineVariant,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    thickness = 2.dp
                )
                StepCircle(stepNumber = 3, label = "Review", isActive = step == 3, isCompleted = false)
            }
        }

        // Form Container Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Loan Parameters",
                        style = MaterialTheme.typography.headlineMedium,
                        color = LuminousPrimary
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = OutlineVariant, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Field 1: Requested Amount
                    Text(
                        text = "Requested Amount (USD)",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuminousPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = loanAmountText,
                        onValueChange = { loanAmountText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loan_amount_input"),
                        leadingIcon = {
                            Text(
                                text = "$",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurfaceVariant
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminousPrimary,
                            unfocusedBorderColor = OutlineVariant,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedTextColor = LuminousPrimary,
                            unfocusedTextColor = OnSurface
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Minimum intent amount is $100,000.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = OnSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Field 2: Primary Purpose Dropdown
                    Text(
                        text = "Primary Purpose",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuminousPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    ExposedDropdownMenuBox(
                        expanded = expandedPurposeDropdown,
                        onExpandedChange = { expandedPurposeDropdown = !expandedPurposeDropdown },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedPurpose,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                                .testTag("loan_purpose_dropdown"),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedPurposeDropdown)
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LuminousPrimary,
                                unfocusedBorderColor = OutlineVariant,
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface,
                                focusedTextColor = LuminousPrimary,
                                unfocusedTextColor = OnSurface
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )

                        ExposedDropdownMenu(
                            expanded = expandedPurposeDropdown,
                            onDismissRequest = { expandedPurposeDropdown = false },
                            modifier = Modifier.background(SurfaceContainerHigh)
                        ) {
                            purposeOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(text = option, color = OnSurface) },
                                    onClick = {
                                        selectedPurpose = option
                                        expandedPurposeDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Field 3: Tenure Slider
                    Text(
                        text = "Desired Tenure (Months)",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuminousPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Slider(
                            value = tenureMonths,
                            onValueChange = { tenureMonths = it },
                            valueRange = 12f..120f,
                            steps = 9,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tenure_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = LuminousPrimary,
                                activeTrackColor = LuminousPrimary,
                                inactiveTrackColor = OutlineVariant
                            )
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Text(
                                text = "${tenureMonths.toInt()} Months",
                                style = MaterialTheme.typography.labelLarge,
                                color = LuminousPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Field 4: Description
                    Text(
                        text = "Brief Description (Optional)",
                        style = MaterialTheme.typography.labelLarge,
                        color = LuminousPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = descriptionText,
                        onValueChange = { descriptionText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("loan_description_input"),
                        placeholder = {
                            Text(
                                text = "Provide any high-level context for the lenders...",
                                color = Outline
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminousPrimary,
                            unfocusedBorderColor = OutlineVariant,
                            focusedContainerColor = DarkSurface,
                            unfocusedContainerColor = DarkSurface,
                            focusedTextColor = LuminousPrimary,
                            unfocusedTextColor = OnSurface
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                    Divider(color = OutlineVariant, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onSaveDraft,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = OnSurfaceVariant),
                            modifier = Modifier.testTag("save_draft_button")
                        ) {
                            Text(text = "Save Draft", style = MaterialTheme.typography.labelLarge)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = {
                                val amount = loanAmountText.toDoubleOrNull() ?: 500000.0
                                onCreateIntent(
                                    selectedPurpose, // Title / category
                                    selectedPurpose,
                                    amount,
                                    tenureMonths.toInt(),
                                    descriptionText
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryContainer,
                                contentColor = OnPrimaryContainer
                            ),
                            modifier = Modifier.testTag("submit_intent_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Next Step",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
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

        item {
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
private fun StepCircle(
    stepNumber: Int,
    label: String,
    isActive: Boolean,
    isCompleted: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (isActive || isCompleted) LuminousPrimary else SurfaceContainer)
                .border(
                    width = 2.dp,
                    color = if (isActive || isCompleted) LuminousPrimary else OutlineVariant,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$stepNumber",
                style = MaterialTheme.typography.labelLarge,
                color = if (isActive || isCompleted) OnPrimary else Outline,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (isActive) LuminousPrimary else Outline
        )
    }
}
