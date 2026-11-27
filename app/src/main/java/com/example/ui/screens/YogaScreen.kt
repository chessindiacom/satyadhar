package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LocalizedCopy
import com.example.data.StarterData
import com.example.data.YogaTrack
import com.example.ui.components.TirangaGlassCard
import com.example.ui.components.YogaPoseStage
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
import com.example.viewmodel.SatyadharUiState
import java.util.Locale

@Composable
fun YogaScreen(
    state: SatyadharUiState,
    copy: LocalizedCopy,
    onSelectTrack: (YogaTrack) -> Unit,
    onSelectPose: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onNextPose: () -> Unit,
    onToggleVoiceCoach: () -> Unit,
    onWatchYoutubeGuide: (String, String, String) -> Unit
) {
    val activePose = state.currentPose
    val poses = state.trackPoses
    val nutritionTips = StarterData.trackNutritionTips[state.selectedYogaTrack].orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Track Header & 3 Track Selector Pills
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = copy.yogaTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (state.voiceCoachEnabled) TirangaGreenSoft else GlassCardBg,
                        border = BorderStroke(
                            1.dp,
                            if (state.voiceCoachEnabled) TirangaGreenBright else GlassBorder
                        ),
                        modifier = Modifier
                            .testTag("yoga_voice_coach_toggle")
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleVoiceCoach)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (state.voiceCoachEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = "Toggle voice coach",
                                tint = if (state.voiceCoachEnabled) TirangaGreenBright else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (state.voiceCoachEnabled) copy.voiceCoachOn else copy.voiceCoachOff,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.voiceCoachEnabled) TirangaGreenBright else TextSecondary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrackSelectorPill(
                        label = copy.trackHeight,
                        selected = state.selectedYogaTrack == YogaTrack.HEIGHT_POSTURE,
                        onClick = { onSelectTrack(YogaTrack.HEIGHT_POSTURE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("yoga_track_height")
                    )
                    TrackSelectorPill(
                        label = copy.trackLoss,
                        selected = state.selectedYogaTrack == YogaTrack.WEIGHT_LOSS,
                        onClick = { onSelectTrack(YogaTrack.WEIGHT_LOSS) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("yoga_track_loss")
                    )
                    TrackSelectorPill(
                        label = copy.trackGain,
                        selected = state.selectedYogaTrack == YogaTrack.WEIGHT_GAIN,
                        onClick = { onSelectTrack(YogaTrack.WEIGHT_GAIN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("yoga_track_gain")
                    )
                }
            }
        }

        // Active Animated Pose Stage + Countdown Timer
        item {
            TirangaGlassCard(accentBorderColor = TirangaSaffron.copy(alpha = 0.45f)) {
                YogaPoseStage(
                    animationType = activePose.animationType,
                    isActive = state.isYogaTimerRunning
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activePose.sanskritName,
                            style = MaterialTheme.typography.titleLarge,
                            color = TirangaSaffron
                        )
                        Text(
                            text = activePose.englishName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }

                    // Countdown Timer Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(AshokaNavyDeep)
                            .border(
                                1.5.dp,
                                if (state.isYogaTimerRunning) TirangaGreenBright else AshokaChakraBlue,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = String.format(
                                Locale.US,
                                "%02d:%02d",
                                state.poseSecondsRemaining / 60,
                                state.poseSecondsRemaining % 60
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (state.isYogaTimerRunning) TirangaGreenBright else TextPrimary,
                            modifier = Modifier.testTag("yoga_timer_text")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = activePose.instructions,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary.copy(alpha = 0.92f)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Breathing Cue Strip
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AshokaChakraSoft,
                    border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Air,
                            contentDescription = null,
                            tint = AshokaChakraBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = activePose.breathingCue,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Start/Pause + Next Pose Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleTimer,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp)
                            .testTag("yoga_play_pause_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (state.isYogaTimerRunning) TirangaSaffron else TirangaGreenBright,
                            contentColor = AshokaNavyDeep
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isYogaTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isYogaTimerRunning) copy.pauseBtn else copy.startBtn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    OutlinedButton(
                        onClick = onNextPose,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("yoga_next_pose_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AshokaChakraBlue)
                    ) {
                        Text(
                            text = copy.nextPoseBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = null,
                            tint = AshokaChakraBlue
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Watch YouTube Guide button for active pose
                OutlinedButton(
                    onClick = {
                        onWatchYoutubeGuide(
                            activePose.sanskritName,
                            activePose.youtubeId,
                            activePose.englishName
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("yoga_active_youtube_guide_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, TirangaSaffron.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircle,
                        contentDescription = null,
                        tint = TirangaSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.watchGuideBtn,
                        style = MaterialTheme.typography.labelLarge,
                        color = TirangaSaffron
                    )
                }
            }
        }

        // Interactive Pose Playlist Header
        item {
            Text(
                text = copy.posePlaylistTitle,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        }

        // Pose Playlist Items (each with dedicated Watch YouTube Guide button)
        itemsIndexed(poses, key = { _, p -> p.id }) { index, pose ->
            val isSelected = index == state.currentPoseIndex
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("yoga_playlist_item_${pose.id}")
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectPose(index) },
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) GlassCardElevated else GlassCardBg,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) TirangaGreenBright else GlassBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) TirangaGreenBright else AshokaNavyDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isSelected) AshokaNavyDeep else AshokaChakraBlue
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pose.sanskritName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "${pose.englishName} • ${pose.durationSec}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = pose.benefits,
                            style = MaterialTheme.typography.labelSmall,
                            color = AshokaChakraBlue,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            onWatchYoutubeGuide(pose.sanskritName, pose.youtubeId, pose.englishName)
                        },
                        modifier = Modifier.testTag("pose_youtube_btn_${pose.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = "${copy.watchGuideBtn} ${pose.englishName}",
                            tint = TirangaSaffron,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        // Affordable Indian Nutrition Tips for Selected Track
        item {
            TirangaGlassCard(accentBorderColor = TirangaGreenBright.copy(alpha = 0.4f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = TirangaGreenBright
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.dietTipsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                nutritionTips.forEach { tip ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "• ",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TirangaSaffron
                        )
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TrackSelectorPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) TirangaSaffronSoft else GlassCardBg,
        border = BorderStroke(1.dp, if (selected) TirangaSaffron else GlassBorder)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) TirangaSaffron else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
