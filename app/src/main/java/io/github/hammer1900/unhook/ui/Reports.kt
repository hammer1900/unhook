package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.ReplayResult
import io.github.hammer1900.unhook.record.TankProgress
import io.github.hammer1900.unhook.record.currentProgress
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

/**
 * Where each tank stands now — from the start date to today — as one quiet card at the top of
 * the Chronicle. Per tank only: its days, its slip count, its last slip. No blended totals.
 */
@Composable
fun CurrentProgressCard(
    state: ReplayResult,
    onTankClick: ((Int) -> Unit)? = null,
) {
    val palette = LocalUnhookPalette.current
    val progress = state.currentProgress()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "By tank",
                style = MaterialTheme.typography.titleMedium,
                color = palette.text,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${formatDate(state.setupDate)} → ${formatDate(state.today)}",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
            Spacer(Modifier.height(8.dp))
            progress.tanks.forEachIndexed { index, tank ->
                TankStandingBlock(tank, showDivider = index > 0, onTankClick = onTankClick)
            }
            HorizontalDivider(color = palette.line, modifier = Modifier.padding(vertical = 8.dp))
            Text(
                text = "You can also view a tank’s history by tapping its name on the habit screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.muted,
            )
        }
    }
}

@Composable
private fun TankStandingBlock(
    tank: TankProgress,
    showDivider: Boolean,
    onTankClick: ((Int) -> Unit)?,
) {
    val palette = LocalUnhookPalette.current
    if (showDivider) {
        HorizontalDivider(color = palette.line, modifier = Modifier.padding(vertical = 8.dp))
    }
    Column(
        modifier = Modifier.then(
            if (onTankClick == null) {
                Modifier
            } else {
                Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onTankClick.invoke(tank.id) }
                    .semantics { contentDescription = "View ${tank.name} history" }
            },
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tank.name,
                style = MaterialTheme.typography.titleMedium,
                color = palette.text,
                modifier = Modifier.weight(1f),
            )
            if (onTankClick != null) {
                Text(
                    text = "›",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.accent,
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = standingCleanLine(tank),
            style = MaterialTheme.typography.bodyLarge,
            color = palette.text,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = standingSlipLine(tank),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.muted,
        )
    }
}

private fun standingCleanLine(tank: TankProgress): String {
    val dayWord = if (tank.days == 1) "day clean" else "days clean"
    return if (tank.slipCount == 0) "${tank.days} $dayWord · no slips yet" else "${tank.days} $dayWord"
}

private fun standingSlipLine(tank: TankProgress): String {
    if (tank.slipCount == 0 || tank.lastSlipDate == null) return "No slips recorded"
    val count = "${tank.slipCount} ${if (tank.slipCount == 1) "slip" else "slips"}"
    return "$count · last ${formatDateWithTime(tank.lastSlipDate, tank.lastSlipTime)}"
}


