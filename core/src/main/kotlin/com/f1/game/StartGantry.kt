package com.f1.game

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.math.Rectangle

/** Portique de départ : cinq feux rouges s'allument de gauche à droite, puis tous passent au vert. */
class StartGantry(private val ui: PixelUi, private val text: PixelText) {

    /** À appeler entre `shapes.begin` et `shapes.end`. */
    fun drawShapes(world: GameWorld) {
        if (!world.isGantryVisible) return
        val y = world.gantryY

        // Poteaux de chaque côté de la piste.
        for (x in listOf(BEAM.x + 10, BEAM.x + BEAM.width - 26)) {
            ui.rect(x, y, 16f, BEAM.y + 4, Palette.BORDER)
            ui.rect(x + 4, y + 4, 8f, BEAM.y, Palette.GREY)
        }

        ui.box(BEAM, Palette.BORDER, Palette.PANEL, slide = y)
        ui.box(SIGN, Palette.BORDER, Palette.PANEL, slide = y)
        repeat(LIGHT_COUNT) { drawLight(it, y, world.startPhase) }
    }

    /** À appeler entre `batch.begin` et `batch.end`. */
    fun drawContent(world: GameWorld) {
        if (!world.isGantryVisible) return
        val isGreen = world.startPhase == GameWorld.GREEN_LIGHT_PHASE
        text.centered(if (isGreen) "PARTEZ !" else "PRÊTS ?", world.gantryY + 31, if (isGreen) GREEN else Color.WHITE, 3f)
    }

    private fun drawLight(index: Int, y: Float, phase: Int) {
        val center = World.WIDTH / 2f + (index - LIGHT_COUNT / 2) * LIGHT_SPACING
        ui.box(Rectangle(center - 25, BEAM.y + 11, 50f, 90f), Color.BLACK, HOUSING, slide = y)
        val color = when {
            phase == GameWorld.GREEN_LIGHT_PHASE -> GREEN
            index < phase -> Palette.RED
            else -> null
        }
        for (lampY in listOf(BEAM.y + 35, BEAM.y + 77)) drawLamp(center, lampY + y, color)
    }

    /** Ampoule ronde en gros pixels, avec un halo et un reflet quand elle est allumée. */
    private fun drawLamp(x: Float, y: Float, color: Color?) {
        if (color != null) disc(x, y, 20f, Color(color.r, color.g, color.b, 0.3f))
        disc(x, y, 15f, color ?: OFF)
        ui.rect(x - 8, y + 4, 5f, 5f, if (color != null) SHINE else OFF_SHINE)
    }

    /** Disque en gros pixels, sans superposition pour que la transparence reste uniforme. */
    private fun disc(x: Float, y: Float, radius: Float, color: Color) {
        val corner = radius * 0.4f
        val inner = radius - corner
        ui.rect(x - radius, y - inner, 2 * radius, 2 * inner, color)
        ui.rect(x - inner, y + inner, 2 * inner, corner, color)
        ui.rect(x - inner, y - radius, 2 * inner, corner, color)
    }

    private companion object {
        const val LIGHT_COUNT = 5
        const val LIGHT_SPACING = 66f

        /** Position par rapport au bas du portique. */
        val BEAM = Rectangle(40f, 38f, 400f, 112f)
        val SIGN = Rectangle(155f, 0f, 170f, 42f)

        val HOUSING = Color(0.2f, 0.21f, 0.3f, 1f)
        val OFF = Color(0.09f, 0.09f, 0.13f, 1f)
        val OFF_SHINE = Color(0.2f, 0.2f, 0.27f, 1f)
        val SHINE = Color(1f, 1f, 1f, 0.75f)
        val GREEN = Color(0.3f, 1f, 0.42f, 1f)
    }
}
