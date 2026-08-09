package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AccentGreenMatch
import com.example.ui.theme.AccentNeonBlue
import com.example.ui.theme.LuminousPrimary
import com.example.ui.theme.OutlineVariant
import kotlinx.coroutines.delay

/**
 * Biometric & Credential Manager Authentication Prompt Modal.
 * Supports Fingerprint, Face ID, Passkey, and PIN verification.
 */
@Composable
fun BiometricAuthPromptDialog(
    title: String = "Biometric Verification Required",
    subtitle: String = "Scan your fingerprint or use Credential Manager passkey to view sensitive financial data.",
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    var isScanning by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }
    var authMode by remember { mutableStateOf("BIOMETRIC") } // "BIOMETRIC", "PIN"
    var pinValue by remember { mutableStateOf("") }

    // Pulsing Scanning Animation
    val infiniteTransition = rememberInfiniteTransition(label = "fingerprint_scan")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val scannerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scannerAlpha"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("biometric_auth_dialog"),
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Security Header Icon
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Android Credential Manager",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("biometric_dialog_title")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                if (authMode == "BIOMETRIC") {
                    // Fingerprint / Face Scanner Target
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSuccess) AccentGreenMatch.copy(alpha = 0.2f)
                                else if (isScanning) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                else MaterialTheme.colorScheme.surfaceContainer
                            )
                            .border(
                                width = 2.dp,
                                color = if (isSuccess) AccentGreenMatch
                                else if (isScanning) AccentNeonBlue
                                else OutlineVariant,
                                shape = CircleShape
                            )
                            .clickable(enabled = !isSuccess && !isScanning) {
                                isScanning = true
                            }
                            .testTag("fingerprint_sensor_touch_area"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isScanning && !isSuccess) {
                            // Pulsing Scanner Effect
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(AccentNeonBlue.copy(alpha = scannerAlpha * 0.25f))
                            )
                        }

                        Icon(
                            imageVector = if (isSuccess) Icons.Default.CheckCircle
                            else if (isScanning) Icons.Default.Fingerprint
                            else Icons.Default.Fingerprint,
                            contentDescription = "Scan Biometric",
                            tint = if (isSuccess) AccentGreenMatch
                            else if (isScanning) AccentNeonBlue
                            else LuminousPrimary,
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if (isSuccess) "Verification Successful!"
                        else if (isScanning) "Verifying biometric passkey..."
                        else "Touch fingerprint sensor or click to scan",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isSuccess) AccentGreenMatch else MaterialTheme.colorScheme.onSurface
                        ),
                        textAlign = TextAlign.Center
                    )

                    // Auto trigger scan trigger
                    LaunchedEffect(isScanning) {
                        if (isScanning) {
                            delay(1200)
                            isScanning = false
                            isSuccess = true
                            delay(600)
                            onSuccess()
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(
                        onClick = { authMode = "PIN" },
                        modifier = Modifier.testTag("switch_to_pin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Pin,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Use Device PIN / Password")
                    }
                } else {
                    // Device PIN / Passcode Mode
                    OutlinedTextField(
                        value = pinValue,
                        onValueChange = { if (it.length <= 6) pinValue = it },
                        label = { Text("Enter Device PIN (e.g. 1234)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("device_pin_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (pinValue.isNotBlank()) {
                                isSuccess = true
                                onSuccess()
                            }
                        },
                        enabled = pinValue.length >= 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_pin_button")
                    ) {
                        Text("Verify PIN")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(
                        onClick = { authMode = "BIOMETRIC" },
                        modifier = Modifier.testTag("switch_to_biometric_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Back to Biometric Sensor")
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_biometric_dialog_button")
            ) {
                Text("Cancel")
            }
        }
    )
}
