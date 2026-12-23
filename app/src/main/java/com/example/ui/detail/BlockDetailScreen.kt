package com.example.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.util.ScheduleTimeUtils
import com.example.ui.components.CalmLoadingState
import com.example.ui.components.NoticeBanner
import com.example.ui.components.blockVisual

@Composable
fun BlockDetailScreen(
    uiState: BlockDetailUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("block_detail_back"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                )
            }
            Text(
                text = stringResource(R.string.detail_title),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        when {
            uiState.isLoading -> CalmLoadingState(message = "Loading block details…")
            uiState.block == null -> {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Block not found", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "It may have been replaced when the plan refreshed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            else -> {
                val block = uiState.block
                val (icon, kindLabel) = blockVisual(block.kind)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = kindLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Text(
                        text = block.title,
                        style = MaterialTheme.typography.displaySmall,
                    )

                    Text(
                        text = "${ScheduleTimeUtils.formatBlockTimeRange(block.localStart, block.localEnd)} · ${block.timezone.ifBlank { "Local time" }}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (block.alarmSuggested) {
                        NoticeBanner(
                            icon = Icons.Rounded.Alarm,
                            message = "Alarm recommended before Suhoor so you have calm time to hydrate and eat.",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }

                    if (!block.weatherReason.isNullOrBlank()) {
                        NoticeBanner(
                            icon = Icons.Rounded.Cloud,
                            message = block.weatherReason,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    } else if (uiState.isIndoorOverride && block.workout != null) {
                        NoticeBanner(
                            icon = Icons.Rounded.Cloud,
                            message = stringResource(R.string.today_indoor_override_banner),
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }

                    if (block.workout != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Workout details", style = MaterialTheme.typography.titleMedium)
                                Text("Environment: ${block.workout.environment.replaceFirstChar { it.uppercase() }}", style = MaterialTheme.typography.bodyMedium)
                                if (!block.workout.intensity.isNullOrBlank()) {
                                    Text("Intensity: ${block.workout.intensity}", style = MaterialTheme.typography.bodyMedium)
                                }
                                if (block.workout.durationMins != null) {
                                    Text("Duration: ${block.workout.durationMins} minutes", style = MaterialTheme.typography.bodyMedium)
                                }
                                if (!uiState.workoutCatalog?.description.isNullOrBlank()) {
                                    Text(
                                        text = uiState.workoutCatalog!!.description!!,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    if (!block.foodSlot.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Meal details", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Slot: ${block.foodSlot.replace('_', ' ')}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                val food = uiState.foodCatalog
                                if (food != null) {
                                    if (!food.description.isNullOrBlank()) {
                                        Text(food.description, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    if (!food.portionSuggestion.isNullOrBlank()) {
                                        Text(
                                            text = "Suggested portion: ${food.portionSuggestion}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.detail_food_portion_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    if (!block.rationale.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(stringResource(R.string.detail_why_title), style = MaterialTheme.typography.titleSmall)
                                }
                                Text(block.rationale, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
