package com.f1.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.FrameBuffer
import com.badlogic.gdx.math.Matrix4
import com.badlogic.gdx.utils.ScreenUtils
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

/**
 * Éclairage de l'événement « Nuit ».
 *
 * Les lumières sont dessinées dans une petite image à part, qui assombrit ou colore ensuite la course.
 * Sa faible résolution donne des halos en gros pixels, comme le reste du jeu.
 */
class NightLights(private val view: VisibleArea) {
    private val lightBatch = SpriteBatch()
    private val projection = Matrix4()
    private val glow = glowTexture()
    private val beam = beamTexture()
    private var lightMap: FrameBuffer? = null
    private val ambient = Color()

    /** Prépare les lumières. À appeler avant de dessiner la course. */
    fun prepare(world: GameWorld) {
        val strength = strengthOf(world)
        if (strength == 0f) return
        val map = lightMapFor(ceil(view.width / PIXEL).toInt())

        map.begin()
        ambient.set(NEUTRAL).lerp(NIGHT, strength)
        ScreenUtils.clear(ambient)
        projection.setToOrtho2D(view.left, 0f, view.width, World.HEIGHT)
        lightBatch.projectionMatrix = projection
        lightBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE)
        lightBatch.begin()
        drawLights(world, strength)
        lightBatch.end()
        map.end()
    }

    /** Applique les lumières sur la course déjà dessinée. À appeler entre `batch.begin` et `batch.end`. */
    fun apply(world: GameWorld, batch: SpriteBatch) {
        val map = lightMap ?: return
        if (strengthOf(world) == 0f) return
        val texture = map.colorBufferTexture
        val previousColor = batch.packedColor
        batch.color = Color.WHITE
        // Un gris moyen laisse l'image intacte, plus sombre l'assombrit et plus clair l'éclaire.
        batch.setBlendFunction(GL20.GL_DST_COLOR, GL20.GL_SRC_COLOR)
        batch.draw(
            texture, view.left, 0f, view.width, World.HEIGHT,
            0, 0, texture.width, texture.height, false, true,
        )

        // Ampoules, feux arrière et lueur des phares, qui restent vifs même dans le noir.
        val strength = strengthOf(world)
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE)
        headlights(batch, world.player, BEAM_LENGTH, 0.13f * strength)
        forEachLamp(world.road) { x, y ->
            halo(batch, x, y, 240f, LAMP, 0.16f * strength)
            halo(batch, x, y, 34f, LAMP, strength)
        }
        world.spawner.rivals.forEach {
            halo(batch, it.x + 13f, it.y + 5f, 20f, TAIL, 1f)
            halo(batch, it.x + it.width - 13f, it.y + 5f, 20f, TAIL, 1f)
        }
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        batch.packedColor = previousColor
    }

    private fun drawLights(world: GameWorld, strength: Float) {
        forEachLamp(world.road) { x, y -> halo(lightBatch, x, y, 420f, LAMP, 0.85f * strength) }

        val spawner = world.spawner
        spawner.rivals.forEach {
            headlights(lightBatch, it, 300f, 0.5f * strength)
            halo(lightBatch, it.centerX, it.y + 4f, 110f, TAIL, 0.7f * strength)
        }
        spawner.coins.forEach { halo(lightBatch, it.centerX, it.y + it.height / 2, 100f, COIN, 0.35f * strength) }
        spawner.shields.forEach { halo(lightBatch, it.centerX, it.y + it.height / 2, 110f, SHIELD, 0.9f * strength) }

        val player = world.player
        headlights(lightBatch, player, BEAM_LENGTH, strength)
        halo(lightBatch, player.centerX, player.y + player.height / 2, 260f, HEADLIGHT, 0.6f * strength)
    }

    /** Deux faisceaux qui partent de l'avant de la voiture. */
    private fun headlights(batch: SpriteBatch, car: Entity, length: Float, power: Float) {
        batch.setColor(HEADLIGHT.r, HEADLIGHT.g, HEADLIGHT.b, power)
        val width = length * 0.62f
        for (side in intArrayOf(-1, 1)) {
            batch.draw(beam, car.centerX + side * 22f - width / 2, car.y + car.height - 14f, width, length)
        }
    }

    private fun halo(batch: SpriteBatch, x: Float, y: Float, size: Float, color: Color, power: Float) {
        batch.setColor(color.r, color.g, color.b, power)
        batch.draw(glow, x - size / 2, y - size / 2, size, size)
    }

    /** Lampadaires le long des barrières, en alternance de chaque côté. */
    private inline fun forEachLamp(road: Road, action: (Float, Float) -> Unit) {
        val first = floor((road.distance - LAMP_MARGIN) / LAMP_SPACING).toInt()
        val last = ceil((road.distance + World.HEIGHT + LAMP_MARGIN) / LAMP_SPACING).toInt()
        for (index in first..last) {
            val y = index * LAMP_SPACING - road.distance
            val side = if (index % 2 == 0) 1 else -1
            action(road.centerAt(y) + side * Road.BARRIER, y)
        }
    }

    /** De 0 (jour) à 1 (nuit) : la nuit tombe et se lève progressivement. */
    private fun strengthOf(world: GameWorld): Float {
        if (world.events.active != RandomEvent.NIGHT) return 0f
        val elapsed = RandomEvent.NIGHT.duration - world.events.remaining
        return (minOf(elapsed, world.events.remaining) / FADE).coerceIn(0f, 1f)
    }

    private fun lightMapFor(width: Int): FrameBuffer {
        lightMap?.let { if (it.width == width) return it else it.dispose() }
        return FrameBuffer(Pixmap.Format.RGB888, width, (World.HEIGHT / PIXEL).toInt(), false).also {
            it.colorBufferTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest)
            lightMap = it
        }
    }

    fun dispose() {
        lightBatch.dispose()
        glow.dispose()
        beam.dispose()
        lightMap?.dispose()
    }

    private companion object {
        /** Taille d'un pixel de lumière, en unités du jeu. */
        const val PIXEL = 4f
        const val FADE = 0.8f
        const val BEAM_LENGTH = 640f
        const val LAMP_SPACING = 230f
        const val LAMP_MARGIN = 200f

        val NEUTRAL = Color(0.5f, 0.5f, 0.5f, 1f)
        val NIGHT = Color(0.1f, 0.12f, 0.24f, 1f)
        val HEADLIGHT = Color(1f, 0.95f, 0.78f, 1f)
        val LAMP = Color(1f, 0.72f, 0.36f, 1f)
        val TAIL = Color(1f, 0.16f, 0.12f, 1f)
        val COIN = Color(1f, 0.85f, 0.4f, 1f)
        val SHIELD = Color(0.4f, 0.75f, 1f, 1f)

        /** Halo rond, plus intense au centre. */
        fun glowTexture() = lightTexture(64, 64) { x, y ->
            val distance = sqrt((x - 0.5f) * (x - 0.5f) + (y - 0.5f) * (y - 0.5f)) * 2
            val light = (1 - distance).coerceAtLeast(0f)
            light * light * (2 - light)
        }

        /** Faisceau qui s'élargit et faiblit vers l'avant, avec des bords doux. */
        fun beamTexture() = lightTexture(96, 128) { x, y ->
            val ahead = 1 - y
            val halfWidth = 0.05f + 0.45f * ahead
            val edge = (1 - abs(x - 0.5f) / halfWidth).coerceIn(0f, 1f)
            val soft = edge * edge * (3 - 2 * edge)
            // Pleine puissance près de la voiture, puis baisse progressive jusqu'au bout.
            soft * (1 - ahead * ahead) * (ahead / 0.06f).coerceAtMost(1f)
        }

        /** Image blanche dont la transparence vient de [light], pour x et y entre 0 et 1, y vers le bas. */
        fun lightTexture(width: Int, height: Int, light: (Float, Float) -> Float): Texture {
            val pixmap = Pixmap(width, height, Pixmap.Format.RGBA8888)
            pixmap.blending = Pixmap.Blending.None
            for (y in 0 until height) for (x in 0 until width) {
                val alpha = light((x + 0.5f) / width, (y + 0.5f) / height).coerceIn(0f, 1f)
                pixmap.drawPixel(x, y, Color.rgba8888(1f, 1f, 1f, alpha))
            }
            return Texture(pixmap).also {
                it.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear)
                pixmap.dispose()
            }
        }
    }
}
