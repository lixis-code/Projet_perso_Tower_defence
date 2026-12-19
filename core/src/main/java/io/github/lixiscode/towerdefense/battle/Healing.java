package io.github.lixiscode.towerdefense.battle;

/**
 * Soin lancé par un monstre, à la cadence de ses attaques.
 *
 * @param amount points de vie rendus à chaque monstre touché
 * @param radius rayon du soin
 */
public record Healing(float amount, float radius) {}
