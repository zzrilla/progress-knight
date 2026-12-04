package com.progressknight.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.progressknight.game.Offline
import com.progressknight.game.OfflineReport
import kotlin.math.abs
import kotlin.math.floor

private fun durationText(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    return when {
        h >= 24 -> "${h / 24}d ${h % 24}h"
        h > 0 -> "${h}h ${m}m"
        m > 0 -> "${m}m"
        else -> "${seconds}s"
    }
}

private fun gameTimeText(days: Double): String {
    val years = floor(days / 365).toInt()
    val d = floor(days - years * 365.0).toInt()
    return when {
        years > 0 && d > 0 -> "$years ${if (years == 1) "year" else "years"}, $d ${if (d == 1) "day" else "days"}"
        years > 0 -> "$years ${if (years == 1) "year" else "years"}"
        else -> "$d ${if (d == 1) "day" else "days"}"
    }
}

/** Welcome-back card summarising what happened while the app was closed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfflineSummary(report: OfflineReport, onDismiss: () -> Unit) {
    val accents = LocalAccents.current
    val scheme = MaterialTheme.colorScheme
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = scheme.surfaceContainer,
            modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🤗", fontSize = 56.sp)
                Spacer(Modifier.height(8.dp))
                Text("Welcome back!", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    "You were away for ${durationText(report.awaySeconds)}" +
                        if (report.capped) " (progress counts up to ${Offline.MAX_SECONDS / 3600}h)" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(20.dp))
                SummaryRow("Time lived") {
                    Text("+" + gameTimeText(report.daysPassed), style = MaterialTheme.typography.bodyMedium)
                }
                val gained = report.coinsAfter - report.coinsBefore
                SummaryRow("Coins") {
                    Text(
                        if (gained >= 0) "+" else "−",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (gained >= 0) accents.positive else accents.negative,
                    )
                    CoinText(abs(gained), MaterialTheme.typography.bodyMedium)
                }

                if (report.levelUps.isNotEmpty()) {
                    SectionLabel("Level ups")
                    Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                        for (up in report.levelUps) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(up.color)))
                                Spacer(Modifier.width(10.dp))
                                Text(up.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(
                                    "${up.from} → ${up.to}",
                                    style = MaterialTheme.typography.bodySmall.merge(Numeric),
                                    color = scheme.onSurfaceVariant,
                                )
                                Text(
                                    "  +${up.to - up.from}",
                                    style = MaterialTheme.typography.labelLarge.merge(Numeric),
                                    color = Color(up.color),
                                )
                            }
                        }
                    }
                }

                if (report.unlocked.isNotEmpty()) {
                    SectionLabel("Unlocked")
                    FlowRow(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        for (name in report.unlocked) {
                            Text(
                                name,
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onPrimaryContainer,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(scheme.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }

                if (report.wentBankrupt || report.died) {
                    Spacer(Modifier.height(16.dp))
                    if (report.wentBankrupt) Warning("You ran out of coins, so your home and items were given up.")
                    if (report.died) Warning("Age caught up with you. Visit the amulet to be reborn.")
                }

                Spacer(Modifier.height(24.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        value()
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp),
    )
}

@Composable
private fun Warning(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = LocalAccents.current.negative,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    )
}

/** Brief overlay while offline time is being simulated. */
@Composable
fun CatchingUp() {
    Dialog(onDismissRequest = {}) {
        Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
            Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                Spacer(Modifier.width(16.dp))
                Text("Catching up on your time away…", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
