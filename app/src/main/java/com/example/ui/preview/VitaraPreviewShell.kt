package com.example.ui.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

private enum class PreviewTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    TODAY("Today", Icons.Rounded.Today, Icons.Outlined.Today, "preview_tab_today"),
    NUTRITION("Nutrition", Icons.Rounded.Restaurant, Icons.Outlined.Restaurant, "preview_tab_nutrition"),
    RHYTHM("Rhythm", Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph, "preview_tab_rhythm"),
    ADVISOR("Advisor", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "preview_tab_advisor"),
}

/**
 * Interactive 4-tab Design Preview shell (Today, Nutrition, Rhythm, Advisor).
 * Explicitly marked as "Preview" in UI and completely isolated from live Supabase APIs.
 */
@Composable
fun VitaraPreviewShell(
    onOpenSetup: () -> Unit,
    onReplaySplash: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf(PreviewTab.TODAY) }
    var hydrationMl by remember { mutableIntStateOf(VitaraPreviewData.HYDRATION_INITIAL_ML) }
    var ramadanMode by remember { mutableStateOf(false) }
    var loggedIds by remember { mutableStateOf(setOf("breakfast_poha")) }
    var selectedSwaps by remember { mutableStateOf(emptyMap<String, String>()) }
    var activeMealDetail by remember { mutableStateOf<PreviewTimelineItem?>(null) }
    var showOnboardingPreview by remember { mutableStateOf(false) }
    var showBrandTokens by remember { mutableStateOf(false) }

    if (showOnboardingPreview) {
        OnboardingPreviewScreen(
            onClose = { showOnboardingPreview = false },
            modifier = modifier,
        )
        return
    }

    if (showBrandTokens) {
        BrandTokensScreen(
            onReplaySplash = onReplaySplash,
            onClose = { showBrandTokens = false },
            modifier = modifier,
        )
        return
    }

    val navBarItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    val navRailItemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    androidx.compose.foundation.layout.Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                            tonalElevation = 0.dp,
                        ) {
                            PreviewTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = navBarItemColors,
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        PreviewTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = navRailItemColors,
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    when (activeTab) {
                        PreviewTab.TODAY -> {
                            PreviewTodayTab(
                                hydrationMl = hydrationMl,
                                ramadanMode = ramadanMode,
                                loggedIds = loggedIds,
                                selectedSwaps = selectedSwaps,
                                onToggleRamadan = { ramadanMode = !ramadanMode },
                                onAdjustHydration = { delta ->
                                    hydrationMl = (hydrationMl + delta).coerceIn(0, VitaraPreviewData.HYDRATION_GOAL_ML)
                                },
                                onOpenMeal = { item -> activeMealDetail = item },
                                onOpenSetup = onOpenSetup,
                            )
                        }
                        PreviewTab.NUTRITION -> {
                            PreviewNutritionTab(
                                ramadanMode = ramadanMode,
                                loggedIds = loggedIds,
                                selectedSwaps = selectedSwaps,
                                onToggleRamadan = { ramadanMode = !ramadanMode },
                                onOpenMeal = { item -> activeMealDetail = item },
                            )
                        }
                        PreviewTab.RHYTHM -> {
                            PreviewRhythmTab()
                        }
                        PreviewTab.ADVISOR -> {
                            PreviewAdvisorTab(
                                onOpenOnboardingPreview = { showOnboardingPreview = true },
                                onOpenBrandTokens = { showBrandTokens = true },
                                onReplaySplash = onReplaySplash,
                                onOpenSetup = onOpenSetup,
                            )
                        }
                    }
                }
            }
        }

        val currentMeal = activeMealDetail
        if (currentMeal != null) {
            MealDetailBottomSheet(
                item = currentMeal,
                isLogged = loggedIds.contains(currentMeal.id),
                selectedSwapId = selectedSwaps[currentMeal.id],
                onToggleLog = {
                    loggedIds = if (loggedIds.contains(currentMeal.id)) {
                        loggedIds - currentMeal.id
                    } else {
                        loggedIds + currentMeal.id
                    }
                },
                onSelectSwap = { swapId ->
                    selectedSwaps = if (swapId == null) {
                        selectedSwaps - currentMeal.id
                    } else {
                        selectedSwaps + (currentMeal.id to swapId)
                    }
                },
                onDismiss = { activeMealDetail = null },
            )
        }
    }
}
