package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.unhook.record.CompletedHold
import io.github.hammer1900.unhook.record.Rank
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.record.TankHistorySummary
import io.github.hammer1900.unhook.record.chronicleGroups
import io.github.hammer1900.unhook.record.formatHeldDuration
import io.github.hammer1900.unhook.record.tankHistory
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import io.github.hammer1900.unhook.ui.theme.UnhookPalette

/**
 * One tank's life: the current open hold, a quiet history summary with its longest hold, and a
 * continuous timeline of every completed hold back to the start. Completed holds are historical
 * facts, never failures; a slip is a boundary, not an erasure.
 */
@Suppress("LongMethod")
@Composable
fun TankHistoryScreen(
    state: ReplayResult,
    tankId: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalUnhookPalette.current
    val tank = state.tanks.firstOrNull { it.id == tankId } ?: run {
        Column(modifier.fillMaxSize().background(palette.background)) {
            Text("Tank not found.")
        }
        return
    }
    val history = remember(state, tankId) { state.tankHistory(tankId) }
    val chainsById = remember(state.slips) {
        chronicleGroups(state.slips)
            .filter { it.first().chainId != null }
            .associateBy { it.first().chainId.orEmpty() }
    }
    val completedNewestFirst = remember(history) { history.completedHolds.asReversed() }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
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
                    text = tank.displayName(state.tanks),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.text,
                )
                if (tank.displayName(state.tanks) != state.habitName) {
                    Text(
                        text = state.habitName,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted,
                    )
                }
            }
            HorizontalDivider(color = palette.line)
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        ) {
            item(key = "current-hold-card") {
                CurrentHoldCard(history)
            }
            item(key = "history-summary-card") {
                Spacer(Modifier.height(12.dp))
                HistorySummaryCard(state, history)
            }
            item(key = "history-heading") {
                Spacer(Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Hold history",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.text,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Newest first",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted,
                    )
                }
            }
            item(key = "timeline-current") {
                TimelineRow(
                    node = RailNode.OPEN,
                    isFirst = true,
                    isLast = false,
                ) {
                    Text(
                        text = "Current hold",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accent,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${formatHeldDuration(history.currentHoldMinutes, history.currentHoldTimed)} held",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.text,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Started " +
                            "${formatDateWithTime(history.currentHoldStart, history.currentHoldStartTime)}" +
                            " · Ongoing",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.muted,
                    )
                }
            }
            items(
                items = completedNewestFirst,
                key = { it.slip.id },
            ) { hold ->
                val chain = hold.slip.chainId?.let { chainsById[it] }.orEmpty()
                val linkedWith = chain
                    .filter { it.tankId != hold.slip.tankId }
                    .map { it.tankName }
                TimelineRow(
                    node = RailNode.SLIP,
                    isFirst = false,
                    isLast = false,
                ) {
                    CompletedHoldContent(hold, linkedWith)
                }
            }
            item(key = "timeline-start") {
                TimelineRow(
                    node = RailNode.START,
                    isFirst = false,
                    isLast = true,
                ) {
                    StartContent(state, history)
                }
            }
        }
    }
}

@Composable
private fun CurrentHoldCard(history: TankHistorySummary) {
    val palette = LocalUnhookPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Currently holding",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Ongoing",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .border(1.dp, palette.accent, CircleShape),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = formatHeldDuration(history.currentHoldMinutes, history.currentHoldTimed),
                style = MaterialTheme.typography.displayMedium,
                color = palette.text,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Since ${formatDateWithTime(history.currentHoldStart, history.currentHoldStartTime)}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun HistorySummaryCard(state: ReplayResult, history: TankHistorySummary) {
    val palette = LocalUnhookPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "History",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.text,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Started ${formatDate(state.setupDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Held previously",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.muted,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = formatHeldDuration(history.heldPreviouslyMinutes, history.heldPreviouslyTimed),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.text,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.width(132.dp)) {
                    SummaryStatLine("Completed holds", history.completedHolds.size.toString())
                    Spacer(Modifier.height(4.dp))
                    SummaryStatLine("Slips recorded", history.slipCount.toString())
                }
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = palette.line)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Longest hold",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = palette.text,
                    modifier = Modifier.weight(1f).padding(top = 2.dp),
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatHeldDuration(history.longestHoldMinutes, history.longestHoldTimed),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.text,
                        textAlign = TextAlign.End,
                    )
                    Spacer(Modifier.height(2.dp))
                    val meta = if (history.longestHoldIsCurrent) {
                        "Current hold"
                    } else {
                        "Ended ${formatDate(history.longestHoldEnded ?: state.setupDate)}"
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (history.longestHoldIsCurrent) palette.accent else palette.muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryStatLine(label: String, value: String) {
    val palette = LocalUnhookPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.muted,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = palette.text,
        )
    }
}

