package com.f1.game

/** Écuries disponibles : voiture vue en course et carte affichée au menu. */
enum class Team(val carTexture: String, val cardTexture: String) {
    ALPINE("player_f1.png", "card_alpine.png"),
    MCLAREN("rival_car.png", "card_mclaren.png"),
    FERRARI("Ferrari.png", "card_ferrari.png"),
    RED_BULL("RedBull.png", "card_redbull.png");

    fun next(): Team = entries[(ordinal + 1) % entries.size]
    fun previous(): Team = entries[(ordinal - 1 + entries.size) % entries.size]
}
