package com.medrussia.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AdmissionApplicationData(
    val studentName: String = "",
    val dobDay: String = "15",
    val dobMonth: String = "Aug",
    val dobYear: String = "2007",
    val gender: String = "Male",
    val phone: String = "",
    val whatsapp: String = "",
    val email: String = "",
    val guardianName: String = "",
    val guardianPhone: String = "",
    val cityState: String = "",
    val board12th: String = "CBSE",
    val pcbPercentage: String = "",
    val neetStatus: String = "Qualified (NEET 2025)",
    val neetScore: String = "",
    val category: String = "General / UR",
    val selectedUniversityId: String = "bashkir",
    val intakeBatch: String = "September 2026 Batch",
    val hostelSharing: String = "2-Sharing (Standard)",
    val indianMessOptIn: Boolean = true,
    val termsAccepted: Boolean = false
) {
    val formattedDob: String get() = "$dobDay $dobMonth $dobYear"
    val isoDob: String get() {
        val monthMap = mapOf(
            "Jan" to "01", "Feb" to "02", "Mar" to "03", "Apr" to "04",
            "May" to "05", "Jun" to "06", "Jul" to "07", "Aug" to "08",
            "Sep" to "09", "Oct" to "10", "Nov" to "11", "Dec" to "12"
        )
        val monthNum = monthMap[dobMonth] ?: (dobMonth.toIntOrNull()?.toString()?.padStart(2, '0') ?: "01")
        val dayNum = dobDay.padStart(2, '0')
        return "$dobYear-$monthNum-$dayNum"
    }
}

val DAYS_LIST = (1..31).map { it.toString().padStart(2, '0') }
val MONTHS_LIST = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
val YEARS_LIST = (1998..2010).reversed().map { it.toString() }
val GENDER_OPTIONS = listOf("Male", "Female", "Other")
val BOARD_OPTIONS = listOf("CBSE", "ICSE / ISC", "State Board", "NIOS (Open School)", "Other")
val CATEGORY_OPTIONS = listOf("General / UR", "OBC-NCL", "SC", "ST", "EWS")
val NEET_STATUS_OPTIONS = listOf(
    "Qualified (NEET 2025)",
    "Qualified (NEET 2024)",
    "NEET 2026 (Appearing / Registered)"
)
val BATCH_OPTIONS = listOf("September 2026 Batch", "October 2026 Batch")
val HOSTEL_OPTIONS = listOf("2-Sharing (Standard)", "3-Sharing (Standard)", "Single Studio")

