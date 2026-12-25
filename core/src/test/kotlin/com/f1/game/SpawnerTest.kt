package com.f1.game

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import kotlin.random.Random

class SpawnerTest {
    /**
     * Suit toutes les positions que le joueur peut atteindre sans toucher le trafic.
     * S'il n'en reste aucune, la course était impossible.
     */
    private fun isAlwaysPassable(seed: Int, speed: Float, event: RandomEvent?): Boolean {
        val random = Random(seed)
        val road = Road(random)
        val spawner = Spawner(road, random)
        val delta = 1f / 40f
        val step = 5
        val reach = (PlayerF1.SPEED * delta / step).toInt()
        val car = PlayerF1(0f, 50f)
        var free = BooleanArray(87) { true }
        repeat(40 * 60) {
            val traffic = (speed - 200f) * delta
            road.advance(speed * delta)
            spawner.spawnTraffic(traffic, event)
            spawner.scroll(speed * delta, traffic)
            val near = (spawner.rivals + spawner.debris).filter { it.y < 160f }
            free = BooleanArray(free.size) { i ->
                car.setPosition((i * step).toFloat(), 50f)
                (i - reach..i + reach).any { it in free.indices && free[it] } &&
                    !road.isOffRoad(car.centerX, 100f) && near.none(car::isCollidingWith)
            }
            if (free.none { it }) return false
        }
        return true
    }

    @ParameterizedTest
    @EnumSource(RandomEvent::class, names = ["NIGHT", "TRAFFIC_JAM", "DEBRIS"])
    fun `il reste toujours un passage sans aller dans l'herbe`(event: RandomEvent) {
        for (seed in 1..25) {
            assertTrue(isAlwaysPassable(seed, GameWorld.NORMAL_SPEED, event), "Bloque, graine $seed")
            assertTrue(isAlwaysPassable(seed, GameWorld.BOOST_SPEED, event), "Bloque avec boost, graine $seed")
        }
    }

    @Test
    fun `les petites et grandes pieces apparaissent, surtout pendant la pluie de pieces`() {
        fun coins(event: RandomEvent?) = Spawner(Road(), Random(3)).apply {
            repeat(600) { spawnBonuses(0.1f, event, needsShield = false) }
        }.coins

        assertTrue(coins(null).map { it.value }.toSet() == setOf(Coin.SMALL, Coin.LARGE))
        assertTrue(coins(RandomEvent.COIN_SHOWER).size > 5 * coins(null).size)
    }
}
