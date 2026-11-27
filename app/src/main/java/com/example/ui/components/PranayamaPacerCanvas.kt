package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaSaffron
import com.example.viewmodel.BreathPhase
import com.example.viewmodel.PranayamaState
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visual Pranayama Breathing Pacer with expanding/contracting glowing tricolor Ashoka Chakra
 * circle synced to Inhale – Hold – Exhale cues.
 */
@Composable
fun PranayamaPacerCanvas(
    pranayama: PranayamaState,
    modifier: Modifier = Modifier
) {
    val targetScale = when {
        !pranayama.isRunning -> 0.58f
        pranayama.phase == BreathPhase.INHALE -> 0.94f
        pranayama.phase == BreathPhase.HOLD -> 0.94f
        else -> 0.44f
    }

    val phaseDurationMs = when (pranayama.phase) {
        BreathPhase.INHALE -> pranayama.selectedType.inhaleSec * 1000
        BreathPhase.HOLD -> 450
        BreathPhase.EXHALE -> pranayama.selectedType.exhaleSec * 1000
    }.coerceAtLeast(400)

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = phaseDurationMs, easing = FastOutSlowInEasing),
        label = "breath_scale"
    )

    val phaseLabel = when (pranayama.phase) {
        BreathPhase.INHALE -> "INHALE • श्वास लें"
        BreathPhase.HOLD -> "HOLD • रोकें"
        BreathPhase.EXHALE -> "EXHALE • छोड़ें"
    }
    val phaseColor = when (pranayama.phase) {
        BreathPhase.INHALE -> TirangaSaffron
        BreathPhase.HOLD -> AshokaChakraBlue
        BreathPhase.EXHALE -> TirangaGreenBright
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF102549), AshokaNavyDeep)
                )
            )
            .border(1.dp, GlassBorderBright, RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension * 0.44f
            val r = maxR * animatedScale

            // Outer glowing halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(phaseColor.copy(alpha = 0.28f), Color.Transparent),
                    center = center,
                    radius = r * 1.35f
                ),
                radius = r * 1.35f,
                center = center
            )

            // Tricolor concentric rings
            drawCircle(
                color = TirangaSaffron.copy(alpha = 0.55f),
                radius = r,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = TirangaGreenBright.copy(alpha = 0.45f),
                radius = r * 0.84f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = AshokaChakraBlue.copy(alpha = 0.35f),
                radius = r * 0.68f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // 24 subtle chakra spokes
            for (i in 0 until 24) {
                val rad = (i * 15.0) * PI / 180.0
                val sx = center.x + (r * 0.68f * cos(rad)).toFloat()
                val sy = center.y + (r * 0.68f * sin(rad)).toFloat()
                val ex = center.x + (r * 0.84f * cos(rad)).toFloat()
                val ey = center.y + (r * 0.84f * sin(rad)).toFloat()
                drawLine(
                    color = AshokaChakraBlue.copy(alpha = 0.4f),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = 1.2.dp.toPx()
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = pranayama.phaseSecondsLeft.toString(),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary
            )
            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = phaseColor
            )
            Text(
                text = "Cycle #${pranayama.completedCycles + 1}",
                style = MaterialTheme.typography.labelSmall,
                color = AshokaChakraBlue
            )
        }
    }
}