@Composable
private fun CompletedHoldContent(hold: CompletedHold, linkedWith: List<String>) {
    val palette = LocalUnhookPalette.current
    val slip = hold.slip
    Text(
        text = "Held ${formatHeldDuration(hold.minutes, hold.timed)}",
        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, lineHeight = 24.sp),
        color = palette.text,
    )
    Spacer(Modifier.height(2.dp))
    Text(
        text = "Slip recorded · ${formatDateWithTime(slip.date, slip.time)}",
        style = MaterialTheme.typography.bodyMedium,
        color = palette.muted,
    )
    Spacer(Modifier.height(2.dp))
    RankOutcomeLine(slip)
    slip.reason?.takeIf { it.isNotBlank() }?.let { reason ->
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Reason: $reason",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
    if (linkedWith.isNotEmpty()) {
        Spacer(Modifier.height(2.dp))
        Text(
            text = "Linked with ${linkedWith.joinToString(", ")} · same occasion",
            style = MaterialTheme.typography.labelSmall,
            color = palette.accent,
        )
    }
}

/**
 * The rank consequence of the slip, read as part of the slip's detail column rather than beside
 * the hold duration. Wording stays quiet; the destination rank carries the state colour.
 */
@Composable
private fun RankOutcomeLine(slip: SlipRecord) {
    val palette = LocalUnhookPalette.current
    val movedNothing = slip.alreadyDark && slip.heldMinutes == 0L
    val destination = if (movedNothing) palette.muted else rankOutcomeColor(palette, slip.rankAfter)
    val line = buildAnnotatedString {
        if (slip.rankBefore == slip.rankAfter) {
            withStyle(SpanStyle(color = palette.muted)) { append("Rank held at ") }
            withStyle(SpanStyle(color = destination)) { append(slip.rankAfter.title) }
        } else {
            withStyle(SpanStyle(color = palette.muted)) {
                append("Rank ")
                append(slip.rankBefore.title)
                append(" ")
                // Raleway's arrow sits low on the baseline; lift it to the x-height centre.
                withStyle(SpanStyle(baselineShift = BaselineShift(0.09f))) { append("→") }
                append(" ")
            }
            withStyle(SpanStyle(color = destination)) { append(slip.rankAfter.title) }
        }
    }
    Text(
        text = line,
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
    )
}

/** Text tint for a resulting rank: steel through the middle, gold from banneret, iron at the floor. */
private fun rankOutcomeColor(palette: UnhookPalette, rank: Rank): Color = when {
    rank == Rank.PRISONER -> palette.floor
    rank >= Rank.BANNERET -> palette.gold
    else -> palette.accent
}

@Composable
private fun StartContent(state: ReplayResult, history: TankHistorySummary) {
    val palette = LocalUnhookPalette.current
    Text(
        text = "Started ${formatDateWithTime(state.setupDate, state.setupTime)}",
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        color = palette.text,
    )
    if (history.completedHolds.isEmpty()) {
        Spacer(Modifier.height(4.dp))
        Text(
            text = "No slips recorded.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
    }
}

private enum class RailNode { OPEN, SLIP, START }

@Composable
private fun TimelineRow(
    node: RailNode,
    isFirst: Boolean,
    isLast: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalUnhookPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Canvas(
            modifier = Modifier
                .width(20.dp)
                .fillMaxHeight(),
        ) {
            val cx = size.width / 2f
            val radius = if (node == RailNode.OPEN) 5.dp.toPx() else 3.5.dp.toPx()
            val centerY = 4.dp.toPx() + radius
            val lineStart = if (isFirst) centerY else 0f
            val lineEnd = if (isLast) centerY else size.height
            if (lineEnd > lineStart) {
                drawLine(
                    color = palette.line,
                    start = Offset(cx, lineStart),
                    end = Offset(cx, lineEnd),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            val center = Offset(cx, centerY)
            when (node) {
                RailNode.OPEN -> {
                    drawCircle(color = palette.background, radius = radius, center = center)
                    drawCircle(
                        color = palette.accent,
                        radius = radius,
                        center = center,
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
                RailNode.SLIP -> drawCircle(color = palette.accent, radius = radius, center = center)
                RailNode.START -> drawCircle(
                    color = palette.muted.copy(alpha = 0.75f),
                    radius = radius,
                    center = center,
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, bottom = 18.dp),
            content = content,
        )
    }
}
