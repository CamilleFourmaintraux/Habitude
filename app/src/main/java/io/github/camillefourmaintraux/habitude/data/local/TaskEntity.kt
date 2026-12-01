package io.github.camillefourmaintraux.habitude.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * A one-off task, stored as a row of the "tasks" table.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    // 0 tells Room "not inserted yet", SQLite then assigns the real id.
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    @ColumnInfo(name = "is_done")
    val isDone: Boolean = false,
    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),
)