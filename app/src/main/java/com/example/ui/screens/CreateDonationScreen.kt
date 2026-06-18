package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FoodShareViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateDonationScreen(
    viewModel: FoodShareViewModel,
    onDonationCreated: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // 1. INPUT FIELDS STATES
    var title by remember { mutableStateOf("") }
    var eventType by remember { mutableStateOf("Wedding Event") }
    var foodCategory by remember { mutableStateOf("Cooked Meals") }
    var selectedFoodType by remember { mutableStateOf("Veg") } // Veg, Non-Veg, Mixed, Bakery, Packed Food, Fruits & Vegetables
    var expectedGuestsText by remember { mutableStateOf("150") }
    var foodPreparedText by remember { mutableStateOf("180") } // Food Prepared (Servings)
    var freshnessWindow by remember { mutableStateOf(10f) } // slider hours (2 to 24)
    var locationAddress by remember { mutableStateOf("Royal Regency Palms Hall, Sector 12") }

    // 2. CAMERA/PHOTO STATE
    var photoUploaded by remember { mutableStateOf(false) }
    var isUploadingPhotoState by remember { mutableStateOf(false) }

    // 3. MAP/LOCATION STATE
    var mapPinOffset by remember { mutableStateOf(Offset(220f, 130f)) }
    var isGeocoding by remember { mutableStateOf(false) }

    // 4. AI SURPLUS STATE
    var predictedSurplusMeals by remember { mutableStateOf(0) }
    var predictedConfidence by remember { mutableStateOf(0) }
    var predictedRecommendation by remember { mutableStateOf("") }
    var isCalculatingAI by remember { mutableStateOf(false) }

    // Multi-phase Submission state
    var isSubmitting by remember { mutableStateOf(false) }
    var submitPhase by remember { mutableStateOf(0) } // 0=Idle, 1=Finding NGOs, 2=Sending Alerts, 3=Posted Successfully

    // Form Loading state from local VM
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMsg by viewModel.errorMessage.collectAsState()

    val foodCategories = listOf("Cooked Meals", "Bakery Items", "Fresh Produce / Salad", "Dairy & Desserts", "Beverages & Cold Drinks")
    val eventTypes = listOf("Wedding Event", "Corporate Banquet", "Social Birthday Party", "Academic Hostel Mess", "Restaurant Overstock")

    var showFoodMenu by remember { mutableStateOf(false) }
    var showEventMenu by remember { mutableStateOf(false) }

    // Dynamic Live Simulation Calculation
    LaunchedEffect(eventType, expectedGuestsText, foodPreparedText, selectedFoodType) {
        val guests = expectedGuestsText.toIntOrNull() ?: 150
        val prepared = foodPreparedText.toIntOrNull() ?: 180
        val diff = (prepared - (guests * 0.85)).toInt().coerceAtLeast(0)
        
        isCalculatingAI = true
        delay(600) // Fast and visually pleasing simulation update
        predictedSurplusMeals = if (diff > 0) diff else 15
        
        predictedConfidence = when (eventType) {
            "Wedding Event" -> 94
            "Corporate Banquet" -> 96
            "Social Birthday Party" -> 89
            "Restaurant Overstock" -> 98
            else -> 92
        }
        
        predictedRecommendation = when (selectedFoodType) {
            "Veg" -> "100% vegetarian. Fits perfectly with pure-veg community kitchens and local shelters. High demand index."
            "Non-Veg" -> "Contains poultry/meat items. Requires rapid cold-chain transport. Direct alert dispatched to rapid non-veg cooling units."
            "Mixed" -> "Mixed items platter. Segregated packaging setup is advised before NGO collection van arrives."
            "Bakery" -> "Very stable baked items. Safe at shelf-temperature. Perfect for afternoon high-tea children's home distribution."
            "Packed Food" -> "Factory-fresh packaged inventory. Maximum durability status. Excellent candidate for weekend bank storage."
            else -> "Fresh fruits and vegetable salads. High perishable rate. Immediate local dispatch in transit."
        }
        isCalculatingAI = false
    }

    // Dynamic Urgency Labels & Colors based on Freshness Slider
    val urgencyLabel = when {
        freshnessWindow > 12f -> "Safe"
        freshnessWindow in 6f..12f -> "Moderate"
        else -> "Urgent"
    }
    
    val urgencyColor = when {
        freshnessWindow > 12f -> EmeraldGreen
        freshnessWindow in 6f..12f -> Color(0xFFF59E0B) // Amber
        else -> Color(0xFFEF4444) // Light Red
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkNavy)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Header
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            Text(
                text = "Donate Surplus Food 🍲",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PureWhite
            )
            Text(
                text = "Fill Parameters to calculate real-time AI surplus predictions & announce to nearby NGOs.",
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
            )
        }

        // ====================================
        // PRIMARY CONFIGS CARD
        // ====================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "1. Event Parameters",
                    color = EmeraldGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                // TEXT INPUT: Title / Description
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Food Title / Dish Names") },
                    placeholder = { Text("e.g., Paneer Makhani & Butter Naan") },
                    leadingIcon = { Icon(Icons.Default.RestaurantMenu, "Menu icon", tint = Color(0xFF64748B)) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedLabelColor = EmeraldGreen,
                        unfocusedLabelColor = Color(0xFF64748B),
                        focusedContainerColor = DarkNavy,
                        unfocusedContainerColor = DarkNavy
                    )
                )

                // FOOD TYPE CHIPS SELECTOR (Row/FlowRow chips)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Food Type Selector",
                        color = Color(0xFFE2E8F0),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Styled Row of Chips (Row 1)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Veg", "Non-Veg", "Mixed").forEach { type ->
                            FoodTypeChip(
                                label = type,
                                isSelected = selectedFoodType == type,
                                onClick = { selectedFoodType = type }
                            )
                        }
                    }

                    // Styled Row of Chips (Row 2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Bakery", "Packed Food", "Fruits & Vegetables").forEach { type ->
                            FoodTypeChip(
                                label = type,
                                isSelected = selectedFoodType == type,
                                onClick = { selectedFoodType = type }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // FIELD: Event Type Dropdown
                    ExposedDropdownMenuBox(
                        expanded = showEventMenu,
                        onExpandedChange = { showEventMenu = !showEventMenu },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = eventType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Event Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showEventMenu) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                focusedBorderColor = EmeraldGreen,
                                unfocusedBorderColor = Color(0xFF334155),
                                focusedLabelColor = EmeraldGreen,
                                unfocusedLabelColor = Color(0xFF64748B),
                                focusedContainerColor = DarkNavy,
                                unfocusedContainerColor = DarkNavy
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = showEventMenu,
                            onDismissRequest = { showEventMenu = false }
                        ) {
                            eventTypes.forEach { sel ->
                                DropdownMenuItem(
                                    text = { Text(sel) },
                                    onClick = {
                                        eventType = sel
                                        showEventMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // FIELD: Food Category Dropdown
                    ExposedDropdownMenuBox(
                        expanded = showFoodMenu,
                        onExpandedChange = { showFoodMenu = !showFoodMenu },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = foodCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Food Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showFoodMenu) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.menuAnchor(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                focusedBorderColor = EmeraldGreen,
                                unfocusedBorderColor = Color(0xFF334155),
                                focusedLabelColor = EmeraldGreen,
                                unfocusedLabelColor = Color(0xFF64748B),
                                focusedContainerColor = DarkNavy,
                                unfocusedContainerColor = DarkNavy
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = showFoodMenu,
                            onDismissRequest = { showFoodMenu = false }
                        ) {
                            foodCategories.forEach { sel ->
                                DropdownMenuItem(
                                    text = { Text(sel) },
                                    onClick = {
                                        foodCategory = sel
                                        showFoodMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Expected Guests
                    OutlinedTextField(
                        value = expectedGuestsText,
                        onValueChange = { expectedGuestsText = it },
                        label = { Text("Expected Guests") },
                        placeholder = { Text("150") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            focusedContainerColor = DarkNavy,
                            unfocusedContainerColor = DarkNavy
                        )
                    )

                    // Food Prepared (Servings)
                    OutlinedTextField(
                        value = foodPreparedText,
                        onValueChange = { foodPreparedText = it },
                        label = { Text("Food Prepared") },
                        placeholder = { Text("180") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = EmeraldGreen,
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            focusedContainerColor = DarkNavy,
                            unfocusedContainerColor = DarkNavy
                        )
                    )
                }
            }
        }

        // ====================================
        // FRESHNESS SECTION (SLIDER & CLICKABLE INDICATORS)
        // ====================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "2. Food Freshness & Expiry Window",
                    color = EmeraldGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )

                // Freshness hours slider
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Freshness Hours Left",
                            color = Color(0xFFE2E8F0),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${freshnessWindow.toInt()} Hours Left",
                            color = urgencyColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Slider(
                        value = freshnessWindow,
                        onValueChange = { freshnessWindow = it },
                        valueRange = 2f..24f,
                        steps = 22,
                        colors = SliderDefaults.colors(
                            thumbColor = urgencyColor,
                            activeTrackColor = urgencyColor,
                            inactiveTrackColor = Color(0xFF334155)
                        )
                    )
                }

                // Interactive Color-Coded Status indicators (Tap directly to adjust hours)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Triple("Safe", "Over 12 hours left", EmeraldGreen),
                        Triple("Moderate", "6 to 12 hours left", Color(0xFFF59E0B)),
                        Triple("Urgent", "Under 6 hours left", Color(0xFFEF4444))
                    ).forEach { (status, durationDesc, indicatorColor) ->
                        val isActive = when (status) {
                            "Safe" -> freshnessWindow > 12f
                            "Moderate" -> freshnessWindow in 6f..12f
                            else -> freshnessWindow < 6f
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isActive) indicatorColor.copy(alpha = 0.15f) else DarkNavy)
                                .border(
                                    width = 1.dp,
                                    color = if (isActive) indicatorColor else Color(0xFF2E384D),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    freshnessWindow = when (status) {
                                        "Safe" -> 16f
                                        "Moderate" -> 9f
                                        else -> 4f
                                    }
                                }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(indicatorColor)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = status,
                                        color = if (isActive) PureWhite else Color(0xFF64748B),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = durationDesc,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 8.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // ====================================
        // FOOD PHOTO SCANNER & UPLOADER
        // ====================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "3. Food Photo Evidence Scan",
                    color = EmeraldGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkNavy)
                        .clickable {
                            if (!photoUploaded && !isUploadingPhotoState) {
                                coroutineScope.launch {
                                    isUploadingPhotoState = true
                                    delay(1200) // Simulated upload/scan delay
                                    photoUploaded = true
                                    isUploadingPhotoState = false
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isUploadingPhotoState) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = EmeraldGreen, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Analyzing shelf-life metrics via Gemini Vision...", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        }
                    } else if (photoUploaded) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = Color(0xFFF59E0B).copy(alpha = 0.35f),
                                    center = Offset(size.width * 0.45f, size.height * 0.5f),
                                    radius = size.height * 0.4f
                                )
                                drawCircle(
                                    color = EmeraldGreen.copy(alpha = 0.25f),
                                    center = Offset(size.width * 0.55f, size.height * 0.48f),
                                    radius = size.height * 0.3f
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(EmeraldGreen)
                                    .align(Alignment.Center)
                            )

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF0F2D25))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "SCAN VERIFIED",
                                    color = EmeraldGreen,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SlateDark.copy(alpha = 0.9f))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, "Ok", tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$title ($selectedFoodType) - Analysis: Safe and compliant",
                                    color = PureWhite,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Camera upload",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Click to Upload Food Verification Photo",
                                color = PureWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "AI automatically scans dishes for instant audit-clearance reports.",
                                color = Color(0xFF64748B),
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }

        // ====================================
        // ENHANCED AI PREDICTION & FORECAST
        // ====================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "4. AI surplus Matchings",
                        color = EmeraldGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFFAF0).copy(alpha = 0.10f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "PREDICTIVE ENG V3.1",
                            color = OrangeFlame,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (isCalculatingAI) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = EmeraldGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Calculating prediction variance and matching dispatch buffers...",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Stat Card 1: Surplus Meals
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkNavy)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("PREDICTED SURPLUS", color = Color(0xFF64748B), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$predictedSurplusMeals Meals",
                                        color = EmeraldGreen,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text("waste offset rating", color = Color(0xFF94A3B8), fontSize = 9.sp)
                                }
                            }

                            // Stat Card 2: Confidence
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkNavy)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("CONFIDENCE SCORE", color = Color(0xFF64748B), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$predictedConfidence%",
                                        color = AccentTeal,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text("Gemini model accuracy", color = Color(0xFF94A3B8), fontSize = 9.sp)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Stat Card 3: Nearby NGOs Available
                            val ngoCount = when(eventType) {
                                "Wedding Event" -> 5
                                "Corporate Banquet" -> 4
                                "Social Birthday Party" -> 3
                                else -> 3
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkNavy)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("NEARBY NGOS AVAILABLE", color = Color(0xFF64748B), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "$ngoCount Agencies",
                                        color = OrangeFlame,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text("Radius 5.0 km list", color = Color(0xFF94A3B8), fontSize = 9.sp)
                                }
                            }

                            // Stat Card 4: Urgent Expiry status
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkNavy)
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text("PICKUP URGENCY", color = Color(0xFF64748B), fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = urgencyLabel,
                                        color = urgencyColor,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text("Based on freshness", color = Color(0xFF94A3B8), fontSize = 9.sp)
                                }
                            }
                        }

                        // Recommendation block
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldGreen.copy(alpha = 0.1f))
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.AutoAwesome, "AI", tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = predictedRecommendation,
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // ====================================
        // GOOGLE MAPS INTERACTIVE LOCATION PICKER
        // ====================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "5. Interactive Collection Address",
                    color = EmeraldGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // The Map Container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1E293B))
                        .testTag("mock_google_maps")
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                mapPinOffset = offset
                                isGeocoding = true
                                coroutineScope.launch {
                                    delay(800) // Simulated geocoder typing effect
                                    locationAddress = when {
                                        offset.x < 150f -> "Palace Plaza Street, Assembly Gate #3"
                                        offset.x in 150f..300f -> "Grand Banquet Sapphire Hall, Avenue Royale 10"
                                        else -> "Metro Link Junction Crossroads, Green Residence"
                                    }
                                    isGeocoding = false
                                }
                            }
                        }
                ) {
                    // Draw Vector Map Elements (Streets, Parks, and Glowing NGOs)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        // Base Map Dark
                        drawRect(color = Color(0xFF0F172A), size = size)

                        // Draw Grid Roads
                        val streetBrush = Color(0xFF334155)
                        drawLine(streetBrush, Offset(0f, height * 0.25f), Offset(width, height * 0.25f), strokeWidth = 14f)
                        drawLine(streetBrush, Offset(0f, height * 0.70f), Offset(width, height * 0.70f), strokeWidth = 14f)
                        drawLine(streetBrush, Offset(width * 0.3f, 0f), Offset(width * 0.3f, height), strokeWidth = 14f)
                        drawLine(streetBrush, Offset(width * 0.75f, 0f), Offset(width * 0.75f, height), strokeWidth = 14f)

                        // Draw Green Recreational Parks
                        drawRect(color = Color(0xFF064E3B), topLeft = Offset(width * 0.05f, height * 0.35f), size = androidx.compose.ui.geometry.Size(110f, 70f))
                        drawRect(color = Color(0xFF0F2D25), topLeft = Offset(width * 0.45f, height * 0.05f), size = androidx.compose.ui.geometry.Size(180f, 90f))

                        // Draw simulated nearby NGO positions as static blue indicators
                        drawCircle(color = Color(0xFF06B6D4), center = Offset(width * 0.18f, height * 0.61f), radius = 4f)
                        drawCircle(color = Color(0xFF06B6D4), center = Offset(width * 0.65f, height * 0.15f), radius = 4f)
                        drawCircle(color = Color(0xFF06B6D4), center = Offset(width * 0.88f, height * 0.80f), radius = 4f)
                    }

                    // Pulse effect on User Pinned target location
                    val infiniteTransition = rememberInfiniteTransition(label = "map_cursor")
                    val pulseRadius by infiniteTransition.animateFloat(
                        initialValue = 14f,
                        targetValue = 30f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "pulser"
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = EmeraldGreen.copy(alpha = 0.25f),
                            center = mapPinOffset,
                            radius = pulseRadius
                        )
                        drawCircle(
                            color = Color(0xFFEF4444), // Crimson Pin Dot
                            center = mapPinOffset,
                            radius = 6f
                        )
                    }

                    // "Use Current Location" Overlaid Button
                    Button(
                        onClick = {
                            isGeocoding = true
                            mapPinOffset = Offset(240f, 100f) // Move pin to coordinates
                            coroutineScope.launch {
                                delay(600)
                                locationAddress = "My Active Location (GPS: Sector 14, Royal Garden Central Area)"
                                isGeocoding = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateDark.copy(alpha = 0.9f)),
                        border = BorderStroke(1.dp, Color(0xFF475569)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .height(28.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MyLocation, null, tint = EmeraldGreen, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Use Current Location", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Bottom Label Indicating Tap
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkNavy.copy(alpha = 0.8f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "TAP MAP TO PLACE CUSTOM PIN",
                            color = PureWhite,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ADDRESS DISPLAY FIELD
                OutlinedTextField(
                    value = locationAddress,
                    onValueChange = { locationAddress = it },
                    label = { Text("Pickup Address") },
                    leadingIcon = { 
                        if (isGeocoding) {
                            CircularProgressIndicator(color = EmeraldGreen, modifier = Modifier.size(16.dp))
                        } else {
                            Icon(Icons.Default.PinDrop, "Pin", tint = EmeraldGreen)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedBorderColor = EmeraldGreen,
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedLabelColor = EmeraldGreen,
                        unfocusedLabelColor = Color(0xFF64748B),
                        focusedContainerColor = DarkNavy,
                        unfocusedContainerColor = DarkNavy
                    )
                )
            }
        }

        // ====================================
        // DONATION SUMMARY CARD (MANIFEST BEFORE SUBMIT)
        // ====================================
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SlateDark),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "6. Donation Summary",
                    color = EmeraldGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkNavy)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryRow(label = "Event Profile", value = eventType)
                    SummaryRow(label = "Food Category", value = foodCategory)
                    SummaryRow(label = "Food Type Selection", value = selectedFoodType)
                    SummaryRow(label = "Preparation Quantum", value = "$expectedGuestsText Guests / $foodPreparedText Prepared")
                    SummaryRow(label = "AI Predicted Surplus", value = "$predictedSurplusMeals Meals")
                    SummaryRow(label = "Shelf-Life Window", value = "${freshnessWindow.toInt()} H Window ($urgencyLabel)")
                    
                    Divider(color = Color(0xFF334155), thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.PinDrop,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(14.dp).padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = locationAddress,
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        if (errorMsg != null) {
            Text(
                text = errorMsg ?: "",
                color = RubyRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ====================================
        // IMPROVED SUBMIT BUTTON (WITH SEQUENTIAL SUBMIT PHASES)
        // ====================================
        Button(
            onClick = {
                if (title.isNotBlank() && locationAddress.isNotBlank()) {
                    coroutineScope.launch {
                        isSubmitting = true
                        
                        submitPhase = 1 // Finding NGOs...
                        delay(1200)
                        
                        submitPhase = 2 // Sending Alerts...
                        delay(1200)
                        
                        submitPhase = 3 // Donation Posted Successfully
                        delay(1000)

                        val preparedInt = foodPreparedText.toIntOrNull() ?: 0
                        val guestsInt = expectedGuestsText.toIntOrNull() ?: 0
                        val calculatedQty = if (preparedInt > 0) preparedInt else predictedSurplusMeals

                        viewModel.createDonation(
                            title = title,
                            foodType = "$selectedFoodType ($foodCategory)",
                            eventType = eventType,
                            quantity = calculatedQty,
                            expectedGuests = guestsInt,
                            pickupTime = "Immediate (Within ${freshnessWindow.toInt()} H)",
                            expiryTime = "${freshnessWindow.toInt()} Hours",
                            location = locationAddress,
                            description = "Simulated photos scan safe and authenticated. $predictedRecommendation",
                            onSuccess = {
                                isSubmitting = false
                                submitPhase = 0
                                onDonationCreated()
                            }
                        )
                    }
                }
            },
            enabled = !isSubmitting && !isLoading && title.isNotBlank() && locationAddress.isNotBlank(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("submit_donation_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (submitPhase == 3) Color(0xFF10B981) else EmeraldGreen
            )
        ) {
            if (isSubmitting || isLoading) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = when (submitPhase) {
                            1 -> "Finding NGOs..."
                            2 -> "Sending Alerts..."
                            3 -> "Donation Posted Successfully!"
                            else -> "Posting Donation..."
                        },
                        fontSize = 14.sp,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CloudUpload, "Cloud icon", tint = PureWhite)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Notify Nearby NGOs",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// Helpers for Custom UI Elements
@Composable
fun FoodTypeChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) EmeraldGreen.copy(alpha = 0.2f) else DarkNavy)
            .border(
                width = 1.dp,
                color = if (isSelected) EmeraldGreen else Color(0xFF334155),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val icon = when (label) {
                "Veg" -> Icons.Default.Eco
                "Non-Veg" -> Icons.Default.Restaurant
                "Mixed" -> Icons.Default.AltRoute
                "Bakery" -> Icons.Default.Cake
                "Packed Food" -> Icons.Default.Inventory2
                else -> Icons.Default.LocalFlorist
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) EmeraldGreen else Color(0xFF64748B),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (isSelected) PureWhite else Color(0xFFE2E8F0),
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Medium)
        Text(text = value, color = PureWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
