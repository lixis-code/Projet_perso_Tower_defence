package io.github.lixiscode.towerdefense.battle;

/**
 * Statistiques des gardes d'un poste, selon le niveau de celui-ci. Leurs dégâts sont physiques.
 *
 * @param count        nombre de gardes déployés
 * @param damage       dégâts d'un coup
 * @param health       points de vie
 * @param regeneration points de vie rendus par seconde hors combat
 * @param armor        armure, en pour cent de dégâts physiques arrêtés
 * @param attackSpeed  coups par seconde
 * @param moveSpeed    vitesse de déplacement, en unités par seconde
 * @param penetration  points d'armure ignorés
 * @param aggroRadius  rayon dans lequel un garde repère et attaque un monstre
 */
public record GuardStats(int count, float damage, float health, float regeneration, float armor, float attackSpeed,
                         float moveSpeed, float penetration, float aggroRadius) {}
