package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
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
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

private data class StarSpec(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val baseAlpha: Float,
    val phaseRad: Float,
    val speedFactor: Float
)

private data class IntroAreaSummary(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun KokizLaunchWelcomeScreen(
    isSignedIn: Boolean,
    userSubjects: List<UserSubject>,
    onFinishToHome: () -> Unit,
    onStartSignUp: () -> Unit,
    onNavigateToDestination: (KokizDestination) -> Unit
) {
    // Keep unused callback params referenced cleanly without changing MainActivity call signature
    @Suppress("UNUSED_EXPRESSION")
    isSignedIn
    @Suppress("UNUSED_EXPRESSION")
    userSubjects
    @Suppress("UNUSED_EXPRESSION")
    onStartSignUp
    @Suppress("UNUSED_EXPRESSION")
    onNavigateToDestination

    // Stage 0: Hoş Geldiniz | Stage 1: kökiz Nedir & Öğrenme Alanları | Stage 2: Yıldızlı Hilal & Kaydırınca "Haydi başlayalım"
    var launchStage by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = launchStage > 0) {
        launchStage = (launchStage - 1).coerceAtLeast(0)
    }

    AnimatedContent(
        targetState = launchStage,
        transitionSpec = {
            (fadeIn(animationSpec = tween(420, easing = FastOutSlowInEasing)) +
                slideInVertically(animationSpec = tween(420, easing = FastOutSlowInEasing)) { it / 20 }) togetherWith
                fadeOut(animationSpec = tween(280, easing = FastOutSlowInEasing))
        },
        label = "kokiz_launch_stage_transition"
    ) { stage ->
        when (stage) {
            0 -> PureBlackWelcomeStage(
                onContinue = { launchStage = 1 }
            )
            1 -> KokizOverviewIntroStage(
                onBack = { launchStage = 0 },
                onContinue = { launchStage = 2 }
            )
            else -> StarryCrescentEntryStage(
                onStartApp = onFinishToHome
            )
        }
    }
}

