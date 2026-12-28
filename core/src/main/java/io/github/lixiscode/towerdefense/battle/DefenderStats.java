package io.github.lixiscode.towerdefense.battle;

/**
 * Statistiques de combat d'un garde ou d'un héros. Ses dégâts sont physiques.
 *
 * @param damage       dégâts d'un coup
 * @param health       points de vie
 * @param regeneration points de vie rendus par seconde hors combat
 * @param armor        armure, en pour cent de dégâts physiques arrêtés
 * @param durability   durabilité, en pour cent de tous les dégâts arrêtés, sauf les dégâts bruts
 * @param attackSpeed  coups par seconde
 * @param moveSpeed    vitesse de déplacement, en unités par seconde
 * @param penetration  points d'armure ignorés
 * @param aggroRadius  rayon dans lequel il repère et attaque un monstre
 */
public record DefenderStats(float damage, float health, float regeneration, float armor, float durability,
                            float attackSpeed, float moveSpeed, float penetration, float aggroRadius) {}
