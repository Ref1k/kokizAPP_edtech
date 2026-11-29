package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.SubjectProgressSummary
import com.example.data.model.UserSubject
import com.example.ui.theme.KokizExtendedColors
import com.example.ui.theme.KokizThemeTokens
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProfileAvatarCircle(
    avatarPath: String?,
    initials: String,
    size: Dp = 76.dp,
    showEditBadge: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val colors = KokizThemeTokens.colors
    val bitmap = remember(avatarPath) {
        if (!avatarPath.isNullOrBlank()) {
            val file = File(avatarPath)
            if (file.exists()) {
                runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
            } else null
        } else null
    }

    Box(
        modifier = Modifier
            .size(size)
            .let { mod ->
                if (onClick != null) mod.clickable(onClick = onClick) else mod
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(colors.violetContainer)
                .border(2.dp, colors.violet.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = "Profil fotoğrafı",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (initials.isNotBlank()) {
                Text(
                    text = initials.uppercase(),
                    style = if (size >= 60.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.labelLarge,
                    color = colors.violetBright,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = "Profil fotoğrafı",
                    tint = colors.violetBright,
                    modifier = Modifier.size(size * 0.62f)
                )
            }
        }

        if (showEditBadge) {
            Surface(
                color = colors.violet,
                shape = CircleShape,
                border = BorderStroke(2.dp, colors.surfaceCard),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = "Fotoğraf seç",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

/**
 * Dedicated per-subject graphical Status Bar card with radial mastery ring,
 * multi-segment horizontal bar (Onarıldı / Onarılıyor / Aktif Yanılgı), and clear counters.
 */
@Composable
fun SubjectStatusBarCard(
    summary: SubjectProgressSummary,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    val masteryFraction = summary.masteryPercent / 100f

    val subjectAccent = when (summary.subject.lowercase()) {
        "matematik" -> colors.violetBright
        "fizik" -> colors.cyanBright
        "kimya" -> colors.amberBright
        "biyoloji" -> colors.success
        else -> colors.violetBright
    }

    KokizCard(
        modifier = modifier,
        borderColor = subjectAccent.copy(alpha = 0.30f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.subject,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.inkPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Çözülen: ${summary.solvedQuestions}/${summary.totalQuestions.coerceAtLeast(1)} • Program: ${summary.completedProgramSlots}/${summary.totalProgramSlots}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.inkTertiary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Radial Mastery Ring
            Box(
                modifier = Modifier.size(58.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 6.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = colors.surfaceHighlight,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = subjectAccent,
                        startAngle = -90f,
                        sweepAngle = (360f * masteryFraction).coerceAtLeast(8f),
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "%${summary.masteryPercent}",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Multi-Segment Horizontal Graphical Status Bar
        val totalSegments = (summary.repairedGaps + summary.repairingGaps + summary.activeGaps)
            .coerceAtLeast(1)
        val repairedRatio = summary.repairedGaps.toFloat() / totalSegments
        val repairingRatio = summary.repairingGaps.toFloat() / totalSegments
        val activeRatio = summary.activeGaps.toFloat() / totalSegments

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
        ) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = colors.surfaceHighlight,
                size = size,
                cornerRadius = radius
            )
            var cursorX = 0f
            if (summary.totalGaps == 0) {
                val fillW = size.width * masteryFraction.coerceAtLeast(0.12f)
                drawRoundRect(
                    color = colors.success,
                    topLeft = Offset(0f, 0f),
                    size = Size(fillW, size.height),
                    cornerRadius = radius
                )
            } else {
                val wRepaired = size.width * repairedRatio
                if (wRepaired > 0f) {
                    drawRect(
                        color = colors.success,
                        topLeft = Offset(cursorX, 0f),
                        size = Size(wRepaired, size.height)
                    )
                    cursorX += wRepaired
                }
                val wRepairing = size.width * repairingRatio
                if (wRepairing > 0f) {
                    drawRect(
                        color = colors.cyan,
                        topLeft = Offset(cursorX, 0f),
                        size = Size(wRepairing, size.height)
                    )
                    cursorX += wRepairing
                }
                val wActive = size.width * activeRatio
                if (wActive > 0f) {
                    drawRect(
                        color = colors.amber,
                        topLeft = Offset(cursorX, 0f),
                        size = Size(wActive, size.height)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusLegendDot(
                label = "Onarıldı: ${summary.repairedGaps}",
                dotColor = colors.success
            )
            StatusLegendDot(
                label = "Onarılıyor: ${summary.repairingGaps}",
                dotColor = colors.cyan
            )
            StatusLegendDot(
                label = "Aktif: ${summary.activeGaps}",
                dotColor = colors.amber
            )
        }
    }
}

@Composable
private fun StatusLegendDot(
    label: String,
    dotColor: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = KokizThemeTokens.colors.inkSecondary
        )
    }
}

fun subjectPieColor(colorIndex: Int, colors: KokizExtendedColors): Color =
    when (Math.floorMod(colorIndex, 6)) {
        0 -> colors.violetBright
        1 -> colors.cyanBright
        2 -> colors.amberBright
        3 -> colors.success
        4 -> colors.violet
        else -> colors.cyan
    }

@Composable
fun SubjectPieStatusCard(
    subjects: List<UserSubject>,
    onOpenDerslerim: () -> Unit,
    showTouchHint: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = KokizThemeTokens.colors
    val totalHours = remember(subjects) { subjects.sumOf { it.studyHours.coerceAtLeast(0.0) } }
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }

    KokizCard(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (showTouchHint) {
                    Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenDerslerim)
                        .testTag("home_pie_status_card")
                } else {
                    Modifier.testTag("derslerim_pie_status_card")
                }
            ),
        borderColor = colors.cyan.copy(alpha = 0.35f)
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
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(colors.cyanContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PieChart,
                        contentDescription = null,
                        tint = colors.cyanBright,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Ders Çalışma Dağılımı",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = if (subjects.isEmpty()) {
                            "Henüz aktif ders yok • Toplam 0,0 saat"
                        } else {
                            "${subjects.size} aktif ders • Toplam ${String.format(trLocale, "%.1f", totalHours)} saat"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkTertiary
                    )
                }
            }
            if (showTouchHint) {
                Surface(
                    color = colors.violetContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Derslerim",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.violetBright,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Derslerim sekmesini aç",
                            tint = colors.violetBright,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        val hasRecordedHours = totalHours > 0.0001
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Donut Pie Chart Canvas (neutral ring when 0,0 sa; proportional slices when real hours exist)
            Box(
                modifier = Modifier.size(132.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 22.dp.toPx()
                    val inset = strokeWidth / 2f
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    drawArc(
                        color = colors.surfaceHighlight,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokeWidth)
                    )

                    if (hasRecordedHours && subjects.isNotEmpty()) {
                        val activeSliceCount = subjects.count { it.studyHours > 0.0 }
                        val gapAngle = if (activeSliceCount > 1) 3f else 0f
                        var currentAngle = -90f
                        subjects.forEach { subj ->
                            val value = subj.studyHours.coerceAtLeast(0.0)
                            if (value > 0.0) {
                                val rawSweep = ((value / totalHours) * 360.0).toFloat()
                                val sweep = (rawSweep - gapAngle).coerceAtLeast(4f)
                                drawArc(
                                    color = subjectPieColor(subj.colorIndex, colors),
                                    startAngle = currentAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                                currentAngle += rawSweep
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(trLocale, "%.1f sa", totalHours),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("pie_chart_total_hours")
                    )
                    Text(
                        text = "Toplam",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.inkTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.width(18.dp))

            // Legend / Empty State Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!hasRecordedHours) {
                    Text(
                        text = "Henüz çalışma süresi kaydedilmedi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.testTag("pie_chart_empty_message")
                    )
                    Text(
                        text = if (subjects.isEmpty()) {
                            "Derslerim sekmesinden ders ekleyip süreni kaydedebilirsin."
                        } else {
                            "Derslerim'den süre ekleyerek veya modüllerde çalışarak grafiği canlandır."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkTertiary
                    )
                }
                subjects.forEach { subj ->
                    val sliceColor = if (hasRecordedHours && subj.studyHours > 0.0) {
                        subjectPieColor(subj.colorIndex, colors)
                    } else {
                        colors.surfaceOutline
                    }
                    val percent = if (hasRecordedHours) {
                        ((subj.studyHours / totalHours) * 100.0).roundToInt()
                    } else {
                        0
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(sliceColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = subj.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.inkPrimary,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${String.format(trLocale, "%.1f", subj.studyHours)} sa (%$percent)",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.inkSecondary
                        )
                    }
                }
            }
        }

        if (showTouchHint) {
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                color = colors.obsidianIndigo,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = colors.cyanBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ders detayları ve ders yönetimi için dokun",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.cyanBright
                    )
                }
            }
        }
    }
}

