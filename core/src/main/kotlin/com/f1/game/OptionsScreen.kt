package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.math.Vector2
import kotlin.math.roundToInt
import kotlin.reflect.KMutableProperty1

class OptionsScreen(game: F1Game) : BaseScreen(game) {
    /** Touche configurable, avec la position verticale de sa ligne à l'écran. */
    private enum class Binding(val label: String, val rowY: Float, val key: KMutableProperty1<Settings, Int>) {
        LEFT("Aller a Gauche", 385f, Settings::keyLeft),
        RIGHT("Aller a Droite", 315f, Settings::keyRight),
        BOOST("Activer Boost", 245f, Settings::keyBoost),
    }

    private val shapes = ShapeRenderer()

    /** Commande en attente d'une nouvelle touche, ou null. */
    private var rebinding: Binding? = null

    override fun render(delta: Float) {
        val binding = rebinding
        if (binding != null) {
            rebind(binding)
        } else {
            val click = clickPosition()
            val backClicked = click != null && click.y > 60 && click.y < 120
            if (backClicked || isAnyKeyJustPressed(Input.Keys.ESCAPE, Input.Keys.BACKSPACE)) {
                navigateTo(MainMenuScreen(game))
                return
            }
            if (click != null) handleClick(click)
        }

        clear(0.12f, 0.12f, 0.15f)
        drawPanels()
        drawTexts()
    }

    private fun rebind(binding: Binding) {
        if (isAnyKeyJustPressed(Input.Keys.ESCAPE)) {
            rebinding = null
            return
        }
        val key = REBINDABLE_KEYS.firstOrNull(Gdx.input::isKeyJustPressed) ?: return
        binding.key.set(settings, key)
        rebinding = null
    }

    private fun handleClick(click: Vector2) {
        if (click.y > 620 && click.y < 670) toggleFullscreen()
        if (click.y > 540 && click.y < 590) {
            if (click.x > 60 && click.x < 140) changeBrightness(-0.1f)
            if (click.x > 340 && click.x < 420) changeBrightness(0.1f)
        }
        Binding.entries.firstOrNull { click.y > it.rowY - 5 && click.y < it.rowY + 45 }?.let { rebinding = it }
    }

    private fun toggleFullscreen() {
        settings.isFullscreen = !settings.isFullscreen
        if (settings.isFullscreen) {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.displayMode)
        } else {
            Gdx.graphics.setWindowedMode(World.WIDTH.toInt(), World.HEIGHT.toInt())
        }
    }

    private fun changeBrightness(change: Float) {
        settings.brightness = (settings.brightness + change).coerceIn(0.2f, 2f)
    }

    private fun drawPanels() {
        val brightness = settings.brightness
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)

        shapes.setColor(0.2f * brightness, 0.2f * brightness, 0.25f * brightness, 0.8f)
        shapes.rect(20f, 520f, World.WIDTH - 40, 180f)
        shapes.rect(20f, 220f, World.WIDTH - 40, 260f)

        shapes.setColor(0.3f * brightness, 0.3f * brightness, 0.35f * brightness, 1f)
        Binding.entries.forEach { shapes.rect(40f, it.rowY, World.WIDTH - 80, 40f) }

        shapes.setColor(0.8f * brightness, 0.1f * brightness, 0.1f * brightness, 0.3f)
        shapes.rect(100f, 70f, World.WIDTH - 200, 45f)

        shapes.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    private fun drawTexts() {
        batch.begin()
        text("OPTIONS", CENTER_X - 60, 760f, Color.YELLOW)

        text("- AFFICHAGE -", CENTER_X - 85, 680f, Color.CYAN)
        text(if (settings.isFullscreen) "[ PLEIN ECRAN ]" else "[ MODE FENETRE ]", CENTER_X - 95, 640f, Color.WHITE)
        text("[-]", 80f, 570f, Color.LIGHT_GRAY)
        text("Luminosite: ${(settings.brightness * 100).roundToInt()}%", 140f, 570f, Color.WHITE)
        text("[+]", 360f, 570f, Color.LIGHT_GRAY)

        text("- CONTROLES -", CENTER_X - 85, 460f, Color.CYAN)
        Binding.entries.forEach {
            val isWaiting = it == rebinding
            val keyName = if (isWaiting) "Appuyez..." else "[ ${Input.Keys.toString(it.key.get(settings))} ]"
            text(it.label, 60f, it.rowY + 27, Color.WHITE)
            text(keyName, 280f, it.rowY + 27, if (isWaiting) Color.ORANGE else Color.YELLOW)
        }

        text("RETOUR AU MENU", CENTER_X - 100, 100f, Color.WHITE)
        batch.end()
    }

    private fun text(value: String, x: Float, y: Float, color: Color) {
        font.color = color
        font.draw(batch, value, x, y)
    }

    override fun dispose() {
        super.dispose()
        shapes.dispose()
    }

    private companion object {
        const val CENTER_X = World.WIDTH / 2f
        val REBINDABLE_KEYS = 8..255
    }
}
