package io.github.hammer1900.unhook.ui

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.CorruptLogException
import io.github.hammer1900.unhook.record.InvalidRecordException
import io.github.hammer1900.unhook.record.Mode
import io.github.hammer1900.unhook.record.RecordLoad
import io.github.hammer1900.unhook.record.RecordRepository
import io.github.hammer1900.unhook.record.ReadOnlyLogException
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.record.TimeOfDay
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.ui.theme.UnhookTheme
import java.io.IOException
import java.time.LocalDate
import java.time.LocalDateTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val SCREEN_HOME = "home"
private const val SCREEN_SETUP = "setup"
private const val SCREEN_CHRONICLE = "chronicle"
private const val SCREEN_TANK_HISTORY = "tankHistory"
private const val SCREEN_RENAME = "rename"
private const val SCREEN_ABOUT = "about"
private const val TAG = "unhook"

/**
 * The shell: one log, every vessel, one selected vessel, and the screens that are built. Dates
 * and wall-clock timestamps are read here, at the UI edge; the core never does.
 */
@Suppress("LongMethod", "CyclomaticComplexMethod", "TooGenericExceptionCaught")
@Composable
fun UnhookApp(repository: RecordRepository, refreshSignal: Int) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var screen by rememberSaveable { mutableStateOf(SCREEN_HOME) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTankId by rememberSaveable { mutableStateOf<Int?>(null) }
    var tankHistoryReturn by rememberSaveable { mutableStateOf(SCREEN_CHRONICLE) }
    val initialNow = remember { LocalDateTime.now() }
    var today by remember { mutableStateOf(initialNow.toLocalDate()) }
    var nowTime by remember { mutableStateOf(TimeOfDay(initialNow.hour, initialNow.minute)) }
    var load by remember { mutableStateOf<RecordLoad?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var overlay by remember { mutableStateOf<Overlay>(Overlay.None) }

    suspend fun reload() {
        val current = LocalDateTime.now()
        today = current.toLocalDate()
        nowTime = TimeOfDay(current.hour, current.minute)
        load = withContext(Dispatchers.IO) { repository.load(today, nowTime) }
    }

    fun write(block: suspend () -> Unit) {
        if (busy) return
        scope.launch {
            busy = true
            error = null
            try {
                block()
            } catch (e: Exception) {
                Log.w(TAG, "write failed: ${e.javaClass.simpleName}")
                error = writeError(e)
            } finally {
                busy = false
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null) {
            write {
                withContext(Dispatchers.IO) {
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: throw IOException("The selected file could not be opened.")
                    output.use { repository.exportTo(it) }
                }
            }
        }
    }

    fun begin(
        mode: Mode,
        name: String,
        tankNames: List<String?>,
        startDate: LocalDate,
        startTime: TimeOfDay?,
    ) {
        write {
            // No time chosen means "starts when I tap Begin": stamp the tap moment, not midnight.
            val tap = java.time.LocalDateTime.now()
            val tapTime = TimeOfDay(tap.hour, tap.minute)
            val anchorTime = startTime ?: tapTime
            val event = withContext(Dispatchers.IO) {
                repository.setup(
                    mode = mode,
                    habitName = name,
                    tankNames = tankNames,
                    date = startDate,
                    today = tap.toLocalDate(),
                    ts = System.currentTimeMillis(),
                    startTime = anchorTime,
                    now = tapTime,
                )
            }
            selectedId = event.vesselId
            screen = SCREEN_HOME
            reload()
        }
    }

    fun record(tankIds: List<Int>, date: LocalDate, time: TimeOfDay?, reason: String?) {
        val vessel = selectedVessel(load, selectedId) ?: return
        if (busy) return
        scope.launch {
            busy = true
            error = null
            try {
                val events = withContext(Dispatchers.IO) {
                    repository.slipMany(
                        vesselId = vessel.vesselId,
                        tankIds = tankIds,
                        date = date,
                        time = time,
                        reason = reason,
                        today = today,
                        now = nowTime,
                        ts = System.currentTimeMillis(),
                    )
                }
                reload()
                val state = (load as? RecordLoad.Ready)?.vessels
                    ?.firstOrNull { it.vesselId == vessel.vesselId }
                val ids = events.map { it.id }.toSet()
                val slips = state?.slips
                    ?.filter { it.id in ids }
                    ?.sortedBy { it.chainIndex ?: 0 }
                overlay = when {
                    state == null || slips.isNullOrEmpty() -> Overlay.None
                    slips.all { it.alreadyDark && it.heldMinutes == 0L } ->
                        Overlay.AlreadyDark(state, slips)
                    else -> Overlay.Fall(state, slips)
                }
            } catch (e: Exception) {
                Log.w(TAG, "record failed: ${e.javaClass.simpleName}")
                overlay = Overlay.None
                error = writeError(e)
            } finally {
                busy = false
            }
        }
    }

    fun renameSelected(vesselId: String, habitName: String, tankNames: Map<Int, String>) {
        write {
            withContext(Dispatchers.IO) {
                repository.renameVessel(
                    vesselId = vesselId,
                    habitName = habitName,
                    tankNames = tankNames,
                    date = today,
                    today = today,
                    ts = System.currentTimeMillis(),
                    now = nowTime,
                )
            }
            screen = SCREEN_HOME
            reload()
        }
    }

    fun deleteVessel(vesselId: String) {
        overlay = Overlay.None
        write {
            withContext(Dispatchers.IO) { repository.deleteVessel(vesselId) }
            selectedId = null
            screen = SCREEN_HOME
            reload()
        }
    }

    fun deleteAll() {
        overlay = Overlay.None
        write {
            withContext(Dispatchers.IO) { repository.deleteAll() }
            selectedId = null
            screen = SCREEN_HOME
            reload()
        }
    }

    LaunchedEffect(refreshSignal) {
        error = null
        reload()
        val ready = load as? RecordLoad.Ready ?: return@LaunchedEffect
        val chosen = ready.vessels.firstOrNull { it.vesselId == selectedId }
            ?: ready.vessels.maxByOrNull { it.lastEventSeq }
        if (chosen != null && chosen.vesselId != selectedId) selectedId = chosen.vesselId
    }

    // On Home/Chronicle with nothing open, re-derive at each minute boundary so the elapsed
    // clock under each day count climbs live (and the count ticks over at 24:00).
    LaunchedEffect(screen, overlay) {
        val onReadScreen = screen == SCREEN_HOME ||
            screen == SCREEN_CHRONICLE ||
            screen == SCREEN_TANK_HISTORY
        if (!onReadScreen || overlay != Overlay.None) return@LaunchedEffect
        while (true) {
            delay(millisUntilNextMinute(LocalDateTime.now()))
            if (!busy) reload()
        }
    }

    fun openTankHistory(from: String, tankId: Int) {
        tankHistoryReturn = from
        selectedTankId = tankId
        screen = SCREEN_TANK_HISTORY
    }

    val vessels = (load as? RecordLoad.Ready)?.vessels.orEmpty()
    val selected = selectedVessel(load, selectedId)
    val hasVessels = vessels.isNotEmpty()
    val actions = HomeActions(
        selectVessel = { selectedId = it },
        newVessel = { screen = SCREEN_SETUP },
        recordSlip = { overlay = Overlay.Choose },
        openChronicle = { screen = SCREEN_CHRONICLE },
        openTankHistory = { openTankHistory(SCREEN_HOME, it) },
        openAbout = { screen = SCREEN_ABOUT },
        renameVessel = { screen = SCREEN_RENAME },
        confirmDelete = { vesselId, label ->
            overlay = Overlay.ConfirmDelete(vesselId, label, vessels.size == 1)
        },
    )

    BackHandler(
        enabled = overlay != Overlay.None ||
            screen == SCREEN_CHRONICLE ||
            screen == SCREEN_TANK_HISTORY ||
            screen == SCREEN_RENAME ||
            screen == SCREEN_ABOUT ||
            (screen == SCREEN_SETUP && hasVessels),
    ) {
        when {
            overlay != Overlay.None -> overlay = Overlay.None
            screen == SCREEN_TANK_HISTORY -> screen = tankHistoryReturn
            else -> screen = SCREEN_HOME
        }
    }

    UnhookTheme {
        val palette = LocalUnhookPalette.current
        Box(Modifier.fillMaxSize().background(palette.background)) {
            if (screen == SCREEN_ABOUT) {
                AboutScreen(
                    onBack = { screen = SCREEN_HOME },
                    onExport = { overlay = Overlay.ExportRecord },
                    onDeleteAll = { overlay = Overlay.ConfirmDeleteAll },
                    modifier = Modifier.fillMaxSize(),
                )
            } else when (val current = load) {
                null -> LoadingNotice(Modifier.fillMaxSize())
                RecordLoad.Empty -> SetupScreen(
                    hasVessels = false,
                    busy = busy,
                    today = today,
                    nowTime = nowTime,
                    onBegin = ::begin,
                    onCancel = {},
                    modifier = Modifier.fillMaxSize(),
                )
                is RecordLoad.Ready -> when {
                    screen == SCREEN_SETUP -> SetupScreen(
                        hasVessels = current.vessels.isNotEmpty(),
                        busy = busy,
                        today = today,
                        nowTime = nowTime,
                        onBegin = ::begin,
                        onCancel = { screen = SCREEN_HOME },
                        modifier = Modifier.fillMaxSize(),
                    )
                    screen == SCREEN_RENAME && selected != null -> RenameScreen(
                        state = selected,
                        busy = busy,
                        onSave = { habitName, tankNames ->
                            renameSelected(selected.vesselId, habitName, tankNames)
                        },
                        onCancel = { screen = SCREEN_HOME },
                        modifier = Modifier.fillMaxSize(),
                    )
                    screen == SCREEN_TANK_HISTORY && selected != null && selectedTankId != null &&
                        selected.tanks.any { it.id == selectedTankId } -> TankHistoryScreen(
                        state = selected,
                        tankId = selectedTankId ?: 0,
                        onBack = { screen = tankHistoryReturn },
                        modifier = Modifier.fillMaxSize(),
                    )
                    screen == SCREEN_CHRONICLE && selected != null -> ChronicleScreen(
                        state = selected,
                        onBack = { screen = SCREEN_HOME },
                        modifier = Modifier.fillMaxSize(),
                        onOpenTank = { openTankHistory(SCREEN_CHRONICLE, it) },
                    )
                    selected != null -> HomeScreen(
                        state = selected,
                        vessels = current.vessels,
                        actions = actions,
                        modifier = Modifier.fillMaxSize(),
                    )
                    else -> LoadingNotice(Modifier.fillMaxSize())
                }
                is RecordLoad.ReadOnly -> ReadOnlyNotice(
                    schemaVersion = current.schemaVersion,
                    onExport = { overlay = Overlay.ExportRecord },
                    onAbout = { screen = SCREEN_ABOUT },
                    onDeleteAll = { overlay = Overlay.ConfirmDeleteAll },
                    modifier = Modifier.fillMaxSize(),
                )
                is RecordLoad.Corrupt -> CorruptNotice(
                    lineNumber = current.lineNumber,
                    onExport = { overlay = Overlay.ExportRecord },
                    onAbout = { screen = SCREEN_ABOUT },
                    onDeleteAll = { overlay = Overlay.ConfirmDeleteAll },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        when (val current = overlay) {
            Overlay.None -> Unit
            Overlay.Choose -> selected?.let { state ->
                RecordSlipDialog(
                    state = state,
                    events = (load as? RecordLoad.Ready)?.events.orEmpty(),
                    today = today,
                    nowTime = nowTime,
                    busy = busy,
                    onDismiss = { overlay = Overlay.None },
                    onRecord = ::record,
                )
            }
            is Overlay.Fall -> FallDialog(
                state = current.state,
                slips = current.slips,
                onDismiss = { overlay = Overlay.None },
            )
            is Overlay.AlreadyDark -> AlreadyDarkDialog(
                state = current.state,
                slips = current.slips,
                onDismiss = { overlay = Overlay.None },
            )
            is Overlay.ConfirmDelete -> DeleteVesselDialog(
                label = current.label,
                isLast = current.isLast,
                onDismiss = { overlay = Overlay.None },
                onConfirm = { deleteVessel(current.vesselId) },
            )
            Overlay.ConfirmDeleteAll -> DeleteEverythingDialog(
                onDismiss = { overlay = Overlay.None },
                onConfirm = { deleteAll() },
            )
            Overlay.ExportRecord -> ExportRecordDialog(
                onDismiss = { overlay = Overlay.None },
                onConfirm = {
                    overlay = Overlay.None
                    exportLauncher.launch("unhook-events.jsonl")
                },
            )
        }

        error?.let { message ->
            ErrorDialog(message = message, onDismiss = { error = null })
        }
    }
}

/** Milliseconds from [now] to the next whole minute, plus a small settle buffer. */
private fun millisUntilNextMinute(now: LocalDateTime): Long {
    val intoMinute = now.second * 1000L + now.nano / 1_000_000L
    return (60_000L - intoMinute).coerceAtLeast(1L) + 50L
}

private fun writeError(e: Exception): String = when (e) {
    is InvalidRecordException -> e.message ?: "The change was not saved."
    is ReadOnlyLogException -> e.message ?: "The record is read-only."
    is CorruptLogException -> "The record could not be read."
    else -> "The change was not saved."
}

private fun selectedVessel(load: RecordLoad?, selectedId: String?): ReplayResult? {
    val vessels = (load as? RecordLoad.Ready)?.vessels ?: return null
    return vessels.firstOrNull { it.vesselId == selectedId }
        ?: vessels.maxByOrNull { it.lastEventSeq }
}

@Composable
private fun ErrorDialog(message: String, onDismiss: () -> Unit) {
    val palette = LocalUnhookPalette.current
    UnhookDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                text = "Not saved",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.text,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            )
        },
        confirmButton = {
            DialogAction(label = "Close", onClick = onDismiss)
        },
    )
}

private sealed interface Overlay {
    data object None : Overlay

    data object Choose : Overlay

    data class Fall(val state: ReplayResult, val slips: List<SlipRecord>) : Overlay

    data class AlreadyDark(val state: ReplayResult, val slips: List<SlipRecord>) : Overlay

    data class ConfirmDelete(
        val vesselId: String,
        val label: String,
        val isLast: Boolean,
    ) : Overlay

    data object ConfirmDeleteAll : Overlay

    data object ExportRecord : Overlay
}
