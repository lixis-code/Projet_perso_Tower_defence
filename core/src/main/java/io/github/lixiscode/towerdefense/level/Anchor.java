package io.github.lixiscode.towerdefense.level;

/**
 * Point d'une image à poser sur sa position au sol, par exemple le pied d'un arbre.
 *
 * @param width  largeur du cadre de l'image, en unités de jeu
 * @param height hauteur du cadre de l'image
 * @param x      distance du point depuis le bord gauche du cadre
 * @param y      distance du point depuis le bord bas du cadre
 */
public record Anchor(float width, float height, float x, float y) {}
