package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoSeedData
import com.example.data.model.GapStatus
import com.example.data.model.LearningPaceMode
import com.example.data.model.MisconceptionGapDoc
import com.example.ui.components.AccentTag
import com.example.ui.components.KokizCard
import com.example.ui.components.SubjectStatusBarCard
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState

@Composable
fun EksiklerimScreen(
    state: KokizUiState,
    onSelectSubjectFilter: (String?) -> Unit,
    onSelectFilter: (GapStatus?) -> Unit,
    onSelectLearningPace: (LearningPaceMode) -> Unit,
    onUpdateStatus: (String, GapStatus) -> Unit,
    onDeleteGap: (String) -> Unit,
    onSaveGapNote: (String, String) -> Unit,
    onOpenInLab: (MisconceptionGapDoc) -> Unit,
    onGoToAkis: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val colors = KokizThemeTokens.colors
    val context = LocalContext.current
    val priorityCount = state.gaps.count { GapStatus.fromKey(it.status) == GapStatus.ACTIVE }
    val reviewCount = state.gaps.count { GapStatus.fromKey(it.status) == GapStatus.REPAIRING }
    val completedCount = state.gaps.count { GapStatus.fromKey(it.status) == GapStatus.REPAIRED }

    val filteredByStatus = remember(state.gaps, state.selectedGapFilter) {
        val list = if (state.selectedGapFilter == null) {
            state.gaps
        } else {
            state.gaps.filter { GapStatus.fromKey(it.status) == state.selectedGapFilter }
        }
        list.sortedBy { gap ->
            when (GapStatus.fromKey(gap.status)) {
                GapStatus.ACTIVE -> 0
                GapStatus.REPAIRING -> 1
                GapStatus.REPAIRED -> 2
            }
        }
    }

    // Resolve each gap to its Subject -> Topic hierarchy
    val groupedBySubject = remember(filteredByStatus) {
        filteredByStatus.groupBy { gap -> state.resolveSubjectForGap(gap) }
    }
    val allSubjects = remember(state.userSubjects, state.gaps) {
        val dynamic = state.userSubjects.map { it.name }
        val base = if (dynamic.isNotEmpty()) dynamic else listOf("Matematik", "Fizik")
        (base + state.gaps.map { state.resolveSubjectForGap(it) }).distinct()
    }
    val selectedSubject = state.selectedEksiklerimSubject
    var expandedTopicKey by remember { mutableStateOf<String?>(null) }

    val visibleSubjects = remember(selectedSubject, groupedBySubject) {
        if (selectedSubject == null) {
            groupedBySubject.keys.toList()
        } else {
            groupedBySubject.keys.filter { it.equals(selectedSubject, ignoreCase = true) }
        }
    }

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
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            AccentTag(
                text = "Ders • Konu • Kök Yanılgı",
                accentColor = colors.amberBright,
                containerColor = colors.amberContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ders Bazlı Eksiklerim",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Öğrenme hızına ve hedeflerine göre eksiklerini filtrele; popüler YouTube konu anlatımlarına ve kişisel notlarına ulaş.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3 Summary Metric Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricBox(
                    label = GapStatus.ACTIVE.displayLabel,
                    value = priorityCount.toString(),
                    accent = colors.amberBright,
                    container = colors.amberContainer,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = GapStatus.REPAIRING.displayLabel,
                    value = reviewCount.toString(),
                    accent = colors.cyanBright,
                    container = colors.cyanContainer,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = GapStatus.REPAIRED.displayLabel,
                    value = completedCount.toString(),
                    accent = colors.success,
                    container = colors.successContainer,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Dedicated Learning Pace & Goal Filter Control Panel
            EksiklerimControlPanelCard(
                totalCount = state.gaps.size,
                priorityCount = priorityCount,
                reviewCount = reviewCount,
                completedCount = completedCount,
                selectedFilter = state.selectedGapFilter,
                selectedPace = state.learningPace,
                hasSubjectFilter = selectedSubject != null,
                onSelectFilter = onSelectFilter,
                onSelectPace = onSelectLearningPace,
                onResetAllFilters = {
                    onSelectFilter(null)
                    onSelectSubjectFilter(null)
                }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Level 1: Synchronized Subject Selector Chips
            Text(
                text = "Ders Seçimi",
                style = MaterialTheme.typography.labelMedium,
                color = colors.violetBright
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GapFilterPill(
                    label = "Tüm Dersler (${filteredByStatus.size})",
                    selected = selectedSubject == null,
                    onClick = { onSelectSubjectFilter(null) }
                )
                allSubjects.forEach { subj ->
                    val count = groupedBySubject.entries
                        .firstOrNull { it.key.equals(subj, ignoreCase = true) }
                        ?.value?.size ?: 0
                    GapFilterPill(
                        label = "$subj ($count)",
                        selected = selectedSubject?.equals(subj, ignoreCase = true) == true,
                        onClick = { onSelectSubjectFilter(subj) }
                    )
                }
            }

            // Show active subject graphical Status Bar when a single subject is selected
            if (selectedSubject != null) {
                val activeSummary = subjectSummaries.firstOrNull {
                    it.subject.equals(selectedSubject, ignoreCase = true)
                }
                if (activeSummary != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    SubjectStatusBarCard(summary = activeSummary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (visibleSubjects.isEmpty()) {
                KokizCard {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = null,
                        tint = colors.violetBright,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Bu filtre ve derste kayıtlı eksik bulunmuyor",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kontrol panelinden farklı bir hedef durumu seçebilir veya Akış sorularını çözerek yeni analizler ekleyebilirsin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (state.selectedGapFilter != null || selectedSubject != null) {
                            OutlinedButton(
                                onClick = {
                                    onSelectFilter(null)
                                    onSelectSubjectFilter(null)
                                },
                                border = BorderStroke(1.dp, colors.surfaceOutline),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Tümünü Göster", color = colors.inkPrimary)
                            }
                        }
                        Button(
                            onClick = onGoToAkis,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.violet,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Akış'a Git")
                        }
                    }
                }
            } else {
                visibleSubjects.forEach { subject ->
                    val subjectGaps = groupedBySubject[subject].orEmpty()
                    val byTopic = subjectGaps.groupBy { it.topic.ifBlank { "Genel Kavramlar" } }

                    // Subject Section Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = colors.cyanBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = subject,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.inkPrimary
                            )
                        }
                        AccentTag(
                            text = "${byTopic.size} başlık • ${subjectGaps.size} kayıt",
                            accentColor = colors.cyanBright,
                            containerColor = colors.cyanContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Level 2: Topic / Heading Groups inside this Subject
                    byTopic.forEach { (topicTitle, topicGaps) ->
                        val topicKey = "$subject::$topicTitle"
                        val isExpanded = expandedTopicKey == null || expandedTopicKey == topicKey
                        val activeInTopic = topicGaps.count { GapStatus.fromKey(it.status) != GapStatus.REPAIRED }

                        KokizCard(
                            contentPadding = PaddingValues(0.dp),
                            borderColor = colors.surfaceOutline,
                            modifier = Modifier.testTag("eksiklerim_topic_group_$topicKey")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedTopicKey = if (expandedTopicKey == topicKey) "" else topicKey
                                    }
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = topicTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.inkPrimary
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (activeInTopic > 0) {
                                            "$activeInTopic açık yanılgı • toplam ${topicGaps.size} kayıt"
                                        } else {
                                            "Bu başlıktaki tüm yanılgılar tamamlandı"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (activeInTopic > 0) colors.amberBright else colors.success
                                    )
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (isExpanded) "Konuyu daralt" else "Konuyu aç",
                                    tint = colors.violetBright
                                )
                            }

                            // Topic-level dynamic popular YouTube video redirect card
                            PopularYouTubeVideoButtonCard(
                                title = "$topicTitle • En Popüler Videolar",
                                subtitle = "YouTube'da '$subject $topicTitle' en çok izlenen konu anlatımlarını aç",
                                testTag = "topic_youtube_redirect_$topicKey",
                                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                onClick = {
                                    val topicQuery = listOf(
                                        subject,
                                        topicTitle,
                                        "konu anlatımı"
                                    ).filter { it.isNotBlank() }.joinToString(" ")
                                    openPopularYouTubeSearch(
                                        context = context,
                                        searchQuery = topicQuery,
                                        onError = onShowMessage
                                    )
                                }
                            )

                            AnimatedVisibility(visible = isExpanded) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    HorizontalDivider(color = colors.surfaceOutlineSubtle)
                                    topicGaps.forEach { gap ->
                                        val linkedQuestion = DemoSeedData.demoQuestions.firstOrNull {
                                            it.id == gap.questionId
                                        }
                                        GapDetailCard(
                                            subject = subject,
                                            gap = gap,
                                            questionText = linkedQuestion?.question,
                                            savedNote = state.gapNotes[gap.id].orEmpty(),
                                            onUpdateStatus = { newStatus -> onUpdateStatus(gap.id, newStatus) },
                                            onDelete = { onDeleteGap(gap.id) },
                                            onSaveNote = { text -> onSaveGapNote(gap.id, text) },
                                            onOpenInLab = { onOpenInLab(gap) },
                                            onOpenPopularYouTube = {
                                                val query = listOf(
                                                    subject,
                                                    gap.topic,
                                                    gap.misconceptionName,
                                                    "konu anlatımı soru çözümü"
                                                ).filter { it.isNotBlank() }.joinToString(" ")
                                                openPopularYouTubeSearch(
                                                    context = context,
                                                    searchQuery = query,
                                                    onError = onShowMessage
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun EksiklerimControlPanelCard(
    totalCount: Int,
    priorityCount: Int,
    reviewCount: Int,
    completedCount: Int,
    selectedFilter: GapStatus?,
    selectedPace: LearningPaceMode,
    hasSubjectFilter: Boolean,
    onSelectFilter: (GapStatus?) -> Unit,
    onSelectPace: (LearningPaceMode) -> Unit,
    onResetAllFilters: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    KokizCard(
        borderColor = colors.violet.copy(alpha = 0.28f),
        modifier = Modifier.testTag("eksiklerim_control_panel")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = colors.violetBright,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Hız ve Hedef Kontrol Paneli",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "İçerikleri hızına ve hedefine göre filtrele",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkTertiary
                    )
                }
            }
            if (selectedFilter != null || hasSubjectFilter) {
                TextButton(
                    onClick = onResetAllFilters,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("eksiklerim_reset_filters")
                ) {
                    Text(
                        text = "Sıfırla",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.cyanBright
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = colors.surfaceOutlineSubtle)
        Spacer(modifier = Modifier.height(12.dp))

        // Learning Pace Row
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Speed,
                contentDescription = null,
                tint = colors.cyanBright,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Öğrenme Hızın",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LearningPaceMode.entries.forEach { pace ->
                val isSelected = selectedPace == pace
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectPace(pace) },
                    label = {
                        Text(
                            text = pace.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.cyanContainer,
                        selectedLabelColor = colors.cyanBright,
                        containerColor = colors.obsidianIndigo,
                        labelColor = colors.inkSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = colors.surfaceOutlineSubtle,
                        selectedBorderColor = colors.cyan
                    ),
                    modifier = Modifier.testTag("eksiklerim_pace_${pace.key}")
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = selectedPace.dailyTargetNote,
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkTertiary
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Hedef Durumu Filtresi",
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        // 2x2 Tactile Control Grid: Tümü / Öncelikli / Tekrar Edilecek / Tamamlandı
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ControlFilterTile(
                title = "Tümü",
                subtitle = "Tüm içerikler",
                count = totalCount,
                icon = Icons.Rounded.TrackChanges,
                accentColor = colors.violetBright,
                containerColor = colors.violetContainer,
                selected = selectedFilter == null,
                testTag = "eksiklerim_filter_all",
                onClick = { onSelectFilter(null) },
                modifier = Modifier.weight(1f)
            )
            ControlFilterTile(
                title = GapStatus.ACTIVE.displayLabel,
                subtitle = GapStatus.ACTIVE.goalHint,
                count = priorityCount,
                icon = Icons.Rounded.Flag,
                accentColor = colors.amberBright,
                containerColor = colors.amberContainer,
                selected = selectedFilter == GapStatus.ACTIVE,
                testTag = "eksiklerim_filter_priority",
                onClick = { onSelectFilter(GapStatus.ACTIVE) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ControlFilterTile(
                title = GapStatus.REPAIRING.displayLabel,
                subtitle = GapStatus.REPAIRING.goalHint,
                count = reviewCount,
                icon = Icons.Rounded.Refresh,
                accentColor = colors.cyanBright,
                containerColor = colors.cyanContainer,
                selected = selectedFilter == GapStatus.REPAIRING,
                testTag = "eksiklerim_filter_review",
                onClick = { onSelectFilter(GapStatus.REPAIRING) },
                modifier = Modifier.weight(1f)
            )
            ControlFilterTile(
                title = GapStatus.REPAIRED.displayLabel,
                subtitle = GapStatus.REPAIRED.goalHint,
                count = completedCount,
                icon = Icons.Rounded.CheckCircle,
                accentColor = colors.success,
                containerColor = colors.successContainer,
                selected = selectedFilter == GapStatus.REPAIRED,
                testTag = "eksiklerim_filter_completed",
                onClick = { onSelectFilter(GapStatus.REPAIRED) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ControlFilterTile(
    title: String,
    subtitle: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Surface(
        onClick = onClick,
        color = if (selected) containerColor else colors.obsidianIndigo,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor.copy(alpha = 0.7f) else colors.surfaceOutlineSubtle
        ),
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) accentColor else colors.inkTertiary,
                    modifier = Modifier.size(18.dp)
                )
                Surface(
                    color = if (selected) accentColor.copy(alpha = 0.16f) else colors.surfaceCard,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) accentColor else colors.inkSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) colors.inkPrimary else colors.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) accentColor else colors.inkTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = container.copy(alpha = 0.72f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = KokizThemeTokens.colors.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun GapFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.violetContainer,
            selectedLabelColor = colors.violetBright,
            containerColor = colors.surfaceCard,
            labelColor = colors.inkSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = colors.surfaceOutline,
            selectedBorderColor = colors.violet
        )
    )
}

@Composable
private fun GapDetailCard(
    subject: String,
    gap: MisconceptionGapDoc,
    questionText: String?,
    savedNote: String,
    onUpdateStatus: (GapStatus) -> Unit,
    onDelete: () -> Unit,
    onSaveNote: (String) -> Unit,
    onOpenInLab: () -> Unit,
    onOpenPopularYouTube: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val status = GapStatus.fromKey(gap.status)
    val (statusAccent, statusContainer) = when (status) {
        GapStatus.ACTIVE -> colors.amberBright to colors.amberContainer
        GapStatus.REPAIRING -> colors.cyanBright to colors.cyanContainer
        GapStatus.REPAIRED -> colors.success to colors.successContainer
    }

    var editingNote by remember(gap.id) { mutableStateOf(false) }
    var noteDraft by remember(gap.id, savedNote) { mutableStateOf(savedNote) }

    Surface(
        color = colors.obsidianIndigo,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gap_card_${gap.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AccentTag(
                    text = status.displayLabel,
                    accentColor = statusAccent,
                    containerColor = statusContainer
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AccentTag(
                        text = gap.source,
                        accentColor = colors.inkSecondary,
                        containerColor = colors.surfaceCard
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Kaydı sil",
                            tint = colors.inkTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Teşhis Edilen Kök Yanılgı",
                style = MaterialTheme.typography.labelSmall,
                color = statusAccent
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = gap.misconceptionName,
                style = MaterialTheme.typography.titleMedium,
                color = colors.inkPrimary
            )

            if (!questionText.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = colors.surfaceCard,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Takılınan Soru",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.violetBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = questionText,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Kök İpucu: ${gap.rootHint}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Hedef Kazanım: ${gap.learningOutcome}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkTertiary
            )

            if (!gap.aiRepairSummary.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = colors.surfaceCard,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = gap.aiRepairSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.cyanBright,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // --- POPULAR YOUTUBE TOPIC REDIRECT CARD ---
            Spacer(modifier = Modifier.height(12.dp))
            PopularYouTubeVideoButtonCard(
                title = "Popüler YouTube Konu Anlatımı",
                subtitle = "$subject • ${gap.topic} için en çok izlenen video anlatımını aç",
                testTag = "gap_youtube_redirect_${gap.id}",
                onClick = onOpenPopularYouTube
            )

            // --- PERSISTENT PERSONAL NOTES SECTION ---
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = colors.surfaceCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = colors.violetBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Kişisel Notlarım",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.violetBright
                            )
                        }
                        if (!editingNote) {
                            TextButton(
                                onClick = {
                                    noteDraft = savedNote
                                    editingNote = true
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("gap_note_edit_button_${gap.id}")
                            ) {
                                Text(
                                    text = if (savedNote.isBlank()) "Not Ekle" else "Notu Düzenle",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.cyanBright
                                )
                            }
                        }
                    }

                    if (editingNote) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it.take(1000) },
                            placeholder = {
                                Text(
                                    text = "Kendin için çözüm püf noktası, formül veya hatırlatma yaz...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkTertiary
                                )
                            },
                            minLines = 2,
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colors.violet,
                                unfocusedBorderColor = colors.surfaceOutline,
                                focusedTextColor = colors.inkPrimary,
                                unfocusedTextColor = colors.inkPrimary,
                                cursorColor = colors.cyan
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gap_note_input_${gap.id}")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (savedNote.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        onSaveNote("")
                                        noteDraft = ""
                                        editingNote = false
                                    },
                                    border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Sil", color = colors.danger, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    noteDraft = savedNote
                                    editingNote = false
                                },
                                border = BorderStroke(1.dp, colors.surfaceOutline),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Vazgeç", color = colors.inkSecondary, style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = {
                                    onSaveNote(noteDraft)
                                    editingNote = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.violet,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("gap_note_save_${gap.id}")
                            ) {
                                Text("Kaydet", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    } else if (savedNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = savedNote,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary,
                            modifier = Modifier.testTag("gap_note_text_${gap.id}")
                        )
                    } else {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Henüz bu eksik için kişisel bir not eklemedin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkTertiary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = colors.surfaceOutlineSubtle)
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Hedef ve Öncelik Durumu",
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkTertiary
            )
            Spacer(modifier = Modifier.height(6.dp))

            // 3-state direct target status selector (Öncelikli / Tekrar Edilecek / Tamamlandı)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                GapStatus.entries.forEach { targetStatus ->
                    val isCurrent = status == targetStatus
                    val (chipAccent, chipContainer) = when (targetStatus) {
                        GapStatus.ACTIVE -> colors.amberBright to colors.amberContainer
                        GapStatus.REPAIRING -> colors.cyanBright to colors.cyanContainer
                        GapStatus.REPAIRED -> colors.success to colors.successContainer
                    }
                    Surface(
                        onClick = { onUpdateStatus(targetStatus) },
                        color = if (isCurrent) chipContainer else colors.surfaceCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isCurrent) 1.5.dp else 1.dp,
                            color = if (isCurrent) chipAccent else colors.surfaceOutlineSubtle
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("gap_status_${gap.id}_${targetStatus.key}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = targetStatus.displayLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isCurrent) chipAccent else colors.inkSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onOpenInLab,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Science,
                    contentDescription = null,
                    tint = colors.cyanBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "kökiz Lab'da Derin Analiz Et",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PopularYouTubeVideoButtonCard(
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Surface(
        onClick = onClick,
        color = colors.dangerContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.40f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayCircle,
                contentDescription = null,
                tint = colors.danger,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "YouTube'da aç",
                tint = colors.inkSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun openPopularYouTubeSearch(
    context: Context,
    searchQuery: String,
    onError: (String) -> Unit
) {
    val encodedQuery = Uri.encode(searchQuery.trim())
    // sp=CAM%253D sorts YouTube search results by View Count (Most Popular)
    val url = "https://www.youtube.com/results?search_query=$encodedQuery&sp=CAM%253D"
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        onError("YouTube veya web tarayıcısı cihazda açılamadı.")
    }
}
