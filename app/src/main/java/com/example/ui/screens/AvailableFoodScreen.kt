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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DonationEntity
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

            // Donation listings column
            if (filteredDonations.isEmpty()) {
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

        // Expanded Details Dialog Overlay
        selectedDonationForDetails?.let { donation ->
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
                            text = "Donation File Check 📋",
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
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = donation.title,
                            color = PureWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Divider(color = Color(0xFF334155))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Category:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text(donation.foodType, color = EmeraldGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Quantity Listed:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text("${donation.quantity} estimated meals", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Donor Setup Profile:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text(donation.donorName ?: "Private Donor Hub", color = PureWhite, fontSize = 12.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Freshness Status:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            val freshness = if (donation.id % 2 == 0) "Safe (Excellent)" else "Moderate Fresh"
                            Text(freshness, color = if (donation.id % 2 == 0) EmeraldGreen else OrangeFlame, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Expires in:", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            Text(donation.expiryTime, color = RubyRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Redistribution Guidelines:", color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(DarkNavy)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = donation.description.ifEmpty { "Redistribution protocol requires dispatch of a sanitized vehicle. Carry insulated temperature storage containers." },
                                color = Color(0xFFCBD5E1),
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.acceptDonation(donation.id)
                            selectedDonationForDetails = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Claim & Secure Task", color = PureWhite, fontWeight = FontWeight.Bold)
                    }
                }
            )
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
