package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FoodShareViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    viewModel: FoodShareViewModel,
    onLogoutClick: () -> Unit,
    onHistoryClick: (() -> Unit)? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val currentUser by viewModel.currentUser.collectAsState()

    // Interactive switches state
    var pushNotifications by remember { mutableStateOf(true) }
    var locationSharing by remember { mutableStateOf(true) }
    var highPriorityOnly by remember { mutableStateOf(false) }

    // Export simulation wizard states
    var isExporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var showExportSuccess by remember { mutableStateOf(false) }

    // Dialog state for notifications trigger
    var showNotificationsAlert by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ====================================
            // HEADER BAR
            // ====================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val isNgo = currentUser?.role == "ngo"
                    Text(
                        text = "My Profile 👤",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Text(
                        text = if (isNgo) "Track your rescue logs and manage your NGO registry" else "Track your impact and manage your donor account",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Notification Icon
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SlateDark)
                            .clickable { showNotificationsAlert = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Alert notifications icon",
                            tint = EmeraldGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        // Pulsing badge count dot
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(RubyRed)
                                .align(Alignment.TopEnd)
                        )
                    }

                    // Settings Icon
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SlateDark)
                            .clickable { showSettingsDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Quick application options",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // ====================================
            // PROFILE CARD (SURENDRA)
            // ====================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark),
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Icon Avatar with custom radial glow ring
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmeraldGreen, AccentTeal)
                                )
                            )
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(SlateDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (currentUser?.name?.take(1) ?: "S").uppercase(),
                                color = EmeraldGreen,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = currentUser?.name ?: "Surendra",
                        color = PureWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    val isNgo = currentUser?.role == "ngo"
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Text(
                            text = if (isNgo) "Government Certified rescue partner" else "Verified Donor",
                            color = Color(0xFF34D399),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified tag icon",
                            tint = EmeraldGreen,
                            modifier = Modifier.size(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Member Since June 2026",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Progress toward next level representation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isNgo) "Logistics Tier: Elite" else "Food Hero Level: 4",
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isNgo) "Logistics Efficiency: 96%" else "75% to Next Level",
                            color = EmeraldGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Premium Progress bar container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0F172A))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(if (isNgo) 0.96f else 0.75f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(EmeraldGreen, AccentTeal)
                                    )
                                )
                        )
                    }
                }
            }

            val isNgo = currentUser?.role == "ngo"
            // ====================================
            // IMPACT SUMMARY PANEL (4 MODULE GRID)
            // ====================================
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isNgo) "NGO Rescue Impact" else "Food Donation Impact",
                    color = PureWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val lifeShares = currentUser?.mealsSaved ?: 120
                    val lifeDonations = currentUser?.totalDonations ?: 8

                    if (isNgo) {
                        ImpactItemBox(
                            title = "Meals Rescued",
                            value = "$lifeShares",
                            icon = Icons.Default.Restaurant,
                            tint = EmeraldGreen,
                            modifier = Modifier.weight(1f)
                        )
                        ImpactItemBox(
                            title = "People Served",
                            value = "${(lifeShares * 1.25).toInt()}",
                            icon = Icons.Default.People,
                            tint = AccentTeal,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        ImpactItemBox(
                            title = "Total Donations",
                            value = "$lifeDonations",
                            icon = Icons.Default.Inventory2,
                            tint = EmeraldGreen,
                            modifier = Modifier.weight(1f)
                        )
                        ImpactItemBox(
                            title = "Meals Shared",
                            value = "$lifeShares",
                            icon = Icons.Default.Restaurant,
                            tint = AccentTeal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val lifeShares = currentUser?.mealsSaved ?: 120
                    val lifeDonations = currentUser?.totalDonations ?: 8
                    val lifeNgos = if ((currentUser?.totalDonations ?: 0) > 0) {
                        ((currentUser?.totalDonations ?: 0) * 2 - 1).coerceAtLeast(2)
                    } else {
                        4
                    }
                    val co2Val = currentUser?.co2OffsetKg ?: (lifeShares * 0.45)

                    if (isNgo) {
                        ImpactItemBox(
                            title = "Completed Pickups",
                            value = "$lifeDonations",
                            icon = Icons.Default.LocalShipping,
                            tint = OrangeFlame,
                            modifier = Modifier.weight(1f)
                        )
                        ImpactItemBox(
                            title = "Impact Score",
                            value = "${(lifeShares * 10 + lifeDonations * 50)} pts",
                            icon = Icons.Default.Star,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        ImpactItemBox(
                            title = "NGOs Helped",
                            value = "$lifeNgos",
                            icon = Icons.Default.Handshake,
                            tint = OrangeFlame,
                            modifier = Modifier.weight(1f)
                        )
                        ImpactItemBox(
                            title = "CO₂ Saved (kg)",
                            value = String.format("%.1f", co2Val),
                            icon = Icons.Default.Eco,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ====================================
            // EXPORT REPORT ACTION WIDGET
            // ====================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isNgo) "NGO Distribution Report" else "Donation Impact Report",
                                color = PureWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isNgo) "Download log sheets and completed pickup summaries." else "Download complete distribution certificates & receipts.",
                                color = Color(0xFF64748B),
                                fontSize = 10.sp
                            )
                        }

                        if (!isExporting) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmeraldGreen)
                                    .clickable {
                                        coroutineScope.launch {
                                            isExporting = true
                                            exportProgress = 0f
                                            while (exportProgress < 1.0f) {
                                                delay(100)
                                                exportProgress += 0.08f
                                            }
                                            isExporting = false
                                            showExportSuccess = true
                                            delay(3000)
                                            showExportSuccess = false
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Export Report",
                                    color = PureWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Progress or State of compile animation
                    if (isExporting) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LinearProgressIndicator(
                                progress = exportProgress.coerceIn(0f, 1f),
                                color = EmeraldGreen,
                                trackColor = Color(0xFF0F172A),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${(exportProgress * 100).toInt()}%",
                                color = EmeraldGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (showExportSuccess) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0F2D25))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = if (isNgo) "✔ NGO Logistics Audit.pdf compiled successfully! Saved to downloads folder." else "✔ Donation Impact Report.pdf compiled successfully! Saved to downloads folder.",
                                color = EmeraldGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ====================================
            // INTERACTIVE PREFERENCES
            // ====================================
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Account Quick Settings",
                        color = PureWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Switched Notification
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, "Alert toggle", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Push Alerts / Nearby NGO", color = Color(0xFFE2E8F0), fontSize = 12.sp)
                        }
                        Switch(
                            checked = pushNotifications,
                            onCheckedChange = { pushNotifications = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldGreen, checkedTrackColor = Color(0xFF0F2D25))
                        )
                    }

                    // Switched Location sharing
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MyLocation, "Loc toggle", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Real-Time Geopin Sharing", color = Color(0xFFE2E8F0), fontSize = 12.sp)
                        }
                        Switch(
                            checked = locationSharing,
                            onCheckedChange = { locationSharing = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldGreen, checkedTrackColor = Color(0xFF0F2D25))
                        )
                    }

                    // High Priority listings filter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationImportant, "Alert level toggle", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Strict Fast Expiration Alarms Only", color = Color(0xFFE2E8F0), fontSize = 12.sp)
                        }
                        Switch(
                            checked = highPriorityOnly,
                            onCheckedChange = { highPriorityOnly = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldGreen, checkedTrackColor = Color(0xFF0F2D25))
                        )
                    }
                }
            }

            // ====================================
            // LOGOUT TRIGGER
            // ====================================
            Button(
                onClick = {
                    viewModel.logout(onLogoutClick)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("logout_button")
                    .padding(vertical = 2.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RubyRed),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ExitToApp, "Logout icon", tint = PureWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign Out Account",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // ====================================
        // NOTIFICATIONS DIALOG
        // ====================================
        if (showNotificationsAlert) {
            AlertDialog(
                onDismissRequest = { showNotificationsAlert = false },
                containerColor = SlateDark,
                title = { Text("Local Alerts Center", color = PureWhite, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "You have 1 unresolved notification profile active.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkNavy)
                                .padding(10.dp)
                        ) {
                            Text(
                                "🔔 Downtown Feast NGO matched your surplus baked collection listed earlier! Handover completed.",
                                color = PureWhite,
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showNotificationsAlert = false },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text("Dismiss Alerts")
                    }
                }
            )
        }

        // ====================================
        // QUICK APP CONFIGURATION DIALOG
        // ====================================
        if (showSettingsDialog) {
            AlertDialog(
                onDismissRequest = { showSettingsDialog = false },
                containerColor = SlateDark,
                title = { Text("FoodShareAI Configs", color = PureWhite, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "FoodShareAI System Version 2.8-stable. Hosted securely inside server-side AI-enabled network nodes. Connected securely.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showSettingsDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text("Close Settings")
                    }
                }
            )
        }
    }
}

@Composable
fun ImpactItemBox(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SlateDark)
            .border(1.dp, Color(0xFF334155), shape = RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title.uppercase(),
                    color = Color(0xFF64748B),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = value,
                    color = PureWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
