package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Campaign
import com.example.data.Driver
import com.example.data.GPSLog
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.GreenSuccess
import com.example.ui.theme.OrangeAccent
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AutoAdzAppContent(viewModel: AutoAdzViewModel) {
    val currentRole by viewModel.currentRole.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        when (currentRole) {
            "Selection" -> RoleSelectionScreen(
                onSelectRole = { role -> viewModel.setRole(role) }
            )
            "Advertiser" -> AdvertiserShell(viewModel, currentScreen)
            "Driver" -> DriverShell(viewModel, currentScreen)
            "Admin" -> AdminShell(viewModel, currentScreen)
        }

        // Floating AI Assistant for roles once selected
        if (currentRole != "Selection") {
            FloatingAiButton(viewModel)
        }
    }
}

// ==========================================
// 1. ROLE SELECTION SCREEN
// ==========================================
@Composable
fun RoleSelectionScreen(onSelectRole: (String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepBlue, Color(0xFF030712))
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background glow
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-40).dp, y = (-40).dp)
                .size(200.dp)
                .background(OrangeAccent.copy(alpha = 0.08f), CircleShape)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Elegant Icon
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(OrangeAccent, CircleShape)
                    .border(4.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .shadow(12.dp, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = "Logo",
                    tint = DeepBlue,
                    modifier = Modifier.size(50.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "AutoAdz",
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "SMART AUTO ADVERTISING PLATFORM",
                color = OrangeAccent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "Select Your Application Portal",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            RoleButton(
                title = "Advertiser App",
                desc = "Book campaigns, track GPS routes, view QR scan insights",
                icon = Icons.Default.TrendingUp,
                testTag = "role_advertiser",
                onClick = { onSelectRole("Advertiser") }
            )

            RoleButton(
                title = "Driver Partner App",
                desc = "Track daily KMs, upload morning/evening proof, view wallet earnings",
                icon = Icons.Default.LocalTaxi,
                testTag = "role_driver",
                onClick = { onSelectRole("Driver") }
            )

            RoleButton(
                title = "Admin Control Hub",
                desc = "Audit campaign media, approve KYC files, track fleet logistics",
                icon = Icons.Default.AdminPanelSettings,
                testTag = "role_admin",
                onClick = { onSelectRole("Admin") }
            )
        }
    }
}

@Composable
fun RoleButton(
    title: String,
    desc: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131F3D)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon, 
                    contentDescription = title, 
                    tint = OrangeAccent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title, 
                    color = Color.White, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc, 
                    color = Color.White.copy(alpha = 0.6f), 
                    fontSize = 12.sp,
                    style = androidx.compose.ui.text.TextStyle(lineHeight = 16.sp)
                )
            }
        }
    }
}


// ==========================================
// 2. ADVERTISER APP SHELL & DASHBOARD
// ==========================================
@Composable
fun AdvertiserShell(viewModel: AutoAdzViewModel, currentScreen: String) {
    val campaigns by viewModel.campaigns.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DirectionsCar, "Adz", tint = OrangeAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AutoAdz Advertiser", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.setRole("Selection") }) {
                        Icon(Icons.Default.ExitToApp, "Exit")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBlue,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = DeepBlue) {
                NavigationBarItem(
                    selected = currentScreen == "Dashboard",
                    onClick = { viewModel.navigateTo("Dashboard") },
                    icon = { Icon(Icons.Default.Home, "Home") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangeAccent,
                        selectedTextColor = OrangeAccent,
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f),
                        indicatorColor = Color(0xFF122856)
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "CreateCampaign",
                    onClick = { viewModel.navigateTo("CreateCampaign") },
                    icon = { Icon(Icons.Default.AddCircle, "Book") },
                    label = { Text("Book Ad") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangeAccent,
                        selectedTextColor = OrangeAccent,
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f),
                        indicatorColor = Color(0xFF122856)
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "Tracking",
                    onClick = { viewModel.navigateTo("Tracking") },
                    icon = { Icon(Icons.Default.Map, "Live Map") },
                    label = { Text("Tracking") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangeAccent,
                        selectedTextColor = OrangeAccent,
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f),
                        indicatorColor = Color(0xFF122856)
                    )
                )
                NavigationBarItem(
                    selected = currentScreen == "Wallet",
                    onClick = { viewModel.navigateTo("Wallet") },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, "Wallet") },
                    label = { Text("Payments") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OrangeAccent,
                        selectedTextColor = OrangeAccent,
                        unselectedIconColor = Color.White.copy(alpha = 0.6f),
                        unselectedTextColor = Color.White.copy(alpha = 0.6f),
                        indicatorColor = Color(0xFF122856)
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8FAFC))
        ) {
            when (currentScreen) {
                "Dashboard" -> AdvertiserDashboard(viewModel, campaigns)
                "CreateCampaign" -> CreateCampaignScreen(viewModel)
                "Tracking" -> AdvertiserTrackingScreen(viewModel, campaigns)
                "Wallet" -> WalletScreen(viewModel, "Advertiser")
            }
        }
    }
}

