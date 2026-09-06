package com.medrussia.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.UniversityUiState
import com.medrussia.app.ui.viewmodel.UniversityViewModel

/**
 * SCREEN 09 — UNIVERSITY EXPLORER DIRECTORY
 * - Search by name and city
 * - Horizontal category filter chips (NMC, Indian Mess, Budget, Ranking)
 * - Sorting dropdown
 * - Interactive university cards with comparison selection
 * - Floating bottom compare action bar (up to 4 universities)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversityListScreen(
    viewModel: UniversityViewModel = remember { UniversityViewModel() },
    onNavigateBack: (() -> Unit)? = null,
    onUniversityClick: (String) -> Unit,
    onCompareClick: (List<String>) -> Unit
) {
    if (onNavigateBack != null) {
        BackHandler { onNavigateBack() }
    }

    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val selectedSort by viewModel.selectedSort.collectAsState()
    val selectedForCompare by viewModel.selectedForCompare.collectAsState()

    var showSortMenu by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    val filterChips = listOf(
        "All",
        "NMC Recognized",
        "Indian Mess",
        "Budget (< ₹3.5L)",
        "Top Ranked"
    )

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filter Universities",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Navy800
                    )
                    TextButton(
                        onClick = {
                            viewModel.onFilterSelected("All")
                            showFilterSheet = false
                        }
                    ) {
                        Text(
                            text = "Reset All",
                            fontSize = 12.sp,
                            color = MedRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFFF1F5F9))

                filterChips.forEach { chip ->
                    val isSelected = selectedFilter == chip
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                viewModel.onFilterSelected(chip)
                                showFilterSheet = false
                            },
                        color = if (isSelected) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (isSelected) MedicalBlue else BorderLight),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = chip,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MedicalBlue else Navy800
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MedicalBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Medical Universities",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )
                },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Navy800
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceWhite
                )
            )
        },
        bottomBar = {
            // Floating Multi-University Comparison Action Bar
            AnimatedVisibility(
                visible = selectedForCompare.isNotEmpty(),
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Navy900,
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceWhite.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${selectedForCompare.size}",
                                    color = SurfaceWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = "${selectedForCompare.size} Selected",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite
                                )
                                Text(
                                    text = "Tap compare to view side-by-side",
                                    fontSize = 10.sp,
                                    color = Color(0xFF93C5FD)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(
                                onClick = { viewModel.clearCompare() },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF94A3B8))
                            ) {
                                Text(text = "Clear", fontSize = 11.5.sp)
                            }

                            Button(
                                onClick = { onCompareClick(selectedForCompare.toList()) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MedOrange,
                                    contentColor = SurfaceWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Compare",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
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
                .padding(paddingValues)
        ) {
            // 1. Thinner, Sleek Search Bar Input
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .height(40.dp),
                shape = RoundedCornerShape(10.dp),
                color = SurfaceWhite,
                shadowElevation = 0.5.dp,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TextMuted,
                        modifier = Modifier.size(17.dp)
                    )
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 13.sp,
                            color = Navy800,
                            fontWeight = FontWeight.Normal
                        ),
                        cursorBrush = SolidColor(MedOrange),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search universities, cities...",
                                    fontSize = 13.sp,
                                    color = TextMuted
                                )
                            }
                            innerTextField()
                        }
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.onSearchQueryChanged("") },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = TextMuted,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            // 2. Streamlined Filters, Active State & Sorting Control Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Filters Trigger Button with Active State Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { showFilterSheet = true },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selectedFilter != "All") Navy800 else SurfaceWhite,
                        border = BorderStroke(1.dp, if (selectedFilter != "All") Navy800 else BorderLight),
                        shadowElevation = 0.5.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Filters",
                                tint = if (selectedFilter != "All") SurfaceWhite else Navy800,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (selectedFilter == "All") "Filters" else "Filter: $selectedFilter",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedFilter != "All") SurfaceWhite else Navy800
                            )
                        }
                    }

                    if (selectedFilter != "All") {
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { viewModel.onFilterSelected("All") },
                            shape = CircleShape,
                            color = Color(0xFFF1F5F9)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear filter",
                                tint = TextSecondary,
                                modifier = Modifier.padding(4.dp).size(12.dp)
                            )
                        }
                    }
                }

                // Compact, subtle sort dropdown button
                Box {
                    Surface(
                        modifier = Modifier.clickable { showSortMenu = true },
                        shape = RoundedCornerShape(7.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(0.8.dp, BorderLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sort,
                                contentDescription = "Sort",
                                tint = TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = selectedSort,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Navy800
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        listOf("Popularity", "Fee: Low to High", "Fee: High to Low").forEach { sort ->
                            DropdownMenuItem(
                                text = { Text(sort, fontSize = 12.sp) },
                                onClick = {
                                    viewModel.onSortSelected(sort)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // 3. Count Summary Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (uiState) {
                    is UniversityUiState.Success -> {
                        val count = (uiState as UniversityUiState.Success).universities.size
                        Text(
                            text = "Showing $count universities",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                    else -> Text("Loading universities...", fontSize = 12.sp, color = TextSecondary)
                }
            }

            // 4. University Cards List
            when (uiState) {
                is UniversityUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Navy800)
                    }
                }
                is UniversityUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (uiState as UniversityUiState.Error).message,
                            color = MedRed,
                            fontSize = 13.sp
                        )
                    }
                }
                is UniversityUiState.Success -> {
                    val universities = (uiState as UniversityUiState.Success).universities
                    if (universities.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No medical universities found matching criteria.",
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 90.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(universities, key = { it.id }) { university ->
                                UniversityDirectoryCard(
                                    university = university,
                                    isSelectedForCompare = selectedForCompare.contains(university.id),
                                    onCompareToggle = { viewModel.toggleCompare(university.id) },
                                    onClick = { onUniversityClick(university.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * High-Fidelity University Directory Card Component
 */
