package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import kotlin.math.roundToInt
import kotlin.reflect.KMutableProperty1

class OptionsScreen(game: F1Game) : BaseScreen(game) {
    /** Touche configurable, avec la position de son bouton à l'écran. */
    private enum class Binding(val label: String, y: Float, val key: KMutableProperty1<Settings, Int>) {
        LEFT("GAUCHE", 356f, Settings::keyLeft),
        RIGHT("DROITE", 292f, Settings::keyRight),
        BOOST("BOOST", 228f, Settings::keyBoost);

        val button = Rectangle(230f, y, 210f, 50f)
    }

    /** Commande en attente d'une nouvelle touche, ou null. */
    private var rebinding: Binding? = null
    private var time = 0f

    override fun render(delta: Float) {
        time += delta
        val binding = rebinding
        if (binding != null) {
            rebind(binding)
        } else {
            val click = clickPosition()
            val isBackClicked = click != null && BACK_BUTTON.contains(click)
            if (isBackClicked || isAnyKeyJustPressed(Input.Keys.ESCAPE, Input.Keys.BACKSPACE)) {
                navigateTo(MainMenuScreen(game))
                return
            }
            if (click != null) handleClick(click)
        }

        clear(0.08f, 0.08f, 0.13f)
        val pointer = pointerPosition()
        drawShapes { drawPanels(pointer) }
        batch.begin()
        drawTexts()
        batch.end()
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
        when {
            SCREEN_BUTTON.contains(click) -> toggleFullscreen()
            DARKER_BUTTON.contains(click) -> changeBrightness(-0.1f)
            BRIGHTER_BUTTON.contains(click) -> changeBrightness(0.1f)
            else -> rebinding = Binding.entries.firstOrNull { it.button.contains(click) }
        }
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
        settings.brightness = (settings.brightness + change).coerceIn(MIN_BRIGHTNESS, MAX_BRIGHTNESS)
    }

    private fun drawPanels(pointer: Vector2) {
        ui.checkeredBackground()
        ui.topBand()

        ui.box(DISPLAY_PANEL, Palette.BORDER, Palette.PANEL)
        ui.button(SCREEN_BUTTON, if (settings.isFullscreen) Palette.GREEN else Palette.GREY, pointer)
        ui.button(DARKER_BUTTON, Palette.GREY, pointer)
        ui.button(BRIGHTER_BUTTON, Palette.GREY, pointer)
        val fraction = (settings.brightness - MIN_BRIGHTNESS) / (MAX_BRIGHTNESS - MIN_BRIGHTNESS)
        ui.gauge(BRIGHTNESS_GAUGE, fraction, Palette.GOLD)

        ui.box(KEYS_PANEL, Palette.BORDER, Palette.PANEL)
        Binding.entries.forEach { ui.button(it.button, if (it == rebinding) Palette.ORANGE else Palette.GREY, pointer) }

        ui.button(BACK_BUTTON, Palette.RED, pointer)
    }

    private fun drawTexts() {
        text.centered("OPTIONS", World.HEIGHT - 15, Color.WHITE, 4f)

        text.centered("AFFICHAGE", 698f, Palette.CYAN, 2f)
        text.left("ÉCRAN", LABEL_X, 653f, Color.WHITE, 2f)
        ui.buttonLabel(SCREEN_BUTTON, if (settings.isFullscreen) "PLEIN ÉCRAN" else "FENÊTRE", 2f)
        text.left("LUMINOSITÉ", LABEL_X, 578f, Color.WHITE, 2f)
        text.right("${(settings.brightness * 100).roundToInt()}%", 440f, 578f, Palette.GOLD, 2f)
        ui.buttonLabel(DARKER_BUTTON, "-", 3f)
        ui.buttonLabel(BRIGHTER_BUTTON, "+", 3f)

        text.centered("COMMANDES", 446f, Palette.CYAN, 2f)
        Binding.entries.forEach {
            val isWaiting = it == rebinding
            text.left(it.label, LABEL_X, it.button.y + 33, Color.WHITE, 2f)
            val isShown = !isWaiting || (time * 3).toInt() % 2 == 0
            if (isShown) ui.buttonLabel(it.button, if (isWaiting) "APPUYEZ..." else keyName(it.key.get(settings)), 2f)
        }
        val hint = if (rebinding == null) "CLIQUEZ SUR UNE TOUCHE POUR LA CHANGER" else "ÉCHAP POUR ANNULER"
        text.centered(hint, 212f, Palette.MUTED, 1.5f)

        ui.buttonLabel(BACK_BUTTON, "RETOUR", 3f)
        text.centered("TOUCHE ÉCHAP", 68f, Palette.MUTED, 1.5f)
    }

    private fun keyName(key: Int): String = when (key) {
        Input.Keys.LEFT -> "FLÈCHE GAUCHE"
        Input.Keys.RIGHT -> "FLÈCHE DROITE"
        Input.Keys.UP -> "FLÈCHE HAUT"
        Input.Keys.DOWN -> "FLÈCHE BAS"
        Input.Keys.SPACE -> "ESPACE"
        Input.Keys.ENTER -> "ENTRÉE"
        else -> Input.Keys.toString(key).orEmpty().uppercase()
    }

    private companion object {
        const val LABEL_X = 44f
        const val MIN_BRIGHTNESS = 0.2f
        const val MAX_BRIGHTNESS = 2f
        val REBINDABLE_KEYS = 8..255

        val DISPLAY_PANEL = Rectangle(24f, 486f, 432f, 230f)
        val SCREEN_BUTTON = Rectangle(230f, 620f, 210f, 50f)
        val DARKER_BUTTON = Rectangle(44f, 502f, 50f, 50f)
        val BRIGHTNESS_GAUGE = Rectangle(106f, 516f, 268f, 22f)
        val BRIGHTER_BUTTON = Rectangle(386f, 502f, 54f, 50f)

        val KEYS_PANEL = Rectangle(24f, 184f, 432f, 280f)
        val BACK_BUTTON = Rectangle(130f, 78f, 220f, 66f)
    }
}
