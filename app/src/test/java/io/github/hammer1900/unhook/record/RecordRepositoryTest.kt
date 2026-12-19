package io.github.hammer1900.unhook.record

import io.github.hammer1900.unhook.record.TestEvents.day
import java.io.ByteArrayOutputStream
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@Suppress("LargeClass")
class RecordRepositoryTest {
    @get:Rule
    val temp = TemporaryFolder()

    private lateinit var file: File
    private lateinit var log: EventLogFile
    private var counter = 0

    private fun repository(): RecordRepository {
        file = File(temp.root, "events.jsonl")
        log = EventLogFile(file)
        counter = 0
        return RecordRepository(log) { "id-${counter++}" }
    }

    private fun RecordRepository.ready(today: java.time.LocalDate = day(30)): List<ReplayResult> =
        (load(today) as RecordLoad.Ready).vessels

    private fun RecordRepository.one(today: java.time.LocalDate = day(30)): ReplayResult =
        ready(today).single()

    @Test
    fun `setup creates a vessel with a habit name and default tank names`() {
        val repo = repository()
        val event = repo.setup(
            mode = Mode.SPLIT,
            habitName = "  Mornings  ",
            tankNames = listOf("Work", " ", null),
            date = day(0),
            today = day(0),
            ts = 0,
        )
        val state = repo.one(day(5))
        assertEquals("Mornings", state.habitName)
        assertEquals(event.vesselId, state.vesselId)
        assertEquals(listOf("Work", "Tank 2", "Tank 3"), state.tanks.map { it.name })
    }

