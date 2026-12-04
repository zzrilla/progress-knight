package com.progressknight.ui

import androidx.compose.runtime.Immutable
import com.progressknight.game.Category
import com.progressknight.game.Game
import com.progressknight.game.GameContent
import com.progressknight.game.Job
import com.progressknight.game.Requirement
import com.progressknight.game.Skill
import com.progressknight.game.Task
import com.progressknight.game.formatNumber
import java.util.Locale

@Immutable
data class TaskRow(
    val name: String,
    val color: Long,
    val isJob: Boolean,
    val level: Int,
    val maxLevel: Int,
    val progress: Float,
    val xpPerDay: Double,
    val xpLeft: Double,
    /** Income per day for jobs. */
    val income: Double,
    /** Effect text for skills, e.g. "x1.25 Skill xp". */
    val effect: String,
    val selected: Boolean,
    val skipped: Boolean,
)

@Immutable
data class LockedHint(val name: String, val text: String, val coins: Double?)

@Immutable
data class TaskSection(val name: String, val color: Long, val rows: List<TaskRow>, val next: LockedHint?)

@Immutable
data class ItemRow(
    val name: String,
    val color: Long,
    val isProperty: Boolean,
    val active: Boolean,
    val affordable: Boolean,
    val effect: String,
    val expense: Double,
)

@Immutable
data class ItemSection(val name: String, val color: Long, val rows: List<ItemRow>, val next: LockedHint?)

@Immutable
data class GameUi(
    val age: Int,
    val day: Int,
    val lifespanYears: Int,
    val lifeProgress: Float,
    val alive: Boolean,
    val paused: Boolean,
    val coins: Double,
    val income: Double,
    val expense: Double,
    val happiness: Double,
    val evil: Double,
    val evilGain: Double,
    val evilUnlocked: Boolean,
    val timeWarpUnlocked: Boolean,
    val timeWarpEnabled: Boolean,
    val timeWarp: Double,
    val currentJob: TaskRow,
    val currentSkill: TaskRow,
    val automationUnlocked: Boolean,
    val autoPromote: Boolean,
    val autoLearn: Boolean,
    val shopUnlocked: Boolean,
    val amuletUnlocked: Boolean,
    val note1: Boolean,
    val note2: Boolean,
    val note3: Boolean,
    val jobSections: List<TaskSection>,
    val skillSections: List<TaskSection>,
    val itemSections: List<ItemSection>,
)

private fun Game.taskRow(task: Task, color: Long) = TaskRow(
    name = task.name,
    color = color,
    isJob = task is Job,
    level = task.level,
    maxLevel = task.maxLevel,
    progress = task.progress(),
    xpPerDay = xpGain(task),
    xpLeft = task.xpLeft(),
    income = if (task is Job) income(task) else 0.0,
    effect = if (task is Skill) {
        String.format(Locale.US, "x%.2f %s", skillEffect(task), task.def.description)
    } else "",
    selected = task == currentJob || task == currentSkill,
    skipped = task.name in skippedSkills,
)

private fun Game.colorOf(name: String): Long =
    (GameContent.jobCategories + GameContent.skillCategories).first { name in it.members }.color

/** First locked entry of a category and what it still needs, like the web "Required:" row. */
private fun Game.nextLocked(category: Category): LockedHint? {
    val name = category.members.firstOrNull { !isUnlocked(it) } ?: return null
    return when (val req = GameContent.requirements.getValue(name)) {
        is Requirement.Tasks -> {
            val text = req.needs
                .filter { (task, level) -> tasks.getValue(task).level < level }
                .joinToString("  ·  ") { (task, level) ->
                    "$task ${formatNumber(tasks.getValue(task).level.toDouble())}/${formatNumber(level.toDouble())}"
                }
            LockedHint(name, text, null)
        }
        is Requirement.Evil -> LockedHint(name, "${formatNumber(req.amount)} evil", null)
        is Requirement.Coins -> LockedHint(name, "", req.amount)
        is Requirement.Age -> LockedHint(name, "Age ${req.years}", null)
    }
}

private fun Game.taskSections(categories: List<Category>) = categories
    .filter { isUnlocked(it.name) }
    .map { cat ->
        TaskSection(
            name = cat.name,
            color = cat.color,
            rows = cat.members.filter { isUnlocked(it) }.map { taskRow(tasks.getValue(it), cat.color) },
            next = nextLocked(cat),
        )
    }

fun Game.snapshot(): GameUi {
    val lifespan = lifespan()
    val alive = isAlive()
    return GameUi(
        age = age(),
        day = dayOfYear(),
        lifespanYears = (lifespan / 365).toInt(),
        lifeProgress = (days / lifespan).toFloat().coerceIn(0f, 1f),
        alive = alive,
        paused = paused,
        coins = coins,
        income = income(),
        expense = expense(),
        happiness = happiness(),
        evil = evil,
        evilGain = evilGain(),
        evilUnlocked = isUnlocked("Evil info"),
        timeWarpUnlocked = isUnlocked("Time warping info"),
        timeWarpEnabled = timeWarpingEnabled,
        timeWarp = timeWarpMultiplier(),
        currentJob = taskRow(currentJob, colorOf(currentJob.name)),
        currentSkill = taskRow(currentSkill, colorOf(currentSkill.name)),
        automationUnlocked = isUnlocked("Automation"),
        autoPromote = autoPromote,
        autoLearn = autoLearn,
        shopUnlocked = isUnlocked("Shop"),
        amuletUnlocked = isUnlocked("Rebirth tab"),
        note1 = isUnlocked("Rebirth note 1"),
        note2 = isUnlocked("Rebirth note 2"),
        note3 = isUnlocked("Rebirth note 3"),
        jobSections = taskSections(GameContent.jobCategories),
        skillSections = taskSections(GameContent.skillCategories),
        itemSections = GameContent.itemCategories.map { cat ->
            ItemSection(
                name = cat.name,
                color = cat.color,
                rows = cat.members.filter { isUnlocked(it) }.map { name ->
                    val item = items.getValue(name)
                    ItemRow(
                        name = name,
                        color = cat.color,
                        isProperty = item.isProperty,
                        active = isActive(item),
                        affordable = canAfford(item),
                        effect = String.format(
                            Locale.US, "x%.1f %s", item.def.effect, item.def.description ?: "Happiness",
                        ),
                        expense = expense(item),
                    )
                },
                next = nextLocked(cat),
            )
        },
    )
}
