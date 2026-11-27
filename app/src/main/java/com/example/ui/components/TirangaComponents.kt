package com.example.ui.components

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppLanguage
import com.example.data.HealthGoal
import com.example.data.LocalizedCopy
import com.example.data.SatyadharStrings
import com.example.data.VerdictLevel
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaChakraSoft
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavyMid
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaGreenDeep
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaWhite
import com.example.ui.theme.VerdictGreen
import com.example.ui.theme.VerdictGreenSoft
import com.example.ui.theme.VerdictRed
import com.example.ui.theme.VerdictRedSoft
import com.example.ui.theme.VerdictYellow
import com.example.ui.theme.VerdictYellowSoft
import com.example.viewmodel.ActiveVideoModal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature continuously flowing Tiranga ribbon fixed at the very top of the screen.
 */
@Composable
fun FlowingTirangaRibbon(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "tiranga_ribbon")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ribbon_shift"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(4.dp)
    ) {
        val w = size.width
        val offset = shift * w
        val brush = Brush.horizontalGradient(
            colors = listOf(
                TirangaSaffron,
                TirangaWhite,
                TirangaGreenBright,
                AshokaChakraBlue,
                TirangaSaffron,
                TirangaWhite,
                TirangaGreenBright
            ),
            startX = -w + offset,
            endX = w + offset
        )
        drawRect(brush = brush, size = size)
    }
}

/**
 * Slowly rotating dashed Ashoka Chakra aura rings for Onboarding & Hero banners.
 */
@Composable
fun AshokaChakraAura(
    modifier: Modifier = Modifier,
    alpha: Float = 0.28f
) {
    val transition = rememberInfiniteTransition(label = "chakra_aura")
    val outerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_angle"
    )
    val innerAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_angle"
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2f

        rotate(outerAngle, pivot = center) {
            drawCircle(
                color = AshokaChakraBlue.copy(alpha = alpha),
                radius = maxRadius * 0.94f,
                center = center,
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                )
            )
            drawCircle(
                color = TirangaSaffron.copy(alpha = alpha * 0.7f),
                radius = maxRadius * 0.78f,
                center = center,
                style = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 14f), 0f)
                )
            )
        }

        rotate(innerAngle, pivot = center) {
            val spokeRadius = maxRadius * 0.62f
            drawCircle(
                color = TirangaGreenBright.copy(alpha = alpha * 0.65f),
                radius = spokeRadius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            for (i in 0 until 24) {
                val rad = (i * 15.0) * PI / 180.0
                val endX = center.x + (spokeRadius * cos(rad)).toFloat()
                val endY = center.y + (spokeRadius * sin(rad)).toFloat()
                drawLine(
                    color = AshokaChakraBlue.copy(alpha = alpha * 0.5f),
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
    }
}

/**
 * Crisp slowly rotating mini Ashoka Chakra emblem for the sticky header.
 */
@Composable
fun MiniAshokaChakra(
    size: Dp = 28.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "mini_chakra")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mini_chakra_angle"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f - 2.dp.toPx()

        drawCircle(
            color = AshokaChakraBlue.copy(alpha = 0.16f),
            radius = radius + 2.dp.toPx(),
            center = center
        )
        rotate(angle, pivot = center) {
            drawCircle(
                color = AshokaChakraBlue,
                radius = radius,
                center = center,
                style = Stroke(width = 1.8.dp.toPx())
            )
            for (i in 0 until 12) {
                val rad = (i * 30.0) * PI / 180.0
                drawLine(
                    color = AshokaChakraBlue,
                    start = center,
                    end = Offset(
                        center.x + (radius * cos(rad)).toFloat(),
                        center.y + (radius * sin(rad)).toFloat()
                    ),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawCircle(
                color = TirangaSaffron,
                radius = 2.5.dp.toPx(),
                center = center
            )
        }
    }
}

/**
 * Frosted glassmorphism surface card with subtle glowing border.
 */
@Composable
fun TirangaGlassCard(
    modifier: Modifier = Modifier,
    accentBorderColor: Color = GlassBorder,
    containerColor: Color = GlassCardBg,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentBorderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Sticky Top Header with flowing Tiranga ribbon, rotating mini-chakra, goal badge & quick language switcher.
 */
@Composable
fun SatyadharTopBar(
    copy: LocalizedCopy,
    language: AppLanguage,
    activeGoal: HealthGoal,
    onLanguageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AshokaNavyDeep.copy(alpha = 0.96f))
            .statusBarsPadding()
    ) {
        FlowingTirangaRibbon()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                MiniAshokaChakra(size = 30.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = copy.appName,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(TirangaGreenDeep.copy(alpha = 0.35f))
                                .border(1.dp, TirangaGreenBright.copy(alpha = 0.5f), RoundedCornerShape(50))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "100% FREE",
                                style = MaterialTheme.typography.labelSmall,
                                color = TirangaGreenBright
                            )
                        }
                    }
                    Text(
                        text = SatyadharStrings.goalLabel(activeGoal, copy),
                        style = MaterialTheme.typography.labelMedium,
                        color = AshokaChakraBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GlassCardElevated,
                border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.45f)),
                modifier = Modifier
                    .testTag("top_language_switcher")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onLanguageClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = "Switch language",
                        tint = TirangaSaffron,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = language.nativeName,
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(GlassBorder)
        )
    }
}

