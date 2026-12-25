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
    private val ui: PixelUi,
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
        shapes.rect(ui.view.left, 0f, ui.view.width, World.HEIGHT)

        ui.box(PANEL, Palette.BORDER, Palette.PANEL, slide)
        ui.kerb(PANEL.x, PANEL.y + PANEL.height - 12 + slide, PANEL.width, 12f, 16)
        result.nextTeam?.let { ui.gauge(GAUGE, result.totalCoins.toFloat() / it.price, Palette.GOLD, slide) }
        ui.button(REPLAY_BUTTON, Palette.GREEN, pointer, slide)
        ui.button(MENU_BUTTON, Palette.GREY, pointer, slide)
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

    private fun label(area: Rectangle, title: String, hint: String, slide: Float) {
        ui.buttonLabel(area, title, 3f, slide)
        text.centered(hint, area.y - 10 + slide, Palette.MUTED, 1.5f, area.x + area.width / 2)
    }

    private companion object {
        const val SLIDE_DURATION = 0.3f
        const val SLIDE_HEIGHT = 500f

        val PANEL = Rectangle(40f, 170f, 400f, 470f)
        val GAUGE = Rectangle(70f, 300f, 340f, 18f)
        val REPLAY_BUTTON = Rectangle(64f, 216f, 170f, 56f)
        val MENU_BUTTON = Rectangle(246f, 216f, 170f, 56f)
    }
}
