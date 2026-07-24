package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DonationEntity
import com.example.ui.components.DonationMarkerDetailBottomSheet
import com.example.ui.components.InteractiveOpenStreetMap
import com.example.ui.components.MapMarkerItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.FoodShareViewModel

@Composable
fun NgoDashboard(
    viewModel: FoodShareViewModel,
    onViewAvailableFoodClick: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val availableDonations by viewModel.availableDonations.collectAsState()
    val allDonations by viewModel.allDonations.collectAsState()

    var selectedMarkerForDetails by remember { mutableStateOf<MapMarkerItem?>(null) }
    var selectedRouteDestination by remember { mutableStateOf<MapMarkerItem?>(null) }

    // Map donation entities into interactive map markers
    val mapMarkers = remember(allDonations) {
        allDonations.mapIndexed { index, donation ->
            val statusColor = when {
                donation.status == "Completed" -> "Completed"
                donation.status == "Reserved" -> "Reserved"
                donation.quantity > 50 -> "Urgent"
                else -> "Available"
            }
            val lat = 12.9716 + (index % 5 - 2) * 0.008
            val lng = 77.5946 + (index % 4 - 1) * 0.007

            MapMarkerItem(
                id = donation.id.toLong(),
                title = donation.title,
                category = donation.foodType,
                freshnessScore = 95 - (index * 3 % 20),
                quantityMeals = donation.quantity,
                address = donation.location,
                latitude = lat,
                longitude = lng,
                status = statusColor,
                photoUri = donation.imageUrl,
                distanceKm = 0.8 + (index * 0.4),
                pickupTime = donation.pickupTime,
                aiConfidence = "${92 + (index * 2 % 7)}% High",
                rawDonation = donation
            )
        }
    }

    // Key statistics calculations
    val availableCount = availableDonations.size
    val rescuedMeals = currentUser?.mealsSaved ?: 120
    val completedPickups = currentUser?.totalDonations ?: 8
    val peopleFed = (rescuedMeals * 1.25).toInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkNavy)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "NGO Officer Hub 🚒",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Text(
                        text = "Active logistics & redistribution hubs online.",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(EmeraldGreen.copy(alpha = 0.15f))
                        .border(1.dp, EmeraldGreen.copy(alpha = 0.3f), RoundedCornerShape(30.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(EmeraldGreen)
                        )
                        Text(
                            text = "Logistics Active",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }
                }
            }
        }

        // ====================================
        // METRICS SUMMARY GRID (2x2)
        // ====================================
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        title = "Available Donations",
                        value = "$availableCount",
                        subtext = "Ready to claim",
                        icon = Icons.Default.Inventory2,
                        iconColor = EmeraldGreen,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = "Meals Rescued",
                        value = "$rescuedMeals",
                        subtext = "Logistics volume",
                        icon = Icons.Default.Restaurant,
                        iconColor = AccentTeal,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        title = "Completed Pickups",
                        value = "$completedPickups",
                        subtext = "Successful routes",
                        icon = Icons.Default.LocalShipping,
                        iconColor = OrangeFlame,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = "People Fed",
                        value = "$peopleFed",
                        subtext = "Direct community impact",
                        icon = Icons.Default.People,
                        iconColor = Color(0xFF34D399),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ====================================
        // REAL INTERACTIVE OPENSTREETMAP CARD
        // ====================================
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Map, contentDescription = "Map Icon", tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Live OpenStreetMap Redistribution",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                        Text(
                            text = "${mapMarkers.size} Live Pins Active",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }

                    // Real Interactive OpenStreetMap Container
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                    ) {
                        InteractiveOpenStreetMap(
                            initialLat = 12.9716,
                            initialLng = 77.5946,
                            markers = mapMarkers,
                            selectedRouteDestination = selectedRouteDestination,
                            onMarkerClick = { marker ->
                                selectedMarkerForDetails = marker
                                selectedRouteDestination = marker
                            },
                            onMapTap = { lat, lng, addr ->
                                // Map tap
                            },
                            showSearchHeader = true,
                            showControls = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🟢 Available • 🚨 Urgent • ⏳ Reserved • 🚒 NGO",
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8),
                            fontWeight = FontWeight.Bold
                        )
                        if (selectedRouteDestination != null) {
                            Text(
                                text = "Clear Route Polyline",
                                fontSize = 10.sp,
                                color = OrangeFlame,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { selectedRouteDestination = null }
                            )
                        }
                    }
                }
            }
        }

        // ====================================
        // QUICK REDISTRIBUTION ACTIONS
        // ====================================
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SlateDark),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Quick Task Console",
                        color = PureWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Button(
                        onClick = onViewAvailableFoodClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("go_to_available_button")
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Icon(Icons.Default.Search, "Rescue", tint = PureWhite)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scan Available Surplus Food",
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }
                }
            }
        }

        // ====================================
        // COMPLETED RESCUES ACTIVITY LOG
        // ====================================
        item {
            Text(
                text = "Recent Operations Log",
                color = PureWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        val completedDonationsList = allDonations.filter { it.ngoId == currentUser?.id && it.status == "Completed" }

        if (completedDonationsList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateDark),
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No completed rescues logged in current session.",
                            color = Color(0xFF64748B),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(completedDonationsList.take(3)) { completed ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SlateDark),
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(EmeraldGreen.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.VerifiedUser, "Complete tick", tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = completed.title,
                                color = PureWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Delivered to hub from ${completed.location}",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp
                            )
                        }

                        Text(
                            text = "${completed.quantity} meals",
                            color = EmeraldGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Modal Bottom Sheet for marker details
    if (selectedMarkerForDetails != null) {
        DonationMarkerDetailBottomSheet(
            markerItem = selectedMarkerForDetails,
            onDismiss = { selectedMarkerForDetails = null },
            onAcceptDonation = { donationId ->
                viewModel.acceptDonation(donationId.toInt())
                selectedMarkerForDetails = null
            }
        )
    }
}

@Composable
fun DashboardStatCard(
    title: String,
    value: String,
    subtext: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SlateDark),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = PureWhite
            )

            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFCBD5E1),
                modifier = Modifier.padding(top = 2.dp)
            )

            Text(
                text = subtext,
                fontSize = 9.sp,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(top = 1.dp)
            )
        }
    }
}
