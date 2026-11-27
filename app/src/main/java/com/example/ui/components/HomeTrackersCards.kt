package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.CyclingLiveState
import com.example.data.CyclingRide
import com.example.data.DesiFoodItem
import com.example.data.FamilyRole
import com.example.data.IndianWellnessData
import com.example.data.LocalizedCopy
import com.example.data.LoggedMealEntry
import com.example.data.RideMode
import com.example.data.SatyadharStrings
import com.example.data.SleepLogEntry
import com.example.service.MorningSleepConfirmationCardState
import com.example.service.SleepTrackingManager
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaChakraSoft
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaGreenSoft
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaSaffronSoft
import com.example.ui.theme.VerdictRed
import com.example.ui.theme.VerdictYellow
import java.util.Locale

/**
 * 1-Tap Multi-Member Family Profile Switcher (Self / Kids / Parents - Diabetes & BP)
 * Reused on Home, Scanner, and Profile screens.
 */
@Composable
fun FamilyRoleSwitcherRow(
    activeRole: FamilyRole,
    copy: LocalizedCopy,
    onSelectRole: (FamilyRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = GlassCardBg,
        border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.FamilyRestroom,
                    contentDescription = null,
                    tint = TirangaSaffron,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = copy.familyProfilesTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FamilyRole.entries.forEach { role ->
                    val selected = role == activeRole
                    val accent = when (role) {
                        FamilyRole.SELF -> AshokaChakraBlue
                        FamilyRole.KIDS -> TirangaSaffron
                        FamilyRole.PARENTS_DIABETES_BP -> TirangaGreenBright
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("family_role_${role.key}")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectRole(role) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accent.copy(alpha = 0.22f) else AshokaNavyDeep,
                        border = BorderStroke(1.dp, if (selected) accent else GlassBorder)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            Text(
                                text = SatyadharStrings.roleLabel(role, copy),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) accent else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dedicated Morning Sleep Confirmation Card surfaced automatically on Home when
 * SleepSegmentReceiver captures an overnight SleepSegmentEvent (or during the morning check-in window).
 * Lets the user verify or fine-tune their recorded sleep duration before saving.
 */
@Composable
fun MorningSleepConfirmationCard(
    cardState: MorningSleepConfirmationCardState,
    copy: LocalizedCopy,
    onConfirm: (String, String, Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var adjustedMinutes by remember(cardState.durationMinutes, cardState.startTimeLabel, cardState.endTimeLabel) {
        mutableIntStateOf(cardState.durationMinutes)
    }
    val (qualityBadge, healthTip) = remember(adjustedMinutes) {
        SleepTrackingManager.evaluateSleepQuality(adjustedMinutes)
    }
    val hrs = adjustedMinutes / 60
    val mins = adjustedMinutes % 60
    val accentColor = if (cardState.isAutoDetected) TirangaSaffron else AshokaChakraBlue
    val badgeColor = when {
        adjustedMinutes in 420..540 -> TirangaGreenBright
        adjustedMinutes < 360 -> VerdictRed
        else -> VerdictYellow
    }

    TirangaGlassCard(
        accentBorderColor = accentColor.copy(alpha = 0.72f),
        modifier = modifier.testTag("morning_sleep_confirm_card")
    ) {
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
                        .background(accentColor.copy(alpha = 0.18f))
                        .border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (cardState.isAutoDetected) Icons.Rounded.Verified else Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
                    ) {
                        val badgeLabel = when {
                            cardState.isAutoDetected && cardState.sleepConfidencePercent != null ->
                                "PLAY SERVICES SLEEP API • ${cardState.sleepConfidencePercent}% CONF"
                            cardState.isAutoDetected -> "PLAY SERVICES SLEEP API"
                            else -> "MORNING SLEEP CHECK-IN"
                        }
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = cardState.headline,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                }
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("morning_sleep_dismiss_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss morning sleep card",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Recorded Overnight Window + Live Duration & Quality Badge
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AshokaNavyDeep,
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${cardState.startTimeLabel} – ${cardState.endTimeLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${hrs}h ${mins}m",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            modifier = Modifier.testTag("morning_sleep_duration_value")
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = qualityBadge,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = healthTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary.copy(alpha = 0.88f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Fine-tune Duration Controls (-30m, -15m, +15m, +30m)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = { adjustedMinutes = (adjustedMinutes - 30).coerceAtLeast(120) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("morning_sleep_minus_30_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GlassBorder),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Text("-30m", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { adjustedMinutes = (adjustedMinutes - 15).coerceAtLeast(120) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("morning_sleep_minus_15_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GlassBorder),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Text("-15m", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { adjustedMinutes = (adjustedMinutes + 15).coerceAtMost(780) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("morning_sleep_plus_15_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Text("+15m", color = AshokaChakraBlue, style = MaterialTheme.typography.labelMedium)
            }
            OutlinedButton(
                onClick = { adjustedMinutes = (adjustedMinutes + 30).coerceAtMost(780) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("morning_sleep_plus_30_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                Text("+30m", color = AshokaChakraBlue, style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 1-Tap Verify & Save Button
        Button(
            onClick = { onConfirm(cardState.startTimeLabel, cardState.endTimeLabel, adjustedMinutes) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("morning_sleep_confirm_btn"),
            colors = ButtonDefaults.buttonColors(
                containerColor = TirangaGreenBright,
                contentColor = AshokaNavyDeep
            ),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${copy.sleepConfirmBtn} (${hrs}h ${mins}m)",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

/**
 * Automatic Sleep Tracker Card with Play Services Sleep API toggle, Morning Confirmation/Adjust,
 * 7-day duration bars, Consistency Score, Bedtime Reminder, and 1-tap Bhramari Pranayama shortcut.
 */
@Composable
fun SleepTrackerCard(
    sleepLogs: List<SleepLogEntry>,
    pendingSegment: SleepLogEntry?,
    consistencyScore: Int,
    sleepAutoActive: Boolean,
    bedtimeReminderEnabled: Boolean,
    copy: LocalizedCopy,
    onToggleAutoSleep: () -> Unit,
    onConfirmSleep: (String, String, Int) -> Unit,
    onToggleBedtimeReminder: () -> Unit,
    onOpenBhramari: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sleepPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleAutoSleep()
    }

    var draftMinutes by remember(pendingSegment) {
        mutableIntStateOf(pendingSegment?.durationMinutes ?: 450)
    }
    val startLabel = pendingSegment?.startTimeLabel ?: "11:00 PM"
    val endLabel = pendingSegment?.endTimeLabel ?: "6:30 AM"

    TirangaGlassCard(
        accentBorderColor = AshokaChakraBlue.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Rounded.Bedtime,
                    contentDescription = null,
                    tint = AshokaChakraBlue,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = copy.sleepTrackerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Consistency: $consistencyScore/100 • Target 7.5 hrs",
                        style = MaterialTheme.typography.labelSmall,
                        color = TirangaGreenBright
                    )
                }
            }
            Surface(
                onClick = {
                    if (sleepAutoActive) {
                        onToggleAutoSleep()
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val has = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACTIVITY_RECOGNITION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (has) onToggleAutoSleep()
                        else sleepPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                    } else {
                        onToggleAutoSleep()
                    }
                },
                shape = RoundedCornerShape(50),
                color = if (sleepAutoActive) TirangaGreenSoft else AshokaNavyDeep,
                border = BorderStroke(1.dp, if (sleepAutoActive) TirangaGreenBright else GlassBorder),
                modifier = Modifier.testTag("sleep_auto_toggle_btn")
            ) {
                Text(
                    text = if (sleepAutoActive) "AUTO ON" else "ENABLE AUTO",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (sleepAutoActive) TirangaGreenBright else AshokaChakraBlue,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Morning Sleep Confirmation / Quick Adjust Box
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = AshokaNavyDeep,
            border = BorderStroke(
                1.dp,
                if (pendingSegment != null) TirangaSaffron.copy(alpha = 0.7f) else GlassBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                val hrs = draftMinutes / 60
                val mins = draftMinutes % 60
                Text(
                    text = if (pendingSegment != null) {
                        "Auto-Detected: $startLabel – $endLabel • ${hrs}h ${mins}m"
                    } else {
                        "Morning Check-In: $startLabel – $endLabel • ${hrs}h ${mins}m"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { draftMinutes = (draftMinutes - 30).coerceAtLeast(180) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("sleep_minus_30_btn")
                    ) {
                        Text("-30m", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = { draftMinutes = (draftMinutes + 30).coerceAtMost(720) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, GlassBorder),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("sleep_plus_30_btn")
                    ) {
                        Text("+30m", color = AshokaChakraBlue, style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = { onConfirmSleep(startLabel, endLabel, draftMinutes) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("sleep_confirm_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TirangaGreenBright,
                            contentColor = AshokaNavyDeep
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = copy.sleepConfirmBtn,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 7-Day Sleep Duration Bar Chart
        if (sleepLogs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                sleepLogs.takeLast(7).forEach { log ->
                    val hours = log.durationMinutes / 60f
                    val barDp = ((hours / 9f).coerceIn(0.2f, 1f) * 48f).dp
                    val barColor = when {
                        log.durationMinutes in 420..540 -> TirangaGreenBright
                        log.durationMinutes >= 360 -> VerdictYellow
                        else -> VerdictRed
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format(Locale.US, "%.1fh", hours),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(barDp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(barColor)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = log.dayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bedtime Reminder Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = null,
                    tint = TirangaSaffron,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "10:30 PM Bedtime Wind-Down",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
            Switch(
                checked = bedtimeReminderEnabled,
                onCheckedChange = { onToggleBedtimeReminder() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = AshokaNavyDeep,
                    checkedTrackColor = TirangaSaffron
                ),
                modifier = Modifier.testTag("bedtime_reminder_switch")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 1-Tap 5-Min Bhramari Pranayama for Deep Sleep
        OutlinedButton(
            onClick = onOpenBhramari,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .testTag("sleep_bhramari_shortcut_btn"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, TirangaSaffron.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = Icons.Rounded.SelfImprovement,
                contentDescription = null,
                tint = TirangaSaffron,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = copy.sleepBhramariBtn,
                style = MaterialTheme.typography.labelMedium,
                color = TirangaSaffron,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Dedicated Bike Riding & Cycling GPS Tracker Card:
 * Bicycle Workout vs Motorbike Commute mode, < 25m drift filter, > 65 km/h spike filter,
 * MET calories, week/lifetime counts, and saved Ride History.
 */
@Composable
fun CyclingTrackerCard(
    live: CyclingLiveState,
    rides: List<CyclingRide>,
    weekCount: Int,
    lifetimeCount: Int,
    copy: LocalizedCopy,
    onSelectMode: (RideMode) -> Unit,
    onStartRide: () -> Unit,
    onTogglePause: () -> Unit,
    onFinishRide: () -> Unit,
    onLogDemoRide: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val locationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val fineGranted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted) onStartRide()
    }

    TirangaGlassCard(
        accentBorderColor = TirangaGreenBright.copy(alpha = 0.45f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = if (live.mode == RideMode.BICYCLE) Icons.AutoMirrored.Rounded.DirectionsBike else Icons.Rounded.TwoWheeler,
                    contentDescription = null,
                    tint = TirangaGreenBright,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = copy.cyclingTrackerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "$weekCount this week • $lifetimeCount lifetime bicycle rides",
                        style = MaterialTheme.typography.labelSmall,
                        color = AshokaChakraBlue
                    )
                }
            }
            if (live.isTracking) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = TirangaGreenSoft,
                    border = BorderStroke(1.dp, TirangaGreenBright)
                ) {
                    Text(
                        text = if (live.isPaused) "PAUSED" else "GPS LIVE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TirangaGreenBright,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bicycle vs Motorbike Commute Mode Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RideModeChip(
                label = "Bicycle Workout",
                icon = Icons.AutoMirrored.Rounded.DirectionsBike,
                selected = live.mode == RideMode.BICYCLE,
                enabled = !live.isTracking,
                onClick = { onSelectMode(RideMode.BICYCLE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ride_mode_bicycle")
            )
            RideModeChip(
                label = "Motorbike Commute",
                icon = Icons.Rounded.TwoWheeler,
                selected = live.mode == RideMode.MOTORBIKE_COMMUTE,
                enabled = !live.isTracking,
                onClick = { onSelectMode(RideMode.MOTORBIKE_COMMUTE) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ride_mode_motorbike")
            )
        }

        if (live.motorbikeDetected) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Motorbike speed (>45 km/h) detected — calorie & step counts shielded automatically.",
                style = MaterialTheme.typography.labelSmall,
                color = VerdictYellow
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live Telemetry Trio
        val mins = live.durationSec / 60
        val secs = live.durationSec % 60
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MiniStatPill(
                value = String.format(Locale.US, "%.2f km", live.distanceKm),
                label = "Distance",
                accent = TirangaGreenBright,
                modifier = Modifier.weight(1f)
            )
            MiniStatPill(
                value = String.format(Locale.US, "%.1f km/h", live.currentSpeedKmh),
                label = String.format(Locale.US, "Avg %.1f", live.avgSpeedKmh),
                accent = AshokaChakraBlue,
                modifier = Modifier.weight(1f)
            )
            MiniStatPill(
                value = String.format(Locale.US, "%02d:%02d", mins, secs),
                label = "${live.caloriesBurned} kcal",
                accent = TirangaSaffron,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Controls
        if (!live.isTracking) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val hasLoc = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasLoc) {
                            onStartRide()
                        } else {
                            val reqs = mutableListOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                reqs.add(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            locationPermLauncher.launch(reqs.toTypedArray())
                        }
                    },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(46.dp)
                        .testTag("start_cycling_ride_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TirangaGreenBright,
                        contentColor = AshokaNavyDeep
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = copy.startRideBtn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                OutlinedButton(
                    onClick = onLogDemoRide,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("demo_cycling_ride_btn"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "+5.4km Demo",
                        style = MaterialTheme.typography.labelMedium,
                        color = AshokaChakraBlue
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onTogglePause,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("pause_cycling_ride_btn"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TirangaSaffron)
                ) {
                    Icon(
                        imageVector = if (live.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = null,
                        tint = TirangaSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (live.isPaused) "Resume" else "Pause",
                        color = TirangaSaffron,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = onFinishRide,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("finish_cycling_ride_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdictRed,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = copy.finishRideBtn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Recent Ride History (last 3 rides)
        if (rides.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Recent Rides",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            rides.take(3).forEach { ride ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AshokaNavyDeep,
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (ride.mode == RideMode.BICYCLE) {
                                    String.format(Locale.US, "Bicycle • %.2f km", ride.distanceKm)
                                } else {
                                    String.format(Locale.US, "Motorbike Commute • %.2f km", ride.distanceKm)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "${ride.dateIso} • ${ride.timeLabel} • Avg ${String.format(Locale.US, "%.1f", ride.avgSpeedKmh)} km/h",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "${ride.caloriesBurned} kcal",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (ride.mode == RideMode.BICYCLE) TirangaSaffron else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RideModeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) TirangaGreenSoft else AshokaNavyDeep,
        border = BorderStroke(1.dp, if (selected) TirangaGreenBright else GlassBorder)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) TirangaGreenBright else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (selected) TirangaGreenBright else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MiniStatPill(
    value: String,
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = AshokaNavyDeep,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}

/**
 * Indian Thali Nutrition (62 everyday Desi foods -> protein g & calories) + 1-Tap Water Glass Tracker.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesiThaliAndWaterCard(
    waterGlasses: Int,
    loggedMeals: List<LoggedMealEntry>,
    todayCalories: Int,
    todayProtein: Float,
    copy: LocalizedCopy,
    onWaterDelta: (Int) -> Unit,
    onLogFood: (DesiFoodItem) -> Unit,
    onRemoveMeal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var foodQuery by remember { mutableStateOf("") }
    val matchingFoods = remember(foodQuery) {
        val q = foodQuery.trim().lowercase()
        if (q.isBlank()) IndianWellnessData.desiFoods.take(12)
        else IndianWellnessData.desiFoods.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }.take(16)
    }

    TirangaGlassCard(
        accentBorderColor = TirangaSaffron.copy(alpha = 0.4f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.RestaurantMenu,
                    contentDescription = null,
                    tint = TirangaSaffron,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = copy.thaliTrackerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = String.format(Locale.US, "%d kcal • %.1fg protein today", todayCalories, todayProtein),
                        style = MaterialTheme.typography.labelSmall,
                        color = TirangaGreenBright
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Searchable Desi Thali Food Quick-Add (62 everyday Indian foods)
        OutlinedTextField(
            value = foodQuery,
            onValueChange = { foodQuery = it },
            placeholder = {
                Text(
                    text = "Search 62 Desi foods (Roti, Dal, Paneer, Sattu, Idli...)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = TirangaSaffron, modifier = Modifier.size(18.dp))
            },
            trailingIcon = {
                if (foodQuery.isNotEmpty()) {
                    IconButton(onClick = { foodQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("desi_food_search_input"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TirangaSaffron,
                unfocusedBorderColor = GlassBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = AshokaNavyDeep,
                unfocusedContainerColor = AshokaNavyDeep
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(matchingFoods, key = { it.id }) { food ->
                Surface(
                    onClick = { onLogFood(food) },
                    shape = RoundedCornerShape(12.dp),
                    color = GlassCardElevated,
                    border = BorderStroke(1.dp, TirangaSaffron.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("log_desi_food_${food.id}")
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = "+ ${food.name}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${food.servingLabel} • ${food.calories} kcal • ${food.proteinGrams}g P",
                            style = MaterialTheme.typography.labelSmall,
                            color = TirangaSaffron
                        )
                    }
                }
            }
        }

        if (loggedMeals.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Logged Today (${loggedMeals.size})",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                loggedMeals.forEach { entry ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = TirangaGreenSoft,
                        border = BorderStroke(1.dp, TirangaGreenBright.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${entry.foodName} (${entry.calories}kcal)",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove ${entry.foodName}",
                                tint = TirangaGreenBright,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onRemoveMeal(entry.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
