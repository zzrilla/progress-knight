package com.progressknight.game

import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow

/** JavaScript's Math.round, kept as a Double so huge late-game numbers don't overflow. */
internal fun jsRound(x: Double): Double = floor(x + 0.5)

private fun logBase(base: Double, x: Double) = ln(x) / ln(base)

sealed class Task(val name: String, private val baseMaxXp: Double) {
    var level: Int = 0
    var maxLevel: Int = 0
    var xp: Double = 0.0

    fun maxXp(): Double = jsRound(baseMaxXp * (level + 1) * 1.01.pow(level))
    fun xpLeft(): Double = jsRound(maxXp() - xp)
    fun maxLevelMultiplier(): Double = 1 + maxLevel / 10.0
    fun progress(): Float = (xp / maxXp()).toFloat().coerceIn(0f, 1f)

    /** Port of Task.increaseXp, including its multi-level catch-up loop. */
    internal fun gainXp(amount: Double) {
        xp += amount
        if (xp >= maxXp()) {
            var excess = xp - maxXp()
            while (excess >= 0) {
                level += 1
                excess -= maxXp()
            }
            xp = maxXp() + excess
        }
    }
}

class Job(val def: JobDef) : Task(def.name, def.maxXp) {
    fun levelMultiplier(): Double = 1 + log10(level + 1.0)
}

class Skill(val def: SkillDef) : Task(def.name, def.maxXp) {
    /** Default skill effect; a few skills use custom curves (see [Game.skillEffect]). */
    fun linearEffect(): Double = 1 + def.effect * level
}

class Item(val def: ItemDef) {
    val name get() = def.name
    val isProperty get() = def.name in GameContent.properties
}

/**
 * The whole game simulation. All state lives here; the UI only reads it and calls the
 * action methods. Call [tick] [GameContent.UPDATES_PER_SECOND] times per second.
 */
class Game {
    val jobs: Map<String, Job> = GameContent.jobs.associate { it.name to Job(it) }
    val skills: Map<String, Skill> = GameContent.skills.associate { it.name to Skill(it) }
    val tasks: Map<String, Task> = jobs + skills
    val items: Map<String, Item> = GameContent.items.associate { it.name to Item(it) }

    var coins = 0.0
    var days = GameContent.START_DAYS
    var evil = 0.0
    var paused = false
    var timeWarpingEnabled = true
    var rebirthOneCount = 0
    var rebirthTwoCount = 0

    var currentJob: Job = jobs.getValue("Beggar")
    var currentSkill: Skill = skills.getValue("Concentration")
    var currentProperty: Item = items.getValue("Homeless")
    val currentMisc: MutableList<Item> = mutableListOf()

    var autoPromote = false
    var autoLearn = false
    val skippedSkills: MutableSet<String> = mutableSetOf()

    /** Requirements are sticky: once met they stay unlocked until the next rebirth. */
    val completedRequirements: MutableSet<String> = mutableSetOf()

    private var autoLearnTarget: Skill? = null
    private var tickCount = 0L

    /** Frames covered by the current tick (1 while playing; more when catching up offline). */
    private var frames = 1

    // ---------------------------------------------------------------- effects

    private fun skill(name: String) = skills.getValue(name)

    fun skillEffect(s: Skill): Double = when (s.name) {
        "Bargaining", "Intimidation" -> (1 - logBase(7.0, s.level + 1.0) / 10).coerceAtLeast(0.1)
        "Time warping" -> 1 + logBase(13.0, s.level + 1.0)
        "Immortality" -> 1 + logBase(33.0, s.level + 1.0)
        else -> s.linearEffect()
    }

    private fun skillEffect(name: String) = skillEffect(skill(name))

    fun isActive(item: Item) = item == currentProperty || item in currentMisc

    fun itemEffect(item: Item): Double = if (isActive(item)) item.def.effect else 1.0

    private fun itemEffect(name: String) = itemEffect(items.getValue(name))

    fun happiness(): Double =
        skillEffect("Meditation") * itemEffect("Butler") * itemEffect(currentProperty)

    fun xpGain(task: Task): Double {
        var m = task.maxLevelMultiplier() * happiness() *
            skillEffect("Dark influence") * skillEffect("Demon training")
        when (task) {
            is Job -> m *= skillEffect("Productivity") * itemEffect("Personal squire")
            is Skill -> m *= skillEffect("Concentration") * itemEffect("Book") *
                itemEffect("Study desk") * itemEffect("Library")
        }
        val name = task.name
        when {
            name in GameContent.militaryJobs -> m *= skillEffect("Battle tactics") * itemEffect("Steel longsword")
            name == "Strength" -> m *= skillEffect("Muscle memory") * itemEffect("Dumbbells")
            name in GameContent.magicSkills -> m *= itemEffect("Sapphire charm")
            name in GameContent.arcaneJobs -> m *= skillEffect("Mana control")
            name in GameContent.darkMagicSkills -> m *= evil
        }
        return jsRound(10 * m)
    }

    fun income(job: Job): Double {
        var m = job.levelMultiplier() * skillEffect("Demon's wealth")
        if (job.name in GameContent.militaryJobs) m *= skillEffect("Strength")
        return jsRound(job.def.income * m)
    }

    fun expense(item: Item): Double =
        jsRound(item.def.expense * skillEffect("Bargaining") * skillEffect("Intimidation"))

    fun income(): Double = income(currentJob)

    fun expense(): Double = expense(currentProperty) + currentMisc.sumOf { expense(it) }

