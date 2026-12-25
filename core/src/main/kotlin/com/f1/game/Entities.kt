package com.f1.game

import com.badlogic.gdx.math.Rectangle

interface Collidable {
    val hitbox: Rectangle

    fun isCollidingWith(other: Collidable): Boolean = hitbox.overlaps(other.hitbox)
}

/** Élément présent sur la piste. Sa zone de collision porte sa position et sa taille. */
abstract class Entity(x: Float, y: Float, width: Float, height: Float) : Collidable {
    final override val hitbox = Rectangle(x, y, width, height)

    val x: Float get() = hitbox.x
    val y: Float get() = hitbox.y
    val width: Float get() = hitbox.width
    val height: Float get() = hitbox.height

    fun setPosition(x: Float, y: Float) {
        hitbox.setPosition(x, y)
    }
}

abstract class Vehicle(x: Float, y: Float, val speed: Float) : Entity(x, y, WIDTH, HEIGHT) {
    companion object {
        const val WIDTH = 50f
        const val HEIGHT = 100f
    }
}

class PlayerF1(x: Float, y: Float) : Vehicle(x, y, speed = 400f) {
    fun update(delta: Float, input: PlayerInput) {
        if (input.left) setPosition((x - speed * delta).coerceAtLeast(0f), y)
        if (input.right) setPosition((x + speed * delta).coerceAtMost(World.WIDTH - width), y)
    }
}

class RivalCar(x: Float, y: Float, speed: Float = 200f) : Vehicle(x, y, speed) {
    /** Vrai une fois que le joueur a dépassé cette voiture. */
    var isScored = false

    fun scroll(roadSpeed: Float, delta: Float) =
        setPosition(x, y - (speed + roadSpeed - GameWorld.NORMAL_SPEED) * delta)
}

class Obstacle(x: Float, y: Float) : Entity(x, y, 40f, 40f) {
    fun scroll(roadSpeed: Float, delta: Float) = setPosition(x, y - roadSpeed * delta)
}
