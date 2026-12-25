package com.f1.game

/** Dimensions virtuelles du jeu, indépendantes de la taille de la fenêtre. */
object World {
    const val WIDTH = 480f
    const val HEIGHT = 800f
}

/** Partie visible du monde : plus large que [World] quand la fenêtre est large. */
class VisibleArea {
    var width = World.WIDTH
        private set
    val left: Float get() = (World.WIDTH - width) / 2f
    val right: Float get() = left + width

    fun resize(width: Float) {
        this.width = width
    }
}

/** Nombre entre 0 et 1, toujours le même pour les mêmes valeurs : sert à placer les éléments du décor. */
internal fun scatter(a: Int, b: Int): Float {
    var hash = a * 374761393 + b * 668265263
    hash = (hash xor (hash ushr 13)) * 1274126177
    hash = hash xor (hash ushr 16)
    return (hash and 0xFFFF) / 65536f
}
