package io.github.lixiscode.towerdefense.battle;

/**
 * Gardes d'un poste, selon le niveau de celui-ci.
 *
 * @param count nombre de gardes déployés
 * @param unit  statistiques de chacun
 */
public record GuardStats(int count, DefenderStats unit) {}
