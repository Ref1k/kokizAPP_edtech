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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.DemoSeedData
import com.example.data.model.AiUiState
import com.example.data.model.GuestTrialFeature
import com.example.data.model.StudyIntentMode
import com.example.data.model.UserSubject
import com.example.ui.components.AccentTag
import com.example.ui.components.AiDisclaimerStrip
import com.example.ui.components.GuestTrialInlineBanner
import com.example.ui.components.KokizCard
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState

@Composable
fun AkisScreen(
    state: KokizUiState,
    onConfirmStudyIntent: (mode: StudyIntentMode, subject: String, customTopic: String) -> Unit,
    onResetStudyIntent: () -> Unit,
    onSelectTopic: (String?) -> Unit,
    onSelectOption: (Int) -> Unit,
    onReasoningChanged: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onRequestAiDiagnosis: () -> Unit,
    onNextQuestion: () -> Unit,
    onOpenInLab: (String) -> Unit,
    onOpenSignUp: () -> Unit
) {
    AnimatedContent(
        targetState = state.flowIntentConfirmed,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "akis_intent_transition"
    ) { confirmed ->
        if (!confirmed) {
            StudyIntentGateView(
                userSubjects = state.userSubjects,
                initialSubject = state.selectedIntentSubject,
                initialTopic = state.customStudyTopic,
                onConfirmStudyIntent = onConfirmStudyIntent
            )
        } else {
            AkisQuestionSessionView(
                state = state,
                onResetStudyIntent = onResetStudyIntent,
                onSelectTopic = onSelectTopic,
                onSelectOption = onSelectOption,
                onReasoningChanged = onReasoningChanged,
                onSubmitAnswer = onSubmitAnswer,
                onRequestAiDiagnosis = onRequestAiDiagnosis,
                onNextQuestion = onNextQuestion,
                onOpenInLab = onOpenInLab,
                onOpenSignUp = onOpenSignUp
            )
        }
    }
}

