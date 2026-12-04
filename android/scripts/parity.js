// Runs the scripted playthrough from GameTest.scenario() against the original web game
// in headless Chromium and prints the same summary, so the Kotlin port can be diffed.
// Usage: node android/scripts/parity.js  (from the repo root; needs Playwright)
const path = require('path')
const { chromium } = require('playwright')

;(async () => {
    const browser = await chromium.launch()
    const page = await browser.newPage()
    // Drive updates by hand instead of with timers; skip the CDN stylesheet.
    await page.addInitScript(() => {
        Object.defineProperty(window, 'setInterval', { value: () => 0, writable: false })
    })
    await page.route(/^https?:/, route => route.abort())
    await page.goto('file://' + path.resolve(__dirname, '../../index.html'))
    const out = await page.evaluate(() => {
        let counter = 1
        const run = n => {
            for (let i = 0; i < n; i++) {
                if (counter % 20 == 0) setSkillWithLowestMaxXp()
                update()
                counter++
            }
        }
        run(3000)
        setTask('Strength')
        run(3000)
        setTask('Farmer')
        setProperty('Tent')
        setMisc('Book')
        run(5000)
        autoPromoteElement.checked = true
        autoLearnElement.checked = true
        run(20000)
        const g = gameData
        let s = ''
        s += 'coins=' + Math.trunc(g.coins) + '\n'
        s += 'days=' + g.days.toFixed(4) + '\n'
        s += 'job=' + g.currentJob.name + ' skill=' + g.currentSkill.name + '\n'
        s += 'property=' + g.currentProperty.name + ' misc=' + g.currentMisc.map(m => m.name).join(', ') + '\n'
        for (const k in g.taskData) s += k + '=' + g.taskData[k].level + '/' + Math.trunc(g.taskData[k].xp) + '\n'
        return s
    })
    process.stdout.write(out)
    await browser.close()
})()
