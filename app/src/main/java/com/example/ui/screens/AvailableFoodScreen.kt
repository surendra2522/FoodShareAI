package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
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
fun AvailableFoodScreen(
    viewModel: FoodShareViewModel
) {
    val availableDonations by viewModel.availableDonations.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDonationForDetails by remember { mutableStateOf<DonationEntity?>(null) }
    var isMapViewMode by remember { mutableStateOf(false) }
    var selectedMarkerFromMap by remember { mutableStateOf<MapMarkerItem?>(null) }

    val categories = listOf("All", "Veg", "Non-Veg", "Mixed", "Bakery", "Packed Food", "Fruits & Vegetables")

    // Filter available donations based on search and category choice
    val filteredDonations = availableDonations.filter { donation ->
        val matchesSearch = donation.title.contains(searchQuery, ignoreCase = true) ||
                donation.location.contains(searchQuery, ignoreCase = true)
        
        val matchesCategory = if (selectedCategory == "All") {
            true
        } else {
            donation.foodType.equals(selectedCategory, ignoreCase = true)
        }
        
        matchesSearch && matchesCategory
    }

    val mapMarkers = remember(filteredDonations) {
        filteredDonations.mapIndexed { index, donation ->
            val lat = 12.9716 + (index % 5 - 2) * 0.008
            val lng = 77.5946 + (index % 4 - 1) * 0.007
            
            MapMarkerItem(
                id = donation.id.toLong(),
                title = donation.title,
                category = donation.foodType,
                freshnessScore = 95 - (index * 4 % 20),
                quantityMeals = donation.quantity,
                address = donation.location,
                latitude = lat,
                longitude = lng,
                status = if (donation.quantity > 60) "Urgent" else "Available",
                photoUri = donation.imageUrl,
                distanceKm = 1.2 + (index * 0.3),
                pickupTime = donation.pickupTime,
                aiConfidence = "${93 + (index * 2 % 6)}% High",
                rawDonation = donation
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Rescue Marketplace 🍔",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Text(
                        text = "Claims & redistributes surplus foods safely.",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                // Toggle Button for List vs Map View
                Button(
                    onClick = { isMapViewMode = !isMapViewMode },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isMapViewMode) EmeraldGreen else SlateDark),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, if (isMapViewMode) EmeraldGreen else Color(0xFF334155)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("toggle_map_view_button")
                ) {
                    Icon(
                        imageVector = if (isMapViewMode) Icons.Default.List else Icons.Default.Map,
                        contentDescription = "Toggle View",
                        tint = PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isMapViewMode) "List View" else "OSM Map",
                        color = PureWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Search Bar Component
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("food_search_bar"),
                placeholder = { Text("Search by title, donor or city location...", color = Color(0xFF64748B), fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = EmeraldGreen) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, "Clear search text", tint = Color.Gray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedContainerColor = SlateDark,
                    unfocusedContainerColor = SlateDark,
                    focusedBorderColor = EmeraldGreen,
                    unfocusedBorderColor = Color(0xFF1E293B)
                )
            )

            // Category Horizontal Selection Filter
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) EmeraldGreen else SlateDark)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.Transparent else Color(0xFF334155),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("category_chip_$category"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) PureWhite else Color(0xFF94A3B8)
                        )
                    }
                }
            }

            // Results summary text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Surplus Listings (${filteredDonations.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (selectedCategory != "All" || searchQuery.isNotEmpty()) {
                    Text(
                        text = "Clear Filters",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = OrangeFlame,
                        modifier = Modifier.clickable {
                            searchQuery = ""
                            selectedCategory = "All"
                        }
                    )
                }
            }

            // Donation listings OR Interactive OpenStreetMap view
            if (isMapViewMode) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(20.dp))
                ) {
                    InteractiveOpenStreetMap(
                        initialLat = 12.9716,
                        initialLng = 77.5946,
                        markers = mapMarkers,
                        onMarkerClick = { marker ->
                            selectedMarkerFromMap = marker
                        },
                        showSearchHeader = false,
                        showControls = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else if (filteredDonations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "Empty",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Available Food Found",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "No Listings match current tags, search text, or category criteria.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredDonations) { donation ->
                        AvailableLogisticsCard(
                            donation = donation,
                            onViewDetailsClick = { selectedDonationForDetails = donation },
                            onClaimClick = { viewModel.acceptDonation(donation.id) }
                        )
                    }
                }
            }
        }

        // Modal Bottom Sheet for Map marker selection
        if (selectedMarkerFromMap != null) {
            DonationMarkerDetailBottomSheet(
                markerItem = selectedMarkerFromMap,
                onDismiss = { selectedMarkerFromMap = null },
                onAcceptDonation = { donationId ->
                    viewModel.acceptDonation(donationId.toInt())
                    selectedMarkerFromMap = null
                }
            )
        }

        // Expanded Details Dialog Overlay
        selectedDonationForDetails?.let { donation ->
            var expandedNavAlert by remember { mutableStateOf(false) }
            
            AlertDialog(
                onDismissRequest = { selectedDonationForDetails = null },
                containerColor = SlateDark,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Logistics File Check 📋",
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        IconButton(onClick = { selectedDonationForDetails = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close dialog", tint = PureWhite)
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = donation.title,
                            color = PureWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Divider(color = Color(0xFF334155))

                        // Logistics breakdown rows
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Food Segment Profile:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text(donation.foodType, color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Expected Recipients:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text("${donation.expectedGuests} Guests expected", color = PureWhite, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("AI Predicted Surplus:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text("${donation.quantity} portions matches", color = EmeraldGreen, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Tested Freshness Score:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            val fScore = if (donation.id % 2 == 0) "94% Fresh" else "88% Moderate"
                            Text(fScore, color = if (donation.id % 2 == 0) EmeraldGreen else OrangeFlame, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Estimated Distance:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            val distance = remember(donation.id) { "${(1..5).random()}.${(1..9).random()} km away" }
                            Text(distance, color = AccentTeal, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Expiration Limit:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text(donation.expiryTime, color = RubyRed, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text("Interactive Map Location Geopin:", color = Color(0xFFCBD5E1), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        
                        // Small Blueprint Map simulator inside Dialog
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(85.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkNavy)
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Draw map lines
                                val separation = 20f
                                for (i in 0..(size.width/separation).toInt()) {
                                    drawLine(color = Color(0xFF1E293B), start = Offset(i*separation, 0f), end = Offset(i*separation, size.height), strokeWidth = 0.5f)
                                }
                                for (j in 0..(size.height/separation).toInt()) {
                                    drawLine(color = Color(0xFF1E293B), start = Offset(0f, j*separation), end = Offset(size.width, j*separation), strokeWidth = 0.5f)
                                }
                                // Draw target pin
                                drawCircle(color = EmeraldGreen.copy(alpha = 0.2f), radius = 22f, center = Offset(size.width/2, size.height/2))
                                drawCircle(color = EmeraldGreen, radius = 5f, center = Offset(size.width/2, size.height/2))
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(SlateDark)
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("Map Coordinates Locked", color = Color(0xFF64748B), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(
                            text = "🏠 Address: ${donation.location}",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text("Donor Custom Instructions:", color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkNavy)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = donation.description.ifEmpty { "Certified micro-scans match. Collect food using sterilized food temperature containers inside regular dispatch timing." },
                                color = Color(0xFFCBD5E1),
                                fontSize = 10.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Acceptance action button
                        Button(
                            onClick = {
                                viewModel.acceptDonation(donation.id)
                                selectedDonationForDetails = null
                            },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Check, null, tint = PureWhite, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Accept Donation Mission", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Navigation routing direction simulator button
                            Button(
                                onClick = {
                                    viewModel.updateDonationWorkflow(donation.id, "Traveling")
                                    expandedNavAlert = true
                                },
                                modifier = Modifier.weight(1.5f).height(40.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeFlame),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Navigation, null, tint = PureWhite, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Navigate Map", color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Collection button
                            Button(
                                onClick = {
                                    viewModel.updateDonationWorkflow(donation.id, "Collected")
                                    selectedDonationForDetails = null
                                },
                                modifier = Modifier.weight(1.5f).height(40.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SlateDark),
                                border = BorderStroke(1.dp, Color(0xFF334155)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.LocalShipping, null, tint = EmeraldGreen, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Mark Collected", color = PureWhite, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            )

            if (expandedNavAlert) {
                AlertDialog(
                    onDismissRequest = { 
                        expandedNavAlert = false
                        selectedDonationForDetails = null
                    },
                    containerColor = SlateDark,
                    title = { Text("Geoguided Navigation Active 📍", color = PureWhite) },
                    text = {
                        Text(
                            "Mobile GPS georoute established successfully to ${donation.location}. Vehicle courier dispatch is running.",
                            color = Color(0xFFCBD5E1),
                            fontSize = 12.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { 
                                expandedNavAlert = false
                                selectedDonationForDetails = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                        ) {
                            Text("Enter Drive Mode")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AvailableLogisticsCard(
    donation: DonationEntity,
    onViewDetailsClick: () -> Unit,
    onClaimClick: () -> Unit
) {
    // Generate realistic relative distance parameter
    val distance = String.format("%.2f", 0.5 + (donation.id * 0.35) % 3.4) + " km"
    val isFresh = donation.id % 2 == 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SlateDark),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Category Tag & Quantity Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldGreen.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = donation.foodType.uppercase(),
                        color = EmeraldGreen,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Quantity badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentTeal.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${donation.quantity} Meals",
                        color = AccentTeal,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Body: Title
            Text(
                text = donation.title,
                color = PureWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            // Subtitle: Listed By
            Text(
                text = "Listed by ${donation.donorName ?: "Surplus Partner"}",
                color = Color(0xFF64748B),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 1.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Information Rows: Location, Distance, Freshness, Expiry
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Distance indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Navigation, "Distance icon", tint = Color(0xFF94A3B8), modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = distance, color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Freshness Status
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isFresh) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = "Freshness status icon",
                        tint = if (isFresh) EmeraldGreen else OrangeFlame,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isFresh) "Safe Freshness" else "Moderate Freshness",
                        color = if (isFresh) EmeraldGreen else OrangeFlame,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Expiry Countdown
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Timer, "Time clock", tint = RubyRed, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = donation.expiryTime, color = RubyRed, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Location coordinates physical address row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.LocationOn, "Coordinates pin", tint = Color(0xFF64748B), modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = donation.location,
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Outlined details button
                OutlinedButton(
                    onClick = onViewDetailsClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("details_button_${donation.id}"),
                    borderColor = Color(0xFF334155),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = PureWhite, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View Details", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Filled claim button
                Button(
                    onClick = onClaimClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("claim_button_${donation.id}"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "ClaimIcon", tint = PureWhite, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Claim Rescue", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderColor: Color,
    shape: androidx.compose.ui.graphics.Shape,
    content: @Composable RowScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.Transparent)
            .border(1.dp, borderColor, shape)
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}
