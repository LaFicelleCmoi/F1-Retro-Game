package com.f1.game

import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.math.Rectangle

class MainMenuScreen(game: F1Game) : BaseScreen(game) {
    private val title = Texture("ui_title.png")
    private val arrowLeft = Texture("ui_arrow_left.png")
    private val arrowRight = Texture("ui_arrow_right.png")
    private val confirm = Texture("ui_confirm.png")
    private val options = Texture("ui_options.png")
    private val coin = Texture("coin_large.png")
    private val cards = Team.entries.associateWith { Texture(it.cardTexture) }

    private var playerTeam = Team.ALPINE
    private var rivalTeam = Team.MCLAREN

    /** Vrai après une tentative d'achat sans assez de pièces. */
    private var isShortOfCoins = false

    override fun render(delta: Float) {
        val click = clickPosition()
        fun clicked(area: Rectangle) = click != null && area.contains(click)

        if (isAnyKeyJustPressed(Input.Keys.O) || clicked(OPTIONS_AREA)) {
            navigateTo(OptionsScreen(game))
            return
        }
        if (isAnyKeyJustPressed(Input.Keys.ENTER, Input.Keys.SPACE) || clicked(CONFIRM_AREA)) {
            if (settings.isUnlocked(playerTeam)) {
                navigateTo(GameScreen(game, playerTeam, rivalTeam))
                return
            }
            // Un premier appui achète la voiture, le suivant lance la course.
            isShortOfCoins = !settings.unlock(playerTeam)
        }

        if (isAnyKeyJustPressed(Input.Keys.LEFT, Input.Keys.Q) || clicked(LEFT_ARROW_AREA)) {
            selectPlayer(playerTeam.previous())
        }
        if (isAnyKeyJustPressed(Input.Keys.RIGHT, Input.Keys.D) || clicked(RIGHT_ARROW_AREA)) {
            selectPlayer(playerTeam.next())
        }
        if (isAnyKeyJustPressed(Input.Keys.UP, Input.Keys.Z)) rivalTeam = rivalTeam.previous()
        if (isAnyKeyJustPressed(Input.Keys.DOWN, Input.Keys.S) || clicked(RIVAL_CARD_AREA)) {
            rivalTeam = rivalTeam.next()
        }

        draw()
    }

    private fun selectPlayer(team: Team) {
        playerTeam = team
        isShortOfCoins = false
    }

    private fun draw() {
        clear(0.12f, 0.12f, 0.15f)
        batch.begin()
        batch.draw(options, World.WIDTH - 60, World.HEIGHT - 60, 50f, 50f)
        batch.draw(title, CENTER_X - 200, World.HEIGHT - 120, 400f, 70f)

        font.color = Color.CYAN
        font.draw(batch, "VOTRE F1 (< >)", CENTER_X - 70, World.HEIGHT - 180)
        batch.draw(arrowLeft, CENTER_X - 200, ARROW_Y, 40f, 50f)
        val isUnlocked = settings.isUnlocked(playerTeam)
        val brightness = settings.brightness
        if (!isUnlocked) batch.setColor(brightness * 0.35f, brightness * 0.35f, brightness * 0.35f, 1f)
        batch.draw(cards.getValue(playerTeam), CENTER_X - 140, World.HEIGHT - 400, 280f, 180f)
        batch.setColor(brightness, brightness, brightness, 1f)
        if (!isUnlocked) drawPrice()
        font.color = Color.GOLD
        font.draw(batch, "Pieces: ${settings.coins}", 20f, World.HEIGHT - 20)
        batch.draw(arrowRight, CENTER_X + 160, ARROW_Y, 40f, 50f)

        font.color = Color.RED
        font.draw(batch, "ADVERSAIRE PRINCIPAL (Clic / Haut-Bas)", CENTER_X - 165, World.HEIGHT - 450)
        batch.draw(cards.getValue(rivalTeam), CENTER_X - 90, World.HEIGHT - 600, 180f, 115f)

        batch.draw(confirm, CENTER_X - 100, 40f, 200f, 60f)
        font.color = Color.WHITE
        font.draw(batch, if (isUnlocked) "ESPACE ou CLIC" else "ESPACE ou CLIC : DEBLOQUER", CENTER_X - (if (isUnlocked) 70 else 125), 30f)
        batch.end()
    }

    private fun drawPrice() {
        batch.draw(coin, CENTER_X - 50, World.HEIGHT - 322, 38f, 38f)
        font.color = Color.GOLD
        font.data.setScale(2f)
        font.draw(batch, "${playerTeam.price}", CENTER_X, World.HEIGHT - 290)
        font.data.setScale(1.2f)
        if (isShortOfCoins) {
            font.color = Color.ORANGE
            font.draw(batch, "Il manque ${playerTeam.price - settings.coins} pieces", CENTER_X - 85, World.HEIGHT - 410)
        }
    }

    override fun dispose() {
        super.dispose()
        listOf(title, arrowLeft, arrowRight, confirm, options, coin).forEach(Texture::dispose)
        cards.values.forEach(Texture::dispose)
    }

    private companion object {
        const val CENTER_X = World.WIDTH / 2f
        const val ARROW_Y = World.HEIGHT - 350f

        val OPTIONS_AREA = Rectangle(World.WIDTH - 60, World.HEIGHT - 60, 50f, 50f)
        val CONFIRM_AREA = Rectangle(CENTER_X - 100, 40f, 200f, 60f)
        val RIVAL_CARD_AREA = Rectangle(CENTER_X - 90, World.HEIGHT - 600, 180f, 115f)

        // Les flèches ont une marge de clic de 15 autour de l'image.
        val LEFT_ARROW_AREA = Rectangle(CENTER_X - 215, ARROW_Y - 15, 70f, 80f)
        val RIGHT_ARROW_AREA = Rectangle(CENTER_X + 145, ARROW_Y - 15, 70f, 80f)
    }
}
