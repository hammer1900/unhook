package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.Event
import io.github.hammer1900.unhook.record.MAX_REASON_CODE_POINTS
import io.github.hammer1900.unhook.record.Replay
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.record.TankState
import io.github.hammer1900.unhook.record.TimeOfDay
import io.github.hammer1900.unhook.record.isFutureTime
import io.github.hammer1900.unhook.record.isReasonWithinLimit
import io.github.hammer1900.unhook.record.normalizedReasonOrNull
import io.github.hammer1900.unhook.record.formatHeldDuration
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.vessel.formatDays
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private data class SlipDraft(
    val tankIds: List<Int>,
    val date: LocalDate,
    val time: TimeOfDay?,
    val reason: String,
)

/** Record a slip or a linked occasion: ordered tanks, date, optional time, then Yes/No. */
@Suppress("LongMethod", "LongParameterList")
@Composable
fun RecordSlipDialog(
    state: ReplayResult,
    events: List<Event>,
    today: LocalDate,
    nowTime: TimeOfDay?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onRecord: (tankIds: List<Int>, date: LocalDate, time: TimeOfDay?, reason: String?) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    var draft by remember(state.vesselId) {
        mutableStateOf(
            SlipDraft(
                tankIds = listOfNotNull(state.tanks.firstOrNull()?.id),
                date = today,
                time = null,
                reason = "",
            ),
        )
    }
    var confirming by remember { mutableStateOf(false) }
    var sent by remember { mutableStateOf(false) }

    val normalizedReason = normalizedReasonOrNull(draft.reason)
    val reasonInvalid = normalizedReason != null && !isReasonWithinLimit(normalizedReason)
    val validReason = normalizedReason?.takeIf { !reasonInvalid }
    val draftTime = draft.time
    val timeError = if (isFutureTime(draft.date, draftTime, today, nowTime)) {
        "Time cannot be later than now."
    } else {
        null
    }
    val canRecord = !busy && draft.tankIds.isNotEmpty() && !reasonInvalid && timeError == null

    if (confirming) {
        val previews = Replay.previewSlips(
            rawEvents = events,
            vesselId = state.vesselId,
            tankIds = draft.tankIds,
            date = draft.date,
            time = draft.time,
            reason = validReason,
        )
        ConfirmSlipDialog(
            habitName = state.habitName,
            previews = previews,
            date = draft.date,
            time = draft.time,
            reason = validReason,
            busy = busy,
            onNo = {
                if (!busy) confirming = false
            },
            onYes = {
                if (!sent) {
                    sent = true
                    onRecord(draft.tankIds, draft.date, draft.time, validReason)
                }
            },
        )
        return
    }

    UnhookDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (draft.tankIds.size > 1) "Record linked slips" else "Record a slip",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            SlipForm(
                state = state,
                draft = draft,
                today = today,
                nowTime = nowTime,
                timeError = timeError,
                reasonInvalid = reasonInvalid,
                onDraft = { draft = it },
            )
        },
        confirmButton = {
            DialogAction(
                label = if (draft.tankIds.size > 1) "Review linked slips" else "Record the slip",
                onClick = { confirming = true },
                enabled = canRecord,
                emphasised = true,
            )
        },
        dismissButton = {
            DialogAction(label = "Cancel", onClick = onDismiss)
        },
    )
}

