package com.medrussia.app.ui.screens

import android.app.Activity
import android.content.Context
import android.net.Uri
import java.io.File
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.Logout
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
import com.medrussia.app.ui.viewmodel.UniversityViewModel

data class FeaturedUniversity(
    val id: String,
    val name: String,
    val city: String,
    val feeRub: Long,
    val rating: Double,
    val establishedYear: Int,
    val isNmcApproved: Boolean,
    val hasIndianMess: Boolean,
    val imageUrl: String
)

val FEATURED_UNIVERSITIES = listOf(
    FeaturedUniversity(
        id = "kazan",
        name = "Kazan Federal University",
        city = "Kazan, Russia",
        feeRub = 460000L,
        rating = 4.7,
        establishedYear = 1804,
        isNmcApproved = true,
        hasIndianMess = true,
        imageUrl = "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=800&auto=format&fit=crop&q=80"
    ),
    FeaturedUniversity(
        id = "bashkir",
        name = "Bashkir State Medical University",
        city = "Ufa, Russia",
        feeRub = 340000L,
        rating = 4.8,
        establishedYear = 1932,
        isNmcApproved = true,
        hasIndianMess = true,
        imageUrl = "https://images.unsplash.com/photo-1523240795612-9a054b0db644?w=800&auto=format&fit=crop&q=80"
    ),
    FeaturedUniversity(
        id = "crimea",
        name = "Crimea Federal University",
        city = "Simferopol, Russia",
        feeRub = 310000L,
        rating = 4.6,
        establishedYear = 1918,
        isNmcApproved = true,
        hasIndianMess = true,
        imageUrl = "https://images.unsplash.com/photo-1562774053-701939374585?w=800&auto=format&fit=crop&q=80"
    ),
    FeaturedUniversity(
        id = "kursk",
        name = "Kursk State Medical University",
        city = "Kursk, Russia",
        feeRub = 410000L,
        rating = 4.7,
        establishedYear = 1935,
        isNmcApproved = true,
        hasIndianMess = true,
        imageUrl = "https://images.unsplash.com/photo-1576495199011-eb94736d05d6?w=800&auto=format&fit=crop&q=80"
    ),
    FeaturedUniversity(
        id = "omsk",
        name = "Omsk State Medical University",
        city = "Omsk, Russia",
        feeRub = 290000L,
        rating = 4.5,
        establishedYear = 1920,
        isNmcApproved = true,
        hasIndianMess = true,
        imageUrl = "https://images.unsplash.com/photo-1592280771190-3e2e4d571952?w=800&auto=format&fit=crop&q=80"
    )
)

