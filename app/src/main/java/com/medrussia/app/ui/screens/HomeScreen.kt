package com.medrussia.app.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.medrussia.app.R
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.ALL_40_UNIVERSITIES

data class FeaturedUniversity(
    val id: String,
    val name: String,
    val city: String,
    val rating: String,
    val logoUrl: String,
    val annualTuition: String = ""
)

val FEATURED_UNIVERSITIES = listOf(
    FeaturedUniversity(
        id = "kazan",
        name = "Kazan Federal University",
        city = "Kazan, Russia",
        rating = "4.7",
        logoUrl = "https://images.unsplash.com/photo-1562774053-701939374585?auto=format&fit=crop&w=200&q=80",
        annualTuition = "₹4,60,000 / yr"
    ),
    FeaturedUniversity(
        id = "sechenov",
        name = "First Moscow State Medical University",
        city = "Moscow, Russia",
        rating = "4.6",
        logoUrl = "https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=200&q=80",
        annualTuition = "₹7,80,000 / yr"
    ),
    FeaturedUniversity(
        id = "bashkir",
        name = "Bashkir State Medical University",
        city = "Ufa, Russia",
        rating = "4.8",
        logoUrl = "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?auto=format&fit=crop&w=200&q=80",
        annualTuition = "₹3,40,000 / yr"
    ),
    FeaturedUniversity(
        id = "orel",
        name = "Orel State Medical University",
        city = "Orel, Russia",
        rating = "4.6",
        logoUrl = "https://images.unsplash.com/photo-1582719508461-905c673771fd?auto=format&fit=crop&w=200&q=80",
        annualTuition = "₹2,80,000 / yr"
    ),
    FeaturedUniversity(
        id = "crimea",
        name = "Crimean Federal University",
        city = "Simferopol, Russia",
        rating = "4.5",
        logoUrl = "https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=200&q=80",
        annualTuition = "₹3,20,000 / yr"
    )
)

data class QuickActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val bgTint: Color
)