/** The one thing the app asks before it writes: are you sure? Yes or No. */
@Suppress("LongMethod", "LongParameterList")
@Composable
private fun ConfirmSlipDialog(
    habitName: String,
    previews: List<SlipRecord>,
    date: LocalDate,
    time: TimeOfDay?,
    reason: String?,
    busy: Boolean,
    onNo: () -> Unit,
    onYes: () -> Unit,
) {
    val palette = LocalUnhookPalette.current
    val whenText = formatDateWithTime(date, time)
    UnhookDialog(
        onDismissRequest = { if (!busy) onNo() },
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Are you sure?",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                if (previews.size == 1) {
                    val preview = previews.single()
                    val empty = preview.alreadyDark && preview.heldMinutes == 0L
                    Text(
                        text = if (empty) {
                            "${preview.tankName} is already empty on $whenText. " +
                                "The slip is written and nothing changes."
                        } else {
                            "This empties ${preview.tankName}. It held " +
                                "${formatHeldDuration(preview.heldMinutes, preview.heldTimed)} on $whenText."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.text,
                    )
                    if (!empty) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (preview.rankBefore == preview.rankAfter) {
                                "Rank holds at ${preview.rankAfter.title}."
                            } else {
                                "Rank ${preview.rankBefore.title} → ${preview.rankAfter.title}."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.muted,
                        )
                    }
                } else {
                    Text(
                        text = "$habitName · ${previews.size} linked slips on $whenText.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.text,
                    )
                    Spacer(Modifier.height(8.dp))
                    previews.forEachIndexed { index, preview ->
                        val duration = formatHeldDuration(preview.heldMinutes, preview.heldTimed)
                        val step = if (preview.alreadyDark && preview.heldMinutes == 0L) {
                            "already empty · rank held at ${preview.rankAfter.title}"
                        } else if (preview.rankBefore == preview.rankAfter) {
                            "held $duration · rank holds at ${preview.rankAfter.title}"
                        } else {
                            "held $duration · ${preview.rankBefore.title} → ${preview.rankAfter.title}"
                        }
                        Text(
                            text = "${index + 1}. ${preview.tankName} · $step",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.text,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    val first = previews.first()
                    val last = previews.last()
                    Text(
                        text = if (first.rankBefore == last.rankAfter) {
                            "Overall rank holds at ${last.rankAfter.title}."
                        } else {
                            "Overall rank ${first.rankBefore.title} → ${last.rankAfter.title}."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                    )
                    Text(
                        text = "Average ${formatDays(first.meanBefore)} → " +
                            "${formatDays(last.meanAfter)} days.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                    )
                }
                reason?.takeIf { it.isNotBlank() }?.let { note ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Reason: $note",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                    )
                }
            }
        },
        confirmButton = {
            DialogAction(label = "Yes", onClick = onYes, enabled = !busy)
        },
        dismissButton = {
            DialogAction(label = "No", onClick = onNo, enabled = !busy, emphasised = true)
        },
    )
}

@Suppress("LongMethod", "LongParameterList")
@Composable
private fun SlipForm(
    state: ReplayResult,
    draft: SlipDraft,
    today: LocalDate,
    nowTime: TimeOfDay?,
    timeError: String?,
    reasonInvalid: Boolean,
    onDraft: (SlipDraft) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    val maxHeight = if (state.tanks.size <= 3) 560.dp else 380.dp
    Column(Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState())) {
        Text(
            text = state.habitName,
            style = MaterialTheme.typography.titleMedium,
            color = palette.text,
        )
        Text(
            text = if (state.tanks.size == 1) {
                "A slip empties the only tank."
            } else {
                "A slip empties one tank; the others keep their days. " +
                    "Pick several to link them in order."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
        Spacer(Modifier.height(12.dp))
        if (state.tanks.size > 1) {
            TankChooser(
                tanks = state.tanks,
                selectedIds = draft.tankIds,
                onSelect = { tankId ->
                    val next = if (tankId in draft.tankIds) {
                        draft.tankIds - tankId
                    } else {
                        draft.tankIds + tankId
                    }
                    onDraft(draft.copy(tankIds = next))
                },
                onMove = { tankId, delta ->
                    val index = draft.tankIds.indexOf(tankId)
                    val target = index + delta
                    if (index in draft.tankIds.indices && target in draft.tankIds.indices) {
                        val next = draft.tankIds.toMutableList()
                        val moved = next.removeAt(index)
                        next.add(target, moved)
                        onDraft(draft.copy(tankIds = next))
                    }
                },
            )
            Spacer(Modifier.height(10.dp))
        }
        DateStepper(
            date = draft.date,
            earliest = state.setupDate,
            latest = today,
            onChange = { onDraft(draft.copy(date = it)) },
        )
        Spacer(Modifier.height(6.dp))
        OptionalTimeRow(
            time = draft.time,
            defaultTime = nowTime ?: TimeOfDay(12, 0),
            onChange = { onDraft(draft.copy(time = it)) },
            error = timeError,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Reason",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        TextField(
            value = draft.reason,
            onValueChange = { value -> onDraft(draft.copy(reason = value)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = lineFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        val normalized = normalizedReasonOrNull(draft.reason)
        if (normalized != null) {
            val count = normalized.codePointCount(0, normalized.length)
            Text(
                text = "$count / $MAX_REASON_CODE_POINTS",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )
        }
        if (reasonInvalid) {
            Text(
                text = "Limit $MAX_REASON_CODE_POINTS code points. " +
                    "Emoji may count as more than one.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.text,
            )
        }
    }
}

@Composable
private fun TankChooser(
    tanks: List<TankState>,
    selectedIds: List<Int>,
    onSelect: (Int) -> Unit,
    onMove: (Int, Int) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    Column {
        tanks.forEach { tank ->
            val order = selectedIds.indexOf(tank.id)
            val selected = order >= 0
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = selected,
                            role = Role.Checkbox,
                            onValueChange = { onSelect(tank.id) },
                        )
                        .heightIn(min = 48.dp)
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = selected, onCheckedChange = null)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (selected) {
                                "${order + 1}. ${tank.displayName(tanks)}"
                            } else {
                                tank.displayName(tanks)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.text,
                        )
                        Text(
                            text = "${tank.days} ${if (tank.days == 1) "day" else "days"}" +
                                if (tank.days == 0) " · already dark" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.muted,
                        )
                    }
                }
                if (selected && selectedIds.size > 1) {
                    Row(Modifier.padding(start = 42.dp)) {
                        DialogAction(
                            label = "Move up",
                            onClick = { onMove(tank.id, -1) },
                            enabled = order > 0,
                        )
                        DialogAction(
                            label = "Move down",
                            onClick = { onMove(tank.id, 1) },
                            enabled = order < selectedIds.lastIndex,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateStepper(
    date: LocalDate,
    earliest: LocalDate,
    latest: LocalDate,
    onChange: (LocalDate) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    val formatted = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
    Column {
        Text(
            text = "Date",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            DayStepButton(
                label = "‹",
                description = "Previous day",
                enabled = date > earliest,
                onClick = { onChange(date.minusDays(1)) },
            )
            Text(
                text = formatted,
                style = MaterialTheme.typography.titleMedium,
                color = palette.text,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            DayStepButton(
                label = "›",
                description = "Next day",
                enabled = date < latest,
                onClick = { onChange(date.plusDays(1)) },
            )
        }
        if (date != latest) {
            DialogAction(label = "Today", onClick = { onChange(latest) })
        }
    }
}

@Composable
private fun DayStepButton(label: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    val palette = LocalUnhookPalette.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = description }
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = if (enabled) palette.text else palette.muted.copy(alpha = 0.4f),
        )
    }
}
