package com.medrussia.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.medrussia.app.ui.screens.*
import com.medrussia.app.ui.theme.MedRussiaTheme
import com.medrussia.app.ui.viewmodel.ALL_40_UNIVERSITIES
import com.medrussia.app.ui.viewmodel.AuthViewModel

enum class ScreenState(val depth: Int) {
    SPLASH(0),
    ONBOARDING(1),
    AUTH(2),
    DASHBOARD(3),
    EXPLORER(4),
    COMPARE(4),
    CALCULATOR(4),
    ELIGIBILITY(4),
    AI_COUNSELOR(4),
    HUMAN_COUNSELOR(4),
    VAULT(4),
    ADMISSION_TRACKER(4),
    PROFILE(4),
    NOTIFICATIONS(4),
    UNIVERSITY_DETAIL(5),
    ADMISSION_FORM(5)
}

/**
 * Master Navigation Host for MedRussia Architecture (16-Screen System)
 * Fully connected to Supabase for live user sessions, document vault, and admission pipeline.
 */
@Composable
fun MedRussiaApp(
    authViewModel: AuthViewModel = remember { AuthViewModel() }
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val currentUserProfile by authViewModel.currentUserProfile.collectAsState()

    var currentScreen by remember { mutableStateOf(ScreenState.SPLASH) }
    var selectedUniversityId by remember { mutableStateOf("bashkir") }
    var compareUniversityIds by remember { mutableStateOf(listOf("bashkir", "kazan")) }
    var previousScreen by remember { mutableStateOf(ScreenState.DASHBOARD) }

    // User Application State
    var hasActiveApplication by remember { mutableStateOf(false) }
    var activeApplicationData by remember { mutableStateOf<AdmissionApplicationData?>(null) }

    // Restore cached application immediately on startup
    LaunchedEffect(Unit) {
        val cached = com.medrussia.app.data.repository.ApplicationRepository().getLocalApplication(context)
        if (cached != null) {
            hasActiveApplication = true
            val dobParts = cached.dob.split(" ")
            activeApplicationData = AdmissionApplicationData(
                studentName = cached.studentName,
                dobDay = dobParts.getOrNull(0) ?: "15",
                dobMonth = dobParts.getOrNull(1) ?: "Aug",
                dobYear = dobParts.getOrNull(2) ?: "2007",
                gender = cached.gender.ifBlank { "Male" },
                phone = cached.phone,
                whatsapp = cached.whatsapp,
                email = cached.email,
                guardianName = cached.guardianName,
                guardianPhone = cached.guardianPhone,
                cityState = cached.cityState,
                board12th = cached.board12th,
                pcbPercentage = cached.pcbPercentage,
                neetStatus = cached.neetStatus,
                neetScore = cached.neetScore,
                category = cached.category,
                selectedUniversityId = cached.selectedUniversityId,
                intakeBatch = cached.intakeBatch,
                hostelSharing = cached.hostelSharing,
                indianMessOptIn = cached.indianMess,
                termsAccepted = true
            )
            selectedUniversityId = cached.selectedUniversityId
        }
    }

    // Reactive sync: runs whenever user logs in, signs up, or user profile changes
    LaunchedEffect(currentUserProfile?.id, currentUserProfile?.email) {
        val profile = currentUserProfile
        val userId = profile?.id ?: com.medrussia.app.data.remote.SupabaseClientProvider.auth.currentUserOrNull()?.id ?: ""
        val appResult = com.medrussia.app.data.repository.ApplicationRepository().getStudentApplication(
            studentId = userId,
            studentEmail = profile?.email,
            context = context
        )
        val app = appResult.getOrNull()
        if (app != null) {
            hasActiveApplication = true
            val dobParts = app.dob.split(" ")
            activeApplicationData = AdmissionApplicationData(
                studentName = app.studentName.ifBlank { profile?.fullName ?: "" },
                dobDay = dobParts.getOrNull(0) ?: "15",
                dobMonth = dobParts.getOrNull(1) ?: "Aug",
                dobYear = dobParts.getOrNull(2) ?: "2007",
                gender = app.gender.ifBlank { "Male" },
                phone = app.phone.ifBlank { profile?.phone ?: "" },
                whatsapp = app.whatsapp.ifBlank { profile?.phone ?: "" },
                email = app.email.ifBlank { profile?.email ?: "" },
                guardianName = app.guardianName,
                guardianPhone = app.guardianPhone,
                cityState = app.cityState,
                board12th = app.board12th,
                pcbPercentage = app.pcbPercentage,
                neetStatus = app.neetStatus,
                neetScore = app.neetScore,
                category = app.category,
                selectedUniversityId = app.selectedUniversityId,
                intakeBatch = app.intakeBatch,
                hostelSharing = app.hostelSharing,
                indianMessOptIn = app.indianMess,
                termsAccepted = true
            )
            selectedUniversityId = app.selectedUniversityId
        }
    }

    // Intercept Android System Back Gestures / Hardware Back Button
    BackHandler(enabled = currentScreen != ScreenState.DASHBOARD && currentScreen != ScreenState.SPLASH) {
        currentScreen = when (currentScreen) {
            ScreenState.UNIVERSITY_DETAIL -> previousScreen
            ScreenState.COMPARE -> previousScreen
            ScreenState.CALCULATOR -> previousScreen
            ScreenState.ELIGIBILITY -> previousScreen
            ScreenState.AI_COUNSELOR -> previousScreen
            ScreenState.HUMAN_COUNSELOR -> previousScreen
            ScreenState.VAULT -> previousScreen
            ScreenState.ADMISSION_FORM -> previousScreen
            ScreenState.PROFILE -> ScreenState.DASHBOARD
            ScreenState.NOTIFICATIONS -> ScreenState.DASHBOARD
            ScreenState.ADMISSION_TRACKER -> ScreenState.DASHBOARD
            ScreenState.EXPLORER -> ScreenState.DASHBOARD
            ScreenState.AUTH -> ScreenState.ONBOARDING
            ScreenState.ONBOARDING -> ScreenState.SPLASH
            else -> ScreenState.DASHBOARD
        }
    }

    MedRussiaTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    val isForward = targetState.depth > initialState.depth
                    val isBackward = targetState.depth < initialState.depth

                    when {
                        // Splash to Onboarding / Dashboard: Clean cinematic crossfade
                        initialState == ScreenState.SPLASH -> {
                            fadeIn(animationSpec = tween(400, easing = FastOutSlowInEasing)) togetherWith
                                    fadeOut(animationSpec = tween(300, easing = FastOutSlowInEasing))
                        }
                        // Hierarchical Push (Forward navigation into sub-screens)
                        isForward -> {
                            (slideInHorizontally(
                                initialOffsetX = { fullWidth -> (fullWidth * 0.9f).toInt() },
                                animationSpec = tween(320, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(300, easing = FastOutSlowInEasing))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> -(fullWidth * 0.25f).toInt() },
                                animationSpec = tween(320, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing)))
                        }
                        // Hierarchical Pop (Backward navigation back to parent/dashboard)
                        isBackward -> {
                            (slideInHorizontally(
                                initialOffsetX = { fullWidth -> -(fullWidth * 0.25f).toInt() },
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(280, easing = FastOutSlowInEasing))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> (fullWidth * 0.9f).toInt() },
                                animationSpec = tween(300, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)))
                        }
                        // Peer Screens (e.g. Explorer <-> Compare): Smooth lateral glide
                        else -> {
                            (slideInHorizontally(
                                initialOffsetX = { fullWidth -> (fullWidth * 0.3f).toInt() },
                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                            ) + fadeIn(animationSpec = tween(260, easing = FastOutSlowInEasing))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> -(fullWidth * 0.3f).toInt() },
                                animationSpec = tween(260, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)))
                        }
                    }
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    ScreenState.SPLASH -> SplashScreen(
                        onSplashFinished = {
                            currentScreen = if (currentUserProfile != null) {
                                ScreenState.DASHBOARD
                            } else {
                                ScreenState.ONBOARDING
                            }
                        }
                    )
                    ScreenState.ONBOARDING -> OnboardingScreen(
                        onFinished = { currentScreen = ScreenState.AUTH }
                    )
                    ScreenState.AUTH -> AuthScreen(
                        viewModel = authViewModel,
                        onAuthSuccess = { currentScreen = ScreenState.DASHBOARD }
                    )
                    ScreenState.DASHBOARD -> HomeScreen(
                        currentUser = currentUserProfile,
                        hasActiveApplication = hasActiveApplication,
                        activeApplicationData = activeApplicationData,
                        onNavigateToUniversities = { currentScreen = ScreenState.EXPLORER },
                        onUniversityClick = { uniId ->
                            selectedUniversityId = uniId
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.UNIVERSITY_DETAIL
                        },
                        onCompareClick = { ids ->
                            compareUniversityIds = if (ids.isNotEmpty()) ids else listOf("bashkir", "kazan")
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.COMPARE
                        },
                        onProfileUpdated = { updated -> authViewModel.updateProfile(updated) },
                        onAvatarUploaded = { bytes ->
                            val uid = currentUserProfile?.id
                            if (!uid.isNullOrBlank()) {
                                authViewModel.uploadAvatar(uid, bytes)
                            }
                        },
                        onNavigateToCalculator = {
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.CALCULATOR
                        },
                        onNavigateToEligibility = {
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.ELIGIBILITY
                        },
                        onNavigateToVault = {
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.VAULT
                        },
                        onNavigateToAiCounselor = {
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.AI_COUNSELOR
                        },
                        onNavigateToHumanCounselor = {
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.HUMAN_COUNSELOR
                        },
                        onNavigateToProfile = {
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.PROFILE
                        },
                        onNavigateToNotifications = {
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.NOTIFICATIONS
                        },
                        onNavigateToApplyForm = { uniId ->
                            selectedUniversityId = uniId
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.ADMISSION_FORM
                        },
                        onNavigateToTracker = {
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.ADMISSION_TRACKER
                        },
                        onLogout = {
                            authViewModel.logout {
                                currentScreen = ScreenState.AUTH
                            }
                        }
                    )
                    ScreenState.EXPLORER -> UniversityListScreen(
                        onNavigateBack = { currentScreen = ScreenState.DASHBOARD },
                        onUniversityClick = { uniId ->
                            selectedUniversityId = uniId
                            previousScreen = ScreenState.EXPLORER
                            currentScreen = ScreenState.UNIVERSITY_DETAIL
                        },
                        onCompareClick = { ids ->
                            compareUniversityIds = if (ids.isNotEmpty()) ids else listOf("bashkir", "kazan")
                            previousScreen = ScreenState.EXPLORER
                            currentScreen = ScreenState.COMPARE
                        }
                    )
                    ScreenState.UNIVERSITY_DETAIL -> UniversityDetailScreen(
                        universityId = selectedUniversityId,
                        onNavigateBack = { currentScreen = previousScreen },
                        onNavigateToCalculator = {
                            previousScreen = ScreenState.UNIVERSITY_DETAIL
                            currentScreen = ScreenState.CALCULATOR
                        },
                        onApplyClick = { uni ->
                            selectedUniversityId = uni.id
                            previousScreen = ScreenState.UNIVERSITY_DETAIL
                            currentScreen = ScreenState.ADMISSION_FORM
                        }
                    )
                    ScreenState.COMPARE -> UniversityCompareScreen(
                        initialSelectedIds = compareUniversityIds,
                        onNavigateBack = { currentScreen = previousScreen },
                        onApplyUniversity = { uni ->
                            selectedUniversityId = uni.id
                            previousScreen = ScreenState.COMPARE
                            currentScreen = ScreenState.ADMISSION_FORM
                        }
                    )
                    ScreenState.CALCULATOR -> BudgetCalculatorScreen(
                        initialUniversityId = selectedUniversityId,
                        onNavigateBack = { currentScreen = previousScreen },
                        onApplyWithBudget = { uni, _ ->
                            selectedUniversityId = uni.id
                            previousScreen = ScreenState.CALCULATOR
                            currentScreen = ScreenState.ADMISSION_FORM
                        }
                    )
                    ScreenState.ELIGIBILITY -> EligibilityCheckerScreen(
                        onNavigateBack = { currentScreen = previousScreen },
                        onUniversitySelected = { uniId ->
                            selectedUniversityId = uniId
                            previousScreen = ScreenState.ELIGIBILITY
                            currentScreen = ScreenState.UNIVERSITY_DETAIL
                        },
                        onApplyDirect = { uni ->
                            selectedUniversityId = uni.id
                            previousScreen = ScreenState.ELIGIBILITY
                            currentScreen = ScreenState.ADMISSION_FORM
                        }
                    )
                    ScreenState.AI_COUNSELOR -> AiCounselorChatScreen(
                        onNavigateBack = { currentScreen = previousScreen },
                        onNavigateToUniversityDetail = { uniId ->
                            selectedUniversityId = uniId
                            previousScreen = ScreenState.AI_COUNSELOR
                            currentScreen = ScreenState.UNIVERSITY_DETAIL
                        },
                        onNavigateToCalculator = {
                            previousScreen = ScreenState.AI_COUNSELOR
                            currentScreen = ScreenState.CALCULATOR
                        },
                        onNavigateToEligibility = {
                            previousScreen = ScreenState.AI_COUNSELOR
                            currentScreen = ScreenState.ELIGIBILITY
                        },
                        onCallHumanCounselor = {
                            previousScreen = ScreenState.AI_COUNSELOR
                            currentScreen = ScreenState.HUMAN_COUNSELOR
                        }
                    )
                    ScreenState.HUMAN_COUNSELOR -> HumanCounselorScreen(
                        currentUser = currentUserProfile,
                        activeApplicationData = activeApplicationData,
                        onNavigateBack = { currentScreen = previousScreen },
                        onNavigateToAiCounselor = {
                            previousScreen = ScreenState.HUMAN_COUNSELOR
                            currentScreen = ScreenState.AI_COUNSELOR
                        }
                    )
                    ScreenState.VAULT -> DocVaultScreen(
                        onNavigateBack = { currentScreen = previousScreen },
                        onNavigateToTracker = {
                            previousScreen = ScreenState.VAULT
                            currentScreen = ScreenState.ADMISSION_TRACKER
                        }
                    )
                    ScreenState.ADMISSION_FORM -> AdmissionFormScreen(
                        initialUniversityId = selectedUniversityId,
                        existingApplicationData = activeApplicationData,
                        onNavigateBack = { currentScreen = previousScreen },
                        onSubmitSuccess = { data ->
                            hasActiveApplication = true
                            activeApplicationData = data
                            selectedUniversityId = data.selectedUniversityId
                            previousScreen = ScreenState.DASHBOARD
                            currentScreen = ScreenState.ADMISSION_TRACKER
                        }
                    )
                    ScreenState.ADMISSION_TRACKER -> {
                        val uniName = activeApplicationData?.let { app ->
                            ALL_40_UNIVERSITIES.find { it.id == app.selectedUniversityId }?.name
                        } ?: ALL_40_UNIVERSITIES.find { it.id == selectedUniversityId }?.name ?: "Bashkir State Medical University"

                        AdmissionTrackerScreen(
                            activeApplicationData = activeApplicationData,
                            universityName = uniName,
                            onNavigateBack = { currentScreen = ScreenState.DASHBOARD },
                            onNavigateToVault = {
                                previousScreen = ScreenState.ADMISSION_TRACKER
                                currentScreen = ScreenState.VAULT
                            },
                            onNavigateToApply = {
                                previousScreen = ScreenState.ADMISSION_TRACKER
                                currentScreen = ScreenState.ADMISSION_FORM
                            },
                            onContactCounselor = {
                                previousScreen = ScreenState.ADMISSION_TRACKER
                                currentScreen = ScreenState.HUMAN_COUNSELOR
                            }
                        )
                    }
                    ScreenState.PROFILE -> ProfileScreen(
                        currentUser = currentUserProfile,
                        activeApplicationData = activeApplicationData,
                        onProfileUpdated = { updated -> authViewModel.updateProfile(updated) },
                        onAvatarUploaded = { bytes ->
                            val uid = currentUserProfile?.id
                            if (!uid.isNullOrBlank()) {
                                authViewModel.uploadAvatar(uid, bytes)
                            }
                        },
                        onNavigateBack = { currentScreen = ScreenState.DASHBOARD },
                        onNavigateToVault = {
                            previousScreen = ScreenState.PROFILE
                            currentScreen = ScreenState.VAULT
                        },
                        onNavigateToTracker = {
                            previousScreen = ScreenState.PROFILE
                            currentScreen = ScreenState.ADMISSION_TRACKER
                        },
                        onNavigateToEligibility = {
                            previousScreen = ScreenState.PROFILE
                            currentScreen = ScreenState.ELIGIBILITY
                        },
                        onLogout = {
                            authViewModel.logout {
                                currentScreen = ScreenState.AUTH
                            }
                        }
                    )
                    ScreenState.NOTIFICATIONS -> NotificationScreen(
                        activeApplicationData = activeApplicationData,
                        onNavigateBack = { currentScreen = ScreenState.DASHBOARD },
                        onNavigateToTracker = {
                            previousScreen = ScreenState.NOTIFICATIONS
                            currentScreen = ScreenState.ADMISSION_TRACKER
                        },
                        onNavigateToVault = {
                            previousScreen = ScreenState.NOTIFICATIONS
                            currentScreen = ScreenState.VAULT
                        },
                        onNavigateToChat = {
                            previousScreen = ScreenState.NOTIFICATIONS
                            currentScreen = ScreenState.HUMAN_COUNSELOR
                        },
                        onNavigateToEligibility = {
                            previousScreen = ScreenState.NOTIFICATIONS
                            currentScreen = ScreenState.ELIGIBILITY
                        },
                        onNavigateToExplore = {
                            currentScreen = ScreenState.DASHBOARD
                        }
                    )
                }
            }
        }
    }
}
