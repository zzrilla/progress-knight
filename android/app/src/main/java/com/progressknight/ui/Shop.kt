package com.progressknight.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.progressknight.game.GameContent

@Composable
fun ShopScreen(sections: List<ItemSection>, onSelect: (String) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
    ) {
        for (section in sections) {
            item(key = "h:" + section.name) {
                SectionHeader(
                    section.name,
                    Color(section.color),
                    trailing = if (section.name == "Properties") "PICK ONE" else "TOGGLE",
                )
            }
            items(section.rows, key = { it.name }) { row ->
                ItemCard(row, onClick = { onSelect(row.name) }, modifier = Modifier.animateItem())
            }
            section.next?.let { hint ->
                item(key = "n:" + section.name) { LockedCard(hint, Modifier.animateItem()) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ItemCard(row: ItemRow, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = Color(row.color)
    val scheme = MaterialTheme.colorScheme
    var expanded by rememberSaveable(row.name) { mutableStateOf(false) }
    val enabled = row.affordable || (row.active && !row.isProperty)
    val container by animateColorAsState(
        if (row.active) lerp(scheme.surfaceContainer, color, 0.12f) else scheme.surfaceContainer,
        label = "item",
    )
    val dim by animateFloatAsState(if (enabled || row.active) 1f else 0.45f, label = "dim")

    Surface(
        color = container,
        shape = CardShape,
        border = BorderStroke(1.dp, if (row.active) color.copy(alpha = 0.7f) else scheme.outlineVariant),
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        Column(
            Modifier
                .combinedClickable(
                    enabled = true,
                    onClick = { if (enabled) onClick() },
                    onLongClick = { expanded = !expanded },
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .alpha(dim),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ActiveIndicator(row.active, row.isProperty, color)
                Column(Modifier.weight(1f)) {
                    Text(row.name, style = MaterialTheme.typography.titleSmall)
                    Text(
                        row.effect,
                        style = MaterialTheme.typography.bodySmall.merge(Numeric),
                        color = scheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    CoinText(row.expense, MaterialTheme.typography.bodyMedium)
                    Text("per day", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                }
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

/** Radio-style dot for properties, check box for misc items. */
@Composable
private fun ActiveIndicator(active: Boolean, round: Boolean, color: Color) {
    val shape = if (round) CircleShape else RoundedCornerShape(7.dp)
    val outline = MaterialTheme.colorScheme.outline
    Box(
        Modifier
            .size(22.dp)
            .clip(shape)
            .border(1.5.dp, if (active) color else outline, shape)
            .background(if (active && !round) color else Color.Transparent),
        contentAlignment = Alignment.Center,
    ) {
        if (active) {
            if (round) {
                Box(Modifier.size(12.dp).clip(CircleShape).background(color))
            } else {
                Icon(Icons.Rounded.Check, null, Modifier.size(16.dp), tint = Color.White)
            }
        }
    }
    Spacer(Modifier.height(0.dp))
}
