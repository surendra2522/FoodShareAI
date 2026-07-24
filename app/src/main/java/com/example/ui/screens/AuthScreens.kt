package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.FoodShareViewModel
import com.example.ui.theme.*

@Composable
fun NeuralFoodBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "illustration_clock")
    val waveState by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveState"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Draw connected neural lines mirroring matching networks
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val points = listOf(
                Pair(width * 0.12f, height * 0.18f),
                Pair(width * 0.88f, height * 0.12f),
                Pair(width * 0.30f, height * 0.42f),
                Pair(width * 0.78f, height * 0.52f),
                Pair(width * 0.15f, height * 0.76f),
                Pair(width * 0.85f, height * 0.82f),
                Pair(width * 0.50f, height * 0.90f)
            )

            val offsetMultiplier = 16f

            for (i in points.indices) {
                val p1 = points[i]
                val dy1 = kotlin.math.sin(waveState + i) * offsetMultiplier
                val dx1 = kotlin.math.cos(waveState + i) * offsetMultiplier
                
                for (j in i + 1 until points.size) {
                    val p2 = points[j]
                    val dy2 = kotlin.math.sin(waveState + j) * offsetMultiplier
                    val dx2 = kotlin.math.cos(waveState + j) * offsetMultiplier
                    
                    val distSq = (p1.first - p2.first) * (p1.first - p2.first) + (p1.second - p2.second) * (p1.second - p2.second)
                    if (distSq < (width * 0.65f) * (width * 0.65f)) {
                        drawLine(
                            color = Color(0xFF10B981).copy(alpha = 0.05f),
                            start = androidx.compose.ui.geometry.Offset(p1.first + dx1, p1.second + dy1),
                            end = androidx.compose.ui.geometry.Offset(p2.first + dx2, p2.second + dy2),
                            strokeWidth = 2.5f
                        )
                    }
                }
            }
        }

        // Floating low opacity icons representing the food rescue mission
        val floatingItems = remember {
            listOf(
                Triple(Icons.Default.Restaurant, 0.12f, 0.18f),
                Triple(Icons.Default.Eco, 0.88f, 0.12f),
                Triple(Icons.Default.Share, 0.30f, 0.42f),
                Triple(Icons.Default.VolunteerActivism, 0.78f, 0.52f),
                Triple(Icons.Default.Handshake, 0.15f, 0.76f),
                Triple(Icons.Default.Psychology, 0.85f, 0.82f)
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val pxWidth = maxWidth
            val pxHeight = maxHeight
            
            floatingItems.forEachIndexed { index, (icon, xFactor, yFactor) ->
                val oscillationY = (blueWaveOscillation(waveState, index * 0.8f) * 12f).dp
                val oscillationX = (blueWaveOscillation(waveState + 2f, index * 1.2f) * 10f).dp

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF10B981).copy(alpha = 0.04f),
                    modifier = Modifier
                        .offset(
                            x = pxWidth * xFactor + oscillationX,
                            y = pxHeight * yFactor + oscillationY
                        )
                        .size(34.dp)
                )
            }
        }
    }
}

private fun blueWaveOscillation(waveState: Float, phase: Float): Float {
    return kotlin.math.sin(waveState + phase)
}

