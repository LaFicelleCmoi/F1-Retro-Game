package com.f1.game

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.glutils.ShapeRenderer

/** Affiche la course et transmet les touches à [GameWorld], qui applique les règles. */
class GameScreen(game: F1Game, playerTeam: Team, rivalTeam: Team) : BaseScreen(game) {
    private val shapes = ShapeRenderer()
    private val playerTexture = Texture(playerTeam.carTexture)
    private val rivalTexture = Texture(rivalTeam.carTexture)
    private val obstacleTexture = Texture("obstacle.png")

    /** Une image par phase de départ, de l'extinction au feu vert. */
    private val startLights = listOf(
        "gantry_empty.png", "start_1.png", "start_2.png", "start_3.png",
        "start_4.png", "start_5.png", "start_go.png",
    ).map { Texture(it) }

    private val world = GameWorld(settings.highScore, onNewHighScore = { settings.highScore = it })

    override fun render(delta: Float) {
        if (world.state == GameWorld.State.CRASHED) {
            if (isAnyKeyJustPressed(Input.Keys.BACKSPACE, Input.Keys.ESCAPE)) {
                navigateTo(MainMenuScreen(game))
                return
            }
            if (isAnyKeyJustPressed(Input.Keys.R)) world.restart()
        }
        world.update(delta, readInput())

        clear(0.15f, 0.15f, 0.15f)
        drawRoad()
        drawRace()
        if (world.state == GameWorld.State.CRASHED) drawGameOver()
    }

    private fun readInput() = PlayerInput(
        left = Gdx.input.isKeyPressed(settings.keyLeft),
        right = Gdx.input.isKeyPressed(settings.keyRight),
        boost = Gdx.input.isKeyPressed(settings.keyBoost),
    )

    private fun drawRoad() {
        shapes.projectionMatrix = camera.combined
        shapes.begin(ShapeRenderer.ShapeType.Filled)
        shapes.color = Color.WHITE
        repeat(15) {
            shapes.rect(CENTER_X - 5, world.roadOffset + it * GameWorld.ROAD_DASH_SPACING, 10f, 50f)
        }
        shapes.end()
    }

    private fun drawRace() {
        batch.begin()
        draw(world.player, playerTexture)
        world.rivals.forEach { draw(it, rivalTexture) }
        world.obstacles.forEach { draw(it, obstacleTexture) }

        if (world.isGantryVisible) {
            batch.draw(startLights[world.startPhase], CENTER_X - 200, world.gantryY, 400f, 150f)
        }

        if (world.bonusTimer > 0f) {
            val rise = (GameWorld.BONUS_DURATION - world.bonusTimer) * 50
            text(
                "DEPASSEMENT RISQUE ! +${GameWorld.RISKY_BONUS}",
                world.player.x - 90, world.player.y + 150 + rise, Color.CYAN, scale = 1f,
            )
        }

        text("Score: ${world.score.toInt()}", 20f, World.HEIGHT - 20, Color.YELLOW)
        text("Highscore: ${world.highScore}", 20f, World.HEIGHT - 50, Color.YELLOW)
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
        text("CRASH !", CENTER_X - 85, CENTER_Y + 100, Color.RED, scale = 3f)
        text("Score final : ${world.score.toInt()}", CENTER_X - 90, CENTER_Y + 40, Color.WHITE)
        text("[ R ] - Rejouer", CENTER_X - 70, CENTER_Y - 10, Color.WHITE)
        text("[ ECHAP ] - Retour Menu", CENTER_X - 110, CENTER_Y - 50, Color.WHITE)
        batch.end()
    }

    private fun draw(entity: Entity, texture: Texture) =
        batch.draw(texture, entity.x, entity.y, entity.width, entity.height)

    private fun text(value: String, x: Float, y: Float, color: Color, scale: Float = 1.2f) {
        font.color = color
        font.data.setScale(scale)
        font.draw(batch, value, x, y)
    }

    override fun dispose() {
        super.dispose()
        shapes.dispose()
        listOf(playerTexture, rivalTexture, obstacleTexture).forEach(Texture::dispose)
        startLights.forEach(Texture::dispose)
    }

    private companion object {
        const val CENTER_X = World.WIDTH / 2f
        const val CENTER_Y = World.HEIGHT / 2f
    }
}
