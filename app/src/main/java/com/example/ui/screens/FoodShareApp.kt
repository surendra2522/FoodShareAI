package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import com.example.ui.viewmodel.FoodShareViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodShareApp(viewModel: FoodShareViewModel = viewModel()) {
    var showSplash by remember { mutableStateOf(true) }
    val currentUser by viewModel.currentUser.collectAsState()
    var authScreenState by remember { mutableStateOf("login") } // "login", "register"

    // Primary Tab Selection
    var currentMainTab by remember { mutableStateOf("Home") } // "Home", "History", "AI Insights", "Profile"

    // Dialog state controllers
    var isChatActive by remember { mutableStateOf(false) }
    var showNotificationsPanel by remember { mutableStateOf(false) }
    var isCreatingDonation by remember { mutableStateOf(false) }

    val notificationsList by viewModel.notifications.collectAsState()
    val rawUnreadCount = notificationsList.size // Total notifications alert

    if (showSplash) {
        SplashScreen(onTimeout = { showSplash = false })
        return
    }

    if (currentUser == null) {
        // Render auth workflow
        when (authScreenState) {
            "login" -> {
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToRegister = { authScreenState = "register" },
                    onNavigateToAdminLogin = { authScreenState = "admin_login" },
                    onNavigateToResetPassword = { authScreenState = "reset_password" },
                    onLoginSuccess = { viewModel.clearMessages() }
                )
            }
            "register" -> {
                RegisterScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = { authScreenState = "login" },
                    onRegisterSuccess = { viewModel.clearMessages() }
                )
            }
            "admin_login" -> {
                AdminLoginScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = { authScreenState = "login" },
                    onLoginSuccess = { viewModel.clearMessages() }
                )
            }
            "reset_password" -> {
                ResetPasswordScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = { authScreenState = "login" },
                    onResetSuccess = {}
                )
            }
        }
        return
    }

    // --- Master App Container with dynamic custom bar & floating chat button ---
    val currentRole = currentUser?.role ?: "donor"

    LaunchedEffect(currentRole) {
        currentMainTab = "Home"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = "Main App Logo",
                            tint = EmeraldGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FoodShare AI",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                actions = {
                    // Role Badge display
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldGreen.copy(alpha = 0.25f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = currentRole.uppercase(),
                            color = EmeraldGreen,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Alerts Bell Button
                    Box(modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(onClick = { showNotificationsPanel = true }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Alert notifications panel",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        if (rawUnreadCount > 0) {
                            Badge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp),
                                containerColor = RubyRed,
                                contentColor = PureWhite
                            ) {
                                Text("$rawUnreadCount", fontSize = 9.sp)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            // High fidelity modern custom Bottom Navigation bar as specified
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            ) {
                val screens = if (currentRole == "donor") {
                    listOf(
                        Triple("Home", Icons.Default.Home, "Home screen"),
                        Triple("Donate Food", Icons.Default.AddCircle, "Request redistribution of excess food"),
                        Triple("My Donations", Icons.Default.History, "Track your active listing statuses"),
                        Triple("Profile", Icons.Default.Person, "Manage donor setup profiles")
                    )
                } else if (currentRole == "ngo") {
                    listOf(
                        Triple("Home", Icons.Default.Home, "Home screen"),
                        Triple("Available Food", Icons.Default.Fastfood, "Available Food listings"),
                        Triple("Active Pickups", Icons.Default.LocalShipping, "Active logistics pickups"),
                        Triple("Profile", Icons.Default.Person, "Settings profiles")
                    )
                } else {
                    listOf(
                        Triple("Home", Icons.Default.Home, "Home screen"),
                        Triple("Profile", Icons.Default.Person, "Settings profiles")
                    )
                }

                screens.forEach { (title, icon, desc) ->
                    val isSelected = currentMainTab == title
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentMainTab = title },
                        icon = {
                            Icon(imageVector = icon, contentDescription = desc)
                        },
                        label = {
                            Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldGreen,
                            selectedTextColor = EmeraldGreen,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.navigationBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main tabs transition container
            when (currentMainTab) {
                "Home" -> {
                    when (currentRole) {
                        "donor" -> {
                            DonorDashboard(
                                viewModel = viewModel,
                                onCreateDonationClick = { currentMainTab = "Donate Food" },
                                onMyDonationsClick = { currentMainTab = "My Donations" }
                            )
                        }
                        "ngo" -> {
                            NgoDashboard(
                                viewModel = viewModel,
                                onViewAvailableFoodClick = { currentMainTab = "Available Food" }
                            )
                        }
                        "admin" -> {
                            AdminDashboard(viewModel = viewModel)
                        }
                        else -> {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = "Unauthorized Access Attempt",
                                        tint = RubyRed,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Access Protection Violation",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = PureWhite
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Your profile is registered with role $currentRole and is prohibited from entering this administration terminal workstation.",
                                        fontSize = 13.sp,
                                        color = Color(0xFF94A3B8),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
                "Donate Food" -> {
                    CreateDonationScreen(
                        viewModel = viewModel,
                        onDonationCreated = {
                            currentMainTab = "My Donations"
                        }
                    )
                }
                "My Donations", "History" -> {
                    HistoryScreen(
                        viewModel = viewModel,
                        onDonateClick = { currentMainTab = "Donate Food" }
                    )
                }
                "Available Food" -> {
                    AvailableFoodScreen(viewModel = viewModel)
                }
                "Active Pickups" -> {
                    ActivePickupsScreen(viewModel = viewModel)
                }
                "AI Insights" -> {
                    AiInsightsScreen(viewModel = viewModel)
                }
                "Profile" -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        onLogoutClick = {
                            // Reset navigation route index
                            currentMainTab = "Home"
                        },
                        onHistoryClick = {
                            if (currentRole == "ngo") {
                                currentMainTab = "Active Pickups"
                            } else {
                                currentMainTab = "My Donations"
                            }
                        }
                    )
                }
            }

            // --- Floating Interactive Chatbot Panel Overlay --
            if (isChatActive) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkNavy.copy(alpha = 0.4f))
                            .clickable { isChatActive = false }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .fillMaxHeight(0.85f)
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(24.dp))
                                .background(LightGray)
                        ) {
                            ChatbotScreen(
                                viewModel = viewModel,
                                onDismiss = { isChatActive = false }
                            )
                        }
                    }
                }
            }

            // --- Alerts Dialog Popups Panel Overlay ---
            if (showNotificationsPanel) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkNavy.copy(alpha = 0.5f))
                            .clickable { showNotificationsPanel = false }
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .fillMaxHeight(0.7f)
                                .align(Alignment.Center),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "System Notifications",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkNavy
                                    )
                                    IconButton(onClick = { showNotificationsPanel = false }) {
                                        Icon(Icons.Default.Close, "Dismiss")
                                    }
                                }

                                Divider(color = GrayBorder)

                                if (notificationsList.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().weight(1f),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "No alerts inside inbox yet.",
                                            fontSize = 12.sp,
                                            color = MutedSlate,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        items(notificationsList) { alert ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = CardDefaults.cardColors(containerColor = LightEmerald)
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Text(
                                                        text = alert.title,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldGreen
                                                    )
                                                    Text(
                                                        text = alert.message,
                                                        fontSize = 11.sp,
                                                        color = SlateDark,
                                                        lineHeight = 16.sp,
                                                        modifier = Modifier.padding(top = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Create Donation Modal Dialog Panel Screen ---
            if (isCreatingDonation) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkNavy.copy(alpha = 0.5f))
                            .clickable { isCreatingDonation = false }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize(0.95f)
                                .align(Alignment.Center)
                                .clip(RoundedCornerShape(24.dp))
                                .background(LightGray)
                        ) {
                            Column {
                                // Secondary Top Nav Bar inside Model
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DarkNavy)
                                        .padding(vertical = 4.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Redistribute Excess Meal",
                                        color = PureWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { isCreatingDonation = false }) {
                                        Icon(Icons.Default.Close, "Dismiss Form Dialog", tint = PureWhite)
                                    }
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    CreateDonationScreen(
                                        viewModel = viewModel,
                                        onDonationCreated = {
                                            isCreatingDonation = false
                                            currentMainTab = "Home"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