/**
 * OFFICIAL MBBS ADMISSION APPLICATION FORM
 * - Dropdowns for DOB (Day, Month, Year), Gender, Board, Category, NEET Status & University
 * - Unified Academic & NEET Qualification box (only PCB % and NEET score needed)
 * - All 40 Russian Medical Universities searchable in selection
 * - Explicit borders on all fields with no styling glitches
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionFormScreen(
    initialUniversityId: String = "bashkir",
    existingApplicationData: AdmissionApplicationData? = null,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: (AdmissionApplicationData) -> Unit
) {
    BackHandler { onNavigateBack() }

    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var currentStep by remember { mutableIntStateOf(1) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var formData by remember {
        mutableStateOf(
            existingApplicationData ?: run {
                val cached = com.medrussia.app.data.repository.ApplicationRepository().getLocalApplication(context)
                if (cached != null) {
                    val dobParts = cached.dob.split(" ")
                    AdmissionApplicationData(
                        studentName = cached.studentName,
                        dobDay = dobParts.getOrNull(0) ?: "15",
                        dobMonth = dobParts.getOrNull(1) ?: "Aug",
                        dobYear = dobParts.getOrNull(2) ?: "2007",
                        gender = cached.gender.ifBlank { "Male" },
                        phone = cached.phone,
                        whatsapp = cached.whatsapp.ifBlank { cached.phone },
                        email = cached.email,
                        guardianName = cached.guardianName,
                        guardianPhone = cached.guardianPhone,
                        cityState = cached.cityState,
                        board12th = cached.board12th.ifBlank { "CBSE" },
                        pcbPercentage = cached.pcbPercentage,
                        neetStatus = cached.neetStatus.ifBlank { "Qualified (NEET 2025)" },
                        neetScore = cached.neetScore,
                        category = cached.category.ifBlank { "General / UR" },
                        selectedUniversityId = cached.selectedUniversityId.ifBlank { initialUniversityId },
                        intakeBatch = cached.intakeBatch.ifBlank { "September 2026 Batch" },
                        hostelSharing = cached.hostelSharing.ifBlank { "2-Sharing (Standard)" },
                        indianMessOptIn = cached.indianMess,
                        termsAccepted = true
                    )
                } else {
                    AdmissionApplicationData(
                        selectedUniversityId = initialUniversityId
                    )
                }
            }
        )
    }

    LaunchedEffect(Unit) {
        val profile = com.medrussia.app.data.repository.AuthRepository().getCurrentProfile()
        if (profile != null) {
            formData = formData.copy(
                studentName = formData.studentName.ifBlank { profile.name },
                email = formData.email.ifBlank { profile.email },
                phone = formData.phone.ifBlank { profile.phone ?: "" },
                whatsapp = formData.whatsapp.ifBlank { profile.phone ?: "" }
            )
        }
    }

    var universitySearchQuery by remember { mutableStateOf("") }
    var showAllUniversitiesDialog by remember { mutableStateOf(false) }
    var availableUniversities by remember { mutableStateOf<List<UniversityDto>>(emptyList()) }

    LaunchedEffect(Unit) {
        val res = com.medrussia.app.data.repository.UniversityRepository().getUniversities()
        if (res.isSuccess) {
            val list = res.getOrThrow()
            availableUniversities = list
            val matched = list.find {
                it.id.equals(formData.selectedUniversityId, ignoreCase = true) ||
                it.code?.equals(formData.selectedUniversityId, ignoreCase = true) == true ||
                it.name.contains(formData.selectedUniversityId, ignoreCase = true)
            } ?: list.firstOrNull()
            if (matched != null && formData.selectedUniversityId != matched.id) {
                formData = formData.copy(selectedUniversityId = matched.id)
            }
        }
    }

    val selectedUni = remember(availableUniversities, formData.selectedUniversityId) {
        availableUniversities.find {
            it.id.equals(formData.selectedUniversityId, ignoreCase = true) ||
            it.code?.equals(formData.selectedUniversityId, ignoreCase = true) == true
        } ?: availableUniversities.firstOrNull()
          ?: UniversityDto(id = formData.selectedUniversityId, name = "Medical University", city = "Russia")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Official Admission Form",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy800
                        )
                        Text(
                            text = "Step $currentStep of 4 • 2026 Russian MBBS Batch",
                            fontSize = 9.5.sp,
                            color = TextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentStep > 1) currentStep-- else onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Navy800
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        },
        bottomBar = {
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
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderLight),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Text("Previous", fontSize = 12.sp, color = Navy800, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Button(
                        onClick = {
                            if (currentStep < 4) {
                                currentStep++
                            } else {
                                coroutineScope.launch {
                                    isSubmitting = true
                                    errorMessage = null
                                    try {
                                        val profile = com.medrussia.app.data.repository.AuthRepository().getCurrentProfile()
                                        val currentUserId = profile?.id ?: "student_${System.currentTimeMillis()}"

                                        // Resolve actual UUID from catalog
                                        val resolvedUniId = if (availableUniversities.isNotEmpty()) {
                                            val matched = availableUniversities.find {
                                                it.id.equals(formData.selectedUniversityId, ignoreCase = true) ||
                                                it.code?.equals(formData.selectedUniversityId, ignoreCase = true) == true
                                            } ?: availableUniversities.first()
                                            matched.id
                                        } else {
                                            formData.selectedUniversityId
                                        }

                                        val appDto = com.medrussia.app.data.model.ApplicationDto(
                                            id = "app_${System.currentTimeMillis()}",
                                            studentId = currentUserId,
                                            studentName = formData.studentName.ifBlank { "Applicant" },
                                            dob = formData.isoDob,
                                            gender = formData.gender,
                                            phone = formData.phone,
                                            whatsapp = formData.whatsapp,
                                            email = formData.email,
                                            guardianName = formData.guardianName,
                                            guardianPhone = formData.guardianPhone,
                                            cityState = formData.cityState,
                                            board12th = formData.board12th,
                                            pcbPercentage = formData.pcbPercentage,
                                            neetStatus = formData.neetStatus,
                                            neetScore = formData.neetScore,
                                            category = formData.category,
                                            selectedUniversityId = resolvedUniId,
                                            intakeBatch = formData.intakeBatch,
                                            hostelSharing = formData.hostelSharing,
                                            indianMess = formData.indianMessOptIn,
                                            status = "submitted",
                                            currentStep = 1,
                                            stepTitle = "Application Dossier Submitted & Under Review"
                                        )
                                        val submitResult = com.medrussia.app.data.repository.ApplicationRepository().submitApplication(appDto, context)
                                        if (submitResult.isSuccess) {
                                            onSubmitSuccess(formData.copy(selectedUniversityId = resolvedUniId))
                                        } else {
                                            val ex = submitResult.exceptionOrNull()
                                            errorMessage = ex?.message ?: "Failed to submit admission application to platform."
                                        }
                                    } catch (e: Exception) {
                                        errorMessage = e.message ?: "An unexpected error occurred during submission."
                                    } finally {
                                        isSubmitting = false
                                    }
                                }
                            }
                        },
                        enabled = !isSubmitting && (currentStep < 4 || formData.termsAccepted),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MedRed,
                            contentColor = SurfaceWhite
                        ),
                        modifier = Modifier.height(42.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(color = SurfaceWhite, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Submitting to Ministry...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text(
                                text = if (currentStep < 4) "Continue to Step ${currentStep + 1} →" else "Submit Official Application",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(paddingValues)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Step Progress Indicator
            item {
                StepIndicatorHeader(currentStep = currentStep)
            }

            if (errorMessage != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp)),
                        color = Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, Color(0xFFF87171))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Error",
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = errorMessage ?: "",
                                fontSize = 12.sp,
                                color = Color(0xFF991B1B),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            when (currentStep) {
                1 -> {
                    // STEP 1: PERSONAL & GUARDIAN DETAILS
                    item {
                        FormSectionCard(title = "1. Student Personal Details", icon = Icons.Default.Person) {
                            CustomOutlinedInput(
                                value = formData.studentName,
                                onValueChange = { formData = formData.copy(studentName = it) },
                                label = "Full Name (as in Passport / 10th Certificate)*",
                                placeholder = "e.g. Aarav Sharma"
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Date of Birth (Day, Month, Year Dropdowns)
                            Text(
                                text = "Date of Birth (DOB)*",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy800
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    DropdownSelectorField(
                                        label = "Day",
                                        selectedValue = formData.dobDay,
                                        options = DAYS_LIST,
                                        onOptionSelected = { formData = formData.copy(dobDay = it) }
                                    )
                                }

                                Box(modifier = Modifier.weight(1.2f)) {
                                    DropdownSelectorField(
                                        label = "Month",
                                        selectedValue = formData.dobMonth,
                                        options = MONTHS_LIST,
                                        onOptionSelected = { formData = formData.copy(dobMonth = it) }
                                    )
                                }

                                Box(modifier = Modifier.weight(1.3f)) {
                                    DropdownSelectorField(
                                        label = "Year",
                                        selectedValue = formData.dobYear,
                                        options = YEARS_LIST,
                                        onOptionSelected = { formData = formData.copy(dobYear = it) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Gender Dropdown
                            DropdownSelectorField(
                                label = "Gender*",
                                selectedValue = formData.gender,
                                options = GENDER_OPTIONS,
                                onOptionSelected = { formData = formData.copy(gender = it) }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.weight(1f)) {
                                    CustomOutlinedInput(
                                        value = formData.phone,
                                        onValueChange = { formData = formData.copy(phone = it) },
                                        label = "Mobile Number*",
                                        placeholder = "+91 98765 43210",
                                        keyboardType = KeyboardType.Phone
                                    )
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    CustomOutlinedInput(
                                        value = formData.whatsapp,
                                        onValueChange = { formData = formData.copy(whatsapp = it) },
                                        label = "WhatsApp Number*",
                                        placeholder = "+91 98765 43210",
                                        keyboardType = KeyboardType.Phone
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            CustomOutlinedInput(
                                value = formData.email,
                                onValueChange = { formData = formData.copy(email = it) },
                                label = "Email Address (for Official Admission Letter)*",
                                placeholder = "aarav.sharma@gmail.com",
                                keyboardType = KeyboardType.Email
                            )
                        }
                    }

                    item {
                        FormSectionCard(title = "Guardian & Residence Details", icon = Icons.Default.Home) {
                            CustomOutlinedInput(
                                value = formData.guardianName,
                                onValueChange = { formData = formData.copy(guardianName = it) },
                                label = "Father / Mother / Guardian Name*",
                                placeholder = "Rajesh Sharma"
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            CustomOutlinedInput(
                                value = formData.guardianPhone,
                                onValueChange = { formData = formData.copy(guardianPhone = it) },
                                label = "Guardian Contact Number*",
                                placeholder = "+91 98765 00000",
                                keyboardType = KeyboardType.Phone
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            CustomOutlinedInput(
                                value = formData.cityState,
                                onValueChange = { formData = formData.copy(cityState = it) },
                                label = "Permanent Address (City, State & PIN)*",
                                placeholder = "Jaipur, Rajasthan - 302001"
                            )
                        }
                    }
                }

                2 -> {
                    // STEP 2: UNIFIED ACADEMIC & NEET QUALIFICATION (SINGLE BOX)
                    item {
                        FormSectionCard(title = "2. Academic & NEET Qualification", icon = Icons.Default.School) {
                            Text(
                                text = "Provide your 12th PCB percentage and NEET score. Document scans are verified directly from your Document Vault.",
                                fontSize = 10.sp,
                                color = TextSecondary,
                                lineHeight = 13.5.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // 12th Board Dropdown
                            DropdownSelectorField(
                                label = "12th Education Board*",
                                selectedValue = formData.board12th,
                                options = BOARD_OPTIONS,
                                onOptionSelected = { formData = formData.copy(board12th = it) }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // 12th PCB Aggregate Percentage
                            CustomOutlinedInput(
                                value = formData.pcbPercentage,
                                onValueChange = { formData = formData.copy(pcbPercentage = it) },
                                label = "12th PCB Aggregate Percentage (%)*",
                                placeholder = "e.g. 68.5%",
                                keyboardType = KeyboardType.Number
                            )
                            Text(
                                text = "NMC Eligibility: >= 50% for General (UR), >= 40% for Reserved (OBC/SC/ST)",
                                fontSize = 9.sp,
                                color = Color(0xFF059669),
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 2.dp, start = 2.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = BorderLight)
                            Spacer(modifier = Modifier.height(12.dp))

                            // NEET Status Dropdown
                            DropdownSelectorField(
                                label = "NEET-UG Qualifying Status*",
                                selectedValue = formData.neetStatus,
                                options = NEET_STATUS_OPTIONS,
                                onOptionSelected = { formData = formData.copy(neetStatus = it) }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // NEET Score
                            CustomOutlinedInput(
                                value = formData.neetScore,
                                onValueChange = { formData = formData.copy(neetScore = it) },
                                label = "NEET Score (out of 720)*",
                                placeholder = "e.g. 285",
                                keyboardType = KeyboardType.Number
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Category Dropdown
                            DropdownSelectorField(
                                label = "Category (for NMC relaxation)*",
                                selectedValue = formData.category,
                                options = CATEGORY_OPTIONS,
                                onOptionSelected = { formData = formData.copy(category = it) }
                            )
                        }
                    }
                }

                3 -> {
                    // STEP 3: UNIVERSITY SELECTION (ALL 40 UNIVERSITIES) & HOSTEL CHOICES
                    item {
                        FormSectionCard(title = "3. Medical University Selection", icon = Icons.Default.AccountBalance) {
                            Text(
                                text = "Choose from all 40 NMC-recognized Russian Medical Universities:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy800
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Popular Quick Chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val popularList = if (availableUniversities.isNotEmpty()) availableUniversities.take(7) else emptyList()
                                popularList.forEach { uni ->
                                    val isSelected = formData.selectedUniversityId == uni.id
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { formData = formData.copy(selectedUniversityId = uni.id) },
                                        color = if (isSelected) Navy800 else SurfaceWhite,
                                        border = BorderStroke(1.5.dp, if (isSelected) Navy800 else BorderLight),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        val shortTitle = uni.name.replace(" State Medical University", " Med")
                                            .replace(" State University", "")
                                            .replace(" Federal University", "")
                                            .take(18)
                                        Text(
                                            text = shortTitle,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) SurfaceWhite else Navy800,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Choose from all 40 button / dropdown launcher
                            Button(
                                onClick = { showAllUniversitiesDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = SurfaceWhite)
                            ) {
                                Icon(imageVector = Icons.Default.List, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Browse Russian Universities (${availableUniversities.size}) 🏛️",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Selected University Info Box
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF0FDF4),
                                border = BorderStroke(1.dp, Color(0xFF86EFAC))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Selected Target University",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF166534)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(0xFFDCFCE7)
                                        ) {
                                            Text(
                                                text = selectedUni.ranking ?: "NMC Recognized",
                                                fontSize = 8.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF15803D),
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = selectedUni.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Navy800,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )

                                    Text(
                                        text = "Tuition: ₹${selectedUni.annualTuitionRub} / yr • ${selectedUni.city}",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF059669),
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        FormSectionCard(title = "Batch, Hostel & Mess Preferences", icon = Icons.Default.Hotel) {
                            DropdownSelectorField(
                                label = "Preferred Intake Batch*",
                                selectedValue = formData.intakeBatch,
                                options = BATCH_OPTIONS,
                                onOptionSelected = { formData = formData.copy(intakeBatch = it) }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            DropdownSelectorField(
                                label = "Hostel Room Type (Central Radiator Heated)*",
                                selectedValue = formData.hostelSharing,
                                options = HOSTEL_OPTIONS,
                                onOptionSelected = { formData = formData.copy(hostelSharing = it) }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { formData = formData.copy(indianMessOptIn = !formData.indianMessOptIn) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = formData.indianMessOptIn,
                                    onCheckedChange = { formData = formData.copy(indianMessOptIn = it) },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF059669))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(text = "Opt-in for On-Campus Indian Food Mess", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Navy800)
                                    Text(text = "North & South Indian meals cooked by Indian chefs", fontSize = 9.5.sp, color = TextSecondary)
                                }
                            }
                        }
                    }
                }

                4 -> {
                    // STEP 4: REVIEW & SUBMIT
                    item {
                        FormSectionCard(title = "4. Application Dossier Review", icon = Icons.Default.FactCheck) {
                            ReviewRow("Applicant Name", formData.studentName.ifBlank { "Not Specified" })
                            ReviewRow("Date of Birth & Gender", "${formData.formattedDob} (${formData.gender})")
                            ReviewRow("Contact Mobile", formData.phone.ifBlank { "Not Specified" })
                            ReviewRow("12th Board & PCB %", "${formData.board12th} • ${formData.pcbPercentage.ifBlank { "N/A" }}")
                            ReviewRow("NEET Status & Score", "${formData.neetStatus} • ${formData.neetScore.ifBlank { "N/A" }}")
                            ReviewRow("Category", formData.category)
                            ReviewRow("Target University", selectedUni.name)
                            ReviewRow("City & Tuition", "${selectedUni.city} • ₹${selectedUni.annualTuitionRub} / yr")
                            ReviewRow("Intake Batch", formData.intakeBatch)
                            ReviewRow("Hostel & Indian Mess", "${formData.hostelSharing} • ${if (formData.indianMessOptIn) "Indian Mess Included" else "Self Cooking"}")
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Checkbox(
                                        checked = formData.termsAccepted,
                                        onCheckedChange = { formData = formData.copy(termsAccepted = it) },
                                        colors = CheckboxDefaults.colors(checkedColor = MedRed)
                                    )
                                    Column {
                                        Text(
                                            text = "NMC Gazette 54-Month & Admission Declaration*",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Navy800
                                        )
                                        Text(
                                            text = "I hereby confirm that all personal and academic details provided are genuine. I understand that the course duration is 54 Months MD + 12 Months clinical internship conducted in 100% English medium as mandated by the National Medical Commission (NMC).",
                                            fontSize = 9.5.sp,
                                            color = TextSecondary,
                                            lineHeight = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // ALL UNIVERSITIES DIALOG
    if (showAllUniversitiesDialog) {
        val filteredList = availableUniversities.filter {
            it.name.contains(universitySearchQuery, ignoreCase = true) ||
                    it.city.contains(universitySearchQuery, ignoreCase = true)
        }

        AlertDialog(
            onDismissRequest = { showAllUniversitiesDialog = false },
            title = {
                Column {
                    Text(
                        text = "Select Medical University (${availableUniversities.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = universitySearchQuery,
                        onValueChange = { universitySearchQuery = it },
                        placeholder = { Text("Search by name or city...", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedOrange,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedTextColor = Navy800,
                            unfocusedTextColor = Navy800,
                            cursorColor = MedOrange
                        )
                    )
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredList.size) { index ->
                        val uni = filteredList[index]
                        val isSelected = formData.selectedUniversityId == uni.id

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    formData = formData.copy(selectedUniversityId = uni.id)
                                    showAllUniversitiesDialog = false
                                },
                            color = if (isSelected) Color(0xFFEFF6FF) else SurfaceWhite,
                            border = BorderStroke(1.dp, if (isSelected) MedicalBlue else BorderLight),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uni.name,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Navy800
                                    )
                                    Text(
                                        text = "${uni.city} • ₹${uni.annualTuitionRub} / yr",
                                        fontSize = 9.sp,
                                        color = Color(0xFF059669),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MedicalBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAllUniversitiesDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = SurfaceWhite)
                ) {
                    Text("Close", color = SurfaceWhite)
                }
            }
        )
    }
}

/**
 * Dropdown Selector Field with clear border and downward chevron
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownSelectorField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 11.sp) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedOrange,
                unfocusedBorderColor = Color(0xFFCBD5E1),
                focusedLabelColor = MedOrange,
                unfocusedLabelColor = TextSecondary,
                focusedContainerColor = SurfaceWhite,
                unfocusedContainerColor = SurfaceWhite,
                focusedTextColor = Navy800,
                unfocusedTextColor = Navy800,
                cursorColor = MedOrange,
                selectionColors = androidx.compose.foundation.text.selection.TextSelectionColors(
                    handleColor = MedOrange,
                    backgroundColor = MedOrange.copy(alpha = 0.35f)
                )
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(SurfaceWhite)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            fontSize = 11.5.sp,
                            fontWeight = if (option == selectedValue) FontWeight.Bold else FontWeight.Normal,
                            color = if (option == selectedValue) MedicalBlue else Navy800
                        )
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/**
 * Custom Outlined Input with explicit solid border
 */
