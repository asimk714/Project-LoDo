package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserProfile
import com.example.ui.components.BiometricAuthPromptDialog
import com.example.ui.components.UserProfileHeader
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {},
    onShowNotification: (String) -> Unit = {}
) {
    var isBiometricEnabled by remember { mutableStateOf(true) }
    var isTransactionLockEnabled by remember { mutableStateOf(true) }
    var isDocumentLockEnabled by remember { mutableStateOf(true) }
    var showBiometricAuthPrompt by remember { mutableStateOf(false) }
    var lastAuthStatusMessage by remember { mutableStateOf("Verified via Android Credential Manager") }

    if (showBiometricAuthPrompt) {
        BiometricAuthPromptDialog(
            title = "Authenticate to Modify Security Settings",
            subtitle = "Scan your fingerprint or passkey to verify account ownership.",
            onDismiss = { showBiometricAuthPrompt = false },
            onSuccess = {
                showBiometricAuthPrompt = false
                lastAuthStatusMessage = "Biometric Passkey Authenticated Just Now"
                onShowNotification("Biometric Passkey Verified Successfully ✓")
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Header
        item {
            UserProfileHeader(
                userProfile = userProfile,
                accountStatus = "KYC Verified ✓"
            )
        }

        // Biometric Security Layer Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp))
                    .testTag("biometric_security_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(AccentGreenMatch.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = "Biometrics",
                                    tint = AccentGreenMatch,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "Biometric & Passkey Protection",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Android Credential Manager API",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AccentGreenMatch.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = AccentGreenMatch,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Biometric Master Toggle Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Require Biometrics / Passkey for App Access",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Fingerprint, Face ID, or Device PIN via Credential Manager",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { checked ->
                                if (!checked) {
                                    showBiometricAuthPrompt = true
                                } else {
                                    isBiometricEnabled = true
                                    onShowNotification("Biometric authentication enabled")
                                }
                            },
                            modifier = Modifier.testTag("biometric_master_switch")
                        )
                    }

                    Divider(color = OutlineVariant, thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

                    // Transactions Lock Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Secure High-Value Payments & Transfers",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Prompt biometric scan before disbursals or fee payments",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = isTransactionLockEnabled,
                            onCheckedChange = { isTransactionLockEnabled = it },
                            modifier = Modifier.testTag("biometric_transactions_switch")
                        )
                    }

                    Divider(color = OutlineVariant, thickness = 1.dp, modifier = Modifier.padding(vertical = 10.dp))

                    // Document Lock Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lock DigiLocker & Financial Documents",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Require authentication to view bank statements & tax filings",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = isDocumentLockEnabled,
                            onCheckedChange = { isDocumentLockEnabled = it },
                            modifier = Modifier.testTag("biometric_documents_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Test Biometric Authentication Button
                    OutlinedButton(
                        onClick = { showBiometricAuthPrompt = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_biometric_scan_button"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Test Biometric / Passkey Verification")
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = lastAuthStatusMessage,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Credit Rating Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CREDIT TELEMETRY",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                        color = LuminousSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Commercial Bureau Score",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceVariant
                            )
                            Text(
                                text = "780 / 850",
                                style = MaterialTheme.typography.headlineLarge.copy(fontFamily = FontFamily.Monospace),
                                color = LuminousPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = PrimaryContainer
                        ) {
                            Text(
                                text = "EXCELLENT",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Account Settings List
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineVariant, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ACCOUNT & SECURITY",
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 2.sp),
                        color = LuminousSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingRow(
                        icon = Icons.Outlined.Security,
                        title = "Credential Manager & Security Keys",
                        onClick = { showBiometricAuthPrompt = true }
                    )
                    Divider(color = OutlineVariant, thickness = 1.dp)
                    SettingRow(
                        icon = Icons.Outlined.AccountBalance,
                        title = "Linked Bank Accounts",
                        onClick = { onShowNotification("Linked Bank Accounts: HDFC Bank (**** 8812) Active") }
                    )
                    Divider(color = OutlineVariant, thickness = 1.dp)
                    SettingRow(
                        icon = Icons.Outlined.Description,
                        title = "Tax & Financial Documents",
                        onClick = { showBiometricAuthPrompt = true }
                    )
                    Divider(color = OutlineVariant, thickness = 1.dp)
                    SettingRow(
                        icon = Icons.Outlined.Notifications,
                        title = "Push & Email Telemetry Alerts",
                        onClick = { onShowNotification("Telemetry Notifications Enabled ✓") }
                    )
                    Divider(color = OutlineVariant, thickness = 1.dp)

                    // Theme Toggle Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                                contentDescription = null,
                                tint = LuminousPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Dark Mode Theme",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = OnSurface
                                )
                                Text(
                                    text = if (isDarkTheme) "Optimal for low-light conditions" else "High-contrast day light layout",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = { onToggleTheme() },
                            modifier = Modifier.testTag("profile_theme_switch")
                        )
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
private fun SettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Open $title settings", onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$title icon",
                tint = LuminousPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = OnSurface
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Navigate to $title",
            tint = OnSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

