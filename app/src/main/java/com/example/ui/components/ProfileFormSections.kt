package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.util.ScheduleTimeUtils
import com.example.domain.model.Chronotype
import com.example.domain.model.CitySearchResult
import com.example.domain.model.CulturalHeritage
import com.example.domain.model.DietaryPattern
import com.example.domain.model.MetabolicFlag
import com.example.domain.model.RamadanCalculationMethod
import com.example.domain.model.RamadanInputMode
import com.example.domain.model.RamadanSettings

@Composable
fun LocationEditorSection(
    city: String,
    latitude: Double?,
    longitude: Double?,
    timezone: String,
    cityQuery: String,
    cityResults: List<CitySearchResult>,
    isSearchingCities: Boolean,
    isLocating: Boolean,
    errorText: String?,
    onCityQueryChange: (String) -> Unit,
    onSearchCities: () -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onManualTimezoneChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(
            onClick = onUseDeviceLocation,
            enabled = !isLocating,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("use_device_location_button"),
        ) {
            if (isLocating) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
            } else {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text("Use device location")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = cityQuery,
                onValueChange = onCityQueryChange,
                label = { Text("Search city") },
                placeholder = { Text("e.g. Toronto, Lagos, Dubai") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
                    .testTag("city_search_input"),
            )
            OutlinedButton(
                onClick = onSearchCities,
                enabled = !isSearchingCities && cityQuery.trim().length >= 2,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.outlinedButtonColors(),
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("city_search_button"),
            ) {
                if (isSearchingCities) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(Icons.Rounded.Search, contentDescription = "Search cities", modifier = Modifier.size(18.dp))
                }
            }
        }

        if (cityResults.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    cityResults.forEach { result ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { onSelectCity(result) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(result.displayLabel, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "${String.format(java.util.Locale.US, "%.2f", result.latitude)}, ${String.format(java.util.Locale.US, "%.2f", result.longitude)} · ${result.timezone}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "Select",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        if (city.isNotBlank() && latitude != null && longitude != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(city, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${String.format(java.util.Locale.US, "%.4f", latitude)}, ${String.format(java.util.Locale.US, "%.4f", longitude)} · $timezone",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        OutlinedTextField(
            value = timezone,
            onValueChange = onManualTimezoneChange,
            label = { Text("IANA timezone") },
            placeholder = { Text("e.g. America/New_York") },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("timezone_input"),
        )

        if (errorText != null) {
            Text(errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodTraditionsEditorSection(
    selected: List<CulturalHeritage>,
    errorText: String?,
    onToggle: (CulturalHeritage) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Food traditions you cook / eat",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "Select 1 to 4 traditions to tailor meal suggestions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CulturalHeritage.entries.forEach { heritage ->
                val isSelected = selected.contains(heritage)
                FilterChip(
                    selected = isSelected,
                    onClick = { onToggle(heritage) },
                    label = { Text(heritage.displayLabel) },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("heritage_${heritage.apiValue}"),
                )
            }
        }
        if (errorText != null) {
            Text(errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun DietaryPatternEditorSection(
    selected: DietaryPattern?,
    errorText: String?,
    onSelect: (DietaryPattern) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DietaryPattern.entries.forEach { pattern ->
            val isSelected = selected == pattern
            Surface(
                onClick = { onSelect(pattern) },
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("diet_${pattern.apiValue}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RadioButton(selected = isSelected, onClick = null)
                    Column {
                        Text(pattern.displayLabel, style = MaterialTheme.typography.titleSmall)
                        Text(
                            pattern.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        if (errorText != null) {
            Text(errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun WakeSleepEditorSection(
    wakeTime: String,
    sleepTime: String,
    errorText: String?,
    onWakeTimeChange: (String) -> Unit,
    onSleepTimeChange: (String) -> Unit,
) {
    val awakeMins = ScheduleTimeUtils.computeAwakeMinutes(wakeTime, sleepTime)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = wakeTime,
                onValueChange = onWakeTimeChange,
                label = { Text("Wake time (HH:mm)") },
                placeholder = { Text("07:00") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
                    .testTag("wake_time_input"),
            )
            OutlinedTextField(
                value = sleepTime,
                onValueChange = onSleepTimeChange,
                label = { Text("Sleep time (HH:mm)") },
                placeholder = { Text("23:00") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sleep_time_input"),
            )
        }
        if (awakeMins != null && awakeMins > 0) {
            val valid = awakeMins in (10 * 60)..(20 * 60)
            Text(
                text = "Awake window: ${ScheduleTimeUtils.formatDurationHoursMinutes(awakeMins)} (must be 10h–20h; sleep earlier than wake counts as next day).",
                style = MaterialTheme.typography.bodySmall,
                color = if (valid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
        } else {
            Text(
                text = "Use 24-hour local clock HH:mm. Awake window must be 10 to 20 hours.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (errorText != null) {
            Text(errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun ChronotypeEditorSection(
    selected: Chronotype?,
    errorText: String?,
    onSelect: (Chronotype) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Chronotype.entries.forEach { item ->
            val isSelected = selected == item
            Surface(
                onClick = { onSelect(item) },
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("chronotype_${item.apiValue}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RadioButton(selected = isSelected, onClick = null)
                    Column {
                        Text(item.displayLabel, style = MaterialTheme.typography.titleSmall)
                        Text(
                            item.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        if (errorText != null) {
            Text(errorText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun MetabolicContextEditorSection(
    selected: List<MetabolicFlag>,
    onToggle: (MetabolicFlag) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Optional context, not a diagnosis",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        MetabolicFlag.entries.forEach { flag ->
            val isSelected = selected.contains(flag)
            Surface(
                onClick = { onToggle(flag) },
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("metabolic_${flag.apiValue}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(flag.displayLabel, style = MaterialTheme.typography.titleSmall)
                        Text(
                            flag.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = isSelected, onCheckedChange = null)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadanEditorSection(
    ramadanMode: Boolean,
    settings: RamadanSettings,
    errorText: String?,
    onToggleMode: (Boolean) -> Unit,
    onModeChange: (RamadanInputMode) -> Unit,
    onSelectMethod: (RamadanCalculationMethod) -> Unit,
    onFajrChange: (String) -> Unit,
    onIftarChange: (String) -> Unit,
    onNextFajrChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ramadan fasting mode", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Schedules Suhoor, fasting hydration window, and Iftar around your choice.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = ramadanMode,
                    onCheckedChange = onToggleMode,
                    modifier = Modifier.testTag("ramadan_mode_switch"),
                )
            }
        }

        if (ramadanMode) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = settings.inputMode == RamadanInputMode.METHOD,
                    onClick = { onModeChange(RamadanInputMode.METHOD) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Calculation method")
                }
                SegmentedButton(
                    selected = settings.inputMode == RamadanInputMode.TIMETABLE,
                    onClick = { onModeChange(RamadanInputMode.TIMETABLE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("My local timetable")
                }
            }

            if (settings.inputMode == RamadanInputMode.METHOD) {
                Text(
                    text = "Select the method explicitly — VITARA never picks one silently.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RamadanCalculationMethod.entries.forEach { method ->
                        FilterChip(
                            selected = settings.calculationMethod == method,
                            onClick = { onSelectMethod(method) },
                            label = { Text(method.displayLabel) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            } else {
                Text(
                    text = "Enter ISO timestamps with timezone offset (e.g. 2026-03-01T05:12:00-05:00).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = settings.fajrAtIso,
                    onValueChange = onFajrChange,
                    label = { Text("fajr_at (ISO)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = settings.iftarAtIso,
                    onValueChange = onIftarChange,
                    label = { Text("iftar_at (ISO)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = settings.nextFajrAtIso,
                    onValueChange = onNextFajrChange,
                    label = { Text("next_fajr_at (ISO)") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (errorText != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }
}
