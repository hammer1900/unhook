package io.github.hammer1900.unhook.record

import java.time.YearMonth

/** One tank's standing in the current-progress report. Counts are that tank's alone, post-undo. */
data class TankProgress(
    val id: Int,
    val name: String,
    val days: Int,
    val slipCount: Int,
    val lastSlipDate: java.time.LocalDate?,
    val lastSlipTime: TimeOfDay?,
)

/**
 * The whole run from the start date to today: every tank as it stands, the average and rank
 * now, and the totals the run has accumulated.
 */
data class CurrentProgress(
    val tanks: List<TankProgress>,
    val mean: Double,
    val rank: Rank,
    val daysSinceStart: Int,
    val slipCount: Int,
    val totalDaysLost: Int,
    val averageDaysHeld: Double?,
)

/** The cumulative report. Pure derivation from replay; nothing stored. */
fun ReplayResult.currentProgress(): CurrentProgress {
    val totalLost = slips.sumOf { it.daysLost }
    return CurrentProgress(
        tanks = tanks.map { tank ->
            // Slips arrive in replay order (localDate, seq, id). The last one on this tank is
            // the same SlipRecord that Replay.chronicle used to set the current anchor.
            val own = slips.filter { it.tankId == tank.id }
            val last = own.lastOrNull()
            TankProgress(
                id = tank.id,
                name = tank.displayName(tanks),
                days = tank.days,
                slipCount = own.size,
                lastSlipDate = last?.date,
                lastSlipTime = last?.time,
            )
        },
        mean = mean,
        rank = rank,
        daysSinceStart = daysBetween(setupDate, today),
        slipCount = slips.size,
        totalDaysLost = totalLost,
        averageDaysHeld = if (slips.isEmpty()) null else totalLost.toDouble() / slips.size,
    )
}

/**
 * One month with slips in it. Months without slips get no card; the current month is flagged
 * so its card can say it is still running.
 */
data class MonthReport(
    val yearMonth: YearMonth,
    val isCurrentMonth: Boolean,
    val slipCount: Int,
    val totalDaysLost: Int,
    val averageDaysHeld: Double,
    val tanksAffected: Int,
    val rankAfterLast: Rank,
)

/** Monthly report cards, newest month first. Derived from the replayed slips. */
fun ReplayResult.monthlyReports(): List<MonthReport> {
    val currentMonth = YearMonth.from(today)
    return slips
        .groupBy { YearMonth.from(it.date) }
        .entries
        .sortedByDescending { it.key }
        .map { (month, monthSlips) ->
            MonthReport(
                yearMonth = month,
                isCurrentMonth = month == currentMonth,
                slipCount = monthSlips.size,
                totalDaysLost = monthSlips.sumOf { it.daysLost },
                averageDaysHeld = monthSlips.sumOf { it.daysLost }.toDouble() / monthSlips.size,
                tanksAffected = monthSlips.map { it.tankId }.toSet().size,
                rankAfterLast = monthSlips.last().rankAfter,
            )
        }
}
