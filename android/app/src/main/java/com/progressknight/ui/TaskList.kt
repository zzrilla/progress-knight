package com.progressknight.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.progressknight.game.GameContent

@Composable
fun TaskListScreen(
    sections: List<TaskSection>,
    showMaxLevel: Boolean,
    showSkip: Boolean,
    onSelect: (String) -> Unit,
    onToggleSkip: (String) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
    ) {
        for (section in sections) {
            taskSection(section, showMaxLevel, showSkip, onSelect, onToggleSkip)
        }
    }
}

private fun LazyListScope.taskSection(
    section: TaskSection,
    showMaxLevel: Boolean,
    showSkip: Boolean,
    onSelect: (String) -> Unit,
    onToggleSkip: (String) -> Unit,
) {
    item(key = "h:" + section.name) {
        SectionHeader(section.name, Color(section.color))
    }
    items(section.rows, key = { it.name }) { row ->
        TaskCard(
            row,
            showMaxLevel = showMaxLevel,
            showSkip = showSkip && !row.isJob,
            onClick = { onSelect(row.name) },
            onToggleSkip = { onToggleSkip(row.name) },
            modifier = Modifier.animateItem(),
        )
    }
    section.next?.let { hint ->
        item(key = "n:" + section.name) { LockedCard(hint, Modifier.animateItem()) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskCard(
    row: TaskRow,
    showMaxLevel: Boolean,
    showSkip: Boolean,
    onClick: () -> Unit,
    onToggleSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = Color(row.color)
    val scheme = MaterialTheme.colorScheme
    var expanded by rememberSaveable(row.name) { mutableStateOf(false) }
    val pulse = rememberPulse(row.level)

    val container by animateColorAsState(
        if (row.selected) lerp(scheme.surfaceContainer, color, if (LocalAccents.current.isDark) 0.12f else 0.08f)
        else scheme.surfaceContainer,
        label = "container",
    )
    val borderColor = lerp(
        if (row.selected) color.copy(alpha = 0.7f) else scheme.outlineVariant,
        color,
        pulse,
    )

    Surface(
        color = container,
        shape = CardShape,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Column(
            Modifier
                .combinedClickable(onClick = onClick, onLongClick = { expanded = !expanded })
                .animateContentSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    row.name,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                    color = if (row.skipped) scheme.onSurfaceVariant else scheme.onSurface,
                )
                if (showMaxLevel && row.maxLevel > 0) {
                    Text(
                        "max ${row.maxLevel}   ",
                        style = MaterialTheme.typography.labelSmall.merge(Numeric),
                        color = scheme.onSurfaceVariant,
                    )
                }
                Text(
                    "Lv ${row.level}",
                    style = MaterialTheme.typography.labelLarge.merge(Numeric),
                    color = if (row.selected) color else scheme.onSurface,
                )
                if (showSkip) {
                    IconButton(onClick = onToggleSkip, modifier = Modifier.size(32.dp).padding(start = 4.dp)) {
                        Icon(
                            Icons.Rounded.Block,
                            contentDescription = if (row.skipped) "Include in auto-learn" else "Skip in auto-learn",
                            tint = if (row.skipped) LocalAccents.current.negative else scheme.outline,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            XpBar(row.progress, color, active = row.selected, level = row.level, key = row.name)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                val meta = MaterialTheme.typography.bodySmall
                if (row.isJob) {
                    CoinText(row.income, meta, suffix = " /day")
                } else {
                    Text(row.effect, style = meta.merge(Numeric), color = scheme.onSurface)
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "+${xpText(row.xpPerDay)} xp  ·  ${xpText(row.xpLeft)} left",
                    style = meta.merge(Numeric),
                    color = scheme.onSurfaceVariant,
                )
            }
            if (expanded) {
                Text(
                    GameContent.tooltips[row.name].orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        }
    }
}

/** Click without the ripple, for small decorative chips. */
fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier = composed {
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick,
    )
}
