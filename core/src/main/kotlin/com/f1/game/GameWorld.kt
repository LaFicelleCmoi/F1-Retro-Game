package com.f1.game

import kotlin.math.abs
import kotlin.random.Random

/** Commandes du joueur pour une image. */
data class PlayerInput(
    val left: Boolean = false,
    val right: Boolean = false,
    val boost: Boolean = false,
)

/** Règles de la course. Ne dépend ni de l'affichage ni du clavier, donc testable sans fenêtre. */
class GameWorld(
    highScore: Int = 0,
    private val random: Random = Random.Default,
    private val onNewHighScore: (Int) -> Unit = {},
) {
    enum class State { STARTING, RACING, CRASHED }

    val player = PlayerF1(PLAYER_START_X, PLAYER_START_Y)
    val rivals = mutableListOf<RivalCar>()
    val obstacles = mutableListOf<Obstacle>()

    var state = State.STARTING
        private set
    var highScore = highScore
        private set
    var score = 0f
        private set

    /** Nombre de feux allumés, puis [GREEN_LIGHT_PHASE] au feu vert. */
    var startPhase = 0
        private set
    var gantryY = GANTRY_START_Y
        private set
    var roadOffset = 0f
        private set

    /** Temps d'affichage restant du message de bonus, en secondes. */
    var bonusTimer = 0f
        private set

    val isGantryVisible: Boolean get() = gantryY > OFF_SCREEN_GANTRY_Y

    private var startTimer = 0f
    private var spawnTimer = 0f

    fun update(delta: Float, input: PlayerInput) {
        when (state) {
            State.STARTING -> updateStartLights(delta)
            State.RACING -> updateRace(delta, input)
            State.CRASHED -> Unit
        }
        if (bonusTimer > 0f) bonusTimer -= delta
    }

    fun restart() {
        rivals.clear()
        obstacles.clear()
        player.setPosition(PLAYER_START_X, PLAYER_START_Y)
        state = State.STARTING
        startPhase = 0
        startTimer = 0f
        spawnTimer = 0f
        score = 0f
        bonusTimer = 0f
        gantryY = GANTRY_START_Y
    }

    private fun updateStartLights(delta: Float) {
        startTimer += delta
        if (startTimer <= LIGHT_INTERVAL) return
        startTimer = 0f
        startPhase++
        if (startPhase == GREEN_LIGHT_PHASE) state = State.RACING
    }

    private fun updateRace(delta: Float, input: PlayerInput) {
        val roadSpeed = if (input.boost) BOOST_SPEED else NORMAL_SPEED

        player.update(delta, input)
        score += roadSpeed / 100f * delta
        roadOffset = (roadOffset - roadSpeed * delta) % ROAD_DASH_SPACING
        if (isGantryVisible) gantryY -= roadSpeed * delta

        spawnTimer += delta
        if (spawnTimer > (if (input.boost) BOOST_SPAWN_INTERVAL else NORMAL_SPAWN_INTERVAL)) {
            spawnTimer = 0f
            spawn()
        }

        rivals.forEach {
            it.scroll(roadSpeed, delta)
            checkOvertake(it)
        }
        obstacles.forEach { it.scroll(roadSpeed, delta) }

        if (rivals.any(player::isCollidingWith) || obstacles.any(player::isCollidingWith)) crash()

        rivals.removeAll { it.y < OFF_SCREEN_Y }
        obstacles.removeAll { it.y < OFF_SCREEN_Y }
    }

    private fun spawn() {
        val x = random.nextFloat() * (World.WIDTH - Vehicle.WIDTH)
        val y = World.HEIGHT + 50f
        if (random.nextFloat() < OBSTACLE_PROBABILITY) obstacles += Obstacle(x, y) else rivals += RivalCar(x, y)
    }

    private fun checkOvertake(rival: RivalCar) {
        if (rival.isScored || rival.y >= player.y) return
        rival.isScored = true
        if (abs(player.x - rival.x) < RISKY_DISTANCE) {
            score += RISKY_BONUS
            bonusTimer = BONUS_DURATION
        }
    }

    private fun crash() {
        state = State.CRASHED
        if (score.toInt() > highScore) {
            highScore = score.toInt()
            onNewHighScore(highScore)
        }
    }

    companion object {
        const val NORMAL_SPEED = 400f
        const val BOOST_SPEED = 800f
        const val GREEN_LIGHT_PHASE = 6
        const val ROAD_DASH_SPACING = 100f
        const val RISKY_BONUS = 500
        const val BONUS_DURATION = 1f

        private const val RISKY_DISTANCE = 85f
        private const val LIGHT_INTERVAL = 0.8f
        private const val NORMAL_SPAWN_INTERVAL = 1.5f
        private const val BOOST_SPAWN_INTERVAL = 0.7f
        private const val OBSTACLE_PROBABILITY = 0.3f
        private const val PLAYER_START_X = World.WIDTH / 2f - 25f
        private const val PLAYER_START_Y = 50f
        private const val GANTRY_START_Y = World.HEIGHT - 150f
        private const val OFF_SCREEN_GANTRY_Y = -200f
        private const val OFF_SCREEN_Y = -100f
    }
}
