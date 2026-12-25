package com.f1.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class BossTest {
    private class Fight(level: Int) : Boss.Attacks {
        var oils = 0
        var tyres = 0
        val states = mutableSetOf<Boss.State>()
        val boss = Boss(level, Random(2))
        var duration = 0f

        init {
            val road = Road(Random(2))
            while (boss.state != Boss.State.GONE && duration < 60f) {
                boss.update(0.02f, 240f, road, this)
                states += boss.state
                duration += 0.02f
            }
        }

        override fun dropOil(x: Float, y: Float) { oils++ }
        override fun throwTyre(x: Float, y: Float) { tyres++ }
    }

    @Test
    fun `le boss gagne une attaque par niveau`() {
        val first = Fight(1)
        assertTrue(first.oils > 0)
        assertEquals(0, first.tyres)
        assertTrue(Boss.State.CHARGING !in first.states)

        val second = Fight(2)
        assertTrue(Boss.State.WARNING in second.states && Boss.State.CHARGING in second.states)
        assertEquals(0, second.tyres)

        assertTrue(Fight(3).tyres > 0)
    }

    @Test
    fun `le boss accelere puis rapporte plus`() {
        val (normal, fast) = Fight(Boss.TYRE_LEVEL) to Fight(8)
        assertTrue(fast.oils + fast.tyres > normal.oils + normal.tyres)
        assertEquals(50, Boss(1).reward)
        assertEquals(200, Boss(4).reward)
    }

    @Test
    fun `le combat se termine toujours`() {
        for (level in 1..12) assertTrue(Fight(level).duration < 25f)
    }
}
