package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.PoseAnimationType
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaWhite

/**
 * Custom continuously looping animated vector Yoga stage tailored to each pose.
 */
@Composable
fun YogaPoseStage(
    animationType: PoseAnimationType,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "yoga_pose_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (isActive) 2800 else 4400,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pose_phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF102446),
                        AshokaNavyDeep
                    )
                )
            )
            .border(1.dp, GlassBorderBright, RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val floorY = h * 0.82f

            // Glowing Prana Aura Rings
            drawCircle(
                color = AshokaChakraBlue.copy(alpha = 0.08f),
                radius = h * 0.34f * pulse,
                center = Offset(cx, h * 0.45f)
            )
            drawCircle(
                color = TirangaSaffron.copy(alpha = 0.14f),
                radius = h * 0.24f * pulse,
                center = Offset(cx, h * 0.45f),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Tricolor Yoga Mat line
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        TirangaSaffron.copy(alpha = 0.85f),
                        TirangaWhite.copy(alpha = 0.9f),
                        TirangaGreenBright.copy(alpha = 0.85f)
                    ),
                    startX = w * 0.14f,
                    endX = w * 0.86f
                ),
                start = Offset(w * 0.14f, floorY),
                end = Offset(w * 0.86f, floorY),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )

            when (animationType) {
                PoseAnimationType.TADASANA -> drawTadasana(cx, floorY, h, phase)
                PoseAnimationType.BHUJANGASANA -> drawBhujangasana(cx, floorY, w, h, phase)
                PoseAnimationType.PASCHIMOTTANASANA -> drawPaschimottanasana(cx, floorY, w, h, phase)
                PoseAnimationType.SURYA_NAMASKAR -> drawSuryaNamaskar(cx, floorY, w, h, phase)
                PoseAnimationType.NAUKASANA -> drawNaukasana(cx, floorY, w, h, phase)
                PoseAnimationType.KAPALBHATI -> drawKapalbhati(cx, floorY, h, phase)
                PoseAnimationType.VAJRASANA -> drawVajrasana(cx, floorY, h, phase)
                PoseAnimationType.MOBILITY_FLOW -> drawMobilityFlow(cx, floorY, h, phase)
            }
        }
    }
}

