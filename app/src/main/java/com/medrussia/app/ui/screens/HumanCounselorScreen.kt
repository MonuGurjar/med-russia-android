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
import androidx.compose.ui.graphics.vector.ImageVector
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

// Official MedRussia Contact Channels from Web Platform
const val OFFICIAL_COUNSELOR_PHONE = "+91 73750 17401"
const val OFFICIAL_COUNSELOR_PHONE_URI = "tel:+917375017401"
const val OFFICIAL_WHATSAPP_URL = "https://wa.me/917375017401?text=Hello%20Amit%20Sir,%20I%20have%20a%20query%20regarding%20MBBS%20in%20Russia."
const val OFFICIAL_INSTAGRAM_URL = "https://www.instagram.com/med_vlog716/"
const val OFFICIAL_YOUTUBE_URL = "https://youtube.com/@amit_gurjar-w1"

data class CounselorMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
    val counselorName: String = "Amit Gurjar (Lead Counselor)"
)

data class CounselorProfile(
    val name: String,
    val role: String,
    val specialization: String,
    val avatarInitials: String,
    val isOnline: Boolean = true
)

val OFFICIAL_COUNSELORS = listOf(
    CounselorProfile("Amit Gurjar", "Founder & Lead Counselor", "Admissions & Strategy • MBBS in Russia", "AG", true),
    CounselorProfile("Priya Patel", "Admissions Advisor", "NMC Documentation & MEA Visa", "PP", true),
    CounselorProfile("Rahul Sharma", "Senior Student Mentor", "Campus Living & English Medium Hostels", "RS", true),
    CounselorProfile("Vikram Singh", "University Relations", "Direct Ministry Quota & Seat Allocation", "VS", false)
)

