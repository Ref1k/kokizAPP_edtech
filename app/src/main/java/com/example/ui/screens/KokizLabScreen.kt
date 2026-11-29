package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DemoSeedData
import com.example.data.model.AiUiState
import com.example.data.model.GuestTrialFeature
import com.example.data.model.LabMode
import com.example.ui.components.AccentTag
import com.example.ui.components.AiDisclaimerStrip
import com.example.ui.components.GuestTrialInlineBanner
import com.example.ui.components.KokizCard
import com.example.ui.components.KokizWordmarkLogo
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState

@Composable
fun KokizLabScreen(
    state: KokizUiState,
    onSelectMode: (LabMode) -> Unit,
    onTopicPromptChanged: (String) -> Unit,
    onGenerateScenario: (String) -> Unit,
    onClearScenario: () -> Unit,
    onSelectQuestion: (String) -> Unit,
    onSelectRuptureStep: (Int) -> Unit,
    onInputChanged: (String) -> Unit,
    onRunAnalysis: () -> Unit,
    onEnableKvkkConsent: () -> Unit,
    onOpenSignUp: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val activeScenario = state.customLabScenario
    val activeQuestion = state.activeLabQuestion
    val currentLabTrial = GuestTrialFeature.forLabMode(state.labMode)

    val quickTopics = remember(state.userSubjects) {
        val fromSubjects = state.userSubjects.map { it.name }
        (fromSubjects + listOf(
            "Türev Ekstremum",
            "Newton Kuvvetleri",
            "Kimyasal Denge",
            "Elektrik Akımı",
            "Limit ve Süreklilik"
        )).distinct().take(7)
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
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF060608),
                border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.30f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 148.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.art_kokiz_geometric_figure),
                        contentDescription = "kökiz Lab akıl yürütme görseli",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0x5206060C), Color(0xF0050508))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "ANONİM BİLİŞSEL ANALİZ",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF7DD3FC)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            KokizWordmarkLogo(height = 24.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lab",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFFF8FAFC)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Üç teşhis aracından birini seç ve çalışmak istediğin konuyu yaz; senaryo tam olarak senin seçtiğin konuya göre oluşturulsun.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD6D6E6)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3 Lab Mode Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LabModePill(
                    mode = LabMode.IKNA,
                    icon = Icons.Rounded.Forum,
                    selected = state.labMode == LabMode.IKNA,
                    accent = colors.violetBright,
                    container = colors.violetContainer,
                    onClick = { onSelectMode(LabMode.IKNA) }
                )
                LabModePill(
                    mode = LabMode.KOPMA,
                    icon = Icons.Rounded.Route,
                    selected = state.labMode == LabMode.KOPMA,
                    accent = colors.cyanBright,
                    container = colors.cyanContainer,
                    onClick = { onSelectMode(LabMode.KOPMA) }
                )
                LabModePill(
                    mode = LabMode.OTOPSI,
                    icon = Icons.Rounded.Biotech,
                    selected = state.labMode == LabMode.OTOPSI,
                    accent = colors.amberBright,
                    container = colors.amberContainer,
                    onClick = { onSelectMode(LabMode.OTOPSI) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Open-Ended Topic Prompt Card + Active Scenario Card
            KokizCard {
                Text(
                    text = state.labMode.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.labMode.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = colors.surfaceOutlineSubtle)
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "HANGİ KONU VEYA SENARYO ÜZERİNDE ÇALIŞMAK İSTERSİN?",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.violetBright
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = state.labTopicPrompt,
                    onValueChange = onTopicPromptChanged,
                    placeholder = {
                        Text(
                            text = "Örn: Yatay atış hareketi, İntegralde alan, Asit-baz dengesi, Paragraf çıkarımı...",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkTertiary
                        )
                    },
                    singleLine = false,
                    minLines = 1,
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
                        .testTag("lab_topic_prompt_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickTopics.forEach { topic ->
                        val selected = state.labTopicPrompt.equals(topic, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onTopicPromptChanged(topic)
                                onGenerateScenario(topic)
                            },
                            label = {
                                Text(
                                    text = topic,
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
                                selected = selected,
                                borderColor = colors.surfaceOutline,
                                selectedBorderColor = colors.cyan
                            ),
                            modifier = Modifier.heightIn(min = 40.dp)
                        )
                    }
                }

                if (state.labScenarioError != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.labScenarioError,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.danger
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onGenerateScenario(state.labTopicPrompt) },
                        enabled = !state.labScenarioLoading && state.labTopicPrompt.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.cyan,
                            contentColor = if (colors.isDark) Color(0xFF031521) else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lab_generate_scenario_button")
                    ) {
                        if (state.labScenarioLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = if (colors.isDark) Color(0xFF031521) else Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Senaryo hazırlanıyor...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Senaryoyu Hazırla",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }

                    if (activeScenario != null) {
                        TextButton(
                            onClick = onClearScenario,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("lab_clear_scenario_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Değiştir", color = colors.inkSecondary)
                        }
                    }
                }

                if (activeScenario == null && !state.labScenarioLoading) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = colors.obsidianIndigo,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Konunu yazdığında ${state.labMode.title} laboratuvarı burada açılır.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = {
                                    onSelectQuestion(DemoSeedData.demoQuestions.first().id)
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = "Veya hazır Türev örneğiyle hemen dene",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.cyanBright
                                )
                            }
                        }
                    }
                }

                if (activeScenario != null && !state.labScenarioLoading) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = colors.surfaceOutlineSubtle)
                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = colors.obsidianIndigo,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.surfaceOutlineSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeQuestion.subject} • ${activeQuestion.topic}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.cyanBright,
                                    modifier = Modifier.weight(1f)
                                )
                                AccentTag(
                                    text = if (activeScenario.isAiGenerated) "Gemini Uyarlamalı" else "Senaryo",
                                    accentColor = colors.violetBright,
                                    containerColor = colors.violetContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = activeQuestion.question,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.inkPrimary
                            )
                        }
                    }

                    // Step Selector specifically for "Nerede Koptun"
                    if (state.labMode == LabMode.KOPMA) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "HANGİ ADIMDA AKLIN KARIŞTI?",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyanBright
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        activeQuestion.solutionSteps.forEachIndexed { idx, stepText ->
                            val isSelected = state.selectedRuptureStepIndex == idx
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) colors.cyanContainer.copy(alpha = 0.7f) else colors.obsidianIndigo,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) colors.cyan else colors.surfaceOutlineSubtle
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { onSelectRuptureStep(idx) }
                                    .testTag("lab_step_$idx")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isSelected) colors.cyanBright else colors.surfaceOutline,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stepText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) colors.inkPrimary else colors.inkSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val inputLabel = when (state.labMode) {
                        LabMode.IKNA -> "Savunmanı yaz (beni kendi cevabına ikna etmeye çalış):"
                        LabMode.KOPMA -> "Seçtiğin adımda aklına takılan noktayı ekle (isteğe bağlı):"
                        LabMode.OTOPSI -> "Yaptığın çözümü veya düştüğün yanlış akıl yürütmeyi yaz:"
                    }
                    val inputPlaceholder = when (state.labMode) {
                        LabMode.IKNA -> "Örn: Bu durumda ilk varsayımım neden doğru sayılmalı diye düşünüyorum..."
                        LabMode.KOPMA -> "Örn: Bu adımdan bir sonrakine geçerken işaret veya sınır neden değişti?"
                        LabMode.OTOPSI -> "Örn: Formülü doğrudan uygulayıp varsayımı kontrol etmeden sonucu seçtim..."
                    }

                    Text(
                        text = inputLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = state.labStudentInput,
                        onValueChange = onInputChanged,
                        placeholder = {
                            Text(
                                text = inputPlaceholder,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkTertiary
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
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
                            .testTag("lab_reasoning_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!state.kvkkConsent) {
                        Surface(
                            color = colors.amberContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = colors.amberBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "KVKK Anonim Yapay Zekâ Onayı Kapalı",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.amberBright
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "kökiz Lab analizini çalıştırmak için anonim işleme onayını açabilirsin. İsim veya e-posta gönderilmez.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onEnableKvkkConsent,
                                    border = BorderStroke(1.dp, colors.amberBright),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("lab_enable_kvkk_button")
                                ) {
                                    Text("Onayı Aç", color = colors.amberBright)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Button(
                        onClick = onRunAnalysis,
                        enabled = state.labAiState !is AiUiState.Loading && state.kvkkConsent,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.violet,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("lab_run_analysis_button")
                    ) {
                        if (state.labAiState is AiUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Bilişsel analiz yürütülüyor...")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${state.labMode.title} Analizini Başlat",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (state.hasUsedGuestTrial(currentLabTrial)) {
                        Spacer(modifier = Modifier.height(14.dp))
                        GuestTrialInlineBanner(
                            featureName = state.labMode.title,
                            onSignUpClick = onOpenSignUp
                        )
                    }
                }
            }

            // Lab AI Result Output
            when (val aiState = state.labAiState) {
                is AiUiState.Error -> {
                    Spacer(modifier = Modifier.height(14.dp))
                    KokizCard(borderColor = colors.danger.copy(alpha = 0.6f)) {
                        Text(
                            text = "Analiz Başlatılamadı",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.danger
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary
                        )
                    }
                }
                is AiUiState.Success -> {
                    val res = aiState.result
                    Spacer(modifier = Modifier.height(16.dp))
                    KokizCard(borderColor = colors.cyan.copy(alpha = 0.55f)) {
                        if (res.isLocalFallback) {
                            AccentTag(
                                text = "YEREL GÜVENLİ YEDEK",
                                accentColor = colors.amberBright,
                                containerColor = colors.amberContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        AccentTag(
                            text = "TEŞHİS RAPORU • ${state.labMode.title.uppercase()}",
                            accentColor = colors.cyanBright,
                            containerColor = colors.cyanContainer
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = res.misconceptionName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "BİLİŞSEL TETİKLEYİCİ",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.violetBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = res.cognitiveTrigger,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "KARŞI ÖRNEK",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amberBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = res.counterExample,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "ONARIM PROTOKOLÜ",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyanBright
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        res.repairSteps.forEachIndexed { idx, step ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "${idx + 1}.",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.violetBright
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = colors.obsidianIndigo,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = res.confidenceNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        AiDisclaimerStrip()
                    }
                }
                else -> Unit
            }

            if (state.labSessions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "SON LAB OTURUMLARI",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.inkTertiary
                )
                Spacer(modifier = Modifier.height(8.dp))
                state.labSessions.take(4).forEach { session ->
                    KokizCard(
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = session.misconceptionName,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            AccentTag(
                                text = LabMode.fromKey(session.mode).title,
                                accentColor = colors.violetBright,
                                containerColor = colors.violetContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = session.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.inkSecondary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun LabModePill(
    mode: LabMode,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    container: Color,
    onClick: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) container else colors.surfaceCard,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else colors.surfaceOutline
        ),
        modifier = Modifier.testTag("lab_mode_${mode.key}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else colors.inkTertiary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = mode.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.inkPrimary else colors.inkSecondary,
                maxLines = 1
            )
        }
    }
}
