package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.chronicleGroups
import io.github.hammer1900.unhook.record.currentProgress
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * One tank's history: its standing now, then its slips grouped by month, newest first.
 * Linked slips are marked with the tanks they linked with and carry the one combined
 * vessel rank change for that occasion.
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
    val standing = state.currentProgress().tanks.first { it.id == tankId }
    val own = remember(state, tankId) {
        state.slips.filter { it.tankId == tankId }.reversed()
    }
    val chainsById = remember(state.slips) {
        chronicleGroups(state.slips)
            .filter { it.first().chainId != null }
            .associateBy { it.first().chainId.orEmpty() }
    }
    val byMonth = remember(own) {
        own.groupBy { YearMonth.from(it.date) }.entries.sortedByDescending { it.key }
    }
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()) }

    val dayWord = if (standing.days == 1) "day clean" else "days clean"
    val slipLine = if (standing.slipCount == 0 || standing.lastSlipDate == null) {
        "No slips recorded"
    } else {
        val count = "${standing.slipCount} ${if (standing.slipCount == 1) "slip" else "slips"}"
        "$count · last ${formatDateWithTime(standing.lastSlipDate, standing.lastSlipTime)}"
    }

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
                Text(
                    text = state.habitName,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.muted,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${standing.days} $dayWord",
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.text,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = slipLine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            }
            HorizontalDivider(color = palette.line)
        },
    ) { padding ->
        if (own.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                Text(
                    text = "No slips recorded.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.text,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "This tank has held every day since " +
                        "${formatDateWithTime(state.setupDate, state.setupTime)}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.muted,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 24.dp,
                    vertical = 8.dp,
                ),
            ) {
                items(
                    items = byMonth,
                    key = { (month, _) -> "month-$month" },
                ) { (month, monthSlips) ->
                    HorizontalDivider(color = palette.line, modifier = Modifier.padding(top = 8.dp))
                    Text(
                        text = month.format(monthFormatter),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.text,
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                    )
                    monthSlips.forEachIndexed { index, slip ->
                        val chain = slip.chainId?.let { chainsById[it] }.orEmpty()
                        val linkedWith = chain
                            .filter { it.tankId != slip.tankId }
                            .map { it.tankName }
                        val combinedRank = if (chain.isEmpty()) {
                            null
                        } else if (chain.first().rankBefore == chain.last().rankAfter) {
                            "Rank held at ${chain.last().rankAfter.title}"
                        } else {
                            "${chain.first().rankBefore.title} → ${chain.last().rankAfter.title}"
                        }
                        val isLast = month == byMonth.last().key && index == monthSlips.lastIndex
                        ChronicleEntry(
                            slip = slip,
                            isLast = isLast,
                            linkedWith = linkedWith,
                            rankText = combinedRank,
                        )
                    }
                }
            }
        }
    }
}
