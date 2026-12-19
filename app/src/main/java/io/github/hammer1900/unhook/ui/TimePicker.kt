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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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

/** Rounds an optional time down to the 5-minute picker step. */
fun roundedTime(time: TimeOfDay?): TimeOfDay? =
    time?.let { TimeOfDay(it.hour, (it.minute / 5) * 5) }

@Suppress("LongMethod", "LongParameterList")
@Composable
fun OptionalTimeRow(
    time: TimeOfDay?,
    defaultTime: TimeOfDay,
    onChange: (TimeOfDay?) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Time (optional)",
    error: String? = null,
) {
    val palette = LocalUnhookPalette.current
    var open by remember { mutableStateOf(false) }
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
                    text = if (time == null) "No time" else formatTime(time),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (time == null) palette.muted else palette.text,
                )
            }
            if (time != null) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClickLabel = "Clear time") {
                            onChange(null)
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.muted,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClickLabel = "Set time") { open = true }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (time == null) "Add time" else "Change",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent,
                )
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
            initial = roundedTime(time) ?: roundedTime(defaultTime) ?: TimeOfDay(12, 0),
            onDismiss = { open = false },
            onSet = {
                onChange(it)
                open = false
            },
        )
    }
}

@Composable
private fun TimePickerDialog(
    initial: TimeOfDay,
    onDismiss: () -> Unit,
    onSet: (TimeOfDay) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    var hour by remember(initial.hour) { mutableIntStateOf(initial.hour) }
    var minute by remember(initial.minute) { mutableIntStateOf((initial.minute / 5) * 5) }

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
            Column {
                TimeStepRow(
                    label = "Hour",
                    value = "%02d".format(hour),
                    minusDescription = "Hour earlier",
                    plusDescription = "Hour later",
                    onMinus = { hour = (hour + 23) % 24 },
                    onPlus = { hour = (hour + 1) % 24 },
                )
                Spacer(Modifier.height(8.dp))
                TimeStepRow(
                    label = "Minute",
                    value = "%02d".format(minute),
                    minusDescription = "Five minutes earlier",
                    plusDescription = "Five minutes later",
                    onMinus = { minute = (minute + 55) % 60 },
                    onPlus = { minute = (minute + 5) % 60 },
                )
            }
        },
        confirmButton = {
            DialogAction(
                label = "Set",
                onClick = { onSet(TimeOfDay(hour, minute)) },
                emphasised = true,
            )
        },
        dismissButton = {
            DialogAction(label = "Cancel", onClick = onDismiss)
        },
    )
}

@Suppress("LongParameterList")
@Composable
private fun TimeStepRow(
    label: String,
    value: String,
    minusDescription: String,
    plusDescription: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    val palette = LocalUnhookPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = palette.text,
            modifier = Modifier.weight(1f),
        )
        TimeStepButton(label = "−", description = minusDescription, onClick = onMinus)
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = palette.text,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(44.dp),
        )
        TimeStepButton(label = "+", description = plusDescription, onClick = onPlus)
    }
}

@Composable
private fun TimeStepButton(label: String, description: String, onClick: () -> Unit) {
    val palette = LocalUnhookPalette.current
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = palette.text,
        )
    }
}
