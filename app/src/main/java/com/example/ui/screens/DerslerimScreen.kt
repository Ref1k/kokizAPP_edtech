package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GapStatus
import com.example.data.model.UserSubject
import com.example.ui.components.AccentTag
import com.example.ui.components.KokizCard
import com.example.ui.components.SubjectPieStatusCard
import com.example.ui.components.subjectPieColor
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState
import java.util.Locale

@Composable
fun DerslerimScreen(
    state: KokizUiState,
    onAddSubject: (
        name: String,
        initialHoursRaw: String,
        targetHoursRaw: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onEditSubject: (
        subjectId: String,
        name: String,
        studyHoursRaw: String,
        targetHoursRaw: String,
        colorIndex: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onAdjustHours: (subjectId: String, deltaHours: Double) -> Unit,
    onResetHours: (subjectId: String) -> Unit,
    onDeleteSubject: (UserSubject) -> Unit,
    onOpenInAkis: (String) -> Unit,
    onOpenInEksiklerim: (String) -> Unit
) {
    val colors = KokizThemeTokens.colors
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<UserSubject?>(null) }
    var pendingDeleteSubject by remember { mutableStateOf<UserSubject?>(null) }

    val totalStudyHours = remember(state.userSubjects) {
        state.userSubjects.sumOf { it.studyHours }
    }
    val totalTargetHours = remember(state.userSubjects) {
        state.userSubjects.sumOf { it.targetHours }
    }
    val overallProgress = remember(totalStudyHours, totalTargetHours) {
        if (totalTargetHours > 0.0) (totalStudyHours / totalTargetHours).toFloat().coerceIn(0f, 1f) else 0f
    }

    val quickSuggestions = remember(state.userSubjects) {
        val existingLower = state.userSubjects.map { it.name.lowercase(trLocale) }.toSet()
        listOf("Biyoloji", "Türkçe / Edebiyat", "Tarih", "Coğrafya", "Geometri")
            .filter { it.lowercase(trLocale) !in existingLower }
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
            AccentTag(
                text = "DİNAMİK DERS YÖNETİMİ",
                accentColor = colors.cyanBright,
                containerColor = colors.cyanContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Derslerim",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Derslerini, çalışma sürelerini ve haftalık hedeflerini buradan yönet; her değişiklik Ana Menü Pasta Grafiği, Akış, Profil ve Eksiklerim ile anında senkronize olur.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Top Synchronized Pie Chart Card
            SubjectPieStatusCard(
                subjects = state.userSubjects,
                onOpenDerslerim = {},
                showTouchHint = false
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Summary Metrics & Weekly Goal Progress
            KokizCard(borderColor = colors.surfaceOutlineSubtle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOPLAM HAFTALIK HEDEF",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkTertiary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${String.format(trLocale, "%.1f", totalStudyHours)} / ${String.format(trLocale, "%.1f", totalTargetHours)} saat",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.cyanBright
                        )
                    }
                    AccentTag(
                        text = "${state.userSubjects.size} ders • %${(overallProgress * 100).toInt()}",
                        accentColor = colors.violetBright,
                        containerColor = colors.violetContainer
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { overallProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = colors.cyanBright,
                    trackColor = colors.surfaceHighlight
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("derslerim_add_subject_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Yeni Ders Ekle",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (quickSuggestions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "HIZLI DERS EKLE",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkTertiary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickSuggestions.forEach { suggested ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                onAddSubject(suggested, "0.0", "4.0", {}, {})
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = colors.cyanBright,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = suggested,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkPrimary
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = colors.surfaceCard,
                                labelColor = colors.inkPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = false,
                                borderColor = colors.surfaceOutline
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "AKTİF DERSLERİN (${state.userSubjects.size})",
                style = MaterialTheme.typography.labelSmall,
                color = colors.violetBright
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (state.userSubjects.isEmpty()) {
                KokizCard {
                    Icon(
                        imageVector = Icons.Rounded.PieChart,
                        contentDescription = null,
                        tint = colors.cyanBright,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Henüz aktif dersin yok",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Yukarıdaki 'Yeni Ders Ekle' butonunu kullanarak derslerini, çalışma sürelerini ve hedeflerini ekleyebilirsin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.userSubjects.forEach { subject ->
                        val gapsForSubject = state.gaps.filter {
                            state.resolveSubjectForGap(it).equals(subject.name, ignoreCase = true)
                        }
                        val activeGapCount = gapsForSubject.count {
                            GapStatus.fromKey(it.status) != GapStatus.REPAIRED
                        }
                        val programCount = state.studyProgramItems.count {
                            it.subject.equals(subject.name, ignoreCase = true)
                        }
                        val accent = subjectPieColor(subject.colorIndex, colors)

                        KokizCard(
                            borderColor = accent.copy(alpha = 0.35f),
                            modifier = Modifier.testTag("ders_card_${subject.id}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(accent)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = subject.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = colors.inkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                append(
                                                    if (activeGapCount > 0) {
                                                        "$activeGapCount aktif yanılgı"
                                                    } else {
                                                        "Açık yanılgı yok"
                                                    }
                                                )
                                                if (programCount > 0) {
                                                    append(" • $programCount program bloğu")
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (activeGapCount > 0) colors.amberBright else colors.success
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { editingSubject = subject },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("edit_subject_${subject.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "${subject.name} dersini düzenle",
                                            tint = colors.cyanBright
                                        )
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteSubject = subject },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("delete_subject_${subject.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "${subject.name} dersini sil",
                                            tint = colors.danger
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Çalışma: ${String.format(trLocale, "%.1f", subject.studyHours)} saat",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.inkPrimary
                                )
                                Text(
                                    text = "Hedef: ${String.format(trLocale, "%.1f", subject.targetHours)} saat (%${(subject.targetProgress * 100).toInt()})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkTertiary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            LinearProgressIndicator(
                                progress = { subject.targetProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = accent,
                                trackColor = colors.surfaceHighlight
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Study hour quick adjusters (minimum 48dp height)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onAdjustHours(subject.id, -0.5) },
                                    enabled = subject.studyHours > 0.0,
                                    border = BorderStroke(1.dp, colors.surfaceOutline),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("subject_minus_half_${subject.id}")
                                ) {
                                    Text("-0.5 sa", style = MaterialTheme.typography.labelMedium, color = colors.inkPrimary)
                                }
                                OutlinedButton(
                                    onClick = { onAdjustHours(subject.id, 0.5) },
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("subject_plus_half_${subject.id}")
                                ) {
                                    Text("+0.5 sa", style = MaterialTheme.typography.labelMedium, color = accent)
                                }
                                OutlinedButton(
                                    onClick = { onAdjustHours(subject.id, 1.0) },
                                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("subject_plus_one_${subject.id}")
                                ) {
                                    Text("+1 sa", style = MaterialTheme.typography.labelMedium, color = accent)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { editingSubject = subject },
                                    border = BorderStroke(1.dp, colors.surfaceOutline),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("subject_manual_edit_${subject.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = colors.cyanBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Manuel Düzenle",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onResetHours(subject.id) },
                                    enabled = subject.studyHours > 0.0,
                                    border = BorderStroke(
                                        1.dp,
                                        if (subject.studyHours > 0.0) {
                                            colors.danger.copy(alpha = 0.5f)
                                        } else {
                                            colors.surfaceOutlineSubtle
                                        }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("subject_reset_hours_${subject.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = null,
                                        tint = if (subject.studyHours > 0.0) colors.danger else colors.inkTertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Sıfırla",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (subject.studyHours > 0.0) colors.danger else colors.inkTertiary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = colors.surfaceOutlineSubtle)
                            Spacer(modifier = Modifier.height(12.dp))

                            // Synchronized Deep-Links to Akış & Eksiklerim
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onOpenInEksiklerim(subject.name) },
                                    border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.TrackChanges,
                                        contentDescription = null,
                                        tint = colors.amberBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Eksikleri Gör",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Button(
                                    onClick = { onOpenInAkis(subject.name) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.violet,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timeline,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Akış'ta Çalış",
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }

    if (showAddDialog) {
        SubjectEditorDialog(
            editingSubject = null,
            defaultColorIndex = state.userSubjects.size % 6,
            onDismiss = { showAddDialog = false },
            onSave = { name, studyHours, targetHours, _, setError ->
                onAddSubject(
                    name,
                    studyHours,
                    targetHours,
                    { showAddDialog = false },
                    { err -> setError(err) }
                )
            }
        )
    }

    editingSubject?.let { subjectToEdit ->
        SubjectEditorDialog(
            editingSubject = subjectToEdit,
            defaultColorIndex = subjectToEdit.colorIndex,
            onDismiss = { editingSubject = null },
            onSave = { name, studyHours, targetHours, colorIndex, setError ->
                onEditSubject(
                    subjectToEdit.id,
                    name,
                    studyHours,
                    targetHours,
                    colorIndex,
                    { editingSubject = null },
                    { err -> setError(err) }
                )
            }
        )
    }

    pendingDeleteSubject?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSubject = null },
            containerColor = colors.obsidianIndigo,
            titleContentColor = colors.inkPrimary,
            textContentColor = colors.inkSecondary,
            title = { Text("Dersi Listeden Çıkar") },
            text = {
                Text(
                    "'${target.name}' dersini çıkarmak istediğine emin misin? Bu ders ana sayfadaki Pasta Grafik, Akış hedefi ve Eksiklerim filtrelerinden kaldırılır."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSubject(target)
                        pendingDeleteSubject = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.danger,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("confirm_delete_subject_button")
                ) {
                    Text("Evet, Çıkar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteSubject = null },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Vazgeç", color = colors.inkSecondary)
                }
            }
        )
    }
}

@Composable
private fun SubjectEditorDialog(
    editingSubject: UserSubject?,
    defaultColorIndex: Int,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        studyHoursRaw: String,
        targetHoursRaw: String,
        colorIndex: Int,
        onError: (String) -> Unit
    ) -> Unit
) {
    val colors = KokizThemeTokens.colors
    val isEditMode = editingSubject != null
    var name by remember(editingSubject) { mutableStateOf(editingSubject?.name ?: "") }
    var studyHours by remember(editingSubject) {
        mutableStateOf(editingSubject?.studyHours?.toString() ?: "0.0")
    }
    var targetHours by remember(editingSubject) {
        mutableStateOf(editingSubject?.targetHours?.toString() ?: "5.0")
    }
    var selectedColorIndex by remember(editingSubject, defaultColorIndex) {
        mutableIntStateOf(editingSubject?.colorIndex ?: defaultColorIndex)
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.violet,
        unfocusedBorderColor = colors.surfaceOutline,
        focusedTextColor = colors.inkPrimary,
        unfocusedTextColor = colors.inkPrimary,
        cursorColor = colors.cyan
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.obsidianIndigo,
        titleContentColor = colors.inkPrimary,
        textContentColor = colors.inkSecondary,
        title = { Text(if (isEditMode) "Dersi ve Hedefi Düzenle" else "Yeni Ders Ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEditMode) {
                        "Ders adını, çalışma saatini, haftalık hedefini ve grafik rengini güncelleyebilirsin."
                    } else {
                        "Eklediğin ders hemen Pasta Grafiğe, Akış ve Eksiklerim modüllerine senkronize edilir."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkTertiary
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(42)
                        errorMsg = null
                    },
                    label = { Text("Ders Adı") },
                    placeholder = { Text("Örn: Biyoloji, Tarih, Lineer Cebir", color = colors.inkTertiary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_subject_name_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = studyHours,
                        onValueChange = {
                            studyHours = it.replace(',', '.').take(6)
                            errorMsg = null
                        },
                        label = { Text(if (isEditMode) "Çalışma (sa)" else "Başlangıç (sa)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_subject_initial_hours_input")
                    )
                    OutlinedTextField(
                        value = targetHours,
                        onValueChange = {
                            targetHours = it.replace(',', '.').take(6)
                            errorMsg = null
                        },
                        label = { Text("Hedef (sa)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_subject_target_hours_input")
                    )
                }

                if (isEditMode) {
                    Text(
                        text = "Pasta Grafik Rengi",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkTertiary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (0..5).forEach { idx ->
                            val swatchColor = subjectPieColor(idx, colors)
                            val isSelected = selectedColorIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedColorIndex = idx }
                                    .semantics { contentDescription = "Renk seçeneği ${idx + 1}" },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) colors.inkPrimary else colors.surfaceOutline,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, studyHours, targetHours, selectedColorIndex) { err ->
                        errorMsg = err
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("confirm_add_subject_button")
            ) {
                Text(if (isEditMode) "Değişiklikleri Kaydet" else "Dersi Ekle")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp)
            ) {
                Text("Vazgeç", color = colors.inkSecondary)
            }
        }
    )
}
