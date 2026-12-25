package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.SpriteBatch

/** Écrit avec la police pixel du jeu, en majuscules, avec une ombre. */
class PixelText(private val batch: SpriteBatch) {
    private val font = BitmapFont(Gdx.files.internal("pixel.fnt")).apply { setUseIntegerPositions(false) }
    private val layout = GlyphLayout()

    /** Écrit [value] à partir de [x]. [y] est le haut du texte. */
    fun left(value: String, x: Float, y: Float, color: Color, scale: Float) {
        font.data.setScale(scale)
        font.color = Color.BLACK
        font.draw(batch, value, x + scale / 2, y - scale)
        font.color = color
        font.draw(batch, value, x, y)
    }

    fun centered(value: String, y: Float, color: Color, scale: Float, center: Float = World.WIDTH / 2f) =
        left(value, center - widthOf(value, scale) / 2, y, color, scale)

    fun right(value: String, right: Float, y: Float, color: Color, scale: Float) =
        left(value, right - widthOf(value, scale), y, color, scale)

    fun widthOf(value: String, scale: Float): Float {
        font.data.setScale(scale)
        layout.setText(font, value)
        return layout.width
    }

    fun dispose() = font.dispose()
}

/** Couleurs communes à tous les écrans. */
object Palette {
    val PANEL = Color(0.12f, 0.12f, 0.19f, 1f)
    val BORDER = Color(0.03f, 0.03f, 0.06f, 1f)
    val RED = Color(0.93f, 0.2f, 0.22f, 1f)
    val GOLD = Color(1f, 0.76f, 0.1f, 1f)
    val CYAN = Color(0.35f, 0.9f, 1f, 1f)
    val MUTED = Color(0.68f, 0.7f, 0.8f, 1f)
    val GREEN = Color(0.15f, 0.62f, 0.27f, 1f)
    val ORANGE = Color(0.78f, 0.47f, 0.05f, 1f)
    val GREY = Color(0.32f, 0.34f, 0.46f, 1f)
}
