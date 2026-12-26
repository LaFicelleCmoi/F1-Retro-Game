# F1 Retro Racer

Jeu de course d'arcade 2D en vue de dessus, développé en Kotlin avec [libGDX](https://libgdx.com/).

Le principe : survivre le plus longtemps possible sur une piste sans fin, en esquivant le trafic et les flaques d'huile. Frôler un adversaire rapporte un bonus, le percuter met fin à la partie, sauf avec un bouclier.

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
- **Pièces et déblocage** : les pièces ramassées servent à débloquer 7 des 11 voitures.
- **Voitures différentes** : chacune a sa vitesse, sa tenue de route et son accélération.
- **Bouclier** : il absorbe un choc, puis disparaît.
- **Virages** : la piste serpente entre deux barrières, et rouler dans l'herbe ralentit la voiture.
- **Roues animées** : les pneus tournent plus ou moins vite selon la vitesse de chaque voiture.
- **Événements aléatoires** : pluie, nuit, voiture de sécurité, pluie de pièces, embouteillage et débris.
- **Boss évolutif** : il revient plus fort à chaque fois.
- **Boost** : la piste défile deux fois plus vite et le score augmente d'autant.
- **Procédure de départ** : cinq feux rouges, puis le feu vert.
- **Options** : plein écran, luminosité et touches de course configurables.
- **Affichage adaptatif** : le jeu conserve ses proportions et montre plus de décor quand la fenêtre est large.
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
| Débloquer la voiture affichée | `Espace` ou `Entrée` | Clic sur le bouton principal |
| Ouvrir les options | `O` | Clic sur « Options » |
| Lancer la course | `Espace` ou `Entrée` | Clic sur le bouton principal |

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
| Conduite dans l'herbe | Vitesse et score divisés par deux, pas de boost |
| Dépassement risqué (moins de 85 unités d'écart horizontal) | +500 points |
| Petite pièce, grande pièce | +5, +10 pièces |
| Flaque d'huile | Perte de contrôle pendant une seconde |
| Choc avec une voiture, un débris, un pneu ou le boss | Bouclier perdu, ou fin de la partie |

### Voitures

Chaque voiture a trois qualités, notées de 1 à 5 et affichées sur sa carte au menu. Au niveau 3, elle roule avec les valeurs du tableau ci-dessus.

| Qualité | Effet par niveau |
|---|---|
| Vitesse | 6 % de vitesse et de points par seconde, avec ou sans boost |
| Tenue de route | 10 % de vitesse de déplacement latéral, 25 % d'adhérence sous la pluie et sur l'huile |
| Accélération | 30 % de reprise au départ, avec le boost et en sortant de l'herbe |

Les pièces sont conservées d'une partie à l'autre et débloquent les voitures payantes. Les qualités de l'adversaire choisi ne changent rien à la course.

| Voiture | Vitesse | Tenue de route | Accélération | Prix en pièces |
|---|---|---|---|---|
| Alpine | 3 | 3 | 3 | Gratuite |
| McLaren | 2 | 4 | 3 | Gratuite |
| Ferrari | 4 | 2 | 3 | Gratuite |
| Red Bull | 4 | 3 | 2 | Gratuite |
| Haas | 2 | 3 | 5 | 100 |
| Racing Bulls | 3 | 5 | 2 | 150 |
| Williams | 5 | 2 | 4 | 200 |
| Audi | 3 | 4 | 4 | 250 |
| Cadillac | 4 | 3 | 5 | 300 |
| Aston Martin | 4 | 5 | 3 | 400 |
| Mercedes | 5 | 4 | 4 | 500 |

### Événements aléatoires

Un événement se déclenche toutes les 20 à 30 secondes, jamais pendant un boss.

| Événement | Durée | Effet |
|---|---|---|
| Pluie | 10 s | La voiture glisse, les flaques d'huile sont plus fréquentes |
| Nuit | 10 s | Piste sombre, éclairée par les phares et quelques lampadaires |
| Voiture de sécurité | 8 s | Course ralentie, sans boost ni dépassement risqué |
| Pluie de pièces | 6 s | Beaucoup de pièces, peu de trafic |
| Embouteillage | 8 s | Trafic dense, dépassements risqués doublés |
| Débris | 8 s | Morceaux de carrosserie à éviter |

### Boss

Il arrive après 45 secondes de course, puis 45 secondes après chaque victoire. Il faut lui survivre 15 secondes.

| Niveau | Attaques |
|---|---|
| 1 | Lâche de l'huile |
| 2 | Fonce aussi sur le joueur, après un signal rouge |
| 3 | Lance en plus des pneus |
| 4 et suivants | De plus en plus rapide |

La récompense est de 50 pièces multipliées par le niveau.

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
java -jar lwjgl3/build/libs/my-f1-game-1.2.4.jar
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
| `GameWorld` | Règles de la course : départ, score, bonus, collisions |
| `Road` | Tracé de la piste et virages |
| `Spawner` | Apparition du trafic et des bonus, avec un passage toujours libre |
| `EventDirector` | Événements aléatoires (`RandomEvent.kt`) |
| `Boss` | Déplacements et attaques du boss |
| `GameScreen`, `RaceBackdrop` | Affichage de la course et lecture des touches |
| `WheelAnimation` | Rotation des roues des voitures |
| `Scenery`, `NightLights` | Décor au bord de la piste et éclairage de nuit |
| `RaceHud`, `StartGantry`, `CrashPanel` | Bandeau de score, feux de départ et panneau de fin de course |
| `PixelText`, `PixelUi` | Police pixel, boutons, panneaux et jauges |
| `MainMenuScreen` | Choix des voitures |
| `OptionsScreen` | Affichage et touches |
| `BaseScreen` | Outils communs aux écrans : caméra, texte, souris |
| `Settings` | Réglages, meilleur score, pièces, voitures débloquées et choisies |
| `Team`, `CarStats` | Écuries, images, prix et qualités des voitures |
| `PlayerF1` | Conduite du joueur, dérapage et bouclier |
| `RivalCar`, `Coin`, `OilSlick`… | Éléments présents sur la piste (`Entities.kt`) |

## Problèmes connus

| Problème | Solution |
|---|---|
| Le mode plein écran n'est pas réappliqué au démarrage | Le réactiver depuis les options |
