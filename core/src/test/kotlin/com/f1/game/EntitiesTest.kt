package com.f1.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EntitiesTest {
    private fun player() = PlayerF1(200f, 50f)

    @Test
    fun `un element de la piste suit les virages avec sa hitbox`() {
        val road = Road().apply { advance(2000f) }
        val rival = RivalCar(80f, 800f)

        rival.moveDown(300f, road)

        assertEquals(500f, rival.hitbox.y)
        assertEquals(road.centerAt(500f) + 80f, rival.centerX, 0.01f)
    }

    @Test
    fun `le joueur reste a l'ecran`() {
        val player = player()

        player.update(10f, PlayerInput(left = true), isWet = false)
        assertEquals(0f, player.x)

        player.update(10f, PlayerInput(right = true), isWet = false)
        assertEquals(World.WIDTH - player.width, player.x)
    }

    @Test
    fun `l'huile fait deraper puis le controle revient`() {
        val player = player()
        player.slide(1f)

        player.update(0.1f, PlayerInput(), isWet = false)
        assertTrue(player.x > 200f)

        repeat(10) { player.update(0.1f, PlayerInput(), isWet = false) }
        assertFalse(player.isSliding)
        val x = player.x
        player.update(0.1f, PlayerInput(), isWet = false)
        assertEquals(x, player.x)
    }

    @Test
    fun `la voiture continue de glisser sous la pluie`() {
        val player = player()
        player.update(0.1f, PlayerInput(right = true), isWet = true)
        val x = player.x

        player.update(0.1f, PlayerInput(), isWet = true)

        assertTrue(player.x > x)
    }

    @Test
    fun `le bouclier absorbe un seul choc`() {
        val player = player().apply { hasShield = true }

        assertTrue(player.absorbHit())
        assertFalse(player.hasShield)
        assertTrue(player.absorbHit(), "Invincible juste apres le choc")

        player.update(PlayerF1.INVINCIBLE_DURATION, PlayerInput(), isWet = false)
        assertFalse(player.absorbHit())
    }
}