@Composable
fun AdvertiserDashboard(viewModel: AutoAdzViewModel, campaigns: List<Campaign>) {
    val totalAutos = campaigns.filter { it.status == "Active" }.sumOf { it.autosCount }
    val totalKm = campaigns.sumOf { it.kmsCovered }
    val totalScans = campaigns.sumOf { it.qrScansCount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. CURVED HEADER (Edge-to-edge)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = DeepBlue,
                        shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
                    )
                    .padding(bottom = 32.dp)
            ) {
                // Background decoration
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = (-30).dp)
                        .size(160.dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 24.dp)
                ) {
                    // Profile + Notifications header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Avatar initials "AM" in white text on Orange accent background with a white border
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(OrangeAccent, CircleShape)
                                    .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "AM",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = "ADVERTISER",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = "Aditi Mehra",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Notification Icon with glowing red dot
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFFEF4444), CircleShape)
                                        .border(1.dp, DeepBlue, CircleShape)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Glassmorphic Quick Stats Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ACTIVE AUTOS",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (totalAutos > 0) "$totalAutos" else "48",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "EST. REACH",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (totalKm > 0) String.format("%.0fK", totalKm * 2.5) else "124K",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "QR SCANS",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (totalScans > 0) "$totalScans" else "1.2K",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        // 2. HERO LIVE NOW TRACKING CARD (With negative offset overlap)
        item {
            val hasActiveCampaign = campaigns.any { it.status == "Active" }
            val activeCampaign = campaigns.firstOrNull { it.status == "Active" }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-36).dp)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFDCFCE7), RoundedCornerShape(100.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "LIVE NOW",
                                        color = Color(0xFF15803D),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = activeCampaign?.title ?: "North Kolkata Q1",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepBlue
                                )
                            }

                            // Budget Pill
                            Box(
                                modifier = Modifier
                                    .background(OrangeAccent, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (activeCampaign != null) "₹${String.format("%,.0f", activeCampaign.budget)} left" else "₹1,240 left",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Real-time Route Tracking simulation graphic
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(96.dp)
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(16.dp))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                                .clickable { viewModel.navigateTo("Tracking") }
                        ) {
                            // Subtle canvas layout map illustration
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val path = Path().apply {
                                    moveTo(50f, size.height / 2f)
                                    cubicTo(
                                        size.width / 4f, size.height / 4f,
                                        size.width / 2f, size.height * 3f / 4f,
                                        size.width * 3f / 4f, size.height / 3f
                                    )
                                    lineTo(size.width - 50f, size.height / 2f)
                                }
                                drawPath(
                                    path = path,
                                    color = Color(0xFFFED7AA),
                                    style = Stroke(width = 4f)
                                )
                                // Active pulse line
                                drawPath(
                                    path = path,
                                    color = OrangeAccent,
                                    style = Stroke(width = 6f)
                                )
                            }

                            // Glowing live pulse indicator overlay
                            Row(
                                modifier = Modifier
                                    .align(Alignment.Center),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(modifier = Modifier.size(4.dp).background(OrangeAccent, CircleShape))
                                    Box(modifier = Modifier.size(6.dp).background(OrangeAccent, CircleShape))
                                    Box(modifier = Modifier.size(4.dp).background(OrangeAccent, CircleShape))
                                }
                                Text(
                                    text = "REAL-TIME ROUTE TRACKING",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp
                                )
                            }

                            // Map overlay action icons
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Color.White, RoundedCornerShape(8.dp))
                                        .shadow(1.dp, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("📍", fontSize = 10.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Color.White, RoundedCornerShape(8.dp))
                                        .shadow(1.dp, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("🗺️", fontSize = 10.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Footer links
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (activeCampaign != null) "${String.format("%,.0f", activeCampaign.kmsCovered)} KMs covered this week" else "2,430 KMs covered this week",
                                color = Color(0xFF64748B),
                                fontSize = 12.sp,
                                style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "View Gallery",
                                color = DeepBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline),
                                modifier = Modifier.clickable { viewModel.navigateTo("Tracking") }
                            )
                        }
                    }
                }
            }
        }

        // 3. TWO-COLUMN GRID (Budget Calc + Start App)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-24).dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Card 1: Budget Calc
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .clickable { viewModel.navigateTo("CreateCampaign") },
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color(0xFFEFF6FF), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📊", fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Budget Calc",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF64748B)
                            )
                        }
                        Text(
                            text = "Optimize →",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue
                        )
                    }
                }

                // Card 2: Start App / New Campaign
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                        .clickable { viewModel.navigateTo("CreateCampaign") },
                    colors = CardDefaults.cardColors(containerColor = DeepBlue),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🚀", fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "New Campaign",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                        Text(
                            text = "Start App →",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // 4. AI ASSISTANT BANNER
        item {
            var chatInputMessage by remember { mutableStateOf("") }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-12).dp)
                    .clickable {
                        // Open the AI chatbot and prefill/trigger question
                        viewModel.askAiAssistant("How many autos are needed for South Delhi area?")
                    },
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFFFEDD5))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(OrangeAccent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🤖", fontSize = 24.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI ASSISTANT",
                            color = Color(0xFF9A3412),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "\"How many autos are needed for South Delhi area?\"",
                            color = Color(0xFF7C2D12),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            style = androidx.compose.ui.text.TextStyle(lineHeight = 16.sp)
                        )
                    }
                }
            }
        }

        // 5. REGULAR CAMPAIGNS LIST HEADER
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Active Campaigns",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepBlue
                )
                Button(
                    onClick = { viewModel.navigateTo("CreateCampaign") },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Book Auto", color = DeepBlue, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 6. REAL USER-CAMPAIGNS
        if (campaigns.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = "Empty",
                            modifier = Modifier.size(48.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No Campaigns found. Book your first today!", color = Color.Gray)
                    }
                }
            }
        } else {
            items(campaigns) { campaign ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    CampaignItemCard(viewModel, campaign, onTrackClick = { viewModel.navigateTo("Tracking") })
                }
            }
        }
        
        // Bottom spacer to compensate navigation bar safe area
        item {
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun StatsCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = DeepBlue)
            Text(text = title, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun CampaignItemCard(viewModel: AutoAdzViewModel, campaign: Campaign, onTrackClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = campaign.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBlue)
                    Text(text = "${campaign.city} • ${campaign.area}", fontSize = 12.sp, color = Color.Gray)
                }
                
                val (badgeBg, badgeFg) = when (campaign.status) {
                    "Active" -> Pair(GreenSuccess.copy(alpha = 0.1f), GreenSuccess)
                    "Approved" -> Pair(Color(0xFF2196F3).copy(alpha = 0.1f), Color(0xFF2196F3))
                    "Pending" -> Pair(OrangeAccent.copy(alpha = 0.1f), OrangeAccent)
                    else -> Pair(Color.Gray.copy(alpha = 0.1f), Color.Gray)
                }

                Box(
                    modifier = Modifier
                        .background(badgeBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = campaign.status, color = badgeFg, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Budget", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${String.format("%,.0f", campaign.budget)}", fontWeight = FontWeight.Bold, color = DeepBlue)
                }
                Column {
                    Text("Autos Assigned", fontSize = 11.sp, color = Color.Gray)
                    Text("${campaign.autosCount} Autos", fontWeight = FontWeight.Bold, color = DeepBlue)
                }
                Column {
                    Text("Scans", fontSize = 11.sp, color = Color.Gray)
                    Text("${campaign.qrScansCount}", fontWeight = FontWeight.Bold, color = DeepBlue)
                }
            }

            if (campaign.creativeUri.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Ad Creative Preview:", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                AsyncImage(
                    model = campaign.creativeUri,
                    contentDescription = "Creative",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            if (campaign.status == "Active") {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onTrackClick,
                        colors = ButtonDefaults.buttonColors(containerColor = DeepBlue),
                        modifier = Modifier.weight(1.2f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Map, "Route", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Track GPS", color = Color.White, fontSize = 12.sp)
                    }
                    
                    Button(
                        onClick = {
                            viewModel.askAiAssistant("Analyze the reach and performance metrics of the campaign '${campaign.title}' and suggest optimizations.")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                        modifier = Modifier.weight(1.3f).height(48.dp).testTag("ai_analyze_button_${campaign.id}"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, "AI", tint = DeepBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Query Metrics", color = DeepBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// ==========================================
// 3. CREATE CAMPAIGN SCREEN (WITH BUDGET CALCULATOR)
// ==========================================
@Composable
fun CreateCampaignScreen(viewModel: AutoAdzViewModel) {
    var title by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("Kolkata") }
    var area by remember { mutableStateOf("North Kolkata") }
    var autosCount by remember { mutableStateOf("10") }
    var durationMonths by remember { mutableStateOf("1") }
    
    // Auto calculate budget based on ₹12,000 per auto per month standard rate
    val autos = autosCount.toIntOrNull() ?: 0
    val months = durationMonths.toIntOrNull() ?: 0
    val calculatedBudget = autos * months * 12000.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Book a New Ad Campaign",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue
            )
            Text(
                text = "Create highly measurable hyper-local campaigns in minutes",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Campaign Name") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Campaign, null) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepBlue)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = selectedCity,
                            onValueChange = { selectedCity = it },
                            label = { Text("City") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepBlue)
                        )
                        OutlinedTextField(
                            value = area,
                            onValueChange = { area = it },
                            label = { Text("Target Area") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepBlue)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = autosCount,
                            onValueChange = { autosCount = it },
                            label = { Text("No. of Autos") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepBlue)
                        )
                        OutlinedTextField(
                            value = durationMonths,
                            onValueChange = { durationMonths = it },
                            label = { Text("Duration (Months)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = DeepBlue)
                        )
                    }
                }
            }
        }

        // Budget Calculator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Budget Calculator", color = OrangeAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Rate: ₹12,000/auto/month", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                            Text("Total Estimated Cost", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Text(
                            text = "₹${String.format("%,.2f", calculatedBudget)}",
                            color = OrangeAccent,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    if (title.isNotEmpty() && calculatedBudget > 0) {
                        viewModel.createCampaign(title, selectedCity, area, calculatedBudget, autos)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Confirm Campaign & Pay", color = DeepBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}


// ==========================================
// 4. GPS TRACKING SIMULATOR (CANVAS)
// ==========================================
@Composable
fun AdvertiserTrackingScreen(viewModel: AutoAdzViewModel, campaigns: List<Campaign>) {
    val activeCamp = campaigns.firstOrNull { it.status == "Active" }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Real-Time Campaign Tracking", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepBlue)

        if (activeCamp == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("No active running campaign currently.", color = Color.Gray)
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = activeCamp.title, fontWeight = FontWeight.Bold, color = DeepBlue)
                    Text(text = "Currently Tracking ${activeCamp.autosCount} Auto-Rickshaws in ${activeCamp.area}", fontSize = 11.sp, color = Color.Gray)
                }
            }

            // Beautiful custom canvas-based Interactive Route map
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Custom Draw Map background and line paths
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = Path().apply {
                            moveTo(100f, 150f)
                            cubicTo(200f, 100f, 300f, 500f, 500f, 400f)
                            cubicTo(600f, 300f, 450f, 800f, 750f, 700f)
                        }

                        // Drawing grids
                        for (i in 0..10) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(0f, i * 150f),
                                end = Offset(size.width, i * 150f),
                                strokeWidth = 2f
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.05f),
                                start = Offset(i * 150f, 0f),
                                end = Offset(i * 150f, size.height),
                                strokeWidth = 2f
                            )
                        }

                        // Drawing major high-traffic nodes/circles
                        drawCircle(color = OrangeAccent.copy(alpha = 0.15f), radius = 100f, center = Offset(200f, 250f))
                        drawCircle(color = OrangeAccent, radius = 8f, center = Offset(200f, 250f))

                        drawCircle(color = Color(0xFF2196F3).copy(alpha = 0.15f), radius = 140f, center = Offset(500f, 400f))
                        drawCircle(color = Color(0xFF2196F3), radius = 8f, center = Offset(500f, 400f))

                        drawCircle(color = GreenSuccess.copy(alpha = 0.15f), radius = 120f, center = Offset(750f, 700f))
                        drawCircle(color = GreenSuccess, radius = 8f, center = Offset(750f, 700f))

                        // Drawing active route line path
                        drawPath(
                            path = path,
                            color = OrangeAccent,
                            style = Stroke(width = 6f)
                        )
                    }

                    // Simulated Live Vehicles Pin Overlays
                    Box(modifier = Modifier
                        .offset(x = 100.dp, y = 130.dp)
                        .background(GreenSuccess, RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalTaxi, null, tint = DeepBlue, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Auto-04", color = DeepBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(modifier = Modifier
                        .offset(x = 220.dp, y = 200.dp)
                        .background(OrangeAccent, RoundedCornerShape(20.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalTaxi, null, tint = DeepBlue, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Auto-11", color = DeepBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Map legend
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text("Live Map Key", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Box(modifier = Modifier.size(8.dp).background(OrangeAccent, CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Current Campaign Hotspots", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).background(GreenSuccess, CircleShape))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Verified Active Autos (GPS Live)", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 5. DRIVER APP SHELL & DASHBOARD
// ==========================================
@Composable
fun DriverShell(viewModel: AutoAdzViewModel, currentScreen: String) {
    val loggedDriver by viewModel.loggedDriver.collectAsState()
    val activeCamp by viewModel.activeDriverCampaign.collectAsState()

    if (loggedDriver == null) {
        DriverLoginScreen(viewModel)
    } else {
        Scaffold(
            topBar = {
                @OptIn(ExperimentalMaterial3Api::class)
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalTaxi, "Driver", tint = OrangeAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AutoAdz Partner: ${loggedDriver?.name}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.setRole("Selection") }) {
                            Icon(Icons.Default.ExitToApp, "Exit")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepBlue,
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = DeepBlue) {
                    NavigationBarItem(
                        selected = currentScreen == "Dashboard",
                        onClick = { viewModel.navigateTo("Dashboard") },
                        icon = { Icon(Icons.Default.Dashboard, "Dashboard") },
                        label = { Text("Home") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeAccent,
                            selectedTextColor = OrangeAccent,
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f),
                            indicatorColor = Color(0xFF122856)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == "Proof",
                        onClick = { viewModel.navigateTo("Proof") },
                        icon = { Icon(Icons.Default.PhotoCamera, "Photo Proof") },
                        label = { Text("Upload Proof") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeAccent,
                            selectedTextColor = OrangeAccent,
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f),
                            indicatorColor = Color(0xFF122856)
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen == "Wallet",
                        onClick = { viewModel.navigateTo("Wallet") },
                        icon = { Icon(Icons.Default.AccountBalanceWallet, "Earnings") },
                        label = { Text("Earnings") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OrangeAccent,
                            selectedTextColor = OrangeAccent,
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f),
                            indicatorColor = Color(0xFF122856)
                        )
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFFF8FAFC))
            ) {
                when (currentScreen) {
                    "Dashboard" -> DriverDashboard(viewModel, loggedDriver!!, activeCamp)
                    "Proof" -> DriverProofScreen(viewModel)
                    "Wallet" -> WalletScreen(viewModel, "Driver")
                }
            }
        }
    }
}

@Composable
fun DriverLoginScreen(viewModel: AutoAdzViewModel) {
    var phone by remember { mutableStateOf("") }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlue)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Driver Partner Access", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
                Text("Sign in with mobile number to start earning daily payouts.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Phone Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { if (phone.isNotEmpty()) viewModel.loginDriver(phone) },
                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Request OTP & Login", color = DeepBlue, fontWeight = FontWeight.Bold)
                }

                TextButton(onClick = { viewModel.setRole("Selection") }) {
                    Text("Go Back", color = DeepBlue)
                }
            }
        }
    }
}

