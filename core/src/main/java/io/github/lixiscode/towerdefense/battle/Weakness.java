package io.github.lixiscode.towerdefense.battle;

/**
 * Affaiblissement posé par le mage blanc sur un monstre.
 *
 * @param slow       ralentissement, en pour cent
 * @param armor      points d'armure retirés
 * @param resistance points de résistance retirés
 * @param duration   durée, en secondes
 */
public record Weakness(float slow, float armor, float resistance, float duration) {}
