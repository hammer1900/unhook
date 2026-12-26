package io.github.hammer1900.unhook.record

import java.time.LocalDate

class ReplayException(message: String) : Exception(message)

/**
 * One slip, derived at its own date. [daysLost] is what the tank held when it was emptied, in
 * whole days. [heldMinutes] is the exact nominal duration of the same completed hold under the
 * existing time semantics; [heldTimed] is true only when both its anchors carried a time.
 * A slip on an already-dark tank is logged with [alreadyDark] and changes no rank.
 */
data class SlipRecord(
    val vesselId: String,
    val id: String,
    val date: LocalDate,
    val tankId: Int,
    val tankName: String,
    val daysLost: Int,
    val meanBefore: Double,
    val meanAfter: Double,
    val rankBefore: Rank,
    val rankAfter: Rank,
    val alreadyDark: Boolean,
    val ts: Long,
    val time: TimeOfDay? = null,
    val reason: String? = null,
    val chainId: String? = null,
    val chainIndex: Int? = null,
    val heldMinutes: Long = daysLost.toLong() * MINUTES_PER_DAY,
    val heldTimed: Boolean = false,
)

/** One vessel at one date. Everything here is derived from the log; nothing is stored. */
data class ReplayResult(
    val vesselId: String,
    val habitName: String,
    val mode: Mode,
    val setupDate: LocalDate,
    val today: LocalDate,
    val tanks: List<TankState>,
    val mean: Double,
    val rank: Rank,
    val fill: Double,
    val slips: List<SlipRecord>,
    val lastEventSeq: Long,
    val setupTime: TimeOfDay? = null,
)

/**
 * Pure replay. The same events, the same today and the same optional current time produce the
 * same vessels.
 *
 * Events are ordered by `(localDate, seq, id)`; time is payload only and never a sort key.
 * Duplicate ids are ignored after the first; the ordered list is grouped by `vesselId`. Each
 * vessel has exactly one setup. Undos are gathered as a set first, so a later `slipUndone`
 * removes an earlier slip entirely. The wall clock is never read.
 */
@Suppress("TooManyFunctions")
object Replay {
    fun deriveAll(
        rawEvents: List<Event>,
        today: LocalDate,
        now: TimeOfDay? = null,
    ): List<ReplayResult> {
        val events = rawEvents
            .sortedWith(compareBy({ it.localDate }, { it.seq }, { it.id }))
            .distinctBy { it.id }
        return events.groupBy { it.vesselId }
            .mapNotNull { (vesselId, group) -> deriveVessel(vesselId, group, today, now) }
            .sortedWith(compareBy({ it.setupDate }, { it.vesselId }))
    }

    /**
     * The confirmation preview: replay the existing log plus proposed slips in order, at the
     * chosen date/time. Returns the proposed slips' derived records. There is no second formula
     * for days lost or ranks; the preview is replay with the proposed events appended.
     */
    @Suppress("LongParameterList")
    fun previewSlips(
        rawEvents: List<Event>,
        vesselId: String,
        tankIds: List<Int>,
        date: LocalDate,
        time: TimeOfDay?,
        reason: String? = null,
    ): List<SlipRecord> {
        if (tankIds.isEmpty()) fail("A slip needs at least one tank.")
        if (tankIds.size != tankIds.toSet().size) fail("A slip cannot pick the same tank twice.")
        val events = rawEvents
            .sortedWith(compareBy({ it.localDate }, { it.seq }, { it.id }))
            .distinctBy { it.id }
        val setupEvent = events.firstOrNull {
            it.vesselId == vesselId && it.kind == EventKinds.SETUP
        } ?: fail("There is no vessel $vesselId.")
        val setup = setupEvent.data as? EventData.Setup
            ?: fail("The setup event has no setup payload.")
        val knownTanks = setup.tanks.map { it.id }.toSet()
        for (tankId in tankIds) {
            if (tankId !in knownTanks) fail("A slip names unknown tank $tankId.")
        }
        val startSeq = (events.maxOfOrNull { it.seq } ?: -1L) + 1L
        val chainId = if (tankIds.size > 1) "__unhook_preview_chain__" else null
        val proposedIds = tankIds.indices.map { "__unhook_preview_$it" }.toSet()
        val proposed = tankIds.mapIndexed { index, tankId ->
            Event(
                v = SCHEMA_VERSION,
                id = "__unhook_preview_$index",
                kind = EventKinds.SLIP,
                vesselId = vesselId,
                localDate = date,
                seq = startSeq + index,
                ts = 0,
                data = EventData.Slip(
                    tankId = tankId,
                    reason = reason,
                    time = time,
                    chainId = chainId,
                    chainIndex = if (chainId == null) null else index,
                ),
            )
        }
        val state = deriveAll(events + proposed, date, time)
            .firstOrNull { it.vesselId == vesselId }
            ?: fail("There is no vessel $vesselId.")
        return state.slips
            .filter { it.id in proposedIds }
            .sortedBy { it.chainIndex ?: 0 }
    }

