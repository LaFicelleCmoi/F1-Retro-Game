package com.f1.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle

/** Bandeau de course : score à gauche, record, événement ou boss au centre, pièces à droite. */
class RaceHud(
    private val batch: SpriteBatch,
    private val ui: PixelUi,
    private val text: PixelText,
    private val coinTexture: Texture,
) {
    private class Status(val label: String, val remaining: Float, val color: Color)

    /** À appeler entre `shapes.begin` et `shapes.end`. */
    fun drawShapes(world: GameWorld) {
        ui.topBand()
        statusOf(world)?.let { ui.gauge(GAUGE, it.remaining, it.color) }
    }

    /** À appeler entre `batch.begin` et `batch.end`. */
    fun drawContent(world: GameWorld, coins: Int) {
        val score = world.score.toInt()
        text.left("SCORE", MARGIN, LABEL_Y, Palette.MUTED, 1.5f)
        text.left("$score", MARGIN, VALUE_Y, Color.WHITE, 3f)

        val status = statusOf(world)
        if (status != null) {
            text.centered(status.label, LABEL_Y, status.color, 1.5f)
        } else {
            val isBeaten = score > world.highScore
            text.centered("RECORD", LABEL_Y, Palette.MUTED, 1.5f)
            text.centered("${maxOf(score, world.highScore)}", VALUE_Y, if (isBeaten) Palette.GOLD else Color.WHITE, 3f)
        }

        val right = World.WIDTH - MARGIN
        text.right("PIÈCES", right, LABEL_Y, Palette.MUTED, 1.5f)
        text.right("$coins", right, VALUE_Y, Palette.GOLD, 3f)
        batch.draw(coinTexture, right - text.widthOf("$coins", 3f) - 32, PixelUi.BAND_BOTTOM + 8, 26f, 26f)
    }

    private fun statusOf(world: GameWorld): Status? {
        val boss = world.boss
        val event = world.events.active
        return when {
            boss != null -> Status("BOSS NIVEAU ${boss.level}", boss.remaining / Boss.FIGHT_DURATION, Palette.RED)
            event != null -> Status(event.label, world.events.remaining / event.duration, Palette.GOLD)
            else -> null
        }
    }

    private companion object {
        const val MARGIN = 16f
        val GAUGE = Rectangle(155f, PixelUi.BAND_BOTTOM + 14, 170f, 14f)

        const val LABEL_Y = World.HEIGHT - 5f
        const val VALUE_Y = World.HEIGHT - 20f
    }
}
