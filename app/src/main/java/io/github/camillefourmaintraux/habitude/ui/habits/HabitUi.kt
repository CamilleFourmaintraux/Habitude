package io.github.camillefourmaintraux.habitude.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.camillefourmaintraux.habitude.HabitudeApplication
import io.github.camillefourmaintraux.habitude.data.HabitRepository
import io.github.camillefourmaintraux.habitude.data.local.HabitWithCompletions
import io.github.camillefourmaintraux.habitude.domain.currentStreak
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate

/**
 * What the screen needs to display one habit. Computed from the database rows.
 */
data class HabitUi(
    val id: Long,
    val name: String,
    val scheduledDays: Set<DayOfWeek>,
    val isScheduledToday: Boolean,
    val isDoneToday: Boolean,
    val streak: Int,
)

data class HabitListUiState(
    val habits: List<HabitUi> = emptyList(),
    val isLoading: Boolean = true,
)

class HabitListViewModel(private val repository: HabitRepository) : ViewModel() {

    val uiState: StateFlow<HabitListUiState> = repository.habits
        .map { habits ->
            val today = LocalDate.now()
            HabitListUiState(habits = habits.map { it.toUi(today) }, isLoading = false)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HabitListUiState(),
        )

    fun addHabit(name: String, scheduledDays: Set<DayOfWeek>) {
        if (name.isBlank() || scheduledDays.isEmpty()) return
        viewModelScope.launch { repository.addHabit(name, scheduledDays) }
    }

    fun setDoneToday(habitId: Long, done: Boolean) {
        viewModelScope.launch { repository.setCompleted(habitId, LocalDate.now(), done) }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch { repository.deleteHabit(habitId) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HabitudeApplication
                HabitListViewModel(app.habitRepository)
            }
        }
    }
}

private fun HabitWithCompletions.toUi(today: LocalDate): HabitUi {
    val completedDates = completions.map { it.completedOn }.toSet()
    return HabitUi(
        id = habit.id,
        name = habit.name,
        scheduledDays = habit.scheduledDays,
        isScheduledToday = today.dayOfWeek in habit.scheduledDays,
        isDoneToday = today in completedDates,
        streak = currentStreak(habit.scheduledDays, completedDates, today),
    )
}