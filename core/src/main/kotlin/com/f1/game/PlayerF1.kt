package com.f1.game

/** Commandes du joueur pour une image. */
data class PlayerInput(
    val left: Boolean = false,
    val right: Boolean = false,
    val boost: Boolean = false,
)

class PlayerF1(x: Float, y: Float, private val stats: CarStats = CarStats()) : Entity(x, y, CAR_WIDTH, CAR_HEIGHT) {
    private var lateralSpeed = 0f
    private var slideDirection = 0f

    /** Temps de glissade restant après une flaque d'huile, en secondes. */
    var slideTimer = 0f
        private set

    /** Temps restant sans danger après la perte du bouclier, en secondes. */
    var invincibleTimer = 0f
        private set

    var hasShield = false

    val isSliding: Boolean get() = slideTimer > 0f
    val isInvincible: Boolean get() = invincibleTimer > 0f

    fun update(delta: Float, input: PlayerInput, isWet: Boolean) {
        var target = 0f
        if (input.left) target -= SPEED * stats.steeringFactor
        if (input.right) target += SPEED * stats.steeringFactor

        lateralSpeed = when {
            isSliding -> slideDirection * SLIDE_SPEED + target * SLIDE_CONTROL * stats.gripFactor
            isWet -> lateralSpeed + (target - lateralSpeed) * (WET_GRIP * stats.gripFactor * delta).coerceAtMost(1f)
            else -> target
        }
        setPosition((x + lateralSpeed * delta).coerceIn(0f, World.WIDTH - width), y)

        slideTimer = (slideTimer - delta).coerceAtLeast(0f)
        invincibleTimer = (invincibleTimer - delta).coerceAtLeast(0f)
    }

    /** Garde la voiture entre deux barrières, sans la faire sortir de l'écran. */
    fun keepBetween(left: Float, right: Float) {
        setPosition(x.coerceIn(left.coerceAtLeast(0f), (right - width).coerceAtMost(World.WIDTH - width)), y)
    }

    /** Fait déraper la voiture vers la gauche (-1) ou la droite (1). */
    fun slide(direction: Float) {
        slideDirection = direction
        slideTimer = SLIDE_DURATION
    }

    /** Encaisse un choc. Renvoie vrai si la voiture y résiste. */
    fun absorbHit(): Boolean {
        if (isInvincible) return true
        if (!hasShield) return false
        hasShield = false
        invincibleTimer = INVINCIBLE_DURATION
        return true
    }

    fun reset(x: Float, y: Float) {
        setPosition(x, y)
        lateralSpeed = 0f
        slideTimer = 0f
        invincibleTimer = 0f
        hasShield = false
    }

    companion object {
        const val SPEED = 400f
        const val SLIDE_DURATION = 1f
        const val INVINCIBLE_DURATION = 1.5f
        private const val SLIDE_SPEED = 130f
        private const val SLIDE_CONTROL = 0.35f
        private const val WET_GRIP = 5f
    }
}
