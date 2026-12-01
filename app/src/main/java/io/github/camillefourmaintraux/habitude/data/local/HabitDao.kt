package io.github.camillefourmaintraux.habitude.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface HabitDao {

    // @Transaction because @Relation runs two queries: both must see the same data.
    @Transaction
    @Query("SELECT * FROM habits ORDER BY id ASC")
    fun observeHabitsWithCompletions(): Flow<List<HabitWithCompletions>>

    @Insert
    suspend fun insertHabit(habit: HabitEntity): Long

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabit(habitId: Long)

    // IGNORE: completing an already completed day does nothing instead of crashing.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompletion(completion: HabitCompletionEntity)

    @Query("DELETE FROM habit_completions WHERE habit_id = :habitId AND completed_on = :date")
    suspend fun deleteCompletion(habitId: Long, date: LocalDate)
}