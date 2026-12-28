package io.github.lixiscode.towerdefense.battle;

/**
 * Description complète d'un héros.
 *
 * @param type        héros
 * @param name        nom affiché
 * @param title       surnom affiché sous le nom
 * @param description phrase de présentation
 * @param unit        statistiques de combat
 * @param respawn     secondes avant son retour après une mort
 * @param radius      demi-largeur du corps
 * @param height      hauteur du corps
 * @param stride      avance par image de marche, pour que les pieds ne glissent pas
 * @param skill       compétence
 * @param ultimate    capacité ultime
 */
public record HeroStats(HeroType type, String name, String title, String description, DefenderStats unit, float respawn,
                        float radius, float height, float stride, SkillStats skill, UltimateStats ultimate) {}
