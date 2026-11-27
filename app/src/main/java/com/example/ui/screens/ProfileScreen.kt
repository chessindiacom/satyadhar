package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.FamilyRole
import com.example.data.LocalizedCopy
import com.example.data.SatyadharConfig
import com.example.data.SatyadharStrings
import com.example.ui.components.FamilyRoleSwitcherRow
import com.example.ui.components.TirangaGlassCard
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaChakraSoft
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.AshokaNavyMid
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaGreenSoft
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaSaffronSoft
import com.example.ui.theme.VerdictRed
import com.example.viewmodel.SatyadharUiState
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: SatyadharUiState,
    copy: LocalizedCopy,
    onSelectFamilyRole: (FamilyRole) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSyncCloud: () -> Unit,
    onResetProfile: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = AshokaNavyMid,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text(copy.resetProfileBtn) },
            text = { Text("Reset your local profile, metrics, and return to language onboarding?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProfile()
                    }
                ) {
                    Text("Reset", color = VerdictRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = AshokaChakraBlue)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Member Identity Header + 4 Impact Stats
        item {
            TirangaGlassCard(accentBorderColor = TirangaSaffron.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(TirangaSaffronSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = TirangaSaffron,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.profile.name.ifBlank { "Bharat Citizen" },
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = SatyadharStrings.goalLabel(state.profile.goal, copy),
                            style = MaterialTheme.typography.labelLarge,
                            color = AshokaChakraBlue
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = null,
                                tint = TirangaGreenBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${copy.memberIdLabel}: ${state.profile.memberId}",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileStatBox(
                        title = String.format(Locale.US, "%.1f", state.profile.bmi),
                        subtitle = "BMI",
                        accent = TirangaGreenBright,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatBox(
                        title = "${state.profile.streakDays}d",
                        subtitle = copy.streakLabel,
                        accent = TirangaSaffron,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatBox(
                        title = "${state.junkAvoidedCount}",
                        subtitle = copy.junkAvoidedStatLabel,
                        accent = AshokaChakraBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Multi-Member Family Profile Switcher
        item {
            FamilyRoleSwitcherRow(
                activeRole = state.profile.activeFamilyRole,
                copy = copy,
                onSelectRole = onSelectFamilyRole
            )
        }

        // Instant Language Switcher Card
        item {
            TirangaGlassCard(accentBorderColor = AshokaChakraBlue.copy(alpha = 0.4f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = AshokaChakraBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.languageSettingTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val active = lang == state.profile.language
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) TirangaSaffronSoft else AshokaNavyDeep,
                            border = BorderStroke(
                                1.dp,
                                if (active) TirangaSaffron else GlassBorder
                            ),
                            modifier = Modifier
                                .testTag("profile_lang_${lang.code}")
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectLanguage(lang) }
                        ) {
                            Text(
                                text = "${lang.nativeName} (${lang.englishName})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) TirangaSaffron else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Zero-Cost Multi-Account Backend Status & Sync
        item {
            TirangaGlassCard(accentBorderColor = TirangaGreenBright.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = TirangaGreenBright
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = copy.offlineFirstBadge,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = TirangaSaffron,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                BackendEndpointRow(
                    label = "Account 1 • USERS_API",
                    configured = SatyadharConfig.isUsersApiConfigured
                )
                BackendEndpointRow(
                    label = "Account 2 • CONTENT_API",
                    configured = SatyadharConfig.isContentApiConfigured
                )
                BackendEndpointRow(
                    label = "Account 3+ • SCANNER_APIS (${SatyadharConfig.activeScannerEndpoints.size} pool)",
                    configured = SatyadharConfig.activeScannerEndpoints.isNotEmpty()
                )

                if (state.profile.lastSyncedIso.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = TirangaGreenBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Last synced: ${state.profile.lastSyncedIso}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onSyncCloud,
                    enabled = !state.isSyncingCloud,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_sync_cloud_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AshokaChakraBlue,
                        contentColor = AshokaNavyDeep
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (state.isSyncingCloud) {
                        CircularProgressIndicator(
                            color = AshokaNavyDeep,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CloudSync,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = copy.cloudSyncBtn,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_reset_btn"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, VerdictRed.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        tint = VerdictRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = copy.resetProfileBtn,
                        style = MaterialTheme.typography.labelLarge,
                        color = VerdictRed
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ProfileStatBox(
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = AshokaNavyDeep,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun BackendEndpointRow(label: String, configured: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = if (configured) TirangaGreenSoft else AshokaChakraSoft
        ) {
            Text(
                text = if (configured) "LIVE SHEET" else "OFFLINE READY",
                style = MaterialTheme.typography.labelSmall,
                color = if (configured) TirangaGreenBright else AshokaChakraBlue,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
