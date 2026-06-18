package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.material3.Divider
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DonationEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.FoodShareViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    viewModel: FoodShareViewModel,
    onDonateClick: () -> Unit = {}
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allDonations by viewModel.allDonations.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("All") } // "All", "Pending", "Accepted", "In Transit", "Completed", "Expired"
    var showAnalyticsSection by remember { mutableStateOf(true) }

    // Filter list based on role and query
    val roleFilteredList = remember(allDonations, currentUser) {
        when (currentUser?.role) {
            "donor" -> allDonations.filter { it.donorId == currentUser?.id }
            "ngo" -> allDonations.filter { it.ngoId == currentUser?.id }
            else -> allDonations
        }
    }

    // Sort chronologically (latest first)
    val sortedList = remember(roleFilteredList) {
        roleFilteredList.sortedByDescending { it.timestamp }
    }

    // Filter based on search query and status chip selection
    val finalFilteredList = remember(sortedList, searchQuery, selectedStatusFilter) {
        sortedList.filter { donation ->
            val matchesSearch = donation.title.contains(searchQuery, ignoreCase = true) ||
                    donation.foodType.contains(searchQuery, ignoreCase = true) ||
                    donation.location.contains(searchQuery, ignoreCase = true) ||
                    (donation.ngoName ?: "").contains(searchQuery, ignoreCase = true)
            
            val matchesStatus = when (selectedStatusFilter) {
                "All" -> true
                "Pending" -> donation.status.equals("Created", ignoreCase = true)
                "Accepted" -> donation.status.equals("Accepted", ignoreCase = true)
                "In Transit" -> donation.status.equals("Picked Up", ignoreCase = true) || donation.status.equals("In Transit", ignoreCase = true)
                "Completed" -> donation.status.equals("Delivered", ignoreCase = true) || donation.status.equals("Completed", ignoreCase = true)
                "Expired" -> donation.status.equals("Expired", ignoreCase = true)
                else -> true
            }
            matchesSearch && matchesStatus
        }
    }

    // Total Impact metrics calculations
    val totalDonationsCount = roleFilteredList.size
    val totalMealsCount = roleFilteredList.sumOf { it.quantity }
    val uniqueNgosHelpedCount = roleFilteredList.mapNotNull { it.ngoName }.distinct().size
    val co2SavedKg = totalMealsCount * 2.5f

    Scaffold(
        containerColor = DarkNavy,
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            colors = CardDefaults.cardColors(containerColor = DarkNavy),
            shape = RoundedCornerShape(0.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Welcome & Redesigned Header Block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Donation Control Hub 📊",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite
                            )
                            Text(
                                text = "Audit active donation pathways, matching operations, and greenhouse saves.",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }

                // ====================================
                // 2. IMPACT KEY STATS GRID (TOP SECTION)
                // ====================================
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ImpactSummaryItemCard(
                                label = "Total Donations",
                                value = "$totalDonationsCount Posts",
                                icon = Icons.Default.Inventory2,
                                iconColor = EmeraldGreen,
                                modifier = Modifier.weight(1f)
                            )
                            ImpactSummaryItemCard(
                                label = "Meals Shared",
                                value = "$totalMealsCount Servings",
                                icon = Icons.Default.Restaurant,
                                iconColor = AccentTeal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ImpactSummaryItemCard(
                                label = "NGO Partners",
                                value = "$uniqueNgosHelpedCount Helped",
                                icon = Icons.Default.Handshake,
                                iconColor = OrangeFlame,
                                modifier = Modifier.weight(1f)
                            )
                            ImpactSummaryItemCard(
                                label = "Carbon Prevented",
                                value = String.format(Locale.US, "%.1f kg CO₂", co2SavedKg),
                                icon = Icons.Default.Eco,
                                iconColor = EmeraldGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // ====================================
                // COMPACT EXPANDABLE IMPACT ANALYTICS GRAPH
                // ====================================
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SlateDark),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showAnalyticsSection = !showAnalyticsSection },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Insights,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "High-Fidelity Impact Analytics",
                                        color = PureWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = if (showAnalyticsSection) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Toggle Section",
                                    tint = Color(0xFF94A3B8)
                                )
                            }

                            AnimatedVisibility(
                                visible = showAnalyticsSection,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.padding(top = 12.dp)) {
                                    // Custom Graphical Canvas representation of carbon-offset & portions distribution trajectories
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DarkNavy)
                                            .padding(10.dp)
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val width = size.width
                                            val height = size.height

                                            // Draw subtle layout grids
                                            val gridPaint = Color(0xFF334155)
                                            drawLine(gridPaint, Offset(0f, height * 0.25f), Offset(width, height * 0.25f), strokeWidth = 1f)
                                            drawLine(gridPaint, Offset(0f, height * 0.5f), Offset(width, height * 0.5f), strokeWidth = 1f)
                                            drawLine(gridPaint, Offset(0f, height * 0.75f), Offset(width, height * 0.75f), strokeWidth = 1f)

                                            // Compute trajectory points
                                            val curvePath = Path().apply {
                                                moveTo(0f, height * 0.85f)
                                                quadraticTo(width * 0.25f, height * 0.75f, width * 0.35f, height * 0.50f)
                                                quadraticTo(width * 0.65f, height * 0.30f, width * 0.75f, height * 0.15f)
                                                lineTo(width, height * 0.08f)
                                            }

                                            // Draw premium glowing area under the curve
                                            val filledAreaPath = Path().apply {
                                                addPath(curvePath)
                                                lineTo(width, height)
                                                lineTo(0f, height)
                                                close()
                                            }

                                            drawPath(
                                                path = filledAreaPath,
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(
                                                        EmeraldGreen.copy(alpha = 0.25f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )

                                            // Draw main curve stroke line
                                            drawPath(
                                                path = curvePath,
                                                color = EmeraldGreen,
                                                style = Stroke(width = 3.dp.toPx())
                                            )

                                            // Draw glowing tracking point
                                            drawCircle(
                                                color = PureWhite,
                                                radius = 5.dp.toPx(),
                                                center = Offset(width * 0.75f, height * 0.15f)
                                            )
                                            drawCircle(
                                                color = EmeraldGreen,
                                                radius = 3.dp.toPx(),
                                                center = Offset(width * 0.75f, height * 0.15f)
                                            )
                                        }

                                        // Overlay tag description
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF0F2D25))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(EmeraldGreen)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    "PREVENTED WASTE INDEX",
                                                    color = EmeraldGreen,
                                                    fontSize = 7.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Display impact report parameters
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        ReportIndicatorItem("Meals Managed", "$totalMealsCount", EmeraldGreen, modifier = Modifier.weight(1f))
                                        ReportIndicatorItem("NGOs Contacted", "$uniqueNgosHelpedCount", OrangeFlame, modifier = Modifier.weight(1f))
                                        ReportIndicatorItem("Offset Score", "${(totalMealsCount * 3.4).toInt()} pts", AccentTeal, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // ====================================
                // SEARCH & INTERACTIVE DYNAMIC FILTERS
                // ====================================
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Custom styled search field
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search title, food category, NGO shelters...", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, "Search icon", tint = Color(0xFF64748B), modifier = Modifier.size(18.dp)) },
                            trailingIcon = if (searchQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, "Clear search text", tint = Color(0xFF64748B))
                                    }
                                }
                            } else null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                focusedBorderColor = EmeraldGreen,
                                unfocusedBorderColor = Color(0xFF334155),
                                focusedLabelColor = EmeraldGreen,
                                unfocusedLabelColor = Color(0xFF64748B),
                                focusedContainerColor = SlateDark,
                                unfocusedContainerColor = SlateDark
                            )
                        )

                        // Better filter row tabs: "All", "Pending", "Accepted", "In Transit", "Completed", "Expired"
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val filterTags = listOf("All", "Pending", "Accepted", "In Transit", "Completed", "Expired")
                            items(filterTags) { filter ->
                                val isSelected = selectedStatusFilter == filter
                                val count = when (filter) {
                                    "All" -> sortedList.size
                                    "Pending" -> sortedList.count { it.status.equals("Created", ignoreCase = true) }
                                    "Accepted" -> sortedList.count { it.status.equals("Accepted", ignoreCase = true) }
                                    "In Transit" -> sortedList.count { it.status.equals("Picked Up", ignoreCase = true) || it.status.equals("In Transit", ignoreCase = true) }
                                    "Completed" -> sortedList.count { it.status.equals("Delivered", ignoreCase = true) || it.status.equals("Completed", ignoreCase = true) }
                                    "Expired" -> sortedList.count { it.status.equals("Expired", ignoreCase = true) }
                                    else -> 0
                                }

                                val tabColor = if (isSelected) EmeraldGreen else SlateDark
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(tabColor)
                                        .border(
                                            BorderStroke(1.dp, if (isSelected) Color.Transparent else Color(0xFF334155)),
                                            shape = RoundedCornerShape(30.dp)
                                        )
                                        .clickable { selectedStatusFilter = filter }
                                        .padding(horizontal = 11.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = filter,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) PureWhite else Color(0xFF94A3B8)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isSelected) PureWhite.copy(alpha = 0.20f) else DarkNavy)
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "$count",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) PureWhite else Color(0xFF64748B)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ====================================
                // LIST DISPLAY & EMPTY STATES
                // ====================================
                if (finalFilteredList.isEmpty()) {
                    item {
                        ProfessionalEmptyStateBlock(
                            selectedFilter = selectedStatusFilter,
                            onDonateClick = onDonateClick
                        )
                    }
                } else {
                    items(finalFilteredList) { donation ->
                        RedesignedDonationMetricCard(donation = donation)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

// ====================================
// COMPONENT: CORE DONATION METRIC CARD WITH TIMELINE
// ====================================
@Composable
fun RedesignedDonationMetricCard(donation: DonationEntity) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("donation_card_${donation.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SlateDark),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Title, Posted date, and status sticker tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(EmeraldGreen.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (donation.foodType) {
                                "Veg" -> Icons.Default.Eco
                                "Non-Veg", "Mixed" -> Icons.Default.Restaurant
                                "Bakery" -> Icons.Default.Cake
                                else -> Icons.Default.BreakfastDining
                            },
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = donation.title,
                            color = PureWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val formattedDate = remember(donation.timestamp) {
                            SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date(donation.timestamp))
                        }
                        Text(
                            text = "Posted: $formattedDate",
                            color = Color(0xFF64748B),
                            fontSize = 9.sp
                        )
                    }
                }

                // Dynamic Status Badge
                val statusConfig = remember(donation.status) {
                    when (donation.status) {
                        "Created" -> Triple("PENDING", Color(0xFFF59E0B), Color(0xFFFFFAF0).copy(alpha = 0.1f))
                        "Accepted" -> Triple("ACCEPTED", Color(0xFF06B6D4), Color(0xFF06B6D4).copy(alpha = 0.12f))
                        "Picked Up", "In Transit" -> Triple("IN transit", Color(0xFF3B82F6), Color(0xFF3B82F6).copy(alpha = 0.12f))
                        "Delivered", "Completed" -> Triple("COMPLETED", EmeraldGreen, Color(0xFF0F2D25))
                        "Expired" -> Triple("EXPIRED", RubyRed, Color(0xFF2D0F0F))
                        else -> Triple(donation.status.uppercase(), Color(0xFF64748B), Color(0xFF1E293B))
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusConfig.third)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusConfig.first,
                        color = statusConfig.second,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Main Parameters: Category, Predicted Surplus, Event Profiles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkNavy)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Parameter 1: Event Context
                Column {
                    Text("EVENT TYPE", color = Color(0xFF64748B), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    Text(donation.eventType, color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                
                // Parameter 2: Food Profile
                Column {
                    Text("FOOD TYPE", color = Color(0xFF64748B), fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    Text(donation.foodType, color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Parameter 3: Predicted Surplus portions
                Column(horizontalAlignment = Alignment.End) {
                    Text("PREDICTED SURPLUS", color = EmeraldGreen, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                    Text("${donation.quantity} Meals", color = EmeraldGreen, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ====================================
            // 4. PROGRESS TIMELINE (STEP INDICATORS)
            // ====================================
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "LIFECYCLE PIPELINE TRACKING",
                    color = Color(0xFF64748B),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                // Five status milestones
                val timelineStages = listOf("Submitted", "NGOs Notified", "Accepted", "Scheduled", "Completed")
                val activeStepIndex = when (donation.status) {
                    "Created" -> 1 // "NGOs Notified" stage is active
                    "Accepted" -> 2
                    "Picked Up", "In Transit" -> 3
                    "Delivered", "Completed" -> 4
                    else -> 0 // "Submitted"
                }
                val isExpired = donation.status.equals("Expired", ignoreCase = true)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    timelineStages.forEachIndexed { index, stage ->
                        val isDone = index <= activeStepIndex && !isExpired
                        val isActive = index == activeStepIndex && !isExpired

                        // Dot/Indicator circle representation
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isExpired -> Color(0xFF331B1B)
                                        isActive -> OrangeFlame.copy(alpha = 0.2f)
                                        isDone -> EmeraldGreen.copy(alpha = 0.2f)
                                        else -> Color(0xFF1E293B)
                                    }
                                )
                                .border(
                                    BorderStroke(
                                        width = 1.5.dp,
                                        color = when {
                                            isExpired -> RubyRed.copy(alpha = 0.5f)
                                            isActive -> OrangeFlame
                                            isDone -> EmeraldGreen
                                            else -> Color(0xFF475569)
                                        }
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone && index < activeStepIndex) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(10.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isExpired -> RubyRed
                                                isActive -> OrangeFlame
                                                isDone -> EmeraldGreen
                                                else -> Color(0xFF64748B)
                                            }
                                        )
                                )
                            }
                        }

                        // Connecting line track
                        if (index < timelineStages.size - 1) {
                            val nextDone = index + 1 <= activeStepIndex && !isExpired
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(2.dp)
                                    .background(
                                        if (nextDone) EmeraldGreen else Color(0xFF2D3748)
                                    )
                            )
                        }
                    }
                }

                // Custom matching labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    timelineStages.forEachIndexed { index, stage ->
                        val isActive = index == activeStepIndex && !isExpired
                        val isDone = index <= activeStepIndex && !isExpired
                        Text(
                            text = stage,
                            fontSize = 7.5.sp,
                            fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Medium,
                            color = when {
                                isExpired -> RubyRed.copy(alpha = 0.6f)
                                isActive -> OrangeFlame
                                isDone -> EmeraldGreen
                                else -> Color(0xFF64748B)
                            },
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.width(62.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = Color(0xFF334155), thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Footer: Address location geopin info and assigned partner NGO name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.2f)) {
                    Icon(Icons.Default.PinDrop, "Location", tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = donation.location,
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.End
                ) {
                    Icon(
                        imageVector = if (donation.ngoName != null) Icons.Default.VolunteerActivism else Icons.Default.HourglassEmpty,
                        contentDescription = "Matched partner status",
                        tint = if (donation.ngoName != null) AccentTeal else OrangeFlame,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = donation.ngoName ?: "Searching NGOs...",
                        color = if (donation.ngoName != null) PureWhite else OrangeFlame,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ====================================
// COMPONENT: IMPACT SUMMARY CARD ITEM
// ====================================
@Composable
fun ImpactSummaryItemCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifierHeight(modifier, 64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SlateDark),
        border = BorderStroke(1.dp, Color(0xFF2E384D))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label.uppercase(),
                    color = Color(0xFF64748B),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = value,
                    color = PureWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

// Helper block for fixing fixed card items height constraints safely
fun modifierHeight(mod: Modifier, dims: androidx.compose.ui.unit.Dp) = mod.height(dims)

// ====================================
// COMPONENT: DETAILED TRAJECTORY INDICATOR METRIC
// ====================================
@Composable
fun ReportIndicatorItem(
    label: String,
    value: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = value,
                color = PureWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = label,
                color = Color(0xFF64748B),
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ====================================
// COMPONENT: PROFESSIONAL EMPTY STATE BLOCK
// ====================================
@Composable
fun ProfessionalEmptyStateBlock(
    selectedFilter: String,
    onDonateClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SlateDark),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(EmeraldGreen.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FilterListOff,
                    contentDescription = null,
                    tint = EmeraldGreen,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "No Donations Found Yet",
                color = PureWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (selectedFilter == "All") {
                    "Your active donation registry is currently empty. Be the hero our community shelters need by listing a fresh surplus."
                } else {
                    "No donation posts match the filter \"$selectedFilter\". Try listing a fresh surplus or clear filters to view active paths."
                },
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Action button: Navigate to Donate Food
            Button(
                onClick = onDonateClick,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier.testTag("empty_donate_food_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = PureWhite
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Donate Surplus Food",
                        color = PureWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
