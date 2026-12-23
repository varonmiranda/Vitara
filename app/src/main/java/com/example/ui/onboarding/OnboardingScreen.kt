package com.example.ui.onboarding

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ChronotypeEditorSection
import com.example.ui.components.DietaryPatternEditorSection
import com.example.ui.components.FoodTraditionsEditorSection
import com.example.ui.components.LocationEditorSection
import com.example.ui.components.MetabolicContextEditorSection
import com.example.ui.components.RamadanEditorSection
import com.example.ui.components.WakeSleepEditorSection

@Composable
fun OnboardingScreen(
    uiState: OnboardingUiState,
    reduceMotion: Boolean,
    vm: OnboardingViewModel,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (granted) vm.onUseDeviceLocation()
    }

    LaunchedEffect(uiState.completed) {
        if (uiState.completed) onCompleted()
    }

    BackHandler(enabled = !uiState.isFirstStep) {
        vm.onBack()
    }

    val stepCount = OnboardingStep.entries.size
    val progress = (uiState.stepIndex + 1).toFloat() / stepCount.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .weight(1f),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.onboarding_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Step ${uiState.stepIndex + 1} of $stepCount",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                AnimatedContent(
                    targetState = uiState.currentStep,
                    transitionSpec = {
                        val ms = if (reduceMotion) 0 else 180
                        fadeIn(tween(ms)) togetherWith fadeOut(tween(ms))
                    },
                    label = "onboarding_step",
                ) { step ->
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.headlineMedium,
                            )
                            Text(
                                text = step.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        when (step) {
                            OnboardingStep.NAME -> {
                                OutlinedTextField(
                                    value = uiState.draft.fullName,
                                    onValueChange = vm::onNameChange,
                                    label = { Text("Full name") },
                                    isError = uiState.errors.fullName != null,
                                    supportingText = uiState.errors.fullName?.let { msg -> { Text(msg) } },
                                    singleLine = true,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboarding_name_input"),
                                )
                            }
                            OnboardingStep.LOCATION -> {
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
                            OnboardingStep.FOOD_TRADITIONS -> {
                                FoodTraditionsEditorSection(
                                    selected = uiState.draft.culturalHeritages,
                                    errorText = uiState.errors.culturalHeritages,
                                    onToggle = vm::onToggleHeritage,
                                )
                            }
                            OnboardingStep.DIETARY_PATTERN -> {
                                DietaryPatternEditorSection(
                                    selected = uiState.draft.dietaryPattern,
                                    errorText = uiState.errors.dietaryPattern,
                                    onSelect = vm::onSelectDiet,
                                )
                            }
                            OnboardingStep.SLEEP_CHRONOTYPE -> {
                                WakeSleepEditorSection(
                                    wakeTime = uiState.draft.wakeTime,
                                    sleepTime = uiState.draft.sleepTime,
                                    errorText = uiState.errors.sleepWake,
                                    onWakeTimeChange = vm::onWakeTimeChange,
                                    onSleepTimeChange = vm::onSleepTimeChange,
                                )
                                Text(
                                    text = "Chronotype",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                ChronotypeEditorSection(
                                    selected = uiState.draft.chronotype,
                                    errorText = uiState.errors.chronotype,
                                    onSelect = vm::onSelectChronotype,
                                )
                            }
                            OnboardingStep.METABOLIC -> {
                                MetabolicContextEditorSection(
                                    selected = uiState.draft.metabolicFlags,
                                    onToggle = vm::onToggleMetabolicFlag,
                                )
                            }
                            OnboardingStep.RAMADAN -> {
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
                    }
                }

                if (!uiState.submitError.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = uiState.submitError,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!uiState.isFirstStep) {
                    OutlinedButton(
                        onClick = vm::onBack,
                        enabled = !uiState.isSaving,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .heightIn(min = 50.dp)
                            .testTag("onboarding_back_button"),
                    ) {
                        Text(stringResource(R.string.onboarding_back))
                    }
                }
                Button(
                    onClick = vm::onNextOrFinish,
                    enabled = !uiState.isSaving,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("onboarding_next_button"),
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        stringResource(
                            if (uiState.isLastStep) R.string.onboarding_finish
                            else R.string.onboarding_next
                        )
                    )
                }
            }
        }
    }
}