    private fun deriveVessel(
        vesselId: String,
        events: List<Event>,
        today: LocalDate,
        now: TimeOfDay?,
    ): ReplayResult? {
        val setups = events.filter { it.kind == EventKinds.SETUP }
        if (setups.isEmpty()) {
            if (events.all { it.data == null }) return null
            fail("A known event belongs to a vessel with no setup.")
        }
        if (setups.size != 1) fail("Vessel $vesselId has ${setups.size} setups; exactly one is required.")
        val setupEvent = setups.single()
        val setup = setupEvent.data as? EventData.Setup
            ?: fail("The setup event has no setup payload.")
        validateSetup(setup)

        val setupIndex = events.indexOf(setupEvent)
        if (events.take(setupIndex).any { it.data != null }) {
            fail("An event precedes setup in vessel $vesselId.")
        }

        val habitName = currentHabitName(setup, events)
        val tanks = resolvedTanks(setup, habitName)
        val names = currentNames(tanks, events)
        val records = chronicle(events, setupEvent, tanks, names, vesselId)
        validateChains(records, tanks.size)
        return current(
            VesselSeed(setupEvent, habitName, tanks, names, records, events),
            today,
            now,
        )
    }

    private fun validateChains(slips: List<SlipRecord>, tankCount: Int) {
        for (slip in slips) {
            if ((slip.chainId == null) != (slip.chainIndex == null)) {
                fail("A slip needs both chainId and chainIndex.")
            }
            if (slip.chainIndex != null && slip.chainIndex < 0) {
                fail("A chain index cannot be negative.")
            }
        }
        val chains = slips.filter { it.chainId != null }.groupBy { it.chainId.orEmpty() }
        for ((chainId, group) in chains) {
            val indices = group.map { it.chainIndex ?: -1 }
            if (indices.size != indices.toSet().size) {
                fail("Chain $chainId repeats a chain index.")
            }
            if (group.map { it.tankId }.toSet().size != group.size) {
                fail("Chain $chainId repeats a tank.")
            }
            if (group.size > tankCount) fail("Chain $chainId has more slips than tanks.")
            if (group.map { it.date }.toSet().size > 1) {
                fail("Chain $chainId spans more than one date.")
            }
            if (group.map { it.time }.toSet().size > 1) {
                fail("Chain $chainId has more than one time.")
            }
            if (group.map { it.reason }.toSet().size > 1) {
                fail("Chain $chainId has more than one reason.")
            }
        }
    }

    private fun validateSetup(setup: EventData.Setup) {
        if (!setup.mode.accepts(setup.tanks.size)) {
            fail(
                "${setup.mode.name.lowercase()} needs ${setup.mode.minTanks}.." +
                    "${setup.mode.maxTanks} tanks; the setup has ${setup.tanks.size}.",
            )
        }
        val ids = setup.tanks.map { it.id }
        if (ids.size != ids.toSet().size) fail("The setup has duplicate tank ids.")
        val expected = (0 until setup.tanks.size).toSet()
        if (ids.toSet() != expected) fail("The setup tank ids must be $expected; found $ids.")
        if (setup.name.isNullOrBlank()) fail("The setup has no habit name.")
    }

    /**
     * The habit name is the latest valid rename, with the setup name as the fallback, so a file
     * written before renames existed still reads. Events arrive ordered by `(localDate, seq, id)`,
     * so the last rename wins.
     */
    private fun currentHabitName(setup: EventData.Setup, events: List<Event>): String {
        var name = setup.name?.trim()?.takeIf { it.isNotEmpty() } ?: FALLBACK_HABIT_NAME
        for (event in events) {
            if (event.kind != EventKinds.HABIT_RENAMED) continue
            val rename = event.data as? EventData.HabitRenamed
                ?: fail("The habit rename has no name.")
            name = rename.name.trim().takeIf { it.isNotEmpty() }
                ?: fail("A habit name cannot be blank.")
        }
        return name
    }

    private fun resolvedTanks(setup: EventData.Setup, habitName: String): List<TankDef> =
        setup.tanks.sortedBy { it.id }.map { tank ->
            val name = if (setup.mode == Mode.TOGETHER) {
                habitName
            } else {
                resolveTankName(tank.name, tank.id)
            }
            TankDef(tank.id, name)
        }

    private fun currentNames(tanks: List<TankDef>, events: List<Event>): Map<Int, String> {
        val names = tanks.associate { it.id to resolveTankName(it.name, it.id) }.toMutableMap()
        for (event in events) {
            if (event.kind != EventKinds.TANK_RENAMED) continue
            val rename = event.data as? EventData.TankRenamed
                ?: fail("The rename event has no rename payload.")
            if (rename.tankId !in names) {
                fail("The rename names unknown tank ${rename.tankId}.")
            }
            names[rename.tankId] = resolveTankName(rename.name, rename.tankId)
        }
        return names
    }