@Composable
fun LoginScreen(
    viewModel: FoodShareViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToAdminLogin: () -> Unit,
    onNavigateToResetPassword: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("shangrila@hotel.com") }
    var password by remember { mutableStateOf("password") }
    var selectedRole by remember { mutableStateOf("donor") }
    var showPassword by remember { mutableStateOf(false) }

    var emailDirty by remember { mutableStateOf(false) }
    var passwordDirty by remember { mutableStateOf(false) }

    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
    val isEmailValid = email.isEmpty() || emailRegex.matches(email.trim())
    val isPasswordValid = password.isEmpty() || password.length >= 6

    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF090D16),
                        Color(0xFF0F172A)
                    )
                )
            )
    ) {
        // Dynamic illustration backplane
        NeuralFoodBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Premium Interlocking Logo Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(EmeraldGreen.copy(alpha = 0.25f), Color.Transparent)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "FoodShare Logo",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "FoodShareAI",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = PureWhite
                )
            }

            Text(
                text = "AI-Powered Smart Food Redistribution",
                color = EmeraldGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, bottom = 32.dp)
            )

            // Login Premium Glassmorphism Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_card")
                    .shadow(
                        elevation = 16.dp,
                        spotColor = EmeraldGreen.copy(alpha = 0.15f),
                        ambientColor = Color.Black,
                        shape = RoundedCornerShape(28.dp)
                    ),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B).copy(alpha = 0.65f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.02f)
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Welcome Back",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Continue your food redistribution mission",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 24.dp)
                    )

                    // Role Selector
                    Text(
                        text = "Choose Your Role Portal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        letterSpacing = 0.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            Triple("donor", "Donor", Icons.Default.VolunteerActivism),
                            Triple("ngo", "NGO", Icons.Default.Handshake)
                        ).forEach { (roleKey, label, icon) ->
                            val isSelected = selectedRole == roleKey
                            val scale by animateFloatAsState(
                                targetValue = if (isSelected) 1.05f else 0.97f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                                label = "scale"
                            )

                            Card(
                                onClick = {
                                    selectedRole = roleKey 
                                    email = if (roleKey == "donor") "shangrila@hotel.com" else "contact@hopehouse.org"
                                    password = "password"
                                    emailDirty = false
                                    passwordDirty = false
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .scale(scale)
                                    .testTag("role_${roleKey}_tab")
                                    .shadow(
                                        elevation = if (isSelected) 8.dp else 0.dp,
                                        spotColor = EmeraldGreen.copy(alpha = 0.3f),
                                        ambientColor = Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) Color(0xFF0F172A) else Color(0x3D0F172A)
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = if (isSelected) {
                                            listOf(EmeraldGreen, Color(0xFF34D399))
                                        } else {
                                            listOf(Color(0xFF334155).copy(alpha = 0.6f), Color(0xFF1E293B).copy(alpha = 0.4f))
                                        }
                                    )
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    val iconTint = if (isSelected) EmeraldGreen else Color(0xFF64748B)
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                color = if (isSelected) EmeraldGreen.copy(alpha = 0.12f) else Color.Transparent,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            tint = iconTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) PureWhite else Color(0xFF64748B)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Input email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { 
                            email = it
                            emailDirty = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input"),
                        label = { Text("Email Address") },
                        placeholder = { Text("restaurant@hotel.com") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF64748B)) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        isError = emailDirty && (!isEmailValid || email.isBlank()),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            errorTextColor = RubyRed,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            errorBorderColor = RubyRed,
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f),
                            focusedPlaceholderColor = Color(0xFF475569),
                            unfocusedPlaceholderColor = Color(0xFF475569)
                        )
                    )

                    if (emailDirty && email.isBlank()) {
                        Text(
                            text = "Email address cannot be empty",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    } else if (emailDirty && !isEmailValid) {
                        Text(
                            text = "Please enter a valid email address",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Input password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { 
                            password = it
                            passwordDirty = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input"),
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = Color(0xFF64748B)) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle password visibility",
                                    tint = Color(0xFF64748B)
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        isError = passwordDirty && (!isPasswordValid || password.isBlank()),
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            errorTextColor = RubyRed,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            errorBorderColor = RubyRed,
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f),
                            focusedPlaceholderColor = Color(0xFF475569),
                            unfocusedPlaceholderColor = Color(0xFF475569)
                        )
                    )

                    if (passwordDirty && password.isBlank()) {
                        Text(
                            text = "Password cannot be empty",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    } else if (passwordDirty && !isPasswordValid) {
                        Text(
                            text = "Password must be at least 6 characters",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Forgot Password link
                    Text(
                        text = "Forgot Password?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreen,
                        modifier = Modifier
                            .align(Alignment.End)
                            .clickable { onNavigateToResetPassword() }
                            .padding(vertical = 4.dp)
                            .testTag("forgot_password_link")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Visual Quick-Fill Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selectedRole == "donor") {
                                    email = "shangrila@hotel.com"
                                } else {
                                    email = "contact@hopehouse.org"
                                }
                                password = "password"
                                emailDirty = false
                                passwordDirty = false
                            }
                            .testTag("autofill_suggest_card"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = EmeraldGreen.copy(alpha = 0.08f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = EmeraldGreen.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolunteerActivism,
                                    contentDescription = "Quick Fill",
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (selectedRole == "donor") "Autofill Demo Donor" else "Autofill Demo NGO",
                                        color = PureWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = if (selectedRole == "donor") "shangrila@hotel.com" else "contact@hopehouse.org",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Text(
                                text = "TAP",
                                color = EmeraldGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Error Message indicator
                    errorMessage?.let {
                        Text(
                            text = it,
                            color = RubyRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Premium Gradient Action Button
                    val isEmailInputValid = email.isNotBlank() && emailRegex.matches(email.trim())
                    val isPasswordInputValid = password.length >= 6
                    val isFormComplete = email.isNotBlank() && password.isNotBlank()
                    val buttonBrush = if (isFormComplete && !isLoading) {
                        Brush.horizontalGradient(
                            colors = listOf(EmeraldGreen, Color(0xFF059669))
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF334155), Color(0xFF1E293B))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(buttonBrush)
                            .clickable(enabled = !isLoading) {
                                emailDirty = true
                                passwordDirty = true
                                if (email.isBlank() || password.isBlank()) {
                                    viewModel.setErrorMessage("Please enter both email address and password.")
                                } else if (!isEmailInputValid) {
                                    viewModel.setErrorMessage("Please enter a valid email address.")
                                } else if (!isPasswordInputValid) {
                                    viewModel.setErrorMessage("Password must be at least 6 characters.")
                                } else {
                                    viewModel.login(email.trim(), password, selectedRole) {
                                        onLoginSuccess()
                                    }
                                }
                            }
                            .testTag("submit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                Text(
                                    text = "Authenticating...",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                        } else {
                            Text(
                                "Sign In",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFormComplete) PureWhite else Color(0xFF94A3B8)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Clean Account Creation section
                    Text(
                        text = "Don't have an account?",
                        fontSize = 14.sp,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TextButton(
                        onClick = { onNavigateToRegister() },
                        modifier = Modifier.testTag("create_account_btn")
                    ) {
                        Text(
                            text = "Create Account",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Admin Access Section as a small, professional text link
            TextButton(
                onClick = { onNavigateToAdminLogin() },
                modifier = Modifier.testTag("admin_access_link")
            ) {
                Text(
                    text = "Admin Access",
                    color = Color(0xFF64748B),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun RegisterScreen(
    viewModel: FoodShareViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("donor") }

    var nameDirty by remember { mutableStateOf(false) }
    var emailDirty by remember { mutableStateOf(false) }
    var passwordDirty by remember { mutableStateOf(false) }

    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    val isNameValid = name.trim().length >= 3
    val isEmailValid = email.isEmpty() || emailRegex.matches(email.trim())
    val isPasswordValid = password.isEmpty() || password.length >= 6

    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF090D16),
                        Color(0xFF0F172A)
                    )
                )
            )
    ) {
        NeuralFoodBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Logo Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(EmeraldGreen.copy(alpha = 0.25f), Color.Transparent)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "FoodShare Logo",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "FoodShareAI",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = PureWhite
                )
            }

            Text(
                text = "Join our Save-Food Mission",
                color = EmeraldGreen,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, bottom = 32.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_card")
                    .shadow(
                        elevation = 16.dp,
                        spotColor = EmeraldGreen.copy(alpha = 0.15f),
                        ambientColor = Color.Black,
                        shape = RoundedCornerShape(28.dp)
                    ),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B).copy(alpha = 0.65f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.02f)
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Create Account",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Role selector segment
                    Text(
                        text = "Register as a ...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F172A))
                            .padding(2.dp)
                    ) {
                        listOf("donor" to "Donor", "ngo" to "NGO").forEach { (roleKey, label) ->
                            val isSelected = selectedRole == roleKey
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) EmeraldGreen else Color.Transparent)
                                    .clickable { selectedRole = roleKey }
                                    .testTag("reg_role_${roleKey}_tab"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PureWhite else Color(0xFF64748B)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Full name
                    OutlinedTextField(
                        value = name,
                        onValueChange = { 
                            name = it
                            nameDirty = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_input"),
                        label = { Text("Full Name / Organization") },
                        placeholder = { Text("e.g. Marriott Grand") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = Color(0xFF64748B)) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        isError = nameDirty && (!isNameValid || name.isBlank()),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            errorTextColor = RubyRed,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            errorBorderColor = RubyRed,
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f),
                            focusedPlaceholderColor = Color(0xFF475569),
                            unfocusedPlaceholderColor = Color(0xFF475569)
                        )
                    )

                    if (nameDirty && name.isBlank()) {
                        Text(
                            text = "Name cannot be empty",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    } else if (nameDirty && !isNameValid) {
                        Text(
                            text = "Name must be at least 3 characters",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Email Address
                    OutlinedTextField(
                        value = email,
                        onValueChange = { 
                            email = it
                            emailDirty = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_email_input"),
                        label = { Text("Email Address") },
                        placeholder = { Text("e.g. food@org.com") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF64748B)) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        isError = emailDirty && (!isEmailValid || email.isBlank()),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            errorTextColor = RubyRed,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            errorBorderColor = RubyRed,
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f),
                            focusedPlaceholderColor = Color(0xFF475569),
                            unfocusedPlaceholderColor = Color(0xFF475569)
                        )
                    )

                    if (emailDirty && email.isBlank()) {
                        Text(
                            text = "Email address cannot be empty",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    } else if (emailDirty && !isEmailValid) {
                        Text(
                            text = "Please enter a valid email address",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Security Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { 
                            password = it
                            passwordDirty = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reg_password_input"),
                        label = { Text("Security Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = Color(0xFF64748B)) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        isError = passwordDirty && (!isPasswordValid || password.isBlank()),
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            errorTextColor = RubyRed,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            errorBorderColor = RubyRed,
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f),
                            focusedPlaceholderColor = Color(0xFF475569),
                            unfocusedPlaceholderColor = Color(0xFF475569)
                        )
                    )

                    if (passwordDirty && password.isBlank()) {
                        Text(
                            text = "Password cannot be empty",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    } else if (passwordDirty && !isPasswordValid) {
                        Text(
                            text = "Password must be at least 6 characters",
                            color = RubyRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Error text
                    errorMessage?.let {
                        Text(
                            text = it,
                            color = RubyRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Register Button submit
                    val isRegFormValid = name.isNotBlank() && isNameValid && email.isNotBlank() && isEmailValid && password.length >= 6
                    val isFormComplete = name.isNotBlank() && email.isNotBlank() && password.isNotBlank()
                    val regButtonBrush = if (isFormComplete && !isLoading) {
                        Brush.horizontalGradient(
                            colors = listOf(EmeraldGreen, Color(0xFF059669))
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF334155), Color(0xFF1E293B))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(regButtonBrush)
                            .clickable(enabled = !isLoading) {
                                nameDirty = true
                                emailDirty = true
                                passwordDirty = true
                                if (name.isBlank() || email.isBlank() || password.isBlank()) {
                                    viewModel.setErrorMessage("Please fill in all registration fields.")
                                } else if (!isNameValid) {
                                    viewModel.setErrorMessage("Name must be at least 3 characters.")
                                } else if (!isEmailValid) {
                                    viewModel.setErrorMessage("Please enter a valid email address.")
                                } else if (!isPasswordValid) {
                                    viewModel.setErrorMessage("Password must be at least 6 characters.")
                                } else {
                                    viewModel.register(email.trim(), name, password, selectedRole) {
                                        onRegisterSuccess()
                                    }
                                }
                            }
                            .testTag("register_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = "Create Account", 
                                fontSize = 16.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = if (isFormComplete) PureWhite else Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Navigation to Login Screen
            Text(
                text = "Already have an account?",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
                onClick = { onNavigateToLogin() },
                modifier = Modifier.testTag("navigate_to_login")
            ) {
                Text(
                    text = "Sign In",
                    color = EmeraldGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ForgotPasswordDialog(onDismiss: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Secure Password Recovery",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isSubmitted) {
                    Text(
                        text = "A recovery link has been simulated & dispatched to: $email. Please retrieve instructions inside your mailbox.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        text = "Input your registered recovery email and we will issue reset instructions directly via local mock gateway.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Registered Email") },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        },
        confirmButton = {
            if (isSubmitted) {
                TextButton(onClick = onDismiss) {
                    Text("OK", color = EmeraldGreen, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                     onClick = { isSubmitted = true },
                     enabled = email.isNotBlank(),
                     colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                ) {
                    Text("Recover Password")
                }
            }
        },
        dismissButton = {
            if (!isSubmitted) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun AdminLoginScreen(
    viewModel: FoodShareViewModel,
    onNavigateToLogin: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("admin@foodshare.com") }
    var password by remember { mutableStateOf("password") }
    var showPassword by remember { mutableStateOf(false) }

    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF020617),
                        Color(0xFF0F172A)
                    )
                )
            )
    ) {
        // Dynamic background
        NeuralFoodBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Premium Admin Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(RubyRed.copy(alpha = 0.25f), Color.Transparent)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Admin Logo",
                        tint = RubyRed,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Admin Portal",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    color = PureWhite
                )
            }

            Text(
                text = "FoodShareAI Enterprise Control Console",
                color = RubyRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.4.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, bottom = 32.dp)
            )

            // Premium Glassmorphism Card for Admin Authentication
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_login_card")
                    .shadow(
                        elevation = 16.dp,
                        spotColor = RubyRed.copy(alpha = 0.15f),
                        ambientColor = Color.Black,
                        shape = RoundedCornerShape(28.dp)
                    ),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1E293B).copy(alpha = 0.7f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.02f)
                        )
                    )
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "System Authentication",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = "Enter administrator credentials below",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 24.dp)
                    )

                    // Email Input
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_username_input"),
                        label = { Text("Admin Email") },
                        placeholder = { Text("admin@foodshare.com") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF64748B)) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = RubyRed,
                            focusedLabelColor = RubyRed,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f),
                            focusedPlaceholderColor = Color(0xFF475569),
                            unfocusedPlaceholderColor = Color(0xFF475569)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password Input
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input"),
                        label = { Text("Control Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password", tint = Color(0xFF64748B)) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle password visibility",
                                    tint = Color(0xFF64748B)
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedBorderColor = RubyRed,
                            focusedLabelColor = RubyRed,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f),
                            focusedPlaceholderColor = Color(0xFF475569),
                            unfocusedPlaceholderColor = Color(0xFF475569)
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Visual Quick-Fill for Admin
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                email = "admin@foodshare.com"
                                password = "password"
                            }
                            .testTag("admin_autofill_suggest_card"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = RubyRed.copy(alpha = 0.08f)
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            width = 1.dp,
                            color = RubyRed.copy(alpha = 0.25f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Quick Admin Fill",
                                    tint = RubyRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Autofill Administrator Account",
                                        color = PureWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "admin@foodshare.com",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Text(
                                text = "TAP",
                                color = RubyRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Error Message indicator
                    errorMessage?.let {
                        Text(
                            text = it,
                            color = RubyRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    // Secure Login Submit Button
                    val isAdminFormValid = email.isNotBlank() && password.isNotBlank()
                    val buttonBrush = if (isAdminFormValid && !isLoading) {
                        Brush.horizontalGradient(
                            colors = listOf(RubyRed, Color(0xFFB91C1C))
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF334155), Color(0xFF1E293B))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(buttonBrush)
                            .clickable(enabled = !isLoading) {
                                if (email.isBlank() || password.isBlank()) {
                                    viewModel.setErrorMessage("Please enter both admin email and password.")
                                } else {
                                    viewModel.login(email.trim(), password, "admin") {
                                        onLoginSuccess()
                                    }
                                }
                            }
                            .testTag("admin_submit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                                Text(
                                    text = "Authorizing...",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                        } else {
                            Text(
                                "Sign In to Admin Console",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAdminFormValid) PureWhite else Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Navigation back to Main Portal login
            TextButton(
                onClick = { onNavigateToLogin() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_exit_link")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Return to Main Portal",
                        color = EmeraldGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ResetPasswordScreen(
    viewModel: FoodShareViewModel,
    onNavigateToLogin: () -> Unit,
    onResetSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var emailDirty by remember { mutableStateOf(false) }
    var newPasswordDirty by remember { mutableStateOf(false) }
    var confirmPasswordDirty by remember { mutableStateOf(false) }

    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    val isEmailValid = email.isEmpty() || emailRegex.matches(email.trim())
    val isNewPasswordValid = newPassword.isEmpty() || newPassword.length >= 6
    val isConfirmPasswordValid = confirmPassword.isEmpty() || confirmPassword == newPassword

    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF090D16),
                        Color(0xFF0F172A)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        NeuralFoodBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // AI Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VolunteerActivism,
                    contentDescription = "FoodShare AI Logo",
                    tint = EmeraldGreen,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "FoodShareAI",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureWhite
                )
            }

            Text(
                text = "Secure Password Transformation Portal",
                fontSize = 12.sp,
                color = EmeraldGreen,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Container Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F172A).copy(alpha = 0.85f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Reset Password",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Update your credentials securely to regain access",
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    // Email field
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailDirty = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_email_input"),
                        label = { Text("Email Address") },
                        placeholder = { Text("contact@hopehouse.org") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = "Email", tint = Color(0xFF64748B)) },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        isError = emailDirty && (!isEmailValid || email.isBlank()),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            errorTextColor = RubyRed,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            errorBorderColor = RubyRed,
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f)
                        )
                    )

                    if (emailDirty && email.isBlank()) {
                        Text(
                            text = "Email address cannot be empty",
                            color = RubyRed,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // New Password field
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            newPasswordDirty = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_new_password_input"),
                        label = { Text("New Password") },
                        placeholder = { Text("At least 6 characters") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "New Password", tint = Color(0xFF64748B)) },
                        trailingIcon = {
                            IconButton(onClick = { showNewPassword = !showNewPassword }) {
                                Icon(
                                    imageVector = if (showNewPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle password visibility",
                                    tint = Color(0xFF64748B)
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        isError = newPasswordDirty && (!isNewPasswordValid || newPassword.isBlank()),
                        visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            errorTextColor = RubyRed,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            errorBorderColor = RubyRed,
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f)
                        )
                    )

                    if (newPasswordDirty && newPassword.length < 6) {
                        Text(
                            text = "Password must be at least 6 characters",
                            color = RubyRed,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Confirm Password field
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            confirmPasswordDirty = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_confirm_password_input"),
                        label = { Text("Confirm Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Confirm Password", tint = Color(0xFF64748B)) },
                        trailingIcon = {
                            IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                Icon(
                                    imageVector = if (showConfirmPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle password visibility",
                                    tint = Color(0xFF64748B)
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        isError = confirmPasswordDirty && !isConfirmPasswordValid,
                        visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            errorTextColor = RubyRed,
                            focusedBorderColor = EmeraldGreen,
                            focusedLabelColor = EmeraldGreen,
                            unfocusedLabelColor = Color(0xFF64748B),
                            unfocusedBorderColor = Color(0xFF334155),
                            errorBorderColor = RubyRed,
                            focusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.4f),
                            unfocusedContainerColor = Color(0xFF0F172A).copy(alpha = 0.2f)
                        )
                    )

                    if (confirmPasswordDirty && confirmPassword != newPassword) {
                        Text(
                            text = "Passwords do not match",
                            color = RubyRed,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Submit Reset Password Button
                    val isResetFormValid = email.isNotBlank() && emailRegex.matches(email.trim()) && newPassword.length >= 6 && confirmPassword == newPassword
                    val isFormComplete = email.isNotBlank() && newPassword.isNotBlank() && confirmPassword.isNotBlank()
                    val buttonBrush = if (isFormComplete && !isLoading) {
                        Brush.horizontalGradient(
                            colors = listOf(EmeraldGreen, Color(0xFF059669))
                        )
                    } else {
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF334155), Color(0xFF1E293B))
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(buttonBrush)
                            .clickable(enabled = !isLoading) {
                                emailDirty = true
                                newPasswordDirty = true
                                confirmPasswordDirty = true
                                if (email.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
                                    viewModel.setErrorMessage("Please fill in all password reset fields.")
                                } else if (!emailRegex.matches(email.trim())) {
                                    viewModel.setErrorMessage("Please enter a valid email address.")
                                } else if (newPassword.length < 6) {
                                    viewModel.setErrorMessage("New password must be at least 6 characters.")
                                } else if (newPassword != confirmPassword) {
                                    viewModel.setErrorMessage("New password and confirm password do not match.")
                                } else {
                                    viewModel.resetPassword(email.trim(), newPassword) {
                                        onResetSuccess()
                                    }
                                }
                            }
                            .testTag("reset_submit_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                        } else {
                            Text(
                                "Complete Password Reset",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isFormComplete) PureWhite else Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Error and Success indicators from external StateFlow
            errorMessage?.let {
                Text(
                    text = it,
                    color = RubyRed,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            successMessage?.let {
                Text(
                    text = it,
                    color = EmeraldGreen,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Return to login link
            TextButton(
                onClick = { onNavigateToLogin() },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_return_login_link")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Return to Main Login",
                        color = EmeraldGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
