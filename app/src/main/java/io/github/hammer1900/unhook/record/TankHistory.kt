package io.github.hammer1900.unhook.record

import java.time.LocalDate

/** One completed hold: the slip that ended it and the exact nominal minutes it lasted. */
data class CompletedHold(
    val slip: SlipRecord,
    val minutes: Long,
    val timed: Boolean,
)

/**
 * One tank's derived history: the current hold, all completed holds in replay order, the
 * historical aggregate and the personal longest-hold record. Nothing is stored.
 */
data class TankHistorySummary(
    val tankId: Int,
    val currentHoldStart: LocalDate,
    val currentHoldStartTime: TimeOfDay?,
    val currentHoldMinutes: Long,
    val currentHoldTimed: Boolean,
    val completedHolds: List<CompletedHold>,
    val heldPreviouslyMinutes: Long,
    val heldPreviouslyTimed: Boolean,
    val slipCount: Int,
    val longestHoldMinutes: Long,
    val longestHoldTimed: Boolean,
    val longestHoldIsCurrent: Boolean,
    val longestHoldEnded: LocalDate?,
    val longestHoldSlipId: String?,
)

/**
 * Derive a tank's history from the canonical replay. Slips are already ordered by
 * (localDate, seq, id), and the last slip on a tank is the same one that sets its replay anchor.
 * The longest hold includes every completed hold and the current open hold, compared as exact
 * nominal minutes; a tie keeps the completed record until the current hold surpasses it.
 */
fun ReplayResult.tankHistory(tankId: Int): TankHistorySummary {
    val tank = tanks.first { it.id == tankId }
    val own = slips.filter { it.tankId == tankId }
    val completed = own.map { slip ->
        CompletedHold(slip = slip, minutes = slip.heldMinutes, timed = slip.heldTimed)
    }
    val lastSlip = own.lastOrNull()
    val startDate = lastSlip?.date ?: setupDate
    val startTime = if (lastSlip == null) setupTime else lastSlip.time
    val cycle = tank.dayCycle
    val currentTimed = startTime != null && cycle?.timed == true
    val currentMinutes = if (currentTimed) {
        tank.days.toLong() * MINUTES_PER_DAY + (cycle.minutesIntoDay ?: 0).toLong()
    } else {
        tank.days.toLong() * MINUTES_PER_DAY
    }
    val bestCompleted = completed.maxByOrNull { it.minutes }
    val currentIsRecord = bestCompleted == null || currentMinutes > bestCompleted.minutes
    val longestMinutes = if (currentIsRecord) currentMinutes else bestCompleted.minutes
    val longestTimed = if (currentIsRecord) currentTimed else bestCompleted.timed
    val heldPreviouslyTimed = completed.isNotEmpty() && completed.all { it.timed }
    return TankHistorySummary(
        tankId = tankId,
        currentHoldStart = startDate,
        currentHoldStartTime = startTime,
        currentHoldMinutes = currentMinutes,
        currentHoldTimed = currentTimed,
        completedHolds = completed,
        heldPreviouslyMinutes = completed.sumOf { it.minutes },
        heldPreviouslyTimed = heldPreviouslyTimed,
        slipCount = own.size,
        longestHoldMinutes = longestMinutes,
        longestHoldTimed = longestTimed,
        longestHoldIsCurrent = currentIsRecord,
        longestHoldEnded = if (currentIsRecord) null else bestCompleted.slip.date,
        longestHoldSlipId = if (currentIsRecord) null else bestCompleted.slip.id,
    )
}

/**
 * Human-readable held duration. Timed spans use days/hours/minutes ("22 hours",
 * "6 days 16 h 30 m"); untimed or mixed-precision holds keep whole-day wording only.
 */
fun formatHeldDuration(minutes: Long, timed: Boolean): String {
    val total = minutes.coerceAtLeast(0L)
    val days = total / MINUTES_PER_DAY
    if (!timed) {
        return if (days == 1L) "1 day" else "$days days"
    }
    val remaining = total % MINUTES_PER_DAY
    val hours = remaining / MINUTES_PER_HOUR
    val mins = remaining % MINUTES_PER_HOUR
    val parts = mutableListOf<String>()
    if (days > 0) parts.add(if (days == 1L) "1 day" else "$days days")
    if (hours > 0) {
        if (days > 0) {
            parts.add("$hours h")
        } else {
            parts.add(if (hours == 1L) "1 hour" else "$hours hours")
        }
    }
    if (mins > 0) parts.add("$mins m")
    return if (parts.isEmpty()) "0 m" else parts.joinToString(" ")
}
