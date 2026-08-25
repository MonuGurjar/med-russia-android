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
    onNavigateBack: () -> Unit,
    onUniversityClick: (String) -> Unit,
    onCompareClick: (List<String>) -> Unit
) {
    BackHandler { onNavigateBack() }

    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val selectedSort by viewModel.selectedSort.collectAsState()
    val selectedForCompare by viewModel.selectedForCompare.collectAsState()

    var showSortMenu by remember { mutableStateOf(false) }

    val filterChips = listOf(
        "All",
        "NMC Recognized",
        "Indian Mess",
        "Budget (< ₹3.5L)",
        "Top Ranked"
    )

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
                                text = "Medical Universities",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Navy800
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MedicalBlueLight)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "38+ NMC",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalBlue
                                )
                            }
                        }
                        Text(
                            text = "Direct government admission • 6-Yr MBBS",
                            fontSize = 10.5.sp,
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
                        .navigationBarsPadding()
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
                                    text = "Selected to Compare",
                                    color = SurfaceWhite,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Max 4 universities",
                                    color = Color(0xFF93C5FD),
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { viewModel.clearCompare() },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF94A3B8))
                            ) {
                                Text("Clear", fontSize = 11.5.sp)
                            }

                            Button(
                                onClick = { onCompareClick(selectedForCompare.toList()) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MedRed,
                                    contentColor = SurfaceWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Compare →",
                                    fontSize = 12.5.sp,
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
            // 1. Search Bar Input
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = { Text("Search universities, cities...", fontSize = 13.sp, color = TextMuted) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = Navy800,
                            unfocusedTextColor = Navy800,
                            cursorColor = MedOrange
                        )
                    )
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 2. Horizontal Scrolling Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filterChips.forEach { chip ->
                    val isSelected = selectedFilter == chip
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onFilterSelected(chip) },
                        label = {
                            Text(
                                text = chip,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        shape = RoundedCornerShape(999.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Navy800,
                            selectedLabelColor = SurfaceWhite,
                            containerColor = SurfaceWhite,
                            labelColor = TextPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) Navy800 else BorderLight
                        )
                    )
                }
            }

            // 3. Count Summary & Sorting Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (uiState) {
                    is UniversityUiState.Success -> {
                        val count = (uiState as UniversityUiState.Success).universities.size
                        Text(
                            text = "Showing $count universities",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                    else -> Text("Loading...", fontSize = 11.5.sp, color = TextSecondary)
                }

                // Sort Dropdown Button
                Box {
                    Surface(
                        modifier = Modifier.clickable { showSortMenu = true },
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sort,
                                contentDescription = "Sort",
                                tint = Navy800,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = selectedSort,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy800
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        listOf("Popularity", "Fee: Low to High", "Fee: High to Low").forEach { sort ->
                            DropdownMenuItem(
                                text = { Text(sort, fontSize = 12.5.sp) },
                                onClick = {
                                    viewModel.onSortSelected(sort)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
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
                            textColor = SurfaceWhite,
                            bgColor = Color(0xFFEA580C)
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
                        Text(
                            text = "₹${(university.annualTuitionRub).toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MedRed
                        )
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
    bgColor: Color
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Row(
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