@Composable
fun VerdictBadge(
    verdict: VerdictLevel,
    copy: LocalizedCopy,
    modifier: Modifier = Modifier
) {
    val (bg, fg, label) = when (verdict) {
        VerdictLevel.RED -> Triple(VerdictRedSoft, VerdictRed, copy.verdictRed)
        VerdictLevel.YELLOW -> Triple(VerdictYellowSoft, VerdictYellow, copy.verdictYellow)
        VerdictLevel.GREEN -> Triple(VerdictGreenSoft, VerdictGreen, copy.verdictGreen)
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.65f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = fg
        )
    }
}

@Composable
fun LanguagePickerDialog(
    currentLanguage: AppLanguage,
    title: String,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = AshokaNavyMid,
            border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close language picker",
                            tint = TextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == currentLanguage
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .testTag("dialog_lang_${lang.code}")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(lang) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) AshokaChakraSoft else GlassCardBg,
                        border = BorderStroke(
                            1.dp,
                            if (selected) AshokaChakraBlue else GlassBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) TirangaSaffron.copy(alpha = 0.25f)
                                            else AshokaNavyDeep
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang.scriptHint,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) TirangaSaffron else AshokaChakraBlue
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = lang.nativeName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = TirangaGreenBright
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean embedded YouTube modal player with a fallback "Open in YouTube" Intent action.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlayerModal(
    modal: ActiveVideoModal,
    openInYoutubeLabel: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val watchUrl = "https://www.youtube.com/watch?v=${modal.youtubeId}"
    val embedHtml = """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0">
          <style>
            html, body { margin: 0; padding: 0; background: #050b18; width: 100%; height: 100%; overflow: hidden; }
            iframe { width: 100%; height: 100%; border: 0; }
          </style>
        </head>
        <body>
          <iframe src="https://www.youtube-nocookie.com/embed/${modal.youtubeId}?playsinline=1&rel=0"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
            allowfullscreen>
          </iframe>
        </body>
        </html>
    """.trimIndent()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = AshokaNavyMid,
            border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = modal.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = modal.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = AshokaChakraBlue
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_video_modal")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close video",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(AshokaNavyDeep)
                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                webChromeClient = WebChromeClient()
                                webViewClient = WebViewClient()
                                loadDataWithBaseURL(
                                    "https://www.youtube-nocookie.com",
                                    embedHtml,
                                    "text/html",
                                    "utf-8",
                                    null
                                )
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(watchUrl)))
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_youtube_fallback_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TirangaSaffron,
                        contentColor = AshokaNavyDeep
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = openInYoutubeLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun TirangaToast(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = GlassCardElevated,
            border = BorderStroke(1.dp, TirangaSaffron.copy(alpha = 0.7f)),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TirangaGreenBright)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }
        }
    }
}
