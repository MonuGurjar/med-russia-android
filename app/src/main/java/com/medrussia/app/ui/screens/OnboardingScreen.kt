package com.medrussia.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.R
import com.medrussia.app.ui.theme.*
import kotlinx.coroutines.launch

data class OnboardingStepData(
    val title: String,
    val description: String,
    val imageResId: Int
)

val ONBOARDING_STEPS = listOf(
    OnboardingStepData(
        title = "Find the Right\nMedical University",
        description = "Explore 38+ NMC-recognized universities across Russia and choose the best fit for your future.",
        imageResId = R.drawable.onboard_1
    ),
    OnboardingStepData(
        title = "Know Your\nReal Budget",
        description = "Compare tuition, living costs, travel, and other expenses to plan your MBBS journey with confidence.",
        imageResId = R.drawable.onboard_2
    ),
    OnboardingStepData(
        title = "Your Admission,\nSimplified",
        description = "Manage applications, documents, eligibility, and admission progress from your personalized dashboard.",
        imageResId = R.drawable.onboard_3
    ),
    OnboardingStepData(
        title = "Get Guidance\nWhen You Need It",
        description = "Connect with expert counselors and get AI-powered support throughout your admission journey.",
        imageResId = R.drawable.onboard_4
    )
)

/**
 * REDESIGNED 4-STEP ONBOARDING SCREEN
 * - High resolution assets (1.png, 2.png, 3.png, 4.png)
 * - Page 1: University Campus & Student with "38+ NMC Recognized" floating badge
 * - Page 2: Budget Calculator Mockup & Expense Breakdown
 * - Page 3: Admission Clipboard Checklist & Verified Passport Dossier
 * - Page 4: AI Assistant & Expert Medical Counselor Desk
 * - Smooth morphing dot indicator
 * - Circular orange Next button (Pages 1-3) & Full-width "Get Started" button (Page 4)
 */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit = {},
    onGetStarted: () -> Unit = onFinished,
    onSkip: () -> Unit = onFinished
) {
    val pagerState = rememberPagerState(pageCount = { ONBOARDING_STEPS.size })
    val coroutineScope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == ONBOARDING_STEPS.size - 1

    Scaffold(
        containerColor = SurfaceWhite,
        contentWindowInsets = WindowInsets.statusBars
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // TOP BAR: Back Navigation (from page 2+) & Skip Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pagerState.currentPage > 0) {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(
                                    pagerState.currentPage - 1,
                                    animationSpec = tween(350, easing = FastOutSlowInEasing)
                                )
                            }
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Navy800,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(40.dp))
                }

                TextButton(
                    onClick = onSkip,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Skip",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // UPPER SECTION: VISUAL ILLUSTRATION CONTAINER (54% height)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.3f)
                    .padding(horizontal = 16.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val step = ONBOARDING_STEPS[page]
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFF8FAFC)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = step.imageResId),
                            contentDescription = step.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Floating Pill Badge on Screen 1 (38+ NMC Recognized Universities)
                        if (page == 0) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceWhite,
                                shadowElevation = 8.dp,
                                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 14.dp, bottom = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFEFF6FF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.School,
                                            contentDescription = null,
                                            tint = MedicalBlue,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "38+",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Navy800
                                        )
                                        Text(
                                            text = "NMC Recognized\nUniversities",
                                            fontSize = 8.5.sp,
                                            color = TextSecondary,
                                            lineHeight = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // LOWER SECTION: HEADLINE, DESCRIPTION & CONTROLS
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.9f)
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Headline & Subtitle with smooth fade animation
                AnimatedContent(
                    targetState = pagerState.currentPage,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { 20 }) togetherWith
                                (fadeOut(animationSpec = tween(200)) + slideOutVertically(animationSpec = tween(200)) { -20 })
                    },
                    label = "onboarding_text_transition"
                ) { page ->
                    val step = ONBOARDING_STEPS[page]
                    Column {
                        Text(
                            text = step.title,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy800,
                            lineHeight = 30.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = step.description,
                            fontSize = 13.5.sp,
                            color = TextSecondary,
                            lineHeight = 19.5.sp
                        )
                    }
                }

                // BOTTOM CONTROLS: Dots & Next/Get Started Button
                if (isLastPage) {
                    // Page 4: Centered Dots + Wide Full-Width Orange Button
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        OnboardingDotsIndicator(
                            count = ONBOARDING_STEPS.size,
                            currentPage = pagerState.currentPage
                        )

                        Button(
                            onClick = onGetStarted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedOrange,
                                contentColor = SurfaceWhite
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                        ) {
                            Text(
                                text = "Get Started",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = SurfaceWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else {
                    // Pages 1-3: Left-aligned Dots + Circular Orange Next Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OnboardingDotsIndicator(
                            count = ONBOARDING_STEPS.size,
                            currentPage = pagerState.currentPage
                        )

                        FilledIconButton(
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(
                                        pagerState.currentPage + 1,
                                        animationSpec = tween(350, easing = FastOutSlowInEasing)
                                    )
                                }
                            },
                            modifier = Modifier.size(52.dp),
                            shape = CircleShape,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MedOrange,
                                contentColor = SurfaceWhite
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next",
                                tint = SurfaceWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Animated Dot Indicator
 */
@Composable
private fun OnboardingDotsIndicator(
    count: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { index ->
            val isSelected = index == currentPage
            val width by animateDpAsState(
                targetValue = if (isSelected) 18.dp else 6.dp,
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                label = "dot_width"
            )
            val color by animateColorAsState(
                targetValue = if (isSelected) MedOrange else Color(0xFFCBD5E1),
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                label = "dot_color"
            )

            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
