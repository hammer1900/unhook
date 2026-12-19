package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import org.junit.Assert.assertEquals
import org.junit.Test

class ChronicleGroupsTest {
    private fun slip(
        id: String,
        tankId: Int,
        chainId: String? = null,
        chainIndex: Int? = null,
    ) = SlipRecord(
        vesselId = TestEvents.VESSEL,
        id = id,
        date = day(1),
        tankId = tankId,
        tankName = "T$tankId",
        daysLost = 1,
        meanBefore = 1.0,
        meanAfter = 1.0,
        rankBefore = Rank.PRISONER,
        rankAfter = Rank.PRISONER,
        alreadyDark = false,
        ts = 0,
        chainId = chainId,
        chainIndex = chainIndex,
    )

    @Test
    fun `single slips stay separate and come newest first`() {
        val slips = listOf(slip("a", 0), slip("b", 1), slip("c", 2))
        val groups = chronicleGroups(slips)
        assertEquals(listOf(listOf("c"), listOf("b"), listOf("a")), groups.map { g -> g.map { it.id } })
    }

    @Test
    fun `linked slips group by chain and order by chain index`() {
        val slips = listOf(
            slip("first", 0),
            slip("b", 1, chainId = "chain", chainIndex = 1),
            slip("a", 0, chainId = "chain", chainIndex = 0),
            slip("last", 2),
        )
        val groups = chronicleGroups(slips)
        assertEquals(
            listOf(listOf("last"), listOf("a", "b"), listOf("first")),
            groups.map { group -> group.map { it.id } },
        )
    }

    @Test
    fun `an undone chain slip leaves a gap and the chain stays grouped`() {
        val slips = listOf(
            slip("a", 0, chainId = "chain", chainIndex = 0),
            slip("c", 2, chainId = "chain", chainIndex = 2),
        )
        val groups = chronicleGroups(slips)
        assertEquals(listOf(listOf("a", "c")), groups.map { group -> group.map { it.id } })
    }
}
