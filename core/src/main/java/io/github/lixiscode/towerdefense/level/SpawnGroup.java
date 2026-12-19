package io.github.lixiscode.towerdefense.level;

import io.github.lixiscode.towerdefense.battle.MonsterType;

/**
 * Suite de monstres identiques dans une vague.
 *
 * @param monster  type des monstres
 * @param count    nombre de monstres
 * @param interval secondes entre deux monstres
 * @param delay    secondes entre le début de la vague et le premier monstre
 */
public record SpawnGroup(MonsterType monster, int count, float interval, float delay) {}
