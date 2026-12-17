package io.github.lixiscode.towerdefense.ui;

/** Zone du plan décrite par un test d'appartenance. Sert à dessiner l'interface sans fichier image. */
@FunctionalInterface
public interface Shape {
    boolean contains(float x, float y);
}
