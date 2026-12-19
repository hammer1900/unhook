package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.vessel.formatDays
import io.github.hammer1900.unhook.vessel.toVesselView

/** The fall: the loss as the title, the held days, the new rank and the vessel now. */
@Composable
fun FallDialog(
    state: ReplayResult,
    slip: SlipRecord,
    onDismiss: () -> Unit,
) {
    FallDialog(state, listOf(slip), onDismiss)
}

@Suppress("LongMethod")
@Composable
fun FallDialog(
    state: ReplayResult,
    slips: List<SlipRecord>,
    onDismiss: () -> Unit,
) {
    val palette = LocalUnhookPalette.current

    UnhookDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = fallTitle(slips),
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = { FallContent(state = state, slips = slips) },
        confirmButton = {
            DialogAction(label = "Done", onClick = onDismiss)
        },
    )
}

@Suppress("LongMethod")
@Composable
private fun FallContent(state: ReplayResult, slips: List<SlipRecord>) {
    val palette = LocalUnhookPalette.current
    val first = slips.first()
    val last = slips.last()
    val whenText = formatDateWithTime(first.date, first.time)

    Column(Modifier.heightIn(max = 500.dp).verticalScroll(rememberScrollState())) {
        Text(
            text = if (slips.size > 1) "Linked slips recorded." else "Slip recorded.",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (slips.size > 1) {
                "${state.habitName} · ${slips.size} linked slips"
            } else {
                "${state.habitName} · ${first.tankName}"
            },
            style = MaterialTheme.typography.titleMedium,
            color = palette.text,
        )
        Spacer(Modifier.height(6.dp))
        if (slips.size == 1) {
            val slip = first
            Text(
                text = buildAnnotatedString {
                    append("Held ")
                    withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                        append(slip.daysLost.toString())
                    }
                    append(if (slip.daysLost == 1) " day on $whenText." else " days on $whenText.")
                },
                style = MaterialTheme.typography.bodyLarge,
                color = palette.text,
            )
        } else {
            Text(
                text = whenText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
            Spacer(Modifier.height(6.dp))
            slips.forEachIndexed { index, slip ->
                val line = buildAnnotatedString {
                    append("${index + 1}. ${slip.tankName} · ")
                    if (slip.alreadyDark) {
                        append("already empty · rank held at ${slip.rankAfter.title}")
                    } else {
                        append("held ")
                        withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                            append(slip.daysLost.toString())
                        }
                        append(if (slip.daysLost == 1) " day · " else " days · ")
                        append(
                            if (slip.rankBefore == slip.rankAfter) {
                                "rank held at ${slip.rankAfter.title}"
                            } else {
                                "${slip.rankBefore.title} → ${slip.rankAfter.title}"
                            },
                        )
                    }
                }
                Text(
                    text = line,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.text,
                )
            }
        }
        first.reason?.takeIf { it.isNotBlank() }?.let { reason ->
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Reason: $reason",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Before ${formatDays(first.meanBefore)} days · ${first.rankBefore.title}.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
        Text(
            text = "Now ${formatDays(last.meanAfter)} days · ${last.rankAfter.title}.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
        if (first.rankBefore == last.rankAfter) {
            Text(
                text = "The rank held.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
        if (state.tanks.size == 1) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "The vessel is dark. It held all of it.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = palette.line)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "The vessel now",
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(palette.shelf)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Vessel(
                view = state.toVesselView(),
                modifier = Modifier.fillMaxWidth().height(110.dp),
                showLabels = false,
            )
        }
    }
}

private fun fallTitle(slips: List<SlipRecord>): String {
    val before = slips.first().rankBefore
    val after = slips.last().rankAfter
    return if (before == after) after.title else "${before.title} → ${after.title}"
}

/** The quiet confirmation for a slip on an already-dark tank. No fall screen. */
@Composable
fun AlreadyDarkDialog(state: ReplayResult, slip: SlipRecord, onDismiss: () -> Unit) {
    AlreadyDarkDialog(state, listOf(slip), onDismiss)
}

@Composable
fun AlreadyDarkDialog(state: ReplayResult, slips: List<SlipRecord>, onDismiss: () -> Unit) {
    val palette = LocalUnhookPalette.current
    val first = slips.first()
    val last = slips.last()
    val whenText = formatDateWithTime(first.date, first.time)
    val body = if (slips.size == 1) {
        "${state.habitName} · ${first.tankName} was already dark on $whenText. " +
            "The slip is recorded; the rank held at ${last.rankAfter.title}."
    } else {
        "All ${slips.size} selected tanks were already dark on $whenText. " +
            "The slips are recorded; the rank held at ${last.rankAfter.title}."
    }
    UnhookDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Already dark",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.text,
                )
                first.reason?.takeIf { it.isNotBlank() }?.let { reason ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Reason: $reason",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                    )
                }
            }
        },
        confirmButton = {
            DialogAction(label = "Done", onClick = onDismiss)
        },
    )
}
