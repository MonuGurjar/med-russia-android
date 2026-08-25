package com.medrussia.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.R
import com.medrussia.app.ui.theme.*
import kotlinx.coroutines.delay

/**
 * SCREEN 1 — OFFICIAL MEDRUSSIA SPLASH SCREEN
 * Exact visual recreation matching the official design specification (spl.png):
 * - Clean off-white surface with subtle geometric atmospheric gradients
 * - Orange 3D Graduation Cap insignia
 * - "MedRussia" signature wordmark (Navy & Vibrant Orange)
 * - Tagline: "Your Dream. Our Guidance. Your Future."
 * - "MBBS Admission Platform" category badge
 * - Classical Russian Medical University architectural background illustration
 * - "Building Futures in Russia" footer with animated orange progress pill
 */
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2500)
        onSplashFinished()
    }

    // Smooth entry animations for logo and elements
    val transition = rememberInfiniteTransition(label = "splash_loader")
    val animatedProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFCFDFF))
    ) {
        // TOP-LEFT & TOP-RIGHT SUBTLE AMBIENT GEOMETRIC ACCENTS
        Box(
            modifier = Modifier
                .size(240.dp)
                .offset(x = (-40).dp, y = (-40).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFEFF6FF).copy(alpha = 0.6f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-60).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFF1F5F9).copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // LOWER SECTION: CLASSICAL RUSSIAN MEDICAL UNIVERSITY ARCHITECTURAL BACKDROP
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.55f)
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.splash_building),
                contentDescription = "Russian University Campus",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Top soft gradient fade into white
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFCFDFF),
                                Color(0xFFFCFDFF).copy(alpha = 0.8f),
                                Color.Transparent
                            )
                        )
                    )
            )

            // Bottom soft gradient fade into white
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFFFCFDFF).copy(alpha = 0.85f),
                                Color(0xFFFCFDFF)
                            )
                        )
                    )
            )
        }

        // UPPER-CENTER SECTION: BRAND LOGO, TAGLINE & SUBTITLE
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 70.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Orange 3D Graduation Cap Icon
            Image(
                painter = painterResource(id = R.drawable.splash_cap_logo),
                contentDescription = "MedRussia Cap",
                modifier = Modifier
                    .height(58.dp)
                    .width(82.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(10.dp))

            // "MedRussia" Logo Typography
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = Navy900, fontWeight = FontWeight.Bold)) {
                        append("Med")
                    }
                    withStyle(style = SpanStyle(color = MedOrange, fontWeight = FontWeight.ExtraBold)) {
                        append("Russia")
                    }
                },
                fontSize = 36.sp,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Main Brand Tagline
            Text(
                text = "Your Dream. Our Guidance. Your Future.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B),
                letterSpacing = 0.2.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Symmetrical 3-segment dash pill
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFCBD5E1))
                )
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(3.dp)
                        .clip(CircleShape)
                        .background(MedOrange)
                )
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFCBD5E1))
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Platform Subtitle
            Text(
                text = "MBBS Admission Platform",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Navy800
            )
        }

        // BOTTOM FOOTER: SLOGAN & ANIMATED PROGRESS CAPSULE
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Building Futures in Russia",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF334155),
                letterSpacing = 0.3.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Animated Minimal Progress Pill
            Box(
                modifier = Modifier
                    .width(115.dp)
                    .height(3.5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE2E8F0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.35f)
                        .offset(x = (animatedProgress * 75).dp)
                        .clip(CircleShape)
                        .background(MedOrange)
                )
            }
        }
    }
}
