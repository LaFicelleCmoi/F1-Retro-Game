package com.f1.game

import com.badlogic.gdx.Preferences
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.lang.reflect.Proxy

class SettingsTest {
    /** Préférences gardées en mémoire : `putX(clé, valeur)` puis `getX(clé, défaut)`. */
    private fun memoryPreferences(): Preferences {
        val values = mutableMapOf<Any?, Any?>()
        return Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Preferences::class.java)) { proxy, method, args ->
            when {
                method.name.startsWith("put") -> proxy.also { values[args[0]] = args[1] }
                method.name.startsWith("get") -> values[args[0]] ?: args[1]
                else -> null
            }
        } as Preferences
    }

    @Test
    fun `les quatre voitures d'origine sont gratuites`() {
        val settings = Settings(memoryPreferences())

        assertEquals(
            setOf(Team.ALPINE, Team.MCLAREN, Team.FERRARI, Team.RED_BULL),
            Team.entries.filter(settings::isUnlocked).toSet(),
        )
    }

    @Test
    fun `les dernieres voitures choisies sont gardees`() {
        val prefs = memoryPreferences()
        assertEquals(Team.ALPINE, Settings(prefs).playerTeam)
        assertEquals(Team.MCLAREN, Settings(prefs).rivalTeam)

        Settings(prefs).apply {
            playerTeam = Team.FERRARI
            rivalTeam = Team.CADILLAC
        }

        assertEquals(Team.FERRARI, Settings(prefs).playerTeam)
        assertEquals(Team.CADILLAC, Settings(prefs).rivalTeam)
    }

    @Test
    fun `une voiture verrouillee ou inconnue est remplacee par l'Alpine`() {
        val prefs = memoryPreferences()

        Settings(prefs).playerTeam = Team.MERCEDES
        assertEquals(Team.ALPINE, Settings(prefs).playerTeam)

        prefs.putString("playerTeam", "ECURIE_DISPARUE")
        assertEquals(Team.ALPINE, Settings(prefs).playerTeam)
    }

    @Test
    fun `une voiture se debloque une seule fois avec assez de pieces`() {
        val prefs = memoryPreferences()
        val settings = Settings(prefs)
        settings.coins = Team.HAAS.price - 1
        assertFalse(settings.unlock(Team.HAAS))
        assertEquals(Team.HAAS.price - 1, settings.coins)

        settings.coins = Team.HAAS.price + 20
        assertTrue(settings.unlock(Team.HAAS))
        assertTrue(settings.unlock(Team.HAAS))

        assertEquals(20, settings.coins)
        assertTrue(Settings(prefs).isUnlocked(Team.HAAS))
        assertFalse(settings.isUnlocked(Team.MERCEDES))
        assertEquals(Team.RACING_BULLS, settings.nextLockedTeam())
    }
}
