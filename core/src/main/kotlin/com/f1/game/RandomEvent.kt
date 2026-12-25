package com.f1.game

import kotlin.random.Random

/** Événements qui changent temporairement les conditions de course. */
enum class RandomEvent(val label: String, val duration: Float) {
    RAIN("PLUIE", 10f),
    NIGHT("NUIT", 10f),
    SAFETY_CAR("VOITURE DE SÉCURITÉ", 8f),
    COIN_SHOWER("PLUIE DE PIÈCES", 6f),
    TRAFFIC_JAM("EMBOUTEILLAGE", 8f),
    DEBRIS("DÉBRIS SUR LA PISTE", 8f),
}

/** Déclenche un événement toutes les 20 à 30 secondes, jamais deux fois le même de suite. */
class EventDirector(private val random: Random = Random.Default) {
    var active: RandomEvent? = null
        private set
    var remaining = 0f
        private set

    private var previous: RandomEvent? = null
    private var countdown = nextDelay()

    /** Renvoie l'événement qui vient de commencer, s'il y en a un. */
    fun update(delta: Float, canStart: Boolean): RandomEvent? {
        countdown -= delta
        if (active != null) {
            remaining -= delta
            if (remaining <= 0f) active = null
        }
        if (active != null || countdown > 0f || !canStart) return null
        return (RandomEvent.entries - setOfNotNull(previous)).random(random).also(::start)
    }

    fun start(event: RandomEvent) {
        active = event
        previous = event
        remaining = event.duration
        countdown = nextDelay()
    }

    fun reset() {
        active = null
        previous = null
        remaining = 0f
        countdown = nextDelay()
    }

    private fun nextDelay() = random.nextFloat(MIN_DELAY, MAX_DELAY)

    private companion object {
        const val MIN_DELAY = 20f
        const val MAX_DELAY = 30f
    }
}
