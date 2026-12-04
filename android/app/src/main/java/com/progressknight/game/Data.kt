package com.progressknight.game

// Static game content, ported 1:1 from the web version's js/main.js.

data class JobDef(val name: String, val maxXp: Double, val income: Double)

data class SkillDef(val name: String, val maxXp: Double, val effect: Double, val description: String)

data class ItemDef(val name: String, val expense: Double, val effect: Double, val description: String?)

data class Category(val name: String, val color: Long, val members: List<String>)

sealed interface Requirement {
    data class Tasks(val needs: List<Pair<String, Int>>) : Requirement
    data class Coins(val amount: Double) : Requirement
    data class Age(val years: Int) : Requirement
    data class Evil(val amount: Double) : Requirement
}

object GameContent {
    const val UPDATES_PER_SECOND = 20
    const val BASE_GAME_SPEED = 4.0
    const val BASE_LIFESPAN_DAYS = 365.0 * 70
    const val START_DAYS = 365.0 * 14

    val jobs: List<JobDef> = listOf(
        JobDef("Beggar", 50.0, 5.0),
        JobDef("Farmer", 100.0, 9.0),
        JobDef("Fisherman", 200.0, 15.0),
        JobDef("Miner", 400.0, 40.0),
        JobDef("Blacksmith", 800.0, 80.0),
        JobDef("Merchant", 1600.0, 150.0),

        JobDef("Squire", 100.0, 5.0),
        JobDef("Footman", 1000.0, 50.0),
        JobDef("Veteran footman", 10000.0, 120.0),
        JobDef("Knight", 100000.0, 300.0),
        JobDef("Veteran knight", 1000000.0, 1000.0),
        JobDef("Elite knight", 7500000.0, 3000.0),
        JobDef("Holy knight", 40000000.0, 15000.0),
        JobDef("Legendary knight", 150000000.0, 50000.0),

        JobDef("Student", 100000.0, 100.0),
        JobDef("Apprentice mage", 1000000.0, 1000.0),
        JobDef("Mage", 10000000.0, 7500.0),
        JobDef("Wizard", 100000000.0, 50000.0),
        JobDef("Master wizard", 10000000000.0, 250000.0),
        JobDef("Chairman", 1000000000000.0, 1000000.0),
    )

    val skills: List<SkillDef> = listOf(
        SkillDef("Concentration", 100.0, 0.01, "Skill xp"),
        SkillDef("Productivity", 100.0, 0.01, "Job xp"),
        SkillDef("Bargaining", 100.0, -0.01, "Expenses"),
        SkillDef("Meditation", 100.0, 0.01, "Happiness"),

        SkillDef("Strength", 100.0, 0.01, "Military pay"),
        SkillDef("Battle tactics", 100.0, 0.01, "Military xp"),
        SkillDef("Muscle memory", 100.0, 0.01, "Strength xp"),

        SkillDef("Mana control", 100.0, 0.01, "T.A.A. xp"),
        SkillDef("Immortality", 100.0, 0.01, "Longer lifespan"),
        SkillDef("Time warping", 100.0, 0.01, "Gamespeed"),
        SkillDef("Super immortality", 100.0, 0.01, "Longer lifespan"),

        SkillDef("Dark influence", 100.0, 0.01, "All xp"),
        SkillDef("Evil control", 100.0, 0.01, "Evil gain"),
        SkillDef("Intimidation", 100.0, -0.01, "Expenses"),
        SkillDef("Demon training", 100.0, 0.01, "All xp"),
        SkillDef("Blood meditation", 100.0, 0.01, "Evil gain"),
        SkillDef("Demon's wealth", 100.0, 0.002, "Job pay"),
    )

    val items: List<ItemDef> = listOf(
        ItemDef("Homeless", 0.0, 1.0, null),
        ItemDef("Tent", 15.0, 1.4, null),
        ItemDef("Wooden hut", 100.0, 2.0, null),
        ItemDef("Cottage", 750.0, 3.5, null),
        ItemDef("House", 3000.0, 6.0, null),
        ItemDef("Large house", 25000.0, 12.0, null),
        ItemDef("Small palace", 300000.0, 25.0, null),
        ItemDef("Grand palace", 5000000.0, 60.0, null),

        ItemDef("Book", 10.0, 1.5, "Skill xp"),
        ItemDef("Dumbbells", 50.0, 1.5, "Strength xp"),
        ItemDef("Personal squire", 200.0, 2.0, "Job xp"),
        ItemDef("Steel longsword", 1000.0, 2.0, "Military xp"),
        ItemDef("Butler", 7500.0, 1.5, "Happiness"),
        ItemDef("Sapphire charm", 50000.0, 3.0, "Magic xp"),
        ItemDef("Study desk", 1000000.0, 2.0, "Skill xp"),
        ItemDef("Library", 10000000.0, 1.5, "Skill xp"),
    )

