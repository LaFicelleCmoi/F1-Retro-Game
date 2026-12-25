package com.f1.game

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

class TeamTest {
    @Test
    fun `chaque ecurie a ses propres images`() {
        val images = Team.entries.flatMap { listOf(it.carTexture, it.cardTexture) }

        images.forEach { assertTrue(File("../assets", it).isFile, "Image manquante : $it") }
        assertEquals(images.size, images.toSet().size)
    }

    @Test
    fun `le menu parcourt toutes les ecuries en boucle`() {
        val forward = generateSequence(Team.ALPINE) { it.next() }.take(Team.entries.size + 1).toList()

        assertEquals(Team.entries.toSet(), forward.toSet())
        assertEquals(Team.ALPINE, forward.last())
        Team.entries.forEach { assertEquals(it, it.next().previous()) }
    }
}
