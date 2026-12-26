package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import io.github.hammer1900.unhook.record.TestEvents.setup
import io.github.hammer1900.unhook.record.TestEvents.slip
import io.github.hammer1900.unhook.record.TestEvents.undo
import org.junit.Assert.assertEquals
import org.junit.Test

class LastSlipOrderTest {
    @Test
    fun `same-day timed slips make the replay-order slip the current anchor and last slip`() {
        val events = listOf(
            setup(date = day(0), time = TimeOfDay(8, 0)),
            slip("A", day(11), 0, 1, time = TimeOfDay(20, 0)),
            slip("B", day(11), 0, 2, time = TimeOfDay(8, 0)),
        )
        val today = day(19)
        val state = Replay.deriveAll(events, today, TimeOfDay(8, 0)).single()

        assertEquals(listOf("A", "B"), state.slips.map { it.id })
        val tank = state.tanks.first { it.id == 0 }
        assertEquals(8, tank.days)

        val progress = state.currentProgress().tanks.first { it.id == 0 }
        assertEquals(2, progress.slipCount)
        assertEquals(8, progress.days)
        assertEquals(day(11), progress.lastSlipDate)
        assertEquals(TimeOfDay(8, 0), progress.lastSlipTime)
        assertEquals(state.slips.last { it.tankId == 0 }.date, progress.lastSlipDate)
        assertEquals(state.slips.last { it.tankId == 0 }.time, progress.lastSlipTime)
    }

    @Test
    fun `last slip follows backdated replay order and undo`() {
        val base = listOf(
            setup(date = day(0)),
            slip("later", day(10), 0, 1),
            slip("backdated", day(5), 0, 2),
        )
        val state = Replay.deriveAll(base, day(12)).single()
        val progress = state.currentProgress().tanks.first { it.id == 0 }
        // Date order is canonical: backdated day 5 is first, later day 10 is the anchor.
        assertEquals(listOf("backdated", "later"), state.slips.map { it.id })
        assertEquals(day(10), progress.lastSlipDate)
        assertEquals(2, progress.days)

        val undone = Replay.deriveAll(
            base + undo("u", day(12), "later", 3),
            day(12),
        ).single()
        val afterUndo = undone.currentProgress().tanks.first { it.id == 0 }
        assertEquals(listOf("backdated"), undone.slips.map { it.id })
        assertEquals(day(5), afterUndo.lastSlipDate)
        assertEquals(7, afterUndo.days)
        assertEquals(undone.tanks.first { it.id == 0 }.days, afterUndo.days)
    }
}
