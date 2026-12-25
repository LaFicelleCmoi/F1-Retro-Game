package com.f1.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class EntitiesTest {
    @Test
    fun `l'obstacle et sa hitbox defilent avec la route`() {
        val obstacle = Obstacle(100f, 500f)

        obstacle.scroll(150f, 1f)

        assertEquals(350f, obstacle.y)
        assertEquals(350f, obstacle.hitbox.y)
    }

    @Test
    fun `deplacer un rival deplace sa hitbox`() {
        val rival = RivalCar(50f, 100f)

        rival.setPosition(150f, 300f)

        assertEquals(150f, rival.hitbox.x)
        assertEquals(300f, rival.hitbox.y)
    }

    @Test
    fun `un rival descend plus vite quand le joueur accelere`() {
        val normal = RivalCar(0f, 800f).apply { scroll(GameWorld.NORMAL_SPEED, 1f) }
        val boosted = RivalCar(0f, 800f).apply { scroll(GameWorld.BOOST_SPEED, 1f) }

        assertEquals(600f, normal.y)
        assertEquals(200f, boosted.y)
    }

    @Test
    fun `le joueur reste sur la piste`() {
        val player = PlayerF1(200f, 50f)

        player.update(10f, PlayerInput(left = true))
        assertEquals(0f, player.x)

        player.update(10f, PlayerInput(right = true))
        assertEquals(World.WIDTH - player.width, player.x)
    }
}
