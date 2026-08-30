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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.ALL_40_UNIVERSITIES
import com.medrussia.app.ui.viewmodel.UniversityViewModel
import kotlin.math.roundToLong

enum class MealPlan(val label: String, val annualCostInr: Long, val desc: String) {
    INDIAN_MESS("Indian Mess", 90000L, "3 hot meals/day (North & South Indian)"),
    SELF_COOKING("Self Cooking", 45000L, "Dorm kitchen & grocery shopping")
}

enum class LivingTier(val label: String, val monthlyInr: Long, val desc: String) {
    ECONOMY("Economy", 8000L, "₹8k/mo • Basic essentials & SIM"),
    STANDARD("Standard", 12000L, "₹12k/mo • Transport, groceries & leisure"),
    COMFORT("Comfort", 18000L, "₹18k/mo • Premium dining & travel")
}

/**
 * SCREEN 12 — PROFESSIONAL 6-YEAR MBBS BUDGET CALCULATOR
 * - University selector with instant search & popular university chips
 * - Real-time itemized cost breakdown (Tuition, Hostel, Mess, Insurance, 1st Year Package, Personal Expenses)
 * - Professional segmented option pills instead of messy sliders
 * - Live currency toggle (INR ₹ <-> RUB ₽)
 * - Year-by-Year 6-Year Financial Schedule
 * - Comparison indicator against Indian Private Medical Colleges (85L+ savings)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetCalculatorScreen(
    initialUniversityId: String = "bashkir",
    viewModel: UniversityViewModel = remember { UniversityViewModel() },
    onNavigateBack: (() -> Unit)? = null,
    onApplyWithBudget: (UniversityDto, Long) -> Unit = { _, _ -> }
) {
    if (onNavigateBack != null) {
        BackHandler { onNavigateBack() }
    }

    val focusManager = LocalFocusManager.current

    var selectedUniId by remember { mutableStateOf(initialUniversityId) }
    val selectedUni = viewModel.getUniversityById(selectedUniId)

    var searchQuery by remember { mutableStateOf("") }
    var showSuggestions by remember { mutableStateOf(false) }

    // Currency toggle
    var isCurrencyInr by remember { mutableStateOf(true) }
    val rubToInrRate = 0.95 // 1 RUB = 0.95 INR approx

    // Segmented option states (clean, professional choices)
    var selectedMealPlan by remember { mutableStateOf(MealPlan.INDIAN_MESS) }
    var selectedLivingTier by remember { mutableStateOf(LivingTier.STANDARD) }

    // Cost parameters
    val annualTuitionInr = selectedUni.annualTuitionRub.toLong()
    val annualHostelInr = selectedUni.annualHostelRub.toLong()
    val annualMessInr = selectedMealPlan.annualCostInr
    val annualInsuranceInr = 20000L
    val oneTimeFirstYearInr = 150000L
    val annualPocketMoneyInr = selectedLivingTier.monthlyInr * 12

    // Matching suggestions for search
    val matchingUniversities = remember(searchQuery) {
        if (searchQuery.isNotBlank()) {
            ALL_40_UNIVERSITIES.filter { uni ->
                uni.name.contains(searchQuery, ignoreCase = true) ||
                uni.city.contains(searchQuery, ignoreCase = true)
            }.take(5)
        } else {
            emptyList()
        }
    }

    // Totals calculations
    val annualLivingTotal = annualHostelInr + annualMessInr + annualInsuranceInr + annualPocketMoneyInr
    val year1Total = annualTuitionInr + annualLivingTotal + oneTimeFirstYearInr
    val years2to6Annual = annualTuitionInr + annualLivingTotal
    val total6YearsInr = year1Total + (years2to6Annual * 5)
    val total6YearsRub = (total6YearsInr / rubToInrRate).roundToLong()

    val indianPrivateCostInr = 8500000L // Approx 85 Lakhs in India
    val savingsInr = (indianPrivateCostInr - total6YearsInr).coerceAtLeast(0L)

    val scrollState = rememberScrollState()

    fun formatMoney(amountInr: Long): String {
        return if (isCurrencyInr) {
            "₹" + String.format("%,d", amountInr)
        } else {
            "₽" + String.format("%,d", (amountInr / rubToInrRate).roundToLong())
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                            text = "Transparent itemized MBBS investment plan",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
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
                actions = {
                    // Currency Toggle Switch (INR / RUB)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { isCurrencyInr = !isCurrencyInr }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CurrencyExchange,
                                contentDescription = null,
                                tint = MedicalBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isCurrencyInr) "INR (₹)" else "RUB (₽)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalBlue
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        },
        bottomBar = {
            // Sticky Apply & Lock Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                shadowElevation = 12.dp,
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
                            text = "Estimated 6-Year Total Package",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = formatMoney(total6YearsInr),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy900
                        )
                    }

                    Button(
                        onClick = { onApplyWithBudget(selectedUni, total6YearsInr) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MedOrange,
                            contentColor = SurfaceWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Lock in Budget",
                            fontSize = 13.sp,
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
            // 1. UNIVERSITY SEARCH & SELECTOR
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, BorderLight),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MedicalBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TextField(
                            value = searchQuery,
                            onValueChange = { input ->
                                searchQuery = input
                                showSuggestions = input.isNotBlank()
                            },
                            placeholder = {
                                Text(
                                    text = "Search university (e.g. Bashkir, Kazan, Crimea)...",
                                    fontSize = 12.5.sp,
                                    color = TextMuted
                                )
                            },
                            singleLine = true,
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

                // Autocomplete Suggestions
                if (showSuggestions && matchingUniversities.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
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
                                            searchQuery = ""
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

            // Quick University Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "Bashkir" to "bashkir",
                    "Kazan Federal" to "kazan_federal",
                    "Crimea" to "crimea_federal",
                    "Kursk" to "kursk_state"
                ).forEach { (label, id) ->
                    val isSelected = selectedUniId == id
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) Navy800 else SurfaceWhite,
                        border = BorderStroke(1.dp, if (isSelected) Navy800 else BorderLight),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedUniId = id }
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) SurfaceWhite else Navy800,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 6.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            // Selected University Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFEFF6FF),
                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = MedicalBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = selectedUni.name,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy900,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${selectedUni.city} • NMC Compliant English Medium",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                    ) {
                        Text(
                            text = "Tuition: ${formatMoney(annualTuitionInr)}/yr",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MedicalBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // 2. HERO TOTAL INVESTMENT SUMMARY CARD
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Navy900,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TOTAL 6-YEAR MBBS INVESTMENT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF93C5FD),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatMoney(total6YearsInr),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = SurfaceWhite
                            )
                        }

                        // Savings Badge
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF059669)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Save ₹${(savingsInr / 100000)} Lakhs",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite
                                )
                                Text(
                                    text = "vs Indian Private Colleges",
                                    fontSize = 8.5.sp,
                                    color = Color(0xFFD1FAE5)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = SurfaceWhite.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Year 1 vs Year 2-6 Split
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "1st Year Total Package", fontSize = 10.5.sp, color = Color(0xFF94A3B8))
                            Text(
                                text = formatMoney(year1Total),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite
                            )
                            Text(text = "Tuition + Living + 1st Yr Admission", fontSize = 8.5.sp, color = Color(0xFF64748B))
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "Years 2 to 6 (Annual)", fontSize = 10.5.sp, color = Color(0xFF94A3B8))
                            Text(
                                text = "${formatMoney(years2to6Annual)} / yr",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite
                            )
                            Text(text = "Annual Tuition + Living", fontSize = 8.5.sp, color = Color(0xFF64748B))
                        }
                    }
                }
            }

            // 3. STRUCTURED ITEMIZED BREAKDOWN CARDS
            Text(
                text = "Itemized Fee Breakdown",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Navy800
            )

            // Card 1: University Academic & Hostel Fees (Fixed Official Rates)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFEFF6FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(17.dp))
                            }
                            Column {
                                Text(text = "University Academic Fees", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Navy800)
                                Text(text = "Direct government university rates", fontSize = 9.5.sp, color = TextSecondary)
                            }
                        }
                        Text(
                            text = "${formatMoney(annualTuitionInr + annualHostelInr)} / yr",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy900
                        )
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    // Tuition line
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "• Annual Tuition Fee", fontSize = 11.sp, color = TextSecondary)
                        Text(text = formatMoney(annualTuitionInr), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Navy800)
                    }
                    // Hostel line
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "• Campus Hostel & Central Heating", fontSize = 11.sp, color = TextSecondary)
                        Text(text = formatMoney(annualHostelInr), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Navy800)
                    }
                }
            }

            // Card 2: Meal & Food Plan (Segmented Selector)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFEF3C7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Restaurant, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(17.dp))
                            }
                            Column {
                                Text(text = "Meal & Mess Option", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Navy800)
                                Text(text = selectedMealPlan.desc, fontSize = 9.5.sp, color = TextSecondary)
                            }
                        }
                        Text(
                            text = "${formatMoney(annualMessInr)} / yr",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy900
                        )
                    }

                    // Segmented Options
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealPlan.values().forEach { plan ->
                            val isSelected = selectedMealPlan == plan
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFFFEF3C7) else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFFF59E0B) else BorderLight),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedMealPlan = plan }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = plan.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF92400E) else Navy800
                                    )
                                    Text(
                                        text = formatMoney(plan.annualCostInr) + "/yr",
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color(0xFFB45309) else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Card 3: Personal Pocket Money & Living Style (Segmented Selector)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF0FDF4)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(17.dp))
                            }
                            Column {
                                Text(text = "Personal Expenses & Pocket Money", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Navy800)
                                Text(text = selectedLivingTier.desc, fontSize = 9.5.sp, color = TextSecondary)
                            }
                        }
                        Text(
                            text = "${formatMoney(annualPocketMoneyInr)} / yr",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy900
                        )
                    }

                    // Segmented Options
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LivingTier.values().forEach { tier ->
                            val isSelected = selectedLivingTier == tier
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Color(0xFFF0FDF4) else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (isSelected) SuccessGreen else BorderLight),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedLivingTier = tier }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = tier.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF166534) else Navy800
                                    )
                                    Text(
                                        text = "${formatMoney(tier.monthlyInr)}/mo",
                                        fontSize = 10.sp,
                                        color = if (isSelected) SuccessGreen else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Card 4: Mandatory Insurance & 1st Year Onboarding (Fixed Official Packages)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF5F3FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(17.dp))
                            }
                            Column {
                                Text(text = "Insurance & Admission Package", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Navy800)
                                Text(text = "Government regulatory & onboarding costs", fontSize = 9.5.sp, color = TextSecondary)
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(text = "• Annual Medical Insurance & Visa Extension", fontSize = 11.sp, color = TextSecondary)
                            Text(text = "Comprehensive clinical coverage in Russian state hospitals", fontSize = 8.5.sp, color = TextMuted)
                        }
                        Text(text = "${formatMoney(annualInsuranceInr)}/yr", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Navy800)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(text = "• 1st Year One-Time Admission & Apostille", fontSize = 11.sp, color = TextSecondary)
                            Text(text = "MEA apostille, translation, ministry invitation & airport transfer", fontSize = 8.5.sp, color = TextMuted)
                        }
                        Text(text = "${formatMoney(oneTimeFirstYearInr)} (Year 1)", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = MedOrange)
                    }
                }
            }

            // 4. YEAR-BY-YEAR 6-YEAR FINANCIAL SCHEDULE TABLE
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
                border = BorderStroke(1.dp, BorderLight),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    (1..6).forEach { year ->
                        val yearTotal = if (year == 1) year1Total else years2to6Annual
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (year == 1) MedRed else Navy800.copy(alpha = 0.08f)),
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
                                        text = "Year $year ${if (year == 1) "• Admission & Arrival" else if (year == 6) "• Final Internship" else "• Academic Year"}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Navy800
                                    )
                                    Text(
                                        text = if (year == 1) "Tuition + Hostel + Mess + Living + 1st Yr Admission" else "Tuition + Hostel + Mess + Living",
                                        fontSize = 9.5.sp,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Text(
                                text = formatMoney(yearTotal),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (year == 1) MedRed else Navy900
                            )
                        }

                        if (year < 6) {
                            HorizontalDivider(color = Color(0xFFF1F5F9), modifier = Modifier.padding(vertical = 2.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
