package com.example.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.EducationLevel
import com.example.data.model.StudyProgramItem
import com.example.data.notifications.KokizNotificationHelper
import com.example.ui.components.AccentTag
import com.example.ui.components.AiTransparencyBadge
import com.example.ui.components.KokizCard
import com.example.ui.components.KokizWordmarkLogo
import com.example.ui.components.ProfileAvatarCircle
import com.example.ui.components.SubjectPieStatusCard
import com.example.ui.components.SubjectStatusBarCard
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState

@Composable
fun ProfilScreen(
    state: KokizUiState,
    initialTab: Int = 0,
    onPickAvatarUri: (Uri) -> Unit,
    onUpdateProfileDetails: (ageRaw: String, schoolName: String, level: EducationLevel, department: String) -> Unit,
    onOpenAuthSheet: () -> Unit,
    onSaveProgramItem: (
        id: String?,
        dayLabel: String,
        timeSlot: String,
        subject: String,
        topic: String,
        goalNote: String
    ) -> Unit,
    onToggleProgramCompleted: (String, Boolean) -> Unit,
    onDeleteProgramItem: (String) -> Unit,
    onGenerateAiProgram: (String) -> Unit,
    onSetNotificationsEnabled: (Boolean, Boolean) -> Unit,
    onSetReminderTime: (String) -> Unit,
    onSendReminderPreview: () -> Unit,
    onOpenDerslerim: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val context = LocalContext.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var editingProgramItem by remember { mutableStateOf<StudyProgramItem?>(null) }
    var showNewProgramDialog by remember { mutableStateOf(false) }
    var aiGoalInput by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickAvatarUri(uri)
        }
    }

    // Android 13+ runtime notification permission flow
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetNotificationsEnabled(granted, granted)
    }

    val activeAvatarPath = state.localMember?.avatarUri ?: state.guestAvatarPath
    val displayName = when {
        state.localMember != null -> state.localMember.fullName
        state.isCloudSynced -> "kökiz Bulut Üyesi"
        else -> "Misafir Öğrenci"
    }
    val initials = state.localMember?.let {
        "${it.firstName.firstOrNull() ?: ""}${it.lastName.firstOrNull() ?: ""}"
    }.orEmpty()

    val subjectSummaries = remember(
        state.userSubjects,
        state.gaps,
        state.completedQuestionIds,
        state.studyProgramItems
    ) {
        state.computeSubjectSummaries()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // --- PROFILE HEADER CARD ---
            KokizCard(borderColor = colors.violet.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileAvatarCircle(
                        avatarPath = activeAvatarPath,
                        initials = initials,
                        size = 78.dp,
                        showEditBadge = true,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        if (state.localMember == null && state.isCloudSynced) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                KokizWordmarkLogo(height = 17.dp)
                                Text(
                                    text = "Bulut Üyesi",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.inkPrimary
                                )
                            }
                        } else {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.inkPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        if (state.localMember != null) {
                            val deptSuffix = if (
                                state.localMember.educationLevel == EducationLevel.UNIVERSITE &&
                                state.universityDepartment.isNotBlank()
                            ) {
                                " • ${state.universityDepartment}"
                            } else {
                                ""
                            }
                            Text(
                                text = "${state.localMember.educationLevel.displayLabel}$deptSuffix • ${state.localMember.age} yaş",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.cyanBright
                            )
                            if (state.localMember.schoolName.isNotBlank()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = colors.inkTertiary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = state.localMember.schoolName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = state.localMember.maskedEmail,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkTertiary
                            )
                        } else {
                            Text(
                                text = "Profil fotoğrafını seçebilir, durum grafiklerini ve çalışma programını yönetebilirsin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, colors.surfaceOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_pick_photo_button")
                    ) {
                        Text("Fotoğraf Seç", color = colors.inkPrimary, maxLines = 1)
                    }

                    if (state.localMember != null) {
                        OutlinedButton(
                            onClick = { showEditProfileDialog = true },
                            border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_edit_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = colors.violetBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bilgileri Düzenle", color = colors.inkPrimary, maxLines = 1)
                        }
                    } else {
                        Button(
                            onClick = onOpenAuthSheet,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.violet,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_signup_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ücretsiz Üye Ol", maxLines = 1)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // --- PROFILE TABS: DURUM & PROGRAM ---
            Surface(
                color = colors.obsidianIndigo,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProfileTabButton(
                        label = "Ders Durumu",
                        selected = selectedTab == 0,
                        testTag = "profile_tab_status",
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    ProfileTabButton(
                        label = "Program (${state.studyProgramItems.size})",
                        selected = selectedTab == 1,
                        testTag = "profile_tab_program",
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "profile_tab_content"
            ) { tab ->
                if (tab == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SubjectPieStatusCard(
                            subjects = state.userSubjects,
                            onOpenDerslerim = onOpenDerslerim,
                            showTouchHint = true
                        )

                        Text(
                            text = "DERS BAZLI STATUS BAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.violetBright
                        )
                        Text(
                            text = "Her ders için çözülen soru oranı, onarılan kavram yanılgıları ve program tamamlama grafiği ayrı izlenir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )

                        subjectSummaries.forEach { summary ->
                            SubjectStatusBarCard(summary = summary)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // --- NOTIFICATION PREFERENCES & REMINDER ---
                        KokizCard(borderColor = colors.cyan.copy(alpha = 0.35f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = colors.cyanBright,
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Çalışma ve Eksik Bildirimleri",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.inkPrimary
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "Program güncellemeleri, onarılan eksikler ve günlük çalışma hatırlatmaları için sistem bildirimi al.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.inkSecondary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Switch(
                                    checked = state.notificationsEnabled,
                                    onCheckedChange = { wantEnable ->
                                        if (wantEnable) {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                !KokizNotificationHelper.hasNotificationPermission(context)
                                            ) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                onSetNotificationsEnabled(true, true)
                                            }
                                        } else {
                                            onSetNotificationsEnabled(false, true)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = colors.violet
                                    ),
                                    modifier = Modifier.testTag("profile_notifications_switch")
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "HATIRLATMA SAATİ",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkTertiary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("18:00", "19:30", "20:00", "21:30").forEach { slot ->
                                    FilterChip(
                                        selected = state.reminderTime == slot,
                                        onClick = { onSetReminderTime(slot) },
                                        label = { Text(slot, style = MaterialTheme.typography.labelSmall) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.cyanContainer,
                                            selectedLabelColor = colors.cyanBright,
                                            containerColor = colors.obsidianIndigo,
                                            labelColor = colors.inkSecondary
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            OutlinedButton(
                                onClick = onSendReminderPreview,
                                border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_send_notification_button")
                            ) {
                                Text("Şimdi Hatırlatma Bildirimi Gönder", color = colors.inkPrimary)
                            }
                        }
                    }
                } else {
                    // --- PROGRAM TAB ---
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        KokizCard(borderColor = colors.violet.copy(alpha = 0.35f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.violetBright,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Asistanla Çalışma Programı Oluştur",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.inkPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Adın ve soyadın gönderilmeden yalnızca eğitim kademen, eksik konuların ve hedefin doğrultusunda hızlı haftalık program hazırlanır.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = aiGoalInput,
                                onValueChange = { aiGoalInput = it.take(240) },
                                placeholder = {
                                    Text(
                                        text = "Örn: Haftada 4 gün Türev ve Newton eksiklerimi kapatmak istiyorum...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkTertiary
                                    )
                                },
                                minLines = 2,
                                maxLines = 3,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.violet,
                                    unfocusedBorderColor = colors.surfaceOutline,
                                    focusedTextColor = colors.inkPrimary,
                                    unfocusedTextColor = colors.inkPrimary,
                                    cursorColor = colors.cyan
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("program_ai_goal_input")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onGenerateAiProgram(aiGoalInput) },
                                    enabled = !state.programGenerating,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.violet,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("program_ai_generate_button")
                                ) {
                                    if (state.programGenerating) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Hazırlanıyor...", maxLines = 1)
                                    } else {
                                        Text("Asistanla Üret", maxLines = 1)
                                    }
                                }

                                OutlinedButton(
                                    onClick = { showNewProgramDialog = true },
                                    border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.55f)),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("program_add_manual_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = colors.cyanBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Kendin Ekle", color = colors.inkPrimary, maxLines = 1)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            AiTransparencyBadge(compact = true)
                        }

                        if (state.studyProgramItems.isEmpty()) {
                            KokizCard {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = colors.cyanBright,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Henüz çalışma programı kaydı yok",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Kendi ders bloklarını ekleyebilir veya asistanla dakikalar içinde haftalık program oluşturabilirsin.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        } else {
                            state.studyProgramItems.forEach { item ->
                                StudyProgramRowCard(
                                    item = item,
                                    onToggleCompleted = { onToggleProgramCompleted(item.id, !item.isCompleted) },
                                    onEdit = { editingProgramItem = item },
                                    onDelete = { onDeleteProgramItem(item.id) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }

    if (showEditProfileDialog && state.localMember != null) {
        EditEducationProfileDialog(
            initialAge = state.localMember.age.toString(),
            initialSchool = state.localMember.schoolName,
            initialLevel = state.localMember.educationLevel,
            initialDepartment = state.universityDepartment,
            onDismiss = { showEditProfileDialog = false },
            onSave = { ageRaw, school, level, dept ->
                onUpdateProfileDetails(ageRaw, school, level, dept)
                showEditProfileDialog = false
            }
        )
    }

    if (showNewProgramDialog || editingProgramItem != null) {
        StudyProgramEditorDialog(
            existing = editingProgramItem,
            onDismiss = {
                showNewProgramDialog = false
                editingProgramItem = null
            },
            onSave = { day, time, subject, topic, note ->
                onSaveProgramItem(
                    editingProgramItem?.id,
                    day,
                    time,
                    subject,
                    topic,
                    note
                )
                showNewProgramDialog = false
                editingProgramItem = null
            }
        )
    }
}

@Composable
private fun ProfileTabButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Surface(
        onClick = onClick,
        color = if (selected) colors.violetContainer else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        border = if (selected) BorderStroke(1.dp, colors.violet.copy(alpha = 0.55f)) else null,
        modifier = modifier
            .height(46.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) colors.inkPrimary else colors.inkTertiary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StudyProgramRowCard(
    item: StudyProgramItem,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val isAi = item.source == "ai"

    KokizCard(
        borderColor = if (item.isCompleted) colors.success.copy(alpha = 0.45f) else colors.surfaceOutline,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AccentTag(
                    text = "${item.dayLabel} • ${item.timeSlot}",
                    accentColor = colors.cyanBright,
                    containerColor = colors.cyanContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                AccentTag(
                    text = if (isAi) "ASİSTAN" else "KİŞİSEL",
                    accentColor = if (isAi) colors.violetBright else colors.amberBright,
                    containerColor = if (isAi) colors.violetContainer else colors.amberContainer
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Programı düzenle",
                        tint = colors.inkTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Program satırını sil",
                        tint = colors.inkTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleCompleted),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (item.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = if (item.isCompleted) "Tamamlandı" else "Tamamlanmadı",
                tint = if (item.isCompleted) colors.success else colors.inkTertiary,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.subject} • ${item.topic}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.goalNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary
                )
            }
        }
    }
}

@Composable
private fun EditEducationProfileDialog(
    initialAge: String,
    initialSchool: String,
    initialLevel: EducationLevel,
    initialDepartment: String,
    onDismiss: () -> Unit,
    onSave: (String, String, EducationLevel, String) -> Unit
) {
    val colors = KokizThemeTokens.colors
    var age by remember { mutableStateOf(initialAge) }
    var school by remember { mutableStateOf(initialSchool) }
    var level by remember { mutableStateOf(initialLevel) }
    var department by remember { mutableStateOf(initialDepartment) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        titleContentColor = colors.inkPrimary,
        textContentColor = colors.inkSecondary,
        title = { Text("Eğitim Bilgilerini Düzenle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text("Yaş") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = school,
                    onValueChange = { school = it.take(80) },
                    label = { Text("Okul Adı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    EducationLevel.entries.forEach { item ->
                        FilterChip(
                            selected = level == item,
                            onClick = { level = item },
                            label = { Text(item.displayLabel) }
                        )
                    }
                }
                if (level == EducationLevel.UNIVERSITE) {
                    OutlinedTextField(
                        value = department,
                        onValueChange = { department = it.take(80) },
                        label = { Text("Bölüm (Üniversite)") },
                        placeholder = { Text("Örn: Bilgisayar Mühendisliği") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(age, school, level, department) },
                colors = ButtonDefaults.buttonColors(containerColor = colors.violet, contentColor = Color.White)
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç", color = colors.inkTertiary)
            }
        }
    )
}

@Composable
private fun StudyProgramEditorDialog(
    existing: StudyProgramItem?,
    onDismiss: () -> Unit,
    onSave: (day: String, time: String, subject: String, topic: String, note: String) -> Unit
) {
    val colors = KokizThemeTokens.colors
    var day by remember { mutableStateOf(existing?.dayLabel ?: "Salı") }
    var time by remember { mutableStateOf(existing?.timeSlot ?: "19:30 - 20:15") }
    var subject by remember { mutableStateOf(existing?.subject ?: "Matematik") }
    var topic by remember { mutableStateOf(existing?.topic ?: "") }
    var note by remember { mutableStateOf(existing?.goalNote ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        titleContentColor = colors.inkPrimary,
        textContentColor = colors.inkSecondary,
        title = { Text(if (existing == null) "Program Bloğu Ekle" else "Program Bloğunu Düzenle") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = day,
                    onValueChange = { day = it.take(24) },
                    label = { Text("Gün (ör. Pazartesi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it.take(24) },
                    label = { Text("Saat Aralığı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it.take(40) },
                    label = { Text("Ders") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it.take(80) },
                    label = { Text("Konu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(200) },
                    label = { Text("Hedef / Not") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(day, time, subject, topic, note) },
                colors = ButtonDefaults.buttonColors(containerColor = colors.violet, contentColor = Color.White)
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç", color = colors.inkTertiary)
            }
        }
    )
}
