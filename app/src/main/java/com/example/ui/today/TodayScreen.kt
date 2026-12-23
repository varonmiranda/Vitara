package com.example.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.util.ScheduleTimeUtils
import com.example.domain.model.ScheduleBlock
import com.example.domain.model.SettingsFocusField
import com.example.ui.components.ActionableErrorCard
import com.example.ui.components.CalmLoadingState
import com.example.ui.components.NoticeBanner
import com.example.ui.components.OfflineBanner
import com.example.ui.components.blockVisual

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    uiState: TodayUiState,
    onSelectDay: (Int) -> Unit,
    onRefresh: (Boolean) -> Unit,
    onBlockClick: (planId: String, blockId: String) -> Unit,
    onFixInSettings: (SettingsFocusField) -> Unit,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = { onRefresh(true) },
        modifier = modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.timezoneLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (uiState.selectedDayOffset == 0) stringResource(R.string.today_title) else "Tomorrow",
                            style = MaterialTheme.typography.displaySmall,
                        )
                        if (uiState.planDate.isNotBlank()) {
                            Text(
                                text = ScheduleTimeUtils.formatFriendlyDate(uiState.planDate),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(
                        onClick = { onRefresh(false) },
                        modifier = Modifier.testTag("today_refresh_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.today_refresh),
                        )
                    }
                }
            }

            item(key = "day_toggle") {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = uiState.selectedDayOffset == 0,
                        onClick = { onSelectDay(0) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("day_toggle_today"),
                    ) {
                        Text("Today")
                    }
                    SegmentedButton(
                        selected = uiState.selectedDayOffset == 1,
                        onClick = { onSelectDay(1) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("day_toggle_tomorrow"),
                    ) {
                        Text("Tomorrow")
                    }
                }
            }

            if (uiState.isShowingOfflineCache) {
                item(key = "offline_banner") {
                    OfflineBanner(message = stringResource(R.string.today_offline_banner))
                }
            }

            val plan = uiState.plan
            if (plan != null && plan.isIndoorOverride) {
                item(key = "indoor_override") {
                    NoticeBanner(
                        icon = Icons.Rounded.Cloud,
                        message = plan.weatherSummary.indoorOverrideReason
                            ?: stringResource(R.string.today_indoor_override_banner),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            when (val err = uiState.errorState) {
                is TodayErrorState.Validation -> {
                    item(key = "validation_error") {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            shape = MaterialTheme.shapes.large,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Needs updating (${err.code})",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(text = err.message, style = MaterialTheme.typography.bodyMedium)
                                Button(
                                    onClick = { onFixInSettings(err.focusField) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("fix_in_settings_button"),
                                ) {
                                    Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("${stringResource(R.string.today_fix_in_settings)}: ${err.focusField.label}")
                                }
                            }
                        }
                    }
                }
                is TodayErrorState.Server -> {
                    item(key = "server_error") {
                        ActionableErrorCard(
                            title = "Could not refresh plan",
                            message = err.message,
                            actionLabel = stringResource(R.string.today_retry),
                            onAction = { onRefresh(false) },
                        )
                    }
                }
                null -> Unit
            }

            when {
                uiState.isLoading && plan == null -> {
                    item(key = "loading") {
                        CalmLoadingState(message = "Building your daily rhythm…")
                    }
                }
                plan == null -> {
                    item(key = "empty") {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.extraLarge,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.today_empty_title),
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                                Text(
                                    text = stringResource(R.string.today_empty_body),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { onRefresh(false) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("today_generate_button"),
                                ) {
                                    Text(
                                        if (uiState.selectedDayOffset == 0) stringResource(R.string.today_generate_cta)
                                        else "Generate tomorrow’s plan"
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    items(plan.blocks, key = { it.id }) { block ->
                        TimelineBlockCard(
                            block = block,
                            onClick = { onBlockClick(plan.id, block.id) },
                        )
                    }

                    item(key = "attribution") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val wx = plan.weatherSummary
                            val wxLine = buildString {
                                append(wx.attribution)
                                if (wx.temperatureC != null) {
                                    append(" · ${wx.temperatureC.toInt()}°C")
                                }
                                if (wx.condition != null) {
                                    append(" · ${wx.condition}")
                                }
                            }
                            Text(
                                text = wxLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Meal portions are suggestions, not a calorie prescription.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineBlockCard(
    block: ScheduleBlock,
    onClick: () -> Unit,
) {
    val (icon, kindLabel) = blockVisual(block.kind)
    val timeRange = ScheduleTimeUtils.formatBlockTimeRange(block.localStart, block.localEnd)
    val talkBackDesc = ScheduleTimeUtils.formatBlockAccessibilityLabel(
        title = block.title,
        localStart = block.localStart,
        localEnd = block.localEnd,
    )

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .semantics { contentDescription = talkBackDesc }
            .testTag("block_card_${block.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = kindLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = timeRange,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = block.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!block.foodSlot.isNullOrBlank()) {
                    BlockMetaChip(text = block.foodSlot.replace('_', ' '))
                }
                if (block.workout != null) {
                    val isIndoor = block.workout.environment.equals("indoor", ignoreCase = true)
                    BlockMetaChip(
                        text = if (isIndoor) "Indoor" else "Outdoor",
                        icon = if (isIndoor) Icons.Rounded.Home else Icons.Rounded.Park,
                    )
                    if (block.workout.durationMins != null) {
                        BlockMetaChip(text = "${block.workout.durationMins} min")
                    }
                }
                if (block.alarmSuggested) {
                    BlockMetaChip(
                        text = "Alarm suggested",
                        icon = Icons.Rounded.Alarm,
                        isHighlight = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun BlockMetaChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    isHighlight: Boolean = false,
) {
    Surface(
        color = if (isHighlight) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
        contentColor = if (isHighlight) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(13.dp))
            }
            Text(text = text, style = MaterialTheme.typography.labelSmall)
        }
    }
}