    fun evilGain(): Double = skillEffect("Evil control") * skillEffect("Blood meditation")

    fun timeWarpMultiplier(): Double = skillEffect("Time warping")

    fun lifespan(): Double =
        GameContent.BASE_LIFESPAN_DAYS * skillEffect("Immortality") * skillEffect("Super immortality")

    fun age(): Int = floor(days / 365).toInt()

    fun dayOfYear(): Int = floor(days - age() * 365.0).toInt()

    /** Same side effect as the web version: clamps the age to the lifespan. */
    fun isAlive(): Boolean {
        val lifespan = lifespan()
        if (days >= lifespan) {
            days = lifespan
            return false
        }
        return true
    }

    fun gameSpeed(): Double {
        if (paused || !isAlive()) return 0.0
        val warp = if (timeWarpingEnabled) timeWarpMultiplier() else 1.0
        return GameContent.BASE_GAME_SPEED * warp
    }

    private fun applySpeed(value: Double) = value * gameSpeed() * frames / GameContent.UPDATES_PER_SECOND

    // ----------------------------------------------------------- requirements

    fun isUnlocked(key: String): Boolean {
        if (key in completedRequirements) return true
        val req = GameContent.requirements[key] ?: return true
        if (!isMet(req)) return false
        completedRequirements += key
        return true
    }

    fun isMet(req: Requirement): Boolean = when (req) {
        is Requirement.Tasks -> req.needs.all { (task, level) -> tasks.getValue(task).level >= level }
        is Requirement.Coins -> coins >= req.amount
        is Requirement.Age -> age() >= req.years
        is Requirement.Evil -> evil >= req.amount
    }

    private fun refreshRequirements() {
        for (key in GameContent.requirements.keys) isUnlocked(key)
    }

    // ------------------------------------------------------------------- loop

    /**
     * Advances the game by [frames] frames of 1/[GameContent.UPDATES_PER_SECOND] s each.
     * Normal play uses 1 (identical to the web version); offline catch-up uses bigger steps.
     */
    fun tick(frames: Int = 1) {
        require(frames >= 1)
        this.frames = frames
        days += applySpeed(1.0)
        if (autoPromote) doAutoPromote()
        // Re-pick the auto-learn skill once per second of game time, like the web version.
        if (tickCount % GameContent.UPDATES_PER_SECOND < frames) autoLearnTarget = pickAutoLearnSkill()
        if (autoLearn) autoLearnTarget?.let { currentSkill = it }

        currentJob.gainXp(applySpeed(xpGain(currentJob)))
        coins += applySpeed(income())
        currentSkill.gainXp(applySpeed(xpGain(currentSkill)))

        coins -= applySpeed(expense())
        if (coins < 0) goBankrupt()

        refreshRequirements()
        tickCount += frames
        this.frames = 1
    }

    private fun goBankrupt() {
        coins = 0.0
        currentProperty = items.getValue("Homeless")
        currentMisc.clear()
    }

    private fun doAutoPromote() {
        val category = GameContent.jobCategories.first { currentJob.name in it.members }.members
        val next = category.getOrNull(category.indexOf(currentJob.name) + 1) ?: return
        if (isUnlocked(next)) currentJob = jobs.getValue(next)
    }

    /** The unlocked, non-skipped skill with the lowest level (first wins on ties). */
    private fun pickAutoLearnSkill(): Skill? = skills.values
        .filter { isUnlocked(it.name) && it.name !in skippedSkills }
        .minByOrNull { it.level }

    // ---------------------------------------------------------------- actions

    fun selectTask(name: String) {
        if (!isUnlocked(name)) return
        when (val task = tasks.getValue(name)) {
            is Job -> currentJob = task
            is Skill -> currentSkill = task
        }
    }

    fun canAfford(item: Item) = coins >= expense(item)

    fun selectItem(name: String) {
        val item = items.getValue(name)
        if (item.isProperty) {
            if (canAfford(item)) currentProperty = item
        } else if (item in currentMisc) {
            currentMisc.remove(item)
        } else if (canAfford(item)) {
            currentMisc += item
        }
    }

    fun toggleSkip(name: String) {
        if (!skippedSkills.remove(name)) skippedSkills += name
        autoLearnTarget = pickAutoLearnSkill()
    }

    fun setAutoLearnEnabled(enabled: Boolean) {
        autoLearn = enabled
        autoLearnTarget = pickAutoLearnSkill()
    }

    fun canRebirthOne() = isUnlocked("Rebirth note 2")

    fun canRebirthTwo() = isUnlocked("Rebirth note 3")

    fun rebirthOne() {
        if (!canRebirthOne()) return
        rebirthOneCount += 1
        rebirthReset()
    }

    fun rebirthTwo() {
        if (!canRebirthTwo()) return
        rebirthTwoCount += 1
        evil += evilGain()
        rebirthReset()
        tasks.values.forEach { it.maxLevel = 0 }
    }

    private fun rebirthReset() {
        coins = 0.0
        days = GameContent.START_DAYS
        currentJob = jobs.getValue("Beggar")
        currentSkill = skills.getValue("Concentration")
        currentProperty = items.getValue("Homeless")
        currentMisc.clear()
        for (task in tasks.values) {
            if (task.level > task.maxLevel) task.maxLevel = task.level
            task.level = 0
            task.xp = 0.0
        }
        completedRequirements.retainAll(GameContent.permanentUnlocks)
        autoLearnTarget = pickAutoLearnSkill()
    }
}
