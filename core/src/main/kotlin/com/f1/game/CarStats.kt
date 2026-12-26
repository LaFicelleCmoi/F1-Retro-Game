package com.f1.game

/** Qualités d'une voiture, de 1 à [MAX]. Au niveau [AVERAGE], elle roule avec les valeurs de base du jeu. */
data class CarStats(
    val speed: Int = AVERAGE,
    val handling: Int = AVERAGE,
    val acceleration: Int = AVERAGE,
) {
    init {
        require(listOf(speed, handling, acceleration).all { it in 1..MAX }) { "Niveau hors de 1..$MAX : $this" }
    }

    /** Multiplie la vitesse, avec ou sans boost, et donc les points gagnés. */
    val speedFactor: Float get() = factor(speed, 0.06f)

    /** Multiplie la vitesse de déplacement vers la gauche et la droite. */
    val steeringFactor: Float get() = factor(handling, 0.1f)

    /** Multiplie l'adhérence sous la pluie et le contrôle gardé sur l'huile. */
    val gripFactor: Float get() = factor(handling, 0.25f)

    /** Vitesse gagnée par seconde au départ, avec le boost ou en sortant de l'herbe. */
    val accelerationRate: Float get() = BASE_ACCELERATION * factor(acceleration, 0.3f)

    private fun factor(level: Int, step: Float) = 1f + (level - AVERAGE) * step

    companion object {
        const val MAX = 5
        const val AVERAGE = 3
        private const val BASE_ACCELERATION = 800f
    }
}
