package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AgeGroup
import com.example.data.AppLanguage
import com.example.data.HealthGoal
import com.example.data.LocalizedCopy
import com.example.data.SatyadharStrings
import com.example.ui.components.AshokaChakraAura
import com.example.ui.components.FlowingTirangaRibbon
import com.example.ui.components.MiniAshokaChakra
import com.example.ui.components.TirangaGlassCard
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaChakraSoft
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaSaffronSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    selectedLanguage: AppLanguage,
    copy: LocalizedCopy,
    onSelectLanguage: (AppLanguage) -> Unit,
    onComplete: (String, Float, Float, AgeGroup, HealthGoal) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var name by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("168") }
    var weightText by remember { mutableStateOf("64") }
    var ageGroup by remember { mutableStateOf(AgeGroup.AGE_18_35) }
    var healthGoal by remember { mutableStateOf(HealthGoal.HEIGHT_POSTURE) }

    BackHandler(enabled = step == 2) {
        step = 1
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(AshokaNavyDeep, AshokaNavyDeep.copy(blue = 0.16f), AshokaNavyDeep)
                )
            )
    ) {
        // Slowly rotating dashed Ashoka Chakra aura rings in onboarding background
        AshokaChakraAura(
            modifier = Modifier
                .size(340.dp)
                .align(Alignment.TopEnd)
                .offset(x = 90.dp, y = (-40).dp),
            alpha = 0.24f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FlowingTirangaRibbon()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Brand Header
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MiniAshokaChakra(size = 38.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = copy.appName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = copy.tagline,
                            style = MaterialTheme.typography.labelMedium,
                            color = TirangaSaffron
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Step Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(TirangaSaffron)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (step == 2) TirangaGreenBright else GlassBorder)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                    if (currentStep == 1) {
                        Column {
                            Text(
                                text = copy.chooseLanguageTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = copy.chooseLanguageSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            // Visual 2-column grid of all 7 Indian languages
                            val languages = AppLanguage.entries
                            for (rowStart in languages.indices step 2) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    for (offset in 0..1) {
                                        val idx = rowStart + offset
                                        if (idx < languages.size) {
                                            val lang = languages[idx]
                                            val isSelected = lang == selectedLanguage
                                            LanguageTile(
                                                lang = lang,
                                                selected = isSelected,
                                                onClick = { onSelectLanguage(lang) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { step = 2 },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("onboarding_continue_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TirangaSaffron,
                                    contentColor = AshokaNavyDeep
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = copy.continueBtn,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null
                                )
                            }
                        }
                    } else {
                        Column {
                            Text(
                                text = copy.personalizeTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = copy.personalizeSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            TirangaGlassCard {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text(copy.nameLabel) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_name_input"),
                                    colors = onboardingFieldColors(),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = heightText,
                                        onValueChange = { heightText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text(copy.heightLabel) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("onboarding_height_input"),
                                        colors = onboardingFieldColors(),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    OutlinedTextField(
                                        value = weightText,
                                        onValueChange = { weightText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text(copy.weightLabel) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("onboarding_weight_input"),
                                        colors = onboardingFieldColors(),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = copy.ageGroupLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AshokaChakraBlue
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AgeGroup.entries.forEach { group ->
                                        val active = ageGroup == group
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (active) TirangaSaffronSoft else AshokaNavyDeep,
                                            border = BorderStroke(
                                                1.dp,
                                                if (active) TirangaSaffron else GlassBorder
                                            ),
                                            modifier = Modifier
                                                .testTag("age_group_${group.key}")
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { ageGroup = group }
                                        ) {
                                            Text(
                                                text = group.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (active) TirangaSaffron else TextSecondary,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = copy.healthGoalLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            HealthGoal.entries.forEach { goal ->
                                val selected = healthGoal == goal
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 10.dp)
                                        .testTag("health_goal_${goal.key}")
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { healthGoal = goal },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) AshokaChakraSoft else GlassCardBg,
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (selected) AshokaChakraBlue else GlassBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) TirangaSaffron.copy(alpha = 0.25f)
                                                    else AshokaNavyDeep
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = goalIcon(goal),
                                                contentDescription = null,
                                                tint = if (selected) TirangaSaffron else AshokaChakraBlue,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = SatyadharStrings.goalLabel(goal, copy),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Selected goal",
                                                tint = TirangaGreenBright
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { step = 1 },
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("onboarding_back_btn"),
                                    border = BorderStroke(1.dp, GlassBorder),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = copy.backBtn,
                                        tint = TextPrimary
                                    )
                                }

                                Button(
                                    onClick = {
                                        val h = heightText.toFloatOrNull() ?: 168f
                                        val w = weightText.toFloatOrNull() ?: 64f
                                        onComplete(name, h, w, ageGroup, healthGoal)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("onboarding_finish_btn"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = TirangaGreenBright,
                                        contentColor = AshokaNavyDeep
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = copy.startJourneyBtn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageTile(
    lang: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag("onboarding_lang_${lang.code}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) GlassCardElevated else GlassCardBg,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) TirangaSaffron else GlassBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (selected) TirangaSaffron.copy(alpha = 0.22f)
                        else AshokaNavyDeep
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lang.scriptHint,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (selected) TirangaSaffron else AshokaChakraBlue
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = lang.nativeName,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = lang.englishName,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) TirangaGreenBright else TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun onboardingFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AshokaChakraBlue,
    unfocusedBorderColor = GlassBorder,
    focusedLabelColor = AshokaChakraBlue,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = TirangaSaffron,
    focusedContainerColor = AshokaNavyDeep,
    unfocusedContainerColor = AshokaNavyDeep
)

private fun goalIcon(goal: HealthGoal): ImageVector = when (goal) {
    HealthGoal.HEIGHT_POSTURE -> Icons.Rounded.Height
    HealthGoal.WEIGHT_LOSS -> Icons.Rounded.LocalFireDepartment
    HealthGoal.WEIGHT_GAIN -> Icons.Rounded.FitnessCenter
    HealthGoal.DIABETES_ALERTS -> Icons.Rounded.MonitorHeart
    HealthGoal.KIDS_FAMILY -> Icons.Rounded.FamilyRestroom
}