@Composable
fun UniversityDirectoryCard(
    university: UniversityDto,
    isSelectedForCompare: Boolean,
    onCompareToggle: () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        shadowElevation = 3.dp,
        border = BorderStroke(
            1.dp,
            if (isSelectedForCompare) Navy800 else BorderLight
        )
    ) {
        Column {
            // Campus Hero Image with Top Overlay Badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                AsyncImage(
                    model = university.imageUrl,
                    contentDescription = university.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Dark gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.6f)
                                )
                            )
                        )
                )

                // Ranking badge top left
                university.ranking?.let { rank ->
                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Navy900.copy(alpha = 0.85f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = rank,
                            color = SurfaceWhite,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Established badge top right
                university.establishedYear?.let { year ->
                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .align(Alignment.TopEnd)
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceWhite.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Est. $year",
                            color = Navy800,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // City Name Bottom Left
                Row(
                    modifier = Modifier
                        .padding(10.dp)
                        .align(Alignment.BottomStart),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = SurfaceWhite,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = university.city,
                        color = SurfaceWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Card Body Content
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = university.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Navy800,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Verification Badges Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (university.isNmcRecognized) {
                        BadgePill(
                            label = "NMC Recognized",
                            icon = Icons.Default.Verified,
                            textColor = MedicalBlue,
                            bgColor = MedicalBlueLight
                        )
                    }
                    if (university.hasIndianMess) {
                        BadgePill(
                            label = "Indian Mess",
                            icon = Icons.Default.Restaurant,
                            textColor = Color(0xFFC2410C),
                            bgColor = Color(0xFFFF8A4D).copy(alpha = 0.18f),
                            borderColor = Color(0xFFFF8A4D).copy(alpha = 0.45f)
                        )
                    }
                    BadgePill(
                        label = "6-Yr English",
                        icon = Icons.Default.Language,
                        textColor = Color(0xFF059669),
                        bgColor = Color(0xFFD1FAE5)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Divider(color = BorderLight, thickness = 0.8.dp)

                Spacer(modifier = Modifier.height(10.dp))

                // Fee & Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Annual Tuition Fee",
                            fontSize = 9.5.sp,
                            color = TextSecondary
                        )
                        if (university.annualTuitionRub > 0L) {
                            Text(
                                text = "₹${(university.annualTuitionRub).toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MedRed
                            )
                        } else {
                            Text(
                                text = "View Fee Details",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalBlue
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Compare Checkbox Button
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onCompareToggle() },
                            color = if (isSelectedForCompare) Navy800 else SurfaceBackground,
                            border = BorderStroke(1.dp, if (isSelectedForCompare) Navy800 else BorderLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSelectedForCompare) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = "Compare",
                                    tint = if (isSelectedForCompare) SurfaceWhite else Navy800,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isSelectedForCompare) "Added" else "Compare",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelectedForCompare) SurfaceWhite else Navy800
                                )
                            }
                        }

                        // View Details Button
                        Button(
                            onClick = onClick,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedicalBlue,
                                contentColor = SurfaceWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Details →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    textColor: Color,
    bgColor: Color,
    borderColor: Color? = null
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = bgColor,
        border = borderColor?.let { BorderStroke(0.8.dp, it) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}
