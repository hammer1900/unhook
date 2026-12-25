package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.TimeOfDay
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** Display format for the stored optional local time. 24-hour, zero-padded. */
fun formatTime(time: TimeOfDay): String =
    String.format(Locale.getDefault(), "%02d:%02d", time.hour, time.minute)

fun formatDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

fun formatDateWithTime(date: LocalDate, time: TimeOfDay?): String =
    if (time == null) formatDate(date) else "${formatDate(date)} · ${formatTime(time)}"

/**
 * The optional time-of-day row. With [requireChoice] (Setup), "not chosen yet" is a real
 * state: the user must either pick a time or explicitly choose no time. Without it (slip
 * recording), no time is simply the standing choice.
 */
@Suppress("LongMethod", "LongParameterList")
@Composable
fun OptionalTimeRow(
    time: TimeOfDay?,
    defaultTime: TimeOfDay,
    onChange: (TimeOfDay?) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Time (optional)",
    error: String? = null,
    requireChoice: Boolean = false,
    choiceMade: Boolean = true,
    onChoiceMade: (Boolean) -> Unit = {},
) {
    val palette = LocalUnhookPalette.current
    var open by remember { mutableStateOf(false) }

    fun pickNoTime() {
        onChange(null)
        onChoiceMade(true)
    }

    val valueText = when {
        requireChoice && !choiceMade -> "Not chosen yet"
        time == null -> "No time"
        else -> formatTime(time)
    }
    val valueColor = if (time == null) palette.muted else palette.text

    Column(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.muted,
                )
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    color = valueColor,
                )
            }
            if (time != null) {
                TimeRowAction("Clear") { onChange(null) }
            }
            if (requireChoice && !choiceMade) {
                TimeRowAction("No time") { pickNoTime() }
            }
            TimeRowAction(if (time == null) pickerLabel(requireChoice, choiceMade) else "Change") {
                open = true
            }
        }
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.rust,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
    }

    if (open) {
        TimePickerDialog(
            initial = time ?: defaultTime,
            onDismiss = { open = false },
            onSet = {
                onChange(it)
                onChoiceMade(true)
                open = false
            },
        )
    }
}

private fun pickerLabel(requireChoice: Boolean, choiceMade: Boolean): String = when {
    requireChoice && !choiceMade -> "Choose"
    requireChoice -> "Choose"
    else -> "Add time"
}

@Composable
private fun TimeRowAction(label: String, onClick: () -> Unit) {
    val palette = LocalUnhookPalette.current
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (label == "Clear") palette.muted else palette.accent,
        )
    }
}

/** Typed time entry only (no dial picker, no mode toggle). Any minute is allowed. */
@Suppress("LongMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initial: TimeOfDay,
    onDismiss: () -> Unit,
    onSet: (TimeOfDay) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    val pickerState = rememberTimePickerState(
        initialHour = initial.hour,
        initialMinute = initial.minute,
        is24Hour = true,
    )
    val colors = TimePickerDefaults.colors(
        clockDialColor = palette.surface,
        selectorColor = palette.accent,
        clockDialSelectedContentColor = palette.background,
        clockDialUnselectedContentColor = palette.text,
        timeSelectorSelectedContainerColor = palette.accent,
        timeSelectorUnselectedContainerColor = palette.surface,
        timeSelectorSelectedContentColor = palette.background,
        timeSelectorUnselectedContentColor = palette.muted,
    )

    UnhookDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Set time",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimeInput(state = pickerState, colors = colors)
            }
        },
        confirmButton = {
            DialogAction(
                label = "Set",
                onClick = { onSet(TimeOfDay(pickerState.hour, pickerState.minute)) },
                emphasised = true,
            )
        },
        dismissButton = {
            DialogAction(label = "Cancel", onClick = onDismiss)
        },
    )
}
