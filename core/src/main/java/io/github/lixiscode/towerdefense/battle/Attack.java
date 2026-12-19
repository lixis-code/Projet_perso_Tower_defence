package io.github.lixiscode.towerdefense.battle;

/**
 * Attaque à distance d'une tour.
 *
 * @param type            nature des dégâts
 * @param damage          dégâts d'un projectile
 * @param penetration     points de protection ignorés
 * @param splash          rayon de l'explosion, ou 0 pour une seule cible
 * @param hitsFlying      vrai si l'attaque peut viser un monstre volant
 * @param weakness        affaiblissement posé, ou {@code null}
 * @param projectileSpeed vitesse du projectile, en unités par seconde
 * @param arc             hauteur de la courbe du projectile, en unités
 */
public record Attack(DamageType type, float damage, float penetration, float splash, boolean hitsFlying,
                     Weakness weakness, float projectileSpeed, float arc) {}
