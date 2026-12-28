package io.github.lixiscode.towerdefense.battle;

/**
 * Compétence d'un héros : un bond sur l'ennemi le plus solide à portée, puis un coup vertical. Les dégâts
 * sont bruts : ni l'armure, ni la résistance, ni la durabilité ne les réduisent.
 *
 * @param name        nom affiché
 * @param description phrase affichée
 * @param cooldown    secondes de recharge
 * @param damage      dégâts bruts
 * @param range       distance maximale du bond
 * @param radius      rayon touché autour du point d'impact
 * @param execute     part de vie, en pour cent, sous laquelle un ennemi touché meurt sur le coup
 */
public record SkillStats(String name, String description, float cooldown, float damage, float range, float radius,
                         float execute) {}
