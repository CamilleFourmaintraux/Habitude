package io.github.camillefourmaintraux.habitude.data

import io.github.camillefourmaintraux.habitude.data.local.HabitCompletionEntity
import io.github.camillefourmaintraux.habitude.data.local.HabitDao
import io.github.camillefourmaintraux.habitude.data.local.HabitEntity
import io.github.camillefourmaintraux.habitude.data.local.HabitWithCompletions
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import java.time.LocalDate

class HabitRepository(private val habitDao: HabitDao) {

    val habits: Flow<List<HabitWithCompletions>> = habitDao.observeHabitsWithCompletions()

    suspend fun addHabit(name: String, scheduledDays: Set<DayOfWeek>) {
        habitDao.insertHabit(HabitEntity(name = name.trim(), scheduledDays = scheduledDays))
    }

    suspend fun setCompleted(habitId: Long, date: LocalDate, completed: Boolean) {
        if (completed) {
            habitDao.insertCompletion(HabitCompletionEntity(habitId = habitId, completedOn = date))
        } else {
            habitDao.deleteCompletion(habitId, date)
        }
    }

    suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteHabit(habitId)
    }
}