/**
 * SCREEN 8 — DASHBOARD / HOMESCREEN
 * - Top Profile & Greeting Header with Notification & Chat badges
 * - Quick Search Bar
 * - Live Application Status Tracker Card
 * - 4-Item Quick Action Grid (Explorer, Calculator, Vault, AI Chat)
 * - Horizontal Featured Universities Carousel
 * - AI Eligibility Checker Callout Banner
 * - Bottom Navigation Bar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    currentUser: com.medrussia.app.data.model.UserProfileDto? = null,
    hasActiveApplication: Boolean = false,
    activeApplicationData: com.medrussia.app.ui.screens.AdmissionApplicationData? = null,
    onNavigateToUniversities: () -> Unit = {},
    onUniversityClick: (String) -> Unit = {},
    onNavigateToCalculator: () -> Unit = {},
    onNavigateToEligibility: () -> Unit = {},
    onNavigateToVault: () -> Unit = {},
    onNavigateToAiCounselor: () -> Unit = {},
    onNavigateToHumanCounselor: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToApplyForm: (String) -> Unit = {},
    onNavigateToTracker: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                // White status bar icons over the dark navy header
                insetsController.isAppearanceLightStatusBars = false
            }
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showProfileSheet by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    val quickActions = listOf(
        QuickActionItem("Universities", "38+ Recognized", Icons.Default.School, MedicalBlue, MedicalBlueLight),
        QuickActionItem("Calculator", "6-Yr Budget", Icons.Default.Calculate, MedRed, MedRedLight),
        QuickActionItem("Doc Vault", "Checklist & KYC", Icons.Default.FolderShared, Color(0xFF0D9488), Color(0xFFF0FDFA)),
        QuickActionItem("AI Counselor", "24/7 Gemini AI", Icons.Default.Psychology, Color(0xFF7C3AED), Color(0xFFF5F3FF))
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // Modern Material 3 Bottom Navigation Bar
            NavigationBar(
                containerColor = SurfaceWhite,
                tonalElevation = 8.dp,
                windowInsets = NavigationBarDefaults.windowInsets
            ) {
                val navItems = listOf(
                    Triple("Home", Icons.Default.Home, 0),
                    Triple("Explore", Icons.Default.School, 1),
                    Triple("Calculator", Icons.Default.Calculate, 2),
                    Triple("Counselor", Icons.Default.SupportAgent, 3),
                    Triple("Profile", Icons.Default.Person, 4)
                )

                navItems.forEach { (label, icon, index) ->
                    val isSelected = selectedTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            selectedTab = index
                            when (index) {
                                1 -> onNavigateToUniversities()
                                2 -> onNavigateToCalculator()
                                3 -> onNavigateToHumanCounselor()
                                4 -> onNavigateToProfile()
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Navy800,
                            selectedTextColor = Navy800,
                            indicatorColor = MedicalBlueLight,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // 1. TOP HEADER & GREETING BAR (Edge-to-Edge with statusBarsPadding)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Navy900, Navy800)
                            )
                        )
                        .statusBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // User Info (Clickable for Profile Screen)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.clickable { onNavigateToProfile() }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceWhite.copy(alpha = 0.15f))
                                        .border(1.5.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentUser?.fullName?.take(2)?.uppercase() ?: "MR",
                                        color = SurfaceWhite,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Column {
                                    Text(
                                        text = "Hello, ${currentUser?.fullName?.split(" ")?.firstOrNull() ?: "Future Doctor"} 👋",
                                        color = SurfaceWhite,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Explore Top Russian Medical Universities",
                                        color = Color(0xFF93C5FD),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            // Notification & Chat Actions
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .clickable { onNavigateToAiCounselor() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ChatBubbleOutline,
                                        contentDescription = "Chat",
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    // Red badge dot
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-4).dp, y = 4.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MedRed)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .clickable { onNavigateToNotifications() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsNone,
                                        contentDescription = "Notifications",
                                        tint = SurfaceWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    // Orange badge dot
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-4).dp, y = 4.dp)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MedOrange)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Search Bar
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceWhite,
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Search 38+ universities, cities, fees...",
                                    color = TextMuted,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SurfaceBackground),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Filter",
                                        tint = Navy800,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. ADMISSION APPLICATION / LIVE TRACKER BANNER (Floating Card)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .offset(y = (-12).dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceWhite,
                        shadowElevation = 6.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                    ) {
                        if (!hasActiveApplication) {
                            // NEW USER: APPLY NOW HERO CARD WITH UNIVERSITY ARCHITECTURAL IMAGE
                            Box(modifier = Modifier.fillMaxWidth()) {
                                // Right-side university building architectural illustration/image with soft gradient blend
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.55f)
                                        .height(185.dp)
                                        .align(Alignment.CenterEnd)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.hero_university),
                                        contentDescription = "Russian University Building",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    // Soft Gradient Mask fading image gently into the card on the left
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        SurfaceWhite,
                                                        SurfaceWhite.copy(alpha = 0.9f),
                                                        SurfaceWhite.copy(alpha = 0.3f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )
                                }

                                // Full width card content
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    // Top Row: Badge on Left, 40+ Universities on Right
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFFFF7ED),
                                            border = BorderStroke(1.dp, Color(0xFFFFEDD5))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Campaign,
                                                    contentDescription = null,
                                                    tint = MedOrange,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "ADMISSIONS OPEN 2026",
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MedOrange
                                                )
                                            }
                                        }

                                        Text(
                                            text = "40+ Russian Universities",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextSecondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Headline & Description on left 62% width
                                    Column(modifier = Modifier.fillMaxWidth(0.62f)) {
                                        Text(
                                            text = "Start Your MBBS\nAdmission Application",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Navy800,
                                            lineHeight = 19.sp
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = "Direct seat reservation, 100% English medium & fast-track Russian Ministry invitation letter.",
                                            fontSize = 10.sp,
                                            color = TextSecondary,
                                            lineHeight = 13.5.sp
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        Button(
                                            onClick = { onNavigateToApplyForm("bashkir") },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MedOrange,
                                                contentColor = SurfaceWhite
                                            ),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Description,
                                                contentDescription = null,
                                                tint = SurfaceWhite,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Fill Admission Form →",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SurfaceWhite
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // ACTIVE APPLICATION: LIVE PROGRESS TRACKER CARD
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(SuccessGreen)
                                        )
                                        Text(
                                            text = "APPLICATION IN PROGRESS",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SuccessGreen,
                                            letterSpacing = 0.5.sp
                                        )
                                    }

                                    Text(
                                        text = "Step 2 of 5",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMuted
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Official University Admission Letter",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Navy800
                                )

                                val selectedUniName = activeApplicationData?.let { app ->
                                    ALL_40_UNIVERSITIES.find { it.id.equals(app.selectedUniversityId, ignoreCase = true) }?.name
                                } ?: "Russian Medical University"

                                Text(
                                    text = "$selectedUniName • Seat Reserved (Est. 3-5 days)",
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                LinearProgressIndicator(
                                    progress = { 0.4f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = MedicalBlue,
                                    trackColor = SurfaceBackground,
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Open Document Vault",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Navy800,
                                        modifier = Modifier.clickable { onNavigateToVault() }
                                    )

                                    Text(
                                        text = "View Live Tracker →",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MedRed,
                                        modifier = Modifier.clickable { onNavigateToTracker() }
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. QUICK ACTIONS GRID (Admission Hub)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Admission Hub",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy800
                        )

                        Text(
                            text = "View All →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MedOrange,
                            modifier = Modifier.clickable { onNavigateToUniversities() }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        quickActions.take(2).forEach { item ->
                            QuickActionCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (item.title == "Universities") onNavigateToUniversities()
                                    else onNavigateToCalculator()
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        quickActions.takeLast(2).forEach { item ->
                            QuickActionCard(
                                item = item,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (item.title == "Doc Vault") onNavigateToVault()
                                    else onNavigateToAiCounselor()
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 4. AI ELIGIBILITY CHECKER BANNER
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Navy800,
                        shadowElevation = 3.dp
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Dark gradient background
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Navy900, Color(0xFF0F172A), Color(0xFF1E293B))
                                        )
                                    )
                            )

                            // 3D Checklist & Shield Graphic on the right
                            Box(
                                modifier = Modifier
                                    .height(100.dp)
                                    .width(130.dp)
                                    .align(Alignment.CenterEnd)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.banner_eligibility),
                                    contentDescription = "AI Eligibility Checker",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                // Soft gradient overlay fading into dark navy on the left
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    Navy900,
                                                    Navy900.copy(alpha = 0.7f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MedOrange
                                    ) {
                                        Text(
                                            text = "FREE AI TOOL",
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SurfaceWhite,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Check MBBS Eligibility in 60s",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SurfaceWhite
                                    )

                                    Text(
                                        text = "Calculate NMC, NEET & Budget match score",
                                        fontSize = 10.sp,
                                        color = Color(0xFF93C5FD)
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Button(
                                    onClick = onNavigateToEligibility,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MedOrange,
                                        contentColor = SurfaceWhite
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "Check Now",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SurfaceWhite
                                        )
                                        Icon(
                                            imageVector = Icons.Default.Bolt,
                                            contentDescription = null,
                                            tint = SurfaceWhite,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 5. TOP MEDICAL UNIVERSITIES (Tiles layout with logos & ratings)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Top Medical Universities",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Navy800
                            )
                            Text(
                                text = "NMC recognized • English medium curricula",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Text(
                            text = "View All →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MedOrange,
                            modifier = Modifier.clickable { onNavigateToUniversities() }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FEATURED_UNIVERSITIES.forEach { uni ->
                            UniversityTileItem(uni = uni, onClick = { onUniversityClick(uni.id) })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }

    // STUDENT PROFILE MODAL BOTTOM SHEET
    if (showProfileSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showProfileSheet = false
                selectedTab = 0
            },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Navy800, MedicalBlue))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentUser?.initials ?: "MR",
                        color = SurfaceWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentUser?.name?.ifBlank { null } ?: "Future Doctor",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )

                Text(
                    text = currentUser?.email?.ifBlank { null } ?: "student@medrussia.app",
                    fontSize = 12.5.sp,
                    color = TextSecondary
                )

                if (!currentUser?.phone.isNullOrBlank()) {
                    Text(
                        text = currentUser?.phone ?: "",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFF0FDF4),
                    border = BorderStroke(1.dp, Color(0xFF86EFAC))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16A34A))
                        )
                        Text(
                            text = "Verified Session",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF166534)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Menu items
                ProfileMenuItem(
                    icon = Icons.Default.FolderShared,
                    iconBg = Color(0xFFF0FDFA),
                    iconTint = Color(0xFF0D9488),
                    title = "My Document Vault",
                    subtitle = "Manage KYC scans & transcripts",
                    onClick = {
                        showProfileSheet = false
                        selectedTab = 0
                        onNavigateToVault()
                    }
                )

                ProfileMenuItem(
                    icon = Icons.Default.Assignment,
                    iconBg = MedicalBlueLight,
                    iconTint = MedicalBlue,
                    title = "Admission Tracker",
                    subtitle = "Track application milestones",
                    onClick = {
                        showProfileSheet = false
                        selectedTab = 0
                        onNavigateToTracker()
                    }
                )

                ProfileMenuItem(
                    icon = Icons.Default.Psychology,
                    iconBg = Color(0xFFF5F3FF),
                    iconTint = Color(0xFF7C3AED),
                    title = "Ask AI Counselor",
                    subtitle = "24/7 AI Medical Education Advisor",
                    onClick = {
                        showProfileSheet = false
                        selectedTab = 0
                        onNavigateToAiCounselor()
                    }
                )

                ProfileMenuItem(
                    icon = Icons.Default.SupportAgent,
                    iconBg = Color(0xFFDCFCE7),
                    iconTint = SuccessGreen,
                    title = "Senior Human Counselor",
                    subtitle = "Chat & Hotline with Official Admission Desk",
                    onClick = {
                        showProfileSheet = false
                        selectedTab = 3
                        onNavigateToHumanCounselor()
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Logout Button
                OutlinedButton(
                    onClick = {
                        showProfileSheet = false
                        selectedTab = 0
                        onLogout()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MedRed.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MedRed
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Log Out",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign Out",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    item: QuickActionItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(item.bgTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = item.iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = item.title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.subtitle,
                        fontSize = 9.5.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF8FAFC)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Go",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun UniversityTileItem(
    uni: FeaturedUniversity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Circular University Logo Badge
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF8FAFC))
                    .border(1.dp, Color(0xFFE2E8F0), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = uni.logoUrl,
                    contentDescription = uni.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            // University Name & City + Star Rating
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = uni.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = uni.city,
                        fontSize = 10.5.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = uni.rating,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    }
                }
            }

            // View Details Button
            OutlinedButton(
                onClick = onClick,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MedicalBlue
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(
                    text = "View Details",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MedicalBlue
                )
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = SurfaceBackground,
        border = BorderStroke(1.dp, BorderLight),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
