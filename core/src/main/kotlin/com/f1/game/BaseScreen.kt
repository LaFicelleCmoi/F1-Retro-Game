package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.FitViewport

/** Outils communs aux écrans : caméra, texte, dessin et souris. */
abstract class BaseScreen(protected val game: F1Game) : ScreenAdapter() {
    protected val settings: Settings get() = game.settings
    protected val batch = SpriteBatch()
    protected val font = BitmapFont().apply { data.setScale(1.2f) }
    protected val camera = OrthographicCamera()
    private val viewport = FitViewport(World.WIDTH, World.HEIGHT, camera)

    override fun resize(width: Int, height: Int) = viewport.update(width, height, true)

    override fun dispose() {
        batch.dispose()
        font.dispose()
    }

    /** Affiche l'écran [next] et libère celui-ci. */
    protected fun navigateTo(next: BaseScreen) {
        game.setScreen(next)
        dispose()
    }

    protected fun isAnyKeyJustPressed(vararg keys: Int): Boolean = keys.any(Gdx.input::isKeyJustPressed)

    /** Position du clic gauche dans le monde virtuel, ou null s'il n'y en a pas. */
    protected fun clickPosition(): Vector2? {
        if (!Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) return null
        return pointerPosition()
    }

    /** Position de la souris dans le monde virtuel. */
    protected fun pointerPosition(): Vector2 =
        viewport.unproject(Vector2(Gdx.input.x.toFloat(), Gdx.input.y.toFloat()))

    /** Efface l'écran et prépare le dessin, en tenant compte de la luminosité. */
    protected fun clear(red: Float, green: Float, blue: Float) {
        // libGDX étend la zone de dessin à toute la fenêtre quand sa taille change,
        // par exemple en plein écran : sans ce rappel, l'image serait étirée.
        viewport.apply()
        val brightness = settings.brightness
        ScreenUtils.clear(red * brightness, green * brightness, blue * brightness, 1f)
        batch.projectionMatrix = camera.combined
        batch.setColor(brightness, brightness, brightness, 1f)
    }
}