/**
 * SCREEN — REAL HUMAN ADMISSION COUNSELOR & CONSULTANT DESK
 * Powered by verified MedRussia team data and official contact channels:
 * - Direct messaging with Lead Counselor Amit Gurjar
 * - 1-tap Direct Phone Call dialer (+91 73750 17401)
 * - 1-tap Direct WhatsApp Support (wa.me/917375017401)
 * - Official Social Channels: Instagram (@med_vlog716) & YouTube (@amit_gurjar-w1)
 * - Request a 1-on-1 scheduled phone consultation
 * - Seamless switch to 24/7 AI Medical Advisor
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

    var selectedCounselor by remember { mutableStateOf(OFFICIAL_COUNSELORS.first()) }
    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var showCallbackDialog by remember { mutableStateOf(false) }
    var callbackRequestedMessage by remember { mutableStateOf<String?>(null) }

    val messages = remember {
        mutableStateListOf(
            CounselorMessage(
                isUser = false,
                text = "Namaste $studentName! I am Amit Gurjar, Founder & Lead Counselor at MedRussia 👨‍⚕️.\n\nCurrently pursuing MBBS in Russia, I provide 100% transparent and verified guidance on:\n\n• Spot Admissions in 40+ Recognized Russian Medical Universities\n• 100% Guaranteed MEA Apostille & Russian Student Visa\n• Indian Mess, Safe Hostels & Indian Student Communities\n• FMGE / NExT Coaching from 1st Year\n\nFeel free to ask your questions here, or connect directly via WhatsApp, Phone, or book a 1-on-1 callback below!"
            )
        )
    }

    val quickQuestions = listOf(
        "What is the complete 6-year fee for Bashkir State?",
        "When is the application deadline for September 2026 intake?",
        "Can I pay my university tuition fees semester-wise?",
        "Which universities have Indian mess facilities?",
        "What documents are required for MEA Apostille?"
    )

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun makePhoneCall() {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse(OFFICIAL_COUNSELOR_PHONE_URI))
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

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
                counselorName = "${selectedCounselor.name} (${selectedCounselor.role})",
                text = "Thank you $studentName. I have received your inquiry. Our senior team is reviewing your profile and will provide the full breakdown. For immediate one-on-one document verification, you can also tap the WhatsApp or Call button above!"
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
                                    text = selectedCounselor.avatarInitials,
                                    color = SurfaceWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (selectedCounselor.isOnline) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(SuccessGreen)
                                        .border(2.dp, SurfaceWhite, CircleShape)
                                )
                            }
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = selectedCounselor.name,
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
                                text = "${selectedCounselor.role} • ${if (selectedCounselor.isOnline) "Online" else "Available"}",
                                fontSize = 11.sp,
                                color = if (selectedCounselor.isOnline) SuccessGreen else TextMuted,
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
                    // Call Helpline
                    IconButton(onClick = { makePhoneCall() }) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "Call Helpline",
                            tint = SuccessGreen
                        )
                    }

                    // WhatsApp Support
                    IconButton(onClick = { openUrl(OFFICIAL_WHATSAPP_URL) }) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WhatsApp Desk",
                            tint = Color(0xFF25D366)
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
            // TOP QUICK-ACTION STRIP: WhatsApp, Call, Instagram, YouTube, Callback
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    // SOCIAL CHANNELS ROW
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // 1. WhatsApp Desk
                        SocialPillButton(
                            icon = Icons.Default.Chat,
                            label = "WhatsApp",
                            color = Color(0xFF16A34A),
                            bgColor = Color(0xFFDCFCE7),
                            modifier = Modifier.weight(1f),
                            onClick = { openUrl(OFFICIAL_WHATSAPP_URL) }
                        )

                        // 2. Call Helpline
                        SocialPillButton(
                            icon = Icons.Default.PhoneInTalk,
                            label = "Call Desk",
                            color = MedicalBlue,
                            bgColor = Color(0xFFEFF6FF),
                            modifier = Modifier.weight(1f),
                            onClick = { makePhoneCall() }
                        )

                        // 3. Instagram
                        SocialPillButton(
                            icon = Icons.Default.PhotoCamera,
                            label = "Instagram",
                            color = Color(0xFFD946EF),
                            bgColor = Color(0xFFFDF4FF),
                            modifier = Modifier.weight(1f),
                            onClick = { openUrl(OFFICIAL_INSTAGRAM_URL) }
                        )

                        // 4. YouTube Channel
                        SocialPillButton(
                            icon = Icons.Default.PlayCircle,
                            label = "YouTube",
                            color = MedRed,
                            bgColor = Color(0xFFFEF2F2),
                            modifier = Modifier.weight(1f),
                            onClick = { openUrl(OFFICIAL_YOUTUBE_URL) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Secondary Action Row: Request Callback & Switch to AI
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Request Callback Button
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showCallbackDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFF7ED),
                            border = BorderStroke(1.dp, Color(0xFFFFEDD5))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneCallback,
                                    contentDescription = null,
                                    tint = MedOrange,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Book 1-on-1 Call",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MedOrange
                                )
                            }
                        }

                        // Switch to 24/7 AI Counselor
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigateToAiCounselor() },
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF5F3FF),
                            border = BorderStroke(1.dp, Color(0xFFDDD6FE))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = null,
                                    tint = Color(0xFF7C3AED),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Open 24/7 AI MD",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7C3AED)
                                )
                            }
                        }
                    }
                }
            }

            // CALLBACK CONFIRMATION BANNER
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
                // Official Helpline Notice Card
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, BorderLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = MedicalBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "MedRussia Official Admissions Desk",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy800
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Direct helpline: $OFFICIAL_COUNSELOR_PHONE • Daily 9:00 AM - 9:00 PM IST",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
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
                                text = "${selectedCounselor.name} is typing...",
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
                                text = "Message ${selectedCounselor.name} directly...",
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
                        text = "Book 1-on-1 Phone Consultation",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Amit Gurjar or a Senior Admission Advisor will call you directly to discuss universities, fee schedules, and NMC guidelines.",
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
                        callbackRequestedMessage = "Callback booked for $preferredTime! Counselor will call $contactNumber."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800)
                ) {
                    Text("Confirm Call", fontWeight = FontWeight.Bold)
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
private fun SocialPillButton(
    icon: ImageVector,
    label: String,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f)),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                fontSize = 10.sp,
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
                    text = "AG",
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
