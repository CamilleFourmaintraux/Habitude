package io.github.camillefourmaintraux.habitude.ui.habits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.camillefourmaintraux.habitude.R
import io.github.camillefourmaintraux.habitude.data.local.toBit
import io.github.camillefourmaintraux.habitude.data.local.toDaysOfWeek
import io.github.camillefourmaintraux.habitude.ui.theme.HabitudeTheme
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

private const val ALL_DAYS_MASK = 0b111_1111

@Composable
fun HabitListRoute(
    modifier: Modifier = Modifier,
    viewModel: HabitListViewModel = viewModel(factory = HabitListViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HabitListScreen(
        uiState = uiState,
        onAddHabit = viewModel::addHabit,
        onDoneTodayChange = viewModel::setDoneToday,
        onDeleteHabit = viewModel::deleteHabit,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitListScreen(
    uiState: HabitListUiState,
    onAddHabit: (String, Set<DayOfWeek>) -> Unit,
    onDoneTodayChange: (Long, Boolean) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(R.string.habits_title)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_habit))
            }
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }

            uiState.habits.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.no_habits),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = innerPadding,
            ) {
                items(uiState.habits, key = { it.id }) { habit ->
                    HabitRow(
                        habit = habit,
                        onDoneTodayChange = { done -> onDoneTodayChange(habit.id, done) },
                        onDelete = { onDeleteHabit(habit.id) },
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddHabitDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, days ->
                onAddHabit(name, days)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun HabitRow(
    habit: HabitUi,
    onDoneTodayChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Can only be checked on the days the habit is scheduled.
        Checkbox(
            checked = habit.isDoneToday,
            onCheckedChange = onDoneTodayChange,
            enabled = habit.isScheduledToday,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = habit.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = formatDays(habit.scheduledDays),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (habit.streak > 0) {
            Text(
                text = pluralStringResource(R.plurals.streak_days, habit.streak, habit.streak),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete_habit))
        }
    }
}

@Composable
private fun formatDays(days: Set<DayOfWeek>): String =
    if (days.size == DayOfWeek.entries.size) {
        stringResource(R.string.every_day)
    } else {
        days.sorted().joinToString(", ") { it.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Set<DayOfWeek>) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    // The selected days are kept as a bitmask: an Int is trivially saveable across rotation.
    var dayMask by rememberSaveable { mutableIntStateOf(ALL_DAYS_MASK) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.new_habit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.habit_name_label)) },
                    singleLine = true,
                )
                Text(stringResource(R.string.repeat_on), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DayOfWeek.entries.forEach { day ->
                        FilterChip(
                            selected = (dayMask and day.toBit()) != 0,
                            // xor flips the day's bit: selected becomes unselected and vice versa.
                            onClick = { dayMask = dayMask xor day.toBit() },
                            label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault())) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, dayMask.toDaysOfWeek()) },
                enabled = name.isNotBlank() && dayMask != 0,
            ) {
                Text(stringResource(R.string.add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun HabitListScreenPreview() {
    HabitudeTheme {
        HabitListScreen(
            uiState = HabitListUiState(
                habits = listOf(
                    HabitUi(
                        id = 1,
                        name = "Make the bed",
                        scheduledDays = DayOfWeek.entries.toSet(),
                        isScheduledToday = true,
                        isDoneToday = true,
                        streak = 12,
                    ),
                    HabitUi(
                        id = 2,
                        name = "Go running",
                        scheduledDays = setOf(DayOfWeek.MONDAY, DayOfWeek.THURSDAY),
                        isScheduledToday = false,
                        isDoneToday = false,
                        streak = 1,
                    ),
                ),
                isLoading = false,
            ),
            onAddHabit = { _, _ -> },
            onDoneTodayChange = { _, _ -> },
            onDeleteHabit = {},
        )
    }
}