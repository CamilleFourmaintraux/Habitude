package io.github.camillefourmaintraux.habitude.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import java.time.DayOfWeek
import java.time.LocalDate

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "scheduled_days")
    val scheduledDays: Set<DayOfWeek>,
)

/**
 * One row per day a habit was completed.
 * The composite primary key makes it impossible to complete a habit twice on the same day.
 */
@Entity(
    tableName = "habit_completions",
    primaryKeys = ["habit_id", "completed_on"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            // Deleting a habit automatically deletes its completions.
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("habit_id")],
)
data class HabitCompletionEntity(
    @ColumnInfo(name = "habit_id")
    val habitId: Long,
    @ColumnInfo(name = "completed_on")
    val completedOn: LocalDate,
)

/**
 * A habit together with all its completions, loaded by Room in one call.
 */
data class HabitWithCompletions(
    @Embedded
    val habit: HabitEntity,
    @Relation(parentColumn = "id", entityColumn = "habit_id")
    val completions: List<HabitCompletionEntity>,
)