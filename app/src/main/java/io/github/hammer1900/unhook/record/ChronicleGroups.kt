package io.github.hammer1900.unhook.record

/**
 * Groups derived slips for the Chronicle. A single slip is its own group; slips sharing a chain
 * id stay together and are ordered by chain index. Groups are newest-first by their latest
 * position in the replay-ordered list (which is `(localDate, seq, id)` ascending).
 */
fun chronicleGroups(slips: List<SlipRecord>): List<List<SlipRecord>> {
    val position = slips.withIndex().associate { it.value.id to it.index }
    val groups = linkedMapOf<String, MutableList<SlipRecord>>()
    for (slip in slips) {
        val key = slip.chainId?.let { "chain:$it" } ?: "slip:${slip.id}"
        groups.getOrPut(key) { mutableListOf() }.add(slip)
    }
    return groups.values
        .map { group ->
            group.sortedWith(compareBy({ it.chainIndex ?: Int.MAX_VALUE }, { it.id }))
        }
        .sortedByDescending { group ->
            group.maxOf { slip -> position[slip.id] ?: -1 }
        }
}
