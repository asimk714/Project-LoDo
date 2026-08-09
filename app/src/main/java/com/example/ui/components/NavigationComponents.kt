package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ScreenTab
import com.example.ui.theme.*

@Composable
fun LoDoTopAppBar(
    currentTab: ScreenTab,
    onTabSelected: (ScreenTab) -> Unit,
    unreadNotificationCount: Int = 0,
    onNotificationClick: () -> Unit = {},
    isDarkTheme: Boolean = true,
    onToggleTheme: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("top_app_bar"),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Left: User Profile Quick Access Button (Replaces duplicate top Dashboard)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onTabSelected(ScreenTab.PROFILE) }
                        .padding(end = 4.dp)
                        .testTag("user_profile_top_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (currentTab == ScreenTab.PROFILE) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            .border(
                                width = 1.dp,
                                color = if (currentTab == ScreenTab.PROFILE) MaterialTheme.colorScheme.primary else OutlineVariant,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "User Profile",
                            tint = if (currentTab == ScreenTab.PROFILE) MaterialTheme.colorScheme.primary else LuminousPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Alex Vance",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (currentTab == ScreenTab.PROFILE) "Profile Active" else "Profile Settings",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Top Center: Active Screen Title Indicator
                val activeTitle = when (currentTab) {
                    ScreenTab.DASHBOARD -> "Dashboard"
                    ScreenTab.ONBOARDING_CREDIT_LINES -> "Credit Lines"
                    ScreenTab.AUCTIONS -> "Live Auctions"
                    ScreenTab.INTENT -> "Create Intent"
                    ScreenTab.SCHEME_FINDER -> "Scheme Finder"
                    ScreenTab.OVERVIEW -> "Telemetry"
                    ScreenTab.PROFILE -> "User Profile"
                    ScreenTab.LENDER_COMPARISON -> "Compare Lenders"
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = activeTitle,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("top_bar_title")
                    )
                }

                // Top Right Action Buttons: Theme Toggle & Notification Bell (Strictly Aligned)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = if (isDarkTheme) AccentOrangeWarning else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("notifications_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                                tint = if (unreadNotificationCount > 0) LuminousPrimary else OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            if (unreadNotificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryContainer)
                                        .align(Alignment.TopEnd),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadNotificationCount > 9) "9+" else "$unreadNotificationCount",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = OnPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Divider(color = OutlineVariant, thickness = 1.dp)
        }
    }
}

@Composable
private fun TopNavButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) LuminousPrimary else OnSurfaceVariant,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun LoDoBottomNavBar(
    currentTab: ScreenTab,
    onTabSelected: (ScreenTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bottom_nav_bar"),
        color = SurfaceContainerLowest,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                label = "Dashboard",
                icon = Icons.Default.Dashboard,
                isSelected = currentTab == ScreenTab.DASHBOARD,
                testTag = "nav_dashboard"
            ) { onTabSelected(ScreenTab.DASHBOARD) }

            NavItem(
                label = "Credit Lines",
                icon = Icons.Default.AccountBalance,
                isSelected = currentTab == ScreenTab.ONBOARDING_CREDIT_LINES,
                testTag = "nav_credit_lines"
            ) { onTabSelected(ScreenTab.ONBOARDING_CREDIT_LINES) }

            NavItem(
                label = "Auctions",
                icon = Icons.Default.Gavel,
                isSelected = currentTab == ScreenTab.AUCTIONS || currentTab == ScreenTab.LENDER_COMPARISON,
                testTag = "nav_auctions"
            ) { onTabSelected(ScreenTab.AUCTIONS) }

            NavItem(
                label = "Intent",
                icon = Icons.Default.AddCircle,
                isSelected = currentTab == ScreenTab.INTENT || currentTab == ScreenTab.SCHEME_FINDER,
                testTag = "nav_intent"
            ) { onTabSelected(ScreenTab.INTENT) }

            NavItem(
                label = "Telemetry",
                icon = Icons.Default.Analytics,
                isSelected = currentTab == ScreenTab.OVERVIEW,
                testTag = "nav_telemetry"
            ) { onTabSelected(ScreenTab.OVERVIEW) }

            NavItem(
                label = "Profile",
                icon = Icons.Default.Person,
                isSelected = currentTab == ScreenTab.PROFILE,
                testTag = "nav_profile"
            ) { onTabSelected(ScreenTab.PROFILE) }
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val backgroundModifier = if (isSelected) {
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(PrimaryContainer, LuminousPrimary)
                )
            )
            .padding(horizontal = 14.dp, vertical = 6.dp)
    } else {
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    }

    Column(
        modifier = backgroundModifier.testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) OnPrimary else OnSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = if (isSelected) OnPrimary else OnSurfaceVariant,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
