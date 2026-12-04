package com.progressknight.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.flow.first
import kotlin.math.floor
import kotlin.math.min
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.progressknight.game.coinParts

/**
 * Rounded progress bar with a soft gradient fill and a bright leading edge.
 *
 * The game updates 20 times a second; the fill glides between updates at the display's frame
 * rate (see [rememberGlide]). Level-ups run to the end and wrap around; a different [key]
 * (another task) or a drop such as a rebirth snaps instantly.
 */
@Composable
fun XpBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    active: Boolean = true,
    level: Int = 0,
    key: Any? = null,
) {
    val shown = rememberGlide(progress.coerceIn(0f, 1f), level, key)
    val track = LocalAccents.current.track
    Canvas(modifier.fillMaxWidth().height(height)) {
        val r = CornerRadius(size.height / 2)
        drawRoundRect(track, cornerRadius = r)
        // Read the animated value here so each frame only redraws, without recomposing.
        val w = size.width * shown.floatValue.coerceIn(0f, 1f)
        if (w <= 0f) return@Canvas
        val start = if (active) color.copy(alpha = 0.55f) else color.copy(alpha = 0.25f)
        val end = if (active) color else color.copy(alpha = 0.45f)
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(start, end), startX = 0f, endX = w),
            size = Size(w.coerceAtLeast(size.height), size.height),
            cornerRadius = r,
        )
        if (active && w > size.height) {
            drawCircle(
                Color.White.copy(alpha = 0.55f),
                radius = size.height * 0.28f,
                center = Offset(w - size.height / 2, size.height / 2),
            )
        }
    }
}

/**
 * Smoothly displayed progress. Works on level + progress as one continuous number so that a
 * level-up is simply motion past the end of the bar. Each new value sets a constant speed that
 * would reach it in [GLIDE_MS]; that is twice the 50 ms between game updates, so
 * the fill never stops and waits between updates. The frame loop sleeps once the value settles.
 */
@Composable
private fun rememberGlide(progress: Float, level: Int, key: Any?): MutableFloatState {
    val target by rememberUpdatedState(level + progress.toDouble())
    val targetProgress by rememberUpdatedState(progress)
    val shown = remember(key) { mutableFloatStateOf(progress) }
    LaunchedEffect(key) {
        var pos = target
        var aimed = pos
        var speed = 0.0
        var lastFrame = 0L
        while (true) {
            if (pos == target) {
                shown.floatValue = targetProgress
                snapshotFlow { target }.first { it != pos }
                lastFrame = 0L
            }
            withFrameNanos { now ->
                val t = target
                if (t != aimed) {
                    if (t < pos) pos = t              // rebirth or other drop: snap
                    if (t - pos > 1) pos = t - 1      // several levels at once: wrap only once
                    aimed = t
                    speed = (t - pos) / GLIDE_MS
                }
                val dt = if (lastFrame == 0L) 16.0 else min((now - lastFrame) / 1e6, 50.0)
                lastFrame = now
                pos = min(aimed, pos + speed * dt)
                shown.floatValue = if (pos >= aimed) targetProgress else (pos - floor(pos)).toFloat()
            }
        }
    }
    return shown
}

private const val GLIDE_MS = 100.0

@Composable
fun coinString(coins: Double): AnnotatedString {
    val palette = LocalAccents.current.coin
    return buildAnnotatedString {
        coinParts(coins).forEachIndexed { i, part ->
            if (i > 0) append(" ")
            withStyle(SpanStyle(color = palette.getValue(part.tier))) { append(part.text) }
        }
    }
}

@Composable
fun CoinText(coins: Double, style: TextStyle, modifier: Modifier = Modifier, suffix: String = "") {
    val text = coinString(coins)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text = if (suffix.isEmpty()) text else text + buildAnnotatedString {
            withStyle(SpanStyle(color = muted)) { append(suffix) }
        },
        style = style.merge(Numeric),
        modifier = modifier,
        maxLines = 1,
    )
}

@Composable
fun SectionHeader(name: String, color: Color, modifier: Modifier = Modifier, trailing: String? = null) {
    Row(
        modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(10.dp))
        Text(
            name.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Text(trailing, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Dashed placeholder card showing what the next locked entry needs. */
@Composable
fun LockedCard(hint: LockedHint, modifier: Modifier = Modifier) {
    val outline = MaterialTheme.colorScheme.outline
    Row(
        modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .drawBehind {
                drawRoundRect(
                    color = outline,
                    cornerRadius = CornerRadius(16.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))),
                )
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Outlined.Lock, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(hint.name) }
                append("  ·  ")
                if (hint.coins != null) append(coinString(hint.coins)) else append(hint.text)
            },
            style = MaterialTheme.typography.bodySmall.merge(Numeric),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Fades a highlight from 1 to 0 whenever [key] changes (skipping the first composition). */
@Composable
fun rememberPulse(key: Any): Float {
    val anim = remember { Animatable(0f) }
    val first = remember { booleanArrayOf(true) }
    LaunchedEffect(key) {
        if (first[0]) {
            first[0] = false
            return@LaunchedEffect
        }
        anim.snapTo(1f)
        anim.animateTo(0f, tween(700))
    }
    return anim.value
}

val CardShape = RoundedCornerShape(16.dp)
