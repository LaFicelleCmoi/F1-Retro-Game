package com.f1.game

import com.badlogic.gdx.math.Rectangle

interface Collidable {
    val hitbox: Rectangle

    fun isCollidingWith(other: Collidable): Boolean = hitbox.overlaps(other.hitbox)
}

/** Élément présent à l'écran. Sa zone de collision porte sa position et sa taille. */
abstract class Entity(x: Float, y: Float, width: Float, height: Float) : Collidable {
    final override val hitbox = Rectangle(x, y, width, height)

    val x: Float get() = hitbox.x
    val y: Float get() = hitbox.y
    val width: Float get() = hitbox.width
    val height: Float get() = hitbox.height
    val centerX: Float get() = x + width / 2f

    fun setPosition(x: Float, y: Float) {
        hitbox.setPosition(x, y)
    }
}

/** Élément qui suit la piste dans les virages, à [offset] de son centre. */
abstract class RoadEntity(val offset: Float, y: Float, width: Float, height: Float) :
    Entity(World.WIDTH / 2f + offset - width / 2f, y, width, height) {

    fun moveDown(length: Float, road: Road) {
        val newY = y - length
        setPosition(road.centerAt(newY) + offset - width / 2f, newY)
    }
}

class RivalCar(offset: Float, y: Float) : RoadEntity(offset, y, CAR_WIDTH, CAR_HEIGHT) {
    /** Vrai une fois que le joueur a dépassé cette voiture. */
    var isScored = false
}

class Debris(offset: Float, y: Float) : RoadEntity(offset, y, 40f, 40f)

class OilSlick(offset: Float, y: Float) : RoadEntity(offset, y, 60f, 34f) {
    /** Vrai une fois que le joueur a glissé dessus. */
    var isUsed = false
}

class Coin(offset: Float, y: Float, val value: Int) :
    RoadEntity(offset, y, if (value == LARGE) 38f else 26f, if (value == LARGE) 38f else 26f) {
    companion object {
        const val SMALL = 5
        const val LARGE = 10
    }
}

class ShieldPickup(offset: Float, y: Float) : RoadEntity(offset, y, 40f, 44f)

/** Pneu lancé par le boss, qui dérive latéralement. */
class Tyre(x: Float, y: Float, val driftSpeed: Float) : Entity(x, y, 34f, 34f) {
    fun update(delta: Float) = setPosition(x + driftSpeed * delta, y - FALL_SPEED * delta)

    companion object {
        const val FALL_SPEED = 420f
    }
}

const val CAR_WIDTH = 50f
const val CAR_HEIGHT = 100f
