package com.f1.game

import com.f1.game.GameWorld.State
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GameWorldTest {
    private val noInput = PlayerInput()

    private fun racingWorld(highScore: Int = 0, onNewHighScore: (Int) -> Unit = {}) =
        GameWorld(highScore, onNewHighScore = onNewHighScore).apply {
            repeat(GameWorld.GREEN_LIGHT_PHASE) { update(1f, noInput) }
        }

    @Test
    fun `la course demarre au feu vert`() {
        val world = GameWorld()

        repeat(GameWorld.GREEN_LIGHT_PHASE - 1) { world.update(1f, noInput) }
        assertEquals(State.STARTING, world.state)
        assertEquals(0f, world.score)

        world.update(1f, noInput)
        assertEquals(State.RACING, world.state)
    }

    @Test
    fun `le boost double le score`() {
        val normal = racingWorld().apply { update(1f, noInput) }
        val boosted = racingWorld().apply { update(0.5f, PlayerInput(boost = true)) }

        assertEquals(4f, normal.score)
        assertEquals(4f, boosted.score)
    }

    @Test
    fun `froler un rival donne le bonus une seule fois`() {
        val world = racingWorld()
        world.rivals += RivalCar(world.player.x + 60f, world.player.y + 1f)

        world.update(0.1f, noInput)
        world.update(0.1f, noInput)

        assertEquals(State.RACING, world.state)
        assertEquals(GameWorld.RISKY_BONUS, world.score.toInt())
        assertTrue(world.bonusTimer > 0f)
    }

    @Test
    fun `depasser un rival de loin ne donne pas de bonus`() {
        val world = racingWorld()
        world.rivals += RivalCar(world.player.x + 85f, world.player.y + 1f)

        world.update(0.1f, noInput)

        assertTrue(world.rivals.single().isScored)
        assertEquals(0, world.score.toInt())
    }

    @Test
    fun `une collision arrete la course et enregistre le record`() {
        var saved: Int? = null
        val world = racingWorld(highScore = 2) { saved = it }
        world.update(1f, noInput)
        world.obstacles += Obstacle(world.player.x, world.player.y + 40f)

        world.update(0.01f, noInput)

        assertEquals(State.CRASHED, world.state)
        assertEquals(4, world.highScore)
        assertEquals(4, saved)
    }

    @Test
    fun `un score plus faible ne remplace pas le record`() {
        var saved: Int? = null
        val world = racingWorld(highScore = 1000) { saved = it }
        world.rivals += RivalCar(world.player.x, world.player.y + 50f)

        world.update(0.01f, noInput)

        assertEquals(State.CRASHED, world.state)
        assertEquals(1000, world.highScore)
        assertEquals(null, saved)
    }

    @Test
    fun `des elements apparaissent puis disparaissent hors de l'ecran`() {
        val world = racingWorld()
        world.obstacles += Obstacle(0f, -90f)

        world.update(1.6f, noInput)

        assertTrue(world.obstacles.none { it.y < -100f })
        assertEquals(1, world.rivals.size + world.obstacles.size)
    }

    @Test
    fun `rejouer remet la course a zero et garde le record`() {
        val world = racingWorld()
        world.update(1f, noInput)
        world.obstacles += Obstacle(world.player.x, world.player.y + 40f)
        world.update(0.01f, PlayerInput(left = true))

        world.restart()

        assertEquals(State.STARTING, world.state)
        assertEquals(0f, world.score)
        assertEquals(4, world.highScore)
        assertEquals(0, world.startPhase)
        assertTrue(world.rivals.isEmpty() && world.obstacles.isEmpty())
        assertEquals(World.WIDTH / 2f - 25f, world.player.x)
    }
}
