package com.f1.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.abs
import kotlin.random.Random

class RoadTest {
    @Test
    fun `la piste commence tout droit`() {
        val road = Road()

        assertEquals(World.WIDTH / 2f, road.centerAt(0f))
        assertEquals(World.WIDTH / 2f, road.centerAt(World.HEIGHT))
    }

    @Test
    fun `la piste tourne des deux cotes sans sortir de l'ecran ni faire de saut`() {
        val road = Road(Random(1))
        val centers = (0..20_000).map { road.advance(5f); road.centerAt(0f) }

        assertTrue(centers.min() < World.WIDTH / 2f - 30f)
        assertTrue(centers.max() > World.WIDTH / 2f + 30f)
        assertTrue(centers.min() - Road.HALF_WIDTH >= 0f)
        assertTrue(centers.max() + Road.HALF_WIDTH <= World.WIDTH)
        assertTrue(centers.zipWithNext().all { (a, b) -> abs(a - b) < 2f })
    }
}
