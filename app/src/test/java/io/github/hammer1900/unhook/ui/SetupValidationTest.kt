package io.github.hammer1900.unhook.ui

import io.github.hammer1900.unhook.record.Mode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SetupValidationTest {
    @Suppress("LongParameterList")
    private fun canBegin(
        name: String = "Scrolling",
        mode: Mode = Mode.SPLIT,
        confirmed: Boolean = false,
        dateChosen: Boolean = true,
        timeChoiceMade: Boolean = true,
        tankNames: List<String> = listOf("Phone", "News"),
        timeError: String? = null,
    ): Boolean = canBeginSetup(name, mode, confirmed, dateChosen, timeChoiceMade, tankNames, timeError)

    @Test
    fun `every choice made in split begins`() {
        assertTrue(canBegin())
    }

    @Test
    fun `a tank without a name blocks begin`() {
        assertFalse(canBegin(tankNames = listOf("Phone", "")))
        assertFalse(canBegin(tankNames = listOf("Phone", "   ")))
        assertFalse(canBegin(tankNames = emptyList()))
    }

    @Test
    fun `an unchosen date blocks begin`() {
        assertFalse(canBegin(dateChosen = false))
    }

    @Test
    fun `an unchosen time blocks begin until any time choice is made`() {
        assertFalse(canBegin(timeChoiceMade = false))
        assertTrue(canBegin(timeChoiceMade = true))
    }

    @Test
    fun `together needs the cliff confirmation and no tank names`() {
        assertFalse(canBegin(mode = Mode.TOGETHER, confirmed = false, tankNames = emptyList()))
        assertTrue(canBegin(mode = Mode.TOGETHER, confirmed = true, tankNames = emptyList()))
    }

    @Test
    fun `a blank habit name or a future time blocks begin`() {
        assertFalse(canBegin(name = "  "))
        assertFalse(canBegin(timeError = "Time cannot be later than now."))
    }
}
