package com.medrussia.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.ALL_40_UNIVERSITIES
import com.medrussia.app.ui.viewmodel.UniversityViewModel
import kotlin.math.roundToLong

enum class SearchMode {
    BY_NAME,
    BY_BUDGET
}

/**
 * SCREEN 12 — 6-YEAR MBBS BUDGET CALCULATOR
 * - Clean Search Box with Dropdown Options (Search by Name / Search by Budget)
 * - Real-time itemized cost breakdown (Tuition, Hostel, Mess, Insurance, 1st Year Admission, Pocket Money)
 * - Live currency conversion (INR ₹ <-> RUB ₽)
 * - Dynamic 6-year financial forecast matrix
 * - Comparison savings indicator against Indian Private Medical Colleges
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetCalculatorScreen(
    initialUniversityId: String = "bashkir",
    viewModel: UniversityViewModel = remember { UniversityViewModel() },
    onNavigateBack: () -> Unit,
    onApplyWithBudget: (UniversityDto, Long) -> Unit = { _, _ -> }
) {
    BackHandler { onNavigateBack() }

    val focusManager = LocalFocusManager.current

    var selectedUniId by remember { mutableStateOf(initialUniversityId) }
    val selectedUni = viewModel.getUniversityById(selectedUniId)

    // Search Mode and Query
    var searchMode by remember { mutableStateOf(SearchMode.BY_NAME) }
    var searchQuery by remember { mutableStateOf("") }
    var showModeDropdown by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }

    // Calculation states (in INR / RUB)
    var isCurrencyInr by remember { mutableStateOf(true) }
    val rubToInrRate = 0.95 // 1 RUB = 0.95 INR approx

    // Dynamic cost sliders (Values in INR)
    var annualTuitionInr by remember { mutableStateOf(selectedUni.annualTuitionRub.toFloat()) }
    var annualHostelInr by remember { mutableStateOf(selectedUni.annualHostelRub.toFloat()) }
    var annualMessInr by remember { mutableStateOf(if (selectedUni.hasIndianMess) 90000f else 60000f) }
    var annualInsuranceInr by remember { mutableStateOf(20000f) }
    var oneTimeFirstYearInr by remember { mutableStateOf(150000f) }
    var monthlyPocketMoneyInr by remember { mutableStateOf(10000f) }

    // When university selection changes, update values
    LaunchedEffect(selectedUniId) {
        val uni = viewModel.getUniversityById(selectedUniId)
        annualTuitionInr = uni.annualTuitionRub.toFloat()
        annualHostelInr = uni.annualHostelRub.toFloat()
        annualMessInr = if (uni.hasIndianMess) 90000f else 60000f
    }

    // Matching suggestions for search by name
    val matchingUniversities = remember(searchQuery, searchMode) {
        if (searchMode == SearchMode.BY_NAME && searchQuery.isNotBlank()) {
            ALL_40_UNIVERSITIES.filter { uni ->
                uni.name.contains(searchQuery, ignoreCase = true) ||
                        uni.city.contains(searchQuery, ignoreCase = true)
            }.take(5)
        } else {
            emptyList()
        }
    }

    // Calculations
    val annualLivingTotal = annualHostelInr + annualMessInr + annualInsuranceInr + (monthlyPocketMoneyInr * 12)
    val year1Total = annualTuitionInr + annualLivingTotal + oneTimeFirstYearInr
    val years2to6Annual = annualTuitionInr + annualLivingTotal
    val total6YearsInr = (year1Total + (years2to6Annual * 5)).roundToLong()
    val total6YearsRub = (total6YearsInr / rubToInrRate).roundToLong()

    val indianPrivateCostInr = 8500000L // Approx 85 Lakhs in India
    val savingsInr = (indianPrivateCostInr - total6YearsInr).coerceAtLeast(0L)

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "6-Year Budget Calculator",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy800
                        )
                        Text(
                            text = "Itemized MBBS investment & live forex projection",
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
                actions = {
                    // Currency Toggle Switch (INR / RUB)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Navy900.copy(alpha = 0.08f),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { isCurrencyInr = !isCurrencyInr }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CurrencyExchange,
                                contentDescription = null,
                                tint = Navy800,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isCurrencyInr) "INR (₹)" else "RUB (₽)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Navy800
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        },
        bottomBar = {
            // Sticky Apply & Reserve Bar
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
                            text = "Estimated 6-Year Total",
                            fontSize = 10.5.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = if (isCurrencyInr) "₹${total6YearsInr.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}"
                            else "₽${total6YearsRub.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MedRed
                        )
                    }

                    Button(
                        onClick = { onApplyWithBudget(selectedUni, total6YearsInr) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MedOrange,
                            contentColor = SurfaceWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Lock in Budget",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SurfaceWhite
                        )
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
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // =========================================================================
            // 1. SEARCH BOX WITH DROPDOWN OPTIONS (BY NAME / BY BUDGET)
            // =========================================================================
            Column {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderLight),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Dropdown Mode Trigger Button
                        Box {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showModeDropdown = true },
                                color = Navy900.copy(alpha = 0.06f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = if (searchMode == SearchMode.BY_NAME) Icons.Default.School else Icons.Default.Payments,
                                        contentDescription = null,
                                        tint = Navy800,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (searchMode == SearchMode.BY_NAME) "Name" else "Budget",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Navy800
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Dropdown",
                                        tint = Navy800,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showModeDropdown,
                                onDismissRequest = { showModeDropdown = false },
                                modifier = Modifier.background(SurfaceWhite)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.School, contentDescription = null, tint = Navy800, modifier = Modifier.size(18.dp))
                                            Text(text = "Search by Name", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    onClick = {
                                        searchMode = SearchMode.BY_NAME
                                        searchQuery = ""
                                        showModeDropdown = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Payments, contentDescription = null, tint = MedRed, modifier = Modifier.size(18.dp))
                                            Text(text = "Search by Budget", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    },
                                    onClick = {
                                        searchMode = SearchMode.BY_BUDGET
                                        searchQuery = ""
                                        showModeDropdown = false
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Vertical Divider
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(26.dp)
                                .background(BorderLight)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        // Search Input Box
                        TextField(
                            value = searchQuery,
                            onValueChange = { input ->
                                searchQuery = input
                                showSuggestions = input.isNotBlank() && searchMode == SearchMode.BY_NAME

                                if (searchMode == SearchMode.BY_BUDGET) {
                                    val numericBudget = input.filter { it.isDigit() }.toLongOrNull()
                                    if (numericBudget != null && numericBudget > 0) {
                                        annualTuitionInr = numericBudget.toFloat().coerceIn(150000f, 850000f)
                                        // Auto-match closest university
                                        val closestUni = ALL_40_UNIVERSITIES.minByOrNull {
                                            kotlin.math.abs(it.annualTuitionRub - numericBudget)
                                        }
                                        if (closestUni != null) {
                                            selectedUniId = closestUni.id
                                        }
                                    }
                                }
                            },
                            placeholder = {
                                Text(
                                    text = if (searchMode == SearchMode.BY_NAME) "Search university name..." else "Enter annual budget in ₹...",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (searchMode == SearchMode.BY_BUDGET) KeyboardType.Number else KeyboardType.Text,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(onSearch = {
                                showSuggestions = false
                                focusManager.clearFocus()
                            }),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    showSuggestions = false
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Autocomplete Suggestions Dropdown
                if (showSuggestions && matchingUniversities.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderLight),
                        shadowElevation = 6.dp
                    ) {
                        Column(modifier = Modifier.padding(4.dp)) {
                            matchingUniversities.forEach { uni ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedUniId = uni.id
                                            searchQuery = uni.name
                                            showSuggestions = false
                                            focusManager.clearFocus()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = uni.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Navy800
                                        )
                                        Text(
                                            text = "${uni.city} • ${uni.ranking ?: "Recognized"}",
                                            fontSize = 10.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Text(
                                        text = "₹${(uni.annualTuitionRub / 100000.0).toString().take(3)}L / yr",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MedRed
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Slim Selected University Confirmation Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Navy900.copy(alpha = 0.05f),
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = Navy800,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${selectedUni.name} (${selectedUni.city.split(",")[0]})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800,
                            maxLines = 1
                        )
                    }

                    Text(
                        text = "Base: ₹${(selectedUni.annualTuitionRub / 100000.0).toString().take(3)}L/yr",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MedRed
                    )
                }
            }

            // =========================================================================
            // 2. HERO TOTAL PACKAGE SUMMARY CARD
            // =========================================================================
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Navy900,
                shadowElevation = 6.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "6-YEAR TOTAL INVESTMENT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF93C5FD),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isCurrencyInr) "₹${total6YearsInr.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}"
                                else "₽${total6YearsRub.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SurfaceWhite
                            )
                        }

                        // Savings Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF059669))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Save ₹${(savingsInr / 100000)} Lakhs",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite
                                )
                                Text(
                                    text = "vs India Private",
                                    fontSize = 8.5.sp,
                                    color = Color(0xFFD1FAE5)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SurfaceWhite.copy(alpha = 0.12f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Year 1 vs Remaining Years Breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "1st Year Total", fontSize = 10.5.sp, color = Color(0xFF94A3B8))
                            Text(
                                text = if (isCurrencyInr) "₹${year1Total.roundToLong().toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}"
                                else "₽${(year1Total / rubToInrRate).roundToLong().toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite
                            )
                            Text(text = "(Includes Admission & Flight)", fontSize = 8.5.sp, color = Color(0xFF64748B))
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Years 2 to 6 Annual", fontSize = 10.5.sp, color = Color(0xFF94A3B8))
                            Text(
                                text = if (isCurrencyInr) "₹${years2to6Annual.roundToLong().toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr"
                                else "₽${(years2to6Annual / rubToInrRate).roundToLong().toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite
                            )
                            Text(text = "(Tuition + Living only)", fontSize = 8.5.sp, color = Color(0xFF64748B))
                        }
                    }
                }
            }

            // =========================================================================
            // 3. ITEMIZED EXPENSE SLIDERS
            // =========================================================================
            Text(
                text = "Itemized Expense Controls",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Navy800
            )

            // Slider 1: Tuition Fee
            BudgetSliderCard(
                title = "Annual Tuition Fee",
                subtitle = "Government Russian medical university academic fee",
                icon = Icons.Default.School,
                value = annualTuitionInr,
                valueRange = 150000f..850000f,
                step = 10000f,
                isCurrencyInr = isCurrencyInr,
                rubRate = rubToInrRate,
                onValueChange = { annualTuitionInr = it }
            )

            // Slider 2: Hostel Accommodation
            BudgetSliderCard(
                title = "Hostel Accommodation",
                subtitle = "2-3 sharing heated dorms with Wi-Fi & laundry",
                icon = Icons.Default.HomeWork,
                value = annualHostelInr,
                valueRange = 20000f..100000f,
                step = 5000f,
                isCurrencyInr = isCurrencyInr,
                rubRate = rubToInrRate,
                onValueChange = { annualHostelInr = it }
            )

            // Slider 3: Indian Food Mess
            BudgetSliderCard(
                title = "Indian Food Mess",
                subtitle = "3 hot meals/day (North & South Indian menu)",
                icon = Icons.Default.Restaurant,
                value = annualMessInr,
                valueRange = 0f..120000f,
                step = 5000f,
                isCurrencyInr = isCurrencyInr,
                rubRate = rubToInrRate,
                onValueChange = { annualMessInr = it }
            )

            // Slider 4: Medical Insurance & Visa
            BudgetSliderCard(
                title = "Medical Insurance & Visa",
                subtitle = "Annual health coverage, hospital access & visa extension",
                icon = Icons.Default.HealthAndSafety,
                value = annualInsuranceInr,
                valueRange = 10000f..40000f,
                step = 2000f,
                isCurrencyInr = isCurrencyInr,
                rubRate = rubToInrRate,
                onValueChange = { annualInsuranceInr = it }
            )

            // Slider 5: 1st Year One-Time Costs
            BudgetSliderCard(
                title = "1st Year One-Time Admission",
                subtitle = "Documentation, MEA apostille, ministry equivalence & flight",
                icon = Icons.Default.FlightTakeoff,
                value = oneTimeFirstYearInr,
                valueRange = 50000f..250000f,
                step = 10000f,
                isCurrencyInr = isCurrencyInr,
                rubRate = rubToInrRate,
                onValueChange = { oneTimeFirstYearInr = it }
            )

            // Slider 6: Monthly Pocket Money
            BudgetSliderCard(
                title = "Monthly Personal Pocket Money",
                subtitle = "SIM card, groceries, local transport & leisure",
                icon = Icons.Default.AccountBalanceWallet,
                value = monthlyPocketMoneyInr,
                valueRange = 5000f..25000f,
                step = 1000f,
                isCurrencyInr = isCurrencyInr,
                rubRate = rubToInrRate,
                unitSuffix = "/ mo",
                onValueChange = { monthlyPocketMoneyInr = it }
            )

            // =========================================================================
            // 4. YEAR-BY-YEAR 6-YEAR SCHEDULE TABLE
            // =========================================================================
            Text(
                text = "Year-by-Year Financial Schedule",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Navy800
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    (1..6).forEach { year ->
                        val yearTotal = if (year == 1) year1Total else years2to6Annual
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (year == 1) MedRed else Navy800.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$year",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (year == 1) SurfaceWhite else Navy800
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Year $year ${if (year == 1) "(First Year)" else if (year == 6) "(Final Internship)" else ""}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Navy800
                                    )
                                    Text(
                                        text = if (year == 1) "Tuition + Living + Admission" else "Tuition + Living",
                                        fontSize = 9.5.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Text(
                                text = if (isCurrencyInr) "₹${yearTotal.roundToLong().toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}"
                                else "₽${(yearTotal / rubToInrRate).roundToLong().toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (year == 1) MedRed else Navy800
                            )
                        }

                        if (year < 6) {
                            HorizontalDivider(color = BorderLight, modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Interactive Slider Card Component for each itemized fee category
 */
@Composable
private fun BudgetSliderCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    isCurrencyInr: Boolean,
    rubRate: Double,
    unitSuffix: String = "/ yr",
    onValueChange: (Float) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MedicalBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MedicalBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = title,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800
                        )
                        Text(
                            text = subtitle,
                            fontSize = 9.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Current Value Display
                val displayAmount = if (isCurrencyInr) value.roundToLong() else (value / rubRate).roundToLong()
                Text(
                    text = "${if (isCurrencyInr) "₹" else "₽"}${displayAmount.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} $unitSuffix",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MedRed
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = ((valueRange.endInclusive - valueRange.start) / step).toInt() - 1,
                colors = SliderDefaults.colors(
                    thumbColor = MedRed,
                    activeTrackColor = MedRed,
                    inactiveTrackColor = Color(0xFFE2E8F0)
                )
            )
        }
    }
}
