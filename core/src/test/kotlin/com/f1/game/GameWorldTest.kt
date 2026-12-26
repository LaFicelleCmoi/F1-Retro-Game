package com.f1.game

import com.f1.game.GameWorld.State
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class GameWorldTest {
    private val noInput = PlayerInput()

    private fun racingWorld(highScore: Int = 0, onNewHighScore: (Int) -> Unit = {}) =
        GameWorld(highScore, random = Random(1), onNewHighScore = onNewHighScore).apply {
            repeat(GameWorld.GREEN_LIGHT_PHASE) { update(1f, noInput) }
        }

    /** Élément posé sur le joueur au départ, quand la piste est encore droite. */
    private fun GameWorld.rivalOnPlayer() { spawner.rivals += RivalCar(0f, player.y + 50f) }

    @Test
    fun `la course demarre au feu vert`() {
        val world = GameWorld()

        repeat(GameWorld.GREEN_LIGHT_PHASE - 1) { world.update(1f, noInput) }
        assertEquals(State.STARTING, world.state)

        world.update(1f, noInput)
        assertEquals(State.RACING, world.state)
    }

    @Test
    fun `le boost double le score et l'herbe le divise`() {
        /** Points gagnés en une demi-seconde, une fois la voiture lancée. */
        fun score(input: PlayerInput, x: Float? = null) = racingWorld().run {
            update(1f, input)
            if (x != null) player.setPosition(x, player.y)
            val before = score
            update(0.5f, input)
            score - before
        }

        assertEquals(2f, score(noInput))
        assertEquals(4f, score(PlayerInput(boost = true)))
        assertEquals(1f, score(PlayerInput(boost = true), x = 0f))
    }

    @Test
    fun `la barriere arrete la voiture dans l'herbe, meme dans les virages`() {
        val world = racingWorld()
        var wasOnGrass = false
        repeat(1000) {
            world.player.hasShield = true
            world.update(0.02f, PlayerInput(left = it % 200 < 100, right = it % 200 >= 100))
            val offset = world.player.centerX - world.road.centerAt(100f)
            assertTrue(kotlin.math.abs(offset) <= Road.BARRIER - CAR_WIDTH / 2 + 0.1f)
            wasOnGrass = wasOnGrass || world.isOffRoad
        }
        assertTrue(wasOnGrass)
    }

    @Test
    fun `froler un rival donne le bonus une seule fois`() {
        val world = racingWorld()
        world.spawner.rivals += RivalCar(60f, world.player.y + 1f)

        world.update(0.1f, noInput)
        world.update(0.1f, noInput)

        assertEquals(State.RACING, world.state)
        assertEquals(GameWorld.RISKY_BONUS, world.score.toInt())
    }

    @Test
    fun `l'embouteillage double le bonus et la voiture de securite l'annule`() {
        fun score(event: RandomEvent) = racingWorld().apply {
            events.start(event)
            spawner.rivals += RivalCar(60f, player.y + 1f)
            update(0.1f, noInput)
        }.score.toInt()

        assertEquals(2 * GameWorld.RISKY_BONUS, score(RandomEvent.TRAFFIC_JAM))
        assertEquals(0, score(RandomEvent.SAFETY_CAR))
    }

    @Test
    fun `les pieces ramassees s'additionnent`() {
        val world = racingWorld()
        world.spawner.coins += Coin(0f, 80f, Coin.SMALL)
        world.spawner.coins += Coin(0f, 100f, Coin.LARGE)

        world.update(0.01f, noInput)

        assertEquals(15, world.coins)
        assertTrue(world.spawner.coins.isEmpty())
    }

    @Test
    fun `le bouclier ramasse protege du premier choc seulement`() {
        val world = racingWorld()
        world.spawner.shields += ShieldPickup(0f, 80f)
        world.update(0.01f, noInput)
        assertTrue(world.player.hasShield)

        world.rivalOnPlayer()
        world.update(0.01f, noInput)
        assertEquals(State.RACING, world.state)
        assertFalse(world.player.hasShield)

        world.spawner.rivals.clear()
        world.update(PlayerF1.INVINCIBLE_DURATION, noInput)
        world.spawner.rivals.clear()
        world.spawner.rivals += RivalCar(0f, 60f)
        world.update(0.001f, noInput)
        assertEquals(State.CRASHED, world.state)
    }

    @Test
    fun `l'huile fait glisser sans arreter la course ni user le bouclier`() {
        val world = racingWorld()
        world.player.hasShield = true
        world.spawner.oilSlicks += OilSlick(0f, 80f)

        world.update(0.01f, noInput)

        assertEquals(State.RACING, world.state)
        assertTrue(world.player.isSliding)
        assertTrue(world.player.hasShield)
    }

    @Test
    fun `une collision arrete la course et enregistre le record`() {
        var saved: Int? = null
        val world = racingWorld(highScore = 2) { saved = it }
        world.update(1f, noInput)
        world.rivalOnPlayer()

        world.update(0.01f, noInput)

        assertEquals(State.CRASHED, world.state)
        assertEquals(4, world.highScore)
        assertEquals(4, saved)
        assertTrue(world.isNewRecord)
    }

    @Test
    fun `un score plus faible ne remplace pas le record`() {
        var saved: Int? = null
        val world = racingWorld(highScore = 1000) { saved = it }
        world.rivalOnPlayer()

        world.update(0.01f, noInput)

        assertEquals(State.CRASHED, world.state)
        assertEquals(1000, world.highScore)
        assertNull(saved)
        assertFalse(world.isNewRecord)
    }

    /** Fait avancer la course en gardant le joueur en vie. */
    private fun GameWorld.survive(seconds: Float, until: () -> Boolean = { false }) {
        var time = 0f
        while (time < seconds && !until()) {
            player.hasShield = true
            update(0.02f, noInput)
            assertEquals(State.RACING, state)
            time += 0.02f
        }
    }

    @Test
    fun `le boss arrive sur une piste vide, est vaincu puis revient plus fort`() {
        val world = racingWorld()

        world.survive(70f) { world.boss != null }
        assertEquals(1, world.boss?.level)
        assertTrue(world.spawner.rivals.isEmpty() && world.spawner.debris.isEmpty())
        assertNull(world.events.active)

        world.survive(30f) { world.boss == null }
        assertNull(world.boss)
        assertTrue(world.coins >= Boss.REWARD_PER_LEVEL)

        world.survive(70f) { world.boss != null }
        assertEquals(2, world.boss?.level)
    }

    @Test
    fun `rejouer remet la course a zero et garde le record`() {
        val world = racingWorld()
        world.survive(50f)
        world.startBoss()
        world.player.reset(world.player.x, world.player.y)
        world.spawner.rivals += RivalCar(world.player.centerX - world.road.centerAt(60f), 60f)
        world.update(0.001f, noInput)
        assertEquals(State.CRASHED, world.state)
        val record = world.highScore

        world.restart()

        assertEquals(State.STARTING, world.state)
        assertEquals(0f, world.score)
        assertEquals(0, world.coins)
        assertEquals(record, world.highScore)
        assertNull(world.boss)
        assertNull(world.events.active)
        assertFalse(world.player.hasShield)
        assertTrue(world.spawner.rivals.isEmpty() && world.spawner.oilSlicks.isEmpty())
        assertEquals(0f, world.road.distance)
    }
}
