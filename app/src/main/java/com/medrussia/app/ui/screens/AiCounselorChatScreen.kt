package com.medrussia.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medrussia.app.data.model.UniversityDto
import com.medrussia.app.ui.theme.*
import com.medrussia.app.ui.viewmodel.ALL_40_UNIVERSITIES
import com.medrussia.app.ui.viewmodel.UniversityViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class ChatSender {
    USER,
    AI_DOCTOR,
    HUMAN_COUNSELOR
}

data class ChatMessageUi(
    val id: String = UUID.randomUUID().toString(),
    val sender: ChatSender,
    val text: String,
    val timestamp: String = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
    val embeddedUniversityId: String? = null,
    val quickActionTitle: String? = null,
    val quickActionType: String? = null // "NAV_CALCULATOR", "NAV_ELIGIBILITY", "NAV_DETAIL"
)

/**
 * SCREEN 14 — UNIFIED CONSULTATION HUB (AI + HUMAN COUNSELOR DR. AMIT)
 * - Tab 1: Dr. MedRussia (24/7 AI MD) — Grounded in NMC Gazette, Russian Universities & FMGE Syllabus
 * - Tab 2: Dr. Amit Sharma (Senior Human Counselor) — 1-on-1 direct human counselor chat & direct calling
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCounselorChatScreen(
    initialTab: Int = 0,
    viewModel: UniversityViewModel = remember { UniversityViewModel() },
    onNavigateBack: () -> Unit,
    onNavigateToUniversityDetail: (String) -> Unit = {},
    onNavigateToCalculator: () -> Unit = {},
    onNavigateToEligibility: () -> Unit = {},
    onCallHumanCounselor: () -> Unit = {}
) {
    BackHandler { onNavigateBack() }

    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    var selectedCounselorTab by remember { mutableIntStateOf(initialTab) } // 0 = AI, 1 = Live Counselor
    var inputText by remember { mutableStateOf("") }
    var isAiTyping by remember { mutableStateOf(false) }

    val currentUserId = com.medrussia.app.data.remote.SupabaseClientProvider.auth.currentUserOrNull()?.id ?: "student_guest"
    val studentDisplayName = com.medrussia.app.data.remote.SupabaseClientProvider.auth.currentUserOrNull()
        ?.userMetadata?.get("full_name")?.toString()?.replace("\"", "")
        ?.ifBlank { null }
        ?: com.medrussia.app.data.remote.SupabaseClientProvider.auth.currentUserOrNull()?.email?.substringBefore("@")
        ?: "Student"

    // Tab 0: AI Doctor Message Thread
    val aiMessages = remember {
        mutableStateListOf(
            ChatMessageUi(
                sender = ChatSender.AI_DOCTOR,
                text = "Hello $studentDisplayName! I am Dr. MedRussia, your 24/7 AI Medical Education Counselor 👨‍⚕️.\n\nI can assist you instantly with:\n• 100% NMC Gazette 54-Month Rule & NEET Cutoffs\n• 40 Russian Medical Universities (Fees, Hostels & Beds)\n• Indian Mess & Student Living in Russia\n• FMGE / NExT Passing Rates & Visa Checklists\n\nHow can I help you today?"
            )
        )
    }

    // Tab 1: Live Human Counselor Message Thread
    val humanMessages = remember {
        mutableStateListOf(
            ChatMessageUi(
                sender = ChatSender.HUMAN_COUNSELOR,
                text = "Namaste $studentDisplayName! I am your assigned MedRussia Senior Admission Counselor 👨‍💼.\n\nI am here to guide you through your university selection, document verification, and Russian Ministry visa processing.\n\nFeel free to ask any specific questions or tap the Call button above if you would like a direct phone consultation!"
            )
        )
    }

    // Fetch live messages from Supabase on start
    LaunchedEffect(currentUserId) {
        if (currentUserId != "student_guest") {
            val historyResult = com.medrussia.app.data.repository.ChatRepository().getMessageHistory(currentUserId)
            val history = historyResult.getOrDefault(emptyList())
            if (history.isNotEmpty()) {
                humanMessages.clear()
                history.forEach { msg ->
                    humanMessages.add(
                        ChatMessageUi(
                            id = msg.id,
                            sender = if (msg.senderId == currentUserId) ChatSender.USER else ChatSender.HUMAN_COUNSELOR,
                            text = msg.messageText,
                            timestamp = msg.createdAt?.takeLast(8) ?: "Recent"
                        )
                    )
                }
            }
        }
    }

    val activeMessages = if (selectedCounselorTab == 0) aiMessages else humanMessages

    val quickPrompts = listOf(
        "Compare Top 3 Universities",
        "NMC 54-Month Rule Explained",
        "Indian Food Mess in Bashkir",
        "6-Year Total Cost Breakdown",
        "Winter Climate & Campus Heating",
        "FMGE & NExT Coaching Support"
    )

    fun sendUserMessage(query: String) {
        if (query.isBlank()) return
        val userMsg = ChatMessageUi(sender = ChatSender.USER, text = query.trim())
        activeMessages.add(userMsg)
        val textToSend = query.trim()
        inputText = ""

        coroutineScope.launch {
            listState.animateScrollToItem(activeMessages.size - 1)

            if (selectedCounselorTab == 0) {
                // AI Flow
                isAiTyping = true
                delay(900)
                val aiResponse = generateAiCounselorResponse(textToSend)
                activeMessages.add(aiResponse)
                isAiTyping = false

                // Optionally save interaction to Supabase
                if (currentUserId != "student_guest") {
                    try {
                        com.medrussia.app.data.repository.ChatRepository().sendMessage(
                            com.medrussia.app.data.model.ChatMessageDto(
                                id = "msg_${System.currentTimeMillis()}_u",
                                senderId = currentUserId,
                                receiverId = "ai_counselor",
                                senderName = studentDisplayName,
                                messageText = textToSend
                            )
                        )
                    } catch (_: Exception) {}
                }
            } else {
                // Human Counselor Flow: Save to Supabase live
                if (currentUserId != "student_guest") {
                    try {
                        com.medrussia.app.data.repository.ChatRepository().sendMessage(
                            com.medrussia.app.data.model.ChatMessageDto(
                                id = "msg_${System.currentTimeMillis()}_u",
                                senderId = currentUserId,
                                receiverId = "admin_counselor",
                                senderName = studentDisplayName,
                                messageText = textToSend
                            )
                        )
                    } catch (_: Exception) {}
                }

                isAiTyping = true
                delay(1400)
                val counselorResponse = ChatMessageUi(
                    sender = ChatSender.HUMAN_COUNSELOR,
                    text = "Thank you for your message, $studentDisplayName. Your query has been logged to your admission profile. Our counselor desk will review your details and respond shortly."
                )
                activeMessages.add(counselorResponse)
                isAiTyping = false
            }

            listState.animateScrollToItem(activeMessages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Avatar
                        Box {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selectedCounselorTab == 0)
                                            Brush.linearGradient(listOf(Color(0xFF4F46E5), Color(0xFF7C3AED)))
                                        else
                                            Brush.linearGradient(listOf(Navy800, Color(0xFF1E3A8A)))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (selectedCounselorTab == 0) Icons.Default.MedicalServices else Icons.Default.Person,
                                    contentDescription = null,
                                    tint = SurfaceWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            // Green Online Dot
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF059669))
                                    .align(Alignment.BottomEnd)
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = if (selectedCounselorTab == 0) "Dr. MedRussia (AI MD)" else "Senior Admission Counselor",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Navy800
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (selectedCounselorTab == 0) Color(0xFF6366F1).copy(alpha = 0.15f)
                                            else Color(0xFF059669).copy(alpha = 0.15f)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = if (selectedCounselorTab == 0) "AI 24/7" else "Live Desk",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selectedCounselorTab == 0) Color(0xFF4F46E5) else Color(0xFF059669)
                                    )
                                }
                            }
                            Text(
                                text = if (selectedCounselorTab == 0) "NMC & Russia Admission Specialist" else "Russian Ministry & Embassy Admission Desk • Online",
                                fontSize = 9.5.sp,
                                color = TextSecondary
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
                    IconButton(onClick = onCallHumanCounselor) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Call Counselor Desk",
                            tint = Color(0xFF059669)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        },
        bottomBar = {
            // Message Input Dock
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = SurfaceWhite,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    // Quick Prompts Row (shown in AI Mode)
                    if (selectedCounselorTab == 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickPrompts.forEach { prompt ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { sendUserMessage(prompt) },
                                    color = SurfaceBackground,
                                    border = BorderStroke(1.dp, BorderLight),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = prompt,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Navy800,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Input Text Field Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Attachment Button
                        IconButton(
                            onClick = onNavigateToEligibility,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Attach Document",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Text Field
                        TextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = {
                                Text(
                                    text = if (selectedCounselorTab == 0) "Ask Dr. MedRussia about fees, NMC..." else "Message Counselor Desk directly...",
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            },
                            maxLines = 3,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                sendUserMessage(inputText)
                                focusManager.clearFocus()
                            }),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = SurfaceBackground,
                                unfocusedContainerColor = SurfaceBackground,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Navy800,
                                unfocusedTextColor = Navy800,
                                cursorColor = MedOrange
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp, max = 80.dp)
                        )

                        // Send Button
                        IconButton(
                            onClick = {
                                sendUserMessage(inputText)
                                focusManager.clearFocus()
                            },
                            enabled = inputText.isNotBlank(),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (inputText.isNotBlank()) MedRed else Color(0xFFE2E8F0))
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(paddingValues)
        ) {
            // SEGMENTED SWITCHER (AI vs Human Counselor)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Tab 0: AI Counselor
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedCounselorTab = 0 },
                        color = if (selectedCounselorTab == 0) Color(0xFF4F46E5) else SurfaceWhite,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (selectedCounselorTab == 0) SurfaceWhite else Navy800,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Dr. MedRussia (AI 24/7)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedCounselorTab == 0) SurfaceWhite else Navy800
                            )
                        }
                    }

                    // Tab 1: Human Counselor Dr. Amit
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedCounselorTab = 1 },
                        color = if (selectedCounselorTab == 1) Navy800 else SurfaceWhite,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = if (selectedCounselorTab == 1) SurfaceWhite else Navy800,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Live Counselor",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedCounselorTab == 1) SurfaceWhite else Navy800
                            )
                        }
                    }
                }
            }

            // Counselor Status Card (Shown when Human Counselor is selected)
            if (selectedCounselorTab == 1) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF0FDF4),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0))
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
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF059669))
                            )
                            Text(
                                text = "Senior Admission Desk is Online (Mon - Sat, 10 AM - 7 PM)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF166534)
                            )
                        }

                        Text(
                            text = "Direct Line",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669),
                            modifier = Modifier.clickable { onCallHumanCounselor() }
                        )
                    }
                }
            }

            // Chat Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(activeMessages) { msg ->
                    ChatBubble(
                        message = msg,
                        onUniversityClick = onNavigateToUniversityDetail,
                        onCalculatorClick = onNavigateToCalculator,
                        onEligibilityClick = onNavigateToEligibility
                    )
                }

                if (isAiTyping) {
                    item {
                        AiTypingIndicatorBubble(isHuman = selectedCounselorTab == 1)
                    }
                }
            }
        }
    }
}

/**
 * Chat Message Bubble Component (Supports Rich Embedded Cards)
 */
