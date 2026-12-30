package io.github.hammer1900.unhook.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.net.toUri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

internal const val DISCORD_INVITE_URL = "https://discord.gg/7UaEZS7xWD"
internal const val GITHUB_REPO_URL = "https://github.com/hammer1900/unhook"

/**
 * The feedback destination (owner-supplied 2026-12-25). It is passed only as the `mailto:`
 * intent target — visible in the mail app the user chooses — and is never rendered anywhere
 * in this app's interface, including failure notices.
 */
internal const val FEEDBACK_ADDRESS = "ali84908@gmail.com"

/**
 * About: the record's exits and the outside doors. Export and delete everything reuse the
 * existing dialogs; external rows open the browser, mail app or dialler and never need network
 * code here. Crisis resources were dropped by owner decision 2026-12-28.
 */
@Suppress("LongMethod")
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onExport: () -> Unit,
    onDeleteAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalUnhookPalette.current
    val context = LocalContext.current
    var notice by remember { mutableStateOf<String?>(null) }
    val version = remember(context) { appVersionName(context) }

    fun openFailed() {
        notice = "No app on this device could open that."
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
            ) {
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "Back",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accent,
                    )
                }
                Text(
                    text = "About",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.text,
                )
            }
            HorizontalDivider(color = palette.line)
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            SectionHeader("Record")
            AboutRow(
                label = "Export record",
                sublabel = "A plain copy of every vessel. Not a backup.",
                onClick = onExport,
            )
            AboutRow(
                label = "Delete everything",
                sublabel = "Removes every vessel from this device.",
                color = palette.rust,
                onClick = onDeleteAll,
            )

            Spacer(Modifier.height(20.dp))
            SectionHeader("Support")
            AboutRow(
                label = "Feedback",
                sublabel = "Opens an empty mail draft to the author.",
                onClick = { openMail(context, FEEDBACK_ADDRESS) { openFailed() } },
            )
            AboutRow(
                label = "Discord",
                sublabel = "Opens the Discord server in an external app or browser.",
                onClick = { openUrl(context, DISCORD_INVITE_URL) { openFailed() } },
            )
            AboutRow(
                label = "Star on GitHub",
                sublabel = "A star motivates the author and helps others find the app.",
                onClick = { openUrl(context, GITHUB_REPO_URL) { openFailed() } },
            )

            Spacer(Modifier.height(20.dp))
            SectionHeader("Privacy")
            Text(
                text = privacyText(feedbackShown = true),
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = palette.line)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "GPL-3.0-or-later",
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )
            if (version.isNotBlank()) {
                Text(
                    text = "Version $version",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    notice?.let { message ->
        UnhookDialog(
            onDismissRequest = { notice = null },
            containerColor = palette.surface,
            title = {
                Text(
                    text = "Couldn't open that",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.text,
                )
            },
            text = {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.muted,
                )
            },
            confirmButton = {
                DialogAction(label = "Close", onClick = { notice = null })
            },
        )
    }
}

private fun privacyText(feedbackShown: Boolean): String {
    val mailSentence = if (feedbackShown) {
        "If you tap Feedback, your mail app sends what you type. "
    } else {
        ""
    }
    return "Stored on this device. No account, no network code, no analytics. " +
        "Nothing leaves automatically. " +
        mailSentence +
        "If you tap Discord or GitHub, an external app or site opens. " +
        "Export copies the record to a file you choose."
}

@Composable
private fun SectionHeader(text: String) {
    val palette = LocalUnhookPalette.current
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = palette.muted,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}

@Composable
private fun AboutRow(
    label: String,
    sublabel: String,
    color: Color = LocalUnhookPalette.current.text,
    onClick: () -> Unit,
) {
    val palette = LocalUnhookPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium, color = color)
        Spacer(Modifier.height(2.dp))
        Text(text = sublabel, style = MaterialTheme.typography.bodyMedium, color = palette.muted)
    }
}

private fun openUrl(context: Context, url: String, onFailure: () -> Unit) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (expected: ActivityNotFoundException) {
        onFailure()
    }
}

private fun openMail(context: Context, address: String, onFailure: () -> Unit) {
    try {
        val intent = Intent(Intent.ACTION_SENDTO).setData("mailto:$address".toUri())
        context.startActivity(intent)
    } catch (expected: ActivityNotFoundException) {
        onFailure()
    }
}

@Suppress("DEPRECATION")
private fun appVersionName(context: Context): String = try {
    val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0L),
        )
    } else {
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    info.versionName.orEmpty()
} catch (expected: PackageManager.NameNotFoundException) {
    ""
}
