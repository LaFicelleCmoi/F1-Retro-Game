package com.f1.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Bande de roulement d'un pneu, en pixels de l'image de la voiture, depuis son coin en haut à gauche. */
class Tread(val x: Float, val y: Float, val width: Float, val height: Float)

/** Emplacement des quatre pneus sur chaque modèle de voiture. */
enum class WheelLayout(vararg val treads: Tread) {
    STANDARD(Tread(26f, 93f, 28f, 68f), Tread(201f, 93f, 27f, 68f), Tread(26f, 439f, 39f, 71f), Tread(194f, 439f, 33f, 71f)),
    ALPINE(Tread(15f, 95f, 28f, 67f), Tread(189f, 95f, 25f, 67f), Tread(15f, 434f, 40f, 72f), Tread(181f, 434f, 36f, 72f)),
    FERRARI(Tread(23f, 85f, 39f, 86f), Tread(256f, 85f, 37f, 86f), Tread(28f, 436f, 45f, 82f), Tread(244f, 436f, 45f, 82f)),
    RED_BULL(Tread(30f, 90f, 39f, 87f), Tread(266f, 90f, 35f, 87f), Tread(36f, 441f, 45f, 81f), Tread(253f, 441f, 45f, 81f)),
    BOSS(Tread(37f, 105f, 28f, 68f), Tread(212f, 105f, 27f, 68f), Tread(38f, 450f, 37f, 71f), Tread(205f, 450f, 33f, 71f)),
    SAFETY_CAR(Tread(0f, 32f, 8f, 36f), Tread(96f, 32f, 8f, 36f), Tread(0f, 144f, 8f, 36f), Tread(96f, 144f, 8f, 36f)),
}

/** Fait tourner les roues : des rainures claires défilent sur les pneus, vus de dessus. */
class WheelAnimation(private val batch: SpriteBatch) {
    private val pixel = Pixmap(1, 1, Pixmap.Format.RGBA8888).run {
        setColor(Color.WHITE)
        fill()
        Texture(this).also { dispose() }
    }

    /**
     * Dessine les rainures sur une voiture déjà affichée avec l'image [car], après [distance] parcourue.
     * [angle] est la rotation de la voiture autour de son centre, en degrés.
     */
    fun draw(
        layout: WheelLayout, car: Texture, x: Float, y: Float, width: Float, height: Float,
        distance: Float, brightness: Float, angle: Float = 0f,
    ) {
        val scaleX = width / car.width
        val scaleY = height / car.height
        val light = GROOVE_LIGHT * brightness
        batch.setColor(light, light, light, GROOVE_ALPHA)
        for (tread in layout.treads) {
            val left = x + tread.x * scaleX
            val middle = y + height - (tread.y + tread.height / 2) * scaleY
            val radius = tread.height * scaleY / 2
            for (index in 0 until VISIBLE_GROOVES) {
                val position = groovePosition(distance, index)
                val thickness = radius * GROOVE_THICKNESS * grooveScale(distance, index)
                val bottom = middle + position * (radius - thickness / 2) - thickness / 2
                batch.draw(
                    pixel, left, bottom, x + width / 2 - left, y + height / 2 - bottom, tread.width * scaleX, thickness,
                    1f, 1f, angle, 0, 0, 1, 1, false, false,
                )
            }
        }
        batch.setColor(brightness, brightness, brightness, 1f)
    }

    fun dispose() = pixel.dispose()

    companion object {
        /** Nombre de rainures sur la moitié visible du pneu. */
        const val VISIBLE_GROOVES = 2

        /**
         * Rotation par unité parcourue, en radians. Plus lente qu'en vrai : à la vitesse réelle,
         * les rainures sembleraient immobiles ou tourner à l'envers.
         */
        private const val TURN_PER_UNIT = 0.03f
        private const val GROOVE_SPACING = (PI / VISIBLE_GROOVES).toFloat()
        private const val GROOVE_THICKNESS = 0.45f
        private const val GROOVE_LIGHT = 0.75f
        private const val GROOVE_ALPHA = 0.8f

        /** Hauteur de la rainure sur le pneu, de -1 (arrière) à 1 (avant) : le dessus d'une roue va vers l'avant. */
        fun groovePosition(distance: Float, index: Int): Float = sin(grooveAngle(distance, index))

        /** Épaisseur apparente de la rainure, qui s'affine vers les bords du pneu. */
        private fun grooveScale(distance: Float, index: Int): Float = cos(grooveAngle(distance, index)).coerceAtLeast(0f)

        private fun grooveAngle(distance: Float, index: Int): Float =
            (distance * TURN_PER_UNIT) % GROOVE_SPACING + index * GROOVE_SPACING - (PI / 2).toFloat()
    }
}