    val jobCategories = listOf(
        Category("Common work", 0xFF55A630, listOf("Beggar", "Farmer", "Fisherman", "Miner", "Blacksmith", "Merchant")),
        Category(
            "Military", 0xFFE63946,
            listOf("Squire", "Footman", "Veteran footman", "Knight", "Veteran knight", "Elite knight", "Holy knight", "Legendary knight"),
        ),
        Category(
            "The Arcane Association", 0xFFC71585,
            listOf("Student", "Apprentice mage", "Mage", "Wizard", "Master wizard", "Chairman"),
        ),
    )

    val skillCategories = listOf(
        Category("Fundamentals", 0xFF6B7096, listOf("Concentration", "Productivity", "Bargaining", "Meditation")),
        Category("Combat", 0xFFFF704D, listOf("Strength", "Battle tactics", "Muscle memory")),
        Category("Magic", 0xFF9B6BB5, listOf("Mana control", "Immortality", "Time warping", "Super immortality")),
        Category(
            "Dark magic", 0xFFB0102A,
            listOf("Dark influence", "Evil control", "Intimidation", "Demon training", "Blood meditation", "Demon's wealth"),
        ),
    )

    val itemCategories = listOf(
        Category(
            "Properties", 0xFF219EBC,
            listOf("Homeless", "Tent", "Wooden hut", "Cottage", "House", "Large house", "Small palace", "Grand palace"),
        ),
        Category(
            "Misc", 0xFFB56576,
            listOf("Book", "Dumbbells", "Personal squire", "Steel longsword", "Butler", "Sapphire charm", "Study desk", "Library"),
        ),
    )

    val properties: Set<String> = itemCategories[0].members.toSet()
    val militaryJobs: Set<String> = jobCategories[1].members.toSet()
    val arcaneJobs: Set<String> = jobCategories[2].members.toSet()
    val magicSkills: Set<String> = skillCategories[2].members.toSet()
    val darkMagicSkills: Set<String> = skillCategories[3].members.toSet()

    /** Unlocks that survive a rebirth once earned. */
    val permanentUnlocks = setOf("Scheduling", "Shop", "Automation", "Quick task display")

    private fun itemExpense(name: String) = items.first { it.name == name }.expense

    private fun tasks(vararg needs: Pair<String, Int>) = Requirement.Tasks(needs.toList())

