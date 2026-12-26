package com.f1.game

/** Écuries disponibles : voiture vue en course, carte affichée au menu, qualités, prix en pièces et place des roues. */
enum class Team(
    val carTexture: String,
    val cardTexture: String,
    val stats: CarStats,
    val price: Int = 0,
    val wheels: WheelLayout = WheelLayout.STANDARD,
) {
    ALPINE("player_f1.png", "card_alpine.png", CarStats(3, 3, 3), wheels = WheelLayout.ALPINE),
    MCLAREN("rival_car.png", "card_mclaren.png", CarStats(2, 4, 3)),
    FERRARI("Ferrari.png", "card_ferrari.png", CarStats(4, 2, 3), wheels = WheelLayout.FERRARI),
    RED_BULL("RedBull.png", "card_redbull.png", CarStats(4, 3, 2), wheels = WheelLayout.RED_BULL),
    HAAS("car_haas.png", "card_haas.png", CarStats(2, 3, 5), 100),
    RACING_BULLS("car_racing_bulls.png", "card_racing_bulls.png", CarStats(3, 5, 2), 150),
    WILLIAMS("car_williams.png", "card_williams.png", CarStats(5, 2, 4), 200),
    AUDI("car_audi.png", "card_audi.png", CarStats(3, 4, 4), 250),
    CADILLAC("car_cadillac.png", "card_cadillac.png", CarStats(4, 3, 5), 300),
    ASTON_MARTIN("car_aston_martin.png", "card_aston_martin.png", CarStats(4, 5, 3), 400),
    MERCEDES("car_mercedes.png", "card_mercedes.png", CarStats(5, 4, 4), 500);

    fun next(): Team = entries[(ordinal + 1) % entries.size]
    fun previous(): Team = entries[(ordinal - 1 + entries.size) % entries.size]
}
