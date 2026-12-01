package io.github.camillefourmaintraux.habitude.data

import io.github.camillefourmaintraux.habitude.data.local.TaskDao
import io.github.camillefourmaintraux.habitude.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

/**
 * Single entry point to task data for the rest of the app.
 * The ViewModel talks to this class and never to Room directly.
 */
class TaskRepository(private val taskDao: TaskDao) {

    val tasks: Flow<List<TaskEntity>> = taskDao.observeAll()

    suspend fun addTask(title: String) {
        taskDao.insert(TaskEntity(title = title.trim()))
    }

    suspend fun setDone(task: TaskEntity, done: Boolean) {
        taskDao.update(task.copy(isDone = done))
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.delete(task)
    }
}