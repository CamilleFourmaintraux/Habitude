package io.github.camillefourmaintraux.habitude.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class StreakCalculatorTest {

    private val everyDay = DayOfWeek.entries.toSet()

    // A Wednesday.
    private val today = LocalDate.of(2026, 12, 2)

    @Test
    fun noCompletions_streakIsZero() {
        assertEquals(0, currentStreak(everyDay, emptySet(), today))
    }

    @Test
    fun threeConsecutiveDaysIncludingToday_streakIsThree() {
        val done = setOf(today, today.minusDays(1), today.minusDays(2))
        assertEquals(3, currentStreak(everyDay, done, today))
    }

    @Test
    fun todayNotDoneYet_doesNotBreakStreak() {
        val done = setOf(today.minusDays(1), today.minusDays(2))
        assertEquals(2, currentStreak(everyDay, done, today))
    }

    @Test
    fun missedDay_breaksStreak() {
        val done = setOf(today, today.minusDays(2))
        assertEquals(1, currentStreak(everyDay, done, today))
    }

    @Test
    fun unscheduledDays_areSkipped() {
        val monWedFri = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
        // Wed 2 Dec, Mon 30 Nov, Fri 27 Nov. Tue, Sun and Sat are not scheduled.
        val done = setOf(today, today.minusDays(2), today.minusDays(5))
        assertEquals(3, currentStreak(monWedFri, done, today))
    }
}