@Composable
private fun StudyIntentGateView(
    userSubjects: List<UserSubject>,
    initialSubject: String,
    initialTopic: String,
    onConfirmStudyIntent: (mode: StudyIntentMode, subject: String, customTopic: String) -> Unit
) {
    val colors = KokizThemeTokens.colors
    var selectedMode by remember { mutableStateOf(StudyIntentMode.DIAGNOSIS) }
    val availableSubjects = remember(userSubjects) {
        val dynamic = userSubjects.map { it.name }
        val base = if (dynamic.isNotEmpty()) dynamic else listOf("Matematik", "Fizik", "Kimya")
        (base + "Serbest Konu").distinct()
    }
    var selectedSubject by remember(initialSubject, availableSubjects) {
        mutableStateOf(
            if (initialSubject in availableSubjects) initialSubject else availableSubjects.first()
        )
    }
    var customTopic by remember { mutableStateOf(initialTopic) }
    val quickTopicsBySubject = mapOf(
        "Matematik" to listOf(DemoSeedData.TOPIC_TUREV, "İntegral", "Limit ve Süreklilik", "Logaritma"),
        "Fizik" to listOf(DemoSeedData.TOPIC_NEWTON, "Elektrik ve Manyetizma", "Optik", "İş-Güç-Enerji"),
        "Kimya" to listOf("Kimyasal Denge", "Asit-Baz", "Mol Kavramı"),
        "Biyoloji" to listOf("Hücre Bölünmesi", "Protein Sentezi", "Sistemler"),
        "Türkçe / Edebiyat" to listOf("Paragrafta Anlam", "Cümlenin Ögeleri"),
        "Tarih / Coğrafya" to listOf("İnkılap Tarihi", "İklim Tipleri"),
        "Serbest Konu" to listOf("Bugünkü deneme hatalarım", "Sınav stratejisi")
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            AccentTag(
                text = "BUGÜNKÜ ÇALIŞMA HEDEFİN",
                accentColor = colors.cyanBright,
                containerColor = colors.cyanContainer
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Bugün ne yapmak istiyorsun, hangi derse veya konuya çalışmak istiyorsun?",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary,
                modifier = Modifier.testTag("akis_intent_headline")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Hazır bir sete zorlanmadan önce hedefini belirle; seni seçtiğin ders ve çalışma biçimine doğrudan yönlendirelim.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "1. ÇALIŞMA BİÇİMİ",
                style = MaterialTheme.typography.labelSmall,
                color = colors.violetBright
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudyIntentMode.entries.forEach { mode ->
                    val isSelected = selectedMode == mode
                    val modeIcon = when (mode) {
                        StudyIntentMode.DIAGNOSIS -> Icons.Rounded.Timeline
                        StudyIntentMode.LAB -> Icons.Rounded.Science
                        StudyIntentMode.CHAT -> Icons.AutoMirrored.Rounded.Chat
                        StudyIntentMode.PROGRAM -> Icons.Rounded.CalendarMonth
                    }
                    Surface(
                        onClick = { selectedMode = mode },
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSelected) colors.violetContainer.copy(alpha = 0.8f) else colors.surfaceCard,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) colors.violet else colors.surfaceOutlineSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("intent_mode_${mode.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) colors.violet else colors.obsidianIndigo),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = modeIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else colors.cyanBright,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (selectedMode != StudyIntentMode.PROGRAM) {
                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "2. DERS VE KONU SEÇİMİ",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.violetBright
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableSubjects.forEach { subj ->
                        TopicChip(
                            label = subj,
                            selected = selectedSubject == subj,
                            onClick = {
                                selectedSubject = subj
                                customTopic = ""
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val suggestedTopics = quickTopicsBySubject[selectedSubject].orEmpty()
                if (suggestedTopics.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestedTopics.forEach { topic ->
                            TopicChip(
                                label = topic,
                                selected = customTopic == topic,
                                onClick = { customTopic = topic }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = customTopic,
                    onValueChange = { customTopic = it.take(120) },
                    label = { Text("Veya kendi konunu / hedefini yaz") },
                    placeholder = {
                        Text(
                            text = "Örn: Türev ekstremum, Elektrik akımı, Paragraf hızı...",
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
                        .testTag("akis_custom_topic_input")
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { onConfirmStudyIntent(selectedMode, selectedSubject, customTopic) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("akis_start_intent_button")
            ) {
                Text(
                    text = when (selectedMode) {
                        StudyIntentMode.PROGRAM -> "Çalışma Programıma Git"
                        StudyIntentMode.CHAT -> "Seçilen Konuda Sohbete Başla"
                        StudyIntentMode.LAB -> "kökiz Lab'a Geç"
                        StudyIntentMode.DIAGNOSIS -> "Hedefe Göre Çalışmaya Başla"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

@Composable
private fun AkisQuestionSessionView(
    state: KokizUiState,
    onResetStudyIntent: () -> Unit,
    onSelectTopic: (String?) -> Unit,
    onSelectOption: (Int) -> Unit,
    onReasoningChanged: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onRequestAiDiagnosis: () -> Unit,
    onNextQuestion: () -> Unit,
    onOpenInLab: (String) -> Unit,
    onOpenSignUp: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val questions = state.filteredFlowQuestions
    val question = state.activeFlowQuestion
    val optionLetters = listOf("A", "B", "C", "D")
    val progress = ((state.flowQuestionIndex + 1).toFloat() / questions.size.coerceAtLeast(1))

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Active Intent Bar & Change Goal trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AccentTag(
                    text = state.selectedIntentSubject.ifBlank { "Tüm Dersler" }.uppercase(),
                    accentColor = colors.cyanBright,
                    containerColor = colors.cyanContainer
                )
                OutlinedButton(
                    onClick = onResetStudyIntent,
                    border = BorderStroke(1.dp, colors.surfaceOutline),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("akis_change_intent_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = colors.violetBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hedefi Değiştir", style = MaterialTheme.typography.labelSmall, color = colors.inkPrimary)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Topic Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TopicChip(
                    label = "Tümü (${DemoSeedData.demoQuestions.size})",
                    selected = state.selectedFlowTopic == null,
                    onClick = { onSelectTopic(null) }
                )
                DemoSeedData.topics.forEach { topic ->
                    TopicChip(
                        label = topic,
                        selected = state.selectedFlowTopic == topic,
                        onClick = { onSelectTopic(topic) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SORU ${state.flowQuestionIndex + 1} / ${questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.cyanBright
                )
                Text(
                    text = "Tamamlanan: ${state.completedQuestionIds.size}/${DemoSeedData.demoQuestions.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkTertiary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = colors.violet,
                trackColor = colors.surfaceHighlight
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Question Card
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

                Spacer(modifier = Modifier.height(18.dp))

                question.options.forEachIndexed { idx, optionText ->
                    val isSelected = state.selectedOptionIndex == idx
                    val isCorrectOption = idx == question.answer
                    val borderColor = when {
                        state.answerSubmitted && isCorrectOption -> colors.success
                        state.answerSubmitted && isSelected && !isCorrectOption -> colors.danger
                        isSelected -> colors.violet
                        else -> colors.surfaceOutline
                    }
                    val bgColor = when {
                        state.answerSubmitted && isCorrectOption -> colors.successContainer.copy(alpha = 0.65f)
                        state.answerSubmitted && isSelected && !isCorrectOption -> colors.dangerContainer.copy(alpha = 0.65f)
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
                            .clickable(enabled = !state.answerSubmitted) {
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
                                        if (isSelected || (state.answerSubmitted && isCorrectOption)) {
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
                                    color = if (isSelected || (state.answerSubmitted && isCorrectOption)) {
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

                if (!state.answerSubmitted) {
                    Button(
                        onClick = onSubmitAnswer,
                        enabled = state.selectedOptionIndex != null,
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
            AnimatedVisibility(visible = state.answerSubmitted) {
                val selected = state.selectedOptionIndex ?: -1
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
                                        text = "Bu teşhis Ders Bazlı Eksiklerim haritana eklendi.",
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
                                value = state.studentFlowReasoning,
                                onValueChange = onReasoningChanged,
                                placeholder = {
                                    Text(
                                        text = "Örn: Türevi sıfır yapan noktayı buldum, sınırları kontrol etmedim...",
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
                                enabled = state.flowAiState !is AiUiState.Loading,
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
                                if (state.flowAiState is AiUiState.Loading) {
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

                            when (val aiState = state.flowAiState) {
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
                                onClick = { onOpenInLab(question.id) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.surfaceOutline),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("akis_open_lab_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Science,
                                    contentDescription = null,
                                    tint = colors.cyanBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("kökiz Lab", color = colors.inkPrimary, maxLines = 1)
                            }

                            Button(
                                onClick = onNextQuestion,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.violet,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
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

            Spacer(modifier = Modifier.height(32.dp))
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
        )
    )
}
