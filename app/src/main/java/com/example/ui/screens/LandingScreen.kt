package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DemoSeedData
import com.example.data.local.LocalMemberProfile
import com.example.data.model.KokizDestination
import com.example.data.model.LegalDocumentType
import com.example.data.model.UserSubject
import com.example.ui.components.AccentTag
import com.example.ui.components.KokizCard
import com.example.ui.components.LegalSecurityCenterCard
import com.example.ui.components.SubjectPieStatusCard
import com.example.ui.theme.KokizThemeTokens
import com.example.ui.theme.KokizWordmarkFontFamily
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private data class GuidedStepSpec(
    val badge: String,
    val title: String,
    val description: String,
    val highlightLabel: String,
    val highlightDetail: String,
    val actionLabel: String,
    val destination: KokizDestination,
    val icon: ImageVector
)

@Composable
fun KokizLaunchWelcomeScreen(
    isSignedIn: Boolean,
    userSubjects: List<UserSubject>,
    onFinishToHome: () -> Unit,
    onStartSignUp: () -> Unit,
    onNavigateToDestination: (KokizDestination) -> Unit
) {
    val colors = KokizThemeTokens.colors
    var showGuidedSteps by rememberSaveable { mutableStateOf(false) }
    val pagerState = rememberPagerState(pageCount = { 4 })
    val scope = rememberCoroutineScope()

    BackHandler(enabled = showGuidedSteps) {
        if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else {
            showGuidedSteps = false
        }
    }

    AnimatedContent(
        targetState = showGuidedSteps,
        transitionSpec = {
            (fadeIn(animationSpec = tween(460, easing = FastOutSlowInEasing)) +
                slideInVertically(animationSpec = tween(460, easing = FastOutSlowInEasing)) { it / 18 }) togetherWith
                fadeOut(animationSpec = tween(300, easing = FastOutSlowInEasing))
        },
        label = "kokiz_welcome_to_guided_steps"
    ) { inGuidedFlow ->
        if (!inGuidedFlow) {
            // --- PHASE 1: CLEAN FULL-SCREEN WELCOME (ONLY WORDMARK + 2-SENTENCE SUMMARY + SINGLE CTA) ---
            InitialFullScreenWelcome(
                onStartGuidedIntro = { showGuidedSteps = true }
            )
        } else {
            // --- PHASE 2: STEP-BY-STEP FEATURE WALKTHROUGH (TESHIS -> DERIN ANALIZ -> PEKISTIRME -> PIE CHART & DERSLER) ---
            val guidedSteps = remember(colors) {
                listOf(
                    GuidedStepSpec(
                        badge = "1. Adım • Teşhis",
                        title = "Kök Yanılgıyı Yakala",
                        description = "Akış ile çözdüğün sorularda kökiz yalnızca doğru-yanlış demez; hatanın ardındaki düşünme kırılmasını net biçimde adlandırır.",
                        highlightLabel = "Akış ve Eksiklerim",
                        highlightDetail = "Teşhis edilen her eksik, konu başlığına göre Eksiklerim listende YouTube konu anlatımı ve kişisel notlarınla birikir.",
                        actionLabel = "Akış'ı Şimdi Aç",
                        destination = KokizDestination.AKIS,
                        icon = Icons.Rounded.Timeline
                    ),
                    GuidedStepSpec(
                        badge = "2. Adım • Derin Analiz",
                        title = "Nerede Koptuğunu Çözümle",
                        description = "kökiz Lab içindeki Beni İkna Et, Nerede Koptun ve Düşünce Otopsisi modlarıyla akıl yürütmeni adım adım test et.",
                        highlightLabel = "kökiz Lab ve kökiz Sohbet",
                        highlightDetail = "Takıldığın kavramı Sokratik koça veya Hızlı Kontrol asistanına sorarak anında karşı örneklerle pekiştir.",
                        actionLabel = "kökiz Lab'ı Aç",
                        destination = KokizDestination.LAB,
                        icon = Icons.Rounded.Science
                    ),
                    GuidedStepSpec(
                        badge = "3. Adım • Pekiştirme",
                        title = "Bilgiyi Kalıcı Hale Getir",
                        description = "Sinaptik beyin ağıyla eğitim kademene uygun 3 alanda sonsuz soru çöz; yanlış cevap titreşimi ve ses desteğiyle bağlantılarını güçlendir.",
                        highlightLabel = "Sinaptik, 3D Lab ve Kütüphane",
                        highlightDetail = "İstediğin fizik veya matematik sahnesini 3B Lab'da döndürerek incele, Kütüphane ile sık yapılan yanılgıları tekrar et.",
                        actionLabel = "Sinaptik'e Geç",
                        destination = KokizDestination.FETIH,
                        icon = Icons.Rounded.Bolt
                    ),
                    GuidedStepSpec(
                        badge = "4. Adım • Çalışma Dağılımı",
                        title = "Derslerini ve İlerlemeni Yönet",
                        description = "Pasta grafiği üzerinden hangi derse ne kadar süre ayırdığını tek bakışta gör; Derslerim ve Program ile planını güncelle.",
                        highlightLabel = "Pie Chart ve Derslerim",
                        highlightDetail = "Eklediğin veya düzenlediğin her ders anında çalışma dağılımına, Akış ve Eksiklerim filtrelerine yansır.",
                        actionLabel = "Derslerim'e Git",
                        destination = KokizDestination.DERSLERIM,
                        icon = Icons.Rounded.PieChart
                    )
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 16.dp)
                        .testTag("guided_onboarding_flow")
                ) {
                    // Top bar: Step dots + Skip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(guidedSteps.size) { idx ->
                                val active = pagerState.currentPage == idx
                                val pillWidth by animateDpAsState(
                                    targetValue = if (active) 24.dp else 8.dp,
                                    animationSpec = tween(durationMillis = 260),
                                    label = "step_dot_width"
                                )
                                Box(
                                    modifier = Modifier
                                        .width(pillWidth)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (active) colors.violet else colors.surfaceOutline
                                        )
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${pagerState.currentPage + 1} / ${guidedSteps.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkTertiary
                            )
                        }

                        TextButton(
                            onClick = onFinishToHome,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("onboarding_skip_button")
                        ) {
                            Text(
                                text = "Ana Menüye Geç",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.inkSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { page ->
                        val step = guidedSteps[page]
                        val stepAccent = when (page) {
                            0 -> colors.violetBright
                            1 -> colors.cyanBright
                            2 -> colors.amberBright
                            else -> colors.cyanBright
                        }
                        val stepContainer = when (page) {
                            0 -> colors.violetContainer
                            1 -> colors.cyanContainer
                            2 -> colors.amberContainer
                            else -> colors.cyanContainer
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            AccentTag(
                                text = step.badge,
                                accentColor = stepAccent,
                                containerColor = stepContainer
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = KokizWordmarkFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 32.sp,
                                    lineHeight = 40.sp
                                ),
                                color = colors.inkPrimary
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = step.description,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                color = colors.inkSecondary
                            )

                            Spacer(modifier = Modifier.height(22.dp))

                            if (page == 3) {
                                SubjectPieStatusCard(
                                    subjects = userSubjects,
                                    onOpenDerslerim = {
                                        onNavigateToDestination(KokizDestination.DERSLERIM)
                                    },
                                    showTouchHint = true
                                )
                            } else {
                                KokizCard(
                                    borderColor = stepAccent.copy(alpha = 0.28f)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(stepContainer)
                                                .border(
                                                    1.dp,
                                                    stepAccent.copy(alpha = 0.35f),
                                                    RoundedCornerShape(14.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = step.icon,
                                                contentDescription = null,
                                                tint = stepAccent,
                                                modifier = Modifier.size(23.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = step.highlightLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.inkPrimary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Modül Önizlemesi",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = stepAccent
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = step.highlightDetail,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.inkSecondary
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedButton(
                                        onClick = { onNavigateToDestination(step.destination) },
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, stepAccent.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("onboarding_open_${step.destination.routeId}")
                                    ) {
                                        Text(
                                            text = step.actionLabel,
                                            color = stepAccent,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = stepAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Bottom step controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (pagerState.currentPage > 0) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, colors.surfaceOutline),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("onboarding_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Önceki adım",
                                    tint = colors.inkSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Geri", color = colors.inkPrimary)
                            }
                        }

                        val isLastStep = pagerState.currentPage == guidedSteps.lastIndex
                        Button(
                            onClick = {
                                if (isLastStep) {
                                    if (!isSignedIn) {
                                        onStartSignUp()
                                    } else {
                                        onFinishToHome()
                                    }
                                } else {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.violet,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("onboarding_next_button")
                        ) {
                            Text(
                                text = if (isLastStep) "Başlayalım" else "Sıradaki Adım",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InitialFullScreenWelcome(
    onStartGuidedIntro: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    val wordmarkAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "welcome_wordmark_alpha"
    )
    val wordmarkOffsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 22f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "welcome_wordmark_offset"
    )
    val bodyAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 700, delayMillis = 150, easing = FastOutSlowInEasing),
        label = "welcome_body_alpha"
    )
    val bodyOffsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 18f,
        animationSpec = tween(durationMillis = 700, delayMillis = 150, easing = FastOutSlowInEasing),
        label = "welcome_body_offset"
    )
    val ctaAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 720, delayMillis = 280, easing = FastOutSlowInEasing),
        label = "welcome_cta_alpha"
    )
    val ctaOffsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 16f,
        animationSpec = tween(durationMillis = 720, delayMillis = 280, easing = FastOutSlowInEasing),
        label = "welcome_cta_offset"
    )

    val breathingTransition = rememberInfiniteTransition(label = "welcome_breathing")
    val linePulse by breathingTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "welcome_line_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 30.dp, vertical = 32.dp)
            .testTag("launch_welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset { IntOffset(0, wordmarkOffsetY.roundToInt()) }
                    .alpha(wordmarkAlpha)
            ) {
                Text(
                    text = "Hoş geldiniz",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.cyanBright,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "kökiz",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = KokizWordmarkFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 66.sp,
                        lineHeight = 72.sp,
                        letterSpacing = (-1.2).sp
                    ),
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("launch_welcome_title")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .width(76.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    colors.violet.copy(alpha = linePulse),
                                    colors.cyan.copy(alpha = linePulse)
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "kökiz, yanlışlarının ardındaki gerçek kavram yanılgısını bulup net biçimde adlandırır. Sana özel karşı örnekler ve hedefli adımlarla kalıcı biçimde onarır.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 25.sp
                ),
                color = colors.inkSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .offset { IntOffset(0, bodyOffsetY.roundToInt()) }
                    .alpha(bodyAlpha)
                    .testTag("launch_welcome_summary")
            )

            Spacer(modifier = Modifier.height(38.dp))

            Button(
                onClick = onStartGuidedIntro,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .offset { IntOffset(0, ctaOffsetY.roundToInt()) }
                    .alpha(ctaAlpha)
                    .testTag("launch_welcome_cta")
            ) {
                Text(
                    text = stringResource(R.string.hero_cta_start),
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
        }
    }
}

@Composable
private fun ProgressiveRevealSection(
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val screenHeightPx = remember(view) {
        view.resources.displayMetrics.heightPixels.toFloat().coerceAtLeast(1200f)
    }
    var revealed by remember { mutableStateOf(false) }

    val alpha by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(
            durationMillis = 440,
            delayMillis = delayMillis,
            easing = FastOutSlowInEasing
        ),
        label = "section_reveal_alpha"
    )
    val offsetY by animateFloatAsState(
        targetValue = if (revealed) 0f else 24f,
        animationSpec = tween(
            durationMillis = 440,
            delayMillis = delayMillis,
            easing = FastOutSlowInEasing
        ),
        label = "section_reveal_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                if (!revealed && coords.positionInWindow().y < screenHeightPx * 0.96f) {
                    revealed = true
                }
            }
            .offset { IntOffset(0, offsetY.roundToInt()) }
            .alpha(alpha)
    ) {
        content()
    }
}

@Composable
fun LandingScreen(
    kvkkConsent: Boolean,
    analyticsCookiesEnabled: Boolean,
    isSignedIn: Boolean,
    localMember: LocalMemberProfile?,
    userSubjects: List<UserSubject>,
    onStartLearning: () -> Unit,
    onNavigate: (KokizDestination) -> Unit,
    onSignUpClick: () -> Unit,
    onSignInClick: () -> Unit,
    onToggleKvkkConsent: (Boolean) -> Unit,
    onOpenLegalDocument: (LegalDocumentType) -> Unit
) {
    val colors = KokizThemeTokens.colors
    var expandedFaqId by remember { mutableStateOf<String?>(DemoSeedData.faqItems.first().id) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isSignedIn) {
                // --- SIGNED-IN MEMBER PERSONALIZED HOME (NO LOGO IMAGE) ---
                Spacer(modifier = Modifier.height(10.dp))

                val memberWelcomeTitle = when {
                    localMember != null -> "Hoş geldiniz ${localMember.firstName}"
                    else -> "Hoş geldiniz, Bulut Üyesi"
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    AccentTag(
                        text = "Kişisel Öğrenme Alanın",
                        accentColor = colors.cyanBright,
                        containerColor = colors.cyanContainer
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = memberWelcomeTitle,
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = KokizWordmarkFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 36.sp,
                            lineHeight = 44.sp
                        ),
                        color = colors.inkPrimary,
                        modifier = Modifier.testTag("hero_welcome_greeting")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (localMember != null) {
                            "kökiz ile tüm teşhis ve onarım araçların sınırsız ve anonim yapay zekâ korumasıyla açık."
                        } else {
                            "kökiz öğrenme stüdyon ve ders ilerlemen hesabınla güvenle eşitleniyor."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.inkSecondary
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // --- PRIMARY STATUS BAR PIE CHART FOCUS ---
                ProgressiveRevealSection {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionHeading(
                            eyebrow = "Status Bar • Çalışma Saatleri",
                            title = "Ders Bazlı Durumun"
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        SubjectPieStatusCard(
                            subjects = userSubjects,
                            onOpenDerslerim = { onNavigate(KokizDestination.DERSLERIM) },
                            showTouchHint = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onStartLearning,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.violet,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("hero_cta_basla")
                ) {
                    Text(
                        text = stringResource(R.string.hero_cta_start),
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

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigate(KokizDestination.DERSLERIM) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, colors.surfaceOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_cta_derslerim")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PieChart,
                            contentDescription = null,
                            tint = colors.cyanBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Derslerim", color = colors.inkPrimary)
                    }

                    OutlinedButton(
                        onClick = { onNavigate(KokizDestination.PROFIL) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, colors.surfaceOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_cta_profil")
                    ) {
                        Text("Profil ve Program", color = colors.inkPrimary)
                    }
                }
            } else {
                // --- GUEST CLEAN HOME HERO (NO LOGO IMAGE, WORDMARK + INTRO + HADI BASLAYALIM + SCROLL REVEAL) ---
                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = "kökiz",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = KokizWordmarkFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 56.sp,
                        lineHeight = 62.sp,
                        letterSpacing = (-1.2).sp
                    ),
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("hero_title_kokiz")
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.hero_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.inkSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(30.dp))

                Button(
                    onClick = onStartLearning,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.violet,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("hero_cta_basla")
                ) {
                    Text(
                        text = stringResource(R.string.hero_cta_start),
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

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    onClick = { onNavigate(KokizDestination.PROFIL) },
                    color = colors.surfaceCard,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, colors.surfaceOutlineSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hero_cta_profil")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Profilim, Ders Durumu ve Çalışma Programı",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSignUpClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.violet,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_sign_up_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_sign_up),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onSignInClick,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.surfaceOutline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("home_sign_in_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_sign_in),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.inkPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Misafir olarak her aracı 1 kez ücretsiz dene • Ücretsiz üyelikle sınırsız devam et",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("hero_welcome_greeting")
                )

                Spacer(modifier = Modifier.height(32.dp))

                // --- CLICKABLE STATUS BAR (PIE CHART -> DERSLERIM) ---
                ProgressiveRevealSection {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionHeading(
                            eyebrow = "Status Bar • Çalışma Saatleri",
                            title = "Ders Bazlı Durumun"
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        SubjectPieStatusCard(
                            subjects = userSubjects,
                            onOpenDerslerim = { onNavigate(KokizDestination.DERSLERIM) },
                            showTouchHint = true
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- PROGRESSIVE FEATURE / TOOL CARDS (TESHIS -> DERIN ANALIZ -> PEKISTIRME -> MODULLER) ---
            ProgressiveRevealSection {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeading(
                        eyebrow = "Öğrenme Stüdyosu",
                        title = "Teşhis, Derin Analiz ve Pekiştirme"
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    FeatureToolCard(
                        title = "Akış",
                        tag = "1. Teşhis",
                        description = stringResource(R.string.feature_akis_desc),
                        icon = Icons.Rounded.Timeline,
                        accentColor = colors.violetBright,
                        containerColor = colors.violetContainer,
                        testTag = "feature_card_akis",
                        onClick = { onNavigate(KokizDestination.AKIS) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ProgressiveRevealSection(delayMillis = 50) {
                FeatureToolCard(
                    title = "kökiz Lab",
                    tag = "2. Derin Analiz",
                    description = stringResource(R.string.feature_lab_desc),
                    icon = Icons.Rounded.Science,
                    accentColor = colors.cyanBright,
                    containerColor = colors.cyanContainer,
                    testTag = "feature_card_lab",
                    onClick = { onNavigate(KokizDestination.LAB) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            ProgressiveRevealSection(delayMillis = 80) {
                FeatureToolCard(
                    title = "Sinaptik",
                    tag = "3. Pekiştirme",
                    description = stringResource(R.string.feature_fetih_desc),
                    icon = Icons.Rounded.Bolt,
                    accentColor = colors.amberBright,
                    containerColor = colors.amberContainer,
                    testTag = "feature_card_fetih",
                    onClick = { onNavigate(KokizDestination.FETIH) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            ProgressiveRevealSection(delayMillis = 90) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        onClick = { onNavigate(KokizDestination.SAHNE_3D) },
                        shape = RoundedCornerShape(22.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("feature_card_3d")
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.cyanContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ViewInAr,
                                    contentDescription = null,
                                    tint = colors.cyanBright,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "3D Lab",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = "İstediğin herhangi bir konuyu, akışı veya fizik sistemini 3B sahnede incele.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                    }

                    Surface(
                        onClick = { onNavigate(KokizDestination.SOHBET) },
                        shape = RoundedCornerShape(22.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("feature_card_sohbet")
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.violetContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    tint = colors.violetBright,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "kökiz Sohbet",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = "Çok turlu Gemini Sokratik koçla anlık kavram sohbeti.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ProgressiveRevealSection(delayMillis = 90) {
                Surface(
                    onClick = { onNavigate(KokizDestination.EKSIKLERIM) },
                    shape = RoundedCornerShape(22.dp),
                    color = colors.surfaceCard,
                    border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.26f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("feature_card_eksiklerim")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.amberContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrackChanges,
                                contentDescription = null,
                                tint = colors.amberBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Eksiklerim ve Kişisel Notlar",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Ders bazlı eksik başlıklar, YouTube konu anlatım bağlantıları ve kalıcı notların.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colors.amberBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- HELP / FAQ SECTION ---
            ProgressiveRevealSection {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeading(
                        eyebrow = "Merak Edilenler",
                        title = "Sık Sorulan Sorular"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    KokizCard(contentPadding = PaddingValues(0.dp)) {
                        DemoSeedData.faqItems.forEachIndexed { idx, faq ->
                            val isExpanded = expandedFaqId == faq.id
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expandedFaqId = if (isExpanded) null else faq.id
                                    }
                                    .padding(horizontal = 20.dp, vertical = 16.dp)
                                    .testTag("faq_item_${faq.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = faq.question,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.inkPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "Daralt" else "Genişlet",
                                        tint = colors.violetBright
                                    )
                                }
                                AnimatedVisibility(visible = isExpanded) {
                                    Text(
                                        text = faq.answer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.inkSecondary,
                                        modifier = Modifier.padding(top = 12.dp)
                                    )
                                }
                            }
                            if (idx < DemoSeedData.faqItems.lastIndex) {
                                HorizontalDivider(color = colors.surfaceOutlineSubtle)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- LEGAL & SECURITY CENTER FOOTER ---
            ProgressiveRevealSection {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionHeading(
                        eyebrow = "Yayın ve Veri Koruma Standartları",
                        title = stringResource(R.string.kvkk_section_title)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    LegalSecurityCenterCard(
                        kvkkConsent = kvkkConsent,
                        analyticsCookiesEnabled = analyticsCookiesEnabled,
                        onToggleKvkkConsent = onToggleKvkkConsent,
                        onOpenDocument = onOpenLegalDocument
                    )
                }
            }

            Spacer(modifier = Modifier.height(44.dp))
        }
    }
}

@Composable
private fun SectionHeading(
    eyebrow: String,
    title: String
) {
    val colors = KokizThemeTokens.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = eyebrow,
            style = MaterialTheme.typography.labelMedium,
            color = colors.violetBright
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.inkPrimary
        )
    }
}

@Composable
private fun FeatureToolCard(
    title: String,
    tag: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceCard,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.24f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(containerColor)
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.inkPrimary
                    )
                    AccentTag(
                        text = tag,
                        accentColor = accentColor,
                        containerColor = containerColor
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Aracı aç",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
