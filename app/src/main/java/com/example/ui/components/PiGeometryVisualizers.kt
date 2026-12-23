package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.PiVisualStyle
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalObservatoryPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders one of three live editorial geometric visualizations of π,
 * chosen randomly at the start of every run so the player *sees* the number grow.
 */
@Composable
fun PiLiveGeometryCanvas(
    digits: String,
    style: PiVisualStyle,
    scoreText: String,
    captionText: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalObservatoryPalette.current
    val gold = MaterialTheme.colorScheme.primary
    val goldBright = palette.goldHighlight
    val hairline = palette.hairline
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(178.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (style) {
                PiVisualStyle.CHORD_CIRCLE -> PiChordCircleCanvas(
                    digits = digits,
                    gold = gold,
                    goldBright = goldBright,
                    hairline = hairline,
                    muted = muted,
                )

                PiVisualStyle.SPIRAL -> PiRadialSpiralCanvas(
                    digits = digits,
                    gold = gold,
                    goldBright = goldBright,
                    hairline = hairline,
                )

                PiVisualStyle.WAVE -> PiRadianWaveCanvas(
                    digits = digits,
                    gold = gold,
                    goldBright = goldBright,
                    hairline = hairline,
                )
            }

            // Score overlaid cleanly inside Circle/Spiral, or anchored cleanly above Wave
            if (style != PiVisualStyle.WAVE) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = scoreText,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = captionText,
                        style = MaterialTheme.typography.labelSmall,
                        color = goldBright,
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = scoreText,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = captionText,
                        style = MaterialTheme.typography.labelSmall,
                        color = goldBright,
                    )
                }
            }
        }

        Text(
            text = "Tracé · ${style.label}",
            style = MaterialTheme.typography.labelSmall,
            color = palette.inkMuted,
        )
    }
}

@Composable
private fun PiChordCircleCanvas(
    digits: String,
    gold: androidx.compose.ui.graphics.Color,
    goldBright: androidx.compose.ui.graphics.Color,
    hairline: androidx.compose.ui.graphics.Color,
    muted: androidx.compose.ui.graphics.Color,
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(
        fontFamily = JetBrainsMono,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = muted,
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = (minOf(size.width, size.height) / 2f) - 18.dp.toPx()
        if (radius <= 20f) return@Canvas

        // Outer finely engraved circle
        drawCircle(
            color = hairline,
            radius = radius,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )
        drawCircle(
            color = gold.copy(alpha = 0.16f),
            radius = radius * 0.54f,
            center = center,
            style = Stroke(width = 0.8.dp.toPx()),
        )

        fun pointFor(digit: Int): Offset {
            val angle = (-90.0 + digit * 36.0) * PI / 180.0
            return Offset(
                center.x + (cos(angle) * radius).toFloat(),
                center.y + (sin(angle) * radius).toFloat(),
            )
        }

        // Subtle stations 0..9 around perimeter
        for (d in 0..9) {
            val angle = (-90.0 + d * 36.0) * PI / 180.0
            val tickIn = pointFor(d)
            val tickOut = Offset(
                center.x + (cos(angle) * (radius + 4.dp.toPx())).toFloat(),
                center.y + (sin(angle) * (radius + 4.dp.toPx())).toFloat(),
            )
            drawLine(color = gold.copy(alpha = 0.55f), start = tickIn, end = tickOut, strokeWidth = 1.dp.toPx())

            val labelPos = Offset(
                center.x + (cos(angle) * (radius + 13.dp.toPx())).toFloat(),
                center.y + (sin(angle) * (radius + 13.dp.toPx())).toFloat(),
            )
            val measured = textMeasurer.measure(d.toString(), style = labelStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    labelPos.x - measured.size.width / 2f,
                    labelPos.y - measured.size.height / 2f,
                ),
            )
        }

        // Draw delicate golden chords connecting consecutive entered digits (max last 90 for silky elegance)
        val nums = buildList {
            add(3) // Anchor at π integer part 3
            digits.takeLast(90).forEach { if (it in '0'..'9') add(it - '0') }
        }
        for (i in 0 until nums.size - 1) {
            val p1 = pointFor(nums[i])
            val p2 = pointFor(nums[i + 1])
            val recency = (i + 1f) / nums.size.coerceAtLeast(1)
            val alpha = 0.14f + recency * 0.68f
            val stroke = if (i == nums.size - 2) 1.6.dp.toPx() else 0.9.dp.toPx()
            if (nums[i] == nums[i + 1]) {
                drawCircle(
                    color = goldBright.copy(alpha = alpha),
                    radius = 5.dp.toPx(),
                    center = p1,
                    style = Stroke(width = stroke),
                )
            } else {
                drawLine(
                    color = (if (i == nums.size - 2) goldBright else gold).copy(alpha = alpha),
                    start = p1,
                    end = p2,
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }

        // Highlight active station dot
        if (nums.isNotEmpty()) {
            val latest = pointFor(nums.last())
            drawCircle(color = goldBright, radius = 4.5.dp.toPx(), center = latest)
        }
    }
}

@Composable
private fun PiRadialSpiralCanvas(
    digits: String,
    gold: androidx.compose.ui.graphics.Color,
    goldBright: androidx.compose.ui.graphics.Color,
    hairline: androidx.compose.ui.graphics.Color,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = (minOf(size.width, size.height) / 2f) - 10.dp.toPx()
        if (maxR <= 24f) return@Canvas

        // Faint baseline ring
        drawCircle(
            color = hairline.copy(alpha = 0.7f),
            radius = maxR,
            center = center,
            style = Stroke(width = 0.9.dp.toPx()),
        )

        val shown = digits.takeLast(80)
        val baseSteps = maxOf(shown.length, 24)
        val spiralPath = Path()
        val innerR = maxR * 0.42f

        for (i in 0..baseSteps) {
            val t = i.toFloat() / baseSteps
            val theta = (-90.0 + i * 24.0) * PI / 180.0
            val r = innerR + (maxR - innerR - 8.dp.toPx()) * t
            val pt = Offset(
                center.x + (cos(theta) * r).toFloat(),
                center.y + (sin(theta) * r).toFloat(),
            )
            if (i == 0) spiralPath.moveTo(pt.x, pt.y) else spiralPath.lineTo(pt.x, pt.y)
        }
        drawPath(
            path = spiralPath,
            color = hairline.copy(alpha = 0.55f),
            style = Stroke(width = 1.dp.toPx()),
        )

        // Plot each entered digit as a calibrated radial spike proportional to 0..9
        shown.forEachIndexed { idx, ch ->
            if (ch !in '0'..'9') return@forEachIndexed
            val d = ch - '0'
            val t = (idx + 1f) / baseSteps
            val theta = (-90.0 + (idx + 1) * 24.0) * PI / 180.0
            val r = innerR + (maxR - innerR - 10.dp.toPx()) * t
            val spikeLen = (2.5f + d * 1.15f).dp.toPx()
            val start = Offset(
                center.x + (cos(theta) * (r - spikeLen * 0.35f)).toFloat(),
                center.y + (sin(theta) * (r - spikeLen * 0.35f)).toFloat(),
            )
            val end = Offset(
                center.x + (cos(theta) * (r + spikeLen * 0.65f)).toFloat(),
                center.y + (sin(theta) * (r + spikeLen * 0.65f)).toFloat(),
            )
            val isDecade = (idx + 1) % 10 == 0
            val isLatest = idx == shown.lastIndex
            drawLine(
                color = when {
                    isLatest -> goldBright
                    isDecade -> goldBright.copy(alpha = 0.9f)
                    else -> gold.copy(alpha = 0.35f + t * 0.5f)
                },
                start = start,
                end = end,
                strokeWidth = if (isLatest) 2.5.dp.toPx() else if (isDecade) 1.8.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round,
            )
            if (isLatest) {
                drawCircle(color = goldBright, radius = 3.5.dp.toPx(), center = end)
            }
        }
    }
}

