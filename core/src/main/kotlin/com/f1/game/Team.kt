package com.f1.game

/** Écuries disponibles : voiture vue en course, carte affichée au menu et prix en pièces. */
enum class Team(val carTexture: String, val cardTexture: String, val price: Int = 0) {
    ALPINE("player_f1.png", "card_alpine.png"),
    MCLAREN("rival_car.png", "card_mclaren.png"),
    FERRARI("Ferrari.png", "card_ferrari.png"),
    RED_BULL("RedBull.png", "card_redbull.png"),
    HAAS("car_haas.png", "card_haas.png", 100),
    RACING_BULLS("car_racing_bulls.png", "card_racing_bulls.png", 150),
    WILLIAMS("car_williams.png", "card_williams.png", 200),
    AUDI("car_audi.png", "card_audi.png", 250),
    CADILLAC("car_cadillac.png", "card_cadillac.png", 300),
    ASTON_MARTIN("car_aston_martin.png", "card_aston_martin.png", 400),
    MERCEDES("car_mercedes.png", "card_mercedes.png", 500);

    fun next(): Team = entries[(ordinal + 1) % entries.size]
    fun previous(): Team = entries[(ordinal - 1 + entries.size) % entries.size]
}
