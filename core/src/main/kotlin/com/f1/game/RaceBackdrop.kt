package com.f1.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

/** Dessine la piste sinueuse, la pluie et la nuit, avec de simples formes. */
class RaceBackdrop(private val shapes: ShapeRenderer) {
    private var time = 0f

    fun update(delta: Float) {
        time += delta
    }

    fun drawRoad(road: Road, brightness: Float) {
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        var y = 0f
        while (y < World.HEIGHT) {
            val center = road.centerAt(y)
            val left = center - Road.HALF_WIDTH
            val position = road.distance + y

            shapes.setColor(ASPHALT, brightness)
            shapes.rect(left, y, 2 * Road.HALF_WIDTH, STRIP)

            // Vibreurs rouges et blancs dans les virages, simple ligne blanche ailleurs.
            val isRed = road.isBendAt(y) && position % (2 * KERB_LENGTH) < KERB_LENGTH
            val edge = if (road.isBendAt(y)) KERB_WIDTH else LINE_WIDTH
            shapes.setColor(if (isRed) KERB_RED else Color.WHITE, brightness)
            shapes.rect(left - edge / 2, y, edge, STRIP)
            shapes.rect(left + 2 * Road.HALF_WIDTH - edge / 2, y, edge, STRIP)

            if (position % DASH_SPACING < DASH_SPACING / 2) {
                shapes.setColor(Color.WHITE, brightness)
                shapes.rect(center - 4f, y, 8f, STRIP)
            }
            y += STRIP
        }
        shapes.end()
    }

    fun drawRain() {
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.setColor(0.2f, 0.3f, 0.5f, 0.22f)
        shapes.rect(0f, 0f, World.WIDTH, World.HEIGHT)
        shapes.setColor(0.75f, 0.85f, 1f, 0.45f)
        repeat(RAIN_DROPS) {
            // Position pseudo-aléatoire mais stable pour chaque goutte, qui tombe en boucle.
            val x = it * 137.5f % World.WIDTH
            val fall = (it * 71.3f + time * (900f + it % 5 * 120f)) % (World.HEIGHT + 40f)
            shapes.rectLine(x, World.HEIGHT - fall, x - 5f, World.HEIGHT - fall + 26f, 1.6f)
        }
        shapes.end()
    }

    /** Assombrit tout sauf le faisceau des phares, et garde visibles les feux arrière des rivaux. */
    fun drawNight(player: PlayerF1, rivals: List<RivalCar>) {
        val lampY = player.y + player.height - 10f
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        var y = 0f
        while (y < World.HEIGHT) {
            val ahead = y - lampY
            val fade = (ahead / BEAM_LENGTH).coerceIn(0f, 1f)
            val halfBeam = if (ahead < 0f) player.width * 0.8f else player.width * 0.8f + ahead * 0.32f
            val left = (player.centerX - halfBeam).coerceIn(0f, World.WIDTH)
            val right = (player.centerX + halfBeam).coerceIn(0f, World.WIDTH)
            shapes.setColor(0f, 0f, 0.04f, NIGHT_ALPHA)
            shapes.rect(0f, y, left, STRIP)
            shapes.rect(right, y, World.WIDTH - right, STRIP)
            shapes.setColor(0f, 0f, 0.04f, NIGHT_ALPHA * fade * fade)
            shapes.rect(left, y, right - left, STRIP)
            y += STRIP
        }
        shapes.setColor(1f, 0.15f, 0.1f, 0.9f)
        rivals.forEach {
            shapes.rect(it.x + 8f, it.y + 4f, 9f, 5f)
            shapes.rect(it.x + it.width - 17f, it.y + 4f, 9f, 5f)
        }
        shapes.end()
    }

    private fun ShapeRenderer.setColor(color: Color, brightness: Float) =
        setColor(color.r * brightness, color.g * brightness, color.b * brightness, 1f)

    companion object {
        private val ASPHALT = Color(0.17f, 0.17f, 0.18f, 1f)
        private val KERB_RED = Color(0.83f, 0.13f, 0.17f, 1f)
        private const val STRIP = 8f
        private const val KERB_LENGTH = 48f
        private const val KERB_WIDTH = 14f
        private const val LINE_WIDTH = 6f
        private const val DASH_SPACING = 100f
        private const val RAIN_DROPS = 90
        private const val BEAM_LENGTH = 520f
        private const val NIGHT_ALPHA = 0.9f
    }
}
