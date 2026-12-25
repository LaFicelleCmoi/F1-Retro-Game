package com.f1.game

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * Fait apparaître les éléments en haut de la piste.
 *
 * Un couloir libre, qui se déplace lentement, garantit qu'il existe toujours un passage :
 * ni voiture ni débris n'y apparaissent.
 */
class Spawner(private val road: Road, private val random: Random = Random.Default) {
    val rivals = mutableListOf<RivalCar>()
    val debris = mutableListOf<Debris>()
    val oilSlicks = mutableListOf<OilSlick>()
    val coins = mutableListOf<Coin>()
    val shields = mutableListOf<ShieldPickup>()

    private var corridor = 0f
    private var previousCorridor = 0f
    private var corridorDistance = 0f
    private var trafficDistance = 0f
    private var oilTimer = 0f
    private var coinTimer = 0f
    private var shieldTimer = 0f

    init {
        reset()
    }

    fun reset() {
        listOf(rivals, debris, oilSlicks, coins, shields).forEach { it.clear() }
        corridor = 0f
        previousCorridor = 0f
        corridorDistance = 0f
        trafficDistance = 0f
        oilTimer = OIL_INTERVAL
        coinTimer = COIN_INTERVAL
        shieldTimer = SHIELD_INTERVAL
    }

    /** Avance le trafic, fait défiler le reste avec la piste et retire ce qui est sorti de l'écran. */
    fun scroll(roadLength: Float, trafficLength: Float) {
        (rivals + debris).forEach { it.moveDown(trafficLength, road) }
        (oilSlicks + coins + shields).forEach { it.moveDown(roadLength, road) }
        listOf(rivals, debris, oilSlicks, coins, shields).forEach { list -> list.removeAll { it.y < OFF_SCREEN_Y } }
    }

    fun spawnTraffic(length: Float, event: RandomEvent?) {
        moveCorridor(length)
        trafficDistance += length
        val gap = when (event) {
            RandomEvent.TRAFFIC_JAM -> JAM_GAP
            RandomEvent.COIN_SHOWER -> QUIET_GAP
            RandomEvent.DEBRIS -> DEBRIS_GAP
            else -> NORMAL_GAP
        }
        if (trafficDistance < gap) return
        val offset = offsetOutsideCorridor() ?: return
        trafficDistance = 0f
        if (event == RandomEvent.DEBRIS && random.nextFloat() < 0.65f) {
            debris += Debris(offset, SPAWN_Y).placed()
        } else {
            rivals += RivalCar(offset, SPAWN_Y).placed()
        }
    }

    fun spawnOil(delta: Float, isRaining: Boolean) {
        oilTimer -= delta
        if (oilTimer > 0f) return
        oilTimer = if (isRaining) RAIN_OIL_INTERVAL else OIL_INTERVAL
        dropOil(random.nextFloat(-130f, 130f), SPAWN_Y)
    }

    fun dropOil(offset: Float, y: Float) {
        oilSlicks += OilSlick(offset, y).placed()
    }

    fun spawnBonuses(delta: Float, event: RandomEvent?, needsShield: Boolean) {
        coinTimer -= delta
        if (coinTimer <= 0f) {
            coinTimer = if (event == RandomEvent.COIN_SHOWER) SHOWER_COIN_INTERVAL else COIN_INTERVAL
            val value = if (random.nextFloat() < LARGE_COIN_PROBABILITY) Coin.LARGE else Coin.SMALL
            coins += Coin(random.nextFloat(-140f, 140f), SPAWN_Y, value).placed()
        }
        if (!needsShield) return
        shieldTimer -= delta
        if (shieldTimer <= 0f) {
            shieldTimer = SHIELD_INTERVAL
            shields += ShieldPickup(corridor, SPAWN_Y).placed()
        }
    }

    private fun moveCorridor(length: Float) {
        corridorDistance += length
        if (corridorDistance < CORRIDOR_LENGTH) return
        corridorDistance = 0f
        previousCorridor = corridor
        corridor = (corridor + random.nextFloat(-110f, 110f)).coerceIn(-120f, 120f)
    }

    /** Pendant que le couloir se déplace, l'ancien et le nouveau restent libres tous les deux. */
    private fun offsetOutsideCorridor(): Float? {
        val from = if (corridorDistance < CORRIDOR_TRANSITION) previousCorridor else corridor
        val free = (min(from, corridor) - CORRIDOR_MARGIN)..(max(from, corridor) + CORRIDOR_MARGIN)
        repeat(12) {
            val offset = random.nextFloat(-MAX_TRAFFIC_OFFSET, MAX_TRAFFIC_OFFSET)
            if (offset !in free) return offset
        }
        return null
    }

    private fun <T : RoadEntity> T.placed(): T = apply { moveDown(0f, road) }

    companion object {
        const val SPAWN_Y = World.HEIGHT + 50f
        private const val OFF_SCREEN_Y = -200f
        private const val MAX_TRAFFIC_OFFSET = Road.HALF_WIDTH - CAR_WIDTH / 2f

        private const val CORRIDOR_MARGIN = 85f
        private const val CORRIDOR_LENGTH = 900f
        private const val CORRIDOR_TRANSITION = 400f

        private const val NORMAL_GAP = 320f
        private const val JAM_GAP = 190f
        private const val DEBRIS_GAP = 230f
        private const val QUIET_GAP = 700f

        private const val OIL_INTERVAL = 5f
        private const val RAIN_OIL_INTERVAL = 2f
        private const val COIN_INTERVAL = 1.8f
        private const val SHOWER_COIN_INTERVAL = 0.22f
        private const val LARGE_COIN_PROBABILITY = 0.25f
        private const val SHIELD_INTERVAL = 18f
    }
}
