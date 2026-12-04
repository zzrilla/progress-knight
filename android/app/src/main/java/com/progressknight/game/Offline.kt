package com.progressknight.game

import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/** What happened while the app was closed. */
data class OfflineReport(
    /** Real time away, in seconds. */
    val awaySeconds: Long,
    /** True when [awaySeconds] exceeded [Offline.MAX_SECONDS] and was cut short. */
    val capped: Boolean,
    val daysPassed: Double,
    val coinsBefore: Double,
    val coinsAfter: Double,
    /** Level gains, biggest first. */
    val levelUps: List<LevelUp>,
    /** Newly unlocked jobs, skills, items and features, in game order. */
    val unlocked: List<String>,
    /** The character reached the end of their lifespan while away. */
    val died: Boolean,
    /** Expenses ran the coins out and the lifestyle was reset. */
    val wentBankrupt: Boolean,
)

data class LevelUp(val name: String, val color: Long, val from: Int, val to: Int)

object Offline {
    /** Offline progress is capped so a long absence doesn't take ages to simulate. */
    const val MAX_SECONDS = 24 * 60 * 60L

    /** Absences shorter than this are applied silently. */
    const val SUMMARY_AFTER_SECONDS = 60L

    /** Upper bound on simulation steps; each step is at least one second of game time. */
    private const val MAX_STEPS = 20_000

    private val featureNames = mapOf(
        "Shop" to "Shop",
        "Rebirth tab" to "Amulet",
        "Automation" to "Auto-promote & auto-learn",
        "Time warping info" to "Time warping",
        "The Arcane Association" to "The Arcane Association",
        "Dark magic" to "Dark magic",
    )

    /**
     * Runs the game forward by [seconds] of real time at the normal game speed and reports what
     * changed. Nothing happens while paused or after death, just like when the app is open.
     */
    fun simulate(game: Game, seconds: Long): OfflineReport {
        val capped = seconds > MAX_SECONDS
        val simulated = min(seconds, MAX_SECONDS)
        val ups = GameContent.UPDATES_PER_SECOND
        val totalFrames = simulated * ups
        val step = max(ups.toLong(), ceil(totalFrames.toDouble() / MAX_STEPS).toLong()).toInt()

        val daysBefore = game.days
        val coinsBefore = game.coins
        val levelsBefore = game.tasks.mapValues { it.value.level }
        val unlockedBefore = game.completedRequirements.toSet()
        val propertyBefore = game.currentProperty
        val miscBefore = game.currentMisc.size
        val aliveBefore = game.isAlive()
        var bankrupt = false

        var remaining = totalFrames
        while (remaining > 0 && game.gameSpeed() > 0) {
            val f = min(step.toLong(), remaining).toInt()
            val hadLifestyle = game.currentProperty.def.expense > 0 || game.currentMisc.isNotEmpty()
            game.tick(f)
            if (hadLifestyle && game.coins == 0.0 && game.currentProperty.name == "Homeless" && game.currentMisc.isEmpty()) {
                bankrupt = true
            }
            remaining -= f
        }

        val colors = (GameContent.jobCategories + GameContent.skillCategories)
            .flatMap { c -> c.members.map { it to c.color } }.toMap()
        val levelUps = game.tasks.values
            .filter { it.level > levelsBefore.getValue(it.name) }
            .map { LevelUp(it.name, colors.getValue(it.name), levelsBefore.getValue(it.name), it.level) }
            .sortedByDescending { it.to - it.from }

        val newlyUnlocked = GameContent.requirements.keys
            .filter { it in game.completedRequirements && it !in unlockedBefore }
            .mapNotNull { key ->
                when {
                    key in featureNames -> featureNames.getValue(key)
                    key in game.tasks || key in game.items -> key
                    else -> null
                }
            }
            // Starting entries are free unlocks, not news.
            .filterNot { it in setOf("Beggar", "Concentration", "Strength", "Homeless", "Tent", "Book") }

        return OfflineReport(
            awaySeconds = seconds,
            capped = capped,
            daysPassed = game.days - daysBefore,
            coinsBefore = coinsBefore,
            coinsAfter = game.coins,
            levelUps = levelUps,
            unlocked = newlyUnlocked,
            died = aliveBefore && !game.isAlive(),
            wentBankrupt = bankrupt && (propertyBefore.def.expense > 0 || miscBefore > 0),
        )
    }
}
