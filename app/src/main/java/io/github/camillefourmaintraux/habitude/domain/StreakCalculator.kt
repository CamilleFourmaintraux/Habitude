package io.github.camillefourmaintraux.habitude.domain

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Number of consecutive scheduled days, going back from today, on which the habit was completed.
 * Unscheduled days are skipped. Today only counts if it is already completed:
 * an unfinished today does not break the streak, since the day is not over yet.
 */
fun currentStreak(
    scheduledDays: Set<DayOfWeek>,
    completedDates: Set<LocalDate>,
    today: LocalDate,
): Int {
    if (scheduledDays.isEmpty()) return 0

    var streak = 0
    var day = if (today in completedDates) today else today.minusDays(1)

    // Terminates: completedDates is finite, so we always reach a scheduled day that is not completed.
    while (true) {
        if (day.dayOfWeek in scheduledDays) {
            if (day in completedDates) streak++ else break
        }
        day = day.minusDays(1)
    }
    return streak
}