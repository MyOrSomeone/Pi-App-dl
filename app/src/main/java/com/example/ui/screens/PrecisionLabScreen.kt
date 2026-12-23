package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PiDigitsProvider
import com.example.data.PrecisionCatalog
import com.example.data.ScaleCategory
import com.example.ui.components.BrassMeridianRule
import com.example.ui.components.ObservatoryBadge
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalObservatoryPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PrecisionLabScreen(
    selectedDigits: Int,
    highestBest: Int,
    onSelectDigits: (Int) -> Unit,
    onLaunchTargetRun: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalObservatoryPalette.current
    val tier = remember(selectedDigits) { PrecisionCatalog.tierForDigits(selectedDigits) }
    val exp = remember(selectedDigits) { PrecisionCatalog.relativeErrorExponent(selectedDigits) }
    val earthError = remember(selectedDigits) { PrecisionCatalog.earthErrorLabel(selectedDigits) }
    val animatedArc by animateFloatAsState(
        targetValue = (selectedDigits / 100f).coerceIn(0.01f, 1f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "precision_arc",
    )
    val animatedErrorAngle by animateFloatAsState(
        targetValue = when {
            selectedDigits == 0 -> 34f
            selectedDigits <= 2 -> 18f
            selectedDigits <= 5 -> 9f
            selectedDigits <= 10 -> 4.5f
            selectedDigits <= 20 -> 2.2f
            else -> 0.8f
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 260f),
        label = "error_wedge",
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Column {
                Text("Précision", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "Ce que représente π tronqué en ingénierie et missions NASA",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Open editorial caliper diagram — no heavy surrounding card box
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val accentColor = when (tier.category) {
                        ScaleCategory.NASA_MISSION -> palette.nasaTeal
                        ScaleCategory.COSMIC -> palette.goldHighlight
                        ScaleCategory.QUANTUM -> palette.copper
                        ScaleCategory.ENGINEERING -> MaterialTheme.colorScheme.primary
                    }
                    val hairline = palette.hairline
                    val mistakeColor = palette.mistake
                    val gold = MaterialTheme.colorScheme.primary

                    Canvas(modifier = Modifier.size(204.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension / 2f - 10.dp.toPx()

                        for (i in 0 until 72) {
                            val a = (i * 5.0 - 90.0) * PI / 180.0
                            val isMajor = i % 6 == 0
                            val rOut = maxR
                            val rIn = if (isMajor) maxR - 9.dp.toPx() else maxR - 4.dp.toPx()
                            drawLine(
                                color = if (isMajor) gold.copy(alpha = 0.6f) else hairline,
                                start = Offset(
                                    center.x + (cos(a) * rIn).toFloat(),
                                    center.y + (sin(a) * rIn).toFloat(),
                                ),
                                end = Offset(
                                    center.x + (cos(a) * rOut).toFloat(),
                                    center.y + (sin(a) * rOut).toFloat(),
                                ),
                                strokeWidth = if (isMajor) 1.2.dp.toPx() else 0.8.dp.toPx(),
                            )
                        }

                        drawCircle(
                            color = hairline,
                            radius = maxR * 0.84f,
                            center = center,
                            style = Stroke(width = 0.9.dp.toPx()),
                        )

                        val arcRadius = maxR * 0.84f
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = animatedArc * 360f,
                            useCenter = false,
                            topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                            size = Size(arcRadius * 2f, arcRadius * 2f),
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                        )

                        if (selectedDigits < 40) {
                            val errR = maxR * 0.66f
                            drawArc(
                                color = mistakeColor.copy(alpha = 0.85f),
                                startAngle = -90f - animatedErrorAngle / 2f,
                                sweepAngle = animatedErrorAngle,
                                useCenter = false,
                                topLeft = Offset(center.x - errR, center.y - errR),
                                size = Size(errR * 2f, errR * 2f),
                                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }

                        val nodeAngleRad = (-90f + animatedArc * 360f) * PI / 180.0
                        drawCircle(
                            color = accentColor,
                            radius = 4.5.dp.toPx(),
                            center = Offset(
                                center.x + (cos(nodeAngleRad) * arcRadius).toFloat(),
                                center.y + (sin(nodeAngleRad) * arcRadius).toFloat(),
                            ),
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$selectedDigits",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "DÉCIMALES",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                            color = palette.inkMuted,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "10^$exp",
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                        )
                    }
                }

                val badgeColor = when (tier.category) {
                    ScaleCategory.NASA_MISSION -> palette.nasaTeal
                    ScaleCategory.COSMIC -> palette.goldHighlight
                    ScaleCategory.QUANTUM -> palette.copper
                    ScaleCategory.ENGINEERING -> MaterialTheme.colorScheme.primary
                }
                ObservatoryBadge(
                    text = tier.category.label + if (tier.missionYear != null) " · ${tier.missionYear}" else "",
                    accentColor = badgeColor,
                )

                Text(
                    text = tier.title,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = tier.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Hairline 3-column metrics strip
                BrassMeridianRule()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    MetricPlain("ÉCHELLE", tier.diameterLabel)
                    MetricPlain("MARGE", tier.errorSummary, badgeColor)
                    MetricPlain("TERRE", "±$earthError")
                }
                BrassMeridianRule()

                // Scrubber
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = selectedDigits.toFloat(),
                        onValueChange = { onSelectDigits(it.toInt()) },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.goldHighlight,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = palette.hairline,
                        ),
                        modifier = Modifier.testTag("precision_scrubber_slider"),
                    )
                    val previewDigits = if (selectedDigits == 0) ""
                    else PiDigitsProvider.DECIMALS.substring(0, selectedDigits.coerceAtMost(35))
                    Text(
                        text = if (selectedDigits == 0) "π ≈ 3"
                        else "π ≈ 3.$previewDigits${if (selectedDigits > 35) "…" else ""}",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        color = palette.inkMuted,
                    )
                }

                // Quick text jump chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(PrecisionCatalog.tiers) { landmark ->
                        val selected = landmark.id == tier.id
                        Text(
                            text = "${landmark.requiredDigits} · ${landmark.shortTitle}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) palette.goldHighlight else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable { onSelectDigits(landmark.requiredDigits) }
                                .padding(vertical = 6.dp),
                        )
                    }
                }

                Button(
                    onClick = onLaunchTargetRun,
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("precision_launch_run_button"),
                ) {
                    Text(
                        text = "Tester ma précision (Mort Subite)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // Hairline scale ledger
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Échelle NASA & Cosmique", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(4.dp))
            BrassMeridianRule(color = palette.hairlineBrass)
        }

        items(PrecisionCatalog.tiers, key = { it.id }) { item ->
            val unlocked = highestBest >= item.requiredDigits
            val selected = item.id == tier.id
            val accent = when (item.category) {
                ScaleCategory.NASA_MISSION -> palette.nasaTeal
                ScaleCategory.COSMIC -> palette.goldHighlight
                ScaleCategory.QUANTUM -> palette.copper
                ScaleCategory.ENGINEERING -> MaterialTheme.colorScheme.primary
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectDigits(item.requiredDigits) },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.requiredDigits.toString().padStart(3, '0'),
                        fontFamily = JetBrainsMono,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (selected || unlocked) accent else palette.inkMuted,
                        modifier = Modifier.width(46.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "${item.diameterLabel} · ${item.errorSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (unlocked) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Atteint",
                            tint = palette.correct,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
                BrassMeridianRule(color = palette.hairline.copy(alpha = 0.7f))
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MetricPlain(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onBackground,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
            color = LocalObservatoryPalette.current.inkMuted,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