    /** Requirement for every unlockable thing, in the same order as the web version. */
    val requirements: Map<String, Requirement> = linkedMapOf(
        // Other
        "The Arcane Association" to tasks("Concentration" to 200, "Meditation" to 200),
        "Dark magic" to Requirement.Evil(1.0),
        "Shop" to Requirement.Coins(itemExpense("Tent") * 50),
        "Rebirth tab" to Requirement.Age(25),
        "Rebirth note 1" to Requirement.Age(45),
        "Rebirth note 2" to Requirement.Age(65),
        "Rebirth note 3" to Requirement.Age(200),
        "Evil info" to Requirement.Evil(1.0),
        "Time warping info" to tasks("Mage" to 10),
        "Automation" to Requirement.Age(20),
        "Quick task display" to Requirement.Age(20),

        // Common work
        "Beggar" to tasks(),
        "Farmer" to tasks("Beggar" to 10),
        "Fisherman" to tasks("Farmer" to 10),
        "Miner" to tasks("Strength" to 10, "Fisherman" to 10),
        "Blacksmith" to tasks("Strength" to 30, "Miner" to 10),
        "Merchant" to tasks("Bargaining" to 50, "Blacksmith" to 10),

        // Military
        "Squire" to tasks("Strength" to 5),
        "Footman" to tasks("Strength" to 20, "Squire" to 10),
        "Veteran footman" to tasks("Battle tactics" to 40, "Footman" to 10),
        "Knight" to tasks("Strength" to 100, "Veteran footman" to 10),
        "Veteran knight" to tasks("Battle tactics" to 150, "Knight" to 10),
        "Elite knight" to tasks("Strength" to 300, "Veteran knight" to 10),
        "Holy knight" to tasks("Mana control" to 500, "Elite knight" to 10),
        "Legendary knight" to tasks("Mana control" to 1000, "Battle tactics" to 1000, "Holy knight" to 10),

        // The Arcane Association
        "Student" to tasks("Concentration" to 200, "Meditation" to 200),
        "Apprentice mage" to tasks("Mana control" to 400, "Student" to 10),
        "Mage" to tasks("Mana control" to 700, "Apprentice mage" to 10),
        "Wizard" to tasks("Mana control" to 1000, "Mage" to 10),
        "Master wizard" to tasks("Mana control" to 1500, "Wizard" to 10),
        "Chairman" to tasks("Mana control" to 2000, "Master wizard" to 10),

        // Fundamentals
        "Concentration" to tasks(),
        "Productivity" to tasks("Concentration" to 5),
        "Bargaining" to tasks("Concentration" to 20),
        "Meditation" to tasks("Concentration" to 30, "Productivity" to 20),

        // Combat
        "Strength" to tasks(),
        "Battle tactics" to tasks("Concentration" to 20),
        "Muscle memory" to tasks("Concentration" to 30, "Strength" to 30),

        // Magic
        "Mana control" to tasks("Concentration" to 200, "Meditation" to 200),
        "Immortality" to tasks("Apprentice mage" to 10),
        "Time warping" to tasks("Mage" to 10),
        "Super immortality" to tasks("Chairman" to 1000),

        // Dark magic
        "Dark influence" to Requirement.Evil(1.0),
        "Evil control" to Requirement.Evil(1.0),
        "Intimidation" to Requirement.Evil(1.0),
        "Demon training" to Requirement.Evil(25.0),
        "Blood meditation" to Requirement.Evil(75.0),
        "Demon's wealth" to Requirement.Evil(500.0),

        // Properties
        "Homeless" to Requirement.Coins(0.0),
        "Tent" to Requirement.Coins(0.0),
        "Wooden hut" to Requirement.Coins(itemExpense("Wooden hut") * 100),
        "Cottage" to Requirement.Coins(itemExpense("Cottage") * 100),
        "House" to Requirement.Coins(itemExpense("House") * 100),
        "Large house" to Requirement.Coins(itemExpense("Large house") * 100),
        "Small palace" to Requirement.Coins(itemExpense("Small palace") * 100),
        "Grand palace" to Requirement.Coins(itemExpense("Grand palace") * 100),

        // Misc
        "Book" to Requirement.Coins(0.0),
        "Dumbbells" to Requirement.Coins(itemExpense("Dumbbells") * 100),
        "Personal squire" to Requirement.Coins(itemExpense("Personal squire") * 100),
        "Steel longsword" to Requirement.Coins(itemExpense("Steel longsword") * 100),
        "Butler" to Requirement.Coins(itemExpense("Butler") * 100),
        "Sapphire charm" to Requirement.Coins(itemExpense("Sapphire charm") * 100),
        "Study desk" to Requirement.Coins(itemExpense("Study desk") * 100),
        "Library" to Requirement.Coins(itemExpense("Library") * 100),
    )

