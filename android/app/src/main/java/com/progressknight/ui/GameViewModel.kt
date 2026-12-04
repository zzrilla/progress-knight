package com.progressknight.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.progressknight.game.Game
import com.progressknight.game.GameContent
import com.progressknight.game.SaveCodec
import com.progressknight.game.SaveStore
import com.progressknight.game.toGame
import com.progressknight.game.toSave
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class ThemeMode { System, Light, Dark }

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SaveStore(app.filesDir)
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private var game: Game = store.load()?.toGame() ?: Game()

    private val _ui = MutableStateFlow(game.snapshot())
    val ui: StateFlow<GameUi> = _ui.asStateFlow()

    private val _theme = MutableStateFlow(
        runCatching { ThemeMode.valueOf(prefs.getString("theme", null)!!) }.getOrDefault(ThemeMode.System),
    )
    val theme: StateFlow<ThemeMode> = _theme.asStateFlow()

    private val _keepScreenOn = MutableStateFlow(prefs.getBoolean("keepScreenOn", false))
    val keepScreenOn: StateFlow<Boolean> = _keepScreenOn.asStateFlow()

    /** Bumped after a rebirth so the UI can jump back to the Jobs tab. */
    private val _rebirths = MutableStateFlow(0)
    val rebirths: StateFlow<Int> = _rebirths.asStateFlow()

    private var loop: Job? = null

    /** Runs the simulation while the app is visible (the web version also only runs while open). */
    fun start() {
        if (loop?.isActive == true) return
        loop = viewModelScope.launch {
            val frameMs = 1000L / GameContent.UPDATES_PER_SECOND
            var ticks = 0
            var next = System.currentTimeMillis()
            while (isActive) {
                game.tick()
                publish()
                if (++ticks % (GameContent.UPDATES_PER_SECOND * 3) == 0) save()
                next += frameMs
                val wait = next - System.currentTimeMillis()
                if (wait > 0) delay(wait) else next = System.currentTimeMillis()
            }
        }
    }

    fun stop() {
        loop?.cancel()
        loop = null
        save()
    }

    private fun publish() {
        _ui.value = game.snapshot()
    }

    fun save() {
        runCatching { store.write(game.toSave()) }
    }

    private inline fun act(block: Game.() -> Unit) {
        game.block()
        publish()
    }

    fun selectTask(name: String) = act { selectTask(name) }
    fun selectItem(name: String) = act { selectItem(name) }
    fun toggleSkip(name: String) = act { toggleSkip(name) }
    fun togglePause() = act { paused = !paused }
    fun toggleTimeWarp() = act { timeWarpingEnabled = !timeWarpingEnabled }
    fun setAutoPromote(on: Boolean) = act { autoPromote = on }
    fun setAutoLearn(on: Boolean) = act { setAutoLearnEnabled(on) }

    fun rebirthOne() {
        act { rebirthOne() }
        _rebirths.value++
        save()
    }

    fun rebirthTwo() {
        act { rebirthTwo() }
        _rebirths.value++
        save()
    }

    fun exportSave(): String = SaveCodec.export(game.toSave())

    /** Returns true when the text was a valid save and has been loaded. */
    fun importSave(text: String): Boolean {
        val save = runCatching { SaveCodec.import(text) }.getOrNull() ?: return false
        game = save.toGame()
        publish()
        save()
        return true
    }

    fun hardReset() {
        store.delete()
        game = Game()
        publish()
        save()
        _rebirths.value++
    }

    fun setTheme(mode: ThemeMode) {
        _theme.value = mode
        prefs.edit().putString("theme", mode.name).apply()
    }

    fun setKeepScreenOn(on: Boolean) {
        _keepScreenOn.value = on
        prefs.edit().putBoolean("keepScreenOn", on).apply()
    }

    override fun onCleared() {
        save()
    }
}
