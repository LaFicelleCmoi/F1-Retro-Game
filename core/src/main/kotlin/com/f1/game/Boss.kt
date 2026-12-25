package com.f1.game

import kotlin.math.abs
import kotlin.math.sign
import kotlin.random.Random

/** Grosse F1 à laquelle il faut survivre. Elle gagne une attaque par niveau, puis de la vitesse. */
class Boss(val level: Int, private val random: Random = Random.Default) :
    Entity((World.WIDTH - WIDTH) / 2f, World.HEIGHT + 60f, WIDTH, HEIGHT) {

    enum class State { ENTERING, CRUISING, WARNING, CHARGING, RETURNING, LEAVING, GONE }

    /** Attaques lancées par le boss pendant une image. */
    interface Attacks {
        fun dropOil(x: Float, y: Float)
        fun throwTyre(x: Float, y: Float)
    }

    var state = State.ENTERING
        private set

    /** Temps qu'il reste à survivre, en secondes. */
    var remaining = FIGHT_DURATION
        private set

    val reward: Int get() = REWARD_PER_LEVEL * level

    private val pace = (1f + 0.15f * (level - 3).coerceAtLeast(0)).coerceAtMost(MAX_PACE)
    private var targetOffset = 0f
    private var moveTimer = 0f
    private var oilTimer = OIL_INTERVAL
    private var chargeTimer = CHARGE_INTERVAL
    private var tyreTimer = TYRE_INTERVAL
    private var warningTimer = 0f

    fun update(delta: Float, playerCenterX: Float, road: Road, attacks: Attacks) {
        when (state) {
            State.ENTERING -> {
                setPosition(road.centerAt(y) - width / 2f, y - ENTER_SPEED * delta)
                if (y <= CRUISE_Y) state = State.CRUISING
            }
            State.CRUISING -> cruise(delta, road, attacks)
            State.WARNING -> {
                moveTowards(playerCenterX.takeIf { warningTimer > LOCK_DELAY } ?: centerX, delta)
                warningTimer -= delta
                if (warningTimer <= 0f) state = State.CHARGING
            }
            State.CHARGING -> {
                setPosition(x, y - CHARGE_SPEED * delta)
                if (y <= CHARGE_END_Y) state = State.RETURNING
            }
            State.RETURNING -> {
                setPosition(x, y + RETURN_SPEED * delta)
                if (y >= CRUISE_Y) state = State.CRUISING
            }
            State.LEAVING -> {
                setPosition(x, y + RETURN_SPEED * delta)
                if (y > World.HEIGHT) state = State.GONE
            }
            State.GONE -> Unit
        }
        if (state != State.ENTERING && state != State.LEAVING && state != State.GONE) {
            remaining = (remaining - delta).coerceAtLeast(0f)
            if (remaining == 0f && state == State.CRUISING) state = State.LEAVING
        }
    }

    private fun cruise(delta: Float, road: Road, attacks: Attacks) {
        moveTimer -= delta * pace
        if (moveTimer <= 0f) {
            moveTimer = MOVE_INTERVAL
            targetOffset = random.nextFloat(-MAX_OFFSET, MAX_OFFSET)
        }
        moveTowards(road.centerAt(y) + targetOffset, delta)

        oilTimer -= delta * pace
        if (oilTimer <= 0f) {
            oilTimer = OIL_INTERVAL
            attacks.dropOil(centerX, y)
        }
        if (level >= TYRE_LEVEL) {
            tyreTimer -= delta * pace
            if (tyreTimer <= 0f) {
                tyreTimer = TYRE_INTERVAL
                attacks.throwTyre(centerX, y)
            }
        }
        if (level >= CHARGE_LEVEL) {
            chargeTimer -= delta * pace
            if (chargeTimer <= 0f) {
                chargeTimer = CHARGE_INTERVAL
                warningTimer = WARNING_DURATION
                state = State.WARNING
            }
        }
    }

    private fun moveTowards(targetCenterX: Float, delta: Float) {
        val gap = targetCenterX - centerX
        val step = (LATERAL_SPEED * pace * delta).coerceAtMost(abs(gap))
        setPosition(x + sign(gap) * step, y)
    }

    companion object {
        const val WIDTH = 80f
        const val HEIGHT = 170f
        const val FIGHT_DURATION = 15f
        const val REWARD_PER_LEVEL = 50
        const val CHARGE_LEVEL = 2
        const val TYRE_LEVEL = 3
        const val WARNING_DURATION = 1.2f

        /** Le boss ne suit plus le joueur pendant la fin de l'avertissement, pour lui laisser le temps d'esquiver. */
        private const val LOCK_DELAY = 0.7f
        private const val MAX_PACE = 2f
        private const val MAX_OFFSET = 120f
        private const val CRUISE_Y = 590f
        private const val CHARGE_END_Y = 20f
        private const val ENTER_SPEED = 180f
        private const val LATERAL_SPEED = 160f
        private const val CHARGE_SPEED = 900f
        private const val RETURN_SPEED = 450f
        private const val MOVE_INTERVAL = 1.6f
        private const val OIL_INTERVAL = 2.2f
        private const val TYRE_INTERVAL = 2.6f
        private const val CHARGE_INTERVAL = 4f
    }
}
