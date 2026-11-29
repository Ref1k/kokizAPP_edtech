package com.example.ui.screens

import android.graphics.Paint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Dynamic3DSceneSpec
import com.example.data.model.Scene3DArchetype
import com.example.data.model.Scene3DPrimitive
import com.example.data.model.Scene3DVector
import com.example.ui.components.AccentTag
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class ProjectedPoint(val x: Float, val y: Float, val depth: Float)

private data class ShadedQuad(
    val p0: ProjectedPoint,
    val p1: ProjectedPoint,
    val p2: ProjectedPoint,
    val p3: ProjectedPoint,
    val avgDepth: Float,
    val fill: Color,
    val stroke: Color?
)

private data class ProjectedLabel(
    val text: String,
    val x: Float,
    val y: Float,
    val colorInt: Int
)

private val QUICK_3D_IDEAS = listOf(
    "Rüzgar ve kanat akışı",
    "Tank dolum dinamiği",
    "Serbest cisim diyagramı",
    "Türev 3D yüzeyi",
    "Koni ve silindir hacmi",
    "Yörünge ve çekim alanı"
)

@Composable
fun Scene3DScreen(
    state: KokizUiState,
    onPromptChanged: (String) -> Unit,
    onGenerateScene: (String) -> Unit
) {
    val colors = KokizThemeTokens.colors
    val spec = state.activeScene3D

    var autoOrbit by remember { mutableStateOf(true) }
    var promptCardExpanded by remember { mutableStateOf(true) }
    var dockExpanded by remember { mutableStateOf(true) }

    // Camera orbit target vs damped actual values (1 - exp(-k * dt))
    var targetYaw by remember { mutableFloatStateOf(-0.62f) }
    var targetPitch by remember { mutableFloatStateOf(0.46f) }
    var currentYaw by remember { mutableFloatStateOf(-0.62f) }
    var currentPitch by remember { mutableFloatStateOf(0.46f) }
    var zoom by remember { mutableFloatStateOf(1.0f) }

    // Dynamic slider value tied to current scene spec
    var sliderValue by remember(spec.id) {
        mutableFloatStateOf(spec.sliderDefault.coerceIn(spec.sliderMin, spec.sliderMax))
    }
    var simTime by remember { mutableFloatStateOf(0f) }
    var motionOffset by remember { mutableFloatStateOf(0f) }

    val sliderNorm = remember(sliderValue, spec.sliderMin, spec.sliderMax) {
        val span = (spec.sliderMax - spec.sliderMin).coerceAtLeast(0.001f)
        ((sliderValue - spec.sliderMin) / span).coerceIn(0f, 1f)
    }

    LaunchedEffect(autoOrbit, spec.id, sliderNorm) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            simTime += dt

            if (autoOrbit) {
                targetYaw += dt * 0.22f
            }

            val alpha = 1f - exp(-8.5f * dt)
            currentYaw += (targetYaw - currentYaw) * alpha
            currentPitch += (targetPitch - currentPitch) * alpha

            if (spec.archetype == Scene3DArchetype.RIGID_FORCES) {
                motionOffset = (motionOffset + dt * (0.2f + sliderNorm * 0.85f)) % 1.8f
            } else {
                motionOffset = 0f
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("scene_3d_viewport")
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_kokiz_vortex),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.24f,
            modifier = Modifier.fillMaxSize()
        )
        // Full-bleed Interactive 3D Viewport Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        autoOrbit = false
                        targetYaw += dragAmount.x * 0.0085f
                        targetPitch = (targetPitch + dragAmount.y * 0.0065f).coerceIn(0.08f, 1.2f)
                    }
                }
        ) {
            // Deep studio backdrop keeps 3D surfaces, flow particles & vector labels sharp in all themes
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xCC060811),
                        Color(0xB80D1426),
                        Color(0xDE050508)
                    )
                )
            )
            val glowColor = when (spec.archetype) {
                Scene3DArchetype.SURFACE_PLOT, Scene3DArchetype.ORBITAL_FIELD -> Color(0x338B5CF6)
                Scene3DArchetype.TANK_VOLUME, Scene3DArchetype.FLUID_WIND_FLOW -> Color(0x3338BDF8)
                else -> Color(0x28F59E0B)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.48f),
                    radius = min(size.width, size.height) * 0.55f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.48f),
                radius = min(size.width, size.height) * 0.55f
            )

            val centerX = size.width * 0.5f
            val centerY = size.height * 0.52f
            val focal = min(size.width, size.height) * 0.78f * zoom
            val camDist = 8.6f

            fun project(p: Vec3): ProjectedPoint {
                val cosY = cos(currentYaw)
                val sinY = sin(currentYaw)
                val rx = p.x * cosY - p.z * sinY
                val rz1 = p.x * sinY + p.z * cosY

                val cosP = cos(currentPitch)
                val sinP = sin(currentPitch)
                val ry = p.y * cosP - rz1 * sinP
                val rz = p.y * sinP + rz1 * cosP + camDist

                val safeZ = rz.coerceAtLeast(1.2f)
                val scale = focal / safeZ
                return ProjectedPoint(
                    x = centerX + rx * scale,
                    y = centerY - ry * scale,
                    depth = safeZ
                )
            }

            // Ground perspective grid
            val gridRange = 4
            for (g in -gridRange..gridRange) {
                val a1 = project(Vec3(g.toFloat(), -1.55f, -gridRange.toFloat()))
                val a2 = project(Vec3(g.toFloat(), -1.55f, gridRange.toFloat()))
                drawLine(
                    color = Color(0x2638BDF8),
                    start = Offset(a1.x, a1.y),
                    end = Offset(a2.x, a2.y),
                    strokeWidth = 1f
                )
                val b1 = project(Vec3(-gridRange.toFloat(), -1.55f, g.toFloat()))
                val b2 = project(Vec3(gridRange.toFloat(), -1.55f, g.toFloat()))
                drawLine(
                    color = Color(0x208B5CF6),
                    start = Offset(b1.x, b1.y),
                    end = Offset(b2.x, b2.y),
                    strokeWidth = 1f
                )
            }

            drawDynamic3DScene(
                spec = spec,
                project = ::project,
                sliderValue = sliderValue,
                sliderNorm = sliderNorm,
                motionOffset = motionOffset,
                simTime = simTime
            )
        }

        // Top HUD: Prompt Input + Live Scene Summary
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Surface(
                color = colors.surfaceCard.copy(alpha = 0.94f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, colors.surfaceOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            AccentTag(
                                text = "3D LAB",
                                accentColor = colors.cyanBright,
                                containerColor = colors.cyanContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = spec.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { promptCardExpanded = !promptCardExpanded },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("scene3d_toggle_prompt_button")
                        ) {
                            Icon(
                                imageVector = if (promptCardExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "3D sahne komutunu aç/kapat",
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(visible = promptCardExpanded) {
                        Column(modifier = Modifier.padding(top = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = state.scene3DPrompt,
                                    onValueChange = onPromptChanged,
                                    placeholder = {
                                        Text(
                                            text = "Neyi 3B görmek istersin? (örn: rüzgar akışı, tank dolumu)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.inkTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("scene3d_prompt_input")
                                )
                                Button(
                                    onClick = { onGenerateScene(state.scene3DPrompt) },
                                    enabled = !state.scene3DLoading && state.scene3DPrompt.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.violet,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(50.dp)
                                        .testTag("scene3d_generate_button")
                                ) {
                                    if (state.scene3DLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = "3D Sahne Oluştur",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Oluştur", maxLines = 1)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                QUICK_3D_IDEAS.forEach { idea ->
                                    val selected = spec.promptUsed.equals(idea, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onPromptChanged(idea)
                                            onGenerateScene(idea)
                                        },
                                        label = {
                                            Text(
                                                text = idea,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.violetContainer,
                                            selectedLabelColor = colors.violetBright,
                                            containerColor = colors.obsidianBase,
                                            labelColor = colors.inkSecondary
                                        ),
                                        modifier = Modifier.heightIn(min = 38.dp)
                                    )
                                }
                            }

                            if (state.scene3DError != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = state.scene3DError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.danger
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = spec.principleFormula,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.cyanBright
                            )
                            Text(
                                text = spec.misconceptionNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Bottom Floating Camera & Parameter Dock
        Surface(
            color = colors.surfaceCard.copy(alpha = 0.94f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, colors.surfaceOutline),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.ViewInAr,
                            contentDescription = null,
                            tint = colors.violetBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sürükle: Döndür  •  ${spec.subtitle}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { autoOrbit = !autoOrbit },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoMode,
                                contentDescription = "Otomatik döndürme",
                                tint = if (autoOrbit) colors.cyanBright else colors.inkTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                targetYaw = -0.62f
                                targetPitch = 0.46f
                                zoom = 1.0f
                                autoOrbit = false
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CenterFocusStrong,
                                contentDescription = "Kamerayı sıfırla",
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { dockExpanded = !dockExpanded },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (dockExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                contentDescription = "Kontrolleri aç/kapat",
                                tint = colors.inkPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = dockExpanded) {
                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${spec.sliderLabel}: ${"%.1f".format(sliderValue)} ${spec.sliderUnit}".trim(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(122.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Slider(
                                value = sliderValue,
                                onValueChange = { sliderValue = it },
                                valueRange = spec.sliderMin..spec.sliderMax.coerceAtLeast(spec.sliderMin + 0.1f),
                                colors = SliderDefaults.colors(
                                    thumbColor = colors.cyanBright,
                                    activeTrackColor = colors.violet
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .testTag("scene3d_dynamic_slider")
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun roleToColor(role: String): Color = when (role.lowercase()) {
    "cyan" -> Color(0xFF38BDF8)
    "amber" -> Color(0xFFFBBF24)
    "emerald" -> Color(0xFF10B981)
    "rose" -> Color(0xFFF43F5E)
    "slate" -> Color(0xFF94A3B8)
    else -> Color(0xFF8B5CF6)
}

private fun roleToArgbInt(role: String): Int = when (role.lowercase()) {
    "cyan" -> 0xFF7DD3FC.toInt()
    "amber" -> 0xFFFDE68A.toInt()
    "emerald" -> 0xFF6EE7B7.toInt()
    "rose" -> 0xFFFDA4AF.toInt()
    "slate" -> 0xFFE2E8F0.toInt()
    else -> 0xFFC4B5FD.toInt()
}

private fun DrawScope.drawDynamic3DScene(
    spec: Dynamic3DSceneSpec,
    project: (Vec3) -> ProjectedPoint,
    sliderValue: Float,
    sliderNorm: Float,
    motionOffset: Float,
    simTime: Float
) {
    val quads = mutableListOf<ShadedQuad>()
    val labels = mutableListOf<ProjectedLabel>()
    val floorY = -1.55f

    // 1. Mathematical Surface Plot
    if (spec.archetype == Scene3DArchetype.SURFACE_PLOT) {
        drawSurfaceMesh(
            formulaType = spec.surfaceFormulaType,
            project = project,
            sliderValue = sliderValue,
            sliderNorm = sliderNorm,
            simTime = simTime,
            quads = quads
        )
    }

    // 2. Render 3D Primitives (box, cylinder, sphere, cone)
    val shiftX = if (spec.archetype == Scene3DArchetype.RIGID_FORCES) {
        (motionOffset - 0.9f) * 0.45f
    } else {
        0f
    }

    val sphereOverlays = mutableListOf<Pair<Scene3DPrimitive, ProjectedPoint>>()

    for (obj in spec.objects) {
        val baseColor = roleToColor(obj.colorRole)
        val cx = (obj.x + shiftX).coerceIn(-3.2f, 3.2f)
        val cy = obj.y.coerceIn(-1.55f, 2.2f)
        val cz = obj.z.coerceIn(-2.5f, 2.5f)
        val w = obj.w.coerceIn(0.35f, 3.4f)
        val h = obj.h.coerceIn(0.35f, 3.2f)
        val d = obj.d.coerceIn(0.35f, 3.4f)

        when (obj.shape.lowercase()) {
            "cylinder" -> {
                val radius = (min(w, d) * 0.5f).coerceIn(0.3f, 1.7f)
                val liveFill = when {
                    spec.archetype == Scene3DArchetype.TANK_VOLUME -> sliderNorm.coerceIn(0.06f, 0.96f)
                    obj.fillLevel > 0f -> obj.fillLevel.coerceIn(0.06f, 0.96f)
                    else -> 0f
                }
                if (liveFill > 0f) {
                    // Outer semi-transparent vessel walls + inner rising shaded liquid cylinder
                    addCylinderQuads(
                        cx = cx,
                        bottomY = cy,
                        cz = cz,
                        radius = radius,
                        height = h,
                        baseColor = baseColor,
                        alpha = 0.28f,
                        project = project,
                        quads = quads
                    )
                    val liquidHeight = (h * liveFill).coerceAtLeast(0.14f)
                    val waveBob = 0.03f * sin(simTime * 3.6f)
                    addCylinderQuads(
                        cx = cx,
                        bottomY = cy + 0.02f,
                        cz = cz,
                        radius = radius * 0.88f,
                        height = (liquidHeight + waveBob).coerceIn(0.1f, h * 0.97f),
                        baseColor = Color(0xFF38BDF8),
                        alpha = 0.88f,
                        project = project,
                        quads = quads
                    )
                } else {
                    addCylinderQuads(
                        cx = cx,
                        bottomY = cy,
                        cz = cz,
                        radius = radius,
                        height = h,
                        baseColor = baseColor,
                        alpha = 0.90f,
                        project = project,
                        quads = quads
                    )
                }
            }
            "cone" -> {
                val radius = (min(w, d) * 0.5f).coerceIn(0.3f, 1.7f)
                val scaledH = if (spec.archetype == Scene3DArchetype.GEOMETRIC_SOLIDS) {
                    h * (0.7f + 0.5f * sliderNorm)
                } else {
                    h
                }
                addConeQuads(
                    cx = cx,
                    bottomY = cy,
                    cz = cz,
                    radius = radius,
                    height = scaledH,
                    baseColor = baseColor,
                    project = project,
                    quads = quads
                )
            }
            "sphere" -> {
                val pCenter = project(Vec3(cx, cy + h * 0.5f, cz))
                sphereOverlays.add(obj.copy(x = cx, y = cy + h * 0.5f, z = cz) to pCenter)
            }
            else -> {
                addBoxQuads(
                    minX = cx - w * 0.5f,
                    maxX = cx + w * 0.5f,
                    minY = cy.coerceAtLeast(floorY),
                    maxY = (cy + h).coerceAtLeast(floorY + 0.25f),
                    minZ = cz - d * 0.5f,
                    maxZ = cz + d * 0.5f,
                    baseColor = baseColor,
                    project = project,
                    quads = quads
                )
            }
        }

        if (obj.label.isNotBlank()) {
            val labelPos = project(Vec3(cx, cy + h + 0.35f, cz))
            labels.add(
                ProjectedLabel(
                    text = obj.label,
                    x = labelPos.x,
                    y = labelPos.y,
                    colorInt = roleToArgbInt(obj.colorRole)
                )
            )
        }
    }

    // Painter's algorithm sort for all quads
    quads.sortByDescending { it.avgDepth }
    for (q in quads) {
        val path = Path().apply {
            moveTo(q.p0.x, q.p0.y)
            lineTo(q.p1.x, q.p1.y)
            lineTo(q.p2.x, q.p2.y)
            lineTo(q.p3.x, q.p3.y)
            close()
        }
        drawPath(path, color = q.fill)
        q.stroke?.let { drawPath(path, color = it, style = Stroke(width = 1.1f)) }
    }

    // Render shaded 3D spheres sorted by depth
    sphereOverlays.sortedByDescending { it.second.depth }.forEach { (obj, pCenter) ->
        val radiusPx = ((min(obj.w, obj.h).coerceIn(0.4f, 2.2f) * 0.5f) * (size.minDimension * 0.72f) / pCenter.depth)
            .coerceIn(18f, 130f)
        val base = roleToColor(obj.colorRole)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.85f), base, base.copy(alpha = 0.35f)),
                center = Offset(pCenter.x - radiusPx * 0.28f, pCenter.y - radiusPx * 0.28f),
                radius = radiusPx * 1.25f
            ),
            radius = radiusPx,
            center = Offset(pCenter.x, pCenter.y)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.3f),
            radius = radiusPx,
            center = Offset(pCenter.x, pCenter.y),
            style = Stroke(width = 1.5f)
        )
    }

    // Surface Probe & Tangent Line if SURFACE_PLOT
    if (spec.archetype == Scene3DArchetype.SURFACE_PLOT) {
        drawSurfaceProbe(
            formulaType = spec.surfaceFormulaType,
            project = project,
            sliderValue = sliderValue,
            sliderNorm = sliderNorm,
            simTime = simTime
        )
    }

    // 3. Flow Particles (fluid / wind / streamlines)
    if (spec.flowEnabled || spec.archetype == Scene3DArchetype.FLUID_WIND_FLOW) {
        drawFlowStreamlines(
            axis = spec.flowAxis,
            sliderNorm = sliderNorm,
            simTime = simTime,
            project = project
        )
    }

    // 4. Vectors (Force, Velocity, Lift, Pressure, Weight)
    val vecScale = 0.55f + 0.95f * sliderNorm
    for (vec in spec.vectors) {
        val len = sqrt(vec.dirX * vec.dirX + vec.dirY * vec.dirY + vec.dirZ * vec.dirZ).coerceAtLeast(0.01f)
        val ux = vec.dirX / len
        val uy = vec.dirY / len
        val uz = vec.dirZ / len
        val displayMag = ((vec.magnitude / 12f).coerceIn(0.65f, 1.9f)) * vecScale
        val start = Vec3(vec.startX + shiftX, vec.startY, vec.startZ)
        val end = Vec3(
            start.x + ux * displayMag,
            start.y + uy * displayMag,
            start.z + uz * displayMag
        )
        val vColor = roleToColor(vec.colorRole)
        drawVectorArrow3D(project, start, end, vColor, strokeWidth = 6f)
        if (vec.label.isNotBlank()) {
            val pTip = project(end)
            labels.add(
                ProjectedLabel(
                    text = vec.label,
                    x = pTip.x,
                    y = pTip.y - 16f,
                    colorInt = roleToArgbInt(vec.colorRole)
                )
            )
        }
    }

    // 5. Render crisp 3D labels via nativeCanvas
    if (labels.isNotEmpty()) {
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 28f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xCC090D18.toInt()
        }
        labels.forEach { lbl ->
            val halfW = (textPaint.measureText(lbl.text) * 0.5f) + 12f
            drawContext.canvas.nativeCanvas.drawRoundRect(
                lbl.x - halfW,
                lbl.y - 26f,
                lbl.x + halfW,
                lbl.y + 8f,
                10f,
                10f,
                bgPaint
            )
            textPaint.color = lbl.colorInt
            drawContext.canvas.nativeCanvas.drawText(lbl.text, lbl.x, lbl.y, textPaint)
        }
    }
}

private fun addBoxQuads(
    minX: Float,
    maxX: Float,
    minY: Float,
    maxY: Float,
    minZ: Float,
    maxZ: Float,
    baseColor: Color,
    project: (Vec3) -> ProjectedPoint,
    quads: MutableList<ShadedQuad>
) {
    val corners = arrayOf(
        Vec3(minX, minY, minZ), Vec3(maxX, minY, minZ),
        Vec3(maxX, maxY, minZ), Vec3(minX, maxY, minZ),
        Vec3(minX, minY, maxZ), Vec3(maxX, minY, maxZ),
        Vec3(maxX, maxY, maxZ), Vec3(minX, maxY, maxZ)
    )
    val faces = listOf(
        Triple(intArrayOf(3, 2, 6, 7), 1.00f, Color(0x66FFFFFF)),
        Triple(intArrayOf(0, 1, 2, 3), 0.78f, Color(0x44FFFFFF)),
        Triple(intArrayOf(4, 5, 6, 7), 0.62f, Color(0x33FFFFFF)),
        Triple(intArrayOf(1, 5, 6, 2), 0.86f, Color(0x44FFFFFF)),
        Triple(intArrayOf(0, 4, 7, 3), 0.56f, Color(0x33FFFFFF))
    )
    for ((idx, shade, edge) in faces) {
        val p0 = project(corners[idx[0]])
        val p1 = project(corners[idx[1]])
        val p2 = project(corners[idx[2]])
        val p3 = project(corners[idx[3]])
        quads.add(
            ShadedQuad(
                p0 = p0,
                p1 = p1,
                p2 = p2,
                p3 = p3,
                avgDepth = (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25f,
                fill = Color(
                    red = (baseColor.red * shade).coerceIn(0f, 1f),
                    green = (baseColor.green * shade).coerceIn(0f, 1f),
                    blue = (baseColor.blue * shade).coerceIn(0f, 1f),
                    alpha = 0.92f
                ),
                stroke = edge
            )
        )
    }
}

private fun addCylinderQuads(
    cx: Float,
    bottomY: Float,
    cz: Float,
    radius: Float,
    height: Float,
    baseColor: Color,
    alpha: Float,
    project: (Vec3) -> ProjectedPoint,
    quads: MutableList<ShadedQuad>
) {
    val segments = 12
    val topY = bottomY + height
    val topPoints = mutableListOf<ProjectedPoint>()
    val botPoints = mutableListOf<ProjectedPoint>()

    for (i in 0 until segments) {
        val a0 = (2.0 * PI * i / segments).toFloat()
        val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
        val x0 = cx + cos(a0) * radius
        val z0 = cz + sin(a0) * radius
        val x1 = cx + cos(a1) * radius
        val z1 = cz + sin(a1) * radius

        val b0 = project(Vec3(x0, bottomY, z0))
        val b1 = project(Vec3(x1, bottomY, z1))
        val t1 = project(Vec3(x1, topY, z1))
        val t0 = project(Vec3(x0, topY, z0))

        topPoints.add(t0)
        botPoints.add(b0)

        val shade = (0.55f + 0.45f * abs(cos(a0))).coerceIn(0.4f, 1f)
        quads.add(
            ShadedQuad(
                p0 = b0,
                p1 = b1,
                p2 = t1,
                p3 = t0,
                avgDepth = (b0.depth + b1.depth + t1.depth + t0.depth) * 0.25f,
                fill = Color(
                    red = (baseColor.red * shade).coerceIn(0f, 1f),
                    green = (baseColor.green * shade).coerceIn(0f, 1f),
                    blue = (baseColor.blue * shade).coerceIn(0f, 1f),
                    alpha = alpha
                ),
                stroke = Color(0x40FFFFFF)
            )
        )
    }

    // Top circular cap approximated via radial quad slices
    val pTopCenter = project(Vec3(cx, topY, cz))
    for (i in 0 until segments step 2) {
        val p1 = topPoints[i]
        val p2 = topPoints[(i + 1) % segments]
        val p3 = topPoints[(i + 2) % segments]
        quads.add(
            ShadedQuad(
                p0 = pTopCenter,
                p1 = p1,
                p2 = p2,
                p3 = p3,
                avgDepth = (pTopCenter.depth + p1.depth + p2.depth + p3.depth) * 0.25f,
                fill = baseColor.copy(alpha = (alpha + 0.1f).coerceAtMost(0.96f)),
                stroke = Color(0x55FFFFFF)
            )
        )
    }
}

private fun addConeQuads(
    cx: Float,
    bottomY: Float,
    cz: Float,
    radius: Float,
    height: Float,
    baseColor: Color,
    project: (Vec3) -> ProjectedPoint,
    quads: MutableList<ShadedQuad>
) {
    val segments = 12
    val apex = project(Vec3(cx, bottomY + height, cz))
    for (i in 0 until segments) {
        val a0 = (2.0 * PI * i / segments).toFloat()
        val a1 = (2.0 * PI * (i + 1) / segments).toFloat()
        val b0 = project(Vec3(cx + cos(a0) * radius, bottomY, cz + sin(a0) * radius))
        val b1 = project(Vec3(cx + cos(a1) * radius, bottomY, cz + sin(a1) * radius))
        val shade = (0.52f + 0.48f * abs(cos(a0))).coerceIn(0.45f, 1f)
        quads.add(
            ShadedQuad(
                p0 = b0,
                p1 = b1,
                p2 = apex,
                p3 = apex,
                avgDepth = (b0.depth + b1.depth + apex.depth) / 3f,
                fill = Color(
                    red = (baseColor.red * shade).coerceIn(0f, 1f),
                    green = (baseColor.green * shade).coerceIn(0f, 1f),
                    blue = (baseColor.blue * shade).coerceIn(0f, 1f),
                    alpha = 0.90f
                ),
                stroke = Color(0x45FFFFFF)
            )
        )
    }
}

private fun surfaceHeight(formulaType: String, x: Float, z: Float, sliderNorm: Float, simTime: Float): Vec3 {
    return when (formulaType.lowercase()) {
        "wave" -> {
            val freq = 1.2f + sliderNorm * 2.2f
            val wy = 0.65f * sin(x * freq - simTime * 3.0f) * cos(z * 1.1f)
            Vec3(x, wy, z)
        }
        "paraboloid" -> {
            val k = 0.14f + sliderNorm * 0.25f
            val wy = ((x * x + z * z) * k) - 0.85f
            Vec3(x, wy, z)
        }
        "saddle" -> {
            val k = 0.14f + sliderNorm * 0.20f
            val wy = ((x * x - z * z) * k)
            Vec3(x, wy, z)
        }
        else -> {
            // Default cubic derivative surface mapped across [-2, 4]
            val mathX = x + 1f
            val mathY = (mathX * mathX * mathX) - (3f * mathX * mathX) - (9f * mathX) + 5f
            val wy = (mathY / 13.5f) - 0.1f + (0.08f * cos(z * 1.4f))
            Vec3(x * 0.95f, wy, z)
        }
    }
}

private fun drawSurfaceMesh(
    formulaType: String,
    project: (Vec3) -> ProjectedPoint,
    sliderValue: Float,
    sliderNorm: Float,
    simTime: Float,
    quads: MutableList<ShadedQuad>
) {
    val xSteps = 22
    val zSteps = 8
    val lightDir = Vec3(0.45f, 0.78f, -0.42f)

    for (ix in 0 until xSteps) {
        val x0 = -2.8f + (5.6f * ix / xSteps)
        val x1 = -2.8f + (5.6f * (ix + 1) / xSteps)
        for (iz in 0 until zSteps) {
            val z0 = -1.6f + (3.2f * iz / zSteps)
            val z1 = -1.6f + (3.2f * (iz + 1) / zSteps)

            val v0 = surfaceHeight(formulaType, x0, z0, sliderNorm, simTime)
            val v1 = surfaceHeight(formulaType, x1, z0, sliderNorm, simTime)
            val v2 = surfaceHeight(formulaType, x1, z1, sliderNorm, simTime)
            val v3 = surfaceHeight(formulaType, x0, z1, sliderNorm, simTime)

            val ux = v1.x - v0.x
            val uy = v1.y - v0.y
            val uz = v1.z - v0.z
            val vx = v3.x - v0.x
            val vy = v3.y - v0.y
            val vz = v3.z - v0.z
            val nx = uy * vz - uz * vy
            val ny = uz * vx - ux * vz
            val nz = ux * vy - uy * vx
            val nLen = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.001f)
            val dot = abs((nx * lightDir.x + ny * lightDir.y + nz * lightDir.z) / nLen)
            val shade = (0.42f + 0.58f * dot).coerceIn(0.35f, 1f)

            val avgY = (v0.y + v1.y + v2.y + v3.y) * 0.25f
            val baseColor = when {
                avgY > 0.65f -> Color(0xFFF59E0B)
                avgY > 0.05f -> Color(0xFF8B5CF6)
                else -> Color(0xFF38BDF8)
            }
            val p0 = project(v0)
            val p1 = project(v1)
            val p2 = project(v2)
            val p3 = project(v3)
            quads.add(
                ShadedQuad(
                    p0 = p0,
                    p1 = p1,
                    p2 = p2,
                    p3 = p3,
                    avgDepth = (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25f,
                    fill = Color(
                        red = (baseColor.red * shade).coerceIn(0f, 1f),
                        green = (baseColor.green * shade).coerceIn(0f, 1f),
                        blue = (baseColor.blue * shade).coerceIn(0f, 1f),
                        alpha = 0.78f
                    ),
                    stroke = Color(0x35F8FAFC)
                )
            )
        }
    }
}

private fun DrawScope.drawSurfaceProbe(
    formulaType: String,
    project: (Vec3) -> ProjectedPoint,
    sliderValue: Float,
    sliderNorm: Float,
    simTime: Float
) {
    val probeWorldX = if (formulaType.lowercase() == "cubic") {
        (sliderValue - 1f).coerceIn(-3.0f, 3.0f)
    } else {
        (-2.4f + sliderNorm * 4.8f)
    }
    val probePos = surfaceHeight(formulaType, probeWorldX, 0f, sliderNorm, simTime)
    val delta = 0.08f
    val nextPos = surfaceHeight(formulaType, probeWorldX + delta, 0f, sliderNorm, simTime)
    val slopeY = (nextPos.y - probePos.y) / delta
    val dx = 0.7f
    val tLeft = project(Vec3(probePos.x - dx, probePos.y - slopeY * dx, 0f))
    val tRight = project(Vec3(probePos.x + dx, probePos.y + slopeY * dx, 0f))
    val pProbe = project(probePos)

    drawLine(
        color = Color(0xFFF8FAFC),
        start = Offset(tLeft.x, tLeft.y),
        end = Offset(tRight.x, tRight.y),
        strokeWidth = 4f,
        cap = StrokeCap.Round
    )
    drawCircle(color = Color(0xFF38BDF8), radius = 11f, center = Offset(pProbe.x, pProbe.y))
    drawCircle(color = Color.White, radius = 5f, center = Offset(pProbe.x, pProbe.y))
}

private fun DrawScope.drawFlowStreamlines(
    axis: String,
    sliderNorm: Float,
    simTime: Float,
    project: (Vec3) -> ProjectedPoint
) {
    val speed = 0.45f + sliderNorm * 1.55f
    val particleCount = 18
    for (i in 0 until particleCount) {
        val lane = (i % 6) - 2.5f
        val depthLane = ((i / 6) - 1) * 0.9f
        val phase = ((simTime * speed + i * 0.23f) % 1f)
        val (startVec, endVec) = when (axis.lowercase()) {
            "y" -> {
                val py = -1.2f + phase * 2.8f
                Vec3(lane * 0.55f, py - 0.35f, depthLane) to Vec3(lane * 0.55f, py + 0.15f, depthLane)
            }
            "radial" -> {
                val angle = (2.0 * PI * i / particleCount).toFloat()
                val r0 = 0.5f + phase * 2.2f
                val r1 = r0 + 0.35f
                Vec3(cos(angle) * r0, 0.25f, sin(angle) * r0) to Vec3(cos(angle) * r1, 0.25f, sin(angle) * r1)
            }
            else -> {
                val px = -3.2f + phase * 6.4f
                val liftWave = 0.25f * sin(px * 0.9f)
                Vec3(px - 0.45f, lane * 0.45f + 0.35f + liftWave, depthLane) to
                    Vec3(px + 0.15f, lane * 0.45f + 0.35f + liftWave, depthLane)
            }
        }
        val pA = project(startVec)
        val pB = project(endVec)
        drawLine(
            color = Color(0xAA38BDF8),
            start = Offset(pA.x, pA.y),
            end = Offset(pB.x, pB.y),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFFE0F2FE),
            radius = 3.5f,
            center = Offset(pB.x, pB.y)
        )
    }
}

private fun DrawScope.drawVectorArrow3D(
    project: (Vec3) -> ProjectedPoint,
    start: Vec3,
    end: Vec3,
    color: Color,
    strokeWidth: Float = 6f
) {
    val pStart = project(start)
    val pEnd = project(end)
    drawLine(
        color = color,
        start = Offset(pStart.x, pStart.y),
        end = Offset(pEnd.x, pEnd.y),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    val dx = pEnd.x - pStart.x
    val dy = pEnd.y - pStart.y
    val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
    val ux = dx / len
    val uy = dy / len
    val headLen = 16f
    val leftX = pEnd.x - ux * headLen - uy * 7f
    val leftY = pEnd.y - uy * headLen + ux * 7f
    val rightX = pEnd.x - ux * headLen + uy * 7f
    val rightY = pEnd.y - uy * headLen - ux * 7f
    val head = Path().apply {
        moveTo(pEnd.x, pEnd.y)
        lineTo(leftX, leftY)
        lineTo(rightX, rightY)
        close()
    }
    drawPath(head, color = color)
}
