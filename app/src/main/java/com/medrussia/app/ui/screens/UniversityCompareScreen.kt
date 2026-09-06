package com.medrussia.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.UniversityViewModel
import com.medrussia.app.ui.viewmodel.UniversityUiState

/**
 * SCREEN 11 — MULTI-UNIVERSITY COMPARE MATRIX SCREEN
 * - Side-by-side comparative table of 2 to 4 Russian medical universities
 * - Synchronized horizontal and vertical scrolling
 * - Categorized comparison criteria (Financials, Approvals, Clinicals, Campus, Climate)
 * - Remove and add university column actions
 * - Column-specific direct Apply buttons
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversityCompareScreen(
    initialSelectedIds: List<String> = listOf("bashkir", "kazan"),
    viewModel: UniversityViewModel = remember { UniversityViewModel() },
    onNavigateBack: () -> Unit,
    onApplyUniversity: (UniversityDto) -> Unit = {}
) {
    BackHandler { onNavigateBack() }
    val uniState by viewModel.uiState.collectAsState()
    val universities = when (val state = uniState) {
        is UniversityUiState.Success -> state.universities
        else -> emptyList()
    }

    var comparedIds by remember {
        mutableStateOf(
            if (initialSelectedIds.isNotEmpty()) initialSelectedIds.take(4)
            else listOf("bashkir", "kazan")
        )
    }

    LaunchedEffect(comparedIds) {
        comparedIds.forEach { id ->
            viewModel.getUniversityDetails(id)
        }
    }

    val comparedUniversities = comparedIds.mapNotNull { id ->
        viewModel.getUniversityById(id) ?: universities.find { it.id == id || it.code?.equals(id, ignoreCase = true) == true }
    }

    val horizontalScrollState = rememberScrollState()
    val verticalScrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Compare Universities",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Navy800
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Navy800)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${comparedIds.size}/4",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite
                                )
                            }
                        }
                        Text(
                            text = "Side-by-side metric comparison",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Navy800
                        )
                    }
                },
                actions = {
                    if (comparedIds.size < 4) {
                        TextButton(
                            onClick = {
                                // Add next available university
                                val available = universities.firstOrNull { !comparedIds.contains(it.id) }
                                if (available != null) {
                                    comparedIds = comparedIds + available.id
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = Navy800, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("+ Add", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Navy800)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(paddingValues)
        ) {
            // Horizontal scroll container holding the synchronized matrix columns
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(verticalScrollState)
                    .horizontalScroll(horizontalScrollState)
                    .padding(16.dp)
            ) {
                // 1. TOP HEADER ROW: UNIVERSITY PREVIEW CARDS
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    // Feature Label spacer column
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Navy900)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CompareArrows,
                                contentDescription = null,
                                tint = Color(0xFF93C5FD),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "CRITERIA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SurfaceWhite
                            )
                            Text(
                                text = "Comparison Matrix",
                                fontSize = 9.sp,
                                color = Color(0xFF94A3B8),
                                lineHeight = 12.sp
                            )
                        }
                    }

                    // Compared University Header Columns
                    comparedUniversities.forEach { uni ->
                        UniversityHeaderColumn(
                            university = uni,
                            canRemove = comparedUniversities.size > 2,
                            onRemove = {
                                comparedIds = comparedIds.filter { it != uni.id }
                            },
                            onApply = { onApplyUniversity(uni) }
                        )
                    }
                }

                // 2. CATEGORY 1: FINANCIALS & 6-YEAR MBBS BUDGET
                ComparisonSectionTitle("1. Financials & 6-Year Package", Icons.Default.Payments)
                ComparisonRow(
                    label = "Annual Tuition",
                    values = comparedUniversities.map { "₹${it.annualTuitionRub.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr" },
                    isHighlight = true,
                    highlightColor = MedRed
                )
                ComparisonRow(
                    label = "Hostel Fee",
                    values = comparedUniversities.map { "₹${it.annualHostelRub.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr" }
                )
                ComparisonRow(
                    label = "Indian Mess",
                    values = comparedUniversities.map { if (it.hasIndianMess) "₹90,000 / yr" else "Self-Cooking" }
                )
                ComparisonRow(
                    label = "Est. 6-Yr Total",
                    values = comparedUniversities.map {
                        val total = (it.annualTuitionRub + it.annualHostelRub + (if (it.hasIndianMess) 90000L else 0L) + 20000L) * 6
                        "₹${total.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}"
                    },
                    isHighlight = true,
                    highlightColor = Navy800
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 3. CATEGORY 2: RECOGNITION & ACCREDITATION
                ComparisonSectionTitle("2. Recognition & Approvals", Icons.Default.VerifiedUser)
                ComparisonRow(
                    label = "NMC Recognized",
                    values = comparedUniversities.map { if (it.isNmcRecognized) "✔ Verified (100%)" else "✖" },
                    isHighlight = true,
                    highlightColor = MedicalBlue
                )
                ComparisonRow(
                    label = "WHO / WDOMS",
                    values = comparedUniversities.map { "✔ Listed" }
                )
                ComparisonRow(
                    label = "Instruction",
                    values = comparedUniversities.map { "100% English Medium" }
                )
                ComparisonRow(
                    label = "Course Duration",
                    values = comparedUniversities.map { "${it.courseDurationYears} Years" }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 4. CATEGORY 3: ACADEMICS & CLINICAL EXPOSURE
                ComparisonSectionTitle("3. Academics & Clinical Training", Icons.Default.LocalHospital)
                ComparisonRow(
                    label = "Established",
                    values = comparedUniversities.map { "Est. ${it.establishedYear ?: 1930}" }
                )
                ComparisonRow(
                    label = "Ranking / Tag",
                    values = comparedUniversities.map { it.ranking ?: "Recognized" }
                )
                ComparisonRow(
                    label = "Teaching Beds",
                    values = comparedUniversities.map { "6,000+ Multi-Speciality" }
                )
                ComparisonRow(
                    label = "Clinical Starts",
                    values = comparedUniversities.map { "From 2nd Year" }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 5. CATEGORY 4: CAMPUS, HOSTEL & COMMUNITY
                ComparisonSectionTitle("4. Campus & Student Living", Icons.Default.HomeWork)
                ComparisonRow(
                    label = "Hostel Rooms",
                    values = comparedUniversities.map { "2-3 Sharing (Heated)" }
                )
                ComparisonRow(
                    label = "Indian Food",
                    values = comparedUniversities.map { if (it.hasIndianMess) "Indian Mess (Veg/Non)" else "Shared Kitchens" }
                )
                ComparisonRow(
                    label = "City / Region",
                    values = comparedUniversities.map { it.city }
                )
                ComparisonRow(
                    label = "Winter Temp",
                    values = comparedUniversities.map {
                        when {
                            it.city.contains("Moscow") -> "-8°C Avg"
                            it.city.contains("Crimea") -> "+2°C Mild"
                            it.city.contains("Kazan") -> "-11°C Avg"
                            else -> "-10°C Avg"
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 6. BOTTOM APPLY BUTTONS ROW
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.width(110.dp))
                    comparedUniversities.forEach { uni ->
                        Button(
                            onClick = { onApplyUniversity(uni) },
                            modifier = Modifier.width(190.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MedOrange, contentColor = SurfaceWhite),
                            contentPadding = PaddingValues(vertical = 10.dp)
                        ) {
                            Text(
                                text = "Apply to ${uni.id.replaceFirstChar { it.uppercase() }}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(48.dp).navigationBarsPadding())
            }
        }
    }
}

/**
 * Top Card Header Component for each compared University Column
 */