@Composable
private fun PureBlackWelcomeStage(
    onContinue: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "welcome_stage_alpha"
    )
    val contentOffset by animateFloatAsState(
        targetValue = if (visible) 0f else 18f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "welcome_stage_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .testTag("launch_welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_kokiz_vortex),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.34f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x7A000000), Color(0xF5000000))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 30.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .offset { IntOffset(0, contentOffset.roundToInt()) }
                .alpha(contentAlpha)
        ) {
            Text(
                text = "Hoş geldiniz",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = KokizWordmarkFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 40.sp,
                    lineHeight = 48.sp
                ),
                color = Color(0xFFF8FAFC),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("launch_welcome_title")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(colors.violet, colors.cyanBright)
                        )
                    )
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "kökiz öğrenme alanına adım at.",
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                color = Color(0xFFA1A1B5),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("launch_welcome_summary")
            )

            Spacer(modifier = Modifier.height(38.dp))

            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("launch_welcome_cta")
            ) {
                Text(
                    text = "Devam Et",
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
}

@Composable
private fun KokizOverviewIntroStage(
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val practiceAreas = remember(colors) {
        listOf(
            IntroAreaSummary(
                title = "Akış ve Hızlı Tarama",
                subtitle = "Soruları çözerken hatanın ardındaki kavram yanılgısını anında teşhis et ve adlandır.",
                icon = Icons.Rounded.Timeline,
                accent = colors.violetBright
            ),
            IntroAreaSummary(
                title = "kökiz Lab ve 3D Lab",
                subtitle = "Beni İkna Et, Nerede Koptun ve Düşünce Otopsisi modlarıyla çalış; kavramları 3 boyutlu incele.",
                icon = Icons.Rounded.Science,
                accent = colors.cyanBright
            ),
            IntroAreaSummary(
                title = "Sinaptik, Eksiklerim ve Derslerim",
                subtitle = "30 saniyelik pratik turlarla bilgini pekiştir; eksik başlıkları ve ders saatlerini tek yerden takip et.",
                icon = Icons.Rounded.Bolt,
                accent = colors.amberBright
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .testTag("guided_onboarding_flow"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF09090E),
                    border = BorderStroke(1.dp, Color(0xFF28283A)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(146.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.art_kokiz_geometric_figure),
                            contentDescription = "kökiz kavram analizi görseli",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x38000000), Color(0xEC050508))
                                    )
                                )
                        )
                        Text(
                            text = "kökiz ne işe yarar?",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = KokizWordmarkFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 30.sp,
                                lineHeight = 36.sp
                            ),
                            color = Color(0xFFF8FAFC),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "kökiz, yanlış cevabı yalnızca işaretlemek yerine hatanın kaynağındaki gizli varsayımı bulur, kavram yanılgısını adlandırır ve somut karşı örneklerle kalıcı olarak onarır.",
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = Color(0xFFA1A1B5)
                )

                Spacer(modifier = Modifier.height(22.dp))

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    practiceAreas.forEach { area ->
                        Surface(
                            color = Color(0xFF0C0C10),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, Color(0xFF22222C)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(area.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = area.icon,
                                        contentDescription = null,
                                        tint = area.accent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = area.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFF8FAFC)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = area.subtitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                        color = Color(0xFFA1A1B5)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF2E2E3A)),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("onboarding_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color(0xFFD0D0DC),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Geri", color = Color(0xFFF8FAFC))
                }

                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.violet,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("intro_continue_cta")
                ) {
                    Text(
                        text = "Devam Et",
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

@Composable
private fun StarryCrescentEntryStage(
    onStartApp: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var hasScrolledReveal by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(scrollState.value) {
        if (scrollState.value > 16 && !hasScrolledReveal) {
            hasScrolledReveal = true
        }
    }

    val stars = remember {
        List(76) { idx ->
            // Deterministic pseudo-random sky coordinates
            val h1 = ((idx * 73856093) xor (idx * 19349663)) and 0x7FFFFFFF
            val h2 = ((idx * 83492791) xor (idx * 297121507)) and 0x7FFFFFFF
            val h3 = ((idx * 49979687) xor (idx * 15485863)) and 0x7FFFFFFF
            StarSpec(
                xFraction = (h1 % 1000) / 1000f,
                yFraction = (h2 % 1000) / 1000f,
                radiusDp = 0.7f + ((h3 % 13) / 10f),
                baseAlpha = 0.28f + ((h1 % 45) / 100f),
                phaseRad = ((h2 % 628) / 100f),
                speedFactor = if (idx % 3 == 0) 2f else 1f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "starry_sky_twinkle")
    val twinklePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_twinkle_phase"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (kotlin.math.abs(dragAmount) > 10f && !hasScrolledReveal) {
                        hasScrolledReveal = true
                        scope.launch {
                            scrollState.animateScrollTo(140)
                        }
                    }
                }
            }
            .testTag("starry_crescent_screen")
    ) {
        val viewportHeight = maxHeight

        // Pure black night sky with soft twinkling white stars + centered crisp white crescent
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = Color(0xFF000000))

            stars.forEach { star ->
                val pulse = 0.55f + 0.45f * sin(twinklePhase * star.speedFactor + star.phaseRad)
                val alpha = (star.baseAlpha * pulse).coerceIn(0.12f, 0.96f)
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = star.radiusDp.dp.toPx(),
                    center = Offset(size.width * star.xFraction, size.height * star.yFraction)
                )
            }

            // Centered simple white crescent moon
            val center = Offset(size.width * 0.5f, size.height * 0.45f)
            val outerR = (minOf(size.width, size.height) * 0.21f).coerceIn(68.dp.toPx(), 118.dp.toPx())
            val innerR = outerR * 0.84f
            val innerCenter = Offset(center.x + outerR * 0.34f, center.y - outerR * 0.20f)

            val outerPath = Path().apply {
                addOval(Rect(center = center, radius = outerR))
            }
            val innerPath = Path().apply {
                addOval(Rect(center = innerCenter, radius = innerR))
            }
            val crescentPath = Path.combine(PathOperation.Difference, outerPath, innerPath)

            // Soft moon glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent),
                    center = center,
                    radius = outerR * 1.65f
                ),
                radius = outerR * 1.65f,
                center = center
            )

            drawPath(path = crescentPath, color = Color.White)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(viewportHeight + 160.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Only "kökiz" centered cleanly in front of the white crescent
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(viewportHeight * 0.90f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "kökiz",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = KokizWordmarkFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 62.sp,
                            lineHeight = 68.sp,
                            letterSpacing = (-1.2).sp,
                            shadow = Shadow(
                                color = Color(0xE6000000),
                                offset = Offset(0f, 3f),
                                blurRadius = 18f
                            )
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("starry_kokiz_wordmark")
                    )
                }

                // Subtle scroll cue line before reveal (zero extra text clutter)
                if (!hasScrolledReveal) {
                    val cueAlpha = 0.28f + 0.56f * ((1f + sin(twinklePhase)) * 0.5f)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 172.dp)
                            .width(1.5.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = cueAlpha)
                                    )
                                )
                            )
                    )
                }

                // Scroll-revealed "Haydi başlayalım" button
                androidx.compose.animation.AnimatedVisibility(
                    visible = hasScrolledReveal,
                    enter = fadeIn(animationSpec = tween(380, easing = FastOutSlowInEasing)) +
                        slideInVertically(animationSpec = tween(380, easing = FastOutSlowInEasing)) { it / 2 },
                    exit = fadeOut(animationSpec = tween(220)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 28.dp, vertical = 54.dp)
                ) {
                    Button(
                        onClick = onStartApp,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.violet,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("starry_start_button")
                    ) {
                        Text(
                            text = "Haydi başlayalım",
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
    @Suppress("UNUSED_EXPRESSION")
    localMember
    @Suppress("UNUSED_EXPRESSION")
    onSignUpClick
    @Suppress("UNUSED_EXPRESSION")
    onSignInClick

    val colors = KokizThemeTokens.colors
    var expandedFaqId by remember { mutableStateOf<String?>(DemoSeedData.faqItems.first().id) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = if (isSignedIn) Alignment.Center else Alignment.TopCenter
    ) {
        if (isSignedIn) {
            // Signed-in users see ONLY the subjects Pie Chart component cleanly without extra clutter
            Column(
                modifier = Modifier
                    .widthIn(max = 660.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SubjectPieStatusCard(
                    subjects = userSubjects,
                    onOpenDerslerim = { onNavigate(KokizDestination.DERSLERIM) },
                    showTouchHint = true
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 660.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF08080F),
                    border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.28f)),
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
                                        colors = listOf(Color(0x9E06060C), Color(0xEE050508))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 30.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "kökiz",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = KokizWordmarkFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 56.sp,
                                    lineHeight = 62.sp,
                                    letterSpacing = (-1.2).sp
                                ),
                                color = Color(0xFFF8FAFC),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("hero_title_kokiz")
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = stringResource(R.string.hero_tagline),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFFD4D4E4),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(26.dp))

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

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                onClick = { onNavigate(KokizDestination.PROFIL) },
                                color = Color(0xB80E0E17),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(0x38FFFFFF)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("hero_cta_profil")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Profilim, Ders Durumu ve Çalışma Programı",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFFE8E8F4)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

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

                Spacer(modifier = Modifier.height(26.dp))

                ProgressiveRevealSection {
                    Surface(
                        onClick = { onNavigate(KokizDestination.LAB) },
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF0A0A12),
                        border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.34f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(162.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.art_kokiz_geometric_figure),
                                contentDescription = "kökiz derin zihin haritası ve teşhis laboratuvarı",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0x45000000), Color(0xED05050A))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 20.dp, vertical = 16.dp)
                            ) {
                                Text(
                                    text = "Derin Zihin Haritası",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF7DD3FC)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Hatanın kökündeki gizli varsayımı adlandır",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFFF8FAFC)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

                ProgressiveRevealSection {
                    SectionHeading(
                        eyebrow = "Öğrenme Stüdyosu",
                        title = "Teşhis, Derin Analiz ve Pekiştirme"
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                ProgressiveRevealSection(delayMillis = 20) {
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