    @Suppress("LongMethod")
    private fun chronicle(
        events: List<Event>,
        setupEvent: Event,
        tanks: List<TankDef>,
        names: Map<Int, String>,
        vesselId: String,
    ): List<SlipRecord> {
        val undone = events
            .filter { it.kind == EventKinds.SLIP_UNDONE }
            .map { event ->
                (event.data as? EventData.SlipUndone)?.slipId
                    ?: fail("The undo event has no undo payload.")
            }
            .toSet()

        val slips = events
            .filter { it.kind == EventKinds.SLIP && it.id !in undone }
            .map { event ->
                val slip = event.data as? EventData.Slip
                    ?: fail("The slip event has no slip payload.")
                if (tanks.none { it.id == slip.tankId }) {
                    fail("A slip names unknown tank ${slip.tankId}.")
                }
                if (event.localDate < setupEvent.localDate) {
                    fail("A slip precedes setup.")
                }
                event to slip
            }

        val setup = setupEvent.data as? EventData.Setup
            ?: fail("The setup event has no setup payload.")
        val anchors = tanks.associate {
            it.id to Anchor(setupEvent.localDate, setup.time)
        }.toMutableMap()
        return slips.map { (event, slip) ->
            val asOf = Anchor(event.localDate, slip.time)
            val previousAnchor = anchors.getValue(slip.tankId)
            val before = tanks.associate { tank ->
                val anchor = anchors.getValue(tank.id)
                tank.id to daysBetween(anchor.date, anchor.time, asOf.date, asOf.time)
            }
            val meanBefore = meanOf(tanks.map { before.getValue(it.id) })
            val daysLost = before.getValue(slip.tankId)
            val completedMinutes = heldMinutes(
                previousAnchor.date,
                previousAnchor.time,
                asOf.date,
                asOf.time,
            )
            val completedTimed = previousAnchor.time != null && slip.time != null

            anchors[slip.tankId] = asOf

            val after = before.toMutableMap().apply { put(slip.tankId, 0) }
            val meanAfter = meanOf(tanks.map { after.getValue(it.id) })

            SlipRecord(
                vesselId = vesselId,
                id = event.id,
                date = event.localDate,
                tankId = slip.tankId,
                tankName = displayName(names, tanks, slip.tankId),
                daysLost = daysLost,
                meanBefore = meanBefore,
                meanAfter = meanAfter,
                rankBefore = Ladder.rankForMean(meanBefore),
                rankAfter = Ladder.rankForMean(meanAfter),
                alreadyDark = daysLost == 0,
                ts = event.ts,
                time = slip.time,
                reason = slip.reason,
                chainId = slip.chainId,
                chainIndex = slip.chainIndex,
                heldMinutes = completedMinutes,
                heldTimed = completedTimed,
            )
        }
    }

    private fun current(seed: VesselSeed, today: LocalDate, now: TimeOfDay?): ReplayResult {
        val setupEvent = seed.setupEvent
        val setup = setupEvent.data as EventData.Setup
        val tanks = seed.tanks
        val names = seed.names
        val records = seed.records
        val anchors = tanks.associate { it.id to Anchor(setupEvent.localDate, setup.time) }.toMutableMap()
        for (record in records) {
            anchors[record.tankId] = Anchor(record.date, record.time)
        }
        val cycles = tanks.associate { tank ->
            val anchor = anchors.getValue(tank.id)
            tank.id to dayCycle(anchor.date, anchor.time, today, now)
        }
        val mean = meanOf(tanks.map { cycles.getValue(it.id).days })
        val rank = Ladder.rankForMean(mean)
        return ReplayResult(
            vesselId = setupEvent.vesselId,
            habitName = seed.habitName,
            mode = setup.mode,
            setupDate = setupEvent.localDate,
            today = today,
            tanks = tanks.map {
                val cycle = cycles.getValue(it.id)
                TankState(it.id, names.getValue(it.id), cycle.days, cycle)
            },
            mean = mean,
            rank = rank,
            fill = Ladder.fill(mean, rank),
            slips = records,
            lastEventSeq = seed.events.maxOf { it.seq },
            setupTime = setup.time,
        )
    }

    private data class Anchor(val date: LocalDate, val time: TimeOfDay?)

    private data class VesselSeed(
        val setupEvent: Event,
        val habitName: String,
        val tanks: List<TankDef>,
        val names: Map<Int, String>,
        val records: List<SlipRecord>,
        val events: List<Event>,
    )

    private fun displayName(names: Map<Int, String>, tanks: List<TankDef>, id: Int): String {
        val name = names.getValue(id)
        val duplicate = tanks.count { names.getValue(it.id) == name } > 1
        return if (duplicate) "$name ${id + 1}" else name
    }

    private fun fail(message: String): Nothing = throw ReplayException(message)
}
