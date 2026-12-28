package io.github.lixiscode.towerdefense.battle;

/**
 * Statistiques d'un type de monstre. Ses dégâts sont physiques.
 *
 * @param type        type de monstre
 * @param name        nom affiché
 * @param moveSpeed   vitesse de déplacement, en unités par seconde
 * @param attackSpeed coups par seconde
 * @param damage      dégâts d'un coup
 * @param health      points de vie
 * @param armor       armure, en pour cent de dégâts physiques arrêtés
 * @param resistance  résistance, en pour cent de dégâts magiques arrêtés
 * @param durability  durabilité, en pour cent de tous les dégâts arrêtés, sauf les dégâts bruts
 * @param penetration points d'armure ignorés
 * @param flying      vrai si le monstre vole
 * @param healing     soin lancé aux monstres proches, ou {@code null}
 * @param reward      or gagné à sa mort
 * @param lives       vies perdues s'il atteint la sortie
 * @param radius      demi-largeur du corps, pour le combat au contact
 * @param height      hauteur du corps : les tirs visent son milieu
 * @param stride      avance par image de marche, pour que les pieds ne glissent pas
 */
public record MonsterStats(MonsterType type, String name, float moveSpeed, float attackSpeed, float damage, float health,
                           float armor, float resistance, float durability, float penetration, boolean flying,
                           Healing healing, int reward, int lives, float radius, float height, float stride) {}
