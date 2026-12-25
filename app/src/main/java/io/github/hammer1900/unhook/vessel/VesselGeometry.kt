package io.github.hammer1900.unhook.vessel

import io.github.hammer1900.unhook.record.DayCycle
import io.github.hammer1900.unhook.record.Mode
import io.github.hammer1900.unhook.record.Rank
import io.github.hammer1900.unhook.record.ReplayResult
import java.util.Locale

/** A tank as the vessel draws it: a name, an age in days, and nothing mutable. */
data class VesselTank(val id: Int, val name: String, val days: Int, val dayCycle: DayCycle? = null)

/** The pure input to the vessel drawing. Compose only turns this into pixels. */
data class VesselView(
    val habitName: String,
    val mode: Mode,
    val tanks: List<VesselTank>,
    val mean: Double,
    val rank: Rank,
    val fill: Double,
)

data class TankGeometry(
    val id: Int,
    val days: Int,
    val fill: Float,
    val isEmpty: Boolean,
)

/**
 * The vessel at one height. The drawing scales each tank against the 90-day glass; the label is
 * presentation and comes from the view, not from here. Layout (rows, widths) is the UI's job.
 */
data class VesselGeometry(
    val tanks: List<TankGeometry>,
)

/** The glass is a 90-day scale and the ladder tops at 90; the two share the same top. */
const val VESSEL_SCALE_DAYS = 90

fun computeVesselGeometry(view: VesselView): VesselGeometry {
    val scale = VESSEL_SCALE_DAYS.toFloat()
    val tanks = view.tanks.map { tank ->
        TankGeometry(
            id = tank.id,
            days = tank.days,
            fill = (tank.days.toFloat() / scale).coerceIn(0f, 1f),
            isEmpty = tank.days == 0,
        )
    }
    return VesselGeometry(tanks)
}

fun ReplayResult.toVesselView(): VesselView = VesselView(
    habitName = habitName,
    mode = mode,
    tanks = tanks.map { VesselTank(it.id, it.name, it.days, it.dayCycle) },
    mean = mean,
    rank = rank,
    fill = fill,
)

/** Duplicate names are shown with the tank's ordinal, matching the record layer. */
fun tankDisplayNames(tanks: List<VesselTank>): List<String> = tanks.map { tank ->
    if (tanks.count { it.name == tank.name } > 1) "${tank.name} ${tank.id + 1}" else tank.name
}

/**
 * Elapsed time inside the tank's current day span, `HH:mm`: `00:00` at the anchor (setup or
 * last slip), climbing toward `24:00` as the next day approaches. Never a fixed clock time.
 */
fun VesselTank.elapsedClock(): String = formatElapsed(dayCycle?.minutesIntoDay ?: 0)

/** `21:30` for 1290 minutes — hours past 24 wrap into the span, never shown. */
fun formatElapsed(minutesIntoDay: Int): String {
    val clamped = minutesIntoDay.coerceIn(0, MAX_MINUTES_INTO_DAY)
    return String.format(Locale.ROOT, "%02d:%02d", clamped / 60, clamped % 60)
}

private const val MAX_MINUTES_INTO_DAY = 1439

/** The text a screen reader gets instead of the drawing. No advice, only the facts. */
fun accessibleSummary(view: VesselView): String {
    val names = tankDisplayNames(view.tanks)
    val tanks = view.tanks.mapIndexed { index, tank ->
        "${names[index]}: ${tank.days} ${if (tank.days == 1) "day" else "days"}, " +
            "elapsed ${tank.elapsedClock()}"
    }
    return "${view.habitName}. ${tanks.joinToString(". ")}. " +
        "Rank ${view.rank.title}, average ${formatDays(view.mean)} days."
}

fun formatDays(value: Double): String {
    val rounded = kotlin.math.round(value * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(Locale.ROOT, "%.1f", rounded)
    }
}
