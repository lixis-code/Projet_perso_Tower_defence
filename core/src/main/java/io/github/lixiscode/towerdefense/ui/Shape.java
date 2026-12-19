package io.github.lixiscode.towerdefense.ui;

/** Zone du plan décrite par un test d'appartenance. Sert à dessiner l'interface sans fichier image. */
@FunctionalInterface
public interface Shape {
    /**
     * Indique si un point est dans la forme.
     *
     * @param x abscisse du point
     * @param y ordonnée du point
     * @return vrai si le point est dans la forme, bord compris
     */
    boolean contains(float x, float y);
}
