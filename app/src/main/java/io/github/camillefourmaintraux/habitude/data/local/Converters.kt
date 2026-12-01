package io.github.camillefourmaintraux.habitude.data.local

import androidx.room.TypeConverter
import java.time.DayOfWeek
import java.time.LocalDate

/** Bit of a day inside a week bitmask: Monday = bit 0, ..., Sunday = bit 6. */
fun DayOfWeek.toBit(): Int = 1 shl (value - 1)

fun Set<DayOfWeek>.toBitmask(): Int = fold(0) { mask, day -> mask or day.toBit() }

fun Int.toDaysOfWeek(): Set<DayOfWeek> =
    DayOfWeek.entries.filter { day -> (this and day.toBit()) != 0 }.toSet()

/**
 * Tells Room how to store types that SQLite does not support natively.
 */
class Converters {

    // Dates are stored as the number of days since 1970-01-01.
    @TypeConverter
    fun localDateToEpochDay(date: LocalDate): Long = date.toEpochDay()

    @TypeConverter
    fun epochDayToLocalDate(epochDay: Long): LocalDate = LocalDate.ofEpochDay(epochDay)

    // A set of days is stored as a 7-bit integer, e.g. Mon + Wed + Fri = 0b0010101 = 21.
    @TypeConverter
    fun daysToBitmask(days: Set<DayOfWeek>): Int = days.toBitmask()

    @TypeConverter
    fun bitmaskToDays(mask: Int): Set<DayOfWeek> = mask.toDaysOfWeek()
}