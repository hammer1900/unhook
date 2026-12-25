package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.record.chronicleGroups
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

/** The summary: where each tank stands now. Tapping a tank opens its own history. */
@Suppress("LongMethod")
@Composable
fun ChronicleScreen(
    state: ReplayResult,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenTank: (Int) -> Unit = {},
) {
    val palette = LocalUnhookPalette.current
    val groups = remember(state.slips) { chronicleGroups(state.slips) }
    val start = formatDateWithTime(state.setupDate, state.setupTime)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        containerColor = palette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(
                Modifier
                    .background(palette.background)
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = "Back",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accent,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = state.habitName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.text,
                )
                Text(
                    text = "Chronicle",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
            }
            HorizontalDivider(color = palette.line)
        },
    ) { padding ->
        if (groups.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                CurrentProgressCard(state, onTankClick = onOpenTank)
                Spacer(Modifier.height(20.dp))
                Text(
                    text = "No slips recorded.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.text,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Started $start.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            }
        } else {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                CurrentProgressCard(state, onTankClick = onOpenTank)
            }
        }
    }
}

@Suppress("LongMethod")
@Composable
internal fun ChronicleEntry(
    slip: SlipRecord,
    isLast: Boolean,
    linkedWith: List<String> = emptyList(),
    rankText: String? = null,
) {
    val palette = LocalUnhookPalette.current
    val date = formatDateWithTime(slip.date, slip.time)
    val accent = if (slip.alreadyDark) palette.muted else palette.accent

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Column(
            modifier = Modifier.width(18.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 5.dp)
                    .size(7.dp)
                    .background(accent, CircleShape),
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .weight(1f)
                        .background(palette.line),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, bottom = 18.dp),
        ) {
            Text(
                text = date,
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Held ${slip.daysLost} " +
                    "${if (slip.daysLost == 1) "day" else "days"} before this slip",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
            if (linkedWith.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Linked with ${linkedWith.joinToString(", ")} · same evening",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            }
            Spacer(Modifier.height(4.dp))
            RankPill(
                text = rankText ?: if (slip.rankBefore == slip.rankAfter) {
                    "Rank held at ${slip.rankAfter.title}"
                } else {
                    "${slip.rankBefore.title} → ${slip.rankAfter.title}"
                },
                color = accent,
            )
            slip.reason?.takeIf { it.isNotBlank() }?.let { reason ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Reason: $reason",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RankPill(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = androidx.compose.ui.graphics.Color.Transparent,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
