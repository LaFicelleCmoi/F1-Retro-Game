package com.f1.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class CarStatsTest {
    private fun world(stats: CarStats) = GameWorld(stats = stats, random = Random(1)).apply {
        repeat(GameWorld.GREEN_LIGHT_PHASE) { update(1f, PlayerInput()) }
    }

    /** Distance parcourue avec le boost, avant l'arrivée du premier adversaire. */
    private fun distance(stats: CarStats, seconds: Float) = world(stats).run {
        repeat((seconds * 100).toInt()) { update(0.01f, PlayerInput(boost = true)) }
        assertEquals(GameWorld.State.RACING, state)
        road.distance
    }

    @Test
    fun `une voiture moyenne garde les valeurs de base`() {
        val stats = CarStats()

        assertEquals(1f, stats.speedFactor)
        assertEquals(1f, stats.steeringFactor)
        assertEquals(1f, stats.gripFactor)
    }

    @Test
    fun `la vitesse augmente la distance et le score`() {
        val scores = (1..CarStats.MAX).map { level ->
            world(CarStats(speed = level)).apply { update(1f, PlayerInput()) }.score
        }

        assertTrue(scores.zipWithNext().all { (slow, fast) -> slow < fast }, "$scores")
    }

    @Test
    fun `l'acceleration fait atteindre plus vite la vitesse maximale`() {
        val distances = (1..CarStats.MAX).map { distance(CarStats(acceleration = it), 1f) }

        assertTrue(distances.zipWithNext().all { (slow, fast) -> slow < fast }, "$distances")
    }

    @Test
    fun `la tenue de route aide a tourner, sur le sec comme sur l'huile et la pluie`() {
        fun move(level: Int, isWet: Boolean, slides: Boolean) =
            PlayerF1(100f, 50f, CarStats(handling = level)).apply {
                if (slides) slide(-1f)
                update(0.1f, PlayerInput(right = true), isWet)
            }.x

        for ((isWet, slides) in listOf(false to false, true to false, false to true)) {
            val positions = (1..CarStats.MAX).map { move(it, isWet, slides) }
            assertTrue(positions.zipWithNext().all { (bad, good) -> bad < good }, "$positions")
        }
    }
}
