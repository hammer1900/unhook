@file:Suppress("TooManyFunctions")

package io.github.hammer1900.unhook.record

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.floor

/** How the components are held: one tank or 2–10. Immutable once the vessel is created. */
enum class Mode {
    TOGETHER,
    SPLIT,
    ;

    val minTanks: Int
        get() = if (this == TOGETHER) 1 else 2

    val maxTanks: Int
        get() = if (this == TOGETHER) 1 else MAX_SPLIT_TANKS

    val defaultTanks: Int
        get() = if (this == TOGETHER) 1 else 3

    fun accepts(tankCount: Int): Boolean = tankCount in minTanks..maxTanks

    companion object {
        const val MAX_SPLIT_TANKS = 10
    }
}

/**
 * The ladder is this one table. The rank formula and the vessel read it; neither hard-codes a
 * threshold. Names and the top rungs are provisional.
 */
enum class Rank(val title: String, val threshold: Int) {
    PRISONER("prisoner", 0),
    PEASANT("peasant", 3),
    FREEMAN("freeman", 7),
    SOLDIER("soldier", 12),
    SQUIRE("squire", 20),
    KNIGHT("knight", 30),
    BANNERET("banneret", 45),
    CHAMPION("champion", 90),
    ;

    val next: Rank?
        get() = entries.getOrNull(ordinal + 1)
}

object Ladder {
    val rungs: List<Rank> = Rank.entries

    /** The top of the ladder: the threshold at which the last rung begins. */
    val topDays: Int get() = Rank.CHAMPION.threshold

    /** The highest rung whose threshold is at or below the day count. */
    fun rankForDays(days: Int): Rank = rungs.last { it.threshold <= days.coerceAtLeast(0) }

    /**
     * The highest rung whose threshold is at or below `floor(mean)`. With integer thresholds the
     * floor does not change the rank; it is kept so there is one obvious formula.
     */
    fun rankForMean(mean: Double): Rank =
        if (mean.isNaN()) Rank.PRISONER else rankForDays(floor(mean).toInt())

    /**
     * Fill within the current rung, clamped to 0..1. Champion has no next rung: its fill is 1.
     * A promotion resets the new rung to 0.
     */
    fun fill(mean: Double, rank: Rank): Double {
        val next = rank.next
        return when {
            next == null -> 1.0
            mean.isNaN() -> 0.0
            else -> {
                val span = (next.threshold - rank.threshold).toDouble()
                ((mean - rank.threshold) / span).coerceIn(0.0, 1.0)
            }
        }
    }
}

/** Calendar days from [anchor] to [date]. The anchor day is 0; the next day is 1. Clamped at 0. */
fun daysBetween(anchor: LocalDate, date: LocalDate): Int =
    ChronoUnit.DAYS.between(anchor, date)
        .coerceIn(0L, Int.MAX_VALUE.toLong())
        .toInt()

/**
 * Civil time of day, stored as payload only. No zone and no DST. A rough minute is quantized
 * to a 5-minute bucket by the UI; the model accepts any valid minute.
 */
data class TimeOfDay(val hour: Int, val minute: Int) {
    init {
        require(hour in 0..MAX_HOUR) { "An hour must be 0..$MAX_HOUR." }
        require(minute in 0..MAX_MINUTE) { "A minute must be 0..$MAX_MINUTE." }
    }

    val minuteOfDay: Int get() = hour * MINUTES_PER_HOUR + minute
}

const val MAX_HOUR = 23
const val MAX_MINUTE = 59
const val MINUTES_PER_HOUR = 60
const val MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR

/** True only when [date] is today and a timed value is later than the UI's current time. */
fun isFutureTime(date: LocalDate, time: TimeOfDay?, today: LocalDate, now: TimeOfDay?): Boolean {
    if (date != today || time == null || now == null) return false
    return time.minuteOfDay > now.minuteOfDay
}

/**
 * Days from an anchor to an as-of end. With a time at both ends, count nominal civil minutes
 * (no zone, no DST) in 24-hour spans, clamped at 0. Otherwise fall back to whole calendar days.
 * 23:50 -> 00:10 is 0 days; Monday 15:00 -> Tuesday 15:00 is 1 day.
 */
fun daysBetween(
    anchor: LocalDate,
    anchorTime: TimeOfDay?,
    asOf: LocalDate,
    asOfTime: TimeOfDay?,
): Int {
    if (anchorTime == null || asOfTime == null) return daysBetween(anchor, asOf)
    val nominalMinutes = ChronoUnit.DAYS.between(anchor, asOf) * MINUTES_PER_DAY +
        (asOfTime.minuteOfDay - anchorTime.minuteOfDay).toLong()
    val days = Math.floorDiv(nominalMinutes, MINUTES_PER_DAY.toLong())
    return days.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
}