    val tooltips: Map<String, String> = mapOf(
        "Beggar" to "Struggle day and night for a couple of copper coins. It feels like you are at the brink of death each day.",
        "Farmer" to "Plow the fields and grow the crops. It's not much but it's honest work.",
        "Fisherman" to "Reel in various fish and sell them for a handful of coins. A relaxing but still a poor paying job.",
        "Miner" to "Delve into dangerous caverns and mine valuable ores. The pay is quite meager compared to the risk involved.",
        "Blacksmith" to "Smelt ores and carefully forge weapons for the military. A respectable and OK paying commoner job.",
        "Merchant" to "Travel from town to town, bartering fine goods. The job pays decently well and is a lot less manually-intensive.",

        "Squire" to "Carry around your knight's shield and sword along the battlefield. Very meager pay but the work experience is quite valuable.",
        "Footman" to "Put down your life to battle with enemy soldiers. A courageous, respectable job but you are still worthless in the grand scheme of things.",
        "Veteran footman" to "More experienced and useful than the average footman, take out the enemy forces in battle with your might. The pay is not that bad.",
        "Knight" to "Slash and pierce through enemy soldiers with ease, while covered in steel from head to toe. A decently paying and very respectable job.",
        "Veteran knight" to "Utilising your unmatched combat ability, slaugher enemies effortlessly. Most footmen in the military would never be able to acquire such a well paying job like this.",
        "Elite knight" to "Obliterate squadrons of enemy soldiers in one go with extraordinary proficiency, while equipped with the finest gear. Such a feared unit on the battlefield is paid extremely well.",
        "Holy knight" to "Collapse entire armies in mere seconds with your magically imbued blade. The handful of elite knights who attain this level of power are showered with coins.",
        "Legendary knight" to "Feared worldwide, obliterate entire nations in a blink of an eye. Roughly every century, only one holy knight is worthy of receiving such an esteemed title.",

        "Student" to "Study the theory of mana and practice basic spells. There is minor pay to cover living costs, however, this is a necessary stage in becoming a mage.",
        "Apprentice mage" to "Under the supervision of a mage, perform basic spells against enemies in battle. Generous pay will be provided to cover living costs.",
        "Mage" to "Turn the tides of battle through casting intermediate spells and mentor other apprentices. The pay for this particular job is extremely high.",
        "Wizard" to "Utilise advanced spells to ravage and destroy entire legions of enemy soldiers. Only a small percentage of mages deserve to attain this role and are rewarded with an insanely high pay.",
        "Master wizard" to "Blessed with unparalleled talent, perform unbelievable feats with magic at will. It is said that a master wizard has enough destructive power to wipe an empire off the map.",
        "Chairman" to "Spend your days administrating The Arcane Association and investigate the concepts of true immortality. The chairman receives ludicrous amounts of pay daily.",

        "Concentration" to "Improve your learning speed through practising intense concentration activities.",
        "Productivity" to "Learn to procrastinate less at work and receive more job experience per day.",
        "Bargaining" to "Study the tricks of the trade and persuasive skills to lower any type of expense.",
        "Meditation" to "Fill your mind with peace and tranquility to tap into greater happiness from within.",

        "Strength" to "Condition your body and strength through harsh training. Stronger individuals are paid more in the military.",
        "Battle tactics" to "Create and revise battle strategies, improving experience gained in the military.",
        "Muscle memory" to "Strengthen your neurons through habit and repetition, improving strength gains throughout the body.",

        "Mana control" to "Strengthen your mana channels throughout your body, aiding you in becoming a more powerful magical user.",
        "Immortality" to "Lengthen your lifespan through the means of magic. However, is this truly the immortality you have tried seeking for...?",
        "Time warping" to "Bend space and time through forbidden techniques, resulting in a faster gamespeed.",
        "Super immortality" to "Through harnessing ancient, forbidden techniques, lengthen your lifespan drastically beyond comprehension.",

        "Dark influence" to "Encompass yourself with formidable power bestowed upon you by evil, allowing you to pick up and absorb any job or skill with ease.",
        "Evil control" to "Tame the raging and growing evil within you, improving evil gain in-between rebirths.",
        "Intimidation" to "Learn to emit a devilish aura which strikes extreme fear into other merchants, forcing them to give you heavy discounts.",
        "Demon training" to "A mere human body is too feeble and weak to withstand evil. Train with forbidden methods to slowly manifest into a demon, capable of absorbing knowledge rapidly.",
        "Blood meditation" to "Grow and culture the evil within you through the sacrifise of other living beings, drastically increasing evil gain.",
        "Demon's wealth" to "Through the means of dark magic, multiply the raw matter of the coins you receive from your job.",

        "Homeless" to "Sleep on the uncomfortable, filthy streets while almost freezing to death every night. It cannot get any worse than this.",
        "Tent" to "A thin sheet of tattered cloth held up by a couple of feeble, wooden sticks. Horrible living conditions but at least you have a roof over your head.",
        "Wooden hut" to "Shabby logs and dirty hay glued together with horse manure. Much more sturdy than a tent, however, the stench isn't very pleasant.",
        "Cottage" to "Structured with a timber frame and a thatched roof. Provides decent living conditions for a fair price.",
        "House" to "A building formed from stone bricks and sturdy timber, which contains a few rooms. Although quite expensive, it is a comfortable abode.",
        "Large house" to "Much larger than a regular house, which boasts even more rooms and multiple floors. The building is quite spacious but comes with a hefty price tag.",
        "Small palace" to "A very rich and meticulously built structure rimmed with fine metals such as silver. Extremely high expenses to maintain for a lavish lifestyle.",
        "Grand palace" to "A grand residence completely composed of gold and silver. Provides the utmost luxurious and comfortable living conditions possible for a ludicrous price.",

        "Book" to "A place to write down all your thoughts and discoveries, allowing you to learn a lot more quickly.",
        "Dumbbells" to "Heavy tools used in strenuous exercise to toughen up and accumulate strength even faster than before.",
        "Personal squire" to "Assists you in completing day to day activities, giving you more time to be productive at work.",
        "Steel longsword" to "A fine blade used to slay enemies even quicker in combat and therefore gain more experience.",
        "Butler" to "Keeps your household clean at all times and also prepares three delicious meals per day, leaving you in a happier, stress-free mood.",
        "Sapphire charm" to "Embedded with a rare sapphire, this charm activates more mana channels within your body, providing a much easier time learning magic.",
        "Study desk" to "A dedicated area which provides many fine stationary and equipment designed for furthering your progress in research.",
        "Library" to "Stores a collection of books, each containing vast amounts of information from basic life skills to complex magic spells.",
    )
}
