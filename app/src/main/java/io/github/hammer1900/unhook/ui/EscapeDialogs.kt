package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

/** Export is a raw copy of the record; say what it contains and what it is not. */
@Composable
fun ExportRecordDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = LocalUnhookPalette.current
    UnhookDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Export the record",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = "This is one plain file of every vessel, slip, time and reason. " +
                        "It is the record, not a backup: there is no import, so it cannot be " +
                        "restored into the app. Names, dates and reasons are readable by " +
                        "anyone who opens it.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.text,
                )
            }
        },
        confirmButton = {
            DialogAction(label = "Export", onClick = onConfirm, emphasised = true)
        },
        dismissButton = {
            DialogAction(label = "Cancel", onClick = onDismiss)
        },
    )
}

/** The global irreversible delete, reachable from read-only and corrupt notices. */
@Suppress("LongMethod")
@Composable
fun DeleteEverythingDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = LocalUnhookPalette.current
    var typed by remember { mutableStateOf("") }
    val canDelete = typed.trim() == "DELETE"

    UnhookDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Delete everything?",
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
                    text = "This removes every vessel, slip, name and reason from this device. " +
                        "There is no backup. An export is a raw copy, not a backup, and cannot " +
                        "be imported. This cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Type DELETE to confirm.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = typed,
                    onValueChange = { typed = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "DELETE",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.muted,
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.accent,
                        unfocusedBorderColor = palette.line,
                        cursorColor = palette.accent,
                        focusedTextColor = palette.text,
                        unfocusedTextColor = palette.text,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            DialogAction(
                label = "Delete everything",
                onClick = onConfirm,
                enabled = canDelete,
                destructive = true,
            )
        },
        dismissButton = {
            DialogAction(label = "Keep", onClick = onDismiss)
        },
    )
}
