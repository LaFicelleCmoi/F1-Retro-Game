package com.f1.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WheelsTest {
    @Test
    fun `les rainures avancent sans changer de sens, meme avec le boost`() {
        for (speed in listOf(GameWorld.NORMAL_SPEED, GameWorld.BOOST_SPEED)) {
            val step = speed / 60f
            val next = WheelAnimation.groovePosition(step, 0)

            assertTrue(next > WheelAnimation.groovePosition(0f, 0))
            // Moins de la moitié de l'écart entre deux rainures : l'œil suit le bon sens.
            assertTrue(next < WheelAnimation.groovePosition(26f, 0))
        }
    }

    @Test
    fun `les roues tournent en course mais pas aux feux de depart`() {
        val world = GameWorld()
        world.update(0.1f, PlayerInput())
        assertEquals(0f, world.road.distance)
        assertEquals(0f, world.rivalDistance)

        while (world.state == GameWorld.State.STARTING) world.update(0.1f, PlayerInput())
        world.update(0.1f, PlayerInput())

        assertTrue(world.rivalDistance > 0f)
        assertTrue(world.rivalDistance < world.road.distance)
    }
}
