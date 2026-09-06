package com.medrussia.app.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.UniversityViewModel
import kotlinx.coroutines.launch

/**
 * SCREEN 10 — UNIVERSITY DETAIL SCREEN
 * - High-res campus hero header with overlay controls
 * - Key highlights & verification pills
 * - 4-Tab modular breakdown (Overview, Fees, Hostel & Mess, Eligibility)
 * - Sticky bottom bar with annual fee and primary "Apply Now" action
 */
@Composable
fun UniversityDetailScreen(
    universityId: String,
    viewModel: UniversityViewModel = remember { UniversityViewModel() },
    onNavigateBack: () -> Unit,
    onNavigateToCalculator: () -> Unit = {},
    onApplyClick: (UniversityDto) -> Unit = {}
) {
    var university by remember(universityId) {
        mutableStateOf(
            viewModel.getUniversityById(universityId)
                ?: UniversityDto(id = universityId, name = "Medical University", city = "Russia")
        )
    }
    var isLoadingDetail by remember { mutableStateOf(false) }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = false
            }
        }
    }

    BackHandler { onNavigateBack() }

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Fees & Budget", "Hostel & Mess", "Eligibility")
    var isFavorite by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(universityId) {
        isLoadingDetail = true
        val detailResult = viewModel.getUniversityDetails(universityId)
        if (detailResult.isSuccess) {
            university = detailResult.getOrThrow()
        }
        isLoadingDetail = false

        val shortlistsResult = com.medrussia.app.data.repository.UniversityRepository().getShortlistedUniversities()
        if (shortlistsResult.isSuccess) {
            val shortlists = shortlistsResult.getOrThrow()
            isFavorite = shortlists.any { it.id == universityId || it.code?.equals(universityId, ignoreCase = true) == true }
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        bottomBar = {
            // Sticky Bottom Application Action Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = SurfaceWhite,
                shadowElevation = 16.dp,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Annual Tuition",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "₹${(university.annualTuitionRub).toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MedRed
                            )
                            Text(
                                text = "/ year",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onNavigateToCalculator,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, Navy800),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = "Calculate",
                                tint = Navy800,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Button(
                            onClick = { onApplyClick(university) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedOrange,
                                contentColor = SurfaceWhite
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Apply Direct",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .verticalScroll(scrollState)
                .padding(bottom = paddingValues.calculateBottomPadding() + 24.dp)
        ) {
            // 1. Campus Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                AsyncImage(
                    model = university.imageUrl,
                    contentDescription = university.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dark Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.55f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.75f)
                                )
                            )
                        )
                )

                // Top Navigation Icons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(SurfaceWhite.copy(alpha = 0.9f))
                            .clickable { onNavigateBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Navy800,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SurfaceWhite.copy(alpha = 0.9f))
                                .clickable {
                                    coroutineScope.launch {
                                        val uniRepo = com.medrussia.app.data.repository.UniversityRepository()
                                        if (isFavorite) {
                                            val res = uniRepo.removeShortlist(universityId)
                                            if (res.isSuccess) {
                                                isFavorite = false
                                            }
                                        } else {
                                            val res = uniRepo.addShortlist(universityId)
                                            if (res.isSuccess) {
                                                isFavorite = true
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) MedRed else Navy800,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Bottom Hero Tags
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.BottomStart),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    university.ranking?.let { rank ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MedRed)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = rank,
                                color = SurfaceWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    university.establishedYear?.let { year ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceWhite.copy(alpha = 0.9f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Est. $year",
                                color = Navy800,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 2. University Title, Location & Key Chips
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = university.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Navy800,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = MedRed,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = university.city,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Verification Badges Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BadgePill(
                            label = "NMC & WHO",
                            icon = Icons.Default.Verified,
                            textColor = MedicalBlue,
                            bgColor = MedicalBlueLight
                        )
                        BadgePill(
                            label = "Indian Mess",
                            icon = Icons.Default.Restaurant,
                            textColor = SurfaceWhite,
                            bgColor = Color(0xFFEA580C)
                        )
                        BadgePill(
                            label = "100% English",
                            icon = Icons.Default.Language,
                            textColor = Color(0xFF059669),
                            bgColor = Color(0xFFD1FAE5)
                        )
                    }
                }
            }

            // 3. Tabbed Navigation Segmented Control
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tabs.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Navy800 else Color.Transparent)
                                .clickable { selectedTab = index }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) SurfaceWhite else TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Dynamic Tab Body Content
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                when (selectedTab) {
                    0 -> OverviewTabContent(university)
                    1 -> FeesTabContent(university, onNavigateToCalculator)
                    2 -> HostelTabContent()
                    3 -> EligibilityTabContent()
                }
            }
        }
    }
}

