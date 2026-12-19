package io.github.lixiscode.towerdefense.level;

/**
 * Position sur la carte, en unités de jeu. L'origine est en bas à gauche, comme dans libGDX.
 *
 * @param x distance depuis le bord gauche
 * @param y distance depuis le bord bas
 */
public record Point(float x, float y) {}
