package com.progressknight.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun AmuletScreen(ui: GameUi, onRebirthOne: () -> Unit, onRebirthTwo: () -> Unit) {
    val accents = LocalAccents.current
    var confirm by remember { mutableStateOf<Int?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StoryCard(
            "Age 25",
            "You stumble across a strange looking amulet on your 25th birthday. It does not look like it has any " +
                "worth on the market given that it's made from cheap-looking copper. However, you feel a weird urge " +
                "to keep the amulet, so you slip it into your pocket for safekeeping.",
        )
        AnimatedVisibility(ui.note1, enter = fadeIn() + expandVertically()) {
            StoryCard(
                "Age 45",
                "On your 45th birthday, you feel the amulet shiver uncontrollably in your pocket. You take it out and " +
                    "the constant shivering suddenly stops. More to your bizarre surprise, you notice a strange " +
                    "etching on the centre of the amulet.",
            )
        }
        AnimatedVisibility(ui.note2, enter = fadeIn() + expandVertically()) {
            StoryCard(
                "Age 65",
                "On your 65th birthday, you once again encounter the strange, unexplained shivering from your amulet. " +
                    "But this time, a living eyeball emerges from the centre. Although terribly frightened, you realise " +
                    "you do not have many years to live left anyway so you consider touching the eye to see what happens.",
            ) {
                Text(
                    buildAnnotatedString {
                        append("Touching the eye restarts your life, losing all levels and coins. You gain ")
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("xp multipliers") }
                        append(" for every job and skill equal to ")
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("1 + max level / 10") }
                        append(". ")
                        withStyle(SpanStyle(color = accents.evil)) {
                            append("Something tells you the amulet might transform even further after living for ")
                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("2 whole centuries") }
                            append("…")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { confirm = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Touch the eye") }
            }
        }
        AnimatedVisibility(ui.note3, enter = fadeIn() + expandVertically()) {
            StoryCard(
                "Age 200",
                "Your gut instinct was right. The moment you hit the grand age of 200, you hear an ominous hum coming " +
                    "from the amulet. A mouth emerges from its surface and begins to cackle, and proceeds to say: " +
                    "\"So you've made it this far... Are you ready to embrace evil?\"",
                accent = accents.evil,
            ) {
                Text(
                    "Embracing evil resets all levels, coins and even max levels. You are reborn as a fresh slate, " +
                        "unlock a new line of skills and gain " +
                        String.format(Locale.US, "%.1f", ui.evilGain) + " evil, which will heavily impact your future lives.",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = accents.evil,
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { confirm = 2 },
                    colors = ButtonDefaults.buttonColors(containerColor = accents.evil, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Embrace evil") }
            }
        }
    }

    confirm?.let { which ->
        AlertDialog(
            onDismissRequest = { confirm = null },
            title = { Text(if (which == 1) "Touch the eye?" else "Embrace evil?") },
            text = {
                Text(
                    if (which == 1) "You will be reborn with xp multipliers based on your max levels."
                    else "Everything, including max levels, will be reset in exchange for evil.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirm = null
                    if (which == 1) onRebirthOne() else onRebirthTwo()
                }) { Text("Rebirth") }
            },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Not yet") } },
        )
    }
}

@Composable
private fun StoryCard(
    title: String,
    body: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    extra: (@Composable () -> Unit)? = null,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = CardShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent)
            Spacer(Modifier.height(8.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, fontFamily = DisplayFont)
            if (extra != null) {
                Spacer(Modifier.height(12.dp))
                extra()
            }
        }
    }
}