@Composable
private fun OverviewTabContent(university: UniversityDto) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Description Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "About University",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = university.description ?: "Leading medical government institution with decades of excellence in training international students with direct practical hospital rotations.",
                    fontSize = 12.5.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
            }
        }

        // Key Stats 2x2 Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KeyStatCard("1,500+", "Indian Students", Icons.Default.Groups, Modifier.weight(1f))
            KeyStatCard("1 : 12", "Faculty Ratio", Icons.Default.School, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KeyStatCard("8 Hospitals", "Clinical Teaching", Icons.Default.LocalHospital, Modifier.weight(1f))
            KeyStatCard("6.0 Years", "Full MBBS Course", Icons.Default.Timer, Modifier.weight(1f))
        }

        // Clinical Training Highlights
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Clinical Training & Labs",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
                Spacer(modifier = Modifier.height(10.dp))
                HighlightBullet("Hands-on clinical rotations from 2nd year across 8 teaching hospitals.")
                HighlightBullet("Modern 3D virtual anatomical dissection tables and robotic simulation.")
                HighlightBullet("Comprehensive FMGE / NExT training modules embedded in curriculum.")
                HighlightBullet("English-medium instruction with Russian language support for bedside patient communication.")
            }
        }
    }
}

@Composable
private fun FeesTabContent(university: UniversityDto, onNavigateToCalculator: () -> Unit) {
    val tuition = university.annualTuitionRub
    val hostel = university.annualHostelRub
    val mess = 90000L
    val misc = 20000L
    val annualTotal = tuition + hostel + mess + misc
    val sixYearTotal = annualTotal * 6

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 6-Year Summary Highlight Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Navy900
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "ESTIMATED 6-YEAR MBBS PACKAGE",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF93C5FD)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₹${sixYearTotal.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SurfaceWhite
                )
                Text(
                    text = "Includes 6-Yr Tuition + Hostel + Indian Mess + Insurance",
                    fontSize = 11.sp,
                    color = Color(0xFFCBD5E1)
                )
            }
        }

        // Itemized Annual Breakdown Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Annual Cost Breakdown (1st Year)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
                Spacer(modifier = Modifier.height(12.dp))

                CostRowItem("Tuition Fee", "₹${tuition.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr", isBold = true)
                CostRowItem("Hostel Accommodation", "₹${hostel.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr")
                CostRowItem("Indian Food Mess (3 Meals)", "₹${mess.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr")
                CostRowItem("Medical Insurance & Visa", "₹${misc.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr")

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = BorderLight)
                Spacer(modifier = Modifier.height(8.dp))

                CostRowItem("Total Per Year", "₹${annualTotal.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}", isBold = true, isRed = true)
            }
        }

        // Open Calculator Button
        Button(
            onClick = onNavigateToCalculator,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MedicalBlue,
                contentColor = SurfaceWhite
            )
        ) {
            Icon(imageVector = Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Customize in 6-Year Budget Calculator", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HostelTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Hostel Accommodation",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
                Spacer(modifier = Modifier.height(10.dp))
                HighlightBullet("2 to 3 student sharing rooms with beds, study desks & wardrobes.")
                HighlightBullet("Central 24/7 heating & hot water system active during winter.")
                HighlightBullet("High-speed Wi-Fi and quiet floor study lounges on every level.")
                HighlightBullet("24/7 security guard post, biometric entry & CCTV surveillance.")
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Indian Mess & Dining Facilities",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
                Spacer(modifier = Modifier.height(10.dp))
                HighlightBullet("Pure Indian mess managed by professional Indian cooks.")
                HighlightBullet("Both North Indian (Roti, Dal, Paneer) & South Indian (Dosa, Idli, Sambar) options.")
                HighlightBullet("3 hot meals a day (Breakfast, Lunch, Dinner) with vegetarian & non-veg days.")
                HighlightBullet("Dedicated student self-cooking kitchens available in hostel wings.")
            }
        }
    }
}

@Composable
private fun EligibilityTabContent() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "NMC & University Eligibility Criteria",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
                Spacer(modifier = Modifier.height(10.dp))
                HighlightBullet("Academic: Minimum 50% aggregate in PCB in 12th Standard (40% for SC/ST/OBC).")
                HighlightBullet("NEET UG: Must qualify NEET-UG in 2024, 2025, or 2026.")
                HighlightBullet("Age Limit: Must have completed 17 years of age by December 31 of admission year.")
                HighlightBullet("No entrance exam or IELTS/TOEFL required for Indian students.")
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Required KYC Documents",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
                Spacer(modifier = Modifier.height(10.dp))
                HighlightBullet("10th & 12th Standard Passing Marksheets")
                HighlightBullet("Valid NEET Scorecard")
                HighlightBullet("Original Passport (min 18 months validity)")
                HighlightBullet("6 Passport-sized photographs (White background, 3.5 x 4.5 cm)")
            }
        }
    }
}

@Composable
private fun KeyStatCard(
    stat: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(imageVector = icon, contentDescription = null, tint = Navy800, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = stat, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Navy800)
            Text(text = label, fontSize = 10.5.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun HighlightBullet(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF059669),
            modifier = Modifier
                .size(15.dp)
                .padding(top = 2.dp)
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = TextSecondary,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun CostRowItem(
    label: String,
    amount: String,
    isBold: Boolean = false,
    isRed: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isBold) Navy800 else TextSecondary
        )
        Text(
            text = amount,
            fontSize = if (isRed) 14.sp else 12.5.sp,
            fontWeight = if (isBold || isRed) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (isRed) MedRed else (if (isBold) Navy800 else TextPrimary)
        )
    }
}
