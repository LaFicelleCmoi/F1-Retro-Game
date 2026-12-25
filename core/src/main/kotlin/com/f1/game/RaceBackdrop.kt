package com.f1.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import kotlin.math.floor

/** Dessine l'herbe, la piste sinueuse et la pluie, sur toute la largeur visible. */
class RaceBackdrop(private val shapes: ShapeRenderer, private val view: VisibleArea) {
    private var time = 0f

    fun update(delta: Float) {
        time += delta
    }

    fun drawRoad(road: Road, brightness: Float) {
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        var y = 0f
        while (y < World.HEIGHT) {
            val center = road.centerAt(y)
            val position = road.distance + y

            // Bandes de tonte claires et foncées.
            shapes.setColor(if (position % (2 * MOWING) < MOWING) GRASS_DARK else GRASS_LIGHT, brightness)
            shapes.rect(view.left, y, view.width, STRIP)
            for (side in SIDES) drawBarrier(center + side * Road.BARRIER, y, position, brightness)

            shapes.setColor(ASPHALT, brightness)
            shapes.rect(center - Road.HALF_WIDTH, y, 2 * Road.HALF_WIDTH, STRIP)

            // Vibreurs rouges et blancs dans les virages, simple ligne blanche ailleurs.
            val isBend = road.isBendAt(y)
            val edge = if (isBend) KERB_WIDTH else LINE_WIDTH
            val isRed = isBend && position % (2 * KERB_LENGTH) < KERB_LENGTH
            shapes.setColor(if (isRed) KERB_RED else Color.WHITE, brightness)
            for (side in SIDES) shapes.rect(center + side * Road.HALF_WIDTH - edge / 2, y, edge, STRIP)

            if (position % DASH_SPACING < DASH_SPACING / 2) {
                shapes.setColor(Color.WHITE, brightness)
                shapes.rect(center - 4f, y, 8f, STRIP)
            }
            y += STRIP
        }
        shapes.end()
    }

    /** Glissière métallique, avec un poteau à intervalles réguliers. */
    private fun drawBarrier(x: Float, y: Float, position: Float, brightness: Float) {
        shapes.setColor(BARRIER_SHADOW, brightness)
        shapes.rect(x - 5f, y, 13f, STRIP)
        shapes.setColor(if (position % POST_SPACING < STRIP) BARRIER_POST else BARRIER_RAIL, brightness)
        shapes.rect(x - 5f, y, 9f, STRIP)
    }

    fun drawRain() {
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.setColor(0.12f, 0.2f, 0.38f, 0.3f)
        shapes.rect(view.left, 0f, view.width, World.HEIGHT)

        val density = view.width / World.WIDTH
        repeat((SPLASHES * density).toInt()) { drawSplash(it) }
        repeat((RAIN_DROPS * density).toInt()) { drawDrop(it) }
        shapes.end()
    }

    /** Goutte qui tombe en biais. Elle repart d'un autre endroit à chaque passage. */
    private fun drawDrop(index: Int) {
        val depth = scatter(index, 1)
        val fallen = time * (1.1f + 0.5f * depth) + scatter(index, 2)
        val passage = floor(fallen).toInt()
        val fall = (fallen - passage) * (World.HEIGHT + DROP_MARGIN)
        val x = view.left + scatter(index, passage + 10) * (view.width + RAIN_DRIFT) - fall / World.HEIGHT * RAIN_DRIFT
        val y = World.HEIGHT + DROP_MARGIN / 2 - fall
        val length = 16f + 18f * depth
        shapes.setColor(0.78f, 0.88f, 1f, 0.25f + 0.35f * depth)
        shapes.rectLine(x, y, x + length * RAIN_DRIFT / World.HEIGHT, y + length, 1.4f + depth)
    }

    /** Éclaboussure au sol : deux gouttelettes qui s'écartent et s'effacent. */
    private fun drawSplash(index: Int) {
        val elapsed = time * 3f + scatter(index, 3)
        val passage = floor(elapsed).toInt()
        val progress = elapsed - passage
        val x = view.left + scatter(index, passage + 500) * view.width
        val y = scatter(index, passage + 900) * World.HEIGHT
        shapes.setColor(0.8f, 0.9f, 1f, 0.5f * (1 - progress))
        val spread = 3f + 7f * progress
        shapes.rect(x - spread, y + spread * 0.6f, 3f, 3f)
        shapes.rect(x + spread, y + spread * 0.6f, 3f, 3f)
        if (progress < 0.4f) shapes.rect(x - 1f, y, 5f, 2f)
    }

    private fun ShapeRenderer.setColor(color: Color, brightness: Float) =
        setColor(color.r * brightness, color.g * brightness, color.b * brightness, 1f)

    companion object {
        private val GRASS_DARK = Color(0.11f, 0.25f, 0.12f, 1f)
        private val GRASS_LIGHT = Color(0.13f, 0.29f, 0.14f, 1f)
        private val ASPHALT = Color(0.17f, 0.17f, 0.18f, 1f)
        private val KERB_RED = Color(0.83f, 0.13f, 0.17f, 1f)
        private val BARRIER_RAIL = Color(0.62f, 0.65f, 0.72f, 1f)
        private val BARRIER_POST = Color(0.3f, 0.32f, 0.38f, 1f)
        private val BARRIER_SHADOW = Color(0.06f, 0.14f, 0.07f, 1f)
        private val SIDES = floatArrayOf(-1f, 1f)
        private const val STRIP = 8f
        private const val MOWING = 120f
        private const val POST_SPACING = 64f
        private const val KERB_LENGTH = 48f
        private const val KERB_WIDTH = 14f
        private const val LINE_WIDTH = 6f
        private const val DASH_SPACING = 100f
        private const val RAIN_DROPS = 130
        private const val SPLASHES = 45
        private const val RAIN_DRIFT = 150f
        private const val DROP_MARGIN = 80f
    }
}