data class QuickActionItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconTint: Color,
    val bgTint: Color
)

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

                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        text = item.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.subtitle.isNotBlank()) {
                        Text(
                            text = item.subtitle,
                            fontSize = 9.5.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
            // Circular University Image/Logo Badge
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF8FAFC))
                    .border(1.dp, Color(0xFFE2E8F0), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = uni.imageUrl,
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
                            text = uni.rating.toString(),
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

/**
 * SCREEN 01 — STUDENT HOME DASHBOARD
 * Modern, clean, conversion-focused design with:
 * - Dynamic Welcome Bar with Student Profile Avatar
 * - Full-Width Search Input (Name, City, Fees)
 * - Hero Admission Callout Banner
 * - 4-Tile Quick Action Grid (Admission Hub)
 * - Horizontal Featured Universities Carousel
 * - AI Eligibility Checker Callout Banner
 * - Persistent Bottom Navigation Bar with Smooth In-Place Tab Transitions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    currentUser: com.medrussia.app.data.model.UserProfileDto? = null,
    hasActiveApplication: Boolean = false,
    activeApplicationData: com.medrussia.app.ui.screens.AdmissionApplicationData? = null,
    onNavigateToUniversities: () -> Unit = {},
    onUniversityClick: (String) -> Unit = {},
    onCompareClick: (List<String>) -> Unit = {},
    onProfileUpdated: (com.medrussia.app.data.model.UserProfileDto) -> Unit = {},
    onAvatarUploaded: (ByteArray) -> Unit = {},
    onNavigateToCalculator: () -> Unit = {},
    onNavigateToEligibility: () -> Unit = {},
    onNavigateToVault: () -> Unit = {},
    onNavigateToAiCounselor: () -> Unit = {},
    onNavigateToHumanCounselor: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToApplyForm: (String) -> Unit = {},
    onNavigateToTracker: () -> Unit = {},
    universityViewModel: UniversityViewModel = remember { UniversityViewModel() },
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

    val uniState by universityViewModel.uiState.collectAsState()
    LaunchedEffect(Unit) {
        if (uniState !is com.medrussia.app.ui.viewmodel.UniversityUiState.Success) {
            universityViewModel.fetchUniversities()
        }
    }

    val quickActions = listOf(
        QuickActionItem("Universities", "", Icons.Default.School, MedicalBlue, MedicalBlueLight),
        QuickActionItem("Calculator", "", Icons.Default.Calculate, MedRed, MedRedLight),
        QuickActionItem("Doc Vault", "", Icons.Default.FolderShared, Color(0xFF0D9488), Color(0xFFF0FDFA)),
        QuickActionItem("AI Counselor", "", Icons.Default.Psychology, Color(0xFF7C3AED), Color(0xFFF5F3FF))
    )

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            // Sleek & Compact Modern Bottom Navigation Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                shadowElevation = 8.dp,
                border = BorderStroke(0.5.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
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
                            val activeColor = Navy800
                            val inactiveColor = TextMuted

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedTab = index }
                                    .padding(vertical = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = if (isSelected) 38.dp else 24.dp, height = 24.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) MedicalBlueLight else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (isSelected) activeColor else inactiveColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) activeColor else inactiveColor
                                )
                            }
                        }
                    }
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
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                },
                label = "HomeScreenTabTransition"
            ) { currentTab ->
                when (currentTab) {
                    0 -> {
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
                            // User Info (Only Avatar is clickable to open profile menu)
                            val homeContext = androidx.compose.ui.platform.LocalContext.current
                            val homePrefs = remember { homeContext.getSharedPreferences("medrussia_user_prefs", Context.MODE_PRIVATE) }
                            val homeUserKey = currentUser?.id ?: "current_user"
                            val homeAvatarFile = remember(homeUserKey) { File(homeContext.filesDir, "avatars/user_avatar_${homeUserKey}.jpg") }
                            var homeAvatarUri by remember(homeUserKey) {
                                mutableStateOf(
                                    if (homeAvatarFile.exists() && homeAvatarFile.length() > 0) {
                                        Uri.fromFile(homeAvatarFile).toString()
                                    } else {
                                        homePrefs.getString("avatar_uri_$homeUserKey", null) ?: homePrefs.getString("active_avatar_uri", null)
                                    }
                                )
                            }

                            LaunchedEffect(homeUserKey) {
                                if (homeUserKey != "current_user") {
                                    val synced = com.medrussia.app.data.repository.AuthRepository().syncAvatarFromCloud(homeUserKey, homeAvatarFile)
                                    if (synced && homeAvatarFile.exists() && homeAvatarFile.length() > 0) {
                                        val cloudUri = Uri.fromFile(homeAvatarFile).toString()
                                        homeAvatarUri = cloudUri
                                        homePrefs.edit()
                                            .putString("avatar_uri_$homeUserKey", cloudUri)
                                            .putString("active_avatar_uri", cloudUri)
                                            .apply()
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable { showProfileSheet = true },
                                    shape = CircleShape,
                                    color = SurfaceWhite.copy(alpha = 0.15f),
                                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.5f))
                                ) {
                                    if (!homeAvatarUri.isNullOrBlank()) {
                                        AsyncImage(
                                            model = Uri.parse(homeAvatarUri),
                                            contentDescription = "Profile Photo",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = currentUser?.fullName?.take(2)?.uppercase() ?: "MR",
                                                color = SurfaceWhite,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Column {
                                    Text(
                                        text = "Hello, ${currentUser?.fullName?.split(" ")?.firstOrNull() ?: "Future Doctor"} 👋",
                                        color = SurfaceWhite,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Notification Action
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

                        Spacer(modifier = Modifier.height(18.dp))

                        // Search Bar
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToUniversities() },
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
                                    universityViewModel.getUniversityById(app.selectedUniversityId)?.name ?: app.selectedUniversityId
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
                            modifier = Modifier.clickable { selectedTab = 1 }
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
                                    if (item.title == "Universities") selectedTab = 1
                                    else selectedTab = 2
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

                // 4. AI ELIGIBILITY CHECKER BANNER (Redesigned matching exact specification)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF081028)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    onClick = onNavigateToEligibility
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp)
                    ) {
                        // Background starry midnight gradient
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF081028),
                                            Color(0xFF0C1838),
                                            Color(0xFF0F1E44)
                                        )
                                    )
                                )
                        )

                        // 3D Checklist & Shield Illustration on the far right
                        Image(
                            painter = painterResource(id = R.drawable.ic_eligibility_shield),
                            contentDescription = null,
                            modifier = Modifier
                                .height(115.dp)
                                .align(Alignment.CenterEnd)
                                .clip(RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)),
                            contentScale = ContentScale.FillHeight
                        )

                        // Foreground Interactive Content & Real Action Button
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.Center
                            ) {
                                // "FREE AI TOOL" Pill
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFFF5E00)
                                ) {
                                    Text(
                                        text = "FREE AI TOOL",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SurfaceWhite,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "Check MBBS Eligibility in 60s",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite,
                                    lineHeight = 18.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // High-visibility Orange "Check Now ⚡" Action Button
                            Button(
                                onClick = onNavigateToEligibility,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF5E00),
                                    contentColor = SurfaceWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Check Now",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SurfaceWhite
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = Color(0xFFFFEB3B),
                                        modifier = Modifier.size(15.dp)
                                    )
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
                        }

                        Text(
                            text = "View All →",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MedOrange,
                            modifier = Modifier.clickable { selectedTab = 1 }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val liveList = (uniState as? com.medrussia.app.ui.viewmodel.UniversityUiState.Success)?.universities?.take(5) ?: emptyList()
                        if (liveList.isNotEmpty()) {
                            liveList.forEach { uni ->
                                UniversityTileItem(
                                    uni = FeaturedUniversity(
                                        id = uni.id,
                                        name = uni.name,
                                        city = uni.city,
                                        feeRub = uni.annualTuitionRub,
                                        rating = 4.8,
                                        establishedYear = uni.establishedYear ?: 1930,
                                        isNmcApproved = uni.isNmcRecognized,
                                        hasIndianMess = uni.hasIndianMess,
                                        imageUrl = uni.imageUrl ?: "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=800&auto=format&fit=crop&q=80"
                                    ),
                                    onClick = { onUniversityClick(uni.id) }
                                )
                            }
                        } else {
                            FEATURED_UNIVERSITIES.forEach { uni ->
                                UniversityTileItem(uni = uni, onClick = { onUniversityClick(uni.id) })
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
                1 -> {
                    UniversityListScreen(
                        onNavigateBack = { selectedTab = 0 },
                        onUniversityClick = onUniversityClick,
                        onCompareClick = onCompareClick
                    )
                }
                2 -> {
                    BudgetCalculatorScreen(
                        onNavigateBack = { selectedTab = 0 },
                        onApplyWithBudget = { uni, _ -> onNavigateToApplyForm(uni.id) }
                    )
                }
                3 -> {
                    HumanCounselorScreen(
                        currentUser = currentUser,
                        activeApplicationData = activeApplicationData,
                        onNavigateBack = { selectedTab = 0 },
                        onNavigateToAiCounselor = onNavigateToAiCounselor
                    )
                }
                4 -> {
                    ProfileScreen(
                        currentUser = currentUser,
                        activeApplicationData = activeApplicationData,
                        onProfileUpdated = onProfileUpdated,
                        onAvatarUploaded = onAvatarUploaded,
                        onNavigateBack = { selectedTab = 0 },
                        onNavigateToVault = onNavigateToVault,
                        onNavigateToTracker = onNavigateToTracker,
                        onNavigateToEligibility = onNavigateToEligibility,
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}

    // GOOGLE-STYLE ACCOUNT & PROFILE FLOATING MODAL SHEET
    if (showProfileSheet) {
        val sheetContext = androidx.compose.ui.platform.LocalContext.current
        val sheetPrefs = remember { sheetContext.getSharedPreferences("medrussia_user_prefs", Context.MODE_PRIVATE) }
        val sheetUserKey = currentUser?.id ?: "current_user"
        val sheetAvatarFile = remember(sheetUserKey) { File(sheetContext.filesDir, "avatars/user_avatar_${sheetUserKey}.jpg") }
        val sheetAvatarUri = if (sheetAvatarFile.exists() && sheetAvatarFile.length() > 0) {
            Uri.fromFile(sheetAvatarFile).toString()
        } else {
            sheetPrefs.getString("avatar_uri_$sheetUserKey", null) ?: sheetPrefs.getString("active_avatar_uri", null)
        }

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
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Google Account style",
                        fontSize = 12.sp,
                        color = Color.Transparent
                    )
                    IconButton(
                        onClick = {
                            showProfileSheet = false
                            selectedTab = 0
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Navy800,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Avatar DP
                Surface(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .clickable {
                            showProfileSheet = false
                            selectedTab = 4
                        },
                    shape = CircleShape,
                    color = Navy800,
                    border = BorderStroke(2.dp, if (!sheetAvatarUri.isNullOrBlank()) MedicalBlue else BorderLight)
                ) {
                    if (!sheetAvatarUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(sheetAvatarUri),
                            contentDescription = "Profile Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentUser?.fullName?.take(2)?.uppercase() ?: "MR",
                                color = SurfaceWhite,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = currentUser?.fullName?.ifBlank { null } ?: "Future Doctor",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy900
                )

                Text(
                    text = currentUser?.email?.ifBlank { null } ?: "student@medrussia.app",
                    fontSize = 12.5.sp,
                    color = TextSecondary
                )

                if (!currentUser?.phone.isNullOrBlank()) {
                    Text(
                        text = currentUser?.phone ?: "",
                        fontSize = 11.5.sp,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Manage Account Pill Button
                OutlinedButton(
                    onClick = {
                        showProfileSheet = false
                        selectedTab = 4
                    },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Navy800),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Manage Profile & Settings",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Navy800
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(10.dp))

                // Menu items
                ProfileMenuItem(
                    icon = Icons.Default.Settings,
                    iconBg = Color(0xFFEFF6FF),
                    iconTint = MedicalBlue,
                    title = "Profile & Settings",
                    subtitle = "Change name, photo & preferences",
                    onClick = {
                        showProfileSheet = false
                        selectedTab = 4
                    }
                )

                ProfileMenuItem(
                    icon = Icons.Default.FolderShared,
                    iconBg = Color(0xFFF0FDFA),
                    iconTint = Color(0xFF0D9488),
                    title = "Document Vault",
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

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(14.dp))

                // Logout Button
                OutlinedButton(
                    onClick = {
                        showProfileSheet = false
                        selectedTab = 0
                        onLogout()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MedRed.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MedRed
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Log Out",
                        tint = MedRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign Out",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MedRed
                    )
                }
            }
        }
    }
}
