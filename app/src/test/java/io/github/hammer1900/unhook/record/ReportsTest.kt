package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import io.github.hammer1900.unhook.record.TestEvents.setup
import io.github.hammer1900.unhook.record.TestEvents.slip
import io.github.hammer1900.unhook.record.TestEvents.undo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class ReportsTest {
    private fun result(events: List<Event>, today: java.time.LocalDate = day(75)) =
        Replay.deriveAll(events, today).single()

    @Test
    fun `current progress carries every tank, the mean, the rank and the age`() {
        val state = result(listOf(setup(), slip("s", day(10), 0, 1)), day(20))
        val progress = state.currentProgress()
        assertEquals(listOf(0, 1, 2), progress.tanks.map { it.id })
        assertEquals(listOf(10, 20, 20), progress.tanks.map { it.days })
        assertEquals(listOf("A", "B", "C"), progress.tanks.map { it.name })
        assertEquals(16.667, progress.mean, 0.001)
        assertEquals(Rank.SOLDIER, progress.rank)
        assertEquals(20, progress.daysSinceStart)
        assertEquals(1, progress.slipCount)
        assertEquals(10, progress.totalDaysLost)
        assertEquals(10.0, progress.averageDaysHeld ?: -1.0, 0.001)
        assertEquals(listOf(1, 0, 0), progress.tanks.map { it.slipCount })
        assertEquals(day(10), progress.tanks[0].lastSlipDate)
        assertEquals(null, progress.tanks[1].lastSlipDate)
    }

    @Test
    fun `per-tank standing follows undo and backdating`() {
        val state = result(
            listOf(
                setup(),
                slip("kept", day(10), 1, 1),
                slip("gone", day(20), 1, 2),
                undo("u", day(21), "gone", 3),
                slip("backdated", day(5), 1, 4),
            ),
            day(30),
        )
        val tanks = state.currentProgress().tanks
        // Tank 1 kept two slips (day 10 and the backdated day 5); the undone day-20 slip is gone.
        assertEquals(2, tanks[1].slipCount)
        assertEquals(day(10), tanks[1].lastSlipDate)
        assertEquals(20, tanks[1].days)
    }

    @Test
    fun `monthly reports group by month, newest first, with the running month flagged`() {
        // DAY0 is 2026-01-01; day(75) is mid-March 2026.
        val state = result(
            listOf(
                setup(),
                slip("jan", day(10), 0, 1),
                slip("feb1", day(40), 1, 2),
                slip("feb2", day(50), 1, 3),
                slip("mar", day(70), 2, 4),
            ),
            day(75),
        )
        val reports = state.monthlyReports()
        assertEquals(
            listOf(YearMonth.of(2026, 3), YearMonth.of(2026, 2), YearMonth.of(2026, 1)),
            reports.map { it.yearMonth },
        )
        val march = reports[0]
        assertTrue(march.isCurrentMonth)
        assertEquals(1, march.slipCount)
        assertEquals(70, march.totalDaysLost)
        assertEquals(70.0, march.averageDaysHeld, 0.001)
        assertEquals(1, march.tanksAffected)

        val february = reports[1]
        assertFalse(february.isCurrentMonth)
        assertEquals(2, february.slipCount)
        // Tank 1 held 40 days to its first February slip, then 10 more to the second.
        assertEquals(50, february.totalDaysLost)
        assertEquals(25.0, february.averageDaysHeld, 0.001)
        assertEquals(1, february.tanksAffected)
    }

    @Test
    fun `months without slips get no card and undone slips do not count`() {
        val state = result(
            listOf(
                setup(),
                slip("gone", day(10), 0, 1),
                undo("u", day(12), "gone", 2),
                slip("kept", day(45), 2, 3),
            ),
            day(50),
        )
        val reports = state.monthlyReports()
        assertEquals(listOf(YearMonth.of(2026, 2)), reports.map { it.yearMonth })
        assertEquals(1, reports.single().slipCount)
        assertEquals(1, state.currentProgress().slipCount)
    }

    @Test
    fun `a vessel with no slips has progress but no monthly cards`() {
        val state = result(listOf(setup()), day(9))
        assertTrue(state.monthlyReports().isEmpty())
        assertEquals(0, state.currentProgress().slipCount)
        assertEquals(0, state.currentProgress().totalDaysLost)
        assertEquals(null, state.currentProgress().averageDaysHeld)
        assertEquals(9, state.currentProgress().daysSinceStart)
    }
}
