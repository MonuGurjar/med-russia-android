package com.medrussia.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.data.model.ApplicationDto
import com.medrussia.app.data.repository.ApplicationRepository
import com.medrussia.app.data.repository.AuthRepository
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.UniversityViewModel

enum class MilestoneStatus {
    COMPLETED,
    IN_PROGRESS,
    UPCOMING
}

data class AdmissionMilestone(
    val stepNumber: Int,
    val title: String,
    val authority: String,
    val dateOrEta: String,
    val description: String,
    val status: MilestoneStatus,
    val actionText: String? = null,
    val documentRef: String? = null
)

/**
 * SCREEN 16 — LIVE ADMISSION PROGRESS TRACKER
 * Dynamically populated from live application state or in-memory submitted dossier.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdmissionTrackerScreen(
    activeApplicationData: AdmissionApplicationData? = null,
    universityName: String = "Russian Medical University",
    onNavigateBack: () -> Unit,
    onNavigateToVault: () -> Unit = {},
    onNavigateToApply: () -> Unit = {},
    onContactCounselor: () -> Unit = {}
) {
    BackHandler { onNavigateBack() }

    val context = LocalContext.current
    var liveApp by remember { mutableStateOf<ApplicationDto?>(null) }
    var isLoading by remember { mutableStateOf(activeApplicationData == null) }

    LaunchedEffect(Unit) {
        val profile = AuthRepository().getCurrentProfile()
        val userId = profile?.id ?: "me"
        val res = ApplicationRepository().getStudentApplication(
            studentId = userId,
            studentEmail = profile?.email,
            context = context
        )
        val app = res.getOrNull()
        if (app != null) {
            liveApp = app
        }
        isLoading = false
    }

    val hasActiveApp = liveApp != null || activeApplicationData != null

    val universityViewModel: UniversityViewModel = remember { UniversityViewModel() }
    val chosenUni = liveApp?.selectedUniversityId?.let { id ->
        universityViewModel.getUniversityById(id)?.name ?: id
    } ?: activeApplicationData?.let { app ->
        universityViewModel.getUniversityById(app.selectedUniversityId)?.name ?: app.selectedUniversityId
    } ?: universityViewModel.getUniversityById(universityName)?.name ?: universityName

    val currentStep = liveApp?.currentStep ?: (if (activeApplicationData != null) 1 else 0)
    val currentStatus = liveApp?.status ?: (if (activeApplicationData != null) "Submitted & Under Review" else "No Application")
    val appId = liveApp?.id ?: (activeApplicationData?.let { "APP-${it.selectedUniversityId.take(4).uppercase()}-${System.currentTimeMillis().toString().takeLast(6)}" } ?: "")

    val dynamicMilestones = remember(liveApp, activeApplicationData, hasActiveApp, chosenUni, currentStep) {
        if (!hasActiveApp) {
            emptyList()
        } else {
            listOf(
                AdmissionMilestone(
                    stepNumber = 1,
                    title = "Application Submitted & KYC Received",
                    authority = "MedRussia Admissions Board",
                    dateOrEta = if (appId.isNotBlank()) "Dossier #$appId" else "Submitted",
                    description = "10th/12th PCB eligibility and NEET scorecard submitted for registrar review.",
                    status = if (currentStep >= 1) MilestoneStatus.COMPLETED else MilestoneStatus.IN_PROGRESS,
                    actionText = "View KYC Dossier"
                ),
                AdmissionMilestone(
                    stepNumber = 2,
                    title = "Official University Admission Letter",
                    authority = "$chosenUni Registrar Office",
                    dateOrEta = if (currentStep > 2) "Letter Issued" else if (currentStep == 2) "Under Scrutiny (Est. 3-5 days)" else "Pending Step 1",
                    description = "Official acceptance letter confirming reserved seat in General Medicine (MD/MBBS) 100% English Medium.",
                    status = when {
                        currentStep > 2 -> MilestoneStatus.COMPLETED
                        currentStep == 2 -> MilestoneStatus.IN_PROGRESS
                        else -> MilestoneStatus.UPCOMING
                    },
                    actionText = if (currentStep >= 2) "Download Letter" else null
                ),
                AdmissionMilestone(
                    stepNumber = 3,
                    title = "Russian Ministry Official Invitation (Telex)",
                    authority = "Ministry of Science & Higher Education (Moscow)",
                    dateOrEta = if (currentStep > 3) "Telex Issued" else if (currentStep == 3) "Processing (Est. 2-3 weeks)" else "Scheduled after Step 2",
                    description = "Government clearance Yellow Slip legal clearance required for student visa stamping.",
                    status = when {
                        currentStep > 3 -> MilestoneStatus.COMPLETED
                        currentStep == 3 -> MilestoneStatus.IN_PROGRESS
                        else -> MilestoneStatus.UPCOMING
                    }
                ),
                AdmissionMilestone(
                    stepNumber = 4,
                    title = "MEA Apostille & Russian Student Visa Stamping",
                    authority = "Russian Embassy (New Delhi) & MEA India",
                    dateOrEta = if (currentStep > 4) "Visa Stamped" else if (currentStep == 4) "In Embassy Processing" else "Scheduled after Telex release",
                    description = "MEA barcode sticker on 12th certificate and physical student visa stamped on passport.",
                    status = when {
                        currentStep > 4 -> MilestoneStatus.COMPLETED
                        currentStep == 4 -> MilestoneStatus.IN_PROGRESS
                        else -> MilestoneStatus.UPCOMING
                    }
                ),
                AdmissionMilestone(
                    stepNumber = 5,
                    title = "Campus Arrival & Hostel Check-In",
                    authority = "MedRussia On-Ground Team (Russia)",
                    dateOrEta = "September / October 2026 Batch",
                    description = "Airport reception in Moscow/Ufa, university enrollment, biometric medical test & hostel allotment.",
                    status = if (currentStep >= 5) MilestoneStatus.COMPLETED else MilestoneStatus.UPCOMING
                )
            )
        }
    }

    val completedCount = dynamicMilestones.count { it.status == MilestoneStatus.COMPLETED }
    val progressPct = if (dynamicMilestones.isNotEmpty()) (completedCount.toFloat() / dynamicMilestones.size.toFloat()) else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Live Admission Tracker",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy800
                        )
                        Text(
                            text = if (hasActiveApp) chosenUni else "No Active Application",
                            fontSize = 9.5.sp,
                            color = if (hasActiveApp) Color(0xFF059669) else TextMuted,
                            fontWeight = FontWeight.Bold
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
                    Column {
                        Text(
                            text = "Assigned Counselor",
                            fontSize = 9.5.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Senior Admission Desk",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onNavigateToVault,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderLight)
                        ) {
                            Icon(imageVector = Icons.Default.FolderShared, contentDescription = null, tint = Navy800, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Vault", fontSize = 11.5.sp, color = Navy800, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onContactCounselor,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669), contentColor = SurfaceWhite)
                        ) {
                            Icon(imageVector = Icons.Default.Call, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Call Desk", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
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
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Navy800)
                    }
                }
            } else if (!hasActiveApp) {
                // EMPTY STATE: No active application found
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderLight),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MedicalBlueLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timeline,
                                    contentDescription = null,
                                    tint = MedicalBlue,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Text(
                                text = "No Active Admission Application",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy800
                            )

                            Text(
                                text = "You haven't submitted an MBBS admission application yet. Submit your application for your chosen Russian university to track your milestones live.",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 17.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = onNavigateToApply,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedOrange, contentColor = SurfaceWhite)
                            ) {
                                Text("Fill Admission Form", color = SurfaceWhite, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // HERO PROGRESS HEADER CARD
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Navy900,
                        shadowElevation = 4.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp)
                                ) {
                                    Text(
                                        text = "$chosenUni Admission",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SurfaceWhite,
                                        lineHeight = 17.sp
                                    )
                                    Text(
                                        text = "Status: $currentStatus",
                                        fontSize = 10.sp,
                                        color = Color(0xFF93C5FD)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF059669).copy(alpha = 0.25f)
                                ) {
                                    Text(
                                        text = "STEP ${completedCount + 1} OF 5",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF34D399),
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            LinearProgressIndicator(
                                progress = { progressPct.coerceAtLeast(0.2f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF10B981),
                                trackColor = SurfaceWhite.copy(alpha = 0.15f)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$completedCount of 5 Milestones Completed",
                                    fontSize = 10.sp,
                                    color = SurfaceWhite.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "Target: Intake 2026",
                                    fontSize = 10.sp,
                                    color = Color(0xFF93C5FD),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // MILESTONE STEPPER TIMELINE
                items(dynamicMilestones) { milestone ->
                    MilestoneStepCard(
                        milestone = milestone,
                        onActionClick = {
                            if (milestone.actionText?.contains("Vault") == true || milestone.actionText?.contains("Download") == true) {
                                onNavigateToVault()
                            } else {
                                onContactCounselor()
                            }
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Modern Milestone Step Card with Color-Coded State Indicators
 */
