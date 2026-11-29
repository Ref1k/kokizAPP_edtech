package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DemoSeedData
import com.example.data.model.AiUiState
import com.example.data.model.AkisSubMode
import com.example.data.model.GuestTrialFeature
import com.example.data.model.QuestionCard
import com.example.ui.components.AccentTag
import com.example.ui.components.AiDisclaimerStrip
import com.example.ui.components.GuestTrialInlineBanner
import com.example.ui.components.KokizCard
import com.example.ui.components.KokizWordmarkLogo
import com.example.ui.components.YouTubeTopicVideoCard
import com.example.ui.components.launchPopularYouTubeSearch
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState

@Composable
fun AkisScreen(
    state: KokizUiState,
    onSelectSubMode: (AkisSubMode) -> Unit,
    onContinuousTopicChanged: (String) -> Unit,
    onStartContinuous: (String) -> Unit,
    onSelectContinuousOption: (Int) -> Unit,
    onContinuousReasoningChanged: (String) -> Unit,
    onSubmitContinuousAnswer: () -> Unit,
    onRequestContinuousAiDiagnosis: () -> Unit,
    onNextContinuousQuestion: () -> Unit,
    onFinishContinuous: () -> Unit,
    onResetContinuous: () -> Unit,
    onQuickScanScopeChanged: (String) -> Unit,
    onStartQuickScan: (String) -> Unit,
    onSelectQuickScanOption: (Int) -> Unit,
    onNextQuickScanOrFinish: () -> Unit,
    onResetQuickScan: () -> Unit,
    onOpenQuestionInLab: (QuestionCard) -> Unit,
    onGoToEksiklerim: () -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenSignUp: () -> Unit
) {
    val colors = KokizThemeTokens.colors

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
                text = "DOĞRUDAN AKIŞ • KAVRAMSAL ÇÖZÜM",
                accentColor = colors.cyanBright,
                containerColor = colors.cyanContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Akış",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "İster Bitir diyene kadar kesintisiz soru çöz, ister 10 soruluk Hızlı Tarama Denemesiyle zayıf noktalarını çıkar.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Mode Switcher: Sürekli Akış vs Hızlı Tarama Denemesi
            Surface(
                color = colors.obsidianDeep,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AkisSubMode.entries.forEach { mode ->
                        val selected = state.akisSubMode == mode
                        val icon = if (mode == AkisSubMode.CONTINUOUS) {
                            Icons.Rounded.Timeline
                        } else {
                            Icons.Rounded.FactCheck
                        }
                        Surface(
                            onClick = { onSelectSubMode(mode) },
                            color = if (selected) colors.violetContainer else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            border = if (selected) BorderStroke(1.dp, colors.violet.copy(alpha = 0.55f)) else null,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("akis_mode_${mode.key}")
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
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) colors.inkPrimary else colors.inkTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedContent(
                targetState = state.akisSubMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "akis_submode_transition"
            ) { subMode ->
                when (subMode) {
                    AkisSubMode.CONTINUOUS -> ContinuousAkisView(
                        state = state,
                        onTopicChanged = onContinuousTopicChanged,
                        onStartContinuous = onStartContinuous,
                        onSelectOption = onSelectContinuousOption,
                        onReasoningChanged = onContinuousReasoningChanged,
                        onSubmitAnswer = onSubmitContinuousAnswer,
                        onRequestAiDiagnosis = onRequestContinuousAiDiagnosis,
                        onNextQuestion = onNextContinuousQuestion,
                        onFinish = onFinishContinuous,
                        onReset = onResetContinuous,
                        onOpenQuestionInLab = onOpenQuestionInLab,
                        onGoToEksiklerim = onGoToEksiklerim,
                        onOpenSignUp = onOpenSignUp
                    )

                    AkisSubMode.QUICK_SCAN -> QuickScanView(
                        state = state,
                        onScopeChanged = onQuickScanScopeChanged,
                        onStartQuickScan = onStartQuickScan,
                        onSelectOption = onSelectQuickScanOption,
                        onNextOrFinish = onNextQuickScanOrFinish,
                        onReset = onResetQuickScan,
                        onGoToEksiklerim = onGoToEksiklerim,
                        onShowMessage = onShowMessage,
                        onOpenSignUp = onOpenSignUp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ContinuousAkisView(
    state: KokizUiState,
    onTopicChanged: (String) -> Unit,
    onStartContinuous: (String) -> Unit,
    onSelectOption: (Int) -> Unit,
    onReasoningChanged: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onRequestAiDiagnosis: () -> Unit,
    onNextQuestion: () -> Unit,
    onFinish: () -> Unit,
    onReset: () -> Unit,
    onOpenQuestionInLab: (QuestionCard) -> Unit,
    onGoToEksiklerim: () -> Unit,
    onOpenSignUp: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val session = state.continuousAkis

    val suggestedTopics = remember(state.userSubjects) {
        val fromSubjects = state.userSubjects.map { it.name }
        (fromSubjects + listOf(
            DemoSeedData.TOPIC_TUREV,
            DemoSeedData.TOPIC_NEWTON,
            "Kimyasal Denge",
            "Elektrik Akımı",
            "Paragrafta Anlam"
        )).distinct().take(8)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        when {
            !session.sessionActive && !session.sessionFinished -> {
                // Direct Topic Selection & Start Card
                KokizCard {
                    Text(
                        text = "NEREDEN SORU ÇÖZMEK İSTERSİN?",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.violetBright
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Çalışmak istediğin konuyu veya dersi seç ya da aşağıya yaz. Bitir diyene kadar art arda yeni sorular gelir.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestedTopics.forEach { topic ->
                            TopicChip(
                                label = topic,
                                selected = session.topicPrompt.equals(topic, ignoreCase = true),
                                onClick = { onTopicChanged(topic) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = session.topicPrompt,
                        onValueChange = onTopicChanged,
                        label = { Text("Konu veya Ders Adı") },
                        placeholder = {
                            Text(
                                text = "Örn: Türev ekstremum, Newton yasaları, Olasılık, Optikler...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkTertiary
                            )
                        },
                        singleLine = true,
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
                            .testTag("akis_continuous_topic_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onStartContinuous(session.topicPrompt) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.violet,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("akis_continuous_start_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sürekli Çözüme Başla",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (state.hasUsedGuestTrial(GuestTrialFeature.AKIS)) {
                        Spacer(modifier = Modifier.height(14.dp))
                        GuestTrialInlineBanner(
                            featureName = "Sürekli Akış",
                            onSignUpClick = onOpenSignUp
                        )
                    }
                }
            }

            session.sessionFinished -> {
                // Finished Session Summary Card
                val accuracy = if (session.solvedCount > 0) {
                    ((session.correctCount * 100f) / session.solvedCount).toInt()
                } else {
                    0
                }
                KokizCard(borderColor = colors.cyan.copy(alpha = 0.55f)) {
                    AccentTag(
                        text = "SÜREKLİ AKIŞ ÖZETİ",
                        accentColor = colors.cyanBright,
                        containerColor = colors.cyanContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Oturum Tamamlandı",
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Konu: ${session.topicPrompt}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryStatBox("Çözülen", "${session.solvedCount}", colors.violetBright, Modifier.weight(1f))
                        SummaryStatBox("Doğru", "${session.correctCount}", colors.success, Modifier.weight(1f))
                        SummaryStatBox("İsabet", "%$accuracy", colors.cyanBright, Modifier.weight(1f))
                    }

                    if (session.caughtMisconceptions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            color = colors.obsidianIndigo,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "EKSİKLERİM'E KAYDEDİLEN YANILGILAR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.amberBright
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                session.caughtMisconceptions.forEach { name ->
                                    Text(
                                        text = "- $name",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.inkPrimary,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onGoToEksiklerim,
                            border = BorderStroke(1.dp, colors.surfaceOutline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Eksiklerim'e Git", color = colors.inkPrimary, maxLines = 1)
                        }
                        Button(
                            onClick = onReset,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.violet,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Yeni Konu Seç", maxLines = 1)
                        }
                    }
                }
            }

            else -> {
                // Active Continuous Question Session
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.topicPrompt.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyanBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Soru #${session.currentIndex + 1}  •  Çözülen: ${session.solvedCount}  •  Doğru: ${session.correctCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkTertiary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = onFinish,
                        border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("akis_finish_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = null,
                            tint = colors.danger,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Bitir",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.danger,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (session.loadingInitial) {
                    KokizCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = colors.violetBright)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Gemini '${session.topicPrompt}' konusunda sürekli soru akışını hazırlıyor...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    val question = session.currentQuestion
                    val optionLetters = listOf("A", "B", "C", "D")
                    if (question != null) {
                        KokizCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccentTag(
                                    text = question.subject.uppercase(),
                                    accentColor = colors.violetBright,
                                    containerColor = colors.violetContainer
                                )
                                AccentTag(
                                    text = question.difficulty,
                                    accentColor = colors.cyanBright,
                                    containerColor = colors.cyanContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = question.topic,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkTertiary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.inkPrimary
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            question.options.forEachIndexed { idx, optionText ->
                                val isSelected = session.selectedOptionIndex == idx
                                val isCorrectOption = idx == question.answer
                                val borderColor = when {
                                    session.answerSubmitted && isCorrectOption -> colors.success
                                    session.answerSubmitted && isSelected && !isCorrectOption -> colors.danger
                                    isSelected -> colors.violet
                                    else -> colors.surfaceOutline
                                }
                                val bgColor = when {
                                    session.answerSubmitted && isCorrectOption -> colors.successContainer.copy(alpha = 0.65f)
                                    session.answerSubmitted && isSelected && !isCorrectOption -> colors.dangerContainer.copy(alpha = 0.65f)
                                    isSelected -> colors.violetContainer.copy(alpha = 0.7f)
                                    else -> colors.obsidianIndigo
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgColor,
                                    border = BorderStroke(1.2.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .clickable(enabled = !session.answerSubmitted) {
                                            onSelectOption(idx)
                                        }
                                        .testTag("akis_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected || (session.answerSubmitted && isCorrectOption)) {
                                                        borderColor.copy(alpha = 0.25f)
                                                    } else {
                                                        colors.surfaceCard
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected || (session.answerSubmitted && isCorrectOption)) {
                                                    colors.inkPrimary
                                                } else {
                                                    colors.inkTertiary
                                                }
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = optionText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.inkPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (!session.answerSubmitted) {
                                Button(
                                    onClick = onSubmitAnswer,
                                    enabled = session.selectedOptionIndex != null,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.violet,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("akis_submit_button")
                                ) {
                                    Text(
                                        text = "Yanıtı Kontrol Et",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }

                        // Diagnosis & Root Hint Feedback
                        AnimatedVisibility(visible = session.answerSubmitted) {
                            val selected = session.selectedOptionIndex ?: -1
                            val isCorrect = selected == question.answer
                            val diagnostic = question.optionDiagnostics[selected]

                            Column(modifier = Modifier.padding(top = 16.dp)) {
                                KokizCard(
                                    borderColor = if (isCorrect) colors.success.copy(alpha = 0.6f) else colors.amber.copy(alpha = 0.6f)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = if (isCorrect) colors.success else colors.amberBright,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = if (isCorrect) {
                                                    "Doğru Kavramsal Karar"
                                                } else {
                                                    "Kök Yanılgı Teşhisi: ${diagnostic?.misconceptionName ?: "Kavram Yanılgısı"}"
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isCorrect) colors.success else colors.amberBright
                                            )
                                            if (!isCorrect) {
                                                Text(
                                                    text = "Bu teşhis Eksiklerim haritana eklendi.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.inkTertiary
                                                )
                                            }
                                        }
                                    }

                                    if (!isCorrect && diagnostic != null) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = diagnostic.briefExplanation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.inkPrimary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = colors.surfaceOutlineSubtle)
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(verticalAlignment = Alignment.Top) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = colors.cyanBright,
                                            modifier = Modifier
                                                .padding(top = 2.dp)
                                                .size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "KÖK İPUCU",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.cyanBright
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = question.rootHint,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.inkSecondary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Surface(
                                        color = colors.obsidianIndigo,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "HEDEF KAZANIM",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.violetBright
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = question.learningOutcome,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.inkSecondary
                                            )
                                        }
                                    }

                                    if (!isCorrect) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        HorizontalDivider(color = colors.surfaceOutlineSubtle)
                                        Spacer(modifier = Modifier.height(14.dp))

                                        Text(
                                            text = "Neden bu şıkkı seçtin? (İsteğe bağlı, anonim analiz)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.inkPrimary
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))

                                        OutlinedTextField(
                                            value = session.studentReasoning,
                                            onValueChange = onReasoningChanged,
                                            placeholder = {
                                                Text(
                                                    text = "Kısa açıklamanı yaz; AI neden bu yanılgıya düştüğünü açsın.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = colors.inkTertiary
                                                )
                                            },
                                            minLines = 2,
                                            maxLines = 4,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = colors.violet,
                                                unfocusedBorderColor = colors.surfaceOutline,
                                                focusedTextColor = colors.inkPrimary,
                                                unfocusedTextColor = colors.inkPrimary,
                                                cursorColor = colors.cyan
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("akis_reasoning_input")
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Button(
                                            onClick = onRequestAiDiagnosis,
                                            enabled = session.aiState !is AiUiState.Loading,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.cyan,
                                                contentColor = if (colors.isDark) Color(0xFF031521) else Color.White
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("akis_ai_diagnose_button")
                                        ) {
                                            if (session.aiState is AiUiState.Loading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    color = if (colors.isDark) Color(0xFF031521) else Color.White,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Kök yanılgı analiz ediliyor...")
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Kök Yanılgıyı Derin Analiz Et",
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        when (val aiState = session.aiState) {
                                            is AiUiState.Error -> {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Surface(
                                                    color = colors.dangerContainer,
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.5f))
                                                ) {
                                                    Text(
                                                        text = aiState.message,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = colors.inkPrimary,
                                                        modifier = Modifier.padding(12.dp)
                                                    )
                                                }
                                            }

                                            is AiUiState.Success -> {
                                                val res = aiState.result
                                                Spacer(modifier = Modifier.height(14.dp))
                                                Surface(
                                                    color = colors.obsidianIndigo,
                                                    shape = RoundedCornerShape(16.dp),
                                                    border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.45f))
                                                ) {
                                                    Column(modifier = Modifier.padding(14.dp)) {
                                                        if (res.isLocalFallback) {
                                                            AccentTag(
                                                                text = "YEREL GÜVENLİ YEDEK",
                                                                accentColor = colors.amberBright,
                                                                containerColor = colors.amberContainer
                                                            )
                                                            Spacer(modifier = Modifier.height(6.dp))
                                                        }
                                                        Text(
                                                            text = "DERİN TEŞHİS: ${res.misconceptionName}",
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = colors.cyanBright
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Text(
                                                            text = res.cognitiveTrigger,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = colors.inkPrimary
                                                        )
                                                        Spacer(modifier = Modifier.height(10.dp))
                                                        Text(
                                                            text = "KARŞI ÖRNEK",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = colors.amberBright
                                                        )
                                                        Spacer(modifier = Modifier.height(3.dp))
                                                        Text(
                                                            text = res.counterExample,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = colors.inkSecondary
                                                        )
                                                        Spacer(modifier = Modifier.height(10.dp))
                                                        Text(
                                                            text = "ONARIM ADIMLARI",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = colors.violetBright
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        res.repairSteps.forEachIndexed { stepIdx, step ->
                                                            Text(
                                                                text = "${stepIdx + 1}. $step",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = colors.inkSecondary,
                                                                modifier = Modifier.padding(vertical = 2.dp)
                                                            )
                                                        }
                                                        Spacer(modifier = Modifier.height(10.dp))
                                                        AiDisclaimerStrip()
                                                    }
                                                }
                                            }

                                            else -> Unit
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onOpenQuestionInLab(question) },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, colors.surfaceOutline),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("akis_open_lab_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Science,
                                                contentDescription = null,
                                                tint = colors.cyanBright,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            KokizWordmarkLogo(height = 14.dp)
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text("Lab", color = colors.inkPrimary, maxLines = 1)
                                        }

                                        Button(
                                            onClick = onNextQuestion,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.violet,
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("akis_next_button")
                                        ) {
                                            Text("Sonraki Soru", maxLines = 1)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                if (state.hasUsedGuestTrial(GuestTrialFeature.AKIS)) {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    GuestTrialInlineBanner(
                                        featureName = "Akış",
                                        onSignUpClick = onOpenSignUp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickScanView(
    state: KokizUiState,
    onScopeChanged: (String) -> Unit,
    onStartQuickScan: (String) -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextOrFinish: () -> Unit,
    onReset: () -> Unit,
    onGoToEksiklerim: () -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenSignUp: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val context = LocalContext.current
    val scan = state.quickScan
    val scopeChips = remember(state.userSubjects) {
        val fromSubjects = state.userSubjects.map { it.name }
        (fromSubjects + listOf("TYT Matematik", "AYT Fizik", "Kimyasal Denge", "İngilizce Dil Bilgisi"))
            .distinct()
            .take(7)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        when {
            scan.report != null -> {
                val report = scan.report
                KokizCard(
                    borderColor = colors.cyan.copy(alpha = 0.55f),
                    modifier = Modifier.testTag("quick_scan_report_card")
                ) {
                    AccentTag(
                        text = "HIZLI TARAMA DENEMESİ RAPORU",
                        accentColor = colors.cyanBright,
                        containerColor = colors.cyanContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${report.correctCount} / ${report.questions.size} Doğru",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kapsam: ${report.scopePrompt}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.violetBright
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = report.overallSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )

                    if (report.deficiencies.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            color = colors.amberContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tespit edilen ${report.deficiencies.size} eksik konu otomatik olarak Eksiklerim listene eklendi. Aşağıdaki YouTube kartlarından doğrudan konu anlatımı açabilirsin.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "EKSİK KONULAR VE YOUTUBE KONU ANLATIMLARI",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amberBright
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        report.deficiencies.forEachIndexed { idx, def ->
                            KokizCard(
                                containerColor = colors.obsidianIndigo,
                                borderColor = colors.surfaceOutline,
                                contentPadding = PaddingValues(14.dp),
                                modifier = Modifier.padding(vertical = 5.dp)
                            ) {
                                AccentTag(
                                    text = "${def.subject} • ${def.topic}",
                                    accentColor = colors.violetBright,
                                    containerColor = colors.violetContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = def.misconceptionName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Seçimin: ${def.selectedOptionText}  |  Doğru: ${def.correctOptionText}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkTertiary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = def.rootHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                YouTubeTopicVideoCard(
                                    title = "${def.topic} — Konu Anlatımı",
                                    subtitle = "${def.misconceptionName} için en popüler YouTube anlatımlarını aç.",
                                    testTag = "quick_scan_youtube_$idx",
                                    onClick = {
                                        launchPopularYouTubeSearch(
                                            context = context,
                                            searchQuery = "${def.subject} ${def.topic} ${def.misconceptionName} konu anlatımı",
                                            onError = onShowMessage
                                        )
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    AiDisclaimerStrip()
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onGoToEksiklerim,
                            border = BorderStroke(1.dp, colors.surfaceOutline),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_scan_go_eksiklerim_button")
                        ) {
                            Text("Eksiklerim'e Git", color = colors.inkPrimary, maxLines = 1)
                        }
                        Button(
                            onClick = onReset,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.violet,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_scan_reset_button")
                        ) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Yeni Tarama", maxLines = 1)
                        }
                    }
                }
            }

            scan.active -> {
                if (scan.loading) {
                    KokizCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = colors.cyanBright)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "10 soruluk Hızlı Tarama Denemesi hazırlanıyor...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkPrimary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = scan.scopePrompt,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.violetBright
                            )
                        }
                    }
                } else {
                    val q = scan.currentQuestion
                    val optionLetters = listOf("A", "B", "C", "D")
                    val selectedIdx = scan.selectedAnswers[scan.currentIndex]
                    if (q != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SORU ${scan.currentIndex + 1} / ${scan.questions.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.cyanBright
                            )
                            TextButton(
                                onClick = onReset,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Taramayı İptal Et", color = colors.inkTertiary)
                            }
                        }

                        LinearProgressIndicator(
                            progress = { (scan.currentIndex + 1f) / scan.questions.size.coerceAtLeast(1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = colors.cyanBright,
                            trackColor = colors.surfaceHighlight
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        KokizCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccentTag(
                                    text = q.subject.uppercase(),
                                    accentColor = colors.violetBright,
                                    containerColor = colors.violetContainer
                                )
                                Text(
                                    text = q.topic,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkTertiary
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = q.question,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            q.options.forEachIndexed { idx, opt ->
                                val isChosen = selectedIdx == idx
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isChosen) colors.violetContainer.copy(alpha = 0.72f) else colors.obsidianIndigo,
                                    border = BorderStroke(
                                        1.2.dp,
                                        if (isChosen) colors.violet else colors.surfaceOutline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 5.dp)
                                        .clickable { onSelectOption(idx) }
                                        .testTag("quick_scan_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(if (isChosen) colors.violet else colors.surfaceCard),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = optionLetters.getOrElse(idx) { "${idx + 1}" },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isChosen) Color.White else colors.inkTertiary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.inkPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            val isLast = scan.currentIndex >= scan.questions.lastIndex
                            Button(
                                onClick = onNextOrFinish,
                                enabled = selectedIdx != null,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isLast) colors.cyan else colors.violet,
                                    contentColor = if (isLast && colors.isDark) Color(0xFF031521) else Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("quick_scan_next_button")
                            ) {
                                Text(
                                    text = if (isLast) {
                                        "Taramayı Tamamla (${scan.questions.size}/${scan.questions.size})"
                                    } else {
                                        "Sonraki Soru (${scan.currentIndex + 1}/${scan.questions.size})"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                // Idle Quick Scan Setup
                KokizCard {
                    AccentTag(
                        text = "10 SORULUK KISA TESPİT",
                        accentColor = colors.amberBright,
                        containerColor = colors.amberContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Hızlı Tarama Denemesi",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Kısa bir kapsam veya konu yaz. Gemini 10 soruluk tanı denemesi oluşturur; bitirdiğinde eksik konuların otomatik Eksiklerim'e eklenir ve YouTube anlatım videoları listelenir.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        scopeChips.forEach { chip ->
                            TopicChip(
                                label = chip,
                                selected = scan.scopePrompt.equals(chip, ignoreCase = true),
                                onClick = { onScopeChanged(chip) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = scan.scopePrompt,
                        onValueChange = onScopeChanged,
                        label = { Text("Tarama Kapsamı / Konu") },
                        placeholder = {
                            Text(
                                text = "Örn: Türev ve Limit Karma, Newton Dinamiği, Kimyasal Denge...",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkTertiary
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.cyan,
                            unfocusedBorderColor = colors.surfaceOutline,
                            focusedTextColor = colors.inkPrimary,
                            unfocusedTextColor = colors.inkPrimary,
                            cursorColor = colors.cyan
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_scan_topic_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onStartQuickScan(scan.scopePrompt) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.violet,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quick_scan_start_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FactCheck,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "10 Soruluk Taramayı Başlat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (state.hasUsedGuestTrial(GuestTrialFeature.HIZLI_TARAMA)) {
                        Spacer(modifier = Modifier.height(14.dp))
                        GuestTrialInlineBanner(
                            featureName = "Hızlı Tarama Denemesi",
                            onSignUpClick = onOpenSignUp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    Surface(
        color = colors.obsidianIndigo,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.inkTertiary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun TopicChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        },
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
        ),
        modifier = Modifier.heightIn(min = 42.dp)
    )
}
