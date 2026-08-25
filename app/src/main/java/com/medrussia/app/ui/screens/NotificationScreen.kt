package com.medrussia.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medrussia.app.ui.theme.*

enum class NotificationCategory {
    ALL, ADMISSIONS, DOCUMENTS, COUNSELOR
}

data class InAppNotification(
    val id: String,
    val category: NotificationCategory,
    val title: String,
    val description: String,
    val timestamp: String,
    val isRead: Boolean,
    val icon: ImageVector,
    val iconTint: Color,
    val iconBg: Color,
    val actionLabel: String? = null,
    val actionType: String? = null // "TRACKER", "VAULT", "CHAT", "ELIGIBILITY"
)

val INITIAL_NOTIFICATIONS = listOf(
    InAppNotification(
        id = "notif_1",
        category = NotificationCategory.ADMISSIONS,
        title = "Official Admission Letter Issued! 🎉",
        description = "Bashkir State Medical University has issued your provisional admission letter. You can now download it in the tracker.",
        timestamp = "25 mins ago",
        isRead = false,
        icon = Icons.Default.CheckCircle,
        iconTint = SuccessGreen,
        iconBg = Color(0xFFDCFCE7),
        actionLabel = "View Live Tracker →",
        actionType = "TRACKER"
    ),
    InAppNotification(
        id = "notif_2",
        category = NotificationCategory.COUNSELOR,
        title = "New Reply from Dr. Amit (Senior Counselor)",
        description = "Your visa invitation dossier has been submitted to the Russian Ministry of Science and Higher Education.",
        timestamp = "2 hours ago",
        isRead = false,
        icon = Icons.Default.ChatBubble,
        iconTint = MedicalBlue,
        iconBg = Color(0xFFEFF6FF),
        actionLabel = "Open Chat Thread →",
        actionType = "CHAT"
    ),
    InAppNotification(
        id = "notif_3",
        category = NotificationCategory.DOCUMENTS,
        title = "12th Grade Marksheet Verified ✅",
        description = "Your 12th board marksheet was verified by the MedRussia admissions desk. 68.5% PCB conforms to NMC norms.",
        timestamp = "Yesterday",
        isRead = true,
        icon = Icons.Default.VerifiedUser,
        iconTint = Navy800,
        iconBg = Color(0xFFF1F5F9),
        actionLabel = "Open Document Vault →",
        actionType = "VAULT"
    ),
    InAppNotification(
        id = "notif_4",
        category = NotificationCategory.DOCUMENTS,
        title = "MEA Apostille Reminder ⚠️",
        description = "Remember to submit original marksheets for MEA Apostille & Russian translation at least 30 days before departure.",
        timestamp = "2 days ago",
        isRead = true,
        icon = Icons.Default.Warning,
        iconTint = MedOrange,
        iconBg = Color(0xFFFFF7ED),
        actionLabel = "Apostille Guide →",
        actionType = "VAULT"
    ),
    InAppNotification(
        id = "notif_5",
        category = NotificationCategory.ADMISSIONS,
        title = "NMC Foreign Medical Graduate Webinar",
        description = "Live Q&A: 'Life as an Indian Medical Student in Russia' this Saturday at 6:00 PM IST.",
        timestamp = "3 days ago",
        isRead = true,
        icon = Icons.Default.Campaign,
        iconTint = MedRed,
        iconBg = Color(0xFFFEF2F2),
        actionLabel = "Ask Counselor →",
        actionType = "CHAT"
    )
)

/**
 * NOTIFICATION & IN-APP ALERTS HUB SCREEN
 * - Categorized tabs (All, Admissions, Documents, Counselor)
 * - Dynamic read/unread badges
 * - Deep linking actions into Document Vault, Tracker, Chat, and Eligibility
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToTracker: () -> Unit = {},
    onNavigateToVault: () -> Unit = {},
    onNavigateToChat: () -> Unit = {},
    onNavigateToEligibility: () -> Unit = {}
) {
    var notifications by remember { mutableStateOf(INITIAL_NOTIFICATIONS) }
    var selectedCategory by remember { mutableStateOf(NotificationCategory.ALL) }

    val unreadCount = notifications.count { !it.isRead }

    val filteredNotifications = remember(selectedCategory, notifications) {
        if (selectedCategory == NotificationCategory.ALL) {
            notifications
        } else {
            notifications.filter { it.category == selectedCategory }
        }
    }

    Scaffold(
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Notifications",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800
                        )
                        if (unreadCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = MedOrange
                            ) {
                                Text(
                                    text = unreadCount.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SurfaceWhite,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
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
                    if (unreadCount > 0) {
                        TextButton(
                            onClick = {
                                notifications = notifications.map { it.copy(isRead = true) }
                            }
                        ) {
                            Text(
                                text = "Mark all read",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedOrange
                            )
                        }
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
            // CATEGORY FILTER CHIPS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .background(SurfaceWhite)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NotificationCategory.values().forEach { category ->
                    val isSelected = selectedCategory == category
                    val count = if (category == NotificationCategory.ALL) {
                        notifications.size
                    } else {
                        notifications.count { it.category == category }
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = "${category.name.lowercase().replaceFirstChar { it.uppercase() }} ($count)",
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Navy800,
                            selectedLabelColor = SurfaceWhite,
                            containerColor = Color(0xFFF1F5F9),
                            labelColor = Navy800
                        ),
                        border = null,
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            HorizontalDivider(color = BorderLight)

            // NOTIFICATION LIST
            if (filteredNotifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Notifications",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800
                        )
                        Text(
                            text = "You're all caught up! Updates regarding your admissions will appear here.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 4.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredNotifications, key = { it.id }) { notif ->
                        NotificationCard(
                            notification = notif,
                            onItemClick = {
                                // Mark as read
                                notifications = notifications.map {
                                    if (it.id == notif.id) it.copy(isRead = true) else it
                                }
                                // Navigate according to actionType
                                when (notif.actionType) {
                                    "TRACKER" -> onNavigateToTracker()
                                    "VAULT" -> onNavigateToVault()
                                    "CHAT" -> onNavigateToChat()
                                    "ELIGIBILITY" -> onNavigateToEligibility()
                                }
                            },
                            onActionClick = {
                                notifications = notifications.map {
                                    if (it.id == notif.id) it.copy(isRead = true) else it
                                }
                                when (notif.actionType) {
                                    "TRACKER" -> onNavigateToTracker()
                                    "VAULT" -> onNavigateToVault()
                                    "CHAT" -> onNavigateToChat()
                                    "ELIGIBILITY" -> onNavigateToEligibility()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: InAppNotification,
    onItemClick: () -> Unit,
    onActionClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) SurfaceWhite else Color(0xFFF8FAFC)
        ),
        border = BorderStroke(
            1.dp,
            if (notification.isRead) BorderLight else MedicalBlue.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (notification.isRead) 1.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onItemClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Icon
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(notification.iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = notification.icon,
                        contentDescription = null,
                        tint = notification.iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Content
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notification.title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800,
                            modifier = Modifier.weight(1f)
                        )

                        if (!notification.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MedOrange)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = notification.description,
                        fontSize = 11.5.sp,
                        color = TextSecondary,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = notification.timestamp,
                            fontSize = 10.sp,
                            color = TextMuted
                        )

                        if (notification.actionLabel != null) {
                            Text(
                                text = notification.actionLabel,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedOrange,
                                modifier = Modifier.clickable(onClick = onActionClick)
                            )
                        }
                    }
                }
            }
        }
    }
}
