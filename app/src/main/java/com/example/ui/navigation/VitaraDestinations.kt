package com.example.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.domain.model.SettingsFocusField

object VitaraRoutes {
    const val TODAY = "today"
    const val HISTORY = "history"
    const val SETTINGS = "settings?focus={focus}"
    const val SETTINGS_BASE = "settings"
    const val BLOCK_DETAIL = "detail/{planId}/{blockId}"

    fun settingsRoute(focus: SettingsFocusField = SettingsFocusField.GENERAL): String =
        "settings?focus=${focus.name}"

    fun blockDetailRoute(planId: String, blockId: String): String =
        "detail/${Uri.encode(planId)}/${Uri.encode(blockId)}"
}

enum class TopLevelDestination(
    val routePattern: String,
    val navigationRoute: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    TODAY(
        routePattern = VitaraRoutes.TODAY,
        navigationRoute = VitaraRoutes.TODAY,
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Rounded.Today,
        unselectedIcon = Icons.Outlined.Today,
        testTag = "nav_tab_today",
    ),
    HISTORY(
        routePattern = VitaraRoutes.HISTORY,
        navigationRoute = VitaraRoutes.HISTORY,
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_tab_history",
    ),
    SETTINGS(
        routePattern = VitaraRoutes.SETTINGS,
        navigationRoute = VitaraRoutes.SETTINGS_BASE,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings",
    ),
}
