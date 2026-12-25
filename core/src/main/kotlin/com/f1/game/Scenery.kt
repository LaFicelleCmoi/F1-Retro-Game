package com.f1.game

import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import kotlin.math.floor

/** Décor au-delà de la barrière : arbres, buissons, tribunes et panneaux, qui défilent avec la piste. */
class Scenery(private val batch: SpriteBatch, private val view: VisibleArea) {
    private val largeTree = Texture("tree_1.png")
    private val smallTree = Texture("tree_2.png")
    private val bush = Texture("bush.png")
    private val rock = Texture("rock.png")
    private val grandstand = Texture("grandstand.png")
    private val billboard = Texture("billboard.png")

    fun draw(road: Road) {
        val first = floor((road.distance - MARGIN) / ROW_HEIGHT).toInt()
        val last = floor((road.distance + World.HEIGHT + MARGIN) / ROW_HEIGHT).toInt()
        // De haut en bas, pour que les éléments proches passent devant.
        for (row in last downTo first) {
            drawRow(road, row, side = -1)
            drawRow(road, row, side = 1)
        }
    }

    private fun drawRow(road: Road, row: Int, side: Int) {
        val y = row * ROW_HEIGHT - road.distance
        val center = road.centerAt(y)
        val section = Math.floorDiv(row, SECTION)
        val standSide = if (scatter(section, 1) < 0.5f) -1 else 1

        // Une tribune occupe deux rangées et la place de la première colonne.
        val placeInSection = Math.floorMod(row, SECTION)
        val hasStand = side == standSide && placeInSection in STAND_ROW..STAND_ROW + 1
        if (hasStand && placeInSection == STAND_ROW) {
            draw(grandstand, center + side * STAND_OFFSET, y + ROW_HEIGHT)
        }
        val hasBillboard = side != standSide && placeInSection == BILLBOARD_ROW
        if (hasBillboard) draw(billboard, center + side * FIRST_COLUMN, y + ROW_HEIGHT / 2)

        var column = if (hasStand || hasBillboard) 1 else 0
        while (FIRST_COLUMN + column * COLUMN_WIDTH < view.width / 2 + COLUMN_WIDTH + Road.MAX_OFFSET) {
            val seed = column * 2 + (side + 1) / 2
            plantAt(scatter(row, seed))?.let {
                val offset = FIRST_COLUMN + column * COLUMN_WIDTH + scatter(row, seed + 100) * 30f
                draw(it, center + side * offset, y + scatter(row, seed + 200) * 40f)
            }
            column++
        }
    }

    private fun plantAt(chance: Float): Texture? = when {
        chance < 0.3f -> largeTree
        chance < 0.55f -> smallTree
        chance < 0.75f -> bush
        chance < 0.82f -> rock
        else -> null
    }

    private fun draw(texture: Texture, centerX: Float, centerY: Float) =
        batch.draw(texture, centerX - texture.width / 2f, centerY - texture.height / 2f)

    fun dispose() = listOf(largeTree, smallTree, bush, rock, grandstand, billboard).forEach(Texture::dispose)

    private companion object {
        const val MARGIN = 200f
        const val ROW_HEIGHT = 90f
        const val COLUMN_WIDTH = 92f

        /** Distance au centre de la piste, derrière la barrière. */
        const val FIRST_COLUMN = Road.BARRIER + 52f
        const val STAND_OFFSET = Road.BARRIER + 72f

        /** Le décor se répète par sections de quelques rangées, avec une tribune et un panneau chacune. */
        const val SECTION = 9
        const val STAND_ROW = 3
        const val BILLBOARD_ROW = 7
    }
}
