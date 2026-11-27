package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AwarenessVideo
import com.example.data.IndianWellnessData
import com.example.data.KitchenAdulterationTest
import com.example.data.LabSafetyReport
import com.example.data.LocalizedCopy
import com.example.data.VerdictLevel
import com.example.ui.components.TirangaGlassCard
import com.example.ui.components.VerdictBadge
import com.example.ui.theme.AshokaChakraBlue
import com.example.ui.theme.AshokaNavyDeep
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TirangaGreenBright
import com.example.ui.theme.TirangaSaffron
import com.example.ui.theme.TirangaSaffronSoft
import com.example.ui.theme.VerdictGreen
import com.example.ui.theme.VerdictGreenSoft
import com.example.ui.theme.VerdictRed
import com.example.ui.theme.VerdictRedSoft
import com.example.ui.theme.VerdictYellow
import com.example.viewmodel.SatyadharUiState

@Composable
fun ReportsScreen(
    state: SatyadharUiState,
    copy: LocalizedCopy,
    onSearchChange: (String) -> Unit,
    onSelectSubTab: (Int) -> Unit,
    onSelectVerdictFilter: (VerdictLevel?) -> Unit,
    onOpenVideo: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    val query = state.reportsSearchQuery.trim().lowercase()

    val filteredVideos = remember(state.videos, query) {
        if (query.isBlank()) state.videos
        else state.videos.filter {
            it.title.lowercase().contains(query) ||
                it.creator.lowercase().contains(query) ||
                it.category.lowercase().contains(query) ||
                it.summary.lowercase().contains(query)
        }
    }

    val filteredReports = remember(state.labReports, query, state.labVerdictFilter) {
        state.labReports.filter { report ->
            val matchesVerdict = state.labVerdictFilter == null || report.verdict == state.labVerdictFilter
            val matchesQuery = query.isBlank() ||
                report.productName.lowercase().contains(query) ||
                report.brand.lowercase().contains(query) ||
                report.category.lowercase().contains(query) ||
                report.summary.lowercase().contains(query)
            matchesVerdict && matchesQuery
        }
    }

    val filteredKitchenTests = remember(query) {
        if (query.isBlank()) IndianWellnessData.kitchenTests
        else IndianWellnessData.kitchenTests.filter { test ->
            test.itemName.lowercase().contains(query) ||
                test.commonAdulterant.lowercase().contains(query) ||
                test.toolsNeeded.lowercase().contains(query)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search Bar + 3-Tab Segmented Switcher (Videos | Lab Reports | Kitchen Tests)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = copy.reportsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )

                OutlinedTextField(
                    value = state.reportsSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = copy.searchPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = AshokaChakraBlue
                        )
                    },
                    trailingIcon = {
                        if (state.reportsSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = TextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reports_search_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AshokaChakraBlue,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = GlassCardBg,
                        unfocusedContainerColor = GlassCardBg
                    )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassCardBg)
                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SubTabPill(
                        label = copy.tabVideos,
                        icon = Icons.Rounded.PlayCircle,
                        selected = state.reportsSubTab == 0,
                        onClick = { onSelectSubTab(0) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reports_subtab_videos")
                    )
                    SubTabPill(
                        label = copy.tabLabReports,
                        icon = Icons.Rounded.Biotech,
                        selected = state.reportsSubTab == 1,
                        onClick = { onSelectSubTab(1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reports_subtab_labs")
                    )
                    SubTabPill(
                        label = copy.tabKitchenTests,
                        icon = Icons.Rounded.Science,
                        selected = state.reportsSubTab == 2,
                        onClick = { onSelectSubTab(2) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reports_subtab_kitchen")
                    )
                }
            }
        }

        when (state.reportsSubTab) {
            0 -> {
                if (filteredVideos.isEmpty()) {
                    item { EmptyFilterCard("No awareness videos matched your search.") }
                } else {
                    items(filteredVideos, key = { it.id }) { video ->
                        AwarenessVideoCard(
                            video = video,
                            onClick = {
                                onOpenVideo(video.title, video.youtubeId, "${video.creator} • ${video.category}")
                            }
                        )
                    }
                }
            }
            1 -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VerdictFilterChip(
                            label = copy.allFilter,
                            selected = state.labVerdictFilter == null,
                            accent = AshokaChakraBlue,
                            onClick = { onSelectVerdictFilter(null) },
                            modifier = Modifier.weight(1f)
                        )
                        VerdictFilterChip(
                            label = "RED",
                            selected = state.labVerdictFilter == VerdictLevel.RED,
                            accent = VerdictRed,
                            onClick = { onSelectVerdictFilter(VerdictLevel.RED) },
                            modifier = Modifier.weight(1f)
                        )
                        VerdictFilterChip(
                            label = "YELLOW",
                            selected = state.labVerdictFilter == VerdictLevel.YELLOW,
                            accent = VerdictYellow,
                            onClick = { onSelectVerdictFilter(VerdictLevel.YELLOW) },
                            modifier = Modifier.weight(1f)
                        )
                        VerdictFilterChip(
                            label = "GREEN",
                            selected = state.labVerdictFilter == VerdictLevel.GREEN,
                            accent = VerdictGreen,
                            onClick = { onSelectVerdictFilter(VerdictLevel.GREEN) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (filteredReports.isEmpty()) {
                    item { EmptyFilterCard("No lab safety reports matched this filter.") }
                } else {
                    items(filteredReports, key = { it.id }) { report ->
                        LabReportCard(
                            report = report,
                            copy = copy,
                            onOpenSource = { url ->
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            }
                        )
                    }
                }
            }
            else -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TirangaSaffronSoft,
                        border = BorderStroke(1.dp, TirangaSaffron.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "FSSAI DART Home-Test Lab: Verify Milk, Paneer, Honey, Turmeric, Red Chili, Ghee, Tea Leaves & Sugar in 2 minutes using simple kitchen items.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                if (filteredKitchenTests.isEmpty()) {
                    item { EmptyFilterCard("No FSSAI DART kitchen tests matched your search.") }
                } else {
                    items(filteredKitchenTests, key = { it.id }) { test ->
                        KitchenAdulterationCard(test = test)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun KitchenAdulterationCard(test: KitchenAdulterationTest) {
    TirangaGlassCard(accentBorderColor = AshokaChakraBlue.copy(alpha = 0.45f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = test.itemName,
                style = MaterialTheme.typography.titleMedium,
                color = TirangaSaffron,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = AshokaNavyDeep,
                border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.5f))
            ) {
                Text(
                    text = test.sourceRef,
                    style = MaterialTheme.typography.labelSmall,
                    color = AshokaChakraBlue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Detects: ${test.commonAdulterant}",
            style = MaterialTheme.typography.labelMedium,
            color = VerdictYellow
        )
        Text(
            text = "Tools Needed: ${test.toolsNeeded}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        test.steps.forEachIndexed { idx, step ->
            Row(
                modifier = Modifier.padding(vertical = 3.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(AshokaNavyDeep)
                        .border(1.dp, AshokaChakraBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AshokaChakraBlue
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = step,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Pure Outcome
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = VerdictGreenSoft,
            border = BorderStroke(1.dp, VerdictGreen.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerdictGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PURE: ${test.pureOutcome}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Adulterated Outcome
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = VerdictRedSoft,
            border = BorderStroke(1.dp, VerdictRed.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.Dangerous, contentDescription = null, tint = VerdictRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ADULTERATED: ${test.adulteratedOutcome}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun SubTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) TirangaSaffronSoft else AshokaNavyDeep.copy(alpha = 0f),
        border = if (selected) BorderStroke(1.dp, TirangaSaffron.copy(alpha = 0.7f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) TirangaSaffron else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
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

@Composable
private fun AwarenessVideoCard(
    video: AwarenessVideo,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_card_${video.id}")
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = GlassCardBg,
        border = BorderStroke(1.dp, GlassBorder)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(AshokaNavyDeep)
            ) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    AshokaNavyDeep.copy(alpha = 0.1f),
                                    AshokaNavyDeep.copy(alpha = 0.7f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(TirangaSaffron.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play awareness video",
                        tint = AshokaNavyDeep,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AshokaNavyDeep.copy(alpha = 0.85f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = video.duration,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(AshokaNavyDeep.copy(alpha = 0.85f))
                        .border(1.dp, AshokaChakraBlue.copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = video.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = AshokaChakraBlue
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = video.creator,
                    style = MaterialTheme.typography.labelMedium,
                    color = TirangaGreenBright
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = video.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun VerdictFilterChip(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) accent.copy(alpha = 0.22f) else GlassCardBg,
        border = BorderStroke(1.dp, if (selected) accent else GlassBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) accent else TextSecondary
            )
        }
    }
}

@Composable
private fun LabReportCard(
    report: LabSafetyReport,
    copy: LocalizedCopy,
    onOpenSource: (String) -> Unit
) {
    val accent = when (report.verdict) {
        VerdictLevel.RED -> VerdictRed
        VerdictLevel.YELLOW -> VerdictYellow
        VerdictLevel.GREEN -> VerdictGreen
    }
    TirangaGlassCard(accentBorderColor = accent.copy(alpha = 0.45f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            VerdictBadge(verdict = report.verdict, copy = copy)
            Text(
                text = "${report.category} • ${report.testedDate}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = report.productName,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = report.brand,
            style = MaterialTheme.typography.labelMedium,
            color = AshokaChakraBlue
        )

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = report.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary.copy(alpha = 0.9f)
        )

        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = AshokaNavyDeep,
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = report.keyFinding,
                style = MaterialTheme.typography.labelMedium,
                color = TirangaSaffron,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = { onOpenSource(report.sourceUrl) },
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, AshokaChakraBlue.copy(alpha = 0.5f))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                tint = AshokaChakraBlue,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${copy.viewSource}: ${report.sourceName}",
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyFilterCard(message: String) {
    TirangaGlassCard {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}
