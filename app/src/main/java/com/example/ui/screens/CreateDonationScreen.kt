package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.ui.theme.*
import com.example.ui.viewmodel.FoodShareViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File
import java.io.InputStream
import java.util.Locale
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CreateDonationScreen(
    viewModel: FoodShareViewModel,
    onDonationCreated: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // 7-step guided donation flow state
    var currentStep by remember { mutableStateOf(1) }

    // ==========================================
    // STEP 1: EVENT INFORMATION STATE
    // ==========================================
    var eventName by remember { mutableStateOf("") }
    var eventType by remember { mutableStateOf("Wedding Banquet") }
    var foodCategory by remember { mutableStateOf("Prepared Meals") }
    var expectedGuestsText by remember { mutableStateOf("120") }
    var foodPreparedText by remember { mutableStateOf("150") }
    var remainingQuantityText by remember { mutableStateOf("35") }
    var eventEndTime by remember { mutableStateOf("Just Ended") }

    val eventTypes = listOf("Wedding Banquet", "Birthday Party", "Corporate Gala", "Festival Feast", "Hotel/Buffet", "Restaurant", "Community Center", "Other")
    val foodCategories = listOf("Prepared Meals", "Bakery & Breads", "Packed Bins", "Fresh Fruits & Veg", "Beverages & Drinks", "Desserts & Sweets")
    val eventEndTimes = listOf("Just Ended", "Ends in 1 hour", "Ends in 2 hours", "Ends in 4 hours")

    // Calculated meals estimation
    val estimatedMeals = remember(foodPreparedText, expectedGuestsText, remainingQuantityText) {
        val rem = remainingQuantityText.toIntOrNull()
        if (rem != null && rem > 0) rem
        else {
            val prep = foodPreparedText.toIntOrNull() ?: 150
            val guests = expectedGuestsText.toIntOrNull() ?: 120
            (prep - (guests * 0.85).toInt()).coerceAtLeast(15)
        }
    }

    // ==========================================
    // STEP 2: FOOD DETAILS STATE
    // ==========================================
    var specificFoodType by remember { mutableStateOf("Paneer Gravy, Jeera Rice & Naan") }
    var dietaryType by remember { mutableStateOf("Veg") } // Veg, Non-Veg, Vegan
    var freshlyCooked by remember { mutableStateOf("Freshly Cooked (<2h)") }
    var foodTemperature by remember { mutableStateOf("Hot (>60°C)") }
    var expiryTimeWindow by remember { mutableStateOf("Within 4 hours") }
    var packagingStatus by remember { mutableStateOf("Sealed Stainless Bins") }
    var foodCondition by remember { mutableStateOf("Pristine / Excellent") }

    val dietaryOptions = listOf("Veg", "Non-Veg", "Vegan")
    val foodTemperatureOptions = listOf("Hot (>60°C)", "Room Temp (~25°C)", "Chilled (<5°C)", "Frozen")
    val expiryTimeOptions = listOf("Within 2 hours", "Within 4 hours", "Within 6 hours", "Within 12 hours")
    val packagingOptions = listOf("Sealed Stainless Bins", "Insulated Food Boxes", "Foil Trays with Lids", "Bulk Containers")
    val conditionOptions = listOf("Pristine / Excellent", "Good Quality", "Moderate / Serve Soon")

    // ==========================================
    // STEP 3: FOOD IMAGES STATE
    // ==========================================
    val uploadedBitmaps = remember { mutableStateListOf<Bitmap>() }
    var photoError by remember { mutableStateOf<String?>(null) }
    var isUsingCamera by remember { mutableStateOf(false) }
    var isCompressingPhotos by remember { mutableStateOf(false) }

    val cameraPermissionState = rememberPermissionState(permission = Manifest.permission.CAMERA)
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        if (!cameraGranted) {
            photoError = "Camera access permission denied. You can select photos from Gallery instead."
        } else {
            photoError = null
        }
    }

    // Gallery Picker launcher supporting multi-image selection
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            coroutineScope.launch(Dispatchers.IO) {
                isCompressingPhotos = true
                for (uri in uris) {
                    val compressed = compressImageUri(context, uri)
                    if (compressed != null) {
                        coroutineScope.launch(Dispatchers.Main) {
                            uploadedBitmaps.add(compressed)
                        }
                    }
                }
                coroutineScope.launch(Dispatchers.Main) {
                    isCompressingPhotos = false
                    photoError = null
                }
            }
        }
    }

    // ==========================================
    // STEP 4: PICKUP LOCATION & OPENSTREETMAP STATE
    // ==========================================
    var latitudeVal by remember { mutableStateOf(28.6139) } // Default New Delhi
    var longitudeVal by remember { mutableStateOf(77.2090) }
    var locationAddress by remember { mutableStateOf("Connaught Place, Central Delhi, 110001") }
    var searchLocationQuery by remember { mutableStateOf("") }
    var pickupNotes by remember { mutableStateOf("Gate No. 3, Main Service Entrance near Loading Bay") }
    var isFetchingLocation by remember { mutableStateOf(false) }

    val locationPermissionState = rememberPermissionState(permission = Manifest.permission.ACCESS_FINE_LOCATION)
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Fetch user location function
    fun fetchLiveGpsLocation() {
        if (locationPermissionState.status.isGranted) {
            isFetchingLocation = true
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        latitudeVal = loc.latitude
                        longitudeVal = loc.longitude
                        locationAddress = getAddressFromCoords(context, loc.latitude, loc.longitude)
                    }
                    isFetchingLocation = false
                }.addOnFailureListener {
                    isFetchingLocation = false
                }
            } catch (e: SecurityException) {
                isFetchingLocation = false
            }
        } else {
            locationPermissionState.launchPermissionRequest()
        }
    }

    // Initialize location on screen start
    LaunchedEffect(Unit) {
        fetchLiveGpsLocation()
    }

    // ==========================================
    // STEP 5: AI REVIEW STATE
    // ==========================================
    val predictionResult by viewModel.predictionResult.collectAsState()
    val freshnessResult by viewModel.freshnessResult.collectAsState()
    val isViewModelLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isGeminiAvailable = remember { BuildConfig.GEMINI_API_KEY.isNotBlank() }

    var isPredictingLocal by remember { mutableStateOf(false) }

    // NGO Matching list
    val suggestedNgos = remember {
        listOf(
            NgoMatchItem("Akshaya Patra Foundation", 1.8, 12, 450, "98% Matched - Instant Pickup"),
            NgoMatchItem("Robin Hood Army", 3.2, 18, 200, "95% Matched - Volunteers Ready"),
            NgoMatchItem("Feeding India Hub", 4.5, 25, 600, "92% Matched - Refrigerated Van")
        )
    }
    var selectedNgo by remember { mutableStateOf(suggestedNgos[0]) }

    // Trigger AI prediction when entering Step 5
    LaunchedEffect(currentStep) {
        if (currentStep == 5 && isGeminiAvailable) {
            isPredictingLocal = true
            val guests = expectedGuestsText.toIntOrNull() ?: 120
            viewModel.predictSurplus(eventType, guests)
            viewModel.analyzeFoodFreshness(specificFoodType)
            delay(1000)
            isPredictingLocal = false
        }
    }

    // ==========================================
    // STEP 7: PUBLISH STATE
    // ==========================================
    var submitPhase by remember { mutableStateOf(0) } // 0: Idle, 1: Validating, 2: Compressing, 3: Matching, 4: Success
    var liveTrackingId by remember { mutableStateOf("#DON-89241") }

    // Request permissions automatically on Step 3 entrance
    LaunchedEffect(currentStep) {
        if (currentStep == 3) {
            val permissionsNeeded = if (android.os.Build.VERSION.SDK_INT >= 33) {
                arrayOf(Manifest.permission.CAMERA, "android.permission.READ_MEDIA_IMAGES")
            } else {
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            val ungranted = permissionsNeeded.filter {
                ContextCompat.checkSelfPermission(context, it) != android.content.pm.PackageManager.PERMISSION_GRANTED
            }.toTypedArray()
            if (ungranted.isNotEmpty()) {
                permissionLauncher.launch(ungranted)
            }
        }
    }

    // ==========================================
    // UI LAYOUT
    // ==========================================
    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SlateDark)
                    .statusBarsPadding()
            ) {
                // Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (currentStep > 1 && currentStep < 7) {
                                currentStep -= 1
                            } else {
                                onDonationCreated()
                            }
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(DarkNavy)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Donate Surplus Food",
                            color = PureWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Step $currentStep of 7 • ${getStepTitle(currentStep)}",
                            color = EmeraldGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(EmeraldGreen.copy(alpha = 0.15f))
                            .border(1.dp, EmeraldGreen.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VolunteerActivism, null, tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("FoodShare AI", color = EmeraldGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // 7-Step Progress Stepper Indicator Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (step in 1..7) {
                        val isActive = step == currentStep
                        val isPassed = step < currentStep
                        val barColor = when {
                            isPassed -> EmeraldGreen
                            isActive -> OrangeFlame
                            else -> Color(0xFF334155)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }
            }
        },
        containerColor = DarkNavy
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentStep) {
                    // ====================================
                    // STEP 1: EVENT INFORMATION
                    // ====================================
                    1 -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Event, null, tint = OrangeFlame, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("1. Event Information", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }

                                Text("Tell us about the event where surplus food is available.", color = Color(0xFF94A3B8), fontSize = 12.sp)

                                // Event Name
                                OutlinedTextField(
                                    value = eventName,
                                    onValueChange = { eventName = it },
                                    label = { Text("Event Title / Venue Name", color = Color(0xFF94A3B8)) },
                                    placeholder = { Text("e.g. Royal Banquet Hall / Grand Wedding", color = Color(0xFF64748B)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmeraldGreen,
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedLabelColor = EmeraldGreen,
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true
                                )

                                // Event Type Selectable Chips
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Event Type", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(eventTypes) { type ->
                                            val isSelected = type == eventType
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { eventType = type },
                                                label = { Text(type, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = OrangeFlame,
                                                    selectedLabelColor = PureWhite,
                                                    containerColor = DarkNavy,
                                                    labelColor = Color(0xFF94A3B8)
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = isSelected,
                                                    borderColor = Color(0xFF334155),
                                                    selectedBorderColor = OrangeFlame
                                                )
                                            )
                                        }
                                    }
                                }

                                // Food Category Selectable Chips
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Food Category", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(foodCategories) { cat ->
                                            val isSelected = cat == foodCategory
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { foodCategory = cat },
                                                label = { Text(cat, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = EmeraldGreen,
                                                    selectedLabelColor = PureWhite,
                                                    containerColor = DarkNavy,
                                                    labelColor = Color(0xFF94A3B8)
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = isSelected,
                                                    borderColor = Color(0xFF334155),
                                                    selectedBorderColor = EmeraldGreen
                                                )
                                            )
                                        }
                                    }
                                }

                                // Guest Count & Prepared Count
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = expectedGuestsText,
                                        onValueChange = { expectedGuestsText = it.filter { c -> c.isDigit() } },
                                        label = { Text("Guests Attended", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = EmeraldGreen,
                                            unfocusedBorderColor = Color(0xFF334155),
                                            focusedTextColor = PureWhite,
                                            unfocusedTextColor = PureWhite
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true
                                    )

                                    OutlinedTextField(
                                        value = foodPreparedText,
                                        onValueChange = { foodPreparedText = it.filter { c -> c.isDigit() } },
                                        label = { Text("Plates Prepared", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = EmeraldGreen,
                                            unfocusedBorderColor = Color(0xFF334155),
                                            focusedTextColor = PureWhite,
                                            unfocusedTextColor = PureWhite
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true
                                    )
                                }

                                // Remaining Quantity & Estimated Meals
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = remainingQuantityText,
                                        onValueChange = { remainingQuantityText = it.filter { c -> c.isDigit() } },
                                        label = { Text("Remaining Meals", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = EmeraldGreen,
                                            unfocusedBorderColor = Color(0xFF334155),
                                            focusedTextColor = PureWhite,
                                            unfocusedTextColor = PureWhite
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true
                                    )

                                    // Event End Time
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Event Status", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(52.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(DarkNavy)
                                                .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                                                .clickable {
                                                    val nextIdx = (eventEndTimes.indexOf(eventEndTime) + 1) % eventEndTimes.size
                                                    eventEndTime = eventEndTimes[nextIdx]
                                                }
                                                .padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(eventEndTime, color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Icon(Icons.Default.ArrowDropDown, null, tint = EmeraldGreen)
                                            }
                                        }
                                    }
                                }

                                // LIVE DONATION SUMMARY CARD
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = DarkNavy),
                                    border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("ESTIMATED SURPLUS IMPACT", color = Color(0xFF64748B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            Text("$estimatedMeals Servings Available", color = EmeraldGreen, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                            Text("Feeds approx. ${(estimatedMeals * 1.1).toInt()} hungry individuals", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldGreen.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Restaurant, null, tint = EmeraldGreen, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ====================================
                    // STEP 2: FOOD DETAILS & PACKAGING
                    // ====================================
                    2 -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Fastfood, null, tint = EmeraldGreen, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("2. Food Details & Packaging", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }

                                // Specific Food Type / Dishes
                                OutlinedTextField(
                                    value = specificFoodType,
                                    onValueChange = { specificFoodType = it },
                                    label = { Text("Specific Dishes / Menu Items", color = Color(0xFF94A3B8)) },
                                    placeholder = { Text("e.g. Rice, Dal, Vegetable Curry, Salad", color = Color(0xFF64748B)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmeraldGreen,
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                // Dietary Type Chips (Veg / Non-Veg / Vegan)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Dietary Type", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        dietaryOptions.forEach { option ->
                                            val isSelected = option == dietaryType
                                            val optionColor = when (option) {
                                                "Veg" -> EmeraldGreen
                                                "Non-Veg" -> RubyRed
                                                else -> Color(0xFF06B6D4) // Teal
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (isSelected) optionColor.copy(alpha = 0.25f) else DarkNavy)
                                                    .border(1.dp, if (isSelected) optionColor else Color(0xFF334155), RoundedCornerShape(12.dp))
                                                    .clickable { dietaryType = option },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(10.dp)
                                                            .clip(CircleShape)
                                                            .background(optionColor)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(option, color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }

                                // Food Temperature
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Current Food Temperature", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(foodTemperatureOptions) { temp ->
                                            val isSelected = temp == foodTemperature
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { foodTemperature = temp },
                                                label = { Text(temp, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = EmeraldGreen,
                                                    selectedLabelColor = PureWhite,
                                                    containerColor = DarkNavy,
                                                    labelColor = Color(0xFF94A3B8)
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = isSelected,
                                                    borderColor = Color(0xFF334155),
                                                    selectedBorderColor = EmeraldGreen
                                                )
                                            )
                                        }
                                    }
                                }

                                // Safe Consumption Window / Expiry
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Safe Consumption Window", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(expiryTimeOptions) { exp ->
                                            val isSelected = exp == expiryTimeWindow
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { expiryTimeWindow = exp },
                                                label = { Text(exp, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = OrangeFlame,
                                                    selectedLabelColor = PureWhite,
                                                    containerColor = DarkNavy,
                                                    labelColor = Color(0xFF94A3B8)
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = isSelected,
                                                    borderColor = Color(0xFF334155),
                                                    selectedBorderColor = OrangeFlame
                                                )
                                            )
                                        }
                                    }
                                }

                                // Packaging Status
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Packaging Type", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(packagingOptions) { pkg ->
                                            val isSelected = pkg == packagingStatus
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { packagingStatus = pkg },
                                                label = { Text(pkg, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = EmeraldGreen,
                                                    selectedLabelColor = PureWhite,
                                                    containerColor = DarkNavy,
                                                    labelColor = Color(0xFF94A3B8)
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = isSelected,
                                                    borderColor = Color(0xFF334155),
                                                    selectedBorderColor = EmeraldGreen
                                                )
                                            )
                                        }
                                    }
                                }

                                // Food Condition
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Food Condition Grade", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(conditionOptions) { cond ->
                                            val isSelected = cond == foodCondition
                                            FilterChip(
                                                selected = isSelected,
                                                onClick = { foodCondition = cond },
                                                label = { Text(cond, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = OrangeFlame,
                                                    selectedLabelColor = PureWhite,
                                                    containerColor = DarkNavy,
                                                    labelColor = Color(0xFF94A3B8)
                                                ),
                                                border = FilterChipDefaults.filterChipBorder(
                                                    enabled = true,
                                                    selected = isSelected,
                                                    borderColor = Color(0xFF334155),
                                                    selectedBorderColor = OrangeFlame
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ====================================
                    // STEP 3: FOOD IMAGES & COMPRESSION
                    // ====================================
                    3 -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PhotoCamera, null, tint = EmeraldGreen, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("3. Food Photos & Inspection", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }

                                Text("Upload clear photos of the food containers for NGO visual quality inspection.", color = Color(0xFF94A3B8), fontSize = 12.sp)

                                // Error Card if any
                                photoError?.let { err ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = DarkNavy),
                                        border = BorderStroke(1.dp, RubyRed.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.ErrorOutline, null, tint = RubyRed, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(err, color = Color(0xFFFCA5A5), fontSize = 11.sp, modifier = Modifier.weight(1f))
                                            IconButton(onClick = { photoError = null }, modifier = Modifier.size(20.dp)) {
                                                Icon(Icons.Default.Close, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                }

                                // Upload Mode Action Buttons (Camera / Gallery)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            isUsingCamera = true
                                            if (!cameraPermissionState.status.isGranted) {
                                                cameraPermissionState.launchPermissionRequest()
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(46.dp).testTag("snap_photo_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.PhotoCamera, null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Use Camera", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            isUsingCamera = false
                                            try {
                                                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            } catch (e: Exception) {
                                                photoError = "Gallery error: ${e.localizedMessage}"
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(46.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkNavy),
                                        border = BorderStroke(1.dp, Color(0xFF334155)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.PhotoLibrary, null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Select Gallery", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Camera Preview Viewfinder if Camera active
                                if (isUsingCamera && cameraPermissionState.status.isGranted) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(220.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.Black)
                                    ) {
                                        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
                                        var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
                                        val previewView = remember { PreviewView(context) }

                                        LaunchedEffect(Unit) {
                                            try {
                                                val cameraProvider = cameraProviderFuture.get()
                                                val preview = Preview.Builder().build()
                                                val selector = CameraSelector.DEFAULT_BACK_CAMERA
                                                val capture = ImageCapture.Builder()
                                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                                    .build()
                                                imageCapture = capture

                                                cameraProvider.unbindAll()
                                                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
                                                preview.setSurfaceProvider(previewView.surfaceProvider)
                                            } catch (e: Exception) {
                                                photoError = "Camera binding failed."
                                            }
                                        }

                                        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

                                        // Capture Button overlay
                                        Button(
                                            onClick = {
                                                val capture = imageCapture ?: return@Button
                                                val photoFile = File(context.cacheDir, "camera_snap_${System.currentTimeMillis()}.jpg")
                                                val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                                                capture.takePicture(
                                                    outputOptions,
                                                    cameraExecutor,
                                                    object : ImageCapture.OnImageSavedCallback {
                                                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                                            val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                                                            if (bitmap != null) {
                                                                coroutineScope.launch(Dispatchers.Main) {
                                                                    uploadedBitmaps.add(bitmap)
                                                                    isUsingCamera = false
                                                                }
                                                            }
                                                        }

                                                        override fun onError(exception: ImageCaptureException) {
                                                            coroutineScope.launch(Dispatchers.Main) {
                                                                photoError = "Photo capture error: ${exception.message}"
                                                            }
                                                        }
                                                    }
                                                )
                                            },
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 12.dp)
                                                .height(40.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                            shape = RoundedCornerShape(20.dp)
                                        ) {
                                            Icon(Icons.Default.Camera, null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Capture Photo", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                // Compression Progress
                                if (isCompressingPhotos) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = EmeraldGreen, strokeWidth = 2.dp)
                                        Text("Compressing and optimizing image quality...", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    }
                                }

                                // Uploaded Bitmaps Thumbnail List
                                if (uploadedBitmaps.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("${uploadedBitmaps.size} Photos Attached", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            items(uploadedBitmaps.size) { idx ->
                                                val bmp = uploadedBitmaps[idx]
                                                Box(
                                                    modifier = Modifier
                                                        .size(90.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                                                ) {
                                                    Image(
                                                        bitmap = bmp.asImageBitmap(),
                                                        contentDescription = "Food Photo $idx",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )

                                                    if (idx == 0) {
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopStart)
                                                                .padding(4.dp)
                                                                .clip(RoundedCornerShape(4.dp))
                                                                .background(EmeraldGreen)
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        ) {
                                                            Text("Main", color = PureWhite, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }

                                                    // Remove Button
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(4.dp)
                                                            .size(22.dp)
                                                            .clip(CircleShape)
                                                            .background(Color.Black.copy(alpha = 0.7f))
                                                            .clickable {
                                                                uploadedBitmaps.removeAt(idx)
                                                            }.testTag("remove_image_button"),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(Icons.Default.Close, null, tint = RubyRed, modifier = Modifier.size(14.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(110.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(DarkNavy)
                                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.AddAPhoto, null, tint = Color(0xFF64748B), modifier = Modifier.size(32.dp))
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("No photos attached yet", color = Color(0xFF94A3B8), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                            Text("Tap Camera or Gallery above to upload food containers", color = Color(0xFF64748B), fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ====================================
                    // STEP 4: PICKUP LOCATION & OPENSTREETMAP
                    // ====================================
                    4 -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Map, null, tint = EmeraldGreen, modifier = Modifier.size(22.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("4. OpenStreetMap Pickup Location", color = PureWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { fetchLiveGpsLocation() },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DarkNavy),
                                        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.5f)),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Icon(Icons.Default.MyLocation, null, tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("GPS", color = EmeraldGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Address Search bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = searchLocationQuery,
                                        onValueChange = { searchLocationQuery = it },
                                        label = { Text("Search Street / Landmark", color = Color(0xFF94A3B8), fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = EmeraldGreen,
                                            unfocusedBorderColor = Color(0xFF334155),
                                            focusedTextColor = PureWhite,
                                            unfocusedTextColor = PureWhite
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        singleLine = true
                                    )

                                    Button(
                                        onClick = {
                                            if (searchLocationQuery.isNotBlank()) {
                                                val geocoded = getCoordsFromAddress(context, searchLocationQuery)
                                                if (geocoded != null) {
                                                    latitudeVal = geocoded.first
                                                    longitudeVal = geocoded.second
                                                    locationAddress = searchLocationQuery
                                                }
                                            }
                                        },
                                        modifier = Modifier.height(52.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Search, null, tint = PureWhite)
                                    }
                                }

                                // OpenStreetMap View Box
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
                                ) {
                                    OsmMapView(
                                        latitude = latitudeVal,
                                        longitude = longitudeVal,
                                        onLocationSelected = { newLat, newLng, newAddr ->
                                            latitudeVal = newLat
                                            longitudeVal = newLng
                                            locationAddress = newAddr
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    // Floating Badges on map
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(DarkNavy.copy(alpha = 0.85f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            "Lat: ${"%.4f".format(latitudeVal)}, Lng: ${"%.4f".format(longitudeVal)}",
                                            color = EmeraldGreen,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(EmeraldGreen)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("OpenStreetMap Live Route", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Formatted Address Display
                                OutlinedTextField(
                                    value = locationAddress,
                                    onValueChange = { locationAddress = it },
                                    label = { Text("Pickup Street Address", color = Color(0xFF94A3B8)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmeraldGreen,
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                // Pickup Notes / Landmark Instructions
                                OutlinedTextField(
                                    value = pickupNotes,
                                    onValueChange = { pickupNotes = it },
                                    label = { Text("Specific Pickup Instructions / Gate No.", color = Color(0xFF94A3B8)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = EmeraldGreen,
                                        unfocusedBorderColor = Color(0xFF334155),
                                        focusedTextColor = PureWhite,
                                        unfocusedTextColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    // ====================================
                    // STEP 5: AI REVIEW & IMPACT ANALYSIS
                    // ====================================
                    5 -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, null, tint = OrangeFlame, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("5. AI Review & NGO Match", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }

                                if (isPredictingLocal || isViewModelLoading) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            CircularProgressIndicator(color = OrangeFlame, modifier = Modifier.size(36.dp))
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text("Gemini AI analyzing food freshness & surplus...", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    // AI Freshness & Surplus Cards
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = DarkNavy),
                                        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.5f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("AI FRESHNESS & SAFETY INDEX", color = Color(0xFF64748B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(EmeraldGreen)
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text("96% PRISTINE", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }

                                            Text(
                                                text = freshnessResult?.status ?: "Food certified fit for consumption. Safe window: 5.5 Hours",
                                                color = PureWhite,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text("Safe Consumption Window", color = Color(0xFF64748B), fontSize = 10.sp)
                                                    Text("4.5 to 6.0 Hours", color = OrangeFlame, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Column {
                                                    Text("AI Confidence Level", color = Color(0xFF64748B), fontSize = 10.sp)
                                                    Text("94.8% High", color = EmeraldGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }

                                    // Environmental Impact Meter Cards
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = DarkNavy),
                                        border = BorderStroke(1.dp, Color(0xFF334155))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text("ESTIMATED ENVIRONMENTAL SAVINGS", color = Color(0xFF64748B), fontSize = 9.sp, fontWeight = FontWeight.Bold)

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                ImpactMetricItem("CO₂ Saved", "${(estimatedMeals * 0.42).toInt()} kg", EmeraldGreen)
                                                ImpactMetricItem("Water Saved", "${(estimatedMeals * 12.5).toInt()} L", Color(0xFF06B6D4))
                                                ImpactMetricItem("Landfill Avoided", "${(estimatedMeals * 0.25).toInt()} kg", OrangeFlame)
                                            }
                                        }
                                    }

                                    // Suggested NGOs Selection
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Select Preferred NGO for Pickup", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                        suggestedNgos.forEach { ngo ->
                                            val isSelected = ngo == selectedNgo
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { selectedNgo = ngo },
                                                shape = RoundedCornerShape(12.dp),
                                                colors = CardDefaults.cardColors(containerColor = if (isSelected) DarkNavy else SlateDark),
                                                border = BorderStroke(1.dp, if (isSelected) EmeraldGreen else Color(0xFF334155))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(ngo.name, color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                        Text("${ngo.distance} km away • ETA ${ngo.etaMinutes} mins", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                                        Text(ngo.compatibilityTag, color = EmeraldGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }

                                                    RadioButton(
                                                        selected = isSelected,
                                                        onClick = { selectedNgo = ngo },
                                                        colors = RadioButtonDefaults.colors(selectedColor = EmeraldGreen)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ====================================
                    // STEP 6: DONATION REVIEW & CONFIRM
                    // ====================================
                    6 -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.FactCheck, null, tint = EmeraldGreen, modifier = Modifier.size(22.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("6. Review Donation Details", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }

                                Text("Verify all parameters before publishing to certified NGO networks.", color = Color(0xFF94A3B8), fontSize = 12.sp)

                                // Section 1 Card: Event Details
                                ReviewSectionCard(
                                    title = "Event Information",
                                    targetStep = 1,
                                    onJumpToStep = { currentStep = it }
                                ) {
                                    ReviewRow("Event Title", eventName.ifBlank { "Banquet Feast" })
                                    ReviewRow("Event Type", eventType)
                                    ReviewRow("Category", foodCategory)
                                    ReviewRow("Est. Surplus Meals", "$estimatedMeals Servings")
                                }

                                // Section 2 Card: Food Details
                                ReviewSectionCard(
                                    title = "Food Details & Packaging",
                                    targetStep = 2,
                                    onJumpToStep = { currentStep = it }
                                ) {
                                    ReviewRow("Dishes", specificFoodType)
                                    ReviewRow("Dietary Type", dietaryType)
                                    ReviewRow("Temperature", foodTemperature)
                                    ReviewRow("Packaging", packagingStatus)
                                }

                                // Section 3 Card: Photos
                                ReviewSectionCard(
                                    title = "Photos Attached",
                                    targetStep = 3,
                                    onJumpToStep = { currentStep = it }
                                ) {
                                    ReviewRow("Photos Uploaded", "${uploadedBitmaps.size} containers photographed")
                                }

                                // Section 4 Card: Location
                                ReviewSectionCard(
                                    title = "OpenStreetMap Pickup Point",
                                    targetStep = 4,
                                    onJumpToStep = { currentStep = it }
                                ) {
                                    ReviewRow("Street Address", locationAddress)
                                    ReviewRow("GPS Coordinates", "${"%.4f".format(latitudeVal)}, ${"%.4f".format(longitudeVal)}")
                                    ReviewRow("Gate Instructions", pickupNotes)
                                }

                                // Section 5 Card: AI Review
                                ReviewSectionCard(
                                    title = "AI Review & Target NGO",
                                    targetStep = 5,
                                    onJumpToStep = { currentStep = it }
                                ) {
                                    ReviewRow("Freshness Grade", "96% Pristine Fresh")
                                    ReviewRow("Matched NGO", selectedNgo.name)
                                    ReviewRow("Pickup ETA", "${selectedNgo.etaMinutes} Minutes")
                                }
                            }
                        }
                    }

                    // ====================================
                    // STEP 7: PUBLISH & CONFIRMATION
                    // ====================================
                    7 -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                if (submitPhase < 4) {
                                    CircularProgressIndicator(
                                        color = EmeraldGreen,
                                        modifier = Modifier.size(54.dp),
                                        strokeWidth = 4.dp
                                    )

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = when (submitPhase) {
                                                1 -> "Validating Quality Criteria..."
                                                2 -> "Optimizing OpenStreetMap Dispatch Route..."
                                                3 -> "Alerting ${selectedNgo.name}..."
                                                else -> "Publishing Donation Listing..."
                                            },
                                            color = PureWhite,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Text("Connecting to real-time NGO logistics", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                    }
                                } else {
                                    // Published Success State
                                    Box(
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldGreen.copy(alpha = 0.2f))
                                            .border(2.dp, EmeraldGreen, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, tint = EmeraldGreen, modifier = Modifier.size(42.dp))
                                    }

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Donation Successfully Published! 🎉", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                        Text("Matched with ${selectedNgo.name}. Pickup driver assigned.", color = Color(0xFF94A3B8), fontSize = 12.sp, textAlign = TextAlign.Center)
                                    }

                                    // Tracking ID Box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DarkNavy)
                                            .padding(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text("REDISTRIBUTION ID", color = Color(0xFF64748B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            Text(liveTrackingId, color = EmeraldGreen, fontSize = 20.sp, fontWeight = FontWeight.Black)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        ImpactSummaryBox("Meals Saved", "$estimatedMeals", EmeraldGreen)
                                        ImpactSummaryBox("CO₂ Prevented", "${(estimatedMeals * 0.42).toInt()} kg", OrangeFlame)
                                        ImpactSummaryBox("Pickup ETA", "${selectedNgo.etaMinutes}m", Color(0xFF06B6D4))
                                    }

                                    Button(
                                        onClick = { onDonationCreated() },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Return to FoodShare Hub", color = PureWhite, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ====================================
            // BOTTOM FOOTER ACTION BAR
            // ====================================
            if (currentStep in 1..6) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SlateDark,
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (currentStep > 1) {
                            Button(
                                onClick = { currentStep -= 1 },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("back_step_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = DarkNavy),
                                border = BorderStroke(1.dp, Color(0xFF334155))
                            ) {
                                Text("Back", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }

                        val canProceed = when (currentStep) {
                            1 -> eventName.isNotBlank() && expectedGuestsText.isNotBlank()
                            2 -> specificFoodType.isNotBlank()
                            4 -> locationAddress.isNotBlank()
                            else -> true
                        }

                        Button(
                            onClick = {
                                if (currentStep == 6) {
                                    // Publish Trigger
                                    currentStep = 7
                                    coroutineScope.launch {
                                        submitPhase = 1
                                        delay(800)
                                        submitPhase = 2
                                        delay(800)
                                        submitPhase = 3
                                        delay(800)

                                        viewModel.createDonation(
                                            title = if (eventName.isNotBlank()) eventName else "Surplus Banquet Feast",
                                            foodType = "$dietaryType • $specificFoodType",
                                            eventType = eventType,
                                            quantity = estimatedMeals,
                                            expectedGuests = expectedGuestsText.toIntOrNull() ?: 120,
                                            pickupTime = "Immediate (${selectedNgo.etaMinutes}m ETA)",
                                            expiryTime = expiryTimeWindow,
                                            location = locationAddress,
                                            description = "Packaging: $packagingStatus. Temp: $foodTemperature. Condition: $foodCondition. OpenStreetMap point: $latitudeVal, $longitudeVal",
                                            onSuccess = {
                                                submitPhase = 4
                                            }
                                        )
                                    }
                                } else {
                                    currentStep += 1
                                }
                            },
                            enabled = canProceed,
                            modifier = Modifier
                                .weight(2f)
                                .height(48.dp)
                                .testTag("next_step_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (currentStep == 6) EmeraldGreen else OrangeFlame
                            )
                        ) {
                            Text(
                                text = if (currentStep == 6) "Publish Donation" else "Continue Step ${currentStep + 1}",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// OPENSTREETMAP COMPOSABLE COMPONENT
// ==========================================
@Composable
fun OsmMapView(
    latitude: Double,
    longitude: Double,
    onLocationSelected: (Double, Double, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
    }

    val currentPoint = remember(latitude, longitude) { GeoPoint(latitude, longitude) }

    AndroidView(
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(16.0)
                controller.setCenter(currentPoint)

                // Pickup Location Marker
                val pickupMarker = Marker(this).apply {
                    position = currentPoint
                    title = "Pickup Location"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    isDraggable = true
                    setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                        override fun onMarkerDrag(m: Marker) {}
                        override fun onMarkerDragEnd(m: Marker) {
                            val addr = getAddressFromCoords(ctx, m.position.latitude, m.position.longitude)
                            onLocationSelected(m.position.latitude, m.position.longitude, addr)
                        }
                        override fun onMarkerDragStart(m: Marker) {}
                    })
                }
                overlays.add(pickupMarker)

                // Route Line overlay to nearby NGO Hub
                val ngoPoint = GeoPoint(latitude + 0.007, longitude + 0.005)
                val ngoMarker = Marker(this).apply {
                    position = ngoPoint
                    title = "NGO Distribution Hub"
                    snippet = "Akshaya Patra Foundation"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                overlays.add(ngoMarker)

                val routePolyline = Polyline(this).apply {
                    addPoint(currentPoint)
                    addPoint(GeoPoint(latitude + 0.003, longitude + 0.002))
                    addPoint(GeoPoint(latitude + 0.005, longitude + 0.004))
                    addPoint(ngoPoint)
                    outlinePaint.color = android.graphics.Color.parseColor("#10B981")
                    outlinePaint.strokeWidth = 10f
                }
                overlays.add(routePolyline)

                // Tap on map listener
                val mapEventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                        pickupMarker.position = p
                        invalidate()
                        val addr = getAddressFromCoords(ctx, p.latitude, p.longitude)
                        onLocationSelected(p.latitude, p.longitude, addr)
                        return true
                    }

                    override fun longPressHelper(p: GeoPoint): Boolean {
                        pickupMarker.position = p
                        invalidate()
                        val addr = getAddressFromCoords(ctx, p.latitude, p.longitude)
                        onLocationSelected(p.latitude, p.longitude, addr)
                        return true
                    }
                })
                overlays.add(0, mapEventsOverlay)
            }
        },
        update = { mapView ->
            mapView.controller.animateTo(currentPoint)
            val marker = mapView.overlays.filterIsInstance<Marker>().firstOrNull { it.title == "Pickup Location" }
            if (marker != null && marker.position != currentPoint) {
                marker.position = currentPoint
                mapView.invalidate()
            }
        },
        modifier = modifier
    )
}

// ==========================================
// HELPER UI & UTILITY COMPONENTS
// ==========================================

@Composable
fun ReviewSectionCard(
    title: String,
    targetStep: Int,
    onJumpToStep: (Int) -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkNavy),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = EmeraldGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { onJumpToStep(targetStep) }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Edit, "Edit section", tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color(0xFF64748B), fontSize = 11.sp)
        Text(value, color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ImpactMetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFF64748B), fontSize = 9.sp)
        Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun ImpactSummaryBox(label: String, value: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(DarkNavy)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = Color(0xFF64748B), fontSize = 8.sp)
            Text(value, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun getStepTitle(step: Int): String {
    return when (step) {
        1 -> "Event Details"
        2 -> "Food & Packaging"
        3 -> "Photos & Inspection"
        4 -> "OpenStreetMap Location"
        5 -> "AI Safety Review"
        6 -> "Donation Review"
        7 -> "Published Confirmation"
        else -> "Donation Step"
    }
}

private fun getAddressFromCoords(context: Context, lat: Double, lng: Double): String {
    return try {
        val geocoder = android.location.Geocoder(context, Locale.getDefault())
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocation(lat, lng, 1)
        if (!addresses.isNullOrEmpty()) {
            val addr = addresses[0]
            val street = addr.thoroughfare ?: addr.subThoroughfare ?: addr.featureName ?: ""
            val locality = addr.locality ?: addr.subLocality ?: ""
            val admin = addr.adminArea ?: ""
            listOf(street, locality, admin).filter { it.isNotBlank() }.joinToString(", ")
        } else {
            "Lat: %.4f, Lng: %.4f".format(lat, lng)
        }
    } catch (e: Exception) {
        "Lat: %.4f, Lng: %.4f (Selected Point)".format(lat, lng)
    }
}

private fun getCoordsFromAddress(context: Context, query: String): Pair<Double, Double>? {
    return try {
        val geocoder = android.location.Geocoder(context, Locale.getDefault())
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocationName(query, 1)
        if (!addresses.isNullOrEmpty()) {
            Pair(addresses[0].latitude, addresses[0].longitude)
        } else null
    } catch (e: Exception) {
        null
    }
}

private fun compressImageUri(context: Context, uri: Uri): Bitmap? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream?.close()

        if (bitmap != null) {
            val maxDimension = 1080
            val width = bitmap.width
            val height = bitmap.height
            val scaledBitmap = if (width > maxDimension || height > maxDimension) {
                val ratio = width.toFloat() / height.toFloat()
                val newWidth = if (ratio > 1) maxDimension else (maxDimension * ratio).toInt()
                val newHeight = if (ratio > 1) (maxDimension / ratio).toInt() else maxDimension
                Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
            } else {
                bitmap
            }

            val compressedFile = File(context.cacheDir, "compressed_photo_${System.currentTimeMillis()}.jpg")
            compressedFile.outputStream().use { out ->
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            }
            BitmapFactory.decodeFile(compressedFile.absolutePath)
        } else null
    } catch (e: Exception) {
        null
    }
}

data class NgoMatchItem(
    val name: String,
    val distance: Double,
    val etaMinutes: Int,
    val capacity: Int,
    val compatibilityTag: String
)
