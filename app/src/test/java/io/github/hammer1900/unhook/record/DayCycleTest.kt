package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import io.github.hammer1900.unhook.record.TestEvents.replay
import io.github.hammer1900.unhook.record.TestEvents.setup
import io.github.hammer1900.unhook.record.TestEvents.slip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DayCycleTest {
    private fun time(hour: Int, minute: Int) = TimeOfDay(hour, minute)

    @Test
    fun `exact boundary is a new day with a full span to go`() {
        val cycle = dayCycle(day(0), time(15, 0), day(1), time(15, 0))
        assertEquals(1, cycle.days)
        assertTrue(cycle.timed)
        assertEquals(time(15, 0), cycle.anchorTime)
        assertEquals(0, cycle.minutesIntoDay)
        assertEquals(MINUTES_PER_DAY, cycle.minutesUntilNextDay)
    }

    @Test
    fun `crossing midnight inside a span adds no day`() {
        val cycle = dayCycle(day(0), time(23, 50), day(1), time(0, 10))
        assertEquals(0, cycle.days)
        assertEquals(20, cycle.minutesIntoDay)
        assertEquals(1420, cycle.minutesUntilNextDay)
    }

    @Test
    fun `one minute before the boundary is one minute to go`() {
        val cycle = dayCycle(day(0), time(15, 0), day(1), time(14, 59))
        assertEquals(0, cycle.days)
        assertEquals(1439, cycle.minutesIntoDay)
        assertEquals(1, cycle.minutesUntilNextDay)
    }

    @Test
    fun `day zero shows elapsed time inside the first span`() {
        val cycle = dayCycle(day(0), time(22, 0), day(0), time(22, 40))
        assertEquals(0, cycle.days)
        assertEquals(40, cycle.minutesIntoDay)
        assertEquals(1400, cycle.minutesUntilNextDay)
    }

    @Test
    fun `an untimed anchor runs on the calendar day since midnight`() {
        val noAnchorTime = dayCycle(day(0), null, day(3), time(8, 0))
        assertFalse(noAnchorTime.timed)
        assertEquals(3, noAnchorTime.days)
        assertNull(noAnchorTime.anchorTime)
        assertEquals(480, noAnchorTime.minutesIntoDay)
        assertEquals(MINUTES_PER_DAY - 480, noAnchorTime.minutesUntilNextDay)

        val noAsOfTime = dayCycle(day(0), time(8, 0), day(3), null)
        assertFalse(noAsOfTime.timed)
        assertEquals(3, noAsOfTime.days)
        assertNull(noAsOfTime.minutesIntoDay)
        assertNull(noAsOfTime.minutesUntilNextDay)
    }

    @Test
    fun `a span before its anchor clamps to the start of the day`() {
        val cycle = dayCycle(day(2), time(15, 0), day(0), time(9, 0))
        assertEquals(0, cycle.days)
        assertTrue(cycle.timed)
        assertEquals(0, cycle.minutesIntoDay)
        assertEquals(MINUTES_PER_DAY, cycle.minutesUntilNextDay)
    }

    @Test
    fun `the cycle day count always equals the existing day formula`() {
        for (offset in -2L..400L) {
            val timed = dayCycle(day(0), time(7, 30), day(offset), time(19, 45))
            assertEquals(daysBetween(day(0), time(7, 30), day(offset), time(19, 45)), timed.days)
            val untimed = dayCycle(day(0), null, day(offset), time(19, 45))
            assertEquals(daysBetween(day(0), day(offset)), untimed.days)
        }
    }

    @Test
    fun `replay carries the cycle for a timed setup`() {
        val result = Replay.deriveAll(
            listOf(setup(time = time(7, 0))),
            day(2),
            time(9, 30),
        ).single()
        val cycle = result.tanks.first().dayCycle
        assertEquals(listOf(2, 2, 2), result.tanks.map { it.days })
        assertEquals(2, cycle?.days)
        assertEquals(time(7, 0), cycle?.anchorTime)
        assertEquals(150, cycle?.minutesIntoDay)
        assertEquals(1290, cycle?.minutesUntilNextDay)
    }

    @Test
    fun `an untimed slip makes that tank untimed while the others stay timed`() {
        val result = Replay.deriveAll(
            listOf(
                setup(time = time(7, 0)),
                slip("s", day(5), 0, 1),
            ),
            day(6),
            time(8, 0),
        ).single()
        assertFalse(result.tanks[0].dayCycle?.timed ?: true)
        assertEquals(1, result.tanks[0].days)
        assertTrue(result.tanks[1].dayCycle?.timed ?: false)
    }

    @Test
    fun `an already dark timed slip moves the boundary to the slip time`() {
        val result = Replay.deriveAll(
            listOf(
                setup(time = time(22, 0)),
                slip("s", day(0), 0, 1, time = time(23, 0)),
            ),
            day(1),
            time(1, 0),
        ).single()
        val cycle = result.tanks[0].dayCycle
        assertTrue(result.tanks[0].isDark || result.tanks[0].days == 0)
        assertEquals(time(23, 0), cycle?.anchorTime)
        assertEquals(120, cycle?.minutesIntoDay)
        assertEquals(0, cycle?.days)
    }

    @Test
    fun `an untimed setup stays untimed through the helper replay`() {
        val result = replay(listOf(setup()), day(10))
        assertTrue(result.tanks.all { it.dayCycle?.timed == false })
        assertEquals(listOf(10, 10, 10), result.tanks.map { it.days })
    }
}
