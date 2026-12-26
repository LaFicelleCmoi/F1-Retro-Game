package com.f1.game

import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2

class MainMenuScreen(game: F1Game) : BaseScreen(game) {
    private val title = Texture("ui_title.png")
    private val arrowLeft = Texture("ui_arrow_left.png")
    private val arrowRight = Texture("ui_arrow_right.png")
    private val coin = Texture("coin_large.png")
    private val cards = Team.entries.associateWith { Texture(it.cardTexture) }

    /** Voiture affichée. Elle est mémorisée au départ d'une course, à l'achat ou en ouvrant les options. */
    private var playerTeam = game.settings.playerTeam
    private var rivalTeam = game.settings.rivalTeam

    private val isUnlocked: Boolean get() = settings.isUnlocked(playerTeam)
    private val isAffordable: Boolean get() = settings.coins >= playerTeam.price

    override fun render(delta: Float) {
        val click = clickPosition()
        fun clicked(area: Rectangle) = click != null && area.contains(click)

        if (isAnyKeyJustPressed(Input.Keys.O) || clicked(OPTIONS_BUTTON)) {
            rememberPlayer()
            navigateTo(OptionsScreen(game))
            return
        }
        if (isAnyKeyJustPressed(Input.Keys.ENTER, Input.Keys.SPACE) || clicked(MAIN_BUTTON)) {
            if (isUnlocked) {
                rememberPlayer()
                navigateTo(GameScreen(game, playerTeam, rivalTeam))
                return
            }
            // Un premier appui achète la voiture, le suivant lance la course.
            settings.unlock(playerTeam)
            rememberPlayer()
        }

        if (isAnyKeyJustPressed(Input.Keys.LEFT, Input.Keys.Q) || clicked(PLAYER_PREVIOUS)) {
            playerTeam = playerTeam.previous()
        }
        if (isAnyKeyJustPressed(Input.Keys.RIGHT, Input.Keys.D) || clicked(PLAYER_NEXT)) {
            playerTeam = playerTeam.next()
        }
        if (isAnyKeyJustPressed(Input.Keys.UP, Input.Keys.Z) || clicked(RIVAL_PREVIOUS)) {
            selectRival(rivalTeam.previous())
        }
        if (isAnyKeyJustPressed(Input.Keys.DOWN, Input.Keys.S) || clicked(RIVAL_NEXT) || clicked(RIVAL_FRAME)) {
            selectRival(rivalTeam.next())
        }

        clear(0.08f, 0.08f, 0.13f)
        val pointer = pointerPosition()
        drawShapes { drawPanels(pointer) }
        batch.begin()
        drawContent()
        batch.end()
        drawShapes { drawStatGauges() }
    }

    private fun rememberPlayer() {
        if (isUnlocked) settings.playerTeam = playerTeam
    }

    private fun selectRival(team: Team) {
        rivalTeam = team
        settings.rivalTeam = team
    }

    private fun drawPanels(pointer: Vector2) {
        ui.checkeredBackground()
        ui.topBand()
        ui.button(OPTIONS_BUTTON, Palette.GREY, pointer)

        ui.box(PLAYER_PANEL, Palette.BORDER, Palette.PANEL)
        ui.box(PLAYER_FRAME, if (isUnlocked) Palette.GREEN else Palette.GREY, Color.BLACK)
        ui.button(PLAYER_PREVIOUS, Palette.GREY, pointer)
        ui.button(PLAYER_NEXT, Palette.GREY, pointer)
        drawTeamMarkers()

        ui.box(RIVAL_PANEL, Palette.BORDER, Palette.PANEL)
        ui.box(RIVAL_FRAME, Palette.RED, Color.BLACK)
        ui.button(RIVAL_PREVIOUS, Palette.GREY, pointer)
        ui.button(RIVAL_NEXT, Palette.GREY, pointer)

        val color = when {
            isUnlocked -> Palette.GREEN
            isAffordable -> Palette.ORANGE
            else -> Palette.GREY
        }
        ui.button(MAIN_BUTTON, color, pointer)
    }

    /** Un repère par écurie : blanc si elle est débloquée, doré pour celle affichée. */
    private fun drawTeamMarkers() {
        val step = 20f
        val start = CENTER_X - (Team.entries.size - 1) * step / 2
        Team.entries.forEach {
            val size = if (it == playerTeam) 12f else 8f
            val color = when {
                it == playerTeam -> Palette.GOLD
                settings.isUnlocked(it) -> Color.WHITE
                else -> Palette.GREY
            }
            ui.rect(start + it.ordinal * step - size / 2, MARKERS_Y - size / 2, size, size, color)
        }
    }

