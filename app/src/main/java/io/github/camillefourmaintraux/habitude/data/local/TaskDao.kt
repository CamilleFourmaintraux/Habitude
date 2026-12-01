package io.github.camillefourmaintraux.habitude.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    // Unfinished tasks first, then most recent first.
    // Returning a Flow makes Room re-emit the list every time the table changes.
    @Query("SELECT * FROM tasks ORDER BY is_done ASC, created_at DESC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Insert
    suspend fun insert(task: TaskEntity): Long

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)
}