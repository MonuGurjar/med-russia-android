package com.medrussia.app.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medrussia.app.data.model.UserProfileDto
import com.medrussia.app.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

/**
 * USER PROFILE & ACCOUNT SETTINGS SCREEN
 * Pure data-driven profile with no dummy/hardcoded data:
 * - Dynamically displays real authenticated user and admission data
 * - Profile Picture (DP) customization & local persistent storage
 * - Direct Name & Phone editing with Supabase & session synchronization
 * - Document Vault & Tracker shortcuts
 * - Notification and communication preferences
 * - Secure logout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    currentUser: UserProfileDto? = null,
    activeApplicationData: AdmissionApplicationData? = null,
    onProfileUpdated: (UserProfileDto) -> Unit = {},
    onAvatarUploaded: (ByteArray) -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    onNavigateToVault: () -> Unit = {},
    onNavigateToTracker: () -> Unit = {},
    onNavigateToEligibility: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    if (onNavigateBack != null) {
        BackHandler { onNavigateBack() }
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sharedPrefs = remember { context.getSharedPreferences("medrussia_user_prefs", Context.MODE_PRIVATE) }
    val userIdKey = currentUser?.id ?: "current_user"

    // Helper to get persistent avatar path
    fun getSavedAvatarUri(): String? {
        val avatarFile = File(context.filesDir, "avatars/user_avatar_${userIdKey}.jpg")
        if (avatarFile.exists() && avatarFile.length() > 0) {
            return Uri.fromFile(avatarFile).toString()
        }
        return sharedPrefs.getString("avatar_uri_$userIdKey", null) ?: sharedPrefs.getString("active_avatar_uri", null)
    }

    var avatarUriString by remember { mutableStateOf(getSavedAvatarUri()) }

    // Automatic Cloud Sync across multiple devices
    LaunchedEffect(userIdKey) {
        if (userIdKey != "current_user") {
            val avatarFile = File(context.filesDir, "avatars/user_avatar_${userIdKey}.jpg")
            val synced = com.medrussia.app.data.repository.AuthRepository().syncAvatarFromCloud(userIdKey, avatarFile)
            if (synced && avatarFile.exists() && avatarFile.length() > 0) {
                val newUri = Uri.fromFile(avatarFile).toString()
                avatarUriString = newUri
                sharedPrefs.edit()
                    .putString("avatar_uri_$userIdKey", newUri)
                    .putString("active_avatar_uri", newUri)
                    .apply()
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val avatarDir = File(context.filesDir, "avatars").apply { if (!exists()) mkdirs() }
                val avatarFile = File(avatarDir, "user_avatar_${userIdKey}.jpg")
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null && bytes.isNotEmpty()) {
                    avatarFile.outputStream().use { it.write(bytes) }
                    val persistentUri = Uri.fromFile(avatarFile).toString()
                    avatarUriString = persistentUri
                    sharedPrefs.edit()
                        .putString("avatar_uri_$userIdKey", persistentUri)
                        .putString("active_avatar_uri", persistentUri)
                        .putString("avatar_path_$userIdKey", avatarFile.absolutePath)
                        .apply()
                    
                    // Upload to Cloud (Supabase Storage) so Device 2 gets it instantly!
                    if (userIdKey != "current_user") {
                        onAvatarUploaded(bytes)
                    }
                }
            } catch (e: Exception) {
                val fallbackUri = uri.toString()
                avatarUriString = fallbackUri
                sharedPrefs.edit()
                    .putString("avatar_uri_$userIdKey", fallbackUri)
                    .putString("active_avatar_uri", fallbackUri)
                    .apply()
            }
        }
    }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var currentDisplayName by remember(currentUser, activeApplicationData) {
        mutableStateOf(
            currentUser?.fullName?.ifBlank { null }
                ?: activeApplicationData?.studentName?.ifBlank { null }
                ?: currentUser?.displayName?.ifBlank { null }
                ?: "Student"
        )
    }
    var currentDisplayPhone by remember(currentUser, activeApplicationData) {
        mutableStateOf(
            currentUser?.phone?.ifBlank { null }
                ?: activeApplicationData?.phone?.ifBlank { null }
                ?: ""
        )
    }
    var editFullName by remember { mutableStateOf(currentDisplayName) }
    var editPhone by remember { mutableStateOf(currentDisplayPhone) }
    var isSavingProfile by remember { mutableStateOf(false) }

    var notificationsEnabled by remember { mutableStateOf(true) }
    var whatsappUpdatesEnabled by remember { mutableStateOf(true) }
    var currencyPreferenceInr by remember { mutableStateOf(true) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showNmcTermsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val studentName = currentDisplayName

    val studentEmail = currentUser?.email?.ifBlank { null }
        ?: activeApplicationData?.email?.ifBlank { null }
        ?: "No email registered"

    val studentPhone = currentDisplayPhone

    val neetScoreValue = activeApplicationData?.neetScore?.ifBlank { null }?.let { "$it / 720" }
        ?: currentUser?.neetScore?.let { "$it / 720" }
        ?: "Not Provided"

    val pcbPercentageValue = activeApplicationData?.pcbPercentage?.ifBlank { null }?.let { "$it%" }
        ?: "Not Provided"

    val categoryValue = activeApplicationData?.category?.ifBlank { null }
        ?: "Not Provided"

    val targetBudgetValue = activeApplicationData?.intakeBatch?.ifBlank { null }
        ?: currentUser?.budget?.ifBlank { null }
        ?: "Not Provided"

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = SurfaceBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "My Profile & Settings",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )
                },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Navy800
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = MedRed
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. PROFILE HEADER CARD
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Surface(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .clickable { photoPickerLauncher.launch("image/*") },
                            shape = CircleShape,
                            color = Navy800,
                            border = BorderStroke(2.5.dp, if (!avatarUriString.isNullOrBlank()) MedicalBlue else BorderLight)
                        ) {
                            if (!avatarUriString.isNullOrBlank()) {
                                AsyncImage(
                                    model = Uri.parse(avatarUriString),
                                    contentDescription = "Profile Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = studentName.take(2).uppercase(),
                                        color = SurfaceWhite,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        // Camera / Edit Badge Button
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MedicalBlue)
                                .border(2.dp, SurfaceWhite, CircleShape)
                                .clickable { photoPickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change Photo",
                                tint = SurfaceWhite,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = studentName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Navy900
                        )
                        IconButton(
                            onClick = {
                                editFullName = currentDisplayName
                                editPhone = currentDisplayPhone
                                showEditProfileDialog = true
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Name",
                                tint = MedicalBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Text(
                        text = studentEmail,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    if (studentPhone.isNotBlank()) {
                        Text(
                            text = studentPhone,
                            fontSize = 11.5.sp,
                            color = TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFEFF6FF),
                        border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = MedicalBlue,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (activeApplicationData != null) "MBBS Applicant • ${activeApplicationData.intakeBatch}" else "NMC MBBS Aspirant",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Edit Profile Button
                    OutlinedButton(
                        onClick = {
                            editFullName = currentDisplayName
                            editPhone = currentDisplayPhone
                            showEditProfileDialog = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Navy800),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = MedicalBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Edit Profile & Photo",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Navy800
                            )
                        }
                    }
                }
            }

            // 2. ACADEMIC & ADMISSION DOSSIER
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Academic & Eligibility Profile",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800
                        )

                        Text(
                            text = "Update",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MedOrange,
                            modifier = Modifier.clickable { onNavigateToEligibility() }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileMetricBadge(
                            title = "NEET Score",
                            value = neetScoreValue,
                            subtitle = if (neetScoreValue != "Not Provided") activeApplicationData?.neetStatus ?: "Score Card" else "Add Score",
                            color = MedicalBlue,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileMetricBadge(
                            title = "12th PCB %",
                            value = pcbPercentageValue,
                            subtitle = if (pcbPercentageValue != "Not Provided") "Verified Aggregate" else "Add Marks",
                            color = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileMetricBadge(
                            title = "Category",
                            value = categoryValue,
                            subtitle = "NMC Guidelines",
                            color = Navy800,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileMetricBadge(
                            title = "Target Intake",
                            value = targetBudgetValue,
                            subtitle = "Admission Cycle",
                            color = MedOrange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. QUICK HUBS SHORTCUTS
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileMenuRow(
                        icon = Icons.Default.FolderShared,
                        title = "Document Vault",
                        subtitle = "Upload marksheets, passport & certificates",
                        badgeText = if (activeApplicationData != null) "Active Dossier" else null,
                        badgeColor = MedicalBlue,
                        onClick = onNavigateToVault
                    )

                    HorizontalDivider(color = BorderLight)

                    ProfileMenuRow(
                        icon = Icons.Default.TrackChanges,
                        title = "Admission Tracker",
                        subtitle = "Live status of your Russian university application",
                        badgeText = if (activeApplicationData != null) "In Progress" else null,
                        badgeColor = MedOrange,
                        onClick = onNavigateToTracker
                    )

                    HorizontalDivider(color = BorderLight)

                    ProfileMenuRow(
                        icon = Icons.Default.Psychology,
                        title = "AI NMC Eligibility Report",
                        subtitle = "Evaluate admission probability with Gemini AI",
                        onClick = onNavigateToEligibility
                    )
                }
            }

            // 4. PREFERENCES & NOTIFICATIONS
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Preferences & Communication",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy800
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Push Notifications",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Navy800
                            )
                            Text(
                                text = "Alerts for admission letters, deadlines & visa updates",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = { notificationsEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SurfaceWhite,
                                checkedTrackColor = MedOrange
                            )
                        )
                    }

                    HorizontalDivider(color = BorderLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WhatsApp Direct Updates",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Navy800
                            )
                            Text(
                                text = if (studentPhone.isNotBlank()) "Receive PDF admission invitations on $studentPhone" else "Receive PDF admission invitations via WhatsApp",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = whatsappUpdatesEnabled,
                            onCheckedChange = { whatsappUpdatesEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = SurfaceWhite,
                                checkedTrackColor = SuccessGreen
                            )
                        )
                    }

                    HorizontalDivider(color = BorderLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Default Currency Display",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Navy800
                            )
                            Text(
                                text = if (currencyPreferenceInr) "Display in Indian Rupee (₹ INR)" else "Display in Russian Ruble (₽ RUB)",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        FilterChip(
                            selected = currencyPreferenceInr,
                            onClick = { currencyPreferenceInr = !currencyPreferenceInr },
                            label = { Text(if (currencyPreferenceInr) "₹ INR" else "₽ RUB", fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }

            // 5. HELP & LEGAL
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                border = BorderStroke(1.dp, BorderLight)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileMenuRow(
                        icon = Icons.Default.HeadsetMic,
                        title = "24/7 Admissions Helpline",
                        subtitle = "+91 73750 17401 • Direct WhatsApp & Phone Call",
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+917375017401"))
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        }
                    )

                    HorizontalDivider(color = BorderLight)

                    ProfileMenuRow(
                        icon = Icons.Default.Description,
                        title = "Terms & NMC Compliance Policy",
                        subtitle = "Official foreign medical graduate regulations",
                        onClick = { showNmcTermsDialog = true }
                    )

                    HorizontalDivider(color = BorderLight)

                    ProfileMenuRow(
                        icon = Icons.Default.Info,
                        title = "About MedRussia",
                        subtitle = "Official representative of 40 Russian Medical Universities",
                        onClick = { showAboutDialog = true }
                    )
                }
            }

            // 6. LOGOUT BUTTON
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFEF2F2),
                    contentColor = MedRed
                ),
                border = BorderStroke(1.dp, Color(0xFFFECACA))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sign Out of MedRussia",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // APP VERSION FOOTER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "MedRussia Android • Version 1.2.0 (Build 2026)",
                    fontSize = 11.sp,
                    color = TextMuted
                )
                Text(
                    text = "Official Russian Ministry Admission System",
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }
    }

    // TERMS & NMC COMPLIANCE MODAL DIALOG
    if (showNmcTermsDialog) {
        AlertDialog(
            onDismissRequest = { showNmcTermsDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = MedicalBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Terms & NMC Gazette Policy",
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
                        text = "All medical universities partnered with MedRussia strictly adhere to the National Medical Commission (NMC) Foreign Medical Graduate Licentiate (FMGL) Regulations:",
                        fontSize = 12.5.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF0FDF4),
                        border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "✓ 54 Months Course Duration + 12 Months Internship",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Text(
                                text = "✓ 100% English Medium of Instruction throughout 6 years",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Text(
                                text = "✓ Direct License to Practice in Russia before returning",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Text(
                                text = "✓ NEET Qualification Mandatory for Indian Aspirants",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                            Text(
                                text = "✓ Direct NExT / FMGE licensing examination eligibility",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        }
                    }

                    Text(
                        text = "By submitting an admission application via MedRussia, the student agrees to verify original academic credentials and abide by university hostel and embassy visa guidelines.",
                        fontSize = 11.5.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showNmcTermsDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800)
                ) {
                    Text("Understood", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // ABOUT MEDRUSSIA MODAL DIALOG
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MedOrange,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "About MedRussia",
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
                        text = "MedRussia is the official direct admissions portal for 40+ premier Russian Government Medical Universities, helping Indian medical aspirants pursue world-class MBBS degrees in Russia.",
                        fontSize = 12.5.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFFF7ED),
                        border = BorderStroke(1.dp, Color(0xFFFFEDD5))
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "★ Official Direct University Representative",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedOrange
                            )
                            Text(
                                text = "★ 100% Transparent Fees (Direct University Payment)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedOrange
                            )
                            Text(
                                text = "★ Ministry Invitation Letter & Visa Fast-Track",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedOrange
                            )
                            Text(
                                text = "★ Indian Mess & Safe University Hostel Allocation",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedOrange
                            )
                        }
                    }

                    Text(
                        text = "Lead Admissions Counselor: Amit Gurjar (MBBS in Russia)\n24/7 Helpline & WhatsApp: +91 73750 17401",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Navy800,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAboutDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // LOGOUT CONFIRMATION MODAL DIALOG
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Sign Out?",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy800
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to sign out? Your document vault and admission progress are securely saved to your account.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedRed)
                ) {
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // EDIT PROFILE MODAL DIALOG
    if (showEditProfileDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSavingProfile) showEditProfileDialog = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(18.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = MedicalBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Edit Profile",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy900
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Profile Photo preview & picker trigger
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { photoPickerLauncher.launch("image/*") }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!avatarUriString.isNullOrBlank()) {
                            AsyncImage(
                                model = Uri.parse(avatarUriString),
                                contentDescription = "Profile Photo",
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, MedicalBlue, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Navy800),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (editFullName.ifBlank { studentName }).take(2).uppercase(),
                                    color = SurfaceWhite,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Profile Picture (DP)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Navy800
                            )
                            Text(
                                text = "Tap to choose from gallery 📷",
                                fontSize = 11.5.sp,
                                color = MedicalBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    // Full Name Input
                    OutlinedTextField(
                        value = editFullName,
                        onValueChange = { editFullName = it },
                        label = { Text("Full Name", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MedicalBlue)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    // Phone Number Input
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Phone Number", fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = MedicalBlue)
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editFullName.isNotBlank()) {
                            isSavingProfile = true
                            coroutineScope.launch {
                                currentDisplayName = editFullName.trim()
                                currentDisplayPhone = editPhone.trim()

                                val currentId = currentUser?.id ?: "student_${System.currentTimeMillis()}"
                                val currentEmail = currentUser?.email ?: studentEmail
                                val updated = currentUser?.copy(
                                    name = editFullName.trim(),
                                    phone = editPhone.trim().takeIf { it.isNotBlank() }
                                ) ?: UserProfileDto(
                                    id = currentId,
                                    email = currentEmail,
                                    name = editFullName.trim(),
                                    phone = editPhone.trim().takeIf { it.isNotBlank() }
                                )

                                onProfileUpdated(updated)
                                try {
                                    val repo = com.medrussia.app.data.repository.AuthRepository()
                                    repo.updateProfile(updated)
                                } catch (_: Exception) {}
                                isSavingProfile = false
                                showEditProfileDialog = false
                            }
                        }
                    },
                    enabled = editFullName.isNotBlank() && !isSavingProfile,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = SurfaceWhite)
                ) {
                    if (isSavingProfile) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = SurfaceWhite,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Save Changes", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SurfaceWhite)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditProfileDialog = false },
                    enabled = !isSavingProfile
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ProfileMetricBadge(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (value == "Not Provided") TextMuted else color
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeColor: Color = MedOrange,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFF1F5F9)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Navy800,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Navy800
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                color = TextSecondary
            )
        }

        if (badgeText != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = badgeColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.3f))
            ) {
                Text(
                    text = badgeText,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}