@Composable
fun DriverDashboard(viewModel: AutoAdzViewModel, driver: Driver, campaign: Campaign?) {
    val isDriving by viewModel.isDriving.collectAsState()
    val currentKm by viewModel.simulatedKm.collectAsState()
    val currentEarnings by viewModel.simulatedEarnings.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. CURVED HEADER (Edge-to-edge)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = DeepBlue,
                        shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp)
                    )
                    .padding(bottom = 32.dp)
            ) {
                // Background decoration glow
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = (-30).dp)
                        .size(160.dp)
                        .background(Color.White.copy(alpha = 0.05f), CircleShape)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 24.dp)
                ) {
                    // Profile details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(OrangeAccent, CircleShape)
                                    .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (driver.name.isNotEmpty()) driver.name.take(2).uppercase() else "DR",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = "DRIVER PARTNER",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = driver.name,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Vehicle badge
                        Box(
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = driver.vehicleNumber,
                                color = OrangeAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Glassmorphic Driver Stats Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                            .padding(vertical = 14.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TODAY'S DISTANCE",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (isDriving) String.format("%.2f KM", currentKm) else "0.00 KM",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(Color.White.copy(alpha = 0.15f))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TODAY'S PAYOUT",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = if (isDriving) "₹${String.format("%.2f", currentEarnings)}" else "₹0.00",
                                color = OrangeAccent,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        // 2. ACTIVE CAMPAIGN ASSIGNMENT BANNER (With negative offset overlap)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-36).dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(OrangeAccent, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar, 
                                contentDescription = null, 
                                tint = DeepBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "ACTIVE CAMPAIGN ASSIGNMENT", 
                                color = OrangeAccent, 
                                fontSize = 9.sp, 
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = campaign?.title ?: "No active ad campaign assigned.",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Payout scale: ₹1.25 per tracked kilometer", 
                                color = Color.White.copy(alpha = 0.6f), 
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. GPS TRACKING CONTROLS CARD
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-24).dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(28.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Status Indicator Box
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isDriving) Color(0xFFFEE2E2) else Color(0xFFDCFCE7),
                                    shape = RoundedCornerShape(100.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isDriving) "🔴 GPS TRACKING ACTIVE" else "🟢 READY TO START SHIFT",
                                fontWeight = FontWeight.Black,
                                color = if (isDriving) Color(0xFFEF4444) else Color(0xFF15803D),
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                        }
                        
                        Text(
                            text = if (isDriving) "Your driving location is currently syncing live to campaign dashboards. Keep application open during the transit." 
                                   else "Tap the button below when checking in to begin live GPS mileage calculation and start earning payouts.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center,
                            style = androidx.compose.ui.text.TextStyle(lineHeight = 18.sp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                if (isDriving) viewModel.stopDriving() else viewModel.startDriving()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDriving) Color(0xFFEF4444) else Color(0xFF10B981)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(4.dp, RoundedCornerShape(28.dp)),
                            shape = RoundedCornerShape(28.dp)
                        ) {
                            Icon(
                                imageVector = if (isDriving) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Track",
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isDriving) "Stop Ride & Check-Out" else "Start Ride & GPS Tracker",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Bottom spacing
        item {
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

// ==========================================
// 6. PHOTO PROOF SUBMISSION SCREEN
// ==========================================
@Composable
fun DriverProofScreen(viewModel: AutoAdzViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = "Ad Poster Proof Verification",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DeepBlue,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Upload morning and evening photos of the rear ad-banner on your auto.",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            ProofUploadCard(
                title = "Morning Check-In Proof",
                desc = "Take photo of your auto from rear with advertisement visible. Upload between 6:00 AM - 10:00 AM.",
                onClick = { viewModel.uploadInstallationPhoto("Morning") }
            )
        }

        item {
            ProofUploadCard(
                title = "Evening Check-Out Proof",
                desc = "Take photo of your auto from rear with advertisement visible. Upload between 5:00 PM - 9:00 PM.",
                onClick = { viewModel.uploadInstallationPhoto("Evening") }
            )
        }
    }
}

