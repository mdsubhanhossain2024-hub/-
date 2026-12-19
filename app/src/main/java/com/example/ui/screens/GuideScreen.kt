package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChannelFilter
import com.example.data.ProgramItem
import com.example.ui.TvUiState
import com.example.ui.TvViewModel
import com.example.ui.components.BroadcastTagPill
import com.example.ui.components.EmptyBroadcastState
import com.example.ui.components.LiveSignalBadge

@Composable
fun GuideScreen(
    uiState: TvUiState,
    onGuideFilterChange: (ChannelFilter) -> Unit,
    onWatchChannelById: (String) -> Unit,
    onToggleReminder: (ProgramItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val programs = uiState.filteredSchedule
    val nowMinutes = uiState.currentBstMinutesOfDay

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.nav_guide).uppercase(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.guide_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (uiState.bstClockLabel.isNotBlank()) {
                BroadcastTagPill(
                    text = uiState.bstClockLabel,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ChannelFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    selected = uiState.guideFilter == filter,
                    onClick = { onGuideFilterChange(filter) },
                    label = { Text(filter.label) },
                    modifier = Modifier.testTag("guide_filter_${filter.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (programs.isEmpty()) {
            EmptyBroadcastState(
                icon = Icons.Filled.Schedule,
                title = stringResource(R.string.empty_guide_title),
                body = stringResource(R.string.empty_guide_body),
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(programs, key = { it.id }) { program ->
                    val startMin = program.startHourBst * 60 + program.startMinuteBst
                    val endMin = startMin + program.durationMinutes
                    val isOnAir = nowMinutes in startMin until endMin
                    val progress = if (isOnAir && program.durationMinutes > 0) {
                        ((nowMinutes - startMin).toFloat() / program.durationMinutes.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    val isReminded = program.id in uiState.preferences.reminderIds

                    ProgramScheduleCard(
                        program = program,
                        isOnAir = isOnAir,
                        progress = progress,
                        isReminded = isReminded,
                        onWatch = { onWatchChannelById(program.channelId) },
                        onToggleReminder = { onToggleReminder(program) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProgramScheduleCard(
    program: ProgramItem,
    isOnAir: Boolean,
    progress: Float,
    isReminded: Boolean,
    onWatch: () -> Unit,
    onToggleReminder: () -> Unit
) {
    val startLabel = TvViewModel.formatBstTime(program.startHourBst, program.startMinuteBst)
    val endHour = ((program.startHourBst * 60 + program.startMinuteBst + program.durationMinutes) / 60) % 24
    val endMinute = (program.startHourBst * 60 + program.startMinuteBst + program.durationMinutes) % 60
    val endLabel = TvViewModel.formatBstTime(endHour, endMinute)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isOnAir) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = androidx.compose.foundation.BorderStroke(
            width = if (isOnAir) 1.5.dp else 1.dp,
            color = if (isOnAir) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "$startLabel – $endLabel",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isOnAir) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isOnAir) {
                        LiveSignalBadge(label = stringResource(R.string.badge_on_air), isPulsing = true)
                    }
                }
                BroadcastTagPill(text = program.category.label)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = program.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${program.channelName} • ${program.language}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = program.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (isOnAir) {
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isOnAir) {
                    Button(
                        onClick = onWatch,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("guide_watch_${program.id}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_watch_live))
                    }
                } else {
                    OutlinedButton(
                        onClick = onWatch,
                        modifier = Modifier.testTag("guide_watch_${program.id}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_tune_in))
                    }
                }

                OutlinedButton(
                    onClick = onToggleReminder,
                    modifier = Modifier.testTag("guide_remind_${program.id}")
                ) {
                    Icon(
                        imageVector = if (isReminded) {
                            Icons.Filled.NotificationsActive
                        } else {
                            Icons.Outlined.NotificationsNone
                        },
                        contentDescription = null,
                        tint = if (isReminded) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(if (isReminded) R.string.action_reminded else R.string.action_remind),
                        color = if (isReminded) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
