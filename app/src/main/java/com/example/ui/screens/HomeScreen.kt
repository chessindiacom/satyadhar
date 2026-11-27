package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.BmiCategory
import com.example.data.DesiFoodItem
import com.example.data.FamilyRole
import com.example.data.LocalizedCopy
import com.example.data.RideMode
import com.example.data.SatyadharStrings
import com.example.data.YogaTrack
import com.example.data.classifyBmi
import com.example.ui.components.AshokaChakraAura
import com.example.ui.components.CyclingTrackerCard
import com.example.ui.components.DesiThaliAndWaterCard
import com.example.ui.components.FamilyRoleSwitcherRow
import com.example.ui.components.MorningSleepConfirmationCard
import com.example.ui.components.SleepTrackerCard
import com.example.ui.components.SwasthyaScoreCard
import com.example.ui.components.TirangaGlassCard
import com.example.ui.components.WaterGlassTrackerCard
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaGreenSoft
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaWhite
import com.example.ui.theme.VerdictGreen
import com.example.ui.theme.VerdictGreenSoft
import com.example.ui.theme.VerdictRed
import com.example.ui.theme.VerdictRedSoft
import com.example.ui.theme.VerdictYellow
import com.example.ui.theme.VerdictYellowSoft
import com.example.viewmodel.SatyadharUiState
import java.util.Locale