private fun DrawScope.drawLimb(
    start: Offset,
    end: Offset,
    color: Color = TirangaWhite,
    strokeDp: Float = 6.5f
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeDp.dp.toPx(),
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawHead(center: Offset, radiusDp: Float = 12f) {
    drawCircle(color = TirangaSaffron, radius = radiusDp.dp.toPx(), center = center)
    drawCircle(
        color = TirangaWhite.copy(alpha = 0.5f),
        radius = (radiusDp + 3f).dp.toPx(),
        center = center,
        style = Stroke(width = 1.5.dp.toPx())
    )
}

private fun DrawScope.drawTadasana(cx: Float, floorY: Float, h: Float, phase: Float) {
    val lift = phase * h * 0.08f
    val ankleY = floorY - lift
    val hip = Offset(cx, ankleY - h * 0.28f)
    val shoulder = Offset(cx, hip.y - h * 0.22f)
    val head = Offset(cx, shoulder.y - h * 0.09f)
    val handTop = Offset(cx, head.y - h * 0.16f - phase * h * 0.04f)

    drawLimb(Offset(cx - 10.dp.toPx(), ankleY), hip, AshokaChakraBlue)
    drawLimb(Offset(cx + 10.dp.toPx(), ankleY), hip, AshokaChakraBlue)
    drawLimb(hip, shoulder, TirangaWhite, 8f)
    drawLimb(shoulder, Offset(cx - 18.dp.toPx(), shoulder.y - h * 0.14f), TirangaGreenBright)
    drawLimb(Offset(cx - 18.dp.toPx(), shoulder.y - h * 0.14f), handTop, TirangaGreenBright)
    drawLimb(shoulder, Offset(cx + 18.dp.toPx(), shoulder.y - h * 0.14f), TirangaGreenBright)
    drawLimb(Offset(cx + 18.dp.toPx(), shoulder.y - h * 0.14f), handTop, TirangaGreenBright)
    drawHead(head)
}

private fun DrawScope.drawBhujangasana(cx: Float, floorY: Float, w: Float, h: Float, phase: Float) {
    val chestLift = h * 0.16f + phase * h * 0.14f
    val feet = Offset(cx - w * 0.26f, floorY - 4.dp.toPx())
    val hip = Offset(cx - w * 0.04f, floorY - 6.dp.toPx())
    val chest = Offset(cx + w * 0.14f, floorY - chestLift)
    val head = Offset(cx + w * 0.19f, chest.y - h * 0.09f)
    val hand = Offset(cx + w * 0.14f, floorY - 4.dp.toPx())

    drawLimb(feet, hip, AshokaChakraBlue, 7f)
    drawLimb(hip, chest, TirangaWhite, 8f)
    drawLimb(chest, hand, TirangaGreenBright, 6f)
    drawHead(head)
}

private fun DrawScope.drawPaschimottanasana(cx: Float, floorY: Float, w: Float, h: Float, phase: Float) {
    val hip = Offset(cx - w * 0.14f, floorY - 6.dp.toPx())
    val feet = Offset(cx + w * 0.22f, floorY - 6.dp.toPx())
    val foldX = hip.x + w * 0.14f + phase * w * 0.14f
    val foldY = floorY - h * 0.34f + phase * h * 0.16f
    val shoulder = Offset(foldX, foldY)
    val head = Offset(shoulder.x + w * 0.05f, shoulder.y - h * 0.06f)

    drawLimb(hip, feet, AshokaChakraBlue, 7.5f)
    drawLimb(hip, shoulder, TirangaWhite, 8f)
    drawLimb(shoulder, Offset(feet.x - (1f - phase) * w * 0.08f, feet.y - 4.dp.toPx()), TirangaGreenBright, 6f)
    drawHead(head)
}

private fun DrawScope.drawSuryaNamaskar(cx: Float, floorY: Float, w: Float, h: Float, phase: Float) {
    // Smooth flow between tall sun-stretch and downward-dog triangle
    val sunCenter = Offset(cx + w * 0.24f, h * 0.20f)
    drawCircle(color = TirangaSaffron.copy(alpha = 0.22f + phase * 0.18f), radius = 22.dp.toPx(), center = sunCenter)
    drawCircle(color = TirangaSaffron, radius = 10.dp.toPx(), center = sunCenter)

    val foot = Offset(cx - w * 0.16f, floorY - 4.dp.toPx())
    val hip = Offset(
        cx - w * 0.04f + phase * w * 0.06f,
        floorY - h * 0.34f - phase * h * 0.10f
    )
    val shoulder = Offset(
        cx + w * 0.06f + phase * w * 0.10f,
        floorY - h * 0.50f + phase * h * 0.24f
    )
    val hand = Offset(
        cx + w * 0.14f + phase * w * 0.12f,
        floorY - h * 0.66f + phase * h * 0.62f
    )
    val head = Offset(shoulder.x + 6.dp.toPx(), shoulder.y - 16.dp.toPx())

    drawLimb(foot, hip, AshokaChakraBlue, 7f)
    drawLimb(hip, shoulder, TirangaWhite, 8f)
    drawLimb(shoulder, hand, TirangaGreenBright, 6f)
    drawHead(head)
}

private fun DrawScope.drawNaukasana(cx: Float, floorY: Float, w: Float, h: Float, phase: Float) {
    val sway = (phase - 0.5f) * h * 0.06f
    val hip = Offset(cx, floorY - 8.dp.toPx())
    val shoulder = Offset(cx - w * 0.16f, floorY - h * 0.28f - sway)
    val feet = Offset(cx + w * 0.20f, floorY - h * 0.30f + sway)
    val hand = Offset(cx + w * 0.06f, shoulder.y + 4.dp.toPx())
    val head = Offset(shoulder.x - 10.dp.toPx(), shoulder.y - 16.dp.toPx())

    drawLimb(hip, feet, AshokaChakraBlue, 7.5f)
    drawLimb(hip, shoulder, TirangaWhite, 8f)
    drawLimb(shoulder, hand, TirangaGreenBright, 6f)
    drawHead(head)
}

private fun DrawScope.drawKapalbhati(cx: Float, floorY: Float, h: Float, phase: Float) {
    val hip = Offset(cx, floorY - 8.dp.toPx())
    val shoulder = Offset(cx, floorY - h * 0.36f)
    val head = Offset(cx, shoulder.y - h * 0.12f)

    // Animated breathing energy waves around core
    val breathRadius = (16f + phase * 18f).dp.toPx()
    drawCircle(
        color = TirangaGreenBright.copy(alpha = 0.25f + phase * 0.2f),
        radius = breathRadius,
        center = Offset(cx, (hip.y + shoulder.y) / 2f),
        style = Stroke(width = 2.dp.toPx())
    )

    // Cross-legged seated lotus base
    drawLimb(hip, Offset(cx - 38.dp.toPx(), floorY - 6.dp.toPx()), AshokaChakraBlue, 7f)
    drawLimb(hip, Offset(cx + 38.dp.toPx(), floorY - 6.dp.toPx()), AshokaChakraBlue, 7f)
    drawLimb(hip, shoulder, TirangaWhite, 8.5f)
    drawLimb(shoulder, Offset(cx - 32.dp.toPx(), floorY - 12.dp.toPx()), TirangaGreenBright, 6f)
    drawLimb(shoulder, Offset(cx + 32.dp.toPx(), floorY - 12.dp.toPx()), TirangaGreenBright, 6f)
    drawHead(head)
}

private fun DrawScope.drawVajrasana(cx: Float, floorY: Float, h: Float, phase: Float) {
    val breatheLift = phase * 5.dp.toPx()
    val knee = Offset(cx + 22.dp.toPx(), floorY - 6.dp.toPx())
    val heel = Offset(cx - 22.dp.toPx(), floorY - 6.dp.toPx())
    val hip = Offset(cx - 10.dp.toPx(), floorY - 18.dp.toPx())
    val shoulder = Offset(cx - 8.dp.toPx(), floorY - h * 0.42f - breatheLift)
    val head = Offset(cx - 6.dp.toPx(), shoulder.y - h * 0.12f)

    drawLimb(heel, knee, AshokaChakraBlue, 7.5f)
    drawLimb(knee, hip, AshokaChakraBlue, 7.5f)
    drawLimb(hip, shoulder, TirangaWhite, 8.5f)
    drawLimb(shoulder, Offset(cx + 14.dp.toPx(), floorY - 22.dp.toPx()), TirangaGreenBright, 6f)
    drawHead(head)
}

private fun DrawScope.drawMobilityFlow(cx: Float, floorY: Float, h: Float, phase: Float) {
    val squatDrop = phase * h * 0.12f
    val leftFoot = Offset(cx - 22.dp.toPx(), floorY - 4.dp.toPx())
    val rightFoot = Offset(cx + 22.dp.toPx(), floorY - 4.dp.toPx())
    val hip = Offset(cx, floorY - h * 0.30f + squatDrop)
    val shoulder = Offset(cx, hip.y - h * 0.22f)
    val head = Offset(cx, shoulder.y - h * 0.10f)
    val armSpreadY = shoulder.y - h * 0.14f * (1f - phase * 0.5f)

    drawLimb(leftFoot, hip, AshokaChakraBlue, 7f)
    drawLimb(rightFoot, hip, AshokaChakraBlue, 7f)
    drawLimb(hip, shoulder, TirangaWhite, 8.5f)
    drawLimb(shoulder, Offset(cx - 38.dp.toPx(), armSpreadY), TirangaGreenBright, 6.5f)
    drawLimb(shoulder, Offset(cx + 38.dp.toPx(), armSpreadY), TirangaGreenBright, 6.5f)
    drawHead(head)
}
