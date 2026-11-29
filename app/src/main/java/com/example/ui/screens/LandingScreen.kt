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
import com.example.ui.components.KokizWordmarkLogo
import com.example.ui.components.LegalSecurityCenterCard
import com.example.ui.components.SubjectPieStatusCard
import com.example.ui.theme.KokizMonoFontFamily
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
    val code: String,
    val hasBrandPrefix: Boolean,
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
            KokizWordmarkLogo(height = 54.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "KAVRAM YANILGISI LABORATUVARI",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = KokizMonoFontFamily,
                    letterSpacing = 1.6.sp
                ),
                color = Color(0xFF7DD3FC),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Hoş geldiniz",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = KokizWordmarkFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 42.sp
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

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "kökiz öğrenme alanına adım at.",
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                color = Color(0xFFC7C9DA),
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("launch_welcome_summary")
            )

            Spacer(modifier = Modifier.height(34.dp))

            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.violet,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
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
                code = "01",
                hasBrandPrefix = false,
                title = "Akış ve Hızlı Tarama",
                subtitle = "Soruları çözerken hatanın ardındaki kavram yanılgısını anında teşhis et ve adlandır.",
                icon = Icons.Rounded.Timeline,
                accent = colors.violetBright
            ),
            IntroAreaSummary(
                code = "02",
                hasBrandPrefix = true,
                title = "Lab ve 3D Lab",
                subtitle = "Beni İkna Et, Nerede Koptun ve Düşünce Otopsisi modlarıyla çalış; kavramları 3 boyutlu incele.",
                icon = Icons.Rounded.Science,
                accent = colors.cyanBright
            ),
            IntroAreaSummary(
                code = "03",
                hasBrandPrefix = false,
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
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF060608),
                    border = BorderStroke(1.dp, Color(0xFF242432)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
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
                                        colors = listOf(Color(0x42000000), Color(0xEE050508))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(horizontal = 20.dp, vertical = 18.dp)
                        ) {
                            Text(
                                text = "ÇALIŞMA MANTIĞI",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = KokizMonoFontFamily),
                                color = Color(0xFF7DD3FC)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                KokizWordmarkLogo(height = 30.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ne işe yarar?",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color(0xFFF8FAFC)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "kökiz, yanlış cevabı yalnızca işaretlemek yerine hatanın kaynağındaki gizli varsayımı bulur, kavram yanılgısını adlandırır ve somut karşı örneklerle kalıcı olarak onarır.",
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                    color = Color(0xFFD4D6E4)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Surface(
                    color = Color(0xFF09090D),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF1E1E26)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        practiceAreas.forEachIndexed { idx, area ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = area.code,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = KokizMonoFontFamily),
                                    color = Color(0xFF8E8EA0),
                                    modifier = Modifier.width(26.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(area.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = area.icon,
                                        contentDescription = null,
                                        tint = area.accent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (area.hasBrandPrefix) {
                                            KokizWordmarkLogo(height = 15.dp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = area.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color(0xFFF8FAFC)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = area.subtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                        color = Color(0xFFA9ACC0)
                                    )
                                }
                            }
                            if (idx < practiceAreas.lastIndex) {
                                HorizontalDivider(color = Color(0xFF1E1E26))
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
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF2E2E3A)),
                    modifier = Modifier
                        .height(52.dp)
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
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.violet,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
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
                // Only kökiz wordmark centered cleanly in front of the white crescent
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(viewportHeight * 0.90f),
                    contentAlignment = Alignment.Center
                ) {
                    KokizWordmarkLogo(
                        height = 60.dp,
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
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.violet,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .fillMaxWidth()
                            .height(54.dp)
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
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF060608),
                    border = BorderStroke(1.dp, colors.violet.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_kokiz_vortex),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.56f,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x9E05050A), Color(0xF0050508))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            KokizWordmarkLogo(
                                height = 58.dp,
                                modifier = Modifier.testTag("hero_title_kokiz")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "BİLİŞSEL KAVRAM VE YANILGI LABORATUVARI",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = KokizMonoFontFamily,
                                    letterSpacing = 1.6.sp
                                ),
                                color = Color(0xFFA6A8BA),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = stringResource(R.string.hero_tagline),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFFD4D4E4),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = onStartLearning,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.violet,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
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
                                color = Color(0xC808080D),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0x2EFFFFFF)),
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
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF060608),
                        border = BorderStroke(1.dp, colors.cyan.copy(alpha = 0.30f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(158.dp)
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
                                            colors = listOf(Color(0x45000000), Color(0xF0050508))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 20.dp, vertical = 16.dp)
                            ) {
                                Text(
                                    text = "DERİN ZİHİN HARİTASI",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF7DD3FC)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    KokizWordmarkLogo(height = 19.dp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Lab ile Akıl Yürütmeni Çözümle",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color(0xFFF8FAFC)
                                    )
                                }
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

                Spacer(modifier = Modifier.height(14.dp))

                ProgressiveRevealSection(delayMillis = 30) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceCard,
                        border = BorderStroke(1.dp, colors.surfaceOutlineSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // skills.sh-inspired uppercase mono table header row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.obsidianIndigo.copy(alpha = 0.72f))
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#  •  MODÜL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkTertiary
                                )
                                Text(
                                    text = "ERİŞİM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkTertiary
                                )
                            }
                            HorizontalDivider(color = colors.surfaceOutlineSubtle)

                            StudioRegistryRow(
                                index = "1",
                                hasBrandPrefix = false,
                                title = "Akış",
                                tag = "TEŞHİS",
                                description = stringResource(R.string.feature_akis_desc),
                                icon = Icons.Rounded.Timeline,
                                accentColor = colors.violetBright,
                                containerColor = colors.violetContainer,
                                testTag = "feature_card_akis",
                                onClick = { onNavigate(KokizDestination.AKIS) }
                            )
                            HorizontalDivider(color = colors.surfaceOutlineSubtle)
                            StudioRegistryRow(
                                index = "2",
                                hasBrandPrefix = true,
                                title = "Lab",
                                tag = "DERİN ANALİZ",
                                description = stringResource(R.string.feature_lab_desc),
                                icon = Icons.Rounded.Science,
                                accentColor = colors.cyanBright,
                                containerColor = colors.cyanContainer,
                                testTag = "feature_card_lab",
                                onClick = { onNavigate(KokizDestination.LAB) }
                            )
                            HorizontalDivider(color = colors.surfaceOutlineSubtle)
                            StudioRegistryRow(
                                index = "3",
                                hasBrandPrefix = false,
                                title = "Sinaptik",
                                tag = "PEKİŞTİRME",
                                description = stringResource(R.string.feature_fetih_desc),
                                icon = Icons.Rounded.Bolt,
                                accentColor = colors.amberBright,
                                containerColor = colors.amberContainer,
                                testTag = "feature_card_fetih",
                                onClick = { onNavigate(KokizDestination.FETIH) }
                            )
                            HorizontalDivider(color = colors.surfaceOutlineSubtle)
                            StudioRegistryRow(
                                index = "4",
                                hasBrandPrefix = false,
                                title = "3D Lab",
                                tag = "GÖRSEL MODEL",
                                description = "İstediğin herhangi bir konuyu, akışı veya fizik sistemini 3B sahnede incele.",
                                icon = Icons.Rounded.ViewInAr,
                                accentColor = colors.cyanBright,
                                containerColor = colors.cyanContainer,
                                testTag = "feature_card_3d",
                                onClick = { onNavigate(KokizDestination.SAHNE_3D) }
                            )
                            HorizontalDivider(color = colors.surfaceOutlineSubtle)
                            StudioRegistryRow(
                                index = "5",
                                hasBrandPrefix = true,
                                title = "Sohbet",
                                tag = "SOKRATİK KOÇ",
                                description = "Çok turlu Gemini Sokratik koçla anlık kavram sohbeti ve programa eklenebilir notlar.",
                                icon = Icons.AutoMirrored.Rounded.Chat,
                                accentColor = colors.violetBright,
                                containerColor = colors.violetContainer,
                                testTag = "feature_card_sohbet",
                                onClick = { onNavigate(KokizDestination.SOHBET) }
                            )
                            HorizontalDivider(color = colors.surfaceOutlineSubtle)
                            StudioRegistryRow(
                                index = "6",
                                hasBrandPrefix = false,
                                title = "Eksiklerim ve Notlar",
                                tag = "ONARIM TAKİBİ",
                                description = "Ders bazlı eksik başlıklar, YouTube konu anlatım bağlantıları ve kalıcı kişisel notların.",
                                icon = Icons.Rounded.TrackChanges,
                                accentColor = colors.amberBright,
                                containerColor = colors.amberContainer,
                                testTag = "feature_card_eksiklerim",
                                onClick = { onNavigate(KokizDestination.EKSIKLERIM) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(38.dp))

                ProgressiveRevealSection {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionHeading(
                            eyebrow = "Merak Edilenler",
                            title = "Sık Sorulan Sorular"
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        KokizCard(contentPadding = PaddingValues(0.dp)) {
                            DemoSeedData.faqItems.forEachIndexed { idx, faq ->
                                val isExpanded = expandedFaqId == faq.id
                                val num = (idx + 1).toString().padStart(2, '0')
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedFaqId = if (isExpanded) null else faq.id
                                        }
                                        .padding(horizontal = 18.dp, vertical = 15.dp)
                                        .testTag("faq_item_${faq.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = num,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.violetBright,
                                                modifier = Modifier.width(26.dp)
                                            )
                                            Text(
                                                text = faq.question,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.inkPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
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
                                            modifier = Modifier.padding(start = 26.dp, top = 10.dp)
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

                Spacer(modifier = Modifier.height(38.dp))

                ProgressiveRevealSection {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SectionHeading(
                            eyebrow = "Yayın ve Veri Koruma Standartları",
                            title = stringResource(R.string.kvkk_section_title)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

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
            text = eyebrow.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.violetBright
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.inkPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = colors.surfaceOutlineSubtle)
    }
}

@Composable
private fun StudioRegistryRow(
    index: String,
    hasBrandPrefix: Boolean,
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = index,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = KokizMonoFontFamily),
            color = colors.inkTertiary,
            modifier = Modifier
                .padding(top = 6.dp)
                .width(20.dp)
        )
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(containerColor)
                .border(1.dp, accentColor.copy(alpha = 0.25f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (hasBrandPrefix) {
                        KokizWordmarkLogo(height = 15.dp)
                        Spacer(modifier = Modifier.width(5.dp))
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "AÇ",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.inkSecondary
            )
        }
    }
}
