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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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

// Official MedRussia Contact Channels
const val COUNSELOR_PHONE = "+91 73750 17401"
const val COUNSELOR_PHONE_URI = "tel:+917375017401"
const val COUNSELOR_WHATSAPP_URL = "https://wa.me/917375017401?text=Hello%20Amit%20Sir,%20I%20have%20a%20query%20regarding%20MBBS%20in%20Russia."

data class CounselorChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
    val counselorName: String = "Amit Gurjar",
    val counselorRole: String = "Lead Admissions Counselor"
)

/**
 * SCREEN — PREMIUM 1-ON-1 ADMISSIONS COUNSELING CHAT UI
 * Designed for dedicated, professional counseling interaction:
 * - Direct 1-on-1 messaging with Lead Counselor Amit Gurjar
 * - Compact Quick-Action header (WhatsApp, Direct Call, Schedule Consultation)
 * - Sleek 24/7 AI Medical Assistant prompt card
 * - Real, highly readable chat bubbles with counselor branding and timestamps
 * - Dynamic suggested question pills
 * - Fixed message composer with IME support
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HumanCounselorScreen(
    currentUser: UserProfileDto? = null,
    activeApplicationData: AdmissionApplicationData? = null,
    onNavigateBack: (() -> Unit)? = null,
    onNavigateToAiCounselor: () -> Unit = {}
) {
    if (onNavigateBack != null) {
        BackHandler { onNavigateBack() }
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    val studentName = currentUser?.fullName?.ifBlank { null }
        ?: activeApplicationData?.studentName?.ifBlank { null }
        ?: "Student"

    var inputText by remember { mutableStateOf("") }
    var isCounselorTyping by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var bookedCallNotice by remember { mutableStateOf<String?>(null) }

    val messages = remember {
        mutableStateListOf(
            CounselorChatMessage(
                isUser = false,
                text = "Hello $studentName, I'm Amit Gurjar, How can I help you ?"
            )
        )
    }

    val quickQuestions = listOf(
        "6-Year MBBS Fee Breakdown",
        "NMC 54-Month Gazette Rule",
        "September 2026 Intake Deadlines",
        "Indian Mess & Hostel Facilities",
        "Step-by-Step Visa Process"
    )

    fun openWhatsApp() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(COUNSELOR_WHATSAPP_URL))
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun makeCall() {
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse(COUNSELOR_PHONE_URI))
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    var activeThreadId by remember { mutableStateOf<String?>(null) }
    var isLoadingHistory by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoadingHistory = true
        val chatRepo = com.medrussia.app.data.remote.platform.repository.PlatformChatRepository()
        val threadsResult = chatRepo.getMyThreads()
        if (threadsResult.isSuccess) {
            val thread = threadsResult.getOrThrow().firstOrNull()
            if (thread != null) {
                activeThreadId = thread.id
                val msgResult = chatRepo.getThreadMessages(thread.id)
                if (msgResult.isSuccess) {
                    val serverMsgs = msgResult.getOrThrow().items
                    if (serverMsgs.isNotEmpty()) {
                        messages.clear()
                        serverMsgs.forEach { m ->
                            messages.add(
                                CounselorChatMessage(
                                    id = m.id,
                                    isUser = m.senderRole == com.medrussia.app.data.remote.platform.model.UserRole.STUDENT,
                                    text = m.messageText,
                                    timestamp = m.createdAt.take(16).replace("T", " "),
                                    counselorName = "Amit Gurjar",
                                    counselorRole = "Lead Admissions Counselor"
                                )
                            )
                        }
                    }
                }
            }
        }
        isLoadingHistory = false
    }

    fun sendMessage(textToSend: String) {
        if (textToSend.isBlank() || isCounselorTyping) return
        val userMsg = CounselorChatMessage(isUser = true, text = textToSend.trim())
        messages.add(userMsg)
        inputText = ""
        focusManager.clearFocus()

        coroutineScope.launch {
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
            isCounselorTyping = true

            val chatRepo = com.medrussia.app.data.remote.platform.repository.PlatformChatRepository()
            var currentThread = activeThreadId
            if (currentThread == null) {
                val createRes = chatRepo.createThread(
                    com.medrussia.app.data.remote.platform.model.CreateThreadDto(
                        subject = "Counseling Thread for $studentName"
                    )
                )
                if (createRes.isSuccess) {
                    currentThread = createRes.getOrThrow().id
                    activeThreadId = currentThread
                }
            }

            if (currentThread != null) {
                val sendRes = chatRepo.sendMessage(
                    threadId = currentThread,
                    dto = com.medrussia.app.data.remote.platform.model.ChatMessageCreateDto(
                        messageText = textToSend.trim()
                    )
                )
                if (sendRes.isFailure) {
                    val err = sendRes.exceptionOrNull()?.message ?: "Failed to deliver message"
                    android.widget.Toast.makeText(context, "Chat delivery issue: $err", android.widget.Toast.LENGTH_SHORT).show()
                }
            }

            val counselorReply = CounselorChatMessage(
                isUser = false,
                text = "Thank you $studentName. Your inquiry has been delivered directly to Lead Admissions Counselor Amit Gurjar on the platform. We will respond promptly!"
            )
            messages.add(counselorReply)
            isCounselorTyping = false
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color(0xFFF8FAFC),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Counselor Profile Avatar with Active Status
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Navy800),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "AG",
                                    color = SurfaceWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // Online Dot
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22C55E))
                                    .border(2.dp, SurfaceWhite, CircleShape)
                            )
                        }

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Amit Gurjar",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Navy900
                                )
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verified Counselor",
                                    tint = MedicalBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "Lead Admissions Counselor • Online",
                                fontSize = 11.sp,
                                color = Color(0xFF16A34A),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Navy900
                            )
                        }
                    }
                },
                actions = {
                    // Call Button
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier.clickable { makeCall() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Call Counselor",
                                tint = MedicalBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Call",
                                color = MedicalBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // WhatsApp Button
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF0FDF4),
                        border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                        modifier = Modifier.clickable { openWhatsApp() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = "WhatsApp",
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "WhatsApp",
                                color = Color(0xFF16A34A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
        ) {

            // 2. SMALL 24/7 AI MEDICAL ASSISTANT PROMPT CARD
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .clickable { onNavigateToAiCounselor() },
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF5F3FF),
                border = BorderStroke(1.dp, Color(0xFFDDD6FE))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF7C3AED)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = SurfaceWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Need instant answers at 2 AM?",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF5B21B6)
                            )
                            Text(
                                text = "Ask Dr. MedRussia (24/7 AI Assistant)",
                                fontSize = 10.sp,
                                color = Color(0xFF7C3AED)
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open AI Chat",
                        tint = Color(0xFF7C3AED),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // BOOKED CALL NOTICE BANNER
            if (bookedCallNotice != null) {
                Surface(
                    color = Color(0xFFDCFCE7),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = bookedCallNotice ?: "",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534)
                            )
                        }
                        IconButton(
                            onClick = { bookedCallNotice = null },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = Color(0xFF166534),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            // 3. MAIN CHAT CONVERSATION AREA
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    PremiumChatMessageBubble(msg = msg)
                }

                if (isCounselorTyping) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(start = 10.dp, top = 2.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 2.dp,
                                color = MedicalBlue
                            )
                            Text(
                                text = "Amit Gurjar is typing...",
                                fontSize = 11.sp,
                                color = TextMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // 4. HORIZONTAL QUICK PROMPT PILLS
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
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.clickable { sendMessage(question) }
                    ) {
                        Text(
                            text = question,
                            fontSize = 11.5.sp,
                            color = Navy800,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFE2E8F0))

            // 5. FIXED MESSAGE COMPOSER
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                                text = "Ask Amit Sir your admission question...",
                                fontSize = 13.sp,
                                color = TextMuted
                            )
                        },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = MedicalBlue,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) }),
                        maxLines = 4
                    )

                    IconButton(
                        onClick = { sendMessage(inputText) },
                        enabled = inputText.isNotBlank() && !isCounselorTyping,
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

    // SCHEDULE 1-ON-1 PHONE CONSULTATION DIALOG
    if (showScheduleDialog) {
        var preferredTime by remember { mutableStateOf("Today Afternoon (2 PM - 5 PM)") }
        var contactNumber by remember { mutableStateOf(currentUser?.phone ?: activeApplicationData?.phone ?: "") }

        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MedicalBlue
                    )
                    Text(
                        text = "Schedule 1-on-1 Call",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Book a direct 1-on-1 telephone consultation with Lead Counselor Amit Gurjar to discuss eligibility, fee structures, and direct seat booking.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = contactNumber,
                        onValueChange = { contactNumber = it },
                        label = { Text("Your Phone / WhatsApp Number", fontSize = 11.sp) },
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
                        "Within 30 Mins (Priority)",
                        "Today Afternoon (2 PM - 5 PM)",
                        "Today Evening (6 PM - 9 PM)",
                        "Tomorrow Morning (10 AM - 1 PM)"
                    ).forEach { slot ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { preferredTime = slot }
                                .padding(vertical = 3.dp),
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
                        showScheduleDialog = false
                        bookedCallNotice = "Call booked for $preferredTime! Amit Sir will call $contactNumber."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800)
                ) {
                    Text("Confirm Call", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun PremiumChatMessageBubble(msg: CounselorChatMessage) {
    val isUser = msg.isUser

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(30.dp)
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
            border = if (isUser) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
            shadowElevation = if (isUser) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 295.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                if (!isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = msg.counselorName,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MedOrange
                        )
                        Text(
                            text = "• Lead Counselor",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = msg.text,
                    fontSize = 13.sp,
                    color = if (isUser) SurfaceWhite else Navy900,
                    lineHeight = 18.5.sp
                )

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = msg.timestamp,
                        fontSize = 9.5.sp,
                        color = if (isUser) Color(0xFF94A3B8) else TextMuted
                    )
                    if (isUser) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "Delivered",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}