@Composable
private fun UniversityHeaderColumn(
    university: UniversityDto,
    canRemove: Boolean,
    onRemove: () -> Unit,
    onApply: () -> Unit
) {
    Surface(
        modifier = Modifier.width(190.dp),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(85.dp)
            ) {
                AsyncImage(
                    model = university.imageUrl,
                    contentDescription = university.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                if (canRemove) {
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Navy900.copy(alpha = 0.8f))
                            .clickable { onRemove() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = SurfaceWhite,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                university.ranking?.let { rank ->
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .align(Alignment.BottomStart)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MedRed)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = rank,
                            color = SurfaceWhite,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = university.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Navy800,
                    maxLines = 2,
                    lineHeight = 16.sp
                )
                Text(
                    text = university.city,
                    fontSize = 10.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun ComparisonSectionTitle(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(8.dp),
        color = Navy900.copy(alpha = 0.06f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Navy800, modifier = Modifier.size(15.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Navy800
            )
        }
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    values: List<String>,
    isHighlight: Boolean = false,
    highlightColor: Color = Navy800
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        shape = RoundedCornerShape(8.dp),
        color = SurfaceWhite,
        border = BorderStroke(0.8.dp, BorderLight)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Label Column
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                modifier = Modifier
                    .width(110.dp)
                    .padding(start = 10.dp, end = 6.dp)
            )

            // Values for each compared university
            values.forEach { valText ->
                Box(
                    modifier = Modifier
                        .width(190.dp)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = valText,
                        fontSize = if (isHighlight) 12.sp else 11.sp,
                        fontWeight = if (isHighlight) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (isHighlight) highlightColor else TextPrimary
                    )
                }
            }
        }
    }
}