@Composable
private fun MilestoneStepCard(
    milestone: AdmissionMilestone,
    onActionClick: () -> Unit
) {
    val isCompleted = milestone.status == MilestoneStatus.COMPLETED
    val isInProgress = milestone.status == MilestoneStatus.IN_PROGRESS
    val isUpcoming = milestone.status == MilestoneStatus.UPCOMING

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceWhite,
        border = BorderStroke(
            1.2.dp,
            when {
                isInProgress -> MedOrange.copy(alpha = 0.6f)
                isCompleted -> Color(0xFF86EFAC)
                else -> BorderLight
            }
        ),
        shadowElevation = if (isInProgress) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Step Number Indicator Bubble
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCompleted -> Color(0xFFECFDF5)
                            isInProgress -> Color(0xFFEFF6FF)
                            else -> SurfaceBackground
                        }
                    )
                    .then(
                        if (isUpcoming) Modifier.clip(CircleShape)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = Color(0xFF059669),
                        modifier = Modifier.size(20.dp)
                    )
                } else if (isInProgress) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MedicalBlue)
                    )
                } else {
                    Text(
                        text = "${milestone.stepNumber}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )
                }
            }

            // Milestone Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = milestone.title,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUpcoming) TextSecondary else Navy800,
                        modifier = Modifier.weight(1f)
                    )

                    // Status Badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when {
                            isCompleted -> Color(0xFF059669)
                            isInProgress -> MedOrange
                            else -> SurfaceBackground
                        }
                    ) {
                        Text(
                            text = when {
                                isCompleted -> "Completed"
                                isInProgress -> "In Progress"
                                else -> "Upcoming"
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isUpcoming) TextMuted else SurfaceWhite,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Authority
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = if (isUpcoming) TextMuted else MedicalBlue,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = milestone.authority,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isUpcoming) TextMuted else MedicalBlue
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = milestone.dateOrEta,
                    fontSize = 9.5.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = milestone.description,
                    fontSize = 10.5.sp,
                    color = if (isUpcoming) TextMuted else TextPrimary,
                    lineHeight = 14.sp
                )

                if (milestone.documentRef != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = milestone.documentRef,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MedicalBlueDark
                    )
                }

                if (milestone.actionText != null && (isCompleted || isInProgress)) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCompleted) Color(0xFF059669) else Navy800,
                            contentColor = SurfaceWhite
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = milestone.actionText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SurfaceWhite
                        )
                    }
                }
            }
        }
    }
}
