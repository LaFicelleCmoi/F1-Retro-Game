package com.f1.game

import kotlin.math.abs
import kotlin.random.Random

/** Règles de la course. Ne dépend ni de l'affichage ni du clavier, donc testable sans fenêtre. */
class GameWorld(
    highScore: Int = 0,
    private val stats: CarStats = CarStats(),
    private val random: Random = Random.Default,
    private val onNewHighScore: (Int) -> Unit = {},
) {
    enum class State { STARTING, RACING, CRASHED }

    val road = Road(random)
    val spawner = Spawner(road, random)
    val events = EventDirector(random)
    val player = PlayerF1(PLAYER_START_X, PLAYER_START_Y, stats)
    val tyres = mutableListOf<Tyre>()
    var boss: Boss? = null
        private set

    var state = State.STARTING
        private set
    var highScore = highScore
        private set
    var isNewRecord = false
        private set
    var score = 0f
        private set

    /** Pièces gagnées pendant cette course. */
    var coins = 0
        private set

    /** Distance parcourue par les adversaires depuis le départ : fait tourner leurs roues. */
    var rivalDistance = 0f
        private set

    /** Nombre de feux allumés, puis [GREEN_LIGHT_PHASE] au feu vert. */
    var startPhase = 0
        private set
    var gantryY = GANTRY_START_Y
        private set

    /** Dernier bonus de dépassement risqué, et son temps d'affichage restant en secondes. */
    var riskyBonus = 0
        private set
    var bonusTimer = 0f
        private set

    /** Annonce affichée au milieu de l'écran, et son temps restant en secondes. */
    var announcement = ""
        private set
    var announcementTimer = 0f
        private set

    val isGantryVisible: Boolean get() = gantryY > OFF_SCREEN_GANTRY_Y
    val isOffRoad: Boolean get() = road.isOffRoad(player.centerX, player.y + player.height / 2f)

    /** Vitesse actuelle : elle monte peu à peu selon l'accélération de la voiture. */
    private var speed = 0f
    private var startTimer = 0f
    private var bossTimer = 0f
    private var nextBossLevel = 1

    private val bossAttacks = object : Boss.Attacks {
        override fun dropOil(x: Float, y: Float) = spawner.dropOil(x - road.centerAt(y), y)

        override fun throwTyre(x: Float, y: Float) {
            val fallTime = (y - player.y) / Tyre.FALL_SPEED
            val drift = ((player.centerX - x) / fallTime).coerceIn(-MAX_TYRE_DRIFT, MAX_TYRE_DRIFT)
            tyres += Tyre(x - 17f, y, drift)
        }
    }

    fun update(delta: Float, input: PlayerInput) {
        when (state) {
            State.STARTING -> updateStartLights(delta)
            State.RACING -> updateRace(delta, input)
            State.CRASHED -> Unit
        }
        bonusTimer = (bonusTimer - delta).coerceAtLeast(0f)
        announcementTimer = (announcementTimer - delta).coerceAtLeast(0f)
    }

    fun restart() {
        road.reset()
        rivalDistance = 0f
        speed = 0f
        spawner.reset()
        events.reset()
        player.reset(PLAYER_START_X, PLAYER_START_Y)
        tyres.clear()
        boss = null
        bossTimer = 0f
        nextBossLevel = 1
        state = State.STARTING
        startPhase = 0
        startTimer = 0f
        isNewRecord = false
        score = 0f
        coins = 0
        bonusTimer = 0f
        announcementTimer = 0f
        gantryY = GANTRY_START_Y
    }

    /** Fait venir le boss de niveau [level]. */
    fun startBoss(level: Int = nextBossLevel) {
        boss = Boss(level, random)
        nextBossLevel = level + 1
        bossTimer = 0f
        announce("BOSS NIVEAU $level !")
    }

    private fun updateStartLights(delta: Float) {
        startTimer += delta
        if (startTimer <= LIGHT_INTERVAL) return
        startTimer = 0f
        startPhase++
        if (startPhase == GREEN_LIGHT_PHASE) state = State.RACING
    }

    private fun updateRace(delta: Float, input: PlayerInput) {
        updateEvents(delta)
        val event = events.active
        // Ralentir est immédiat, accélérer prend du temps.
        speed = (speed + stats.accelerationRate * delta).coerceAtMost(targetSpeed(input, event))
        val roadLength = speed * delta
        val trafficLength = (speed - RIVAL_SPEED).coerceAtLeast(MIN_TRAFFIC_SPEED) * delta

        player.update(delta, input, isWet = event == RandomEvent.RAIN)
        score += speed / 100f * delta
        road.advance(roadLength)
        rivalDistance += (roadLength - trafficLength).coerceAtLeast(0f)
        val center = road.centerAt(player.y + player.height / 2f)
        player.keepBetween(center - Road.BARRIER, center + Road.BARRIER)
        if (isGantryVisible) gantryY -= roadLength

        val canSpawnTraffic = boss == null && !isBossExpected() && event != RandomEvent.SAFETY_CAR
        if (canSpawnTraffic) {
            spawner.spawnTraffic(trafficLength, event)
            spawner.spawnOil(delta, isRaining = event == RandomEvent.RAIN)
        }
        spawner.spawnBonuses(delta, event, needsShield = !player.hasShield)
        spawner.scroll(roadLength, trafficLength)

        updateBoss(delta)
        tyres.forEach { it.update(delta) }
        tyres.removeAll { it.y < -it.height }

        spawner.rivals.forEach { checkOvertake(it, event) }
        collectBonuses()
        checkOil()
        checkHits()
    }

    private fun targetSpeed(input: PlayerInput, event: RandomEvent?): Float {
        val target = when {
            event == RandomEvent.SAFETY_CAR -> SAFETY_CAR_SPEED
            input.boost && !isOffRoad -> BOOST_SPEED * stats.speedFactor
            else -> NORMAL_SPEED * stats.speedFactor
        }
        return if (isOffRoad) target * GRASS_FACTOR else target
    }

    private fun updateEvents(delta: Float) {
        if (boss != null) return
        bossTimer += delta
        events.update(delta, canStart = bossTimer < BOSS_INTERVAL)?.let { announce(it.label) }
        if (isBossExpected() && spawner.rivals.isEmpty() && spawner.debris.isEmpty()) startBoss()
    }

    /** Vrai quand la piste se vide avant l'arrivée du boss. */
    private fun isBossExpected() = bossTimer >= BOSS_INTERVAL && events.active == null

    private fun updateBoss(delta: Float) {
        val current = boss ?: return
        val wasLeaving = current.state == Boss.State.LEAVING
        current.update(delta, player.centerX, road, bossAttacks)
        if (!wasLeaving && current.state == Boss.State.LEAVING) {
            coins += current.reward
            announce("BOSS VAINCU ! +${current.reward} PIÈCES")
        }
        if (current.state == Boss.State.GONE) boss = null
    }

    private fun checkOvertake(rival: RivalCar, event: RandomEvent?) {
        if (rival.isScored || rival.y >= player.y) return
        rival.isScored = true
        if (event == RandomEvent.SAFETY_CAR || abs(player.x - rival.x) >= RISKY_DISTANCE) return
        riskyBonus = if (event == RandomEvent.TRAFFIC_JAM) 2 * RISKY_BONUS else RISKY_BONUS
        score += riskyBonus
        bonusTimer = BONUS_DURATION
    }

    private fun collectBonuses() {
        spawner.coins.removeAll { coin ->
            player.isCollidingWith(coin).also { if (it) coins += coin.value }
        }
        spawner.shields.removeAll { shield ->
            player.isCollidingWith(shield).also { if (it) player.hasShield = true }
        }
    }

    private fun checkOil() {
        val oil = spawner.oilSlicks.firstOrNull { !it.isUsed && player.isCollidingWith(it) } ?: return
        oil.isUsed = true
        player.slide(if (random.nextBoolean()) 1f else -1f)
    }

    private fun checkHits() {
        val dangers = spawner.rivals + spawner.debris + tyres + listOfNotNull(boss)
        if (dangers.any(player::isCollidingWith) && !player.absorbHit()) crash()
    }

    private fun crash() {
        state = State.CRASHED
        if (score.toInt() > highScore) {
            highScore = score.toInt()
            isNewRecord = true
            onNewHighScore(highScore)
        }
    }

    private fun announce(text: String) {
        announcement = text
        announcementTimer = ANNOUNCEMENT_DURATION
    }

    companion object {
        const val NORMAL_SPEED = 400f
        const val BOOST_SPEED = 800f
        const val SAFETY_CAR_SPEED = 260f
        const val GREEN_LIGHT_PHASE = 6
        const val RISKY_BONUS = 500
        const val BONUS_DURATION = 1f
        const val ANNOUNCEMENT_DURATION = 2f
        const val BOSS_INTERVAL = 45f

        private const val RIVAL_SPEED = 200f
        private const val MIN_TRAFFIC_SPEED = 60f
        private const val GRASS_FACTOR = 0.5f
        private const val MAX_TYRE_DRIFT = 90f
        private const val RISKY_DISTANCE = 85f
        private const val LIGHT_INTERVAL = 0.8f
        private const val PLAYER_START_X = (World.WIDTH - CAR_WIDTH) / 2f
        private const val PLAYER_START_Y = 50f

        /** Juste sous le bandeau de score, pour que tous les feux soient visibles. */
        private const val GANTRY_START_Y = World.HEIGHT - 224f
        private const val OFF_SCREEN_GANTRY_Y = -200f
    }
}
