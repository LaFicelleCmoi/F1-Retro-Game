package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import kotlin.math.sin

/** Affiche la course et transmet les touches à [GameWorld], qui applique les règles. */
class GameScreen(game: F1Game, playerTeam: Team, rivalTeam: Team) : BaseScreen(game) {
    private val shapes = ShapeRenderer()
    private val backdrop = RaceBackdrop(shapes)
    private val pixelText = PixelText(batch)
    private val playerTexture = Texture(playerTeam.carTexture)
    private val rivalTexture = Texture(rivalTeam.carTexture)
    private val oilTexture = Texture("obstacle.png")
    private val smallCoinTexture = Texture("coin_small.png")
    private val largeCoinTexture = Texture("coin_large.png")
    private val shieldTexture = Texture("shield.png")
    private val crashPanel = CrashPanel(batch, shapes, pixelText, largeCoinTexture)
    private val hud = RaceHud(batch, shapes, pixelText, largeCoinTexture)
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
            val click = clickPosition()
            if (isAnyKeyJustPressed(Input.Keys.BACKSPACE, Input.Keys.ESCAPE) || crashPanel.isMenuClicked(click)) {
                navigateTo(MainMenuScreen(game))
                return
            }
            if (isAnyKeyJustPressed(Input.Keys.R) || crashPanel.isReplayClicked(click)) {
                world.restart()
                crashPanel.restartAnimation()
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
        if (world.state == GameWorld.State.CRASHED) {
            crashPanel.draw(step, crashResult(), pointerPosition())
        } else {
            drawTexts()
        }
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
        if (world.player.hasShield) {
            shapes.setColor(0.2f, 0.7f, 1f, 0.3f)
            shapes.ellipse(world.player.x - 22, world.player.y - 14, 94f, 128f)
        }
        world.boss?.let { boss ->
            if (boss.state == Boss.State.WARNING && (time * 10).toInt() % 2 == 0) {
                shapes.setColor(1f, 0.1f, 0.1f, 0.3f)
                shapes.rect(boss.x, 0f, boss.width, boss.y)
            }
        }
        if (world.state != GameWorld.State.CRASHED) hud.drawShapes(world)
        shapes.end()
        Gdx.gl.glDisable(GL20.GL_BLEND)
    }

    private fun drawTexts() {
        batch.begin()
        hud.drawContent(world, coins = settings.coins + world.coins - savedCoins)
        if (world.announcementTimer > 0f) {
            // Taille réduite si l'annonce est trop longue pour l'écran.
            val scale = (World.WIDTH - 40) / pixelText.widthOf(world.announcement, 1f)
            pixelText.centered(world.announcement, World.HEIGHT / 2f + 150, Palette.GOLD, scale.coerceAtMost(4f))
        }
        if (world.bonusTimer > 0f) {
            val rise = (GameWorld.BONUS_DURATION - world.bonusTimer) * 50
            val message = "DÉPASSEMENT RISQUÉ ! +${world.riskyBonus}"
            val halfWidth = pixelText.widthOf(message, 2f) / 2
            val center = world.player.centerX.coerceIn(halfWidth + 10, World.WIDTH - halfWidth - 10)
            pixelText.centered(message, world.player.y + 150 + rise, Palette.CYAN, 2f, center)
        }
        batch.end()
    }

    private fun crashResult() = CrashResult(
        score = world.score.toInt(),
        record = world.highScore,
        isNewRecord = world.isNewRecord,
        coins = world.coins,
        totalCoins = settings.coins,
        nextTeam = settings.nextLockedTeam(),
    )

    private fun draw(entity: Entity, texture: Texture) =
        batch.draw(texture, entity.x, entity.y, entity.width, entity.height)

    override fun dispose() {
        super.dispose()
        shapes.dispose()
        pixelText.dispose()
        listOf(
            playerTexture, rivalTexture, oilTexture, smallCoinTexture, largeCoinTexture,
            shieldTexture, debrisTexture, tyreTexture, bossTexture, safetyCarTexture,
        ).forEach(Texture::dispose)
        startLights.forEach(Texture::dispose)
    }

    private companion object {
        const val CENTER_X = World.WIDTH / 2f
        const val MAX_STEP = 0.05f
    }
}
