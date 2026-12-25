package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import kotlin.math.sin

/** Affiche la course et transmet les touches à [GameWorld], qui applique les règles. */
class GameScreen(game: F1Game, playerTeam: Team, rivalTeam: Team) : BaseScreen(game) {
    private val shapes = ShapeRenderer()
    private val backdrop = RaceBackdrop(shapes)
    private val layout = GlyphLayout()
    private val playerTexture = Texture(playerTeam.carTexture)
    private val rivalTexture = Texture(rivalTeam.carTexture)
    private val oilTexture = Texture("obstacle.png")
    private val smallCoinTexture = Texture("coin_small.png")
    private val largeCoinTexture = Texture("coin_large.png")
    private val shieldTexture = Texture("shield.png")
    private val debrisTexture = Texture("debris.png")
    private val tyreTexture = Texture("tyre.png")
    private val bossTexture = Texture("boss.png")
    private val safetyCarTexture = Texture("safety_car.png")

    /** Une image par phase de départ, de l'extinction au feu vert. */
    private val startLights = listOf(
        "gantry_empty.png", "start_1.png", "start_2.png", "start_3.png",
        "start_4.png", "start_5.png", "start_go.png",
    ).map { Texture(it) }

    private val world = GameWorld(settings.highScore, onNewHighScore = { settings.highScore = it })

    /** Pièces de cette course déjà versées dans la cagnotte. */
    private var savedCoins = 0
    private var time = 0f

    override fun render(delta: Float) {
        if (world.state == GameWorld.State.CRASHED) {
            if (isAnyKeyJustPressed(Input.Keys.BACKSPACE, Input.Keys.ESCAPE)) {
                navigateTo(MainMenuScreen(game))
                return
            }
            if (isAnyKeyJustPressed(Input.Keys.R)) {
                world.restart()
                savedCoins = 0
            }
        }
        // Après un gel de la fenêtre, le jeu reprend sans faire de bond.
        val step = delta.coerceAtMost(MAX_STEP)
        time += step
        world.update(step, readInput())
        backdrop.update(step)
        if (world.state == GameWorld.State.CRASHED) saveCoins()

        clear(0.11f, 0.25f, 0.12f)
        shapes.projectionMatrix = camera.combined
        backdrop.drawRoad(world.road, settings.brightness)
        drawRace()
        drawEffects()
        drawTexts()
        if (world.state == GameWorld.State.CRASHED) drawGameOver()
    }

    /** Appelé aussi à la fermeture du jeu : les pièces de la course en cours ne sont pas perdues. */
    override fun hide() = saveCoins()

    private fun saveCoins() {
        if (world.coins == savedCoins) return
        settings.coins += world.coins - savedCoins
        savedCoins = world.coins
    }

    private fun readInput() = PlayerInput(
        left = Gdx.input.isKeyPressed(settings.keyLeft),
        right = Gdx.input.isKeyPressed(settings.keyRight),
        boost = Gdx.input.isKeyPressed(settings.keyBoost),
    )

    private fun drawRace() {
        val spawner = world.spawner
        batch.begin()
        spawner.oilSlicks.forEach { draw(it, oilTexture) }
        spawner.coins.forEach { draw(it, if (it.value == Coin.LARGE) largeCoinTexture else smallCoinTexture) }
        spawner.shields.forEach { draw(it, shieldTexture) }
        spawner.debris.forEach { draw(it, debrisTexture) }
        spawner.rivals.forEach { draw(it, rivalTexture) }
        if (world.events.active == RandomEvent.SAFETY_CAR) drawSafetyCar()
        drawPlayer()
        world.tyres.forEach { draw(it, tyreTexture) }
        world.boss?.let { draw(it, bossTexture) }
        if (world.isGantryVisible) {
            batch.draw(startLights[world.startPhase], CENTER_X - 200, world.gantryY, 400f, 150f)
        }
        batch.end()
    }

    /** La voiture clignote tant qu'elle est invincible et tourne sur elle-même quand elle dérape. */
    private fun drawPlayer() {
        val player = world.player
        if (player.isInvincible && (time * 12).toInt() % 2 == 0) return
        val angle = if (player.isSliding) sin(time * 14f) * 16f else 0f
        batch.draw(
            playerTexture, player.x, player.y, player.width / 2, player.height / 2, player.width, player.height,
            1f, 1f, angle, 0, 0, playerTexture.width, playerTexture.height, false, false,
        )
    }

    /** Entre par le haut au début de l'événement et repart à la fin. */
    private fun drawSafetyCar() {
        val elapsed = RandomEvent.SAFETY_CAR.duration - world.events.remaining
        val visible = minOf(elapsed, world.events.remaining, 1f)
        val y = World.HEIGHT - visible * 230f
        batch.draw(safetyCarTexture, world.road.centerAt(y) - 27f, y, 54f, 108f)
    }

