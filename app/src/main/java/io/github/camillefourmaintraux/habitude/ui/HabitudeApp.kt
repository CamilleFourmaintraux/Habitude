package io.github.camillefourmaintraux.habitude.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import io.github.camillefourmaintraux.habitude.R
import io.github.camillefourmaintraux.habitude.ui.habits.HabitListRoute
import io.github.camillefourmaintraux.habitude.ui.tasks.TaskListRoute

private enum class AppTab(@StringRes val labelRes: Int, val icon: ImageVector) {
    TASKS(R.string.nav_tasks, Icons.Default.CheckCircle),
    HABITS(R.string.nav_habits, Icons.Default.DateRange),
}

/**
 * Root composable: a bottom navigation bar switching between the two main screens.
 */
@Composable
fun HabitudeApp() {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.TASKS) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == currentTab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(stringResource(tab.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        // consumeWindowInsets stops the inner screens from adding the system bar padding twice.
        val contentModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)

        when (currentTab) {
            AppTab.TASKS -> TaskListRoute(modifier = contentModifier)
            AppTab.HABITS -> HabitListRoute(modifier = contentModifier)
        }
    }
}