package io.github.lixiscode.towerdefense.battle;

/**
 * Capacité ultime d'un héros : il tourne sur lui-même, blesse tout autour de lui, se soigne et protège les siens.
 *
 * @param name           nom affiché
 * @param description    phrase affichée
 * @param charge         points de vie à enlever aux ennemis pour la recharger
 * @param duration       secondes de rotation
 * @param damage         dégâts physiques par seconde
 * @param penetration    points d'armure ignorés
 * @param radius         rayon d'action
 * @param regeneration   part de vie rendue au héros par seconde de rotation, en pour cent
 * @param durability     durabilité ajoutée au héros et aux gardes proches, en pour cent
 * @param durabilityTime secondes de durabilité ajoutée
 */
public record UltimateStats(String name, String description, float charge, float duration, float damage, float penetration,
                            float radius, float regeneration, float durability, float durabilityTime) {}
