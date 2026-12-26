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
    fun `chaque ecurie a des qualites differentes`() {
        assertEquals(Team.entries.size, Team.entries.map { it.stats }.toSet().size)
    }

    @Test
    fun `une voiture plus chere n'est jamais moins bonne au total`() {
        fun total(team: Team) = team.stats.run { speed + handling + acceleration }
        val totals = Team.entries.sortedBy { it.price }.map(::total)

        assertEquals(totals.sorted(), totals)
        assertTrue(Team.entries.filter { it.price == 0 }.maxOf(::total) < Team.entries.filter { it.price > 0 }.minOf(::total))
    }

    @Test
    fun `le menu parcourt toutes les ecuries en boucle`() {
        val forward = generateSequence(Team.ALPINE) { it.next() }.take(Team.entries.size + 1).toList()

        assertEquals(Team.entries.toSet(), forward.toSet())
        assertEquals(Team.ALPINE, forward.last())
        Team.entries.forEach { assertEquals(it, it.next().previous()) }
    }
}
