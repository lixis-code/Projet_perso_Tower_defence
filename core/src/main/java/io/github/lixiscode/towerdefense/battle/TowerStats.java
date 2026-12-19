package io.github.lixiscode.towerdefense.battle;

import io.github.lixiscode.towerdefense.level.Point;
import java.util.List;

/**
 * Statistiques d'une tour à un niveau donné. Une tour a soit une attaque, soit des gardes.
 *
 * @param cost        prix de construction, ou d'amélioration vers ce niveau
 * @param attackSpeed tirs par seconde ; pour un poste de garde, gardes réapparus par seconde et par place
 * @param range       rayon de tir ; pour un poste de garde, rayon où l'on peut placer les gardes
 * @param attack      attaque à distance, {@code null} pour un poste de garde
 * @param guard       unité de défense, {@code null} sauf pour un poste de garde
 * @param crew        pieds des tireurs, ou bouche du mortier, par rapport au pied de la tour
 */
public record TowerStats(int cost, float attackSpeed, float range, Attack attack, GuardStats guard, List<Point> crew) {
    /** Copie la liste pour que les statistiques ne puissent plus changer. */
    public TowerStats {
        crew = List.copyOf(crew);
    }
}