    private fun drawContent() {
        batch.draw(coin, 14f, PixelUi.BAND_BOTTOM + 14, 32f, 32f)
        text.left("${settings.coins}", 54f, World.HEIGHT - 19, Palette.GOLD, 3f)
        text.centered("RECORD", World.HEIGHT - 5, Palette.MUTED, 1.5f)
        text.centered("${settings.highScore}", World.HEIGHT - 20, Color.WHITE, 3f)
        ui.buttonLabel(OPTIONS_BUTTON, "OPTIONS", 2f)

        batch.draw(title, CENTER_X - 210, 650f, 420f, 70f)

        text.centered("VOTRE VOITURE", PLAYER_PANEL.y + PLAYER_PANEL.height - 13, Palette.CYAN, 2f)
        drawCard(playerTeam, PLAYER_FRAME, isDark = !isUnlocked)
        STATS.forEachIndexed { row, (label, _) -> text.left(label, STATS_X, statTop(row), Color.WHITE, 1.5f) }
        drawArrows(PLAYER_PREVIOUS, PLAYER_NEXT)
        if (!isUnlocked) drawPrice()

        text.centered("ADVERSAIRE", RIVAL_PANEL.y + RIVAL_PANEL.height - 11, Palette.RED, 2f)
        drawCard(rivalTeam, RIVAL_FRAME, isDark = false)
        drawArrows(RIVAL_PREVIOUS, RIVAL_NEXT)

        val missing = playerTeam.price - settings.coins
        when {
            isUnlocked -> ui.buttonLabel(MAIN_BUTTON, "COURIR !", 4f)
            isAffordable -> ui.buttonLabel(MAIN_BUTTON, "DÉBLOQUER", 4f)
            else -> ui.buttonLabel(MAIN_BUTTON, "IL MANQUE $missing PIÈCES", 2f, color = Palette.MUTED)
        }
        text.centered("ESPACE : VALIDER   FLÈCHES : CHOISIR   O : OPTIONS", 30f, Palette.MUTED, 1.5f)
    }

    private fun drawCard(team: Team, frame: Rectangle, isDark: Boolean) {
        val light = settings.brightness * if (isDark) 0.35f else 1f
        batch.setColor(light, light, light, 1f)
        batch.draw(cards.getValue(team), frame.x + 4, frame.y + 4, frame.width - 8, frame.height - 8)
        resetBatchColor()
    }

    /** Une case par niveau, à dessiner par-dessus la carte. */
    private fun drawStatGauges() = STATS.forEachIndexed { row, (_, level) ->
        repeat(CarStats.MAX) {
            val color = if (it < level(playerTeam.stats)) Palette.GOLD else Palette.GREY
            ui.rect(GAUGES_X + it * 17f, statTop(row) - 10.5f, 14f, 10f, color)
        }
    }

    private fun statTop(row: Int) = PLAYER_FRAME.y + PLAYER_FRAME.height - 12f - row * 16f

    private fun drawArrows(previous: Rectangle, next: Rectangle) {
        batch.draw(arrowLeft, previous.x + 9, previous.y + 14, previous.width - 20, previous.height - 24)
        batch.draw(arrowRight, next.x + 11, next.y + 14, next.width - 20, next.height - 24)
    }

    private fun drawPrice() {
        val price = "${playerTeam.price}"
        val left = CENTER_X - (text.widthOf(price, 5f) + 50) / 2
        val middle = PLAYER_FRAME.y + PLAYER_FRAME.height / 2
        batch.draw(coin, left, middle - 19, 40f, 40f)
        text.left(price, left + 50, middle + 19, Palette.GOLD, 5f)
    }

    override fun dispose() {
        super.dispose()
        listOf(title, arrowLeft, arrowRight, coin).forEach(Texture::dispose)
        cards.values.forEach(Texture::dispose)
    }

    private companion object {
        const val CENTER_X = World.WIDTH / 2f
        const val MARKERS_Y = 362f

        val OPTIONS_BUTTON = Rectangle(World.WIDTH - 118, PixelUi.BAND_BOTTOM + 10, 106f, 40f)

        val PLAYER_PANEL = Rectangle(16f, 344f, 448f, 290f)
        val PLAYER_FRAME = Rectangle(90f, 378f, 300f, 222f)
        val PLAYER_PREVIOUS = Rectangle(30f, 460f, 48f, 58f)
        val PLAYER_NEXT = Rectangle(402f, 460f, 48f, 58f)

        /** Qualités de la voiture du joueur, affichées en haut de sa carte. */
        val STATS = listOf<Pair<String, (CarStats) -> Int>>(
            "VITESSE" to CarStats::speed,
            "TENUE DE ROUTE" to CarStats::handling,
            "ACCÉLÉRATION" to CarStats::acceleration,
        )
        val STATS_X = PLAYER_FRAME.x + 14f
        val GAUGES_X = STATS_X + 134f

        val RIVAL_PANEL = Rectangle(16f, 146f, 448f, 182f)
        val RIVAL_FRAME = Rectangle(145f, 156f, 190f, 141f)
        val RIVAL_PREVIOUS = Rectangle(85f, 198f, 48f, 58f)
        val RIVAL_NEXT = Rectangle(347f, 198f, 48f, 58f)

        val MAIN_BUTTON = Rectangle(90f, 50f, 300f, 80f)
    }
}
