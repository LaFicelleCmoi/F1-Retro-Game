package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.utils.ScreenUtils
import com.badlogic.gdx.utils.viewport.ExtendViewport

/** Outils communs aux écrans : caméra, texte, dessin et souris. */
abstract class BaseScreen(protected val game: F1Game) : ScreenAdapter() {
    protected val settings: Settings get() = game.settings
    protected val batch = SpriteBatch()
    protected val shapes = ShapeRenderer()
    protected val text = PixelText(batch)
    protected val view = VisibleArea()
    protected val ui = PixelUi(shapes, text, view, brightness = { settings.brightness })
    protected val camera = OrthographicCamera()

    /** Montre plus de décor sur les côtés quand la fenêtre est large, sans déformer ni couper le jeu. */
    private val viewport = ExtendViewport(World.WIDTH, World.HEIGHT, 0f, World.HEIGHT, camera)

    override fun resize(width: Int, height: Int) {
        viewport.update(width, height, false)
        view.resize(viewport.worldWidth)
        // La zone de jeu reste au milieu, quelle que soit la largeur visible.
        camera.position.set(World.WIDTH / 2f, World.HEIGHT / 2f, 0f)
        camera.update()
    }

    override fun dispose() {
        batch.dispose()
        shapes.dispose()
        text.dispose()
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

    /** Dessine des formes pleines, avec la transparence. */
    protected fun drawShapes(draw: () -> Unit) {
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        draw()
        shapes.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    /** Efface l'écran et prépare le dessin, en tenant compte de la luminosité. */
    protected fun clear(red: Float, green: Float, blue: Float) {
        // libGDX étend la zone de dessin à toute la fenêtre quand sa taille change,
        // par exemple en plein écran : sans ce rappel, l'image serait étirée.
        viewport.apply()
        val brightness = settings.brightness
        ScreenUtils.clear(red * brightness, green * brightness, blue * brightness, 1f)
        batch.projectionMatrix = camera.combined
        shapes.projectionMatrix = camera.combined
        resetBatchColor()
    }

    protected fun resetBatchColor() {
        val brightness = settings.brightness
        batch.setColor(brightness, brightness, brightness, 1f)
    }
}
