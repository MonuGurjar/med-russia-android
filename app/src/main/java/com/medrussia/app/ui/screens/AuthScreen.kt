package com.medrussia.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.R
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.AuthUiState
import com.medrussia.app.ui.viewmodel.AuthViewModel

enum class AuthMode {
    LOGIN,
    SIGN_UP
}

/**
 * UNIFIED DYNAMIC AUTH SCREEN
 * - Seamless morphing transition between Login & Sign Up
 * - Live Supabase AuthViewModel integration
 * - Navigates directly to Home Page on Login / Sign Up success
 */
@Composable
fun AuthScreen(
    initialMode: AuthMode = AuthMode.LOGIN,
    viewModel: AuthViewModel = remember { AuthViewModel() },
    onAuthSuccess: () -> Unit,
    onForgotPasswordClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val isLoading = uiState is AuthUiState.Loading

    var authMode by remember { mutableStateOf(initialMode) }
    val isSignUp = authMode == AuthMode.SIGN_UP

    BackHandler(enabled = isSignUp) {
        authMode = AuthMode.LOGIN
    }

    var userRole by remember { mutableStateOf("Student") } // "Student" or "Staff"
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var agreeToTerms by remember { mutableStateOf(true) }
    var showTermsDialog by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Smooth animation spec for field expansion
    val enterTransition = remember {
        expandVertically(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            expandFrom = Alignment.Top
        ) + fadeIn(animationSpec = tween(320, easing = FastOutSlowInEasing))
    }

    val exitTransition = remember {
        shrinkVertically(
            animationSpec = tween(280, easing = FastOutSlowInEasing),
            shrinkTowards = Alignment.Top
        ) + fadeOut(animationSpec = tween(220, easing = FastOutSlowInEasing))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "btn_loading_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shimmer_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // 1. Header App Icon with Subtle Pop Animation
            Image(
                painter = painterResource(id = R.drawable.app_icon),
                contentDescription = "MedRussia Icon",
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Animated Title & Subtitle Transition
            AnimatedContent(
                targetState = isSignUp,
                transitionSpec = {
                    (slideInVertically(
                        initialOffsetY = { if (targetState) 16 else -16 },
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(300))) togetherWith
                            (slideOutVertically(
                                targetOffsetY = { if (targetState) -16 else 16 },
                                animationSpec = tween(250, easing = FastOutSlowInEasing)
                            ) + fadeOut(animationSpec = tween(250)))
                },
                label = "auth_title_anim"
            ) { signUp ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (signUp) "Create Account" else "Welcome Back!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Navy800,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (signUp) "Join MedRussia for direct medical admissions" else "Login to continue to MedRussia",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Segmented Control: Student vs Staff (Shared)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceBackground,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Student", "Staff").forEach { role ->
                        val isSelected = userRole == role
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) SurfaceWhite else Color.Transparent)
                                .clickable { userRole = role },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = role,
                                color = if (isSelected) Navy800 else TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 1. Professional Email Verification Notice
            if (uiState is AuthUiState.EmailVerificationSent) {
                val emailTarget = (uiState as AuthUiState.EmailVerificationSent).email
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MedicalBlueLight),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = "Verification Email",
                                    tint = MedicalBlue,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = "Verification Email Sent",
                                    color = Navy900,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Action required to activate portal",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "We have sent a confirmation link to $emailTarget. Please verify your email address to complete your registration.",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Navy800,
                            onClick = {
                                authMode = AuthMode.LOGIN
                                viewModel.resetError()
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Proceed to Login",
                                    color = SurfaceWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Error banner if any
            if (uiState is AuthUiState.Error) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = MedRedLight,
                    border = BorderStroke(1.dp, MedRed.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = MedRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = (uiState as AuthUiState.Error).message,
                            color = MedRed,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // =========================================================================
            // FORM FIELDS WITH FLUID EXPAND/COLLAPSE TRANSITIONS
            // =========================================================================

            // FIELD A: Full Name (Expands in Sign Up)
            AnimatedVisibility(
                visible = isSignUp,
                enter = enterTransition,
                exit = exitTransition
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "Full Name",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        placeholder = { Text("e.g. Student Name", color = TextMuted, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedOrange,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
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
                        singleLine = true
                    )
                }
            }

            // FIELD B: Email Address (Primary credential for both Login & Sign Up)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Email Address",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(5.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    placeholder = { Text("student@example.com", color = TextMuted, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Email",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MedOrange,
                        unfocusedBorderColor = Color(0xFFCBD5E1),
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
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
            }

            // FIELD D: Phone / WhatsApp (Expands in Sign Up)
            AnimatedVisibility(
                visible = isSignUp,
                enter = enterTransition,
                exit = exitTransition
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "Phone / WhatsApp",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        placeholder = { Text("+91 98765 43210", color = TextMuted, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedOrange,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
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
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }
            }

            // FIELD E: Password (Persistent across both)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Password",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(5.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("Enter password", color = TextMuted, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Password",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = if (passwordVisible) "Hide" else "Show",
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MedOrange,
                        unfocusedBorderColor = Color(0xFFCBD5E1),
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
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
            }

            // FIELD F: Confirm Password (Expands in Sign Up)
            AnimatedVisibility(
                visible = isSignUp,
                enter = enterTransition,
                exit = exitTransition
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "Confirm Password",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        placeholder = { Text("Repeat password", color = TextMuted, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(
                                    imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MedOrange,
                            unfocusedBorderColor = Color(0xFFCBD5E1),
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
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )
                }
            }

            // FIELD G: Forgot Password (Collapses in Sign Up)
            AnimatedVisibility(
                visible = !isSignUp,
                enter = enterTransition,
                exit = exitTransition
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Forgot Password?",
                        color = MedRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onForgotPasswordClick() }
                    )
                }
            }

            // FIELD H: Terms & Conditions Checkbox (Expands in Sign Up)
            AnimatedVisibility(
                visible = isSignUp,
                enter = enterTransition,
                exit = exitTransition
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = agreeToTerms,
                        onCheckedChange = { agreeToTerms = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Navy800,
                            uncheckedColor = TextMuted
                        )
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "I agree to the ",
                            fontSize = 11.5.sp,
                            color = TextSecondary,
                            modifier = Modifier.clickable { agreeToTerms = !agreeToTerms }
                        )
                        Text(
                            text = "Terms & Privacy Policy",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MedicalBlue,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                            modifier = Modifier.clickable { showTermsDialog = true }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Primary Button with Morphing Text, Shimmer Pulse & Loading Spinner
            Button(
                onClick = {
                    if (isSignUp) {
                        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
                            viewModel.setError(com.medrussia.app.data.util.AppErrorMessages.Registration.REQUIRED_FIELD)
                        } else if (password != confirmPassword) {
                            viewModel.setError(com.medrussia.app.data.util.AppErrorMessages.Registration.PASSWORD_MISMATCH)
                        } else if (phone.isNotBlank() && phone.replace("+", "").replace(" ", "").length < 10) {
                            viewModel.setError(com.medrussia.app.data.util.AppErrorMessages.Registration.INVALID_PHONE)
                        } else {
                            viewModel.signUp(
                                fullName = fullName,
                                email = email,
                                phone = phone,
                                pass = password,
                                onNavigateHome = onAuthSuccess
                            )
                        }
                    } else {
                        viewModel.login(
                            emailOrUsername = email,
                            pass = password,
                            onNavigateHome = onAuthSuccess
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .then(if (isLoading) Modifier.scale(pulseScale) else Modifier),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy800,
                    contentColor = SurfaceWhite,
                    disabledContainerColor = Navy800,
                    disabledContentColor = SurfaceWhite
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 1.dp,
                    disabledElevation = 4.dp
                ),
                enabled = !isLoading && (if (isSignUp) agreeToTerms else true)
            ) {
                AnimatedContent(
                    targetState = isLoading,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.92f)) togetherWith
                        (fadeOut(animationSpec = tween(180)) + scaleOut(targetScale = 0.92f))
                    },
                    label = "btn_content_anim"
                ) { loading ->
                    if (loading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = MedOrange,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isSignUp) "Creating Account..." else "Signing in...",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = SurfaceWhite.copy(alpha = shimmerAlpha)
                            )
                        }
                    } else {
                        AnimatedContent(
                            targetState = isSignUp,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
                            },
                            label = "btn_text_anim"
                        ) { signUp ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (signUp) "Create Account" else "Login",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 5. Interactive Footer Morphing Toggle Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = isSignUp,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(250))
                    },
                    label = "footer_anim"
                ) { signUp ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (signUp) "Already have an account? " else "Don't have an account? ",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = if (signUp) "Log In" else "Sign Up",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800,
                            modifier = Modifier.clickable {
                                viewModel.resetError()
                                authMode = if (signUp) AuthMode.LOGIN else AuthMode.SIGN_UP
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // TERMS OF SERVICE & PRIVACY POLICY MODAL DIALOG
    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = MedicalBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Terms of Service & Privacy",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "MedRussia Admissions Portal — Terms of Service & Student Data Privacy Agreement:",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "1. Student Data Protection: All uploaded KYC scans, marksheets, and passport copies are encrypted and transmitted solely for official university admission invitation letters.",
                                fontSize = 11.5.sp,
                                color = Navy800,
                                lineHeight = 15.sp
                            )
                            Text(
                                text = "2. NMC Compliance: Medical university offerings conform to National Medical Commission guidelines (54 months + 12 months internship).",
                                fontSize = 11.5.sp,
                                color = Navy800,
                                lineHeight = 15.sp
                            )
                            Text(
                                text = "3. Direct Fee Guarantee: Tuition & hostel fees are directly payable to university official accounts with transparent invoicing.",
                                fontSize = 11.5.sp,
                                color = Navy800,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Text(
                        text = "By creating an account, you consent to receive admission updates and invitation letters via WhatsApp, SMS, and in-app notifications.",
                        fontSize = 11.sp,
                        color = TextMuted,
                        lineHeight = 15.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        agreeToTerms = true
                        showTermsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800)
                ) {
                    Text("Accept & Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
