package com.progressknight.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.progressknight.game.Game
import com.progressknight.game.GameContent
import com.progressknight.game.Offline
import com.progressknight.game.OfflineReport
import com.progressknight.game.SaveCodec
import com.progressknight.game.SaveStore
import com.progressknight.game.toGame
import com.progressknight.game.toSave
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ThemeMode { System, Light, Dark }

class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SaveStore(app.filesDir)
    private val prefs = app.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val loaded = store.load()
    private var game: Game = loaded?.toGame() ?: Game()

    /** When the game last ran (epoch ms); the gap until the next start is offline time. */
    private var lastSeen: Long = loaded?.lastSeen?.takeIf { it > 0 } ?: System.currentTimeMillis()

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

    private val _offline = MutableStateFlow<OfflineReport?>(null)
    /** Summary of progress made while the app was closed, shown once then dismissed. */
    val offline: StateFlow<OfflineReport?> = _offline.asStateFlow()

    private val _catchingUp = MutableStateFlow(false)
    val catchingUp: StateFlow<Boolean> = _catchingUp.asStateFlow()

    private var loop: Job? = null

    /** Catches up on offline time, then runs the simulation while the app is visible. */
    fun start() {
        if (loop?.isActive == true) return
        loop = viewModelScope.launch {
            catchUp()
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
        if (!_catchingUp.value) save()
    }

    fun dismissOffline() {
        _offline.value = null
    }

    /**
     * Simulates the time since [lastSeen] on a copy of the game, off the main thread, then
     * swaps it in. If the app is closed mid-way nothing is applied and the next start retries.
     */
    private suspend fun catchUp() {
        val now = System.currentTimeMillis()
        val away = (now - lastSeen) / 1000
        if (away < 5 || game.paused) {
            lastSeen = now
            return
        }
        _catchingUp.value = true
        try {
            val copy = game.toSave().toGame()
            val report = withContext(Dispatchers.Default) { Offline.simulate(copy, away) }
            game = copy
            lastSeen = now
            publish()
            save()
            val changed = report.levelUps.isNotEmpty() || report.coinsAfter != report.coinsBefore || report.died
            if (away >= Offline.SUMMARY_AFTER_SECONDS && changed) _offline.value = report
        } finally {
            _catchingUp.value = false
        }
    }

    private fun publish() {
        _ui.value = game.snapshot()
    }

    fun save() {
        lastSeen = System.currentTimeMillis()
        runCatching { store.write(game.toSave(lastSeen)) }
    }

    private inline fun act(block: Game.() -> Unit) {
        if (_catchingUp.value) return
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

    fun exportSave(): String = SaveCodec.export(game.toSave(System.currentTimeMillis()))

    /** Returns true when the text was a valid save and has been loaded. */
    fun importSave(text: String): Boolean {
        if (_catchingUp.value) return false
        val save = runCatching { SaveCodec.import(text) }.getOrNull() ?: return false
        game = save.toGame()
        publish()
        save()
        return true
    }

    fun hardReset() {
        if (_catchingUp.value) return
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
        if (!_catchingUp.value) save()
    }
}
