package com.progressknight.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.progressknight.game.formatNumber
import java.util.Locale

@Composable
fun StatusHeader(
    ui: GameUi,
    onTogglePause: () -> Unit,
    onToggleWarp: () -> Unit,
    onAutoPromote: (Boolean) -> Unit,
    onAutoLearn: (Boolean) -> Unit,
) {
    val accents = LocalAccents.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
    ) {
        Column(Modifier.statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)) {
            // Age / pause
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Age ${ui.age}",
                        style = MaterialTheme.typography.headlineSmall.merge(Numeric),
                        fontFamily = DisplayFont,
                    )
                    Text(
                        "Day ${ui.day}  ·  Lifespan ${ui.lifespanYears} years",
                        style = MaterialTheme.typography.bodySmall.merge(Numeric),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalIconButton(onClick = onTogglePause) {
                    Icon(
                        if (ui.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (ui.paused) "Play" else "Pause",
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            XpBar(
                ui.lifeProgress,
                if (ui.lifeProgress > 0.9f) accents.negative else MaterialTheme.colorScheme.primary,
                height = 4.dp,
            )

            AnimatedVisibility(!ui.alive) {
                Text(
                    "Age has caught up to you. Use the amulet to rebirth before you pass away.",
                    style = MaterialTheme.typography.bodySmall,
                    color = accents.negative,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }

            // Coins and stats
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CoinText(
                    ui.coins,
                    MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    Modifier.weight(1f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Stat(Icons.Rounded.SentimentSatisfied, String.format(Locale.US, "%.1f", ui.happiness), accents.happiness)
                    if (ui.evilUnlocked) {
                        Stat(Icons.Rounded.LocalFireDepartment, String.format(Locale.US, "%.1f", ui.evil), accents.evil)
                    }
                    if (ui.timeWarpUnlocked) {
                        Stat(
                            Icons.Rounded.Bolt,
                            String.format(Locale.US, "x%.2f", ui.timeWarp),
                            if (ui.timeWarpEnabled) accents.warp else MaterialTheme.colorScheme.outline,
                            onClick = onToggleWarp,
                        )
                    }
                }
            }

            // Income / expenses / net per day
            Spacer(Modifier.height(10.dp))
            val net = ui.income - ui.expense
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Flow("Income /day", ui.income, "+", accents.positive, Modifier.weight(1f))
                Flow("Expenses /day", ui.expense, "−", accents.negative, Modifier.weight(1f))
                Flow(
                    "Net /day",
                    kotlin.math.abs(net),
                    if (net >= 0) "+" else "−",
                    when {
                        net > 0 -> accents.positive
                        net < 0 -> accents.negative
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    Modifier.weight(1f),
                )
            }

            // Current job / skill
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CurrentTask("Job", ui.currentJob, Modifier.weight(1f))
                CurrentTask("Skill", ui.currentSkill, Modifier.weight(1f))
            }

            if (ui.automationUnlocked) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AutoChip("Auto-promote", ui.autoPromote, Icons.AutoMirrored.Rounded.TrendingUp, onAutoPromote)
                    AutoChip("Auto-learn", ui.autoLearn, Icons.Rounded.AutoMode, onAutoLearn)
                }
            }
        }
    }
}

@Composable
private fun Stat(icon: ImageVector, value: String, color: Color, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(50)
    val base = Modifier.clip(shape).background(color.copy(alpha = 0.12f))
    Row(
        (if (onClick != null) base.then(Modifier.clickableNoRipple(onClick)) else base)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(14.dp), tint = color)
        Spacer(Modifier.width(4.dp))
        Text(value, style = MaterialTheme.typography.labelMedium.merge(Numeric), color = color)
    }
}

@Composable
private fun Flow(label: String, coins: Double, sign: String, signColor: Color, modifier: Modifier) {
    Column(modifier) {
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(sign, color = signColor, style = MaterialTheme.typography.bodyMedium)
            CoinText(coins, MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun CurrentTask(label: String, row: TaskRow, modifier: Modifier) {
    val color = Color(row.color)
    Column(modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                row.name,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                "${row.level}",
                style = MaterialTheme.typography.labelLarge.merge(Numeric),
                color = color,
            )
        }
        Spacer(Modifier.height(6.dp))
        XpBar(row.progress, color, height = 6.dp, level = row.level, key = row.name)
        Spacer(Modifier.height(4.dp))
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AutoChip(label: String, on: Boolean, icon: ImageVector, onChange: (Boolean) -> Unit) {
    FilterChip(
        selected = on,
        onClick = { onChange(!on) },
        label = { Text(label) },
        leadingIcon = { Icon(icon, null, Modifier.size(FilterChipDefaults.IconSize)) },
    )
}

fun xpText(value: Double) = formatNumber(value)
