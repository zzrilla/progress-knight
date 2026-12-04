package com.progressknight.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class GameTest {

    /**
     * Scripted playthrough. The same script is run against the original web game
     * (android/scripts/parity.js); set PARITY_OUT to dump the result for comparison.
     */
    private fun scenario(): Game {
        val g = Game()
        g.tick() // the web version runs one update on page load
        fun run(n: Int) = repeat(n) { g.tick() }
        run(3000)
        g.selectTask("Strength")
        run(3000)
        g.selectTask("Farmer")
        g.selectItem("Tent")
        g.selectItem("Book")
        run(5000)
        g.autoPromote = true
        g.setAutoLearnEnabled(true)
        run(20000)
        return g
    }

    private fun Game.summary(): String = buildString {
        append("coins=").append(coins.toLong()).append('\n')
        append("days=").append(String.format("%.4f", days)).append('\n')
        append("job=").append(currentJob.name).append(" skill=").append(currentSkill.name).append('\n')
        append("property=").append(currentProperty.name).append(" misc=").append(currentMisc.joinToString { it.name }).append('\n')
        for (t in tasks.values) append(t.name).append('=').append(t.level).append('/').append(t.xp.toLong()).append('\n')
    }

    @Test
    fun scenarioProgresses() {
        val g = scenario()
        System.getenv("PARITY_OUT")?.let { File(it).writeText(g.summary()) }
        assertTrue(g.jobs.getValue("Beggar").level >= 10)
        assertTrue(g.isUnlocked("Farmer"))
        assertTrue(g.age() > 14)
    }

    @Test
    fun bankruptcyResetsLifestyle() {
        val g = Game()
        g.coins = 1000.0
        g.selectItem("Tent")
        g.selectItem("Book")
        g.coins = 0.0
        g.selectTask("Beggar")
        repeat(50) { g.tick() }
        assertEquals("Homeless", g.currentProperty.name)
        assertTrue(g.currentMisc.isEmpty())
    }

    @Test
    fun rebirthKeepsMaxLevelsAndPermanentUnlocks() {
        val g = Game()
        g.jobs.getValue("Beggar").level = 42
        g.days = 365.0 * 66
        g.coins = 1e6
        g.tick()
        assertTrue(g.canRebirthOne() && g.isUnlocked("Shop"))
        g.rebirthOne()
        assertEquals(0, g.jobs.getValue("Beggar").level)
        assertEquals(42, g.jobs.getValue("Beggar").maxLevel)
        assertEquals(1, g.rebirthOneCount)
        assertTrue("Shop" in g.completedRequirements)
        assertFalse("Rebirth tab" in g.completedRequirements)
        assertEquals(14, g.age())
    }

    @Test
    fun evilRebirthClearsMaxLevels() {
        val g = Game()
        g.jobs.getValue("Farmer").maxLevel = 30
        g.days = 365.0 * 201
        g.skills.getValue("Immortality").level = 10_000 // lifespan beyond 200 years
        g.tick()
        assertTrue(g.canRebirthTwo())
        g.rebirthTwo()
        assertEquals(1.0, g.evil, 1e-9)
        assertEquals(0, g.jobs.getValue("Farmer").maxLevel)
        assertTrue(g.isUnlocked("Dark magic"))
    }

    @Test
    fun deathStopsTime() {
        val g = Game()
        g.days = g.lifespan() + 100
        g.tick()
        assertFalse(g.isAlive())
        assertEquals(0.0, g.gameSpeed(), 0.0)
    }

    @Test
    fun coinFormatting() {
        assertEquals(listOf("0c"), coinParts(0.0).map { it.text })
        assertEquals(listOf("1g", "2s", "3c"), coinParts(10203.0).map { it.text })
        assertEquals(listOf("1.5k" + "p"), coinParts(1.5e9).map { it.text })
        assertEquals("1.2M", formatNumber(1_234_567.0))
        assertEquals("950", formatNumber(950.0))
    }
}

class OfflineTest {
    private fun earlyGame(): Game = Game().apply {
        tick()
        repeat(3000) { tick() }
        selectTask("Strength")
        repeat(3000) { tick() }
        autoPromote = true
        setAutoLearnEnabled(true)
    }

    @Test
    fun offlineMatchesPlayingClosely() {
        val played = earlyGame()
        val offline = earlyGame()
        val seconds = 30 * 60L
        repeat((seconds * GameContent.UPDATES_PER_SECOND).toInt()) { played.tick() }
        val report = Offline.simulate(offline, seconds)

        assertEquals(played.days, offline.days, 1.0)
        for ((name, task) in played.tasks) {
            val diff = kotlin.math.abs(task.level - offline.tasks.getValue(name).level)
            assertTrue("$name: ${task.level} vs ${offline.tasks.getValue(name).level}", diff <= maxOf(2, task.level / 20))
        }
        assertTrue(report.levelUps.isNotEmpty())
        assertTrue(report.daysPassed > 0)
    }

    @Test
    fun longAbsenceIsCappedAndFast() {
        val g = earlyGame()
        val start = System.nanoTime()
        val report = Offline.simulate(g, 7 * 24 * 3600L)
        val ms = (System.nanoTime() - start) / 1_000_000
        assertTrue(report.capped)
        assertTrue("took $ms ms", ms < 3000)
    }

    @Test
    fun pausedGameDoesNotAdvance() {
        val g = earlyGame()
        g.paused = true
        val days = g.days
        val report = Offline.simulate(g, 3600)
        assertEquals(days, g.days, 0.0)
        assertTrue(report.levelUps.isEmpty())
    }

    @Test
    fun deathIsReported() {
        val g = earlyGame()
        g.days = g.lifespan() - 10
        val report = Offline.simulate(g, 3600)
        assertTrue(report.died)
        assertFalse(g.isAlive())
    }
}