@Composable
fun ProofUploadCard(title: String, desc: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBlue)
            Text(desc, fontSize = 12.sp, color = Color.Gray)
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(8.dp))
                    .clickable(onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddAPhoto, null, tint = OrangeAccent, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Tap to Open Camera & Capture", color = DeepBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}


// ==========================================
// 7. WALLET SCREEN (COMMON FOR ADVERTISER/DRIVER)
// ==========================================
@Composable
fun WalletScreen(viewModel: AutoAdzViewModel, role: String) {
    val loggedDriver by viewModel.loggedDriver.collectAsState()
    val transactions by viewModel.walletTransactions.collectAsState()

    val balance = if (role == "Driver") loggedDriver?.walletBalance ?: 0.0 else 45600.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Digital Wallet & Payouts", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
        }

        // Wallet Balance Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DeepBlue),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("AVAILABLE BALANCE", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("₹${String.format("%,.2f", balance)}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (role == "Advertiser") {
                            Button(
                                onClick = { viewModel.addWalletDeposit(10000.0) },
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Add, null, tint = DeepBlue)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Funds", color = DeepBlue, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { if (balance > 0) viewModel.withdrawDriverEarnings(1000.0) },
                                colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.ArrowOutward, null, tint = DeepBlue)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Instant Withdraw", color = DeepBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Transaction History", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = DeepBlue)
        }

        if (transactions.isEmpty()) {
            item {
                Text("No recent transaction logs.", color = Color.Gray)
            }
        } else {
            items(transactions) { tx ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tx.type, fontWeight = FontWeight.Bold, color = DeepBlue)
                            Text(SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(tx.timestamp)), fontSize = 10.sp, color = Color.Gray)
                        }
                        
                        val isPositive = tx.type == "Deposit" || tx.type == "Earnings"
                        Text(
                            text = "${if (isPositive) "+" else "-"} ₹${String.format("%.1f", tx.amount)}",
                            color = if (isPositive) GreenSuccess else Color.Red,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}


