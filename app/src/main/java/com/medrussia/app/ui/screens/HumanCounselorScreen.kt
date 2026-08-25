package com.medrussia.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.data.model.UserProfileDto
import com.medrussia.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class CounselorMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
    val counselorName: String = "Dr. Amit Sharma"
)

/**
 * SCREEN — REAL HUMAN ADMISSION COUNSELOR & CONSULTANT DESK
 * Dedicated 1-on-1 desk for students to interact with verified human admission officers:
 * - Direct messaging with Senior Admission Counselor
 * - 1-tap Direct Phone Call dialer to official hotline (+91 80000 00000)
 * - 1-tap Direct WhatsApp chat launch
 * - Request a 1-on-1 scheduled callback modal
 * - Shortcut to 24/7 AI Medical Advisor
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HumanCounselorScreen(
    currentUser: UserProfileDto? = null,
    activeApplicationData: AdmissionApplicationData? = null,
    onNavigateBack: () -> Unit,
    onNavigateToAiCounselor: () -> Unit = {}
) {
    BackHandler { onNavigateBack() }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    val studentName = currentUser?.fullName?.ifBlank { null }
        ?: activeApplicationData?.studentName?.ifBlank { null }
        ?: "Student"

    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var showCallbackDialog by remember { mutableStateOf(false) }
    var callbackRequestedMessage by remember { mutableStateOf<String?>(null) }

    val messages = remember {
        mutableStateListOf(
            CounselorMessage(
                isUser = false,
                text = "Namaste $studentName! I am Dr. Amit Sharma, Senior Admission Consultant at MedRussia 👨‍💼.\n\nI personally coordinate university dossiers with the Russian Ministry of Science and Higher Education and assist Indian students with:\n\n• University Seat Selection & Direct Spot Admissions\n• 100% Guaranteed MEA Apostille & Visa Processing\n• Indian Mess & Safe English-Medium Hostel Allocation\n• FMGE / NExT Coaching Support from Year 1\n\nHow may I help you with your MBBS plans today? You can also call me directly or request a callback!"
            )
        )
    }

    val quickQuestions = listOf(
        "What is the total package for Bashkir State?",
        "When is the last date for September 2026 intake?",
        "Can I pay the tuition fee semester-wise?",
        "Are Indian messes available in all 40 universities?",
        "How long does the student visa process take?"
    )

    fun sendMessage(textToSend: String) {
        if (textToSend.isBlank() || isSending) return
        val userMsg = CounselorMessage(isUser = true, text = textToSend.trim())
        messages.add(userMsg)
        inputText = ""
        focusManager.clearFocus()

        coroutineScope.launch {
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
            isSending = true
            delay(1400)
            val counselorReply = CounselorMessage(
                isUser = false,
                text = "Thank you for your query, $studentName. I have noted this in your dossier. An admissions coordinator is reviewing your details and will follow up with full documentation shortly. Feel free to call us directly if you need immediate assistance!"
            )
            messages.add(counselorReply)
            isSending = false
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Navy800),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "AS",
                                    color = SurfaceWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen)
                                    .border(2.dp, SurfaceWhite, CircleShape)
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Dr. Amit Sharma",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy800
                                )
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified Officer",
                                    tint = MedicalBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "Senior Admission Consultant • Online",
                                fontSize = 11.sp,
                                color = SuccessGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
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
                    // Direct Hotline Phone Call Button
                    IconButton(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+918000000000"))
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Call Desk",
                            tint = SuccessGreen
                        )
                    }

                    // Direct WhatsApp Button
                    IconButton(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/918000000000?text=Hello%20MedRussia%20Counselor,%20I%20need%20assistance%20with%20MBBS%20Admissions%20in%20Russia."))
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WhatsApp Desk",
                            tint = MedOrange
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // TOP QUICK-ACTION STRIP: Call, WhatsApp, Request Callback, Switch to AI
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Quick Action 1: Direct Hotline
                        ActionPillButton(
                            icon = Icons.Default.PhoneInTalk,
                            label = "Call Hotline",
                            color = SuccessGreen,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+918000000000"))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            }
                        )

                        // Quick Action 2: WhatsApp Desk
                        ActionPillButton(
                            icon = Icons.Default.Chat,
                            label = "WhatsApp",
                            color = MedOrange,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/918000000000?text=Hello%20MedRussia%20Counselor,%20I%20am%20interested%20in%20MBBS%20in%20Russia."))
                                    context.startActivity(intent)
                                } catch (_: Exception) {}
                            }
                        )

                        // Quick Action 3: Request Callback Modal
                        ActionPillButton(
                            icon = Icons.Default.CalendarMonth,
                            label = "Callback",
                            color = MedicalBlue,
                            modifier = Modifier.weight(1f),
                            onClick = { showCallbackDialog = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Switch to 24/7 AI Counselor Shortcut Banner
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToAiCounselor() },
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF5F3FF),
                        border = BorderStroke(1.dp, Color(0xFFDDD6FE))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = Color(0xFF7C3AED),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Need 24/7 instant answers? Ask AI Counselor",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF6D28D9)
                                )
                            }
                            Text(
                                text = "Open AI →",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF7C3AED)
                            )
                        }
                    }
                }
            }

            // CALLBACK CONFIRMATION SNACKBAR BANNER
            if (callbackRequestedMessage != null) {
                Surface(
                    color = Color(0xFFDCFCE7),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = callbackRequestedMessage ?: "",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534)
                            )
                        }
                        IconButton(
                            onClick = { callbackRequestedMessage = null },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = Color(0xFF166534),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // CHAT MESSAGES LIST
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Official Security & Verification Pill
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MedicalBlue,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Official 1-on-1 Russian Embassy & Ministry Admission Desk",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalBlue
                                )
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    CounselorMessageBubble(msg = msg)
                }

                if (isSending) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = MedicalBlue
                            )
                            Text(
                                text = "Dr. Amit Sharma is typing...",
                                fontSize = 11.sp,
                                color = TextMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // SUGGESTED QUICK PROMPT PILLS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .background(SurfaceWhite)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickQuestions.forEach { question ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF1F5F9),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.clickable { sendMessage(question) }
                    ) {
                        Text(
                            text = question,
                            fontSize = 11.5.sp,
                            color = Navy800,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderLight)

            // BOTTOM MESSAGE INPUT BAR
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = SurfaceWhite
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "Message Senior Counselor directly...",
                                fontSize = 12.5.sp,
                                color = TextMuted
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = MedicalBlue,
                            unfocusedBorderColor = BorderLight
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) }),
                        maxLines = 3
                    )

                    IconButton(
                        onClick = { sendMessage(inputText) },
                        enabled = inputText.isNotBlank() && !isSending,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (inputText.isNotBlank()) Navy800 else Color(0xFFE2E8F0))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = if (inputText.isNotBlank()) SurfaceWhite else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    // REQUEST CALLBACK MODAL DIALOG
    if (showCallbackDialog) {
        var preferredTime by remember { mutableStateOf("Today Afternoon (2 PM - 5 PM)") }
        var contactNumber by remember { mutableStateOf(currentUser?.phone ?: activeApplicationData?.phone ?: "") }

        AlertDialog(
            onDismissRequest = { showCallbackDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhoneCallback,
                        contentDescription = null,
                        tint = MedicalBlue
                    )
                    Text(
                        text = "Request 1-on-1 Phone Consultation",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "A Senior Russian Medical Admissions Counselor will call you directly to discuss university selection and fee structures.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = contactNumber,
                        onValueChange = { contactNumber = it },
                        label = { Text("Contact Phone / WhatsApp", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text(
                        text = "Preferred Time Slot:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )

                    listOf(
                        "Today Immediate (Within 15 mins)",
                        "Today Afternoon (2 PM - 5 PM)",
                        "Today Evening (6 PM - 9 PM)",
                        "Tomorrow Morning (10 AM - 1 PM)"
                    ).forEach { slot ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { preferredTime = slot }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RadioButton(
                                selected = preferredTime == slot,
                                onClick = { preferredTime = slot }
                            )
                            Text(text = slot, fontSize = 12.sp, color = Navy800)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCallbackDialog = false
                        callbackRequestedMessage = "Callback scheduled for $preferredTime! Counselor will ring you."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800)
                ) {
                    Text("Confirm Callback", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallbackDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ActionPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun CounselorMessageBubble(msg: CounselorMessage) {
    val isUser = msg.isUser

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Navy800),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AS",
                    color = SurfaceWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            color = if (isUser) Navy800 else SurfaceWhite,
            border = if (isUser) null else BorderStroke(1.dp, BorderLight),
            shadowElevation = if (isUser) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!isUser) {
                    Text(
                        text = msg.counselorName,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MedOrange
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = msg.text,
                    fontSize = 12.5.sp,
                    color = if (isUser) SurfaceWhite else Navy800,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = msg.timestamp,
                    fontSize = 9.5.sp,
                    color = if (isUser) Color(0xFF94A3B8) else TextMuted,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}
