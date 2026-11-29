package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.AccentTag
import com.example.ui.theme.KokizThemeTokens
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private enum class Scene3DMode(val label: String) {
    DERIVATIVE("Türev 3D Yüzeyi"),
    NEWTON("Newton 3D Kuvvetler")
}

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

@Composable
fun Scene3DScreen(
    onTrySwitchScene: () -> Boolean = { true }
) {
    val colors = KokizThemeTokens.colors
    var mode by remember { mutableStateOf(Scene3DMode.DERIVATIVE) }
    var autoOrbit by remember { mutableStateOf(true) }
    var dockExpanded by remember { mutableStateOf(true) }

    // Camera orbit target vs damped actual values (1 - exp(-k * dt))
    var targetYaw by remember { mutableFloatStateOf(-0.62f) }
    var targetPitch by remember { mutableFloatStateOf(0.46f) }
    var currentYaw by remember { mutableFloatStateOf(-0.62f) }
    var currentPitch by remember { mutableFloatStateOf(0.46f) }
    var zoom by remember { mutableFloatStateOf(1.0f) }

    // Interactive scene parameters
    var derivativeProbeX by remember { mutableFloatStateOf(1.2f) }
    var appliedForceN by remember { mutableFloatStateOf(18f) }
    var simTime by remember { mutableFloatStateOf(0f) }
    var blockOffset by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(autoOrbit, mode, appliedForceN) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            lastNanos = now
            simTime += dt

            if (autoOrbit) {
                targetYaw += dt * 0.24f
            }

            // Exponentially damped camera smoothing
            val alpha = 1f - exp(-8.5f * dt)
            currentYaw += (targetYaw - currentYaw) * alpha
            currentPitch += (targetPitch - currentPitch) * alpha

            if (mode == Scene3DMode.NEWTON) {
                val accel = appliedForceN / 6f
                blockOffset = (blockOffset + dt * (0.25f + accel * 0.14f)) % 2.4f
            }
        }
    }

    // Readout values for HUD
    val fxValue = (derivativeProbeX * derivativeProbeX * derivativeProbeX) -
        (3f * derivativeProbeX * derivativeProbeX) -
        (9f * derivativeProbeX) + 5f
    val fPrimeValue = (3f * derivativeProbeX * derivativeProbeX) -
        (6f * derivativeProbeX) - 9f
    val newtonAccel = appliedForceN / 6f
    val newtonContactT = 4f * newtonAccel

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("scene_3d_viewport")
    ) {
        // Full-bleed 3D Interactive Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        autoOrbit = false
                        targetYaw += dragAmount.x * 0.0085f
                        targetPitch = (targetPitch + dragAmount.y * 0.0065f).coerceIn(0.12f, 1.15f)
                    }
                }
        ) {
            // Subtle atmospheric studio backdrop inside viewport
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF060811),
                        Color(0xFF0D1426),
                        Color(0xFF050508)
                    )
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (mode == Scene3DMode.DERIVATIVE) Color(0x338B5CF6) else Color(0x3338BDF8),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = min(size.width, size.height) * 0.55f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = min(size.width, size.height) * 0.55f
            )

            val centerX = size.width * 0.5f
            val centerY = size.height * 0.46f
            val focal = min(size.width, size.height) * 0.82f * zoom
            val camDist = 8.4f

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
                    color = Color(0x2838BDF8),
                    start = Offset(a1.x, a1.y),
                    end = Offset(a2.x, a2.y),
                    strokeWidth = 1f
                )
                val b1 = project(Vec3(-gridRange.toFloat(), -1.55f, g.toFloat()))
                val b2 = project(Vec3(gridRange.toFloat(), -1.55f, g.toFloat()))
                drawLine(
                    color = Color(0x228B5CF6),
                    start = Offset(b1.x, b1.y),
                    end = Offset(b2.x, b2.y),
                    strokeWidth = 1f
                )
            }

            if (mode == Scene3DMode.DERIVATIVE) {
                drawDerivative3DScene(
                    project = ::project,
                    probeX = derivativeProbeX,
                    simTime = simTime
                )
            } else {
                drawNewton3DScene(
                    project = ::project,
                    appliedForceN = appliedForceN,
                    blockOffset = blockOffset,
                    simTime = simTime
                )
            }
        }

        // Top-Left Compact Mode Switcher & Live Readout
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Scene3DMode.entries.forEach { item ->
                    FilterChip(
                        selected = mode == item,
                        onClick = {
                            if (mode != item && onTrySwitchScene()) {
                                mode = item
                            }
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.violetContainer,
                            selectedLabelColor = colors.violetBright,
                            containerColor = colors.obsidianDeep.copy(alpha = 0.85f),
                            labelColor = colors.inkSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = mode == item,
                            borderColor = colors.surfaceOutline,
                            selectedBorderColor = colors.violet
                        ),
                        modifier = Modifier.testTag("scene3d_mode_${item.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                color = colors.obsidianDeep.copy(alpha = 0.86f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.surfaceOutline)
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    if (mode == Scene3DMode.DERIVATIVE) {
                        Text(
                            text = "f(x) = x³ - 3x² - 9x + 5  |  [-2, 4]",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyanBright
                        )
                        Text(
                            text = "x = ${"%.2f".format(derivativeProbeX)}  •  f(x) = ${"%.1f".format(fxValue)}  •  f'(x) = ${"%.1f".format(fPrimeValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "Yerel Maks f(-1)=10  |  Mutlak Maks f(4)=17 (Uç Nokta)",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.amberBright
                        )
                    } else {
                        Text(
                            text = "m₁ = 2 kg (sol) + m₂ = 4 kg (sağ)  |  Sürtünmesiz",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyanBright
                        )
                        Text(
                            text = "F = ${appliedForceN.toInt()} N  •  a = ${"%.1f".format(newtonAccel)} m/s²  •  Temas T = ${"%.1f".format(newtonContactT)} N",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkPrimary
                        )
                        Text(
                            text = "F'nin tamamı değil, kütle payı T = m₂·a aktarılır",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.amberBright
                        )
                    }
                }
            }
        }

        // Compact Collapsible Floating Control Dock (<= 15% viewport height)
        Surface(
            color = colors.obsidianIndigo.copy(alpha = 0.92f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, colors.surfaceOutline),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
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
                            text = "Sürükle: Döndür",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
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
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        if (mode == Scene3DMode.DERIVATIVE) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Teğet x",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary,
                                    modifier = Modifier.width(56.dp)
                                )
                                Slider(
                                    value = derivativeProbeX,
                                    onValueChange = { derivativeProbeX = it },
                                    valueRange = -2f..4f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = colors.cyanBright,
                                        activeTrackColor = colors.violet
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(28.dp)
                                        .testTag("scene3d_derivative_slider")
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Kuvvet F",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.inkSecondary,
                                    modifier = Modifier.width(56.dp)
                                )
                                Slider(
                                    value = appliedForceN,
                                    onValueChange = { appliedForceN = it },
                                    valueRange = 0f..36f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = colors.amberBright,
                                        activeTrackColor = colors.cyan
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(28.dp)
                                        .testTag("scene3d_newton_slider")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawDerivative3DScene(
    project: (Vec3) -> ProjectedPoint,
    probeX: Float,
    simTime: Float
) {
    fun worldPos(mathX: Float, zDepth: Float): Vec3 {
        val wx = (mathX - 1f) * 0.95f
        val mathY = (mathX * mathX * mathX) - (3f * mathX * mathX) - (9f * mathX) + 5f
        val wy = (mathY / 13.5f) - 0.1f + (0.08f * cos(zDepth * 1.4f))
        return Vec3(wx, wy, zDepth)
    }

    val quads = mutableListOf<ShadedQuad>()
    val xSteps = 26
    val zSteps = 6
    val lightDir = Vec3(0.45f, 0.78f, -0.42f)

    for (ix in 0 until xSteps) {
        val x0 = -2f + (6f * ix / xSteps)
        val x1 = -2f + (6f * (ix + 1) / xSteps)
        for (iz in 0 until zSteps) {
            val z0 = -1.5f + (3.0f * iz / zSteps)
            val z1 = -1.5f + (3.0f * (iz + 1) / zSteps)

            val v0 = worldPos(x0, z0)
            val v1 = worldPos(x1, z0)
            val v2 = worldPos(x1, z1)
            val v3 = worldPos(x0, z1)

            // Surface normal for key+hemisphere shading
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
                avgY > 0.75f -> Color(0xFFF59E0B) // Absolute peak amber glow near x = 4
                avgY > 0.2f -> Color(0xFF8B5CF6)  // Upper violet crest
                else -> Color(0xFF38BDF8)         // Lower cyan trough
            }
            val shaded = Color(
                red = (baseColor.red * shade).coerceIn(0f, 1f),
                green = (baseColor.green * shade).coerceIn(0f, 1f),
                blue = (baseColor.blue * shade).coerceIn(0f, 1f),
                alpha = 0.78f
            )

            val p0 = project(v0)
            val p1 = project(v1)
            val p2 = project(v2)
            val p3 = project(v3)
            quads.add(
                ShadedQuad(
                    p0 = p0, p1 = p1, p2 = p2, p3 = p3,
                    avgDepth = (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25f,
                    fill = shaded,
                    stroke = Color(0x35F8FAFC)
                )
            )
        }
    }

    // Painter's algorithm back-to-front draw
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
        q.stroke?.let { drawPath(path, color = it, style = Stroke(width = 1f)) }
    }

    // 3D Boundary Gate Pillars at x = -2 and x = 4 + Critical Point Spires at x = -1 and x = 3
    val markers = listOf(
        Triple(-2f, Color(0xFF38BDF8), false),
        Triple(-1f, Color(0xFFA78BFA), true),  // Local max
        Triple(3f, Color(0xFFF43F5E), true),   // Local min
        Triple(4f, Color(0xFFFBBF24), true)    // Absolute max!
    )
    for ((mx, mColor, pulse) in markers) {
        val top = worldPos(mx, 0f)
        val base = Vec3(top.x, -1.55f, 0f)
        val pBase = project(base)
        val pTop = project(top)
        drawLine(
            color = mColor.copy(alpha = 0.75f),
            start = Offset(pBase.x, pBase.y),
            end = Offset(pTop.x, pTop.y),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        val radius = if (pulse) 8.5f + 2f * sin(simTime * 3.5f) else 6.5f
        drawCircle(color = mColor.copy(alpha = 0.28f), radius = radius * 1.9f, center = Offset(pTop.x, pTop.y))
        drawCircle(color = mColor, radius = radius, center = Offset(pTop.x, pTop.y))
    }

    // Movable 3D Tangent Line & Probe Beacon
    val probePos = worldPos(probeX, 0f)
    val slope = (3f * probeX * probeX - 6f * probeX - 9f) / 13.5f
    val dx = 0.75f
    val tLeft = project(Vec3(probePos.x - dx, probePos.y - slope * (dx / 0.95f), 0f))
    val tRight = project(Vec3(probePos.x + dx, probePos.y + slope * (dx / 0.95f), 0f))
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

private fun DrawScope.drawNewton3DScene(
    project: (Vec3) -> ProjectedPoint,
    appliedForceN: Float,
    blockOffset: Float,
    simTime: Float
) {
    val shiftX = -1.2f + blockOffset
    val floorY = -1.55f

    // Composite shaded 3D box builder
    val quads = mutableListOf<ShadedQuad>()
    fun addBox(
        minX: Float, maxX: Float,
        minY: Float, maxY: Float,
        minZ: Float, maxZ: Float,
        baseColor: Color
    ) {
        val corners = arrayOf(
            Vec3(minX, minY, minZ), Vec3(maxX, minY, minZ),
            Vec3(maxX, maxY, minZ), Vec3(minX, maxY, minZ),
            Vec3(minX, minY, maxZ), Vec3(maxX, minY, maxZ),
            Vec3(maxX, maxY, maxZ), Vec3(minX, maxY, maxZ)
        )
        val faces = listOf(
            Triple(intArrayOf(3, 2, 6, 7), 1.00f, Color(0x66FFFFFF)), // Top
            Triple(intArrayOf(0, 1, 2, 3), 0.78f, Color(0x44FFFFFF)), // Front
            Triple(intArrayOf(4, 5, 6, 7), 0.62f, Color(0x33FFFFFF)), // Back
            Triple(intArrayOf(1, 5, 6, 2), 0.86f, Color(0x44FFFFFF)), // Right
            Triple(intArrayOf(0, 4, 7, 3), 0.56f, Color(0x33FFFFFF))  // Left
        )
        for ((idx, shade, edge) in faces) {
            val p0 = project(corners[idx[0]])
            val p1 = project(corners[idx[1]])
            val p2 = project(corners[idx[2]])
            val p3 = project(corners[idx[3]])
            quads.add(
                ShadedQuad(
                    p0 = p0, p1 = p1, p2 = p2, p3 = p3,
                    avgDepth = (p0.depth + p1.depth + p2.depth + p3.depth) * 0.25f,
                    fill = Color(
                        red = (baseColor.red * shade).coerceIn(0f, 1f),
                        green = (baseColor.green * shade).coerceIn(0f, 1f),
                        blue = (baseColor.blue * shade).coerceIn(0f, 1f),
                        alpha = 0.94f
                    ),
                    stroke = edge
                )
            )
        }
    }

    // Soft radial contact shadow under both blocks
    val shadowCenter = project(Vec3(shiftX + 0.55f, floorY, 0f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88000000), Color.Transparent),
            center = Offset(shadowCenter.x, shadowCenter.y),
            radius = 120f
        ),
        center = Offset(shadowCenter.x, shadowCenter.y),
        radius = 120f
    )

    // Block 1 (m = 2 kg, violet) + beveled top cap detail
    addBox(shiftX - 1.15f, shiftX - 0.15f, floorY, floorY + 0.95f, -0.55f, 0.55f, Color(0xFF8B5CF6))
    addBox(shiftX - 1.02f, shiftX - 0.28f, floorY + 0.95f, floorY + 1.06f, -0.42f, 0.42f, Color(0xFFA78BFA))

    // Block 2 (2m = 4 kg, cyan) + beveled top cap detail (touching flush at shiftX - 0.15f)
    addBox(shiftX - 0.13f, shiftX + 1.45f, floorY, floorY + 1.30f, -0.68f, 0.68f, Color(0xFF38BDF8))
    addBox(shiftX + 0.05f, shiftX + 1.28f, floorY + 1.30f, floorY + 1.44f, -0.52f, 0.52f, Color(0xFF7DD3FC))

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
        q.stroke?.let { drawPath(path, color = it, style = Stroke(width = 1.4f)) }
    }

    // 3D Force Vector Arrows helper
    fun drawArrow3D(start: Vec3, end: Vec3, color: Color, strokeWidth: Float = 6f) {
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

    val forceLen = (appliedForceN / 18f).coerceIn(0.15f, 2.0f)
    val pulse = 1f + 0.05f * sin(simTime * 5f)
    // Applied External Force F (Amber, pushing left face of Block 1)
    if (appliedForceN > 0.5f) {
        drawArrow3D(
            start = Vec3(shiftX - 1.15f - forceLen * pulse, floorY + 0.5f, 0f),
            end = Vec3(shiftX - 1.18f, floorY + 0.5f, 0f),
            color = Color(0xFFFBBF24),
            strokeWidth = 7f
        )
        // Internal Action-Reaction Contact Pair T12 & T21 (2/3 of F)
        val contactLen = forceLen * 0.66f
        drawArrow3D(
            start = Vec3(shiftX - 0.14f, floorY + 0.72f, 0.75f),
            end = Vec3(shiftX - 0.14f + contactLen, floorY + 0.72f, 0.75f),
            color = Color(0xFF10B981),
            strokeWidth = 5f
        )
        drawArrow3D(
            start = Vec3(shiftX - 0.14f, floorY + 0.36f, 0.75f),
            end = Vec3(shiftX - 0.14f - contactLen, floorY + 0.36f, 0.75f),
            color = Color(0xFFF43F5E),
            strokeWidth = 5f
        )
    }

    // Normal Force N (upward) & Gravity G (downward) on Block 2 (showing equilibrium pair!)
    drawArrow3D(
        start = Vec3(shiftX + 0.65f, floorY + 1.44f, 0f),
        end = Vec3(shiftX + 0.65f, floorY + 2.35f, 0f),
        color = Color(0xFF7DD3FC),
        strokeWidth = 4.5f
    )
    drawArrow3D(
        start = Vec3(shiftX + 0.65f, floorY, 0f),
        end = Vec3(shiftX + 0.65f, floorY - 0.90f, 0f),
        color = Color(0xFFA78BFA),
        strokeWidth = 4.5f
    )
}