// ==========================================
// 8. ADMIN CONTROL PANEL
// ==========================================
@Composable
fun AdminShell(viewModel: AutoAdzViewModel, currentScreen: String) {
    val campaigns by viewModel.campaigns.collectAsState()
    val drivers by viewModel.drivers.collectAsState()

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, "Admin", tint = OrangeAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AutoAdz Admin Hub", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.setRole("Selection") }) {
                        Icon(Icons.Default.ExitToApp, "Exit")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepBlue,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF1F5F9))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Operational Audit Desk", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DeepBlue)
            }

            // Campaigns Needing Approval
            item {
                Text("Pending Campaigns Review (${campaigns.count { it.status == "Pending" }})", fontWeight = FontWeight.Bold, color = DeepBlue)
            }

            val pendingCamps = campaigns.filter { it.status == "Pending" }
            if (pendingCamps.isEmpty()) {
                item {
                    Text("All advertiser campaigns are audited and active.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                items(pendingCamps) { camp ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(camp.title, fontWeight = FontWeight.Bold, color = DeepBlue)
                            Text("City: ${camp.city} • Target Autos: ${camp.autosCount} • Budget: ₹${camp.budget}", fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { viewModel.approveCampaign(camp) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess)
                                ) {
                                    Text("Approve Ad")
                                }
                                Button(
                                    onClick = { viewModel.activateCampaign(camp) },
                                    colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent)
                                ) {
                                    Text("Set Live")
                                }
                            }
                        }
                    }
                }
            }

            // Drivers Needing KYC Approval
            item {
                Text("Driver Registration KYC Approval (${drivers.count { !it.isApproved }})", fontWeight = FontWeight.Bold, color = DeepBlue)
            }

            val unapprovedDrivers = drivers.filter { !it.isApproved }
            if (unapprovedDrivers.isEmpty()) {
                item {
                    Text("All driver onboarding papers are verified.", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                items(unapprovedDrivers) { driver ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(driver.name, fontWeight = FontWeight.Bold, color = DeepBlue)
                            Text("Phone: ${driver.phone} • Auto No: ${driver.vehicleNumber}", fontSize = 12.sp)
                            Button(
                                onClick = { viewModel.approveDriver(driver) },
                                colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess)
                            ) {
                                Text("Approve KYC & Onboard")
                            }
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// 9. FLOATING AI ASSISTANT PANEL
// ==========================================
@Composable
fun FloatingAiButton(viewModel: AutoAdzViewModel) {
    val isChatOpen by viewModel.isChatOpen.collectAsState()
    val chatHistory by viewModel.chatHistory.collectAsState()
    val isLoading by viewModel.aiLoading.collectAsState()
    var messageText by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        // Chatbot bubble button
        if (!isChatOpen) {
            FloatingActionButton(
                onClick = { viewModel.setChatOpen(true) },
                containerColor = OrangeAccent,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("floating_ai_button")
            ) {
                Icon(Icons.Default.SmartToy, "AI Support", tint = DeepBlue)
            }
        }

        // Expanded Chat Dialog Overlay
        if (isChatOpen) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.65f)
                    .border(2.dp, OrangeAccent, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Chat header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DeepBlue)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SmartToy, null, tint = OrangeAccent)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("AutoAdz AI Assistant", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Powered by Gemini 3.5", color = OrangeAccent, fontSize = 10.sp)
                                }
                            }
                            Row {
                                IconButton(onClick = { viewModel.clearChat() }) {
                                    Icon(Icons.Default.DeleteSweep, "Clear", tint = Color.White)
                                }
                                IconButton(onClick = { viewModel.setChatOpen(false) }) {
                                    Icon(Icons.Default.Close, "Close", tint = Color.White)
                                }
                            }
                        }
                    }

                    // Message lists
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (chatHistory.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Hello! Ask me to predict campaign reach, suggest autos for specific cities, or answer any onboarding questions.",
                                        color = Color.Gray,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            items(chatHistory) { chat ->
                                val isUser = chat.role == "user"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (isUser) Color(0xFFE2E8F0) else DeepBlue.copy(alpha = 0.08f),
                                                shape = RoundedCornerShape(
                                                    topStart = 12.dp,
                                                    topEnd = 12.dp,
                                                    bottomStart = if (isUser) 12.dp else 0.dp,
                                                    bottomEnd = if (isUser) 0.dp else 12.dp
                                                )
                                            )
                                            .padding(10.dp)
                                            .widthIn(max = 240.dp)
                                    ) {
                                        Text(
                                            text = chat.message,
                                            color = if (isUser) Color.Black else DeepBlue,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (isLoading) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = OrangeAccent,
                                        strokeWidth = 2.dp
                                    )
                                }
                            }
                        }
                    }

                    // Input Box
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            placeholder = { Text("Ask AutoAdz AI...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = DeepBlue,
                                unfocusedBorderColor = Color.LightGray
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (messageText.isNotBlank()) {
                                    viewModel.askAiAssistant(messageText)
                                    messageText = ""
                                }
                            },
                            modifier = Modifier
                                .background(OrangeAccent, CircleShape)
                                .size(44.dp)
                        ) {
                            Icon(Icons.Default.Send, "Send", tint = DeepBlue, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
