package com.f1.game

/** Écuries disponibles : voiture vue en course et carte affichée au menu. */
enum class Team(val carTexture: String, val cardTexture: String) {
    ALPINE("player_f1.png", "card_alpine.png"),
    MCLAREN("rival_car.png", "card_mclaren.png"),
    FERRARI("Ferrari.png", "card_ferrari.png"),
    RED_BULL("RedBull.png", "card_redbull.png"),
    MERCEDES("car_mercedes.png", "card_mercedes.png"),
    ASTON_MARTIN("car_aston_martin.png", "card_aston_martin.png"),
    WILLIAMS("car_williams.png", "card_williams.png"),
    RACING_BULLS("car_racing_bulls.png", "card_racing_bulls.png"),
    HAAS("car_haas.png", "card_haas.png"),
    AUDI("car_audi.png", "card_audi.png"),
    CADILLAC("car_cadillac.png", "card_cadillac.png");

    fun next(): Team = entries[(ordinal + 1) % entries.size]
    fun previous(): Team = entries[(ordinal - 1 + entries.size) % entries.size]
}