    private fun drawEffects() {
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        when (world.events.active) {
            RandomEvent.RAIN -> backdrop.drawRain()
            RandomEvent.NIGHT -> backdrop.drawNight(world.player, world.spawner.rivals)
            else -> Unit
        }
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        // Bandeau sombre derrière le score, pour qu'il reste lisible.
        shapes.setColor(0f, 0f, 0f, 0.5f)
        shapes.rect(0f, World.HEIGHT - 105, World.WIDTH, 105f)
        if (world.player.hasShield) {
            shapes.setColor(0.2f, 0.7f, 1f, 0.3f)
            shapes.ellipse(world.player.x - 22, world.player.y - 14, 94f, 128f)
        }
        world.boss?.let { boss ->
            if (boss.state == Boss.State.WARNING && (time * 10).toInt() % 2 == 0) {
                shapes.setColor(1f, 0.1f, 0.1f, 0.3f)
                shapes.rect(boss.x, 0f, boss.width, boss.y)
            }
            drawGauge(boss.remaining / Boss.FIGHT_DURATION, 1f, 0.15f, 0.15f)
        }
        world.events.active?.let { drawGauge(world.events.remaining / it.duration, 1f, 0.76f, 0.1f) }
        shapes.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    /** Barre de temps restant, en haut à droite. */
    private fun drawGauge(fraction: Float, red: Float, green: Float, blue: Float) {
        shapes.setColor(0f, 0f, 0f, 0.6f)
        shapes.rect(World.WIDTH - 190, World.HEIGHT - 58, 170f, 10f)
        shapes.setColor(red, green, blue, 1f)
        shapes.rect(World.WIDTH - 190, World.HEIGHT - 58, 170f * fraction, 10f)
    }

    private fun drawTexts() {
        batch.begin()
        text("Score: ${world.score.toInt()}", 20f, World.HEIGHT - 20, Color.YELLOW)
        text("Highscore: ${world.highScore}", 20f, World.HEIGHT - 50, Color.YELLOW)
        text("Pieces: ${settings.coins + world.coins - savedCoins}", 20f, World.HEIGHT - 80, Color.GOLD)

        val status = world.boss?.let { "BOSS NIVEAU ${it.level}" } ?: world.events.active?.label
        if (status != null) text(status, World.WIDTH - 190, World.HEIGHT - 25, Color.WHITE, scale = 1f)

        val isRacing = world.state != GameWorld.State.CRASHED
        if (isRacing && world.announcementTimer > 0f) centeredText(world.announcement, CENTER_Y + 150, Color.ORANGE, scale = 2f)
        if (world.bonusTimer > 0f) {
            val rise = (GameWorld.BONUS_DURATION - world.bonusTimer) * 50
            val message = "DEPASSEMENT RISQUE ! +${world.riskyBonus}"
            text(message, world.player.x - 90, world.player.y + 150 + rise, Color.CYAN, scale = 1f)
        }
        batch.end()
    }

    private fun drawGameOver() {
        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.setColor(0f, 0f, 0f, 0.75f)
        shapes.rect(0f, 0f, World.WIDTH, World.HEIGHT)
        shapes.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)

        batch.begin()
        centeredText("CRASH !", CENTER_Y + 100, Color.RED, scale = 3f)
        centeredText("Score final : ${world.score.toInt()}", CENTER_Y + 40, Color.WHITE)
        centeredText("Pieces gagnees : ${world.coins}", CENTER_Y + 10, Color.GOLD)
        centeredText("[ R ] - Rejouer", CENTER_Y - 40, Color.WHITE)
        centeredText("[ ECHAP ] - Retour Menu", CENTER_Y - 80, Color.WHITE)
        batch.end()
    }

    private fun draw(entity: Entity, texture: Texture) =
        batch.draw(texture, entity.x, entity.y, entity.width, entity.height)

    private fun text(value: String, x: Float, y: Float, color: Color, scale: Float = 1.2f) {
        font.color = color
        font.data.setScale(scale)
        font.draw(batch, value, x, y)
    }

    /** Texte centré, réduit s'il dépasse la largeur de l'écran. */
    private fun centeredText(value: String, y: Float, color: Color, scale: Float = 1.2f) {
        font.data.setScale(scale)
        layout.setText(font, value)
        val fitted = scale * ((World.WIDTH - 40) / layout.width).coerceAtMost(1f)
        font.data.setScale(fitted)
        layout.setText(font, value)
        text(value, (World.WIDTH - layout.width) / 2, y, color, fitted)
    }

    override fun dispose() {
        super.dispose()
        shapes.dispose()
        listOf(
            playerTexture, rivalTexture, oilTexture, smallCoinTexture, largeCoinTexture,
            shieldTexture, debrisTexture, tyreTexture, bossTexture, safetyCarTexture,
        ).forEach(Texture::dispose)
        startLights.forEach(Texture::dispose)
    }

    private companion object {
        const val CENTER_X = World.WIDTH / 2f
        const val CENTER_Y = World.HEIGHT / 2f
        const val MAX_STEP = 0.05f
    }
}
