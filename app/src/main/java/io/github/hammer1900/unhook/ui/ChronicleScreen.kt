package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.SlipRecord
import io.github.hammer1900.unhook.record.chronicleGroups
import io.github.hammer1900.unhook.record.formatHeldDuration
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The whole-vessel record: where each tank stands now, then the vessel's slip history across
 * all tanks, newest first. Tank-specific hold timelines live in TankHistoryScreen.
 */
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
    val monthGroups = remember(groups) {
        groups.groupBy { YearMonth.from(it.first().date) }.entries.toList()
    }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }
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
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            ) {
                item(key = "current-standing") {
                    CurrentProgressCard(state, onTankClick = onOpenTank)
                }
                item(key = "history-heading") {
                    Spacer(Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Vessel history",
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
                items(
                    items = monthGroups,
                    key = { (month, _) -> "month-$month" },
                ) { (month, monthOccasions) ->
                    Column {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = month.format(monthFormatter),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = palette.muted,
                        )
                        Spacer(Modifier.height(4.dp))
                        monthOccasions.forEachIndexed { index, occasion ->
                            ChronicleOccasion(
                                slips = occasion,
                                isLast = index == monthOccasions.lastIndex,
                                onOpenTank = onOpenTank,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun ChronicleOccasion(
    slips: List<SlipRecord>,
    isLast: Boolean,
    onOpenTank: (Int) -> Unit,
) {
    val palette = LocalUnhookPalette.current
    val first = slips.first()
    val last = slips.last()
    val dotColor = if (slips.all { it.alreadyDark && it.heldMinutes == 0L }) {
        palette.muted
    } else {
        palette.accent
    }
    val rankText = if (first.rankBefore == last.rankAfter) {
        "Rank held at ${last.rankAfter.title}"
    } else {
        "${first.rankBefore.title} → ${last.rankAfter.title}"
    }
    val reason = slips.firstNotNullOfOrNull { slip ->
        slip.reason?.takeIf { it.isNotBlank() }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Column(
            modifier = Modifier.width(20.dp).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(8.dp)
                    .background(dotColor, CircleShape),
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
                .padding(start = 12.dp, bottom = 20.dp),
        ) {
            Text(
                text = formatDateWithTime(first.date, first.time),
                style = MaterialTheme.typography.labelSmall,
                color = palette.muted,
            )
            if (slips.size > 1) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Linked slips · ${slips.size} tanks · one occasion",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accent,
                )
            }
            slips.forEach { slip ->
                Spacer(Modifier.height(4.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button) { onOpenTank(slip.tankId) }
                        .padding(vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = slip.tankName,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.text,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "›",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.accent,
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Held ${formatHeldDuration(slip.heldMinutes, slip.heldTimed)} before this slip",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.text,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            RankPill(text = rankText, color = dotColor)
            reason?.let { note ->
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Reason: $note",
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
internal fun RankPill(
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
