package com.example.ui.settings

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.SettingsFocusField
import com.example.ui.components.ChronotypeEditorSection
import com.example.ui.components.DietaryPatternEditorSection
import com.example.ui.components.FoodTraditionsEditorSection
import com.example.ui.components.LocationEditorSection
import com.example.ui.components.MetabolicContextEditorSection
import com.example.ui.components.RamadanEditorSection
import com.example.ui.components.WakeSleepEditorSection

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    vm: SettingsViewModel,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) vm.onUseDeviceLocation()
    }

    LaunchedEffect(uiState.signedOut) {
        if (uiState.signedOut) onSignedOut()
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.onFeedbackDismissed()
        }
    }

    // Scroll straight to the field referenced by a 422 backend validation error.
    LaunchedEffect(uiState.focusField) {
        val targetIndex = when (uiState.focusField) {
            SettingsFocusField.FULL_NAME -> 1
            SettingsFocusField.LOCATION -> 2
            SettingsFocusField.FOOD_TRADITIONS -> 3
            SettingsFocusField.DIETARY_PATTERN -> 4
            SettingsFocusField.SLEEP_WAKE, SettingsFocusField.CHRONOTYPE -> 5
            SettingsFocusField.METABOLIC_CONTEXT -> 6
            SettingsFocusField.RAMADAN -> 7
            SettingsFocusField.GENERAL -> null
        }
        if (targetIndex != null) {
            listState.scrollToItem(targetIndex)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.displaySmall,
                )
            }

            item(key = "name") {
                SettingsCard(title = "Name", isFocused = uiState.focusField == SettingsFocusField.FULL_NAME) {
                    OutlinedTextField(
                        value = uiState.draft.fullName,
                        onValueChange = vm::onNameChange,
                        label = { Text("Full name") },
                        isError = uiState.errors.fullName != null,
                        supportingText = uiState.errors.fullName?.let { msg -> { Text(msg) } },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item(key = "location") {
                SettingsCard(title = "Location & timezone", isFocused = uiState.focusField == SettingsFocusField.LOCATION) {
                    LocationEditorSection(
                        city = uiState.draft.city,
                        latitude = uiState.draft.latitude,
                        longitude = uiState.draft.longitude,
                        timezone = uiState.draft.timezone,
                        cityQuery = uiState.cityQuery,
                        cityResults = uiState.cityResults,
                        isSearchingCities = uiState.isSearchingCities,
                        isLocating = uiState.isLocating,
                        errorText = uiState.errors.location,
                        onCityQueryChange = vm::onCityQueryChange,
                        onSearchCities = vm::onSearchCities,
                        onSelectCity = vm::onSelectCity,
                        onUseDeviceLocation = {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                )
                            )
                        },
                        onManualTimezoneChange = vm::onTimezoneChange,
                    )
                }
            }

            item(key = "heritages") {
                SettingsCard(
                    title = "Food traditions",
                    isFocused = uiState.focusField == SettingsFocusField.FOOD_TRADITIONS,
                ) {
                    FoodTraditionsEditorSection(
                        selected = uiState.draft.culturalHeritages,
                        errorText = uiState.errors.culturalHeritages,
                        onToggle = vm::onToggleHeritage,
                    )
                }
            }

            item(key = "diet") {
                SettingsCard(
                    title = "Dietary pattern",
                    isFocused = uiState.focusField == SettingsFocusField.DIETARY_PATTERN,
                ) {
                    DietaryPatternEditorSection(
                        selected = uiState.draft.dietaryPattern,
                        errorText = uiState.errors.dietaryPattern,
                        onSelect = vm::onSelectDiet,
                    )
                }
            }

            item(key = "sleep_chronotype") {
                SettingsCard(
                    title = "Wake, sleep & chronotype",
                    isFocused = uiState.focusField == SettingsFocusField.SLEEP_WAKE ||
                        uiState.focusField == SettingsFocusField.CHRONOTYPE,
                ) {
                    WakeSleepEditorSection(
                        wakeTime = uiState.draft.wakeTime,
                        sleepTime = uiState.draft.sleepTime,
                        errorText = uiState.errors.sleepWake,
                        onWakeTimeChange = vm::onWakeTimeChange,
                        onSleepTimeChange = vm::onSleepTimeChange,
                    )
                    Text("Chronotype", style = MaterialTheme.typography.titleSmall)
                    ChronotypeEditorSection(
                        selected = uiState.draft.chronotype,
                        errorText = uiState.errors.chronotype,
                        onSelect = vm::onSelectChronotype,
                    )
                }
            }

            item(key = "metabolic") {
                SettingsCard(
                    title = "Metabolic context",
                    isFocused = uiState.focusField == SettingsFocusField.METABOLIC_CONTEXT,
                ) {
                    MetabolicContextEditorSection(
                        selected = uiState.draft.metabolicFlags,
                        onToggle = vm::onToggleMetabolicFlag,
                    )
                }
            }

            item(key = "ramadan") {
                SettingsCard(
                    title = "Ramadan fasting",
                    isFocused = uiState.focusField == SettingsFocusField.RAMADAN,
                ) {
                    RamadanEditorSection(
                        ramadanMode = uiState.draft.ramadanMode,
                        settings = uiState.draft.ramadanSettings,
                        errorText = uiState.errors.ramadan,
                        onToggleMode = vm::onToggleRamadanMode,
                        onModeChange = vm::onRamadanInputModeChange,
                        onSelectMethod = vm::onSelectRamadanMethod,
                        onFajrChange = vm::onFajrChange,
                        onIftarChange = vm::onIftarChange,
                        onNextFajrChange = vm::onNextFajrChange,
                    )
                }
            }

            item(key = "save") {
                Button(
                    onClick = vm::onSaveProfile,
                    enabled = !uiState.isSavingProfile,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("settings_save_profile_button"),
                ) {
                    if (uiState.isSavingProfile) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_save_profile))
                }
            }

            item(key = "backend") {
                SettingsCard(title = "Backend status") {
                    Text(
                        text = "SUPABASE_URL: ${if (uiState.hasSupabaseUrl) "Set" else "Missing"}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "SUPABASE_ANON_KEY: ${if (uiState.hasSupabaseAnonKey) "Set" else "Missing"}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(
                        onClick = vm::onProbeBackend,
                        enabled = uiState.probeStatus !is ProbeStatus.Checking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_probe_button"),
                    ) {
                        Icon(Icons.Rounded.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (uiState.probeStatus is ProbeStatus.Checking) "Checking…" else "Check Supabase reachability")
                    }
                    when (val status = uiState.probeStatus) {
                        is ProbeStatus.Ok -> Text(
                            text = status.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        is ProbeStatus.Error -> Text(
                            text = status.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        else -> Unit
                    }
                }
            }

            item(key = "app_prefs") {
                SettingsCard(title = "App preferences") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null)
                        Text(
                            text = stringResource(R.string.settings_dark_mode),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = uiState.darkMode,
                            onCheckedChange = vm::onToggleDarkMode,
                            modifier = Modifier.testTag("settings_dark_mode_switch"),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    OutlinedButton(
                        onClick = vm::onClearCache,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_clear_cache_button"),
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${stringResource(R.string.settings_clear_cache)} (${uiState.cachedPlansCount})")
                    }
                    OutlinedButton(
                        onClick = vm::onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_sign_out_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_sign_out))
                    }
                }
            }

            item(key = "disclaimer") {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(
                                text = stringResource(R.string.settings_disclaimer_title),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Text(
                            text = stringResource(R.string.settings_disclaimer_body),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    isFocused: Boolean = false,
    content: @Composable () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}
