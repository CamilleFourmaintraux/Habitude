package io.github.camillefourmaintraux.habitude

import android.app.Application
import io.github.camillefourmaintraux.habitude.data.TaskRepository
import io.github.camillefourmaintraux.habitude.data.HabitRepository
import io.github.camillefourmaintraux.habitude.data.local.AppDatabase

/**
 * Lives as long as the app process. Holds the objects shared by every screen.
 * This is manual dependency injection, a library like Hilt would automate it.
 */
class HabitudeApplication : Application() {

    private val database by lazy { AppDatabase.getInstance(this) }

    val taskRepository by lazy { TaskRepository(database.taskDao()) }
    val habitRepository by lazy { HabitRepository(database.habitDao()) }
}