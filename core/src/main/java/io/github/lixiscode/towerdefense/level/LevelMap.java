package io.github.lixiscode.towerdefense.level;

import java.util.List;

/**
 * Carte d'un niveau, immuable : décor, trajet des ennemis et emplacements des tours.
 *
 * @param name       nom du niveau
 * @param rules      or, vies et vagues de la partie
 * @param background image de fond, chemin sous {@code textures/} sans l'extension
 * @param pathWidth  largeur du chemin, en unités de jeu
 * @param path       points du trajet, de l'entrée à la sortie des ennemis
 * @param towerSpots centres des emplacements de tours
 * @param heroStart  endroit où le héros apparaît et revient
 * @param flagSize   côté des bannières d'entrée et de sortie, en unités de jeu
 * @param flags      bannières au bord du chemin
 * @param decor      arbres, buissons et rochers
 */
public record LevelMap(String name, LevelRules rules, String background, float pathWidth, List<Point> path,
                       List<Point> towerSpots, Point heroStart, float flagSize, List<Placement> flags, List<Placement> decor) {
    /** Largeur de toute carte, en unités de jeu. */
    public static final float WIDTH = 1280f;
    /** Hauteur de toute carte, en unités de jeu. */
    public static final float HEIGHT = 720f;

    /** Côté du dessin d'une bannière, en unités. */
    private static final float FLAG_DRAWN_SIZE = 96f;

    /** Copie les listes pour que la carte ne puisse plus changer. */
    public LevelMap {
        path = List.copyOf(path);
        towerSpots = List.copyOf(towerSpots);
        flags = List.copyOf(flags);
        decor = List.copyOf(decor);
    }

    /**
     * Donne la réduction des bannières par rapport à leur dessin.
     *
     * @return l'échelle, 1 pour la taille dessinée
     */
    public float flagScale() {
        return flagSize / FLAG_DRAWN_SIZE;
    }
}
