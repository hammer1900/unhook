package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

@Composable
fun LoadingNotice(modifier: Modifier = Modifier) {
    val palette = LocalUnhookPalette.current
    Box(modifier.fillMaxSize().background(palette.background))
}

@Composable
fun ReadOnlyNotice(
    schemaVersion: Int,
    onExport: () -> Unit,
    onAbout: () -> Unit,
    onDeleteAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NoticePage(
        eyebrow = "READ ONLY",
        title = "This record was written by a newer version of unhook.",
        body = "Recording is disabled so the vessel is never shown in part. " +
            "The record is unchanged. Update the app to record again. " +
            "This file is schema v$schemaVersion.",
        onExport = onExport,
        onAbout = onAbout,
        onDeleteAll = onDeleteAll,
        modifier = modifier,
    )
}

@Composable
fun CorruptNotice(
    lineNumber: Int,
    onExport: () -> Unit,
    onAbout: () -> Unit,
    onDeleteAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val line = if (lineNumber > 0) "Line $lineNumber could not be read." else "The record is unchanged."
    NoticePage(
        eyebrow = "UNREADABLE",
        title = "The record could not be read.",
        body = if (lineNumber > 0) "$line The record is unchanged." else line,
        onExport = onExport,
        onAbout = onAbout,
        onDeleteAll = onDeleteAll,
        modifier = modifier,
    )
}

@Suppress("LongParameterList")
@Composable
private fun NoticePage(
    eyebrow: String,
    title: String,
    body: String,
    onExport: () -> Unit,
    onAbout: () -> Unit,
    onDeleteAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalUnhookPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
    ) {
        Text(
            text = eyebrow,
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = palette.text,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.muted,
        )
        Spacer(Modifier.height(28.dp))
        PrimaryPill(
            label = "Export record",
            onClick = onExport,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            DialogAction(label = "About", onClick = onAbout)
        }
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            DialogAction(
                label = "Delete everything",
                onClick = onDeleteAll,
                destructive = true,
            )
        }
    }
}
