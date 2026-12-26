package io.github.hammer1900.unhook.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.hammer1900.unhook.record.Ladder
import io.github.hammer1900.unhook.ui.theme.LocalUnhookPalette

/**
 * The model in one place, reached from Setup. It explains the vessel, the tanks, the slip, the
 * ladder, the 90-day glass and the local record without advice, a streak or the private case.
 */
@Suppress("LongMethod")
@Composable
fun HowItWorksDialog(onDismiss: () -> Unit) {
    val palette = LocalUnhookPalette.current
    val ladder = Ladder.rungs.joinToString { "${it.title} ${it.threshold}" }
    UnhookDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "How it works",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text,
            )
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Question(
                    "One thing you stay away from, one vessel.",
                    "A vessel is one thing you stay away from. Split gives it 2–10 tanks, one " +
                        "for each app, drink or source. Together gives it one tank for the whole " +
                        "thing.",
                )
                Question(
                    "Why several tanks?",
                    "Some abstentions have parts that slip separately. Say the vessel is Social " +
                        "media detox, with three tanks: Instagram, TikTok, X. If TikTok slips, " +
                        "Instagram and X keep their days; the rank is the average of the three, " +
                        "so the slip still pulls the average down. Together would empty the whole " +
                        "thing on one slip.",
                )
                Question(
                    "What is a tank?",
                    "A tank holds the days since it started or since its last slip. A day with " +
                        "no slip is a held day: the app records slips, not good days.",
                )
                Question(
                    "What does a slip do?",
                    "A slip empties one tank. The rank is the average of the tank days, so the " +
                        "rank can fall; in split the other tanks keep their days; in together the " +
                        "only tank empties and the rank is prisoner. The Fall screen shows the " +
                        "before and after means and the days held before the slip; the " +
                        "Chronicle keeps it.",
                )
                Question(
                    "Time of day.",
                    "A start or a slip can carry an optional time. When both ends of a span " +
                        "have a time, days count in 24-hour spans; otherwise whole calendar " +
                        "days. Time is optional and never required.",
                )
                Question(
                    "Linked slips.",
                    "Several tanks can slip in one occasion. Pick them in order to record " +
                        "linked slips: each tank still loses its own days and takes its own " +
                        "rank step, and the Chronicle groups the rows.",
                )
                Question(
                    "The reason.",
                    "A slip can carry a short reason. It is stored with the slip and shown in " +
                        "the confirmation, the receipt and the Chronicle.",
                )
                Question(
                    "What is the rank?",
                    "The highest rung at or below the average: $ladder.",
                )
                Question(
                    "The glass and the seal.",
                    "A tank glass is a 90-day scale; the day count continues above 90, the glass " +
                        "stops. The seal's seven arms are the rank; its interior light is where " +
                        "the average sits inside that rank.",
                )
                Question(
                    "Starting from where you are.",
                    "Set Started on to the date you began. Past slips can be recorded with " +
                        "their dates; the confirmation shows the days and rank at the date you " +
                        "chose. Nothing is inferred.",
                )
                Question(
                    "Chronicle.",
                    "The Chronicle is the vessel record: each tank's current standing, then " +
                        "the vessel's slip history across all tanks, newest first. Tap a " +
                        "tank — on Home under the vessel, or in the Chronicle — to open " +
                        "its Tank History: the current hold, the history summary with " +
                        "its longest hold, and a continuous timeline of every completed " +
                        "hold back to the start. Each completed hold shows how long it " +
                        "held, when its slip was recorded, rank before and after, and " +
                        "the reason when present. A linked slip appears in each tank's " +
                        "history, marked with the tanks it linked with. Linked slips stay " +
                        "one row per slip in one occasion. A rename changes the name here too. " +
                        "A late slip recomputes it; an undone slip disappears.",
                )
                Question(
                    "Local only.",
                    "The record stays on the device; there is no account and no network. A " +
                        "vessel can be deleted from the switcher; deleting the last one needs " +
                        "the habit name typed.",
                )
                Question(
                    "Is this medical advice?",
                    "No. This is a record. It does not treat, cure or prescribe.",
                )
            }
        },
        confirmButton = {
            DialogAction(label = "Close", onClick = onDismiss)
        },
    )
}

@Composable
private fun Question(question: String, answer: String) {
    val palette = LocalUnhookPalette.current
    Text(
        text = question,
        style = MaterialTheme.typography.titleMedium,
        color = palette.text,
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = answer,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.muted,
    )
    Spacer(Modifier.height(16.dp))
}