    @Test
    fun `setup appends a vessel and never replaces the existing ones`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.TOGETHER, "Evenings", listOf(null), day(0), day(0), 0)

        val vessels = repo.ready(day(1))
        assertEquals(2, vessels.size)
        assertEquals(setOf(first.vesselId, second.vesselId), vessels.map { it.vesselId }.toSet())
        assertEquals(2, file.readLines().size)
        assertTrue(file.readText().contains("Mornings"))
        assertTrue(file.readText().contains("Evenings"))
    }

    @Test
    fun `setup rejects a future date, a blank name and an invalid tank count`() {
        val repo = repository()
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(2), day(1), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, "   ", listOf("A", "B", "C"), day(0), day(0), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, "Habit", listOf("A"), day(0), day(0), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.SPLIT, "Habit", List(11) { "T$it" }, day(0), day(0), 0)
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.setup(Mode.TOGETHER, "Habit", listOf("A", "B", "C"), day(0), day(0), 0)
        }
    }

    @Test
    fun `setup accepts a past start date and anchors the days there`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(-30), day(0), 0)

        val vessel = repo.one(day(0))

        assertEquals(day(-30), vessel.setupDate)
        assertEquals(listOf(30, 30, 30), vessel.tanks.map { it.days })
    }

    @Test
    fun `two and ten tanks are accepted`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, "Two", listOf("A", "B"), day(0), day(0), 0)
        repo.setup(Mode.SPLIT, "Ten", List(10) { "T$it" }, day(0), day(0), 0)
        val vessels = repo.ready(day(0))
        assertEquals(listOf(2, 10), vessels.map { it.tanks.size })
    }

    @Test
    fun `a slip needs a vessel, follows setup, is not future and names a tank`() {
        val repo = repository()
        assertThrows(InvalidRecordException::class.java) {
            repo.slip("nope", 0, day(0), day(0), 0, reason = "test reason")
        }

        val state = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(5), day(5), 0)
        val vessel = state.vesselId
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 0, day(4), day(5), 0, reason = "test reason")
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 0, day(6), day(5), 0, reason = "test reason")
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 9, day(5), day(5), 0, reason = "test reason")
        }
    }

    @Test
    fun `together has one tank named by the habit`() {
        val repo = repository()
        val vessel = repo.setup(Mode.TOGETHER, "Solo", listOf(null), day(0), day(0), 0).vesselId
        val state = repo.one(day(1))
        assertEquals("Solo", state.tanks.single().name)
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 2, day(1), day(1), 0, reason = "test reason")
        }
        repo.slip(vessel, 0, day(1), day(1), 0, reason = "test reason")
        assertEquals(listOf(0), repo.one(day(1)).tanks.map { it.days })
        assertEquals(Rank.PRISONER, repo.one(day(1)).rank)
    }

    @Test
    fun `a double confirmed slip leaves one empty tank`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        repo.slip(vessel, 0, day(5), day(5), 0, reason = "test reason")
        repo.slip(vessel, 0, day(5), day(5), 0, reason = "test reason")
        assertEquals(0, repo.one(day(5)).tanks.first { it.id == 0 }.days)
    }

    @Test
    fun `undo is idempotent and removes the slip entirely`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val slip = repo.slip(vessel, 0, day(3), day(3), 0, reason = "test reason")
        assertTrue(repo.undo(vessel, slip.id, day(3), day(3), 0) != null)
        assertTrue(repo.one(day(3)).slips.isEmpty())
        assertNull(repo.undo(vessel, slip.id, day(3), day(3), 0))
        assertTrue(repo.one(day(3)).slips.isEmpty())
    }

    @Test
    fun `a rename never changes the rank`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val before = repo.one(day(10))
        repo.rename(vessel, 0, "Morning", day(5), day(10), 0)
        val after = repo.one(day(10))
        assertEquals("Morning", after.tanks.first { it.id == 0 }.name)
        assertEquals(before.rank, after.rank)
        assertEquals(before.tanks.map { it.days }, after.tanks.map { it.days })
        assertThrows(InvalidRecordException::class.java) {
            repo.rename(vessel, 9, "Nope", day(5), day(10), 0)
        }
    }

    @Test
    fun `delete everything leaves an empty log and the next load is setup`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        repo.slip(vessel, 0, day(1), day(1), 0, reason = "test reason")
        repo.deleteAll()
        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(2)))
    }

    @Test
    fun `a future schema is read only and delete still works`() {
        val repo = repository()
        val future = "{\"v\":4,\"id\":\"x\",\"kind\":\"slip\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"tankId\":0}}\n"
        file.writeText(future)
        val before = file.readBytes()

        assertEquals(RecordLoad.ReadOnly(4), repo.load(day(1)))
        assertThrows(ReadOnlyLogException::class.java) {
            repo.slip("v", 0, day(1), day(1), 0, reason = "test reason")
        }
        assertArrayEquals(before, file.readBytes())

        repo.deleteAll()
        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(1)))
    }

    @Test
    fun `export copies every vessel's bytes`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, "One", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.setup(Mode.TOGETHER, "Two", listOf(null), day(0), day(0), 0)
        val expected = file.readBytes()
        val output = ByteArrayOutputStream()
        repo.exportTo(output)
        assertArrayEquals(expected, output.toByteArray())
    }

    @Test
    fun `a log without setup or with a duplicated setup fails closed`() {
        val repo = repository()
        log.save(listOf(TestEvents.slip("a", day(1), 0, 1)))
        assertTrue(repo.load(day(2)) is RecordLoad.Corrupt)

        log.save(
            listOf(
                TestEvents.setup(id = "setup1", vesselId = "v1"),
                TestEvents.setup(id = "setup2", vesselId = "v1", seq = 1),
            ),
        )
        assertTrue(repo.load(day(2)) is RecordLoad.Corrupt)
    }

    @Test
    fun `an unknown-only file is corrupt and not a fresh setup`() {
        val repo = repository()
        val unknown = "{\"v\":2,\"id\":\"n\",\"kind\":\"note\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"text\":\"kept\"}}\n"
        file.writeText(unknown)
        assertTrue(repo.load(day(1)) is RecordLoad.Corrupt)
    }

    @Test
    fun `a malformed middle line reports its line number`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        repo.slip(vessel, 0, day(1), day(1), 0, reason = "test reason")
        val lines = file.readLines()
        file.writeText(lines.first() + "\n{not json}\n" + lines.drop(1).joinToString("\n") + "\n")
        val load = repo.load(day(1))
        assertTrue(load is RecordLoad.Corrupt)
        assertEquals(2, (load as RecordLoad.Corrupt).lineNumber)
    }

    @Test
    fun `deleteVessel removes one vessel and leaves the other untouched`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(first.vesselId, 0, day(1), day(1), 0, reason = "test reason")

        repo.deleteVessel(first.vesselId)

        val vessels = repo.ready(day(2))
        assertEquals(listOf(second.vesselId), vessels.map { it.vesselId })
        assertEquals(1, file.readLines().size)
        assertFalse(file.readText().contains("Mornings"))
        assertTrue(file.readText().contains("Evenings"))
    }

    @Test
    fun `deleting the last vessel empties the file and returns to setup`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Only", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(vessel.vesselId, 0, day(1), day(1), 1234, reason = "test reason")

        repo.deleteVessel(vessel.vesselId)

        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(2)))
        assertFalse(file.readText().contains("slipUndone"))
    }

    @Test
    fun `deleteVessel refuses a read-only future log without moving bytes`() {
        val repo = repository()
        val future = "{\"v\":4,\"id\":\"x\",\"kind\":\"slip\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"tankId\":0}}\n"
        file.writeText(future)
        val before = file.readBytes()

        assertThrows(ReadOnlyLogException::class.java) { repo.deleteVessel("v") }
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun `deleteVessel refuses a corrupt log without moving bytes`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.slip(vessel.vesselId, 0, day(1), day(1), 0, reason = "test reason")
        val lines = file.readLines()
        file.writeText(lines.first() + "\n{not json}\n" + lines.drop(1).joinToString("\n") + "\n")
        val before = file.readBytes()

        assertThrows(CorruptLogException::class.java) { repo.deleteVessel(vessel.vesselId) }
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun `deleteVessel refuses an id with no setup without moving bytes`() {
        val repo = repository()
        repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0)
        val before = file.readBytes()

        assertThrows(InvalidRecordException::class.java) { repo.deleteVessel("does-not-exist") }
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun `deleteVessel keeps unknown survivor lines byte for byte`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        val raw = "{\"v\":2,\"id\":\"keep\",\"kind\":\"note\",\"vesselId\":\"${second.vesselId}\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":99,\"ts\":0,\"data\":{\"text\":\"kept\"}}"
        file.appendText(raw + "\n")

        repo.deleteVessel(first.vesselId)

        assertTrue(file.readText().contains(raw))
        assertTrue(repo.load(day(1)) is RecordLoad.Ready)
    }

    @Test
    fun `deleteVessel drops a truncated tail while keeping the complete prefix`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        file.appendText("{\"v\":2,\"id\":\"partial\"")

        repo.deleteVessel(first.vesselId)

        assertFalse(file.readText().contains("{\"v\":2,\"id\":\"partial\""))
        assertEquals(listOf(second.vesselId), repo.ready(day(1)).map { it.vesselId })
    }

    @Test
    fun `a new setup after deleting the newest vessel gets a unique seq`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.deleteVessel(second.vesselId)

        val third = repo.setup(Mode.SPLIT, "Nights", listOf("A", "B", "C"), day(0), day(0), 0)

        assertEquals(1L, third.seq)
        assertEquals(listOf(first.vesselId, third.vesselId), repo.ready(day(1)).map { it.vesselId })
    }

    @Test
    fun `deleting one vessel keeps a backdated survivor's days`() {
        val repo = repository()
        val old = repo.setup(Mode.SPLIT, "Old", listOf("A", "B", "C"), day(-100), day(0), 0)
        val recent = repo.setup(Mode.SPLIT, "Recent", listOf("A", "B", "C"), day(0), day(0), 0)

        repo.deleteVessel(recent.vesselId)

        val survivor = repo.ready(day(0)).single()
        assertEquals(old.vesselId, survivor.vesselId)
        assertEquals(listOf(100, 100, 100), survivor.tanks.map { it.days })
        assertEquals(Rank.CHAMPION, survivor.rank)
    }

    @Test
    fun `deleting a vessel upgrades known v1 survivor lines and keeps an unknown one`() {
        val repo = repository()
        val modern = repo.setup(Mode.SPLIT, "Modern", listOf("A", "B", "C"), day(0), day(0), 0)
        val v1Setup = "{\"v\":1,\"id\":\"old-setup\",\"kind\":\"setup\"," +
            "\"vesselId\":\"legacy\",\"localDate\":\"2026-01-01\",\"seq\":1,\"ts\":0," +
            "\"data\":{\"mode\":\"SPLIT\",\"tanks\":[{\"id\":0,\"name\":\"A\"}," +
            "{\"id\":1},{\"id\":2}]}}"
        val v1Slip = "{\"v\":1,\"id\":\"old-slip\",\"kind\":\"slip\"," +
            "\"vesselId\":\"legacy\",\"localDate\":\"2026-01-11\",\"seq\":2,\"ts\":0," +
            "\"data\":{\"tankId\":0}}"
        val v1Note = "{\"v\":1,\"id\":\"old-note\",\"kind\":\"note\"," +
            "\"vesselId\":\"legacy\",\"localDate\":\"2026-01-12\",\"seq\":3,\"ts\":0," +
            "\"data\":{\"text\":\"kept\"}}"
        file.appendText(v1Setup + "\n" + v1Slip + "\n" + v1Note + "\n")

        repo.deleteVessel(modern.vesselId)

        val text = file.readText()
        assertTrue(text.contains("\"id\":\"old-setup\",\"kind\":\"setup\",\"vesselId\":\"legacy\","))
        assertTrue(text.contains("\"v\":3"))
        assertTrue(text.contains(v1Note))
        assertEquals(listOf("legacy"), repo.ready(day(20)).map { it.vesselId })
    }

    @Test
    fun `an unknown line survives a normal append byte for byte`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0)
        val unknown = "{\"v\":2,\"id\":\"future\",\"kind\":\"note\",\"vesselId\":\"" +
            vessel.vesselId + "\",\"localDate\":\"2026-01-02\",\"seq\":9,\"ts\":0," +
            "\"data\":{\"text\":\"kept\"}}"
        file.appendText(unknown + "\n")

        repo.slip(vessel.vesselId, 0, day(1), day(1), 0, reason = "test reason")

        assertTrue(file.readText().contains(unknown))
        assertEquals(1, repo.one(day(2)).slips.size)
    }

    @Test
    fun `setup with a start time anchors timed spans and refuses a future time`() {
        val repo = repository()
        val vessel = repo.setup(
            mode = Mode.SPLIT,
            habitName = "Timed",
            tankNames = listOf("A", "B", "C"),
            date = day(0),
            today = day(0),
            ts = 0,
            startTime = TimeOfDay(23, 50),
            now = TimeOfDay(23, 50),
        ).vesselId

        val early = (repo.load(day(1), TimeOfDay(0, 10)) as RecordLoad.Ready)
            .vessels.single()
        assertEquals(listOf(0, 0, 0), early.tanks.map { it.days })
        val later = (repo.load(day(1), TimeOfDay(23, 50)) as RecordLoad.Ready)
            .vessels.single()
        assertEquals(listOf(1, 1, 1), later.tanks.map { it.days })
        assertEquals("Timed", later.habitName)

        assertThrows(InvalidRecordException::class.java) {
            repo.setup(
                mode = Mode.SPLIT,
                habitName = "Future",
                tankNames = listOf("A", "B", "C"),
                date = day(0),
                today = day(0),
                ts = 0,
                startTime = TimeOfDay(12, 0),
                now = TimeOfDay(11, 59),
            )
        }
        // The refused setup must not have moved the bytes.
        assertEquals(vessel, (repo.load(day(1), TimeOfDay(23, 50)) as RecordLoad.Ready).vessels.single().vesselId)
    }

    @Test
    fun `a slip reason is optional, normalized when present and rejects overlong and future time`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val before = file.readBytes()

        assertThrows(InvalidRecordException::class.java) {
            repo.slip(vessel, 0, day(1), day(1), 0, reason = "x".repeat(121))
        }
        assertThrows(InvalidRecordException::class.java) {
            repo.slip(
                vesselId = vessel,
                tankId = 0,
                date = day(1),
                today = day(1),
                ts = 0,
                reason = "Late",
                time = TimeOfDay(12, 1),
                now = TimeOfDay(12, 0),
            )
        }
        assertArrayEquals(before, file.readBytes())

        val plain = repo.slip(vessel, 0, day(1), day(1), 0, reason = "   ")
        assertNull((plain.data as EventData.Slip).reason)
        assertFalse(file.readText().contains("\"reason\""))
        assertNull((repo.load(day(1)) as RecordLoad.Ready).vessels.single().slips.single().reason)

        val event = repo.slip(
            vesselId = vessel,
            tankId = 1,
            date = day(1),
            today = day(1),
            ts = 0,
            reason = "  late\n\nnight\t  ",
            time = TimeOfDay(12, 0),
            now = TimeOfDay(12, 0),
        )
        val data = event.data as EventData.Slip
        assertEquals("late night", data.reason)
        assertEquals(TimeOfDay(12, 0), data.time)
        assertTrue(file.readText().contains("\"reason\":\"late night\""))
        assertTrue(file.readText().contains("\"time\":{\"hour\":12,\"minute\":0}"))
        val state = (repo.load(day(1), TimeOfDay(12, 0)) as RecordLoad.Ready).vessels.single()
        assertEquals(2, state.slips.size)
        assertEquals("late night", state.slips.last().reason)
        assertEquals(TimeOfDay(12, 0), state.slips.last().time)
    }

    @Test
    fun `a linked slip batch writes all slips in one atomic save`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val events = repo.slipMany(
            vesselId = vessel,
            tankIds = listOf(2, 0, 1),
            date = day(5),
            time = TimeOfDay(14, 5),
            reason = "  same evening  ",
            today = day(5),
            now = TimeOfDay(14, 5),
            ts = 123,
        )

        assertEquals(3, events.size)
        assertEquals(listOf(1L, 2L, 3L), events.map { it.seq })
        val chainIds = events.map { (it.data as EventData.Slip).chainId }.toSet()
        assertEquals(1, chainIds.size)
        assertTrue(chainIds.single() != null)
        assertEquals(listOf(0, 1, 2), events.map { (it.data as EventData.Slip).chainIndex })
        assertEquals(listOf(2, 0, 1), events.map { (it.data as EventData.Slip).tankId })
        assertTrue(events.all { (it.data as EventData.Slip).reason == "same evening" })
        assertEquals(4, file.readLines().count { it.isNotBlank() })

        val state = (repo.load(day(5), TimeOfDay(14, 5)) as RecordLoad.Ready).vessels.single()
        assertEquals(events.map { it.id }, state.slips.map { it.id })
        assertEquals(listOf(0, 1, 2), state.slips.map { it.chainIndex })
        assertEquals(5, state.slips.first().daysLost)
    }

    @Test
    fun `a linked slip batch may omit the reason for every slip`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val events = repo.slipMany(
            vesselId = vessel,
            tankIds = listOf(0, 2),
            date = day(5),
            time = null,
            reason = "   ",
            today = day(5),
            now = TimeOfDay(14, 5),
            ts = 0,
        )

        assertEquals(2, events.size)
        assertTrue(events.all { (it.data as EventData.Slip).reason == null })
        assertFalse(file.readText().contains("\"reason\""))
        val state = (repo.load(day(5)) as RecordLoad.Ready).vessels.single()
        assertTrue(state.slips.all { it.reason == null })
        assertEquals(1, state.slips.map { it.chainId }.toSet().size)
    }

    @Test
    fun `a failed linked batch leaves the original file untouched`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val before = file.readBytes()
        val broken = RecordRepository(
            EventLogFile(file, openOutput = { throw java.io.IOException("disk full") }),
        )
        assertThrows(java.io.IOException::class.java) {
            broken.slipMany(
                vesselId = vessel,
                tankIds = listOf(0, 1),
                date = day(1),
                time = null,
                reason = "Same occasion",
                today = day(1),
                now = TimeOfDay(12, 0),
                ts = 0,
            )
        }
        assertArrayEquals(before, file.readBytes())
        assertEquals(1, repo.ready(day(1)).size)
        assertTrue((repo.load(day(1)) as RecordLoad.Ready).vessels.single().slips.isEmpty())
    }

    @Test
    fun `a chain cannot repeat a tank or use together mode`() {
        val repo = repository()
        val split = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        assertThrows(InvalidRecordException::class.java) {
            repo.slipMany(split, listOf(0, 0), day(1), null, "x", day(1), TimeOfDay(12, 0), 0)
        }
        val together = repo.setup(Mode.TOGETHER, "Solo", listOf(null), day(0), day(0), 0).vesselId
        assertThrows(InvalidRecordException::class.java) {
            repo.slipMany(together, listOf(0, 0), day(1), null, "x", day(1), TimeOfDay(12, 0), 0)
        }
        assertTrue(repo.slipMany(together, listOf(0), day(1), null, "x", day(1), TimeOfDay(12, 0), 0).isNotEmpty())
    }

    @Test
    fun `a backdated chain preview equals the post-write record replay`() {
        val repo = repository()
        val vessel = repo.setup(
            Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(12), 0,
            startTime = TimeOfDay(9, 0), now = TimeOfDay(12, 0),
        ).vesselId
        repo.slip(
            vesselId = vessel, tankId = 2, date = day(10), today = day(12), ts = 0,
            reason = "Later", time = TimeOfDay(10, 0), now = TimeOfDay(12, 0),
        )
        val preview = repo.previewSlips(
            vesselId = vessel,
            tankIds = listOf(0, 1),
            date = day(3),
            time = TimeOfDay(14, 0),
            today = day(12),
            now = TimeOfDay(12, 0),
        )
        val events = repo.slipMany(
            vesselId = vessel,
            tankIds = listOf(0, 1),
            date = day(3),
            time = TimeOfDay(14, 0),
            reason = "  Backdated\nchain  ",
            today = day(12),
            now = TimeOfDay(12, 0),
            ts = 0,
        )
        val state = (repo.load(day(12), TimeOfDay(12, 0)) as RecordLoad.Ready).vessels.single()
        val actual = state.slips.filter { it.id in events.map { e -> e.id } }
        assertEquals(2, preview.size)
        assertEquals(2, actual.size)
        for (index in preview.indices) {
            assertEquals(actual[index].daysLost, preview[index].daysLost)
            assertEquals(actual[index].rankBefore, preview[index].rankBefore)
            assertEquals(actual[index].rankAfter, preview[index].rankAfter)
            assertEquals(actual[index].meanBefore, preview[index].meanBefore, 0.0)
            assertEquals(actual[index].meanAfter, preview[index].meanAfter, 0.0)
            assertEquals(actual[index].alreadyDark, preview[index].alreadyDark)
        }
        assertEquals("Backdated chain", actual.first().reason)
        assertEquals(day(3), actual.first().date)
        assertEquals(TimeOfDay(14, 0), actual.first().time)
    }

    @Test
    fun `v2 lines migrate on the next save and old slips keep an absent reason`() {
        val repo = repository()
        val v2Setup = "{\"v\":2,\"id\":\"setup-old\",\"kind\":\"setup\",\"vesselId\":\"old\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"mode\":\"SPLIT\"," +
            "\"name\":\"Old\",\"tanks\":[{\"id\":0,\"name\":\"A\"},{\"id\":1,\"name\":\"B\"}," +
            "{\"id\":2,\"name\":\"C\"}]}}"
        val v2Slip = "{\"v\":2,\"id\":\"slip-old\",\"kind\":\"slip\",\"vesselId\":\"old\"," +
            "\"localDate\":\"2026-01-04\",\"seq\":1,\"ts\":0,\"data\":{\"tankId\":0}}"
        file.writeText("$v2Setup\n$v2Slip\n")
        val loaded = (repo.load(day(5)) as RecordLoad.Ready).vessels.single()
        assertNull(loaded.slips.single().reason)
        assertNull(loaded.slips.single().time)

        repo.slip("old", 1, day(5), day(5), 0, reason = "New slip")
        val text = file.readText()
        val lines = text.lines().filter { it.isNotBlank() }
        assertEquals(3, lines.size)
        assertTrue(lines.all { it.contains("\"v\":3") })
        assertTrue(lines[2].contains("\"reason\":\"New slip\""))
        assertTrue(lines[1].contains("\"id\":\"slip-old\""))
        assertFalse(lines[1].contains("\"reason\""))
        val state = (repo.load(day(5)) as RecordLoad.Ready).vessels.single()
        assertEquals(2, state.slips.size)
        assertNull(state.slips.first().reason)
        assertEquals("New slip", state.slips.last().reason)
    }

    @Test
    fun `a corrupt log is never written and can still export or delete all`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Habit", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        repo.slip(vessel, 0, day(1), day(1), 0, reason = "Test reason")
        val lines = file.readLines()
        file.writeText(lines.first() + "\n{not json}\n" + lines.drop(1).joinToString("\n") + "\n")
        val before = file.readBytes()

        val load = repo.load(day(2))
        assertTrue(load is RecordLoad.Corrupt)
        assertArrayEquals(before, file.readBytes())
        assertThrows(CorruptLogException::class.java) {
            repo.slip(vessel, 1, day(2), day(2), 0, reason = "Never")
        }
        assertArrayEquals(before, file.readBytes())

        val output = ByteArrayOutputStream()
        repo.exportTo(output)
        assertArrayEquals(before, output.toByteArray())

        repo.deleteAll()
        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(2)))
    }

    @Test
    fun `a habit rename appends one event and moves nothing`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val before = repo.one(day(10))
        val events = repo.renameVessel(vessel, "Evenings", emptyMap(), day(5), day(10), 0)

        assertEquals(1, events.size)
        assertEquals(EventKinds.HABIT_RENAMED, events.single().kind)
        val after = repo.one(day(10))
        assertEquals("Evenings", after.habitName)
        assertEquals(before.rank, after.rank)
        assertEquals(before.tanks.map { it.days }, after.tanks.map { it.days })
    }

    @Test
    fun `a rename with no change appends nothing`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0).vesselId
        val before = file.length()

        assertTrue(repo.renameVessel(vessel, "Mornings", mapOf(0 to "A"), day(5), day(10), 0).isEmpty())
        assertEquals(before, file.length())
    }

    @Test
    fun `renaming the habit and a tank in one save keeps seq order`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0).vesselId

        val events = repo.renameVessel(vessel, "Evenings", mapOf(1 to "Nights"), day(5), day(10), 0)

        assertEquals(
            listOf(EventKinds.HABIT_RENAMED, EventKinds.TANK_RENAMED),
            events.map { it.kind },
        )
        assertEquals(listOf(1L, 2L), events.map { it.seq })
        val after = repo.one(day(10))
        assertEquals("Evenings", after.habitName)
        assertEquals(listOf("A", "Nights", "C"), after.tanks.map { it.name })
    }

    @Test
    fun `a blank tank rename falls back to the default and still loads`() {
        val repo = repository()
        val vessel = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0).vesselId

        repo.rename(vessel, 1, "   ", day(5), day(10), 0)

        val after = repo.one(day(10))
        assertEquals("Tank 2", after.tanks.first { it.id == 1 }.name)
    }

    @Test
    fun `a habit rename on a read-only log is refused before bytes move`() {
        val repo = repository()
        val future = "{\"v\":4,\"id\":\"x\",\"kind\":\"slip\",\"vesselId\":\"v\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":0,\"ts\":0,\"data\":{\"tankId\":0}}\n"
        file.writeText(future)
        val before = file.readBytes()

        assertThrows(ReadOnlyLogException::class.java) {
            repo.renameVessel("v", "Evenings", emptyMap(), day(1), day(1), 0)
        }
        assertArrayEquals(before, file.readBytes())
    }

    @Test
    fun `deleteVessel keeps a survivor's habit rename`() {
        val repo = repository()
        val first = repo.setup(Mode.SPLIT, "Mornings", listOf("A", "B", "C"), day(0), day(0), 0)
        val second = repo.setup(Mode.SPLIT, "Evenings", listOf("A", "B", "C"), day(0), day(0), 0)
        repo.renameVessel(second.vesselId, "Nights", emptyMap(), day(1), day(2), 0)

        repo.deleteVessel(first.vesselId)

        assertEquals(listOf("Nights"), repo.ready(day(3)).map { it.habitName })
    }

    @Test
    fun `deleting the last vessel with an orphan unknown line empties the file`() {
        val repo = repository()
        val only = repo.setup(Mode.SPLIT, "Only", listOf("A", "B", "C"), day(0), day(0), 0)
        val raw = "{\"v\":2,\"id\":\"orphan\",\"kind\":\"note\",\"vesselId\":\"other\"," +
            "\"localDate\":\"2026-01-01\",\"seq\":99,\"ts\":0,\"data\":{\"text\":\"kept\"}}"
        file.appendText(raw + "\n")

        repo.deleteVessel(only.vesselId)

        assertEquals(0L, file.length())
        assertEquals(RecordLoad.Empty, repo.load(day(1)))
    }

}
