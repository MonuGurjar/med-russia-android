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
 * SCREEN 1 — SPLASH SCREEN
 * - Dark navy background
 * - Official MedRussia App Logo & Icon
 * - Tagline: "EDUCATION | HEALTH | FUTURE"
 * - Minimal loading indicator bar
 */
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2400)
        onSplashFinished()
    }

    // Infinite pulsing animation for minimal loader
    val infiniteTransition = rememberInfiniteTransition(label = "loader")
    val animatedProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Navy700, Navy900, Color(0xFF030A14)),
                    radius = 1200f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Logo & Brand Center
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Official App Logo / Icon Image
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SurfaceWhite.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_icon),
                    contentDescription = "MedRussia Icon",
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Brand Wordmark
            Text(
                text = buildAnnotatedString {
                    append("Med")
                    withStyle(style = SpanStyle(color = MedRed, fontWeight = FontWeight.ExtraBold)) {
                        append("Russia")
                    }
                },
                color = SurfaceWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle Tagline
            Text(
                text = "EDUCATION • HEALTH • FUTURE",
                color = Color(0xFF93C5FD),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.5.sp
            )
        }

        // Minimal Loader at Bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.45f)
                        .offset(x = (animatedProgress * 120).dp - 30.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(MedicalBlue, MedRed))
                        )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "v1.0.4 • Secure Admissions",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
