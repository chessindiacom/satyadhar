package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LocalizedCopy
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaGreenSoft
import com.example.ui.theme.TirangaSaffron
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/**
 * Dedicated 1-Tap Water Glass Tracker Card for the Home screen:
 * - Animated hydration ring + liquid wave fill visual for the configurable 8–10 glasses daily goal.
 * - Interactive 1-tap glass tiles (tap any glass to jump straight to that count, or tap the top glass to undo).
 * - Prominent 48dp "+1 Glass (250ml)" primary action and "-1" undo control.
 * - Persists both today's count and the 8/9/10-glass goal in local Jetpack DataStore.
 */
@Composable
fun WaterGlassTrackerCard(
    waterGlasses: Int,
    dailyGoal: Int,
    copy: LocalizedCopy,
    onWaterDelta: (Int) -> Unit,
    onSetWaterGlasses: (Int) -> Unit,
    onSelectDailyGoal: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeGoal = dailyGoal.coerceIn(8, 10)
    val rawProgress = (waterGlasses.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f)
    val goalReached = waterGlasses >= safeGoal

    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "water_progress_anim"
    )
    val accentColor by animateColorAsState(
        targetValue = if (goalReached) TirangaGreenBright else AshokaChakraBlue,
        label = "water_accent_anim"
    )

    val litersConsumed = waterGlasses * 0.25f
    val litersGoal = safeGoal * 0.25f
    val remainingGlasses = (safeGoal - waterGlasses).coerceAtLeast(0)
    val pct = (rawProgress * 100f).toInt()

    val statusText = when {
        goalReached -> "Daily Hydration Goal Reached!"
        remainingGlasses <= 2 -> "Almost there — just $remainingGlasses more glass${if (remainingGlasses == 1) "" else "es"}!"
        waterGlasses == 0 -> "Start your day with 1 warm glass of water"
        else -> "$remainingGlasses glass${if (remainingGlasses == 1) "" else "es"} left to reach your $safeGoal-glass target"
    }

    TirangaGlassCard(
        accentBorderColor = accentColor.copy(alpha = 0.55f),
        modifier = modifier.testTag("water_tracker_card")
    ) {
        // Header Row: Title + Goal Status Pill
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
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (goalReached) Icons.Rounded.CheckCircle else Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = copy.waterGlassTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.2f L / %.2f L • 250 ml per glass",
                            litersConsumed,
                            litersGoal
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (goalReached) TirangaGreenSoft else AshokaNavyDeep,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.65f))
            ) {
                Text(
                    text = if (goalReached) "GOAL MET" else "$pct%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Main Visual Row: Animated Circular Wave Gauge + Daily Goal Selector (8 / 9 / 10)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular Progress Ring + Liquid Wave Fill
            Box(
                modifier = Modifier.size(124.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 10.dp.toPx()
                    val innerRadius = (size.minDimension / 2f) - strokePx - 4.dp.toPx()
                    val center = Offset(size.width / 2f, size.height / 2f)

                    // Subtle dark inner vessel
                    drawCircle(
                        color = AshokaNavyDeep,
                        radius = innerRadius,
                        center = center
                    )

                    // Liquid fill clipped to inner circle
                    val fillRatio = animatedProgress.coerceIn(0f, 1f)
                    if (fillRatio > 0.01f) {
                        val circlePath = Path().apply {
                            addOval(
                                androidx.compose.ui.geometry.Rect(
                                    left = center.x - innerRadius,
                                    top = center.y - innerRadius,
                                    right = center.x + innerRadius,
                                    bottom = center.y + innerRadius
                                )
                            )
                        }
                        clipPath(circlePath) {
                            val topY = (center.y + innerRadius) - (innerRadius * 2f * fillRatio)
                            val waveAmp = 4.dp.toPx() * (1f - fillRatio * 0.45f)
                            val wavePath = Path().apply {
                                moveTo(center.x - innerRadius, size.height)
                                lineTo(center.x - innerRadius, topY)
                                val steps = 28
                                for (i in 0..steps) {
                                    val frac = i.toFloat() / steps
                                    val x = (center.x - innerRadius) + (innerRadius * 2f * frac)
                                    val y = topY + sin((frac * 2.0 * PI) + (fillRatio * 4.0)).toFloat() * waveAmp
                                    lineTo(x, y)
                                }
                                lineTo(center.x + innerRadius, size.height)
                                close()
                            }
                            drawPath(
                                path = wavePath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.55f),
                                        accentColor.copy(alpha = 0.22f)
                                    ),
                                    startY = topY,
                                    endY = center.y + innerRadius
                                )
                            )
                        }
                    }

                    // Outer progress track
                    drawArc(
                        color = GlassBorder,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )

                    // Animated progress sweep arc
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = if (goalReached) {
                                listOf(TirangaGreenBright, AshokaChakraBlue, TirangaGreenBright)
                            } else {
                                listOf(AshokaChakraBlue, TirangaSaffron, TirangaGreenBright, AshokaChakraBlue)
                            }
                        ),
                        startAngle = -90f,
                        sweepAngle = (animatedProgress * 360f).coerceAtLeast(6f),
                        useCenter = false,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$waterGlasses/$safeGoal",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        modifier = Modifier.testTag("water_count_value")
                    )
                    Text(
                        text = "glasses",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = TextPrimary.copy(alpha = 0.92f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Daily Goal (8–10 Glasses)",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(8, 9, 10).forEach { goalOption ->
                        val selected = safeGoal == goalOption
                        Surface(
                            onClick = { onSelectDailyGoal(goalOption) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) accentColor.copy(alpha = 0.22f) else AshokaNavyDeep,
                            border = BorderStroke(1.dp, if (selected) accentColor else GlassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("water_goal_${goalOption}_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$goalOption",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) accentColor else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Interactive 1-Tap Water Glass Row (8 to 10 glasses)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AshokaNavyDeep,
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "Tap any glass to log instantly",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (index in 1..safeGoal) {
                        val filled = index <= waterGlasses
                        val tileColor by animateColorAsState(
                            targetValue = if (filled) accentColor else GlassCardBg,
                            label = "water_tile_$index"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tileColor)
                                .border(
                                    width = 1.dp,
                                    color = if (filled) accentColor else GlassBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    // 1-tap fills up to this glass; tapping the highest filled glass toggles it off
                                    val nextCount = if (index == waterGlasses) index - 1 else index
                                    onSetWaterGlasses(nextCount)
                                }
                                .testTag("water_glass_tile_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalDrink,
                                contentDescription = "Water glass $index of $safeGoal",
                                tint = if (filled) AshokaNavyDeep else TextSecondary.copy(alpha = 0.55f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1-Tap Primary Action Controls (48dp accessible touch targets)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = { onWaterDelta(-1) },
                enabled = waterGlasses > 0,
                modifier = Modifier
                    .height(48.dp)
                    .width(72.dp)
                    .testTag("water_minus_btn"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (waterGlasses > 0) GlassBorder else GlassBorder.copy(alpha = 0.4f)),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Remove one glass",
                    tint = if (waterGlasses > 0) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Button(
                onClick = { onWaterDelta(1) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("water_quick_add_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = AshokaNavyDeep
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (goalReached) "+1 Extra Glass (250 ml)" else "+1 Glass Water (250 ml)",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
