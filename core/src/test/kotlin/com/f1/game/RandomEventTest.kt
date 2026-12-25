package com.f1.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.random.Random

class RandomEventTest {
    @Test
    fun `les evenements arrivent toutes les 20 a 30 secondes sans se repeter`() {
        val director = EventDirector(Random(5))
        val starts = mutableListOf<Pair<Float, RandomEvent>>()
        repeat(20_000) { i -> director.update(0.1f, canStart = true)?.let { starts += i * 0.1f to it } }

        assertEquals(RandomEvent.entries.toSet(), starts.map { it.second }.toSet())
        starts.zipWithNext().forEach { (a, b) ->
            assertTrue(b.first - a.first in 19.8f..30.3f)
            assertTrue(a.second != b.second)
        }
    }

    @Test
    fun `aucun evenement ne demarre quand c'est interdit`() {
        val director = EventDirector(Random(5))

        repeat(1000) { director.update(0.1f, canStart = false) }

        assertNull(director.active)
    }
}
