package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2

/** Résultat d'une course, affiché après un accident. */
class CrashResult(
    val score: Int,
    val record: Int,
    val isNewRecord: Boolean,
    val coins: Int,
    val totalCoins: Int,
    /** Voiture la moins chère encore à débloquer, ou null si toutes le sont. */
    val nextTeam: Team?,
)

/** Panneau de fin de course : score, pièces, prochaine voiture et boutons. */
class CrashPanel(
    private val batch: SpriteBatch,
    private val shapes: ShapeRenderer,
    private val text: PixelText,
    private val coinTexture: Texture,
) {
    private var time = 0f

    fun restartAnimation() {
        time = 0f
    }

    fun isReplayClicked(click: Vector2?) = click != null && REPLAY_BUTTON.contains(click)
    fun isMenuClicked(click: Vector2?) = click != null && MENU_BUTTON.contains(click)

    fun draw(delta: Float, result: CrashResult, pointer: Vector2) {
        time += delta
        val progress = (time / SLIDE_DURATION).coerceAtMost(1f)
        val slide = (1 - progress) * (1 - progress) * SLIDE_HEIGHT

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        drawShapes(result, pointer, progress, slide)
        shapes.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        batch.begin()
        drawContent(result, slide)
        batch.end()
    }

    private fun drawShapes(result: CrashResult, pointer: Vector2, progress: Float, slide: Float) {
        shapes.setColor(0f, 0f, 0f, 0.65f * progress)
        shapes.rect(0f, 0f, World.WIDTH, World.HEIGHT)

        box(PANEL, slide, Palette.BORDER, Palette.PANEL, 4f)
        // Vibreur de circuit en haut du panneau.
        repeat(KERB_COUNT) {
            shapes.color = if (it % 2 == 0) Palette.RED else Color.WHITE
            val width = PANEL.width / KERB_COUNT
            shapes.rect(PANEL.x + it * width, PANEL.y + PANEL.height - 12 + slide, width, 12f)
        }

        result.nextTeam?.let {
            val filled = (result.totalCoins.toFloat() / it.price).coerceAtMost(1f)
            shapes.color = Color.BLACK
            shapes.rect(GAUGE.x, GAUGE.y + slide, GAUGE.width, GAUGE.height)
            shapes.color = Palette.GOLD
            shapes.rect(GAUGE.x + 3, GAUGE.y + 3 + slide, (GAUGE.width - 6) * filled, GAUGE.height - 6)
        }

        button(REPLAY_BUTTON, GREEN, pointer, slide)
        button(MENU_BUTTON, GREY, pointer, slide)
    }

    private fun drawContent(result: CrashResult, slide: Float) {
        text.centered("CRASH !", 612f + slide, Palette.RED, 7f)

        text.centered("SCORE", 536f + slide, Palette.MUTED, 2f)
        text.centered("${result.score}", 508f + slide, Color.WHITE, 6f)
        if (result.isNewRecord) {
            val isBright = (time * 4).toInt() % 2 == 0
            text.centered("NOUVEAU RECORD !", 448f + slide, if (isBright) Palette.GOLD else Color.WHITE, 3f)
        } else {
            text.centered("RECORD ${result.record}", 446f + slide, Palette.MUTED, 2f)
        }

        batch.draw(coinTexture, PANEL.x + 30, 366f + slide, 38f, 38f)
        text.left("+${result.coins}", PANEL.x + 80, 396f + slide, Palette.GOLD, 4f)
        text.right("TOTAL ${result.totalCoins}", PANEL.x + PANEL.width - 30, 389f + slide, Palette.MUTED, 2f)

        result.nextTeam?.let {
            val name = it.name.replace('_', ' ')
            val isAffordable = result.totalCoins >= it.price
            val label = if (isAffordable) "DISPONIBLE : $name" else "PROCHAINE : $name"
            text.left(label, GAUGE.x, GAUGE.y + 40 + slide, if (isAffordable) Palette.GOLD else Color.WHITE, 2f)
            if (!isAffordable) {
                text.right("${result.totalCoins}/${it.price}", GAUGE.x + GAUGE.width, GAUGE.y + 40 + slide, Palette.MUTED, 2f)
            }
        } ?: text.centered("TOUTES LES VOITURES DÉBLOQUÉES", GAUGE.y + 30 + slide, Palette.GOLD, 2f)

        label(REPLAY_BUTTON, "REJOUER", "TOUCHE R", slide)
        label(MENU_BUTTON, "MENU", "TOUCHE ÉCHAP", slide)
    }

    private fun button(area: Rectangle, color: Color, pointer: Vector2, slide: Float) {
        val fill = if (area.contains(pointer)) color.cpy().lerp(Color.WHITE, 0.2f) else color
        box(area, slide, Color.BLACK, fill, 4f)
        // Ombre basse, pour l'effet de relief des boutons du menu.
        shapes.setColor(0f, 0f, 0f, 0.25f)
        shapes.rect(area.x + 4, area.y + 4 + slide, area.width - 8, 6f)
    }

    private fun box(area: Rectangle, slide: Float, border: Color, fill: Color, thickness: Float) {
        shapes.color = border
        shapes.rect(area.x, area.y + slide, area.width, area.height)
        shapes.color = fill
        shapes.rect(area.x + thickness, area.y + thickness + slide, area.width - 2 * thickness, area.height - 2 * thickness)
    }

    private fun label(area: Rectangle, title: String, hint: String, slide: Float) {
        val center = area.x + area.width / 2
        text.centered(title, area.y + area.height - 16 + slide, Color.WHITE, 3f, center)
        text.centered(hint, area.y - 10 + slide, Palette.MUTED, 1.5f, center)
    }

    private companion object {
        const val SLIDE_DURATION = 0.3f
        const val SLIDE_HEIGHT = 500f
        const val KERB_COUNT = 16

        val PANEL = Rectangle(40f, 170f, 400f, 470f)
        val GAUGE = Rectangle(70f, 300f, 340f, 18f)
        val REPLAY_BUTTON = Rectangle(64f, 216f, 170f, 56f)
        val MENU_BUTTON = Rectangle(246f, 216f, 170f, 56f)

        val GREEN = Color(0.15f, 0.62f, 0.27f, 1f)
        val GREY = Color(0.32f, 0.34f, 0.46f, 1f)
    }
}
