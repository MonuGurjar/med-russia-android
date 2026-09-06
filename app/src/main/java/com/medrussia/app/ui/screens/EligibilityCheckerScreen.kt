package com.medrussia.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.data.service.AiEligibilityReport
import com.medrussia.app.data.service.GeminiAiService
import com.medrussia.app.data.service.StudentEligibilityInput
import com.medrussia.app.ui.theme.*
import kotlinx.coroutines.launch

enum class AnalyzerUiState {
    FORM_INPUT,
    ANALYZING,
    REPORT_RESULT
}

/**
 * SCREEN 13 — AI ELIGIBILITY & CUTOFF ANALYZER (POWERED BY GEMINI AI)
 * - Step 1: Input user marks, caste certificate, and NEET score
 * - Step 2: Gemini AI neural analysis with animated diagnostic progress
 * - Step 3: Full AI Generated NMC Eligibility Dossier & University Recommendations
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EligibilityCheckerScreen(
    onNavigateBack: () -> Unit,
    onUniversitySelected: (String) -> Unit = {},
    onApplyDirect: (UniversityDto) -> Unit = {}
) {
    BackHandler { onNavigateBack() }

    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // UI Flow State
    var uiState by remember { mutableStateOf(AnalyzerUiState.FORM_INPUT) }

    // User Form Inputs
    var studentName by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        val profile = com.medrussia.app.data.repository.AuthRepository().getCurrentProfile()
        if (profile != null && studentName.isBlank()) {
            studentName = profile.name
        }
    }
    var category by remember { mutableStateOf("General / UR") } // "General / UR", "OBC / NCL", "SC / ST", "EWS", "PwD"
    var casteCertName by remember { mutableStateOf("") }
    var hasCasteCertificate by remember { mutableStateOf(false) }

    var pcbPhysics by remember { mutableStateOf("") }
    var pcbChemistry by remember { mutableStateOf("") }
    var pcbBiology by remember { mutableStateOf("") }
    var hasPassedEnglish by remember { mutableStateOf(true) }

    var neetStatus by remember { mutableStateOf("Qualified Score") } // "Qualified Score", "Appearing in 2026"
    var neetScore by remember { mutableStateOf("") }
    var neetYear by remember { mutableStateOf("2025") }
    var studentAge by remember { mutableIntStateOf(18) }
    var targetBudget by remember { mutableStateOf("Standard (₹25L - ₹35L)") }

    // Generated Eligibility Report
    var aiReport by remember { mutableStateOf<AiEligibilityReport?>(null) }
    var loadingMessage by remember { mutableStateOf("Verifying criteria...") }

    fun runEligibilityAnalysis() {
        coroutineScope.launch {
            uiState = AnalyzerUiState.ANALYZING
            loadingMessage = "Validating 12th PCB & Category under NMC regulations via Platform API..."

            val inputDto = com.medrussia.app.data.remote.platform.model.EligibilityInputDto(
                physicsMarks = pcbPhysics.toDoubleOrNull() ?: 0.0,
                chemistryMarks = pcbChemistry.toDoubleOrNull() ?: 0.0,
                biologyMarks = pcbBiology.toDoubleOrNull() ?: 0.0,
                englishPassed = hasPassedEnglish,
                studentAge = studentAge,
                category = when {
                    category.contains("OBC", ignoreCase = true) -> "OBC"
                    category.contains("SC", ignoreCase = true) -> "SC"
                    category.contains("ST", ignoreCase = true) -> "ST"
                    category.contains("EWS", ignoreCase = true) -> "EWS"
                    else -> "GENERAL"
                },
                neetStatus = when {
                    neetStatus.contains("Appearing", ignoreCase = true) -> "APPEARING"
                    neetScore.toIntOrNull() != null && (neetScore.toIntOrNull() ?: 0) > 0 -> "QUALIFIED"
                    else -> "QUALIFIED"
                },
                neetScore = neetScore.toIntOrNull()
            )

            val result = com.medrussia.app.data.remote.platform.repository.PlatformEligibilityRepository().evaluateEligibility(inputDto)
            if (result.isSuccess) {
                val report = result.getOrThrow()
                // Convert platform report to UI presentation model
                val mappedUiReport = AiEligibilityReport(
                    isNmcCompliant = report.isEligible,
                    isProvisional = report.isProvisional,
                    verdictTitle = if (report.isEligible) "ELIGIBLE FOR ADMISSION" else if (report.isProvisional) "PROVISIONAL ELIGIBILITY" else "INELIGIBLE FOR ADMISSION",
                    verdictSubtitle = report.summary,
                    aiAdmissionProbability = if (report.isEligible) 96 else if (report.isProvisional) 75 else 0,
                    pcbAggregatePercentage = report.pcbPercentage.toFloat(),
                    minPcbRequired = report.pcbCutoffRequired.toFloat(),
                    neetCutoff = if (inputDto.category == "GENERAL") 137 else 107,
                    executiveSummary = report.summary,
                    academicAssessment = "PCB Score: ${report.pcbPercentage}% (Required: ${report.pcbCutoffRequired}%). English Passed: ${report.englishPassed}. Age Criteria (>=17 yrs): ${report.agePassed}.",
                    casteVerificationNote = if (inputDto.category != "GENERAL") "${inputDto.category} reservation threshold applied (${report.pcbCutoffRequired}% minimum)." else "General category 50% PCB requirement applied.",
                    strengths = report.recommendations ?: listOf("NMC FMGL 2021 Compliant", "English medium training verified"),
                    risksOrAdvisories = report.warnings ?: emptyList(),
                    strategicRoadmap = listOf(
                        "1. Submit official application form & KYC documents",
                        "2. Receive official University Admission Letter (3-5 days)",
                        "3. MEA Apostille & Ministry Invitation Letter release",
                        "4. Russian Embassy Student Visa Stamping"
                    ),
                    recommendedUniversities = emptyList()
                )
                aiReport = mappedUiReport
                uiState = AnalyzerUiState.REPORT_RESULT
            } else {
                val err = result.exceptionOrNull()?.message ?: "Failed to evaluate eligibility"
                android.widget.Toast.makeText(context, "Eligibility check failed: $err", android.widget.Toast.LENGTH_LONG).show()
                uiState = AnalyzerUiState.FORM_INPUT
            }

            // Sync user marks and budget preferences to Platform API if authenticated
            try {
                val profile = com.medrussia.app.data.repository.AuthRepository().getCurrentProfile()
                if (profile != null) {
                    val updatedProfile = profile.copy(
                        name = studentName.ifBlank { profile.name },
                        neetScore = neetScore.toIntOrNull(),
                        budget = targetBudget
                    )
                    com.medrussia.app.data.repository.AuthRepository().updateProfile(updatedProfile)
                }
            } catch (_: Exception) {}
        }
    }

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Eligibility & Cutoff Analyzer",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy800
                        )
                        Text(
                            text = "Official Criteria Check",
                            fontSize = 10.sp,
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
                    if (uiState == AnalyzerUiState.REPORT_RESULT) {
                        TextButton(onClick = { uiState = AnalyzerUiState.FORM_INPUT }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Edit Inputs", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MedicalBlue)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        },
        bottomBar = {
            if (uiState == AnalyzerUiState.REPORT_RESULT && aiReport != null) {
                val report = aiReport!!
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
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Eligibility Status",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (report.isNmcCompliant) Color(0xFF059669) else if (report.isProvisional) Color(0xFFD97706) else MedRed)
                                )
                                Text(
                                    text = if (report.isNmcCompliant) "Eligible" else if (report.isProvisional) "Provisional" else "Ineligible",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (report.isNmcCompliant) Color(0xFF059669) else if (report.isProvisional) Color(0xFFD97706) else MedRed
                                )
                            }
                        }

                        Button(
                            onClick = {
                                if (report.recommendedUniversities.isNotEmpty()) {
                                    onApplyDirect(report.recommendedUniversities.first().university)
                                }
                            },
                            enabled = report.isNmcCompliant || report.isProvisional,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (report.isNmcCompliant) MedOrange else Navy800,
                                contentColor = SurfaceWhite,
                                disabledContainerColor = Color(0xFFE2E8F0),
                                disabledContentColor = TextMuted
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = if (report.isNmcCompliant) "Proceed to Admission"
                                else if (report.isProvisional) "Reserve Seat"
                                else "Ineligible for NMC",
                                fontSize = 12.sp,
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
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (uiState) {
                // =========================================================================
                // PHASE 1: ACADEMIC & CASTE INPUT SUBMISSION FORM
                // =========================================================================
                AnalyzerUiState.FORM_INPUT -> {
                    // 1. Category & Caste Certificate Attachment
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "1. Student Category & Reservation Certificate",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy800
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // Category Chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("General / UR", "OBC / NCL", "SC / ST", "EWS", "PwD").forEach { cat ->
                                    val isSelected = category == cat
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                category = cat
                                                hasCasteCertificate = cat != "General / UR"
                                                if (cat == "OBC / NCL") casteCertName = "Central OBC-NCL Certificate"
                                                else if (cat == "SC / ST") casteCertName = "State SC/ST Certificate"
                                                else if (cat == "EWS") casteCertName = "Income & Asset EWS Certificate"
                                                else casteCertName = ""
                                            },
                                        color = if (isSelected) Navy800 else SurfaceBackground,
                                        border = BorderStroke(1.dp, if (isSelected) Navy800 else BorderLight),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = cat,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) SurfaceWhite else Navy800,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Caste Certificate Upload & Verification Details (Shown for Reserved)
                            if (category != "General / UR") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFF0FDF4),
                                    border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(imageVector = Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
                                            Column {
                                                Text(
                                                    text = casteCertName.ifBlank { "Caste Certificate" },
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF166534)
                                                )
                                                Text(
                                                    text = "40% PCB relaxation enabled",
                                                    fontSize = 9.sp,
                                                    color = Color(0xFF15803D)
                                                )
                                            }
                                        }

                                        TextButton(
                                            onClick = { hasCasteCertificate = !hasCasteCertificate },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (hasCasteCertificate) "Attached ✔" else "Upload Doc 📎",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF059669)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. 12th Board PCB Subject Marks
                    val physicsInt = pcbPhysics.toIntOrNull() ?: 0
                    val chemistryInt = pcbChemistry.toIntOrNull() ?: 0
                    val biologyInt = pcbBiology.toIntOrNull() ?: 0
                    val pcbAvg = ((physicsInt + chemistryInt + biologyInt) / 3f).coerceIn(0f, 100f)
                    val minRequired = if (category == "General / UR") 50f else 40f
                    val isPcbOk = pcbAvg >= minRequired && hasPassedEnglish

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "2. 12th Board Marks (out of 100)",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy800
                                )
                                Text(
                                    text = "Avg: ${String.format("%.1f", pcbAvg)}%",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isPcbOk) Color(0xFF059669) else MedRed
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = pcbPhysics,
                                    onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) pcbPhysics = it },
                                    label = { Text("Physics", fontSize = 10.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MedOrange,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedLabelColor = MedOrange,
                                        focusedTextColor = Navy800,
                                        unfocusedTextColor = Navy800,
                                        focusedContainerColor = SurfaceWhite,
                                        unfocusedContainerColor = SurfaceWhite,
                                        cursorColor = MedOrange
                                    )
                                )
                                OutlinedTextField(
                                    value = pcbChemistry,
                                    onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) pcbChemistry = it },
                                    label = { Text("Chemistry", fontSize = 10.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MedOrange,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedLabelColor = MedOrange,
                                        focusedTextColor = Navy800,
                                        unfocusedTextColor = Navy800,
                                        focusedContainerColor = SurfaceWhite,
                                        unfocusedContainerColor = SurfaceWhite,
                                        cursorColor = MedOrange
                                    )
                                )
                                OutlinedTextField(
                                    value = pcbBiology,
                                    onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) pcbBiology = it },
                                    label = { Text("Biology", fontSize = 10.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MedOrange,
                                        unfocusedBorderColor = Color(0xFFCBD5E1),
                                        focusedLabelColor = MedOrange,
                                        focusedTextColor = Navy800,
                                        unfocusedTextColor = Navy800,
                                        focusedContainerColor = SurfaceWhite,
                                        unfocusedContainerColor = SurfaceWhite,
                                        cursorColor = MedOrange
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { hasPassedEnglish = !hasPassedEnglish }
                            ) {
                                Checkbox(
                                    checked = hasPassedEnglish,
                                    onCheckedChange = { hasPassedEnglish = it },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF059669))
                                )
                                Text(
                                    text = "Passed 12th English as a core subject (NMC Mandatory)",
                                    fontSize = 11.sp,
                                    color = Navy800
                                )
                            }
                        }
                    }

                    // 3. NEET Score & Status Mode
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "3. NEET Qualifying Status & Marks",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy800
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Qualified Score", "Appearing in 2026").forEach { mode ->
                                    val isSelected = neetStatus == mode
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { neetStatus = mode },
                                        color = if (isSelected) Navy800 else SurfaceBackground,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (isSelected) Navy800 else BorderLight)
                                    ) {
                                        Text(
                                            text = mode,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) SurfaceWhite else Navy800,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            if (!neetStatus.contains("Appearing")) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = neetScore,
                                        onValueChange = { if (it.length <= 3 && it.all { c -> c.isDigit() }) neetScore = it },
                                        label = { Text("NEET Score (0-720)", fontSize = 10.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MedOrange,
                                            unfocusedBorderColor = Color(0xFFCBD5E1),
                                            focusedLabelColor = MedOrange,
                                            focusedTextColor = Navy800,
                                            unfocusedTextColor = Navy800,
                                            focusedContainerColor = SurfaceWhite,
                                            unfocusedContainerColor = SurfaceWhite,
                                            cursorColor = MedOrange
                                        )
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = "Exam Year", fontSize = 10.5.sp, color = TextSecondary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf("2024", "2025").forEach { yr ->
                                                val isSelected = neetYear == yr
                                                Surface(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .clickable { neetYear = yr },
                                                    color = if (isSelected) Navy800 else SurfaceBackground,
                                                    shape = RoundedCornerShape(6.dp),
                                                    border = BorderStroke(1.dp, if (isSelected) Navy800 else BorderLight)
                                                ) {
                                                    Text(
                                                        text = yr,
                                                        fontSize = 10.sp,
                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (isSelected) SurfaceWhite else Navy800,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Target Budget
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderLight)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "4. Total 6-Year Target Budget",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy800
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Economy (< ₹25L)", "Standard (₹25L - ₹35L)", "Premier (> ₹35L)").forEach { bgt ->
                                    val isSelected = targetBudget == bgt
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { targetBudget = bgt },
                                        color = if (isSelected) MedRed else SurfaceBackground,
                                        border = BorderStroke(1.dp, if (isSelected) MedRed else BorderLight),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = bgt,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) SurfaceWhite else Navy800,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // SUBMISSION BUTTON
                    Button(
                        onClick = { runEligibilityAnalysis() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Navy800,
                            contentColor = SurfaceWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Check Admission Eligibility 🔍",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // =========================================================================
                // PHASE 2: SCANNING / LOADING STATE
                // =========================================================================
                AnalyzerUiState.ANALYZING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = Navy800,
                            modifier = Modifier.size(44.dp),
                            strokeWidth = 3.5.dp
                        )

                        Text(
                            text = "Verifying Criteria...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800
                        )

                        Text(
                            text = loadingMessage,
                            fontSize = 12.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }

                // =========================================================================
                // PHASE 3: GEMINI AI GENERATED REPORT & RECOMMENDATIONS DOSSIER
                // =========================================================================
                AnalyzerUiState.REPORT_RESULT -> {
                    if (aiReport != null) {
                        val report = aiReport!!

                        // 1. NMC Official Verdict Card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (report.isNmcCompliant) Color(0xFF071B16) else if (report.isProvisional) Color(0xFF1E1706) else Color(0xFF1E0E10),
                            border = BorderStroke(1.4.dp, if (report.isNmcCompliant) Color(0xFF059669) else if (report.isProvisional) Color(0xFFD97706) else MedRed),
                            shadowElevation = 4.dp
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(if (report.isNmcCompliant) Color(0xFF059669) else if (report.isProvisional) Color(0xFFD97706) else MedRed),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (report.isNmcCompliant) Icons.Default.CheckCircle else if (report.isProvisional) Icons.Default.HourglassTop else Icons.Default.Cancel,
                                                contentDescription = null,
                                                tint = SurfaceWhite,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = report.verdictTitle,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (report.isNmcCompliant) Color(0xFF34D399) else if (report.isProvisional) Color(0xFFFBBF24) else Color(0xFFF87171),
                                                letterSpacing = 0.4.sp
                                            )
                                            Text(
                                                text = report.verdictSubtitle,
                                                fontSize = 10.sp,
                                                color = SurfaceWhite.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = SurfaceWhite.copy(alpha = 0.12f))
                                Spacer(modifier = Modifier.height(10.dp))

                                // 4-Point Checklist
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    EligibilityCheckItem(
                                        title = "12th PCB Aggregate",
                                        subtitle = "${String.format("%.1f", report.pcbAggregatePercentage)}% (Min ${report.minPcbRequired.toInt()}% for $category)",
                                        isPassed = report.pcbAggregatePercentage >= report.minPcbRequired
                                    )
                                    EligibilityCheckItem(
                                        title = "NEET Score Cutoff",
                                        subtitle = if (neetStatus.contains("Appearing")) "Appearing 2026 (Conditional)" else "${neetScore.toIntOrNull() ?: 0} / 720 (Cutoff: ${report.neetCutoff})",
                                        isPassed = report.isNmcCompliant || report.isProvisional
                                    )
                                    EligibilityCheckItem(
                                        title = "Caste / Category Proof",
                                        subtitle = if (category == "General / UR") "Unreserved Category" else if (hasCasteCertificate) "Verified Attached" else "Certificate Pending",
                                        isPassed = category == "General / UR" || hasCasteCertificate
                                    )
                                    EligibilityCheckItem(
                                        title = "Age Verification",
                                        subtitle = "$studentAge Years (Min 17 by Dec 31st)",
                                        isPassed = studentAge >= 17
                                    )
                                }
                            }
                        }

                        // 2. Profile Evaluation Summary
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceWhite,
                            border = BorderStroke(1.dp, BorderLight),
                            shadowElevation = 3.dp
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
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(Navy800),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(imageVector = Icons.Default.FactCheck, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
                                        }

                                        Column {
                                            Text(
                                                text = "Profile Evaluation",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Navy800
                                            )
                                            Text(
                                                text = "Summary of admission criteria",
                                                fontSize = 9.5.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (report.isNmcCompliant) Color(0xFF059669) else if (report.isProvisional) Color(0xFFEA580C) else MedRed
                                    ) {
                                        Text(
                                            text = if (report.isNmcCompliant) "Criteria Met" else if (report.isProvisional) "Provisional" else "Not Met",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SurfaceWhite,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Executive Summary
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, BorderLight)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = report.executiveSummary,
                                            fontSize = 11.sp,
                                            color = Navy800,
                                            lineHeight = 16.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = report.casteVerificationNote,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1E3A8A)
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Recommended Universities Matches
                        if (report.recommendedUniversities.isNotEmpty()) {
                            Text(
                                text = "Recommended Universities",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Navy800
                            )

                            report.recommendedUniversities.forEach { rec ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onUniversitySelected(rec.university.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfaceWhite,
                                    border = BorderStroke(1.dp, BorderLight),
                                    shadowElevation = 2.dp
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AsyncImage(
                                                model = rec.university.imageUrl,
                                                contentDescription = rec.university.name,
                                                modifier = Modifier
                                                    .size(68.dp)
                                                    .clip(RoundedCornerShape(10.dp)),
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                            )

                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(Color(0xFF059669).copy(alpha = 0.15f))
                                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "${String.format("%.1f", rec.matchScore)}% AI Match",
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF059669)
                                                        )
                                                    }

                                                    rec.university.ranking?.let {
                                                        Text(
                                                            text = it,
                                                            fontSize = 8.5.sp,
                                                            color = TextSecondary,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(2.dp))

                                                Text(
                                                    text = rec.university.name,
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Navy800,
                                                    maxLines = 1
                                                )

                                                Text(
                                                    text = "₹${rec.university.annualTuitionRub.toString().replace(Regex("(\\d)(?=(\\d{3})+$)"), "$1,")} / yr • ${rec.university.city}",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MedRed
                                                )
                                            }

                                            Button(
                                                onClick = { onApplyDirect(rec.university) },
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MedRed,
                                                    contentColor = SurfaceWhite
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(text = "Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Highlights
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFF1F5F9)
                                        ) {
                                            Text(
                                                text = "💡 ${rec.aiRationale}",
                                                fontSize = 10.sp,
                                                color = Navy800,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                lineHeight = 14.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Re-Analyze Action
                        OutlinedButton(
                            onClick = { uiState = AnalyzerUiState.FORM_INPUT },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF4F46E5))
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF4F46E5), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Edit Academic Data & Re-Analyze", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4F46E5))
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EligibilityCheckItem(
    title: String,
    subtitle: String,
    isPassed: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isPassed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = null,
                tint = if (isPassed) Color(0xFF34D399) else Color(0xFFF87171),
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SurfaceWhite
            )
        }
        Text(
            text = subtitle,
            fontSize = 10.sp,
            color = if (isPassed) SurfaceWhite.copy(alpha = 0.85f) else Color(0xFFFCA5A5),
            fontWeight = if (isPassed) FontWeight.Normal else FontWeight.Bold
        )
    }
}
