package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import io.github.hammer1900.unhook.record.TestEvents.setup
import io.github.hammer1900.unhook.record.TestEvents.slip
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SlipPreviewTest {
    private fun preview(
        events: List<Event>,
        tankIds: List<Int>,
        date: java.time.LocalDate,
        time: TimeOfDay? = null,
        reason: String = "Test reason",
    ): List<SlipRecord> = Replay.previewSlips(events, TestEvents.VESSEL, tankIds, date, time, reason)

    @Test
    fun `emptying one of three equal tanks is one rank down`() {
        val events = listOf(setup())
        val p = preview(events, listOf(0), day(30)).single()

        assertEquals("A", p.tankName)
        assertEquals(30, p.daysLost)
        assertFalse(p.alreadyDark)
        assertEquals(Rank.KNIGHT, p.rankBefore)
        assertEquals(Rank.SQUIRE, p.rankAfter)
    }

    @Test
    fun `a dark tank changes nothing and says so`() {
        val events = listOf(setup(), slip("s", day(0), 0, 1))
        val p = preview(events, listOf(0), day(0)).single()

        assertTrue(p.alreadyDark)
        assertEquals(0, p.daysLost)
        assertEquals(p.rankBefore, p.rankAfter)
    }

    @Test
    fun `together is the cliff`() {
        val events = listOf(setup(mode = Mode.TOGETHER, names = listOf(null)))
        val p = preview(events, listOf(0), day(30)).single()

        assertEquals(Rank.KNIGHT, p.rankBefore)
        assertEquals(Rank.PRISONER, p.rankAfter)
    }

    @Test
    fun `an uneven tank previews the actual mean`() {
        val events = listOf(
            setup(),
            slip("b", day(20), 1, 1),
            slip("c", day(20), 2, 2),
        )
        // 30 / 10 / 10 at day 30, emptying the 30: 0 / 10 / 10.
        val p = preview(events, listOf(0), day(30)).single()

        assertEquals(30, p.daysLost)
        assertEquals(Rank.SOLDIER, p.rankBefore)
        assertEquals(Rank.PEASANT, p.rankAfter)
    }

    @Test
    fun `a backdated preview uses the chosen date not today`() {
        // A later slip exists on day 10; previewing tank 0 on day 3 must ignore it.
        val events = listOf(setup(), slip("later", day(10), 1, 1))
        val p = preview(events, listOf(0), day(3)).single()

        assertEquals(day(3), p.date)
        assertEquals(3, p.daysLost)
        assertEquals(Rank.PEASANT, p.rankBefore)
        assertEquals(Rank.PRISONER, p.rankAfter)
        assertEquals(3.0, p.meanBefore, 0.0)
        assertEquals(2.0, p.meanAfter, 0.0)
    }

    @Test
    fun `a backdated preview equals the record replay produces after writing`() {
        val events = listOf(setup(), slip("later", day(10), 1, 1))
        val p = preview(events, listOf(0), day(3)).single()
        val written = listOf(
            setup(),
            slip("later", day(10), 1, 1),
            slip("new", day(3), 0, 2, reason = "Test reason"),
        )
        val actual = Replay.deriveAll(written, day(12)).single()
            .slips.first { it.id == "new" }

        assertEquals(actual.daysLost, p.daysLost)
        assertEquals(actual.rankBefore, p.rankBefore)
        assertEquals(actual.rankAfter, p.rankAfter)
        assertEquals(actual.meanBefore, p.meanBefore, 0.0)
        assertEquals(actual.meanAfter, p.meanAfter, 0.0)
        assertEquals(actual.alreadyDark, p.alreadyDark)
        assertEquals(actual.heldMinutes, p.heldMinutes)
        assertEquals(actual.heldTimed, p.heldTimed)
    }

    @Test
    fun `a same day slip already recorded is applied before the preview`() {
        val events = listOf(setup(), slip("first", day(5), 0, 1))
        val p = preview(events, listOf(1), day(5)).single()

        assertEquals(0, events.last().localDate.compareTo(day(5)))
        assertEquals(5, p.daysLost)
        assertEquals(Rank.PEASANT, p.rankBefore)
        assertEquals(Rank.PRISONER, p.rankAfter)
    }

    @Test
    fun `timed preview uses elapsed spans only when both ends have a time`() {
        val timedSetup = listOf(setup(time = TimeOfDay(15, 0)))
        val onTime = preview(timedSetup, listOf(0), day(1), TimeOfDay(15, 0)).single()
        assertEquals(1, onTime.daysLost)
        assertEquals(MINUTES_PER_DAY.toLong(), onTime.heldMinutes)
        assertTrue(onTime.heldTimed)
        val early = preview(timedSetup, listOf(0), day(1), TimeOfDay(14, 59)).single()
        assertEquals(0, early.daysLost)
        assertEquals((MINUTES_PER_DAY - 1).toLong(), early.heldMinutes)
        assertTrue(early.heldTimed)
        // Day-only setup falls back to calendar days even when the slip has a time.
        val dayOnly = preview(listOf(setup()), listOf(0), day(1), TimeOfDay(0, 5)).single()
        assertEquals(1, dayOnly.daysLost)
        assertEquals(MINUTES_PER_DAY.toLong(), dayOnly.heldMinutes)
        assertFalse(dayOnly.heldTimed)
    }

    @Test
    fun `a next day short timed span can be already dark`() {
        val events = listOf(setup(time = TimeOfDay(23, 50)))
        val p = preview(events, listOf(0), day(1), TimeOfDay(0, 10)).single()

        assertEquals(0, p.daysLost)
        assertTrue(p.alreadyDark)
        assertEquals(Rank.PRISONER, p.rankBefore)
        assertTrue(p.heldTimed)
        assertEquals(20L, p.heldMinutes)
    }

    @Test
    fun `a preview may omit the reason and match a slip written without one`() {
        val events = listOf(setup())
        val preview = Replay.previewSlips(events, TestEvents.VESSEL, listOf(0), day(30), null, null)
            .single()
        val written = listOf(setup(), slip("new", day(30), 0, 1, reason = null))
        val actual = Replay.deriveAll(written, day(31)).single().slips.single()

        assertNull(preview.reason)
        assertNull(actual.reason)
        assertEquals(actual.daysLost, preview.daysLost)
        assertEquals(actual.rankBefore, preview.rankBefore)
        assertEquals(actual.rankAfter, preview.rankAfter)
    }

    @Test
    fun `a chain preview returns slips in order with steps applied`() {
        val events = listOf(setup())
        val p = preview(events, listOf(0, 1), day(30))

        assertEquals(listOf("A", "B"), p.map { it.tankName })
        assertEquals(listOf(0, 1), p.map { it.chainIndex })
        assertEquals(p.first().chainId, p.last().chainId)
        assertTrue(p.first().chainId != null)
        assertEquals(30, p[0].daysLost)
        assertEquals(30, p[1].daysLost)
        // 30/30/30 knight -> 0/30/30 squire -> 0/0/30 freeman? mean 10 = freeman.
        assertEquals(Rank.KNIGHT, p[0].rankBefore)
        assertEquals(Rank.SQUIRE, p[0].rankAfter)
        assertEquals(Rank.SQUIRE, p[1].rankBefore)
        assertEquals(Rank.FREEMAN, p[1].rankAfter)
    }
}
