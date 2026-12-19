package io.github.lixiscode.towerdefense.level;

/**
 * Image posée sur la carte, comme un arbre ou une bannière.
 *
 * @param image    chemin sous {@code textures/}, sans l'extension
 * @param position endroit où l'objet touche le sol
 */
public record Placement(String image, Point position) {}
