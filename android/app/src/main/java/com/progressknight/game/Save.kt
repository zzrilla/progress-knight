package com.progressknight.game

import android.util.AtomicFile
import android.util.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File

@Serializable
data class TaskSave(val level: Int = 0, val maxLevel: Int = 0, val xp: Double = 0.0)

@Serializable
data class SaveData(
    val version: Int = 1,
    val coins: Double = 0.0,
    val days: Double = GameContent.START_DAYS,
    val evil: Double = 0.0,
    val paused: Boolean = false,
    val timeWarpingEnabled: Boolean = true,
    val rebirthOneCount: Int = 0,
    val rebirthTwoCount: Int = 0,
    val currentJob: String = "Beggar",
    val currentSkill: String = "Concentration",
    val currentProperty: String = "Homeless",
    val currentMisc: List<String> = emptyList(),
    val tasks: Map<String, TaskSave> = emptyMap(),
    val completedRequirements: Set<String> = emptySet(),
    val autoPromote: Boolean = false,
    val autoLearn: Boolean = false,
    val skippedSkills: Set<String> = emptySet(),
    /** Wall-clock time (epoch ms) of this save; used for offline progress. 0 = unknown. */
    val lastSeen: Long = 0,
)

private val json = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun Game.toSave(lastSeen: Long = 0) = SaveData(
    lastSeen = lastSeen,
    coins = coins,
    days = days,
    evil = evil,
    paused = paused,
    timeWarpingEnabled = timeWarpingEnabled,
    rebirthOneCount = rebirthOneCount,
    rebirthTwoCount = rebirthTwoCount,
    currentJob = currentJob.name,
    currentSkill = currentSkill.name,
    currentProperty = currentProperty.name,
    currentMisc = currentMisc.map { it.name },
    tasks = tasks.mapValues { (_, t) -> TaskSave(t.level, t.maxLevel, t.xp) },
    completedRequirements = completedRequirements.toSet(),
    autoPromote = autoPromote,
    autoLearn = autoLearn,
    skippedSkills = skippedSkills.toSet(),
)

/** Builds a game from a save, ignoring anything that no longer exists. */
fun SaveData.toGame(): Game = Game().also { g ->
    g.coins = coins.finiteOr(0.0)
    g.days = days.finiteOr(GameContent.START_DAYS)
    g.evil = evil.finiteOr(0.0)
    g.paused = paused
    g.timeWarpingEnabled = timeWarpingEnabled
    g.rebirthOneCount = rebirthOneCount
    g.rebirthTwoCount = rebirthTwoCount
    for ((name, s) in tasks) {
        val task = g.tasks[name] ?: continue
        task.level = s.level.coerceAtLeast(0)
        task.maxLevel = s.maxLevel.coerceAtLeast(0)
        task.xp = s.xp.finiteOr(0.0)
    }
    g.jobs[currentJob]?.let { g.currentJob = it }
    g.skills[currentSkill]?.let { g.currentSkill = it }
    g.items[currentProperty]?.takeIf { it.isProperty }?.let { g.currentProperty = it }
    currentMisc.mapNotNull { g.items[it] }.filterNot { it.isProperty }.distinct().forEach { g.currentMisc += it }
    g.completedRequirements += completedRequirements.filter { it in GameContent.requirements }
    g.autoPromote = autoPromote
    g.autoLearn = autoLearn
    g.skippedSkills += skippedSkills.filter { it in g.skills }
}

private fun Double.finiteOr(fallback: Double) = if (isFinite()) this else fallback

object SaveCodec {
    fun encode(save: SaveData): String = json.encodeToString(SaveData.serializer(), save)

    fun decode(text: String): SaveData = json.decodeFromString(SaveData.serializer(), text)

    /** Shareable save string: base64 of the JSON save, same idea as the web version's export. */
    fun export(save: SaveData): String =
        Base64.encodeToString(encode(save).toByteArray(), Base64.NO_WRAP)

    /**
     * Accepts an exported string from this app or from the web version of Progress Knight
     * (base64 or raw JSON). Throws if it is not a recognisable save.
     */
    fun import(text: String): SaveData {
        val trimmed = text.trim()
        val raw = if (trimmed.startsWith("{")) trimmed else
            String(Base64.decode(trimmed, Base64.DEFAULT))
        val root = json.parseToJsonElement(raw).jsonObject
        return if ("taskData" in root) fromWebSave(root) else decode(raw)
    }

    /** Converts the web version's JSON.stringify(gameData) into our save format. */
    private fun fromWebSave(root: JsonObject): SaveData {
        fun JsonElement?.num(default: Double) = (this as? kotlinx.serialization.json.JsonPrimitive)?.doubleOrNull ?: default
        fun JsonElement?.bool(default: Boolean) = (this as? kotlinx.serialization.json.JsonPrimitive)?.booleanOrNull ?: default
        fun JsonElement?.name(): String? = (this as? JsonObject)?.get("name")?.jsonPrimitive?.content

        val tasks = root["taskData"]!!.jsonObject.mapValues { (_, v) ->
            val o = v.jsonObject
            TaskSave(o["level"].num(0.0).toInt(), o["maxLevel"].num(0.0).toInt(), o["xp"].num(0.0))
        }
        val completed = (root["requirements"] as? JsonObject)
            ?.filter { (_, v) -> (v as? JsonObject)?.get("completed").bool(false) }
            ?.keys.orEmpty()
        val misc = (root["currentMisc"] as? kotlinx.serialization.json.JsonArray)
            ?.mapNotNull { it.name() }.orEmpty()

        return SaveData(
            coins = root["coins"].num(0.0),
            days = root["days"].num(GameContent.START_DAYS),
            evil = root["evil"].num(0.0),
            paused = root["paused"].bool(false),
            timeWarpingEnabled = root["timeWarpingEnabled"].bool(true),
            rebirthOneCount = root["rebirthOneCount"].num(0.0).toInt(),
            rebirthTwoCount = root["rebirthTwoCount"].num(0.0).toInt(),
            currentJob = root["currentJob"].name() ?: "Beggar",
            currentSkill = root["currentSkill"].name() ?: "Concentration",
            currentProperty = root["currentProperty"].name() ?: "Homeless",
            currentMisc = misc,
            tasks = tasks,
            completedRequirements = completed.toSet(),
        )
    }
}

/** Stores the save as JSON in the app's private storage, written atomically. */
class SaveStore(dir: File) {
    private val file = AtomicFile(File(dir, "save.json"))

    fun load(): SaveData? = runCatching {
        SaveCodec.decode(file.readFully().decodeToString())
    }.getOrNull()

    fun write(save: SaveData) {
        val stream = file.startWrite()
        try {
            stream.write(SaveCodec.encode(save).toByteArray())
            file.finishWrite(stream)
        } catch (e: Exception) {
            file.failWrite(stream)
            throw e
        }
    }

    fun delete() = file.delete()
}