/**
 * Exact held duration in nominal minutes, using the same endpoint rule as [daysBetween]: both
 * ends need a time for minute precision; otherwise the span is whole calendar days only.
 * `heldMinutes / MINUTES_PER_DAY` always equals [daysBetween] for the same anchors.
 */
fun heldMinutes(
    anchor: LocalDate,
    anchorTime: TimeOfDay?,
    asOf: LocalDate,
    asOfTime: TimeOfDay?,
): Long {
    if (anchorTime == null || asOfTime == null) {
        return daysBetween(anchor, asOf).toLong() * MINUTES_PER_DAY
    }
    val nominalMinutes = ChronoUnit.DAYS.between(anchor, asOf) * MINUTES_PER_DAY +
        (asOfTime.minuteOfDay - anchorTime.minuteOfDay).toLong()
    return nominalMinutes.coerceAtLeast(0L)
}

/**
 * Where a tank sits inside its current 24-hour span. Derived from the same nominal-minute math
 * as [daysBetween]; never reads a clock. [minutesIntoDay] is the elapsed time inside the span
 * (0 at the anchor, climbing toward 1440). An untimed anchor still ticks at local midnight, so
 * its span is the calendar day and [minutesIntoDay] is the time since midnight; only a missing
 * as-of time leaves the minute fields null.
 */
data class DayCycle(
    val days: Int,
    val timed: Boolean,
    val anchorTime: TimeOfDay? = null,
    val minutesIntoDay: Int? = null,
    val minutesUntilNextDay: Int? = null,
) {
    /** True only when every field a boundary display needs is present. */
    val isTimedComplete: Boolean
        get() = listOf(
            timed,
            anchorTime != null,
            minutesIntoDay != null,
            minutesUntilNextDay != null,
        ).all { it }
}

/** The 24-hour position at [asOf] for a tank anchored at [anchor]. Boundaries are anchor + N*24h. */
fun dayCycle(
    anchor: LocalDate,
    anchorTime: TimeOfDay?,
    asOf: LocalDate,
    asOfTime: TimeOfDay?,
): DayCycle {
    val days = daysBetween(anchor, anchorTime, asOf, asOfTime)
    return when {
        // Calendar days tick at local midnight, so an untimed anchor's span runs since 00:00.
        anchorTime == null && asOfTime != null -> DayCycle(
            days = days,
            timed = false,
            minutesIntoDay = asOfTime.minuteOfDay,
            minutesUntilNextDay = MINUTES_PER_DAY - asOfTime.minuteOfDay,
        )
        anchorTime == null || asOfTime == null -> DayCycle(days = days, timed = false)
        else -> {
            val nominalMinutes = ChronoUnit.DAYS.between(anchor, asOf) * MINUTES_PER_DAY +
                (asOfTime.minuteOfDay - anchorTime.minuteOfDay).toLong()
            val intoDay = (nominalMinutes.coerceAtLeast(0L) % MINUTES_PER_DAY).toInt()
            DayCycle(
                days = days,
                timed = true,
                anchorTime = anchorTime,
                minutesIntoDay = intoDay,
                minutesUntilNextDay = MINUTES_PER_DAY - intoDay,
            )
        }
    }
}

const val MAX_REASON_CODE_POINTS = 120

/** Trim a reason and collapse whitespace/newlines to single spaces. */
fun normalizeReason(raw: String): String = raw.trim().replace(Regex("\\s+"), " ")

/**
 * A reason as written: trimmed and whitespace-collapsed, or null when absent/blank. Length is
 * checked separately so a blank input can be omitted while an over-long present one fails closed.
 */
fun normalizedReasonOrNull(raw: String?): String? {
    if (raw == null) return null
    val normalized = normalizeReason(raw)
    return normalized.takeIf { it.isNotEmpty() }
}

/** A present normalized reason is valid at 1–120 Unicode code points. */
fun isReasonWithinLimit(normalized: String): Boolean =
    normalized.codePointCount(0, normalized.length) <= MAX_REASON_CODE_POINTS

fun meanOf(days: List<Int>): Double =
    if (days.isEmpty()) 0.0 else days.sum().toDouble() / days.size

fun defaultTankName(id: Int): String = "Tank ${id + 1}"

fun resolveTankName(name: String?, id: Int): String =
    name?.trim()?.takeIf { it.isNotEmpty() } ?: defaultTankName(id)

/** A tank as the setup wrote it: the id is permanent, the name is optional. */
data class TankDef(val id: Int, val name: String?)

/** A tank as it stands today. Days are derived from the anchor, never stored. */
data class TankState(
    val id: Int,
    val name: String,
    val days: Int,
    val dayCycle: DayCycle? = null,
) {
    val isDark: Boolean get() = days == 0

    /** Duplicate names are shown with the tank's ordinal, so the list stays readable. */
    fun displayName(all: List<TankState>): String =
        if (all.count { it.name == name } > 1) "$name ${id + 1}" else name
}
