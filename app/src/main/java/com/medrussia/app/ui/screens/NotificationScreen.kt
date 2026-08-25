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
import com.medrussia.app.ui.viewmodel.ALL_40_UNIVERSITIES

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
    val actionType: String? = null // "TRACKER", "VAULT", "CHAT", "ELIGIBILITY", "EXPLORE"
)

/**
 * NOTIFICATION & IN-APP ALERTS HUB SCREEN
 * Pure data-driven notifications derived from active user state:
 * - Dynamically reflects real admission application milestones
 * - Categorized filter chips
 * - Clean empty state when no pending alerts exist
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    activeApplicationData: AdmissionApplicationData? = null,
    onNavigateBack: () -> Unit = {},
    onNavigateToTracker: () -> Unit = {},
    onNavigateToVault: () -> Unit = {},
    onNavigateToChat: () -> Unit = {},
    onNavigateToEligibility: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {}
) {
    // Generate real notifications based on active student state
    val initialList = remember(activeApplicationData) {
        val list = mutableListOf<InAppNotification>()

        if (activeApplicationData != null) {
            val uniName = ALL_40_UNIVERSITIES.find { it.id == activeApplicationData.selectedUniversityId }?.name
                ?: "Russian Medical University"

            list.add(
                InAppNotification(
                    id = "notif_app_submitted",
                    category = NotificationCategory.ADMISSIONS,
                    title = "Application Dossier Active",
                    description = "Your MBBS admission application for $uniName is under review with the admissions coordination desk.",
                    timestamp = "Recent",
                    isRead = false,
                    icon = Icons.Default.CheckCircle,
                    iconTint = SuccessGreen,
                    iconBg = Color(0xFFDCFCE7),
                    actionLabel = "View Live Tracker →",
                    actionType = "TRACKER"
                )
            )

            list.add(
                InAppNotification(
                    id = "notif_doc_vault",
                    category = NotificationCategory.DOCUMENTS,
                    title = "Document Vault Ready",
                    description = "Keep your 10th/12th marksheets and passport uploaded in the Document Vault for MEA Apostille verification.",
                    timestamp = "Recent",
                    isRead = false,
                    icon = Icons.Default.FolderShared,
                    iconTint = MedicalBlue,
                    iconBg = Color(0xFFEFF6FF),
                    actionLabel = "Open Document Vault →",
                    actionType = "VAULT"
                )
            )
        } else {
            list.add(
                InAppNotification(
                    id = "notif_welcome",
                    category = NotificationCategory.ADMISSIONS,
                    title = "Welcome to MedRussia",
                    description = "Explore 40+ accredited Russian Medical Universities and calculate your 6-year MBBS budget.",
                    timestamp = "Just now",
                    isRead = false,
                    icon = Icons.Default.School,
                    iconTint = MedicalBlue,
                    iconBg = Color(0xFFEFF6FF),
                    actionLabel = "Explore Universities →",
                    actionType = "EXPLORE"
                )
            )
        }

        list.toList()
    }

    var notifications by remember(activeApplicationData) { mutableStateOf<List<InAppNotification>>(initialList) }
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
                    if (notifications.isNotEmpty()) {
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
                                notifications = notifications.map {
                                    if (it.id == notif.id) it.copy(isRead = true) else it
                                }
                                when (notif.actionType) {
                                    "TRACKER" -> onNavigateToTracker()
                                    "VAULT" -> onNavigateToVault()
                                    "CHAT" -> onNavigateToChat()
                                    "ELIGIBILITY" -> onNavigateToEligibility()
                                    "EXPLORE" -> onNavigateToExplore()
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
                                    "EXPLORE" -> onNavigateToExplore()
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
