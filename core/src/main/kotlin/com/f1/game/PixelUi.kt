package com.f1.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import kotlin.math.roundToInt

/** Panneaux, boutons et jauges communs à tous les écrans. [brightness] suit le réglage du joueur. */
class PixelUi(
    private val shapes: ShapeRenderer,
    private val text: PixelText,
    val view: VisibleArea,
    private val brightness: () -> Float,
) {
    fun rect(x: Float, y: Float, width: Float, height: Float, color: Color) {
        val light = brightness()
        shapes.setColor(color.r * light, color.g * light, color.b * light, color.a)
        shapes.rect(x, y, width, height)
    }

    fun box(area: Rectangle, border: Color, fill: Color, slide: Float = 0f, thickness: Float = 4f) {
        rect(area.x, area.y + slide, area.width, area.height, border)
        rect(area.x + thickness, area.y + thickness + slide, area.width - 2 * thickness, area.height - 2 * thickness, fill)
    }

    /** Bouton en relief, qui s'éclaircit sous la souris. */
    fun button(area: Rectangle, color: Color, pointer: Vector2, slide: Float = 0f) {
        val fill = if (area.contains(pointer)) color.cpy().lerp(Color.WHITE, 0.2f) else color
        box(area, Color.BLACK, fill, slide)
        rect(area.x + 4, area.y + 4 + slide, area.width - 8, 6f, SHADOW)
    }

    /** Texte centré dans un bouton, à dessiner après les formes. */
    fun buttonLabel(area: Rectangle, value: String, scale: Float, slide: Float = 0f, color: Color = Color.WHITE) {
        val top = area.y + 2 + (area.height + CAP_HEIGHT * scale) / 2
        text.centered(value, top + slide, color, scale, area.x + area.width / 2)
    }

    fun gauge(area: Rectangle, fraction: Float, color: Color, slide: Float = 0f) {
        rect(area.x, area.y + slide, area.width, area.height, Color.BLACK)
        rect(area.x + 3, area.y + 3 + slide, (area.width - 6) * fraction.coerceIn(0f, 1f), area.height - 6, color)
    }

    /** Vibreur de circuit, rouge et blanc. */
    fun kerb(x: Float, y: Float, width: Float, height: Float, count: Int) = repeat(count) {
        rect(x + it * width / count, y, width / count, height, if (it % 2 == 0) Palette.RED else Color.WHITE)
    }

    /** Bandeau en haut de l'écran. */
    fun topBand() {
        rect(view.left, BAND_BOTTOM, view.width, BAND_HEIGHT, Palette.PANEL)
        kerb(view.left, BAND_BOTTOM - 6f, view.width, 6f, (view.width / KERB_LENGTH).roundToInt())
    }

    /** Fond des menus : un damier discret, comme un drapeau d'arrivée. */
    fun checkeredBackground() {
        val columns = (view.width / CHECKER / 2).toInt() + 1
        val rows = (World.HEIGHT / CHECKER).toInt()
        for (row in 0..rows) for (column in -columns..columns) {
            if ((row + column) % 2 == 0) {
                rect(World.WIDTH / 2f + column * CHECKER - CHECKER / 2, row * CHECKER, CHECKER, CHECKER, CHECKER_COLOR)
            }
        }
    }

    companion object {
        const val BAND_HEIGHT = 58f
        const val BAND_BOTTOM = World.HEIGHT - BAND_HEIGHT
        private const val CAP_HEIGHT = 7f
        private const val KERB_LENGTH = 24f
        private const val CHECKER = 40f
        private val CHECKER_COLOR = Color(0.105f, 0.105f, 0.165f, 1f)
        private val SHADOW = Color(0f, 0f, 0f, 0.25f)
    }
}
