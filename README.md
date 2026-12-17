# Tower Defense

Jeu de tower defense en Java avec [libGDX](https://libgdx.com/), pour le bureau d'abord et Android à terme.

## Prérequis

Un JDK 17 ou plus récent (développé avec le JDK 25). Gradle est fourni par le wrapper.

## Commandes

```powershell
.\gradlew.bat lwjgl3:run    # lancer le jeu
.\gradlew.bat core:test     # lancer les tests
.\gradlew.bat lwjgl3:jar    # créer le jar exécutable dans lwjgl3/build/libs
.\gradlew.bat tools:art     # vérifier les dessins de art/svg et produire assets/textures
```

## Organisation

- `core` : le jeu lui-même, commun à toutes les plateformes
- `lwjgl3` : lanceur bureau
- `assets` : images, police, sons et données
- `art` : dessins SVG des textures, charte graphique (`art/STYLE.md`) et palette
- `tools` : outils de développement (rendu des textures), hors du jeu

Double-cliquer sur `Tower Defence.bat` compile et lance le jeu.

Police : [Lilita One](https://fonts.google.com/specimen/Lilita+One) de Juan Montoreano, sous licence SIL Open Font License 1.1 (`assets/fonts/OFL.txt`).

Projet généré avec [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).
