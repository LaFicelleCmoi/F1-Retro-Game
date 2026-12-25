package com.f1.game

import com.badlogic.gdx.Input
import com.badlogic.gdx.Preferences

/** Réglages, meilleur score, pièces et voitures débloquées, enregistrés sur la machine à chaque modification. */
class Settings(private val prefs: Preferences) {
    var isFullscreen: Boolean
        get() = prefs.getBoolean("fullscreen", false)
        set(value) = save { putBoolean("fullscreen", value) }

    var brightness: Float
        get() = prefs.getFloat("brightness", 1f)
        set(value) = save { putFloat("brightness", value) }

    var keyLeft: Int
        get() = prefs.getInteger("keyLeft", Input.Keys.LEFT)
        set(value) = save { putInteger("keyLeft", value) }

    var keyRight: Int
        get() = prefs.getInteger("keyRight", Input.Keys.RIGHT)
        set(value) = save { putInteger("keyRight", value) }

    var keyBoost: Int
        get() = prefs.getInteger("keyBoost", Input.Keys.UP)
        set(value) = save { putInteger("keyBoost", value) }

    var highScore: Int
        get() = prefs.getInteger("highscore", 0)
        set(value) = save { putInteger("highscore", value) }

    /** Cagnotte de pièces, gardée d'une course à l'autre. */
    var coins: Int
        get() = prefs.getInteger("coins", 0)
        set(value) = save { putInteger("coins", value) }

    fun isUnlocked(team: Team): Boolean = team.price == 0 || prefs.getBoolean(unlockKey(team), false)

    /** Achète [team] si la cagnotte suffit. Renvoie vrai si la voiture est disponible. */
    fun unlock(team: Team): Boolean {
        if (isUnlocked(team)) return true
        if (coins < team.price) return false
        save {
            putInteger("coins", coins - team.price)
            putBoolean(unlockKey(team), true)
        }
        return true
    }

    /** Voiture la moins chère encore à débloquer. */
    fun nextLockedTeam(): Team? = Team.entries.filterNot(::isUnlocked).minByOrNull { it.price }

    private fun unlockKey(team: Team) = "unlocked_${team.name}"

    private inline fun save(change: Preferences.() -> Unit) {
        prefs.change()
        prefs.flush()
    }

    companion object {
        const val FILE_NAME = "F1RetroRacerPrefs"
    }
}
