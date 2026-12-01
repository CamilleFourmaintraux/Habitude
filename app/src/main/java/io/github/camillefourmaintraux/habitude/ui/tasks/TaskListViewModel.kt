package io.github.camillefourmaintraux.habitude.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.camillefourmaintraux.habitude.HabitudeApplication
import io.github.camillefourmaintraux.habitude.data.TaskRepository
import io.github.camillefourmaintraux.habitude.data.local.TaskEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Everything the task list screen needs to draw itself.
 */
data class TaskListUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val isLoading: Boolean = true,
)

class TaskListViewModel(private val repository: TaskRepository) : ViewModel() {

    // Turns the Room Flow into a StateFlow that always holds the latest UI state.
    val uiState: StateFlow<TaskListUiState> = repository.tasks
        .map { tasks -> TaskListUiState(tasks = tasks, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            // Keep the database query alive 5 s after the screen stops listening,
            // so a screen rotation does not restart it.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskListUiState(),
        )

    fun addTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch { repository.addTask(title) }
    }

    fun setDone(task: TaskEntity, done: Boolean) {
        viewModelScope.launch { repository.setDone(task, done) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    companion object {
        // The system creates ViewModels itself, so it needs a factory
        // to know how to pass the repository to the constructor.
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as HabitudeApplication
                TaskListViewModel(app.taskRepository)
            }
        }
    }
}