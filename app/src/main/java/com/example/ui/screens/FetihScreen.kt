package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.KokizSoundSynth
import com.example.data.model.EducationLevel
import com.example.data.model.GuestTrialFeature
import com.example.data.model.SinaptikCatalog
import com.example.data.model.SinaptikLeaderboardEntry
import com.example.data.model.SynapseNode
import com.example.ui.components.AccentTag
import com.example.ui.components.AiTransparencyBadge
import com.example.ui.components.GuestTrialInlineBanner
import com.example.ui.components.KokizCard
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState
import com.example.viewmodel.SinaptikRunState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SinaptikScreen(
    state: KokizUiState,
    onStartRun: (level: EducationLevel, department: String, selectedAreas: List<String>) -> Unit,
    onSubmitAnswer: (Int) -> Pair<Boolean, Boolean>,
    onTimeoutQuestion: () -> Boolean,
    onNextQuestion: () -> Unit,
    onSetPaused: (Boolean) -> Unit,
    onExitToSetup: () -> Unit,
    onUpdateDepartment: (String) -> Unit,
    onBuildLeaderboard: (EducationLevel, String) -> List<SinaptikLeaderboardEntry>,
    onOpenSignUp: () -> Unit,
    onGoToEksiklerim: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val soundSynth = remember { KokizSoundSynth() }
    var muted by remember { mutableStateOf(false) }

    // 0 = Oyna (Setup), 1 = Sıralama (Ranking)
    var setupTab by remember { mutableIntStateOf(0) }

    val isLevelLocked = state.isMemberSignedIn && state.localMember != null
    val profileLevel = state.localMember?.educationLevel ?: EducationLevel.LISE
    var selectedLevel by remember(profileLevel, isLevelLocked) { mutableStateOf(profileLevel) }
    val effectiveLevel = if (isLevelLocked) profileLevel else selectedLevel
    var departmentInput by remember(state.universityDepartment) {
        mutableStateOf(state.universityDepartment)
    }

    val selectedLiseAreas = remember {
        mutableStateListOf("İngilizce", "Matematik", "Fizik")
    }

    val availableUniAreas = remember(departmentInput, state.userSubjects) {
        SinaptikCatalog.universityAreasFor(departmentInput, state.userSubjects)
    }
    val selectedUniAreas = remember {
        mutableStateListOf<String>()
    }
    LaunchedEffect(availableUniAreas) {
        if (selectedUniAreas.isEmpty()) {
            selectedUniAreas.addAll(availableUniAreas.take(3))
        } else {
            // Ensure chosen list stays valid up to 3 items
            val valid = selectedUniAreas.filter { it in availableUniAreas }.take(3)
            selectedUniAreas.clear()
            selectedUniAreas.addAll(valid)
            for (candidate in availableUniAreas) {
                if (selectedUniAreas.size >= 3) break
                if (candidate !in selectedUniAreas) {
                    selectedUniAreas.add(candidate)
                }
            }
        }
    }

    // Ranking tab state
    var rankingLevel by remember(profileLevel) { mutableStateOf(profileLevel) }
    var rankingSubject by remember { mutableStateOf("Genel") }

    val run = state.sinaptik

    if (!run.active && !run.finished) {
        // --- SETUP & RANKING VIEW ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("sinaptik_setup_root"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Header card with dark-scrimmed vortex depth & brain preview badge
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF080810),
                    border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_kokiz_vortex),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xAD06060C), Color(0xF0050508))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Sinaptik Beyin Ağı • Sonsuz Mod",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFF7DD3FC)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Sinaptik",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color(0xFFF8FAFC)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Her doğru cevap beynine yeni bir sinir bağlantısı ekler. 3 canla başla, her 5 soruda +1 can kazan; yanlışlar Eksiklerim'e kaydedilir.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFD4D4E4)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier
                                        .size(62.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(colors.violet.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Psychology,
                                        contentDescription = "Sinaptik beyin ağı simgesi",
                                        tint = Color(0xFFC4B5FD),
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Segmented Tabs: Oyna vs Sıralama
                            Surface(
                                color = Color(0xCC0B0B14),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0x2EFFFFFF))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SinaptikTopTab(
                                        label = "Oyna",
                                        icon = Icons.Rounded.Hub,
                                        selected = setupTab == 0,
                                        testTag = "sinaptik_tab_play",
                                        onClick = { setupTab = 0 },
                                        modifier = Modifier.weight(1f)
                                    )
                                    SinaptikTopTab(
                                        label = "Sıralama (Ranking)",
                                        icon = Icons.Rounded.Leaderboard,
                                        selected = setupTab == 1,
                                        testTag = "sinaptik_tab_ranking",
                                        onClick = { setupTab = 1 },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (setupTab == 0) {
                    // --- OYNA: LEVEL & 3-AREA DYNAMIC SETUP ---
                    KokizCard(borderColor = colors.surfaceOutline) {
                        Text(
                            text = "EĞİTİM KADEMESİ VE ALAN SEÇİMİ",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.violetBright
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isLevelLocked) {
                                "Profil kademesi algılandı ve kilitlendi: ${effectiveLevel.displayLabel}. Üyeler yalnızca kendi eğitim kademesinde yarışır."
                            } else {
                                "Misafir modundasın. Kademeni ve yarışacağın 3 alanı seç; Gemini soruları kademene göre üretsin."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary
                        )

                        if (isLevelLocked) {
                            Spacer(modifier = Modifier.height(8.dp))
                            AccentTag(
                                text = "KADEME KİLİTLİ: ${effectiveLevel.displayLabel.uppercase()}",
                                accentColor = colors.cyanBright,
                                containerColor = colors.cyanContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            EducationLevel.entries.forEach { level ->
                                val selected = effectiveLevel == level
                                val enabled = !isLevelLocked || selected
                                Surface(
                                    onClick = { if (!isLevelLocked) selectedLevel = level },
                                    enabled = enabled,
                                    color = when {
                                        selected -> colors.violetContainer
                                        !enabled -> colors.obsidianBase.copy(alpha = 0.45f)
                                        else -> colors.obsidianBase
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (selected) colors.violetBright else colors.surfaceOutline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("sinaptik_level_${level.key}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isLevelLocked && selected) Icons.Rounded.Lock else Icons.Rounded.School,
                                            contentDescription = null,
                                            tint = when {
                                                selected -> colors.violetBright
                                                !enabled -> colors.inkTertiary.copy(alpha = 0.5f)
                                                else -> colors.inkTertiary
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = level.displayLabel,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = when {
                                                selected -> colors.inkPrimary
                                                !enabled -> colors.inkTertiary.copy(alpha = 0.5f)
                                                else -> colors.inkSecondary
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (effectiveLevel == EducationLevel.LISE) {
                            Text(
                                text = "LİSE ALANLARI (3 ALAN SEÇ • ${selectedLiseAreas.size}/3)",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyanBright
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Seçilen 3 alandan Lise müfredatına uygun sonsuz soru üretilir.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkTertiary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SinaptikCatalog.liseAreas.forEach { area ->
                                    val isSelected = area in selectedLiseAreas
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) {
                                                if (selectedLiseAreas.size > 1) {
                                                    selectedLiseAreas.remove(area)
                                                }
                                            } else {
                                                if (selectedLiseAreas.size >= 3) {
                                                    selectedLiseAreas.removeAt(0)
                                                }
                                                selectedLiseAreas.add(area)
                                            }
                                        },
                                        label = { Text(area) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.cyanContainer,
                                            selectedLabelColor = colors.cyanBright,
                                            containerColor = colors.obsidianBase,
                                            labelColor = colors.inkSecondary
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sinaptik_lise_area_$area")
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "ÜNİVERSİTE BÖLÜMÜN",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyanBright
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = departmentInput,
                                onValueChange = {
                                    departmentInput = it.take(80)
                                    onUpdateDepartment(it)
                                },
                                label = { Text("Bölüm Adı") },
                                placeholder = { Text("Örn: Bilgisayar Mühendisliği") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.violet,
                                    unfocusedBorderColor = colors.surfaceOutline,
                                    focusedTextColor = colors.inkPrimary,
                                    unfocusedTextColor = colors.inkPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sinaptik_department_input")
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SinaptikCatalog.universityDepartmentPresets.forEach { preset ->
                                    FilterChip(
                                        selected = departmentInput.equals(preset, ignoreCase = true),
                                        onClick = {
                                            departmentInput = preset
                                            onUpdateDepartment(preset)
                                        },
                                        label = { Text(preset) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "DERS VE ALANLARIN (3 ALAN SEÇ • ${selectedUniAreas.size}/3)",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.amberBright
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Kayıtlı derslerin ve bölüm alanların Gemini soruları için birleştirildi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkTertiary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                availableUniAreas.forEach { area ->
                                    val isSelected = area in selectedUniAreas
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            if (isSelected) {
                                                if (selectedUniAreas.size > 1) {
                                                    selectedUniAreas.remove(area)
                                                }
                                            } else {
                                                if (selectedUniAreas.size >= 3) {
                                                    selectedUniAreas.removeAt(0)
                                                }
                                                selectedUniAreas.add(area)
                                            }
                                        },
                                        label = { Text(area) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.violetContainer,
                                            selectedLabelColor = colors.violetBright,
                                            containerColor = colors.obsidianBase,
                                            labelColor = colors.inkSecondary
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("sinaptik_uni_area_$area")
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        AiTransparencyBadge(compact = true)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Rules strip
                    KokizCard(
                        containerColor = colors.obsidianIndigo,
                        borderColor = colors.amber.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RuleStatPill("Başlangıç", "3 Can", colors.danger, Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            RuleStatPill("Her 5 Soruda", "+1 Can", colors.success, Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            RuleStatPill("En İyi Skor", "${state.duelBestScore}", colors.amberBright, Modifier.weight(1f))
                        }
                    }

                    if (state.hasUsedGuestTrial(GuestTrialFeature.FETIH)) {
                        Spacer(modifier = Modifier.height(14.dp))
                        GuestTrialInlineBanner(
                            featureName = "Sinaptik",
                            onSignUpClick = onOpenSignUp
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    val chosenAreas = if (effectiveLevel == EducationLevel.LISE) {
                        selectedLiseAreas.toList()
                    } else {
                        selectedUniAreas.toList()
                    }
                    val canLaunch = chosenAreas.size == 3

                    Button(
                        onClick = {
                            soundSynth.muted = muted
                            soundSynth.playStart()
                            onStartRun(effectiveLevel, departmentInput, chosenAreas)
                        },
                        enabled = canLaunch,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.violet,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("sinaptik_start_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (canLaunch) {
                                "Sinaptik Ağını Başlat"
                            } else {
                                "Devam Etmek İçin 3 Alan Seç (${chosenAreas.size}/3)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    // --- RANKING (SIRALAMA) TAB ---
                    SinaptikRankingPanel(
                        state = state,
                        rankingLevel = rankingLevel,
                        onSelectRankingLevel = { newLevel ->
                            rankingLevel = newLevel
                            rankingSubject = "Genel"
                        },
                        rankingSubject = rankingSubject,
                        onSelectRankingSubject = { rankingSubject = it },
                        departmentInput = departmentInput,
                        onBuildLeaderboard = onBuildLeaderboard
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    } else {
        // --- ACTIVE GAMEPLAY & BRAIN NETWORK STAGE ---
        SinaptikGameplayStage(
            state = state,
            run = run,
            muted = muted,
            onToggleMute = {
                muted = !muted
                soundSynth.muted = muted
            },
            onSelectOption = { idx ->
                val (isCorrect, bonusGranted) = onSubmitAnswer(idx)
                if (isCorrect) {
                    if (bonusGranted) {
                        soundSynth.playLifeBonus()
                    } else {
                        soundSynth.playCorrect(run.streak + 1)
                    }
                } else {
                    soundSynth.playHit()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    triggerWrongAnswerVibration(context)
                }
            },
            onTimeoutQuestion = {
                val timedOut = onTimeoutQuestion()
                if (timedOut) {
                    soundSynth.playHit()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    triggerWrongAnswerVibration(context)
                }
            },
            onNextQuestion = { onNextQuestion() },
            onSetPaused = onSetPaused,
            onRestart = {
                soundSynth.playStart()
                onStartRun(run.level, run.department, run.selectedAreas)
            },
            onExitToSetup = onExitToSetup,
            onViewRanking = {
                rankingLevel = run.level
                rankingSubject = "Genel"
                setupTab = 1
                onExitToSetup()
            },
            onGoToEksiklerim = onGoToEksiklerim
        )
    }
}

@Composable
private fun SinaptikTopTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Surface(
        onClick = onClick,
        color = if (selected) colors.violetContainer else Color.Transparent,
        shape = RoundedCornerShape(10.dp),
        border = if (selected) BorderStroke(1.dp, colors.violet.copy(alpha = 0.55f)) else null,
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.violetBright else colors.inkTertiary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) colors.inkPrimary else colors.inkTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RuleStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Surface(
        color = colors.surfaceCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkTertiary,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SinaptikRankingPanel(
    state: KokizUiState,
    rankingLevel: EducationLevel,
    onSelectRankingLevel: (EducationLevel) -> Unit,
    rankingSubject: String,
    onSelectRankingSubject: (String) -> Unit,
    departmentInput: String,
    onBuildLeaderboard: (EducationLevel, String) -> List<SinaptikLeaderboardEntry>
) {
    val colors = KokizThemeTokens.colors
    val subjectFilters = remember(rankingLevel, state.userSubjects, departmentInput) {
        if (rankingLevel == EducationLevel.LISE) {
            listOf("Genel") + SinaptikCatalog.liseAreas
        } else {
            val uniAreas = SinaptikCatalog.universityAreasFor(departmentInput, state.userSubjects)
            (listOf("Genel") + uniAreas).distinct()
        }
    }

    val entries = remember(
        rankingLevel,
        rankingSubject,
        state.sinaptikSubjectBestScores,
        state.duelBestScore,
        state.localMember
    ) {
        onBuildLeaderboard(rankingLevel, rankingSubject)
    }

    val currentUserEntry = entries.firstOrNull { it.isCurrentUser }

    KokizCard(borderColor = colors.amber.copy(alpha = 0.35f)) {
        Text(
            text = "KADEME VE DERS BAZLI SIRALAMA",
            style = MaterialTheme.typography.labelSmall,
            color = colors.amberBright
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Lise ve Üniversite öğrencileri kendi kademesinde ders bazlı puanlarıyla yarışır.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.inkSecondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EducationLevel.entries.forEach { level ->
                val selected = rankingLevel == level
                Surface(
                    onClick = { onSelectRankingLevel(level) },
                    color = if (selected) colors.amberContainer else colors.obsidianBase,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.amberBright else colors.surfaceOutline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("ranking_level_${level.key}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = "${level.displayLabel} Sıralaması",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) colors.amberBright else colors.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subjectFilters.forEach { subject ->
                val selected = rankingSubject.equals(subject, ignoreCase = true)
                FilterChip(
                    selected = selected,
                    onClick = { onSelectRankingSubject(subject) },
                    label = { Text(subject) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.cyanContainer,
                        selectedLabelColor = colors.cyanBright,
                        containerColor = colors.obsidianBase,
                        labelColor = colors.inkSecondary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("ranking_subject_$subject")
                )
            }
        }

        if (currentUserEntry != null) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                color = colors.violetContainer,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, colors.violetBright.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SENİN SIRAN (${rankingLevel.displayLabel.uppercase()} • $rankingSubject)",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.violetBright
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "#${currentUserEntry.rank}  •  ${currentUserEntry.score} Puan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = colors.amberBright,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            entries.forEach { entry ->
                val medalColor = when (entry.rank) {
                    1 -> colors.amberBright
                    2 -> colors.cyanBright
                    3 -> colors.violetBright
                    else -> colors.inkTertiary
                }
                Surface(
                    color = if (entry.isCurrentUser) colors.cyanContainer.copy(alpha = 0.55f) else colors.obsidianBase,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (entry.isCurrentUser) colors.cyanBright else colors.surfaceOutlineSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(medalColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${entry.rank}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = medalColor
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = entry.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary,
                                    fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = "${entry.level.displayLabel} • ${entry.subject}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkTertiary
                                )
                            }
                        }
                        Text(
                            text = "${entry.score} P",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (entry.isCurrentUser) colors.cyanBright else colors.inkPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SinaptikGameplayStage(
    state: KokizUiState,
    run: SinaptikRunState,
    muted: Boolean,
    onToggleMute: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onTimeoutQuestion: () -> Unit,
    onNextQuestion: () -> Unit,
    onSetPaused: (Boolean) -> Unit,
    onRestart: () -> Unit,
    onExitToSetup: () -> Unit,
    onViewRanking: () -> Unit,
    onGoToEksiklerim: () -> Unit
) {
    val colors = KokizThemeTokens.colors

    BackHandler(enabled = true) {
        if (!run.finished && !run.paused) {
            onSetPaused(true)
        } else {
            onExitToSetup()
        }
    }

    var animTime by remember { mutableFloatStateOf(0f) }
    var shakeIntensity by remember { mutableFloatStateOf(0f) }
    var flashAlpha by remember { mutableFloatStateOf(0f) }
    var flashColor by remember { mutableStateOf(Color.Transparent) }
    var lastObservedAnswered by remember { mutableIntStateOf(0) }

    // 30-second countdown per question (pauses on pause or answer selection)
    var secondsRemaining by remember(run.currentQuestion?.id, run.currentIndex, run.active) {
        mutableIntStateOf(30)
    }
    LaunchedEffect(
        run.active,
        run.finished,
        run.paused,
        run.loadingInitial,
        run.currentQuestion?.id,
        run.currentIndex,
        run.selectedOptionIndex
    ) {
        if (!run.active || run.finished || run.paused || run.loadingInitial ||
            run.currentQuestion == null || run.selectedOptionIndex != null
        ) {
            return@LaunchedEffect
        }
        while (secondsRemaining > 0) {
            kotlinx.coroutines.delay(1000L)
            secondsRemaining -= 1
        }
        if (secondsRemaining <= 0) {
            onTimeoutQuestion()
        }
    }

    LaunchedEffect(run.questionsAnswered) {
        if (run.questionsAnswered > lastObservedAnswered) {
            lastObservedAnswered = run.questionsAnswered
            if (run.lastFeedbackGood) {
                flashColor = Color(0xFF10B981)
                flashAlpha = 0.18f
            } else {
                flashColor = Color(0xFFF43F5E)
                flashAlpha = 0.28f
                shakeIntensity = 14f
            }
        }
    }

    LaunchedEffect(run.active, run.paused) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            if (!run.paused) {
                animTime += dt
                shakeIntensity *= exp(-10f * dt)
                flashAlpha = (flashAlpha - dt * 1.4f).coerceAtLeast(0f)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sinaptik_gameplay_root"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // --- TOP HUD: LIVES, 5-QUESTION BONUS PROGRESS, SCORE, CONTROLS ---
            Surface(
                color = colors.surfaceCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, colors.surfaceOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Lives Counter
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.testTag("sinaptik_lives_counter")
                        ) {
                            val totalIcons = maxOf(3, run.lives)
                            repeat(totalIcons) { i ->
                                val activeLife = i < run.lives
                                Icon(
                                    imageVector = if (activeLife) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (activeLife) "Can aktif" else "Can boş",
                                    tint = if (activeLife) colors.danger else colors.surfaceOutline,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${run.lives} Can",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.inkPrimary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AccentTag(
                                text = "${run.score} P",
                                accentColor = colors.cyanBright,
                                containerColor = colors.cyanContainer
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sinaptik_mute_button")
                            ) {
                                Icon(
                                    imageVector = if (muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = if (muted) "Sesi aç" else "Sesi kapat",
                                    tint = colors.inkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { onSetPaused(!run.paused) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("sinaptik_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (run.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = "Duraklat",
                                    tint = colors.inkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val untilBonus = 5 - (run.questionsAnswered % 5)
                    val timerColor = when {
                        secondsRemaining <= 5 -> colors.danger
                        secondsRemaining <= 12 -> colors.amberBright
                        else -> colors.cyanBright
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Soru #${run.currentIndex + 1} (Sonsuz) • ${run.level.displayLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = timerColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, timerColor.copy(alpha = 0.45f)),
                                modifier = Modifier.testTag("sinaptik_timer_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Kalan süre",
                                        tint = timerColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "$secondsRemaining sn",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = timerColor
                                    )
                                }
                            }
                            Text(
                                text = "+1 Can için $untilBonus soru",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.success,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (secondsRemaining / 30f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = timerColor,
                        trackColor = colors.surfaceHighlight
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- ANIMATED SINAPTIK BRAIN NETWORK STAGE ---
            Surface(
                color = colors.obsidianDeep,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(
                    1.2.dp,
                    if (run.lastFeedbackGood) colors.violet.copy(alpha = 0.45f) else colors.danger.copy(alpha = 0.55f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    SinaptikBrainCanvas(
                        connections = run.connections,
                        animTime = animTime,
                        shakeIntensity = shakeIntensity,
                        flashColor = flashColor,
                        flashAlpha = flashAlpha,
                        isDarkTheme = colors.isDark,
                        healthyColor = colors.cyanBright,
                        coreColor = colors.violetBright,
                        damagedColor = colors.danger,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Network legend overlay
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AccentTag(
                            text = "Sinaps: ${run.healthyConnectionsCount}",
                            accentColor = colors.cyanBright,
                            containerColor = colors.surfaceCard.copy(alpha = 0.88f)
                        )
                        if (run.damagedConnectionsCount > 0) {
                            AccentTag(
                                text = "Hasarlı: ${run.damagedConnectionsCount}",
                                accentColor = colors.danger,
                                containerColor = colors.surfaceCard.copy(alpha = 0.88f)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = run.lastLifeBonusAwarded,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            AccentTag(
                                text = "+1 CAN KAZANILDI (${run.questionsAnswered}. SORU)",
                                accentColor = colors.success,
                                containerColor = colors.successContainer
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // --- QUESTION & 3 OPTIONS ---
            if (run.loadingInitial) {
                KokizCard(borderColor = colors.violet.copy(alpha = 0.4f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = colors.violetBright,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Gemini ${run.level.displayLabel} için seçtiğin 3 alanda sinaptik soruları hazırlıyor...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = run.selectedAreas.joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.cyanBright
                        )
                    }
                }
            } else {
                val question = run.currentQuestion
                if (question != null) {
                    KokizCard(borderColor = colors.surfaceOutline) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AccentTag(
                                text = question.area,
                                accentColor = colors.amberBright,
                                containerColor = colors.amberContainer
                            )
                            Text(
                                text = if (question.isAiGenerated) "Gemini Uyarlamalı" else "Çevrimdışı Havuz",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkTertiary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = question.question,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.inkPrimary
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val optionLetters = listOf("A", "B", "C")
                        val isAnswered = run.selectedOptionIndex != null

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            question.options.forEachIndexed { idx, optText ->
                                val isChosen = run.selectedOptionIndex == idx
                                val isCorrectOpt = question.correctIndex == idx

                                val containerColor = when {
                                    !isAnswered -> colors.obsidianBase
                                    isCorrectOpt -> colors.successContainer
                                    isChosen -> colors.dangerContainer
                                    else -> colors.obsidianBase.copy(alpha = 0.65f)
                                }
                                val borderColor = when {
                                    !isAnswered -> colors.surfaceOutline
                                    isCorrectOpt -> colors.success
                                    isChosen -> colors.danger
                                    else -> colors.surfaceOutlineSubtle
                                }

                                Surface(
                                    onClick = {
                                        if (!isAnswered && !run.paused) {
                                            onSelectOption(idx)
                                        }
                                    },
                                    enabled = !isAnswered && !run.paused,
                                    color = containerColor,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("sinaptik_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(borderColor.copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.inkPrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = optText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.inkPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isAnswered && isCorrectOpt) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Doğru",
                                                tint = colors.success,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else if (isAnswered && isChosen) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Yanlış",
                                                tint = colors.danger,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (isAnswered && run.lastFeedback != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                color = if (run.lastFeedbackGood) colors.successContainer else colors.dangerContainer,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (run.lastFeedbackGood) colors.success.copy(alpha = 0.55f) else colors.danger.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = run.lastFeedback,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.inkPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (!run.lastFeedbackGood) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Kök İpucu: ${question.rootHint}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.inkSecondary
                                        )
                                    }
                                }
                            }

                            if (!run.finished) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onNextQuestion,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.violet,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("sinaptik_next_question_button")
                                ) {
                                    Text(
                                        text = "Sonraki Soru",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        AiTransparencyBadge(compact = true)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // --- PAUSED OR GAME OVER MODAL OVERLAY ---
        if (run.paused && !run.finished) {
            SinaptikOverlayDialog(
                title = "Sinaptik Duraklatıldı",
                subtitle = "Skor: ${run.score}  •  Can: ${run.lives}  •  Sağlam Sinaps: ${run.healthyConnectionsCount}",
                primaryLabel = "Devam Et",
                onPrimary = { onSetPaused(false) },
                secondaryLabel = "Baştan Başlat",
                onSecondary = onRestart,
                tertiaryLabel = "Kurulum ve Sıralamaya Dön",
                onTertiary = onExitToSetup
            )
        } else if (run.finished) {
            SinaptikOverlayDialog(
                title = "Canlar Tükendi",
                subtitle = "Skor: ${run.score}  •  Çözülen: ${run.questionsAnswered} Soru  •  Sağlam Bağ: ${run.healthyConnectionsCount}  •  Hasarlı: ${run.damagedConnectionsCount}",
                caughtMisconceptions = run.caughtMisconceptions,
                primaryLabel = "Tekrar Oyna",
                onPrimary = onRestart,
                secondaryLabel = "Sıralamayı Gör",
                onSecondary = onViewRanking,
                tertiaryLabel = "Eksiklerim'e Git",
                onTertiary = onGoToEksiklerim
            )
        }
    }
}

@Composable
private fun SinaptikBrainCanvas(
    connections: List<SynapseNode>,
    animTime: Float,
    shakeIntensity: Float,
    flashColor: Color,
    flashAlpha: Float,
    isDarkTheme: Boolean,
    healthyColor: Color,
    coreColor: Color,
    damagedColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val shakeX = if (shakeIntensity > 0.35f) sin(animTime * 42f) * shakeIntensity else 0f
        val shakeY = if (shakeIntensity > 0.35f) cos(animTime * 51f) * shakeIntensity * 0.6f else 0f

        val bgTop = if (isDarkTheme) Color(0xFF05060C) else Color(0xFF15192B)
        val bgBottom = if (isDarkTheme) Color(0xFF0B1022) else Color(0xFF1F2740)
        drawRect(
            brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom))
        )

        val cx = size.width * 0.5f + shakeX
        val cy = size.height * 0.52f + shakeY
        val maxRadius = (size.minDimension * 0.44f).coerceAtLeast(48f)

        // Concentric neural grid rings
        for (ring in 1..3) {
            drawCircle(
                color = coreColor.copy(alpha = 0.12f),
                radius = maxRadius * (ring / 3f),
                center = Offset(cx, cy),
                style = Stroke(width = 1.2f)
            )
        }

        // Draw Synapse Connections & Outer Nodes
        connections.forEachIndexed { idx, node ->
            val rad = (node.angleDeg * PI / 180.0).toFloat()
            val ringFactor = (0.42f + (node.ringLayer.coerceAtMost(3) * 0.19f)).coerceAtMost(0.96f)
            val dist = maxRadius * ringFactor
            val nx = cx + cos(rad) * dist
            val ny = cy + sin(rad) * dist

            val lineColor = if (node.isDamaged) damagedColor else healthyColor
            if (node.isDamaged) {
                // Cracked jagged axon line for wrong answers
                val midX = (cx + nx) * 0.5f + sin(idx * 2.3f) * 10.dp.toPx()
                val midY = (cy + ny) * 0.5f + cos(idx * 2.1f) * 10.dp.toPx()
                val jagged = Path().apply {
                    moveTo(cx, cy)
                    lineTo(midX, midY)
                    lineTo(nx, ny)
                }
                drawPath(
                    path = jagged,
                    color = damagedColor.copy(alpha = 0.72f),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), animTime * 20f)
                    )
                )
                drawCircle(
                    color = damagedColor.copy(alpha = 0.25f),
                    radius = 10.dp.toPx(),
                    center = Offset(nx, ny)
                )
                drawCircle(
                    color = damagedColor,
                    radius = 5.dp.toPx(),
                    center = Offset(nx, ny),
                    style = Stroke(width = 2.dp.toPx())
                )
            } else {
                // Smooth glowing synaptic axon
                drawLine(
                    color = lineColor.copy(alpha = 0.65f),
                    start = Offset(cx, cy),
                    end = Offset(nx, ny),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                // Traveling synaptic signal pulse along the axon
                val pulseT = ((animTime * 0.65f + idx * 0.19f) % 1f)
                val px = cx + (nx - cx) * pulseT
                val py = cy + (ny - cy) * pulseT
                drawCircle(
                    color = Color.White.copy(alpha = 0.85f),
                    radius = 2.2.dp.toPx(),
                    center = Offset(px, py)
                )
                // Outer synapse neuron
                drawCircle(
                    color = lineColor.copy(alpha = 0.24f),
                    radius = 9.5.dp.toPx(),
                    center = Offset(nx, ny)
                )
                drawCircle(
                    color = lineColor,
                    radius = 4.8.dp.toPx(),
                    center = Offset(nx, ny)
                )
            }
        }

        // Central Brain Core (Dual Hemispheres + Corpus Bridge)
        val pulseScale = 1f + sin(animTime * 2.8f) * 0.05f
        val coreR = 24.dp.toPx() * pulseScale

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(coreColor.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(cx, cy),
                radius = coreR * 2.2f
            ),
            center = Offset(cx, cy),
            radius = coreR * 2.2f
        )

        // Left & right stylized brain hemispheres
        val lobeOffset = coreR * 0.44f
        drawCircle(
            color = coreColor.copy(alpha = 0.88f),
            radius = coreR * 0.78f,
            center = Offset(cx - lobeOffset, cy)
        )
        drawCircle(
            color = coreColor.copy(alpha = 0.88f),
            radius = coreR * 0.78f,
            center = Offset(cx + lobeOffset, cy)
        )
        // Outer luminous brain rim & neural center
        drawCircle(
            color = healthyColor.copy(alpha = 0.85f),
            radius = coreR * 0.78f,
            center = Offset(cx - lobeOffset, cy),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawCircle(
            color = healthyColor.copy(alpha = 0.85f),
            radius = coreR * 0.78f,
            center = Offset(cx + lobeOffset, cy),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawLine(
            color = Color.White.copy(alpha = 0.75f),
            start = Offset(cx, cy - coreR * 0.65f),
            end = Offset(cx, cy + coreR * 0.65f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        if (flashAlpha > 0.01f) {
            drawRect(color = flashColor.copy(alpha = flashAlpha))
        }
    }
}

@Composable
private fun SinaptikOverlayDialog(
    title: String,
    subtitle: String,
    caughtMisconceptions: List<String> = emptyList(),
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
    tertiaryLabel: String? = null,
    onTertiary: (() -> Unit)? = null
) {
    val colors = KokizThemeTokens.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC050508)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = colors.obsidianIndigo,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.2.dp, colors.violet),
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.Psychology,
                    contentDescription = null,
                    tint = colors.cyanBright,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.cyanBright,
                    textAlign = TextAlign.Center
                )

                if (caughtMisconceptions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = colors.obsidianDeep,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "EKSİKLERİM'E KAYDEDİLEN YANILGILAR",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.amberBright
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            caughtMisconceptions.forEach { m ->
                                Text(
                                    text = "- $m",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onPrimary,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.violet,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(imageVector = Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(primaryLabel)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onSecondary,
                    border = BorderStroke(1.dp, colors.surfaceOutline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(secondaryLabel, color = colors.inkPrimary)
                }
                if (tertiaryLabel != null && onTertiary != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onTertiary,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(tertiaryLabel, color = colors.cyanBright)
                    }
                }
            }
        }
    }
}

private fun triggerWrongAnswerVibration(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(145L, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(
                        VibrationEffect.createOneShot(145L, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(145L)
                }
            }
        }
    } catch (_: Exception) {
        // Ignore if device has no vibrator hardware
    }
}