@Composable
private fun PiRadianWaveCanvas(
    digits: String,
    gold: androidx.compose.ui.graphics.Color,
    goldBright: androidx.compose.ui.graphics.Color,
    hairline: androidx.compose.ui.graphics.Color,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val left = 12.dp.toPx()
        val right = size.width - 12.dp.toPx()
        val top = 76.dp.toPx()
        val bottom = size.height - 14.dp.toPx()
        val midY = (top + bottom) / 2f
        val spanH = (bottom - top) / 2f
        val width = right - left
        if (width <= 20f || spanH <= 10f) return@Canvas

        // Baseline axis and subtle grid lines
        drawLine(
            color = hairline,
            start = Offset(left, midY),
            end = Offset(right, midY),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = hairline.copy(alpha = 0.45f),
            start = Offset(left, top),
            end = Offset(right, top),
            strokeWidth = 0.7.dp.toPx(),
        )
        drawLine(
            color = hairline.copy(alpha = 0.45f),
            start = Offset(left, bottom),
            end = Offset(right, bottom),
            strokeWidth = 0.7.dp.toPx(),
        )

        val shown = digits.takeLast(32)
        if (shown.isEmpty()) {
            // Subtle idle preview sine hairline
            val idle = Path()
            val steps = 60
            for (i in 0..steps) {
                val x = left + width * (i.toFloat() / steps)
                val y = midY + sin(i * 0.25) * spanH * 0.35f
                if (i == 0) idle.moveTo(x, y.toFloat()) else idle.lineTo(x, y.toFloat())
            }
            drawPath(idle, color = gold.copy(alpha = 0.22f), style = Stroke(width = 1.dp.toPx()))
            return@Canvas
        }

        val count = maxOf(shown.length, 10)
        val path = Path()
        val pts = shown.mapIndexed { idx, ch ->
            val d = if (ch in '0'..'9') ch - '0' else 5
            val x = left + width * (idx.toFloat() / (count - 1).coerceAtLeast(1))
            val norm = (d - 4.5f) / 4.5f // -1..1
            val y = midY - norm * spanH * 0.88f
            Offset(x, y)
        }

        pts.forEachIndexed { idx, pt ->
            if (idx == 0) {
                path.moveTo(pt.x, pt.y)
            } else {
                val prev = pts[idx - 1]
                val cx = (prev.x + pt.x) / 2f
                path.cubicTo(cx, prev.y, cx, pt.y, pt.x, pt.y)
            }
        }
        drawPath(
            path = path,
            color = gold,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
        )

        pts.forEachIndexed { idx, pt ->
            val isDecade = (idx + 1) % 10 == 0
            val isLatest = idx == pts.lastIndex
            if (isDecade || isLatest) {
                drawLine(
                    color = gold.copy(alpha = 0.35f),
                    start = Offset(pt.x, top),
                    end = Offset(pt.x, bottom),
                    strokeWidth = 0.8.dp.toPx(),
                )
            }
            drawCircle(
                color = if (isLatest) goldBright else gold,
                radius = if (isLatest) 4.5.dp.toPx() else if (isDecade) 3.dp.toPx() else 2.dp.toPx(),
                center = pt,
            )
        }
    }
}
