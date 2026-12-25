# F1 Retro Racer

Jeu de course d'arcade 2D en vue de dessus, développé en Kotlin avec [libGDX](https://libgdx.com/).

Le principe : survivre le plus longtemps possible sur une piste sans fin, en esquivant le trafic et les flaques d'huile. Frôler un adversaire rapporte un bonus, le percuter met fin à la partie.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2.20-7F52FF)
![JDK](https://img.shields.io/badge/JDK-17-orange)
![libGDX](https://img.shields.io/badge/libGDX-1.14.0-red)
![Gradle](https://img.shields.io/badge/Gradle-8.14.3-02303A)

<p align="center">
  <img src="assets/card_alpine.png" alt="Carte de l'écurie Alpine" width="200">
  <img src="assets/card_mclaren.png" alt="Carte de l'écurie McLaren" width="200">
  <img src="assets/card_ferrari.png" alt="Carte de l'écurie Ferrari" width="200">
  <img src="assets/card_redbull.png" alt="Carte de l'écurie Red Bull" width="200">
  <img src="assets/card_mercedes.png" alt="Carte de l'écurie Mercedes" width="200">
  <img src="assets/card_aston_martin.png" alt="Carte de l'écurie Aston Martin" width="200">
  <img src="assets/card_williams.png" alt="Carte de l'écurie Williams" width="200">
  <img src="assets/card_racing_bulls.png" alt="Carte de l'écurie Racing Bulls" width="200">
  <img src="assets/card_haas.png" alt="Carte de l'écurie Haas" width="200">
  <img src="assets/card_audi.png" alt="Carte de l'écurie Audi" width="200">
  <img src="assets/card_cadillac.png" alt="Carte de l'écurie Cadillac" width="200">
</p>

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Démarrage rapide](#démarrage-rapide)
- [Commandes de jeu](#commandes-de-jeu)
- [Règles et score](#règles-et-score)
- [Générer un exécutable](#générer-un-exécutable)
- [Tests](#tests)
- [Structure du projet](#structure-du-projet)
- [Problèmes connus](#problèmes-connus)

## Fonctionnalités

- **Les 11 écuries de la grille 2027** : Alpine, Aston Martin, Audi, Cadillac, Ferrari, Haas, McLaren, Mercedes, Racing Bulls, Red Bull et Williams, pour le joueur comme pour les adversaires.
- **Dépassement risqué** : un bonus de 500 points pour chaque adversaire frôlé.
- **Boost** : la piste défile deux fois plus vite et le score augmente d'autant.
- **Procédure de départ** : cinq feux rouges, puis le feu vert.
- **Options** : plein écran, luminosité et touches de course configurables.
- **Affichage adaptatif** : le jeu conserve ses proportions (480 × 800) quelle que soit la taille de la fenêtre.
- **Meilleur score** : conservé d'une partie à l'autre.

## Démarrage rapide

**Prérequis :** un JDK 17. Gradle est fourni avec le projet.

```bash
git clone https://github.com/LaFicelleCmoi/F1-Retro-Game.git
cd F1-Retro-Game
./gradlew lwjgl3:run
```

## Commandes de jeu

### Menu principal

| Action | Clavier | Souris |
|---|---|---|
| Choisir sa voiture | `←` / `→` | Clic sur les flèches |
| Choisir l'adversaire | `↑` / `↓` | Clic sur la carte adverse |
| Ouvrir les options | `O` | Clic sur « Options » |
| Lancer la course | `Espace` ou `Entrée` | Clic sur « Confirm » |

### En course

| Action | Touche par défaut | Configurable |
|---|---|---|
| Aller à gauche | `←` | Oui |
| Aller à droite | `→` | Oui |
| Activer le boost | `↑` (maintenir) | Oui |

### Après un accident

| Action | Touche |
|---|---|
| Rejouer | `R` |
| Revenir au menu | `Échap` ou `Retour arrière` |

## Règles et score

| Événement | Effet |
|---|---|
| Conduite normale | +4 points par seconde |
| Conduite avec boost | +8 points par seconde |
| Dépassement risqué (moins de 85 unités d'écart horizontal) | +500 points |
| Collision avec une voiture ou une flaque d'huile | Fin de la partie |

Les intentions de conception sont décrites dans le [Game Design Document](GDD.md).

## Générer un exécutable

| Commande | Résultat |
|---|---|
| `./gradlew lwjgl3:jar` | JAR multiplateforme |
| `./gradlew lwjgl3:jarMac` | JAR allégé pour macOS |
| `./gradlew lwjgl3:jarWin` | JAR allégé pour Windows |
| `./gradlew lwjgl3:jarLinux` | JAR allégé pour Linux |

Les fichiers sont créés dans `lwjgl3/build/libs/`.

Pour lancer le jeu :

```bash
java -jar lwjgl3/build/libs/my-f1-game-1.0.0.jar
```

Pour un JAR allégé, le nom du fichier se termine par `-mac`, `-win` ou `-linux`.

## Tests

Les tests unitaires utilisent JUnit 5. Ils couvrent les règles de la course sans ouvrir de fenêtre :

```bash
./gradlew core:test
```

## Structure du projet

```text
F1-Retro-Game/
├── assets/     Images du jeu
├── core/       Logique du jeu, écrans et tests unitaires
├── lwjgl3/     Lanceur pour ordinateur (Windows, macOS, Linux)
└── GDD.md      Game Design Document
```

Principales classes de `core` :

| Classe | Rôle |
|---|---|
| `F1Game` | Point d'entrée, ouvre le menu principal |
| `GameWorld` | Règles de la course : départ, score, apparitions, collisions |
| `GameScreen` | Affichage de la course et lecture des touches |
| `MainMenuScreen` | Choix des voitures |
| `OptionsScreen` | Affichage et touches |
| `BaseScreen` | Outils communs aux écrans : caméra, texte, souris |
| `Settings` | Réglages et meilleur score enregistrés |
| `Team` | Écuries et images associées |
| `PlayerF1`, `RivalCar`, `Obstacle` | Éléments présents sur la piste (`Entities.kt`) |

## Problèmes connus

| Problème | Solution |
|---|---|
| Le mode plein écran n'est pas réappliqué au démarrage | Le réactiver depuis les options |