@Composable
private fun CustomOutlinedInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        placeholder = { Text(placeholder, fontSize = 11.sp, color = TextMuted) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MedOrange,
            unfocusedBorderColor = Color(0xFFCBD5E1),
            focusedLabelColor = MedOrange,
            unfocusedLabelColor = TextSecondary,
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite,
            focusedTextColor = Navy800,
            unfocusedTextColor = Navy800,
            cursorColor = MedOrange,
            selectionColors = androidx.compose.foundation.text.selection.TextSelectionColors(
                handleColor = MedOrange,
                backgroundColor = MedOrange.copy(alpha = 0.35f)
            )
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun StepIndicatorHeader(currentStep: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Navy900,
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (currentStep) {
                        1 -> "Step 1: Personal Details"
                        2 -> "Step 2: Academic & NEET"
                        3 -> "Step 3: University Choice"
                        else -> "Step 4: Final Review"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = SurfaceWhite
                )

                Text(
                    text = "${(currentStep * 25)}% Complete",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { currentStep / 4f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFF10B981),
                trackColor = SurfaceWhite.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderLight),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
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
                    Icon(imageVector = icon, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
                }
                Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Navy800)
            }

            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 10.5.sp, color = TextSecondary)
        Text(text = value, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Navy800)
    }
}