@Composable
fun HomeScreen(
    state: SatyadharUiState,
    copy: LocalizedCopy,
    onSelectFamilyRole: (FamilyRole) -> Unit,
    onShareWeeklyCard: () -> Unit,
    onToggleStepService: () -> Unit,
    onWalkTest: () -> Unit,
    onToggleAutoSleep: () -> Unit,
    onConfirmSleep: (String, String, Int) -> Unit,
    onDismissMorningSleep: () -> Unit,
    onToggleBedtimeReminder: () -> Unit,
    onOpenBhramari: () -> Unit,
    onSelectRideMode: (RideMode) -> Unit,
    onStartCyclingRide: () -> Unit,
    onTogglePauseCyclingRide: () -> Unit,
    onFinishCyclingRide: () -> Unit,
    onLogDemoRide: () -> Unit,
    onWaterDelta: (Int) -> Unit,
    onSetWaterGlasses: (Int) -> Unit,
    onSetWaterDailyGoal: (Int) -> Unit,
    onLogDesiFood: (DesiFoodItem) -> Unit,
    onRemoveMeal: (String) -> Unit,
    onUpdateMetrics: (Float, Float) -> Unit,
    onJumpToYoga: (YogaTrack) -> Unit,
    onNextSwap: () -> Unit
) {
    val context = LocalContext.current
    val stepPermsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onToggleStepService()
    }

    val bmi = state.profile.bmi
    val bmiCategory = classifyBmi(bmi)
    val recommendedYogaTrack = when (bmiCategory) {
        BmiCategory.UNDERWEIGHT -> YogaTrack.WEIGHT_GAIN
        BmiCategory.OVERWEIGHT -> YogaTrack.WEIGHT_LOSS
        BmiCategory.HEALTHY -> state.profile.goal.defaultYogaTrack
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Multi-Member Family Profile Switcher
        item {
            FamilyRoleSwitcherRow(
                activeRole = state.profile.activeFamilyRole,
                copy = copy,
                onSelectRole = onSelectFamilyRole
            )
        }

        // 2. Personalized Hero Greeting Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = GlassCardElevated,
                border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.4f))
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_wellness_1795688828439),
                        contentDescription = "Satyadhar wellness banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .alpha(0.42f)
                    )
                    AshokaChakraAura(
                        modifier = Modifier
                            .size(180.dp)
                            .align(Alignment.CenterEnd)
                            .offset(x = 34.dp),
                        alpha = 0.28f
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        AshokaNavyDeep.copy(alpha = 0.90f),
                                        AshokaNavyDeep.copy(alpha = 0.52f)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = TirangaSaffron,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = copy.dailyTipLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TirangaSaffron
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${copy.namaste}, ${state.profile.name.ifBlank { "Friend" }}!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = SatyadharStrings.goalTip(state.profile.goal, state.profile.language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // 2b. Morning Sleep Confirmation Card (surfaced by SleepTrackingManager / SleepSegmentReceiver)
        if (state.morningSleepCard.isVisible) {
            item(key = "morning_sleep_confirmation_card") {
                MorningSleepConfirmationCard(
                    cardState = state.morningSleepCard,
                    copy = copy,
                    onConfirm = onConfirmSleep,
                    onDismiss = onDismissMorningSleep
                )
            }
        }

        // 3. 7-Day Unified Swasthya Score + WhatsApp Share Card
        item {
            SwasthyaScoreCard(
                days = state.weeklySwasthyaDays,
                todayScore = state.todaySwasthyaScore,
                weeklyAverage = state.weeklyAverageSwasthyaScore,
                copy = copy,
                onShareClick = onShareWeeklyCard
            )
        }

        // 4. Pro Hardware Step Counter Card (Foreground Service + Height Stride + Vehicle Filter)
        item {
            TirangaGlassCard(accentBorderColor = TirangaSaffron.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                            contentDescription = null,
                            tint = TirangaSaffron
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = copy.stepCounterTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Stride %.2fm (calibrated to %dcm) • %s",
                                    state.stepState.strideMeters,
                                    state.stepState.heightCm.toInt(),
                                    if (state.stepState.usingHardwareHub) "Hardware Hub" else "Sensor Hub"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (state.stepState.sensorEnabled) TirangaGreenSoft else AshokaNavyDeep,
                        border = BorderStroke(
                            1.dp,
                            if (state.stepState.sensorEnabled) TirangaGreenBright else GlassBorder
                        )
                    ) {
                        Text(
                            text = if (state.stepState.sensorEnabled) "FGS LIVE" else "READY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (state.stepState.sensorEnabled) TirangaGreenBright else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (state.stepState.pausedInVehicle) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = VerdictYellowSoft,
                        border = BorderStroke(1.dp, VerdictYellow.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = VerdictYellow, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Motorbike / Vehicle detected — vibration filter paused fake steps.",
                                style = MaterialTheme.typography.labelSmall,
                                color = VerdictYellow
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val animatedSweep by animateFloatAsState(
                        targetValue = state.stepState.progress * 360f,
                        animationSpec = tween(durationMillis = 650),
                        label = "step_sweep"
                    )
                    Box(
                        modifier = Modifier.size(144.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokePx = 12.dp.toPx()
                            drawArc(
                                color = GlassBorder,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        TirangaSaffron,
                                        TirangaWhite,
                                        TirangaGreenBright,
                                        AshokaChakraBlue,
                                        TirangaSaffron
                                    )
                                ),
                                startAngle = -90f,
                                sweepAngle = animatedSweep.coerceAtLeast(8f),
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.stepState.steps.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                modifier = Modifier.testTag("step_count_value")
                            )
                            Text(
                                text = "/ ${state.stepState.dailyGoal}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = copy.stepsToday,
                                style = MaterialTheme.typography.labelSmall,
                                color = AshokaChakraBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StepMetricTile(
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = TirangaSaffron,
                            value = "${state.stepState.caloriesBurned} ${copy.kcalLabel}",
                            label = "Burned"
                        )
                        StepMetricTile(
                            icon = Icons.Rounded.Route,
                            tint = AshokaChakraBlue,
                            value = String.format(Locale.US, "%.2f %s", state.stepState.distanceKm, copy.kmLabel),
                            label = "Calibrated Distance"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (state.stepState.sensorEnabled) {
                                onToggleStepService()
                            } else {
                                val perms = mutableListOf<String>()
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    perms.add(Manifest.permission.ACTIVITY_RECOGNITION)
                                }
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                ) {
                                    perms.add(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                if (perms.isEmpty()) {
                                    onToggleStepService()
                                } else {
                                    stepPermsLauncher.launch(perms.toTypedArray())
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("step_sensor_toggle_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (state.stepState.sensorEnabled) TirangaGreenBright else AshokaChakraBlue
                        )
                    ) {
                        Icon(
                            imageVector = if (state.stepState.sensorEnabled) Icons.Rounded.Sensors else Icons.Rounded.SensorsOff,
                            contentDescription = null,
                            tint = if (state.stepState.sensorEnabled) TirangaGreenBright else AshokaChakraBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.stepState.sensorEnabled) copy.sensorOn else copy.sensorOff,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }

                    Button(
                        onClick = onWalkTest,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("walk_test_250_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TirangaSaffron,
                            contentColor = AshokaNavyDeep
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = copy.walkTestBtn,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // 4b. Dedicated 1-Tap Water Glass Tracker Card (8–10 Glasses Daily Goal, DataStore backed)
        item(key = "water_glass_tracker_card") {
            WaterGlassTrackerCard(
                waterGlasses = state.waterGlassesToday,
                dailyGoal = state.waterDailyGoal,
                copy = copy,
                onWaterDelta = onWaterDelta,
                onSetWaterGlasses = onSetWaterGlasses,
                onSelectDailyGoal = onSetWaterDailyGoal
            )
        }

        // 5. Automatic Sleep Tracker Card
        item {
            SleepTrackerCard(
                sleepLogs = state.sleepLogs,
                pendingSegment = state.pendingSleepSegment,
                consistencyScore = state.sleepConsistencyScore,
                sleepAutoActive = state.sleepAutoActive,
                bedtimeReminderEnabled = state.bedtimeReminderEnabled,
                copy = copy,
                onToggleAutoSleep = onToggleAutoSleep,
                onConfirmSleep = onConfirmSleep,
                onToggleBedtimeReminder = onToggleBedtimeReminder,
                onOpenBhramari = onOpenBhramari
            )
        }

        // 6. Bike Riding & Cycling GPS Tracker Card
        item {
            CyclingTrackerCard(
                live = state.cyclingLive,
                rides = state.cyclingRides,
                weekCount = state.bicycleRidesThisWeek,
                lifetimeCount = state.bicycleRidesLifetime,
                copy = copy,
                onSelectMode = onSelectRideMode,
                onStartRide = onStartCyclingRide,
                onTogglePause = onTogglePauseCyclingRide,
                onFinishRide = onFinishCyclingRide,
                onLogDemoRide = onLogDemoRide
            )
        }

        // 7. Indian Thali Nutrition & Water Tracker Card
        item {
            DesiThaliAndWaterCard(
                waterGlasses = state.waterGlassesToday,
                loggedMeals = state.loggedMealsToday,
                todayCalories = state.todayCaloriesLogged,
                todayProtein = state.todayProteinLogged,
                copy = copy,
                onWaterDelta = onWaterDelta,
                onLogFood = onLogDesiFood,
                onRemoveMeal = onRemoveMeal
            )
        }

        // 8. Interactive Height, Weight & BMI Planner
        item {
            val (bmiBg, bmiColor, bmiLabel) = when (bmiCategory) {
                BmiCategory.UNDERWEIGHT -> Triple(VerdictYellowSoft, VerdictYellow, copy.bmiUnderweight)
                BmiCategory.HEALTHY -> Triple(VerdictGreenSoft, VerdictGreen, copy.bmiHealthy)
                BmiCategory.OVERWEIGHT -> Triple(VerdictRedSoft, VerdictRed, copy.bmiOverweight)
            }

            TirangaGlassCard(accentBorderColor = AshokaChakraBlue.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MonitorWeight,
                            contentDescription = null,
                            tint = AshokaChakraBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = copy.bmiPlannerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(bmiBg)
                            .border(1.dp, bmiColor, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = bmiLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = bmiColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(AshokaNavyDeep)
                            .border(1.dp, bmiColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f", bmi),
                            style = MaterialTheme.typography.headlineMedium,
                            color = bmiColor
                        )
                        Text(
                            text = "BMI",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = SatyadharStrings.bmiAdvice(bmiCategory, state.profile.language),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary.copy(alpha = 0.92f),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${copy.heightLabel}: ${state.profile.heightCm.toInt()} cm",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    Text(
                        text = "${copy.weightLabel}: ${state.profile.weightKg.toInt()} kg",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                }
                Slider(
                    value = state.profile.heightCm,
                    onValueChange = { onUpdateMetrics(it, state.profile.weightKg) },
                    valueRange = 110f..210f,
                    colors = SliderDefaults.colors(
                        thumbColor = AshokaChakraBlue,
                        activeTrackColor = AshokaChakraBlue,
                        inactiveTrackColor = GlassBorder
                    )
                )
                Slider(
                    value = state.profile.weightKg,
                    onValueChange = { onUpdateMetrics(state.profile.heightCm, it) },
                    valueRange = 28f..140f,
                    colors = SliderDefaults.colors(
                        thumbColor = TirangaSaffron,
                        activeTrackColor = TirangaSaffron,
                        inactiveTrackColor = GlassBorder
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = { onJumpToYoga(recommendedYogaTrack) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("bmi_jump_yoga_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TirangaGreenBright,
                        contentColor = AshokaNavyDeep
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SelfImprovement,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.startYogaTrackBtn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // 9. Daily Smart Indian Food Swap Card
        item {
            val swap = state.activeFoodSwap
            TirangaGlassCard(accentBorderColor = TirangaGreenBright.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = copy.foodSwapTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onNextSwap,
                        modifier = Modifier.testTag("next_food_swap_btn"),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GlassBorder),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = TirangaSaffron,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = copy.nextSwapBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Image(
                    painter = painterResource(id = R.drawable.img_indian_superfoods_1795688829176),
                    contentDescription = "Healthy Indian whole food swap",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VerdictRedSoft,
                    border = BorderStroke(1.dp, VerdictRed.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Dangerous,
                            contentDescription = null,
                            tint = VerdictRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "${copy.avoidLabel}: ${swap.avoidTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = VerdictRed
                            )
                            Text(
                                text = swap.avoidReason,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VerdictGreenSoft,
                    border = BorderStroke(1.dp, VerdictGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = VerdictGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${copy.chooseInsteadLabel}: ${swap.swapTitle}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = VerdictGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(AshokaNavyDeep)
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = swap.costTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TirangaSaffron
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = swap.swapBenefit,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun StepMetricTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    value: String,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AshokaNavyDeep,
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
