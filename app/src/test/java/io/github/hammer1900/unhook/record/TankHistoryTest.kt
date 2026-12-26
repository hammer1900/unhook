package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import io.github.hammer1900.unhook.record.TestEvents.setup
import io.github.hammer1900.unhook.record.TestEvents.slip
import io.github.hammer1900.unhook.record.TestEvents.undo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TankHistoryTest {
    private fun time(hour: Int, minute: Int) = TimeOfDay(hour, minute)

    @Test
    fun `longest completed hold remains the record over a shorter current hold`() {
        val state = Replay.deriveAll(
            listOf(setup(), slip("s1", day(48), 0, 1)),
            day(71),
        ).single()
        val history = state.tankHistory(0)

        assertEquals(1, history.completedHolds.size)
        assertEquals(48L * MINUTES_PER_DAY, history.heldPreviouslyMinutes)
        assertEquals(23L * MINUTES_PER_DAY, history.currentHoldMinutes)
        assertEquals(48L * MINUTES_PER_DAY, history.longestHoldMinutes)
        assertFalse(history.longestHoldIsCurrent)
        assertEquals(day(48), history.longestHoldEnded)
        assertEquals("48 days", formatHeldDuration(history.longestHoldMinutes, history.longestHoldTimed))
        assertEquals("23 days", formatHeldDuration(history.currentHoldMinutes, history.currentHoldTimed))
    }

    @Test
    fun `ongoing hold becomes the record when it surpasses the previous hold`() {
        val events = listOf(setup(), slip("s1", day(48), 0, 1))
        val state = Replay.deriveAll(events, day(105)).single()
        val history = state.tankHistory(0)

        assertEquals(57L * MINUTES_PER_DAY, history.currentHoldMinutes)
        assertEquals(57L * MINUTES_PER_DAY, history.longestHoldMinutes)
        assertTrue(history.longestHoldIsCurrent)
        assertEquals(null, history.longestHoldEnded)
        assertEquals("57 days", formatHeldDuration(history.longestHoldMinutes, history.longestHoldTimed))
    }

    @Test
    fun `a tie keeps the completed record until the current hold surpasses it`() {
        val events = listOf(setup(), slip("s1", day(48), 0, 1))
        val state = Replay.deriveAll(events, day(96)).single()
        val history = state.tankHistory(0)

        assertEquals(48L * MINUTES_PER_DAY, history.currentHoldMinutes)
        assertFalse(history.longestHoldIsCurrent)
        assertEquals(day(48), history.longestHoldEnded)
    }

    @Test
    fun `a slip preserves the previous record`() {
        val state = Replay.deriveAll(
            listOf(setup(), slip("s1", day(55), 0, 1)),
            day(59),
        ).single()
        val history = state.tankHistory(0)

        assertEquals(1, history.completedHolds.size)
        assertEquals(4L * MINUTES_PER_DAY, history.currentHoldMinutes)
        assertEquals(55L * MINUTES_PER_DAY, history.longestHoldMinutes)
        assertFalse(history.longestHoldIsCurrent)
        assertEquals(day(55), history.longestHoldEnded)
    }

    @Test
    fun `backdated slip recomputes the longest hold`() {
        val base = listOf(setup(), slip("late", day(20), 0, 1))
        val before = Replay.deriveAll(base, day(30)).single().tankHistory(0)
        assertEquals(20L * MINUTES_PER_DAY, before.longestHoldMinutes)

        val state = Replay.deriveAll(
            base + slip("backdated", day(10), 0, 2),
            day(30),
        ).single()
        val history = state.tankHistory(0)

        assertEquals(2, history.completedHolds.size)
        assertEquals(10L * MINUTES_PER_DAY, history.longestHoldMinutes)
        assertEquals(20L * MINUTES_PER_DAY, history.heldPreviouslyMinutes)
        assertEquals(10L * MINUTES_PER_DAY, history.currentHoldMinutes)
        assertFalse(history.longestHoldIsCurrent)
    }

    @Test
    fun `slipUndone restores the previous history and record`() {
        val base = listOf(
            setup(),
            slip("s1", day(31), 0, 1),
            slip("s2", day(86), 0, 2),
        )
        val before = Replay.deriveAll(base, day(88)).single().tankHistory(0)
        assertEquals(2, before.completedHolds.size)
        assertEquals(55L * MINUTES_PER_DAY, before.longestHoldMinutes)
        assertFalse(before.longestHoldIsCurrent)

        val state = Replay.deriveAll(
            base + undo("u", day(88), "s2", 3),
            day(88),
        ).single()
        val history = state.tankHistory(0)

        assertEquals(1, history.completedHolds.size)
        assertEquals(31L * MINUTES_PER_DAY, history.heldPreviouslyMinutes)
        assertEquals(57L * MINUTES_PER_DAY, history.currentHoldMinutes)
        assertEquals(57L * MINUTES_PER_DAY, history.longestHoldMinutes)
        assertTrue(history.longestHoldIsCurrent)
        assertEquals(1, history.slipCount)
    }

    @Test
    fun `exact minutes beat rounded days when comparing short holds`() {
        val state = Replay.deriveAll(
            listOf(
                setup(time = time(0, 0)),
                slip("s1", day(0), 0, 1, time = time(22, 0)),
                slip("s2", day(1), 0, 2, time = time(21, 0)),
            ),
            day(2),
            time(0, 0),
        ).single()
        val history = state.tankHistory(0)
        val slips = state.slips.associateBy { it.id }

        assertEquals(0, slips.getValue("s1").daysLost)
        assertEquals(0, slips.getValue("s2").daysLost)
        assertEquals(22L * MINUTES_PER_HOUR, slips.getValue("s1").heldMinutes)
        assertEquals(23L * MINUTES_PER_HOUR, slips.getValue("s2").heldMinutes)
        assertEquals(23L * MINUTES_PER_HOUR, history.longestHoldMinutes)
        assertFalse(history.longestHoldIsCurrent)
        assertEquals("23 hours", formatHeldDuration(history.longestHoldMinutes, history.longestHoldTimed))
    }

    @Test
    fun `multi-day timed holds use day hour and minute components`() {
        val state = Replay.deriveAll(
            listOf(
                setup(time = time(0, 0)),
                slip("s1", day(6), 0, 1, time = time(16, 30)),
            ),
            day(8),
            time(0, 0),
        ).single()
        val history = state.tankHistory(0)
        val completed = history.completedHolds.single()

        assertTrue(completed.timed)
        assertEquals(6L * MINUTES_PER_DAY + 16L * 60 + 30, completed.minutes)
        assertEquals("6 days 16 h 30 m", formatHeldDuration(completed.minutes, completed.timed))
        assertEquals("6 days 16 h 30 m", formatHeldDuration(history.heldPreviouslyMinutes, history.heldPreviouslyTimed))
        assertTrue(history.longestHoldTimed)
    }

    @Test
    fun `untimed holds keep whole-day semantics only`() {
        val state = Replay.deriveAll(
            listOf(setup(), slip("s1", day(7), 0, 1)),
            day(9),
        ).single()
        val history = state.tankHistory(0)

        assertFalse(history.completedHolds.single().timed)
        assertEquals(7L * MINUTES_PER_DAY, history.heldPreviouslyMinutes)
        assertEquals("7 days", formatHeldDuration(history.heldPreviouslyMinutes, history.heldPreviouslyTimed))
        assertEquals("2 days", formatHeldDuration(history.currentHoldMinutes, history.currentHoldTimed))
    }

    @Test
    fun `an untimed slip clears the current hold start time`() {
        val state = Replay.deriveAll(
            listOf(
                setup(time = time(8, 0)),
                slip("s1", day(5), 0, 1),
            ),
            day(6),
            time(8, 0),
        ).single()
        val history = state.tankHistory(0)

        assertEquals(day(5), history.currentHoldStart)
        assertEquals(null, history.currentHoldStartTime)
        assertFalse(history.currentHoldTimed)
        assertEquals(MINUTES_PER_DAY.toLong(), history.currentHoldMinutes)
        assertEquals("1 day", formatHeldDuration(history.currentHoldMinutes, history.currentHoldTimed))
    }

    @Test
    fun `mixed precision completed hold stays whole-day`() {
        val state = Replay.deriveAll(
            listOf(
                setup(time = time(8, 0)),
                slip("s1", day(1), 0, 1),
            ),
            day(1),
            time(8, 0),
        ).single()
        val history = state.tankHistory(0)
        val completed = history.completedHolds.single()

        assertFalse(completed.timed)
        assertEquals(MINUTES_PER_DAY.toLong(), completed.minutes)
        assertEquals("1 day", formatHeldDuration(completed.minutes, completed.timed))
    }

    @Test
    fun `duration labels cover hours days and minutes`() {
        assertEquals("22 hours", formatHeldDuration(22L * 60, timed = true))
        assertEquals("23 hours", formatHeldDuration(23L * 60, timed = true))
        assertEquals("6 days 16 h", formatHeldDuration(6L * MINUTES_PER_DAY + 16L * 60, timed = true))
        assertEquals(
            "6 days 16 h 30 m",
            formatHeldDuration(6L * MINUTES_PER_DAY + 16L * 60 + 30, timed = true),
        )
        assertEquals("1 hour", formatHeldDuration(60, timed = true))
        assertEquals("30 m", formatHeldDuration(30, timed = true))
        assertEquals("1 day", formatHeldDuration(MINUTES_PER_DAY.toLong(), timed = true))
        assertEquals("7 days", formatHeldDuration(7L * MINUTES_PER_DAY, timed = false))
        assertEquals("0 days", formatHeldDuration(0, timed = false))
    }

    @Test
    fun `exact held minutes preserve the existing full-day floor`() {
        for (offset in -2L..40L) {
            val timedMinutes = heldMinutes(day(0), time(7, 30), day(offset), time(19, 45))
            assertEquals(
                daysBetween(day(0), time(7, 30), day(offset), time(19, 45)),
                (timedMinutes / MINUTES_PER_DAY).toInt(),
            )
            val untimedMinutes = heldMinutes(day(0), null, day(offset), time(19, 45))
            assertEquals(
                daysBetween(day(0), day(offset)),
                (untimedMinutes / MINUTES_PER_DAY).toInt(),
            )
        }
    }
}
