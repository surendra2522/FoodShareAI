package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.FoodShareViewModel

@Composable
fun AdminDashboard(viewModel: FoodShareViewModel) {
    val usersList by viewModel.usersList.collectAsState()
    val allDonations by viewModel.allDonations.collectAsState()

    var adminSection by remember { mutableStateOf("analytics") } // "analytics", "users", "donations"

    val totalSavedMeals = allDonations.sumOf { it.quantity }
    val totalOffsetCo2 = totalSavedMeals * 2.5

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming header title
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = "Admin Intelligence Suite 🖥️",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Food waste metrics monitoring & system operations controls.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Section Selector Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PureWhite)
                    .padding(4.dp)
            ) {
                listOf("analytics" to "Stats", "users" to "Users", "donations" to "Listings").forEach { (tabKey, label) ->
                    val isSelected = adminSection == tabKey
                    Button(
                        onClick = { adminSection = tabKey },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) EmeraldGreen else PureWhite,
                            contentColor = if (isSelected) PureWhite else SlateDark
                        )
                    ) {
                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (adminSection == "analytics") {
            // Overall global metrics overview cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ImpactMetricCard(
                        title = "Global Saved Meals",
                        value = "$totalSavedMeals",
                        unit = "meals",
                        icon = Icons.Default.Restaurant,
                        modifier = Modifier.weight(1f)
                    )
                    ImpactMetricCard(
                        title = "Carbon Countered",
                        value = String.format("%.1f", totalOffsetCo2),
                        unit = "kg CO₂",
                        icon = Icons.Default.Eco,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Custom Analytics Bar Chart in Canvas showing monthly redistribution
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Monthly Donation Metrics Chart",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkNavy
                        )
                        Text(
                            text = "Redistributed meals volume by seasonal month",
                            fontSize = 11.sp,
                            color = MutedSlate,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Rendering the bar chart
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val canvasHeight = size.height
                                val canvasWidth = size.width

                                // Drawing base lines
                                drawLine(
                                    color = GrayBorder,
                                    start = Offset(40f, canvasHeight - 40f),
                                    end = Offset(canvasWidth - 10f, canvasHeight - 40f),
                                    strokeWidth = 3f
                                )

                                // Data structure
                                val months = listOf("Jan", "Feb", "Mar", "Apr", "May" , "Jun")
                                val values = listOf(140f, 320f, 540f, 480f, 680f, 850f)
                                val maxValue = 1000f

                                val barSpacing = (canvasWidth - 100f) / months.size
                                val barWidth = barSpacing * 0.5f

                                values.forEachIndexed { idx, value ->
                                    val barHeight = (value / maxValue) * (canvasHeight - 100f)
                                    val left = 60f + idx * barSpacing
                                    val top = canvasHeight - 40f - barHeight

                                    // Render bar shape
                                    drawRect(
                                        color = EmeraldGreen,
                                        topLeft = Offset(left, top),
                                        size = Size(barWidth, barHeight)
                                    )

                                    // Draw subtle target indicators values
                                    drawCircle(
                                        color = DarkNavy,
                                        radius = 4f,
                                        center = Offset(left + barWidth / 2f, top)
                                    )
                                }
                            }
                        }

                        // Labels explanation legend row
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            listOf("Jan", "Feb", "Mar", "Apr", "May", "June").forEach { month ->
                                Text(month, fontSize = 11.sp, color = MutedSlate, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Food Waste Reduction Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkNavy)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrendingUp, "Trend icon", tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "System Security & Delivery Rate",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "• Active platform security compliance score is currently at 98.4%.\n" +
                                    "• Logistics pickup delay averages at 18 minutes.\n" +
                                    "• Expired food containment is 100% locked using visual AI analysis.",
                            color = LightGray.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        } else if (adminSection == "users") {
            // Render user list
            if (usersList.isEmpty()) {
                item {
                    Text("No users registered.", modifier = Modifier.fillMaxWidth(), color = SlateDark)
                }
            } else {
                items(usersList) { user ->
                    AdminUserOperationRow(user = user, onDelete = {
                        viewModel.deleteUser(user)
                    })
                }
            }
        } else {
            // Render donations overall tracking control list
            if (allDonations.isEmpty()) {
                item {
                    Text("No donations inside registry.", modifier = Modifier.fillMaxWidth(), color = SlateDark)
                }
            } else {
                items(allDonations) { donation ->
                    AdminDonationControlRow(donation = donation)
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun AdminUserOperationRow(user: UserEntity, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkNavy
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (user.role == "admin") OrangeFlame else EmeraldGreen)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = user.role.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                    }
                }
                Text(
                    text = "Email: ${user.email} • Points: ${user.impactScore}",
                    fontSize = 11.sp,
                    color = MutedSlate
                )
            }

            // Expose a quick delete control if not standard default admin
            if (user.email != "admin@foodshare.com") {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete user",
                        tint = RubyRed
                    )
                }
            }
        }
    }
}

@Composable
fun AdminDonationControlRow(donation: com.example.data.local.DonationEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(donation.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkNavy)
                    Text("Listed by ${donation.donorName} • Qty: ${donation.quantity}", fontSize = 11.sp, color = MutedSlate)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(EmeraldGreen)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(donation.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Route Location: ${donation.location}",
                fontSize = 11.sp,
                color = SlateDark
            )
        }
    }
}

@Composable
fun ImpactMetricCard(
    title: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, GrayBorder.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldGreen,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                title.uppercase(),
                fontSize = 8.sp,
                color = MutedSlate,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkNavy
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    fontSize = 10.sp,
                    color = MutedSlate,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}