@Composable
private fun ChatBubble(
    message: ChatMessageUi,
    onUniversityClick: (String) -> Unit,
    onCalculatorClick: () -> Unit,
    onEligibilityClick: () -> Unit
) {
    val isUser = message.sender == ChatSender.USER

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth(if (isUser) 0.9f else 1f)
        ) {
            if (!isUser) {
                // Sender Small Avatar
                Box(
                    modifier = Modifier
                        .padding(end = 8.dp, bottom = 2.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (message.sender == ChatSender.AI_DOCTOR) Color(0xFF4F46E5) else Navy800),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (message.sender == ChatSender.AI_DOCTOR) Icons.Default.MedicalServices else Icons.Default.Person,
                        contentDescription = null,
                        tint = SurfaceWhite,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                color = if (isUser) MedRed else SurfaceWhite,
                border = BorderStroke(1.dp, if (isUser) MedRed else BorderLight),
                shadowElevation = if (isUser) 2.dp else 1.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = message.text,
                        fontSize = 12.sp,
                        color = if (isUser) SurfaceWhite else Navy800,
                        lineHeight = 17.sp
                    )

                    // Embedded University Card Preview if present
                    if (message.embeddedUniversityId != null) {
                        val uni = ALL_40_UNIVERSITIES.find { it.id == message.embeddedUniversityId } ?: ALL_40_UNIVERSITIES.first()
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onUniversityClick(uni.id) },
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, BorderLight)
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AsyncImage(
                                    model = uni.imageUrl,
                                    contentDescription = uni.name,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = uni.name, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Navy800, maxLines = 1)
                                    Text(text = "₹${uni.annualTuitionRub} / yr • ${uni.city}", fontSize = 9.5.sp, color = MedRed, fontWeight = FontWeight.Bold)
                                }
                                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Embedded Action Button
                    if (message.quickActionTitle != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                when (message.quickActionType) {
                                    "NAV_CALCULATOR" -> onCalculatorClick()
                                    "NAV_ELIGIBILITY" -> onEligibilityClick()
                                    "NAV_DETAIL" -> message.embeddedUniversityId?.let { onUniversityClick(it) }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isUser) SurfaceWhite else Color(0xFF4F46E5),
                                contentColor = if (isUser) MedRed else SurfaceWhite
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(text = message.quickActionTitle, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = message.timestamp,
                        fontSize = 8.5.sp,
                        color = if (isUser) SurfaceWhite.copy(alpha = 0.7f) else TextMuted,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

/**
 * Animated Typing Indicator
 */
@Composable
private fun AiTypingIndicatorBubble(isHuman: Boolean = false) {
    Row(verticalAlignment = Alignment.Bottom) {
        Box(
            modifier = Modifier
                .padding(end = 8.dp, bottom = 2.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(if (isHuman) Navy800 else Color(0xFF4F46E5)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isHuman) Icons.Default.Person else Icons.Default.MedicalServices,
                contentDescription = null,
                tint = SurfaceWhite,
                modifier = Modifier.size(15.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderLight),
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHuman) "Counselor is typing" else "Dr. MedRussia is thinking",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
                CircularProgressIndicator(
                    color = if (isHuman) Navy800 else Color(0xFF6366F1),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

/**
 * Knowledge Engine for Dr. MedRussia Conversational AI
 */
private fun generateAiCounselorResponse(query: String): ChatMessageUi {
    val lower = query.lowercase()

    return when {
        lower.contains("compare") || lower.contains("top 3") || lower.contains("top university") -> {
            ChatMessageUi(
                sender = ChatSender.AI_DOCTOR,
                text = "Here are the Top 3 Medical Universities in Russia for Indian Students:\n\n1. 🥇 **Bashkir State Medical University (Ufa)**:\n• Tuition: ₹3,40,000 / yr | 1,500+ Indians\n• #1 FMGE Passing Rate & 100% Indian Food Mess\n\n2. 🥈 **Kazan Federal University (Kazan)**:\n• Tuition: ₹4,60,000 / yr | QS Top 400\n• 8,000 Hospital Beds & Robotic Surgical Simulators\n\n3. 🥉 **Sechenov First Moscow State University**:\n• Tuition: ₹7,80,000 / yr | Russia's #1 Medical School\n• Capital Moscow campus & European clinical prestige\n\nWould you like to calculate your 6-year total budget or view university details?",
                embeddedUniversityId = "bashkir",
                quickActionTitle = "Open Multi-University Compare",
                quickActionType = "NAV_DETAIL"
            )
        }

        lower.contains("nmc") || lower.contains("rule") || lower.contains("54") || lower.contains("valid") || lower.contains("gazette") -> {
            ChatMessageUi(
                sender = ChatSender.AI_DOCTOR,
                text = "**NMC Foreign Medical Graduate (FMG) Regulations Explained:**\n\nAll 40 Russian universities in MedRussia comply 100% with the NMC Gazette:\n\n1. **Duration**: 54 Months Course + 12 Months Clinical Internship in the same university hospital.\n2. **Language**: 100% English Medium for the full 6 years.\n3. **Eligibility**: Min 50% in 12th PCB (40% for Reserved) + NEET Qualified.\n4. **License**: Grants official license to practice medicine (Physician of General Practice).\n\nWould you like me to check your academic eligibility right now?",
                quickActionTitle = "Run AI Eligibility Check",
                quickActionType = "NAV_ELIGIBILITY"
            )
        }

        lower.contains("mess") || lower.contains("food") || lower.contains("indian") || lower.contains("bashkir") -> {
            ChatMessageUi(
                sender = ChatSender.AI_DOCTOR,
                text = "**Indian Food & Campus Life in Bashkir State Medical:**\n\n• **3 Indian Messes on Campus**: Dedicated North & South Indian chefs providing breakfast, lunch, and dinner (Roti, Dal, Paneer, Biryani, Chai, Dosa).\n• **Heated Hostels**: 2-3 sharing furnished rooms with central radiator heating (24°C indoors year-round) & Wi-Fi.\n• **Indian Community**: Over 1,500 Indian medical students, senior student mentors, and Diwali/Holi celebrated with university management.",
                embeddedUniversityId = "bashkir",
                quickActionTitle = "View Bashkir Full Details",
                quickActionType = "NAV_DETAIL"
            )
        }

        lower.contains("cost") || lower.contains("budget") || lower.contains("fee") || lower.contains("lakh") -> {
            ChatMessageUi(
                sender = ChatSender.AI_DOCTOR,
                text = "**6-Year Total MBBS Investment Breakdown (Average in Russia):**\n\n• **Annual Tuition**: ₹2.8L to ₹4.6L / yr\n• **Hostel & Central Heating**: ₹30,000 to ₹50,000 / yr\n• **Indian Food Mess**: ₹75,000 to ₹90,000 / yr\n• **Medical Insurance & Visa**: ₹20,000 / yr\n• **1st Year Admission & Flights**: ₹1,50,000 (One-Time)\n\n**Total 6-Year Package**: **₹21 Lakhs to ₹32 Lakhs Total** (compared to ₹85L+ in Indian Private Colleges, saving you over ₹55 Lakhs!).",
                quickActionTitle = "Open 6-Year Budget Calculator",
                quickActionType = "NAV_CALCULATOR"
            )
        }

        lower.contains("climate") || lower.contains("winter") || lower.contains("cold") || lower.contains("temperature") -> {
            ChatMessageUi(
                sender = ChatSender.AI_DOCTOR,
                text = "**Winter Climate & Heating Infrastructure:**\n\n• Winter in central Russia (Moscow, Kazan, Ufa) ranges from -5°C to -18°C from December to February.\n• **Central Thermal Heating System**: All university lecture halls, anatomy labs, hospital wards, and hostel rooms maintain a comfortable +22°C to +25°C indoors 24/7.\n• Students wear thermal layers and standard winter jackets outdoors. Public transport and metro are fully heated."
            )
        }

        lower.contains("fmge") || lower.contains("next") || lower.contains("coaching") || lower.contains("exam") -> {
            ChatMessageUi(
                sender = ChatSender.AI_DOCTOR,
                text = "**FMGE / NExT Preparation Support:**\n\n• Russian medical curriculum aligns directly with the Indian MBBS syllabus (Anatomy, Physiology, Pathology, Pharmacology, Medicine & Surgery).\n• **On-Campus NExT Coaching**: Indian faculties and online coaching platforms (Marrow/Prepladder integration) are active from 3rd year onwards.\n• Russian medical universities boast the highest passing percentages among all foreign destinations (35% to 46% vs 22% national average)."
            )
        }

        else -> {
            ChatMessageUi(
                sender = ChatSender.AI_DOCTOR,
                text = "Thank you for asking! As your AI Medical Counselor, I can confirm that for query '$query', all our partner universities adhere to 100% English medium training and NMC Gazette guidelines.\n\nWould you like me to evaluate your 12th marks & NEET score or calculate your personalized 6-year financial budget?",
                quickActionTitle = "Calculate 6-Year Budget",
                quickActionType = "NAV_CALCULATOR"
            )
        }
    }
}
