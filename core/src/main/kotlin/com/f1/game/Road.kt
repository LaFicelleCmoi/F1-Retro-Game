package com.f1.game

import kotlin.math.abs
import kotlin.random.Random

/** Piste sinueuse : une suite de portions qui décalent peu à peu son centre vers la gauche ou la droite. */
class Road(private val random: Random = Random.Default) {
    private class Section(val start: Float, val end: Float, val from: Float, val to: Float)

    private val sections = ArrayDeque<Section>()

    /** Distance parcourue depuis le départ. */
    var distance = 0f
        private set

    init {
        reset()
    }

    fun reset() {
        distance = 0f
        sections.clear()
        sections += Section(-VIEW_MARGIN, START_STRAIGHT, 0f, 0f)
        extend()
    }

    fun advance(length: Float) {
        distance += length
        extend()
        while (sections.first().end < distance - VIEW_MARGIN) sections.removeFirst()
    }

    /** Position horizontale du centre de la piste à la hauteur [y] de l'écran. */
    fun centerAt(y: Float): Float {
        val position = distance + y
        val section = sections.firstOrNull { position < it.end } ?: sections.last()
        val progress = ((position - section.start) / (section.end - section.start)).coerceIn(0f, 1f)
        val smooth = progress * progress * (3 - 2 * progress)
        return World.WIDTH / 2f + section.from + (section.to - section.from) * smooth
    }

    fun isBendAt(y: Float): Boolean = abs(centerAt(y + 20f) - centerAt(y - 20f)) > BEND_THRESHOLD

    fun isOffRoad(x: Float, y: Float): Boolean = abs(x - centerAt(y)) > HALF_WIDTH

    private fun extend() {
        while (sections.last().end < distance + World.HEIGHT + VIEW_MARGIN) {
            val last = sections.last()
            val length = random.nextFloat(MIN_LENGTH, MAX_LENGTH)
            // Un virage repart de préférence vers l'autre côté, sauf une fois sur quatre où la piste reste droite.
            val target = when {
                random.nextFloat() < 0.25f -> last.to
                last.to > 0f -> random.nextFloat(-MAX_OFFSET, 0f)
                else -> random.nextFloat(0f, MAX_OFFSET)
            }
            sections += Section(last.end, last.end + length, last.to, target)
        }
    }

    companion object {
        const val HALF_WIDTH = 170f
        const val MAX_OFFSET = 60f

        /** Distance entre le centre de la piste et les barrières. */
        const val BARRIER = 232f
        private const val START_STRAIGHT = 1200f
        private const val MIN_LENGTH = 650f
        private const val MAX_LENGTH = 1000f
        private const val VIEW_MARGIN = 400f
        private const val BEND_THRESHOLD = 2f
    }
}

internal fun Random.nextFloat(from: Float, until: Float): Float = from + nextFloat() * (until - from)
