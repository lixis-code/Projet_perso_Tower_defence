package io.github.lixiscode.towerdefense.battle;

import io.github.lixiscode.towerdefense.level.Point;
import java.util.List;

/**
 * Description complète d'un type de tour.
 *
 * @param type        type de tour
 * @param name        nom affiché
 * @param description rôle de la tour, en une phrase
 * @param launch      départ du projectile par rapport aux pieds du tireur tourné vers la droite
 * @param levels      statistiques de chaque niveau, dans l'ordre
 */
public record TowerModel(TowerType type, String name, String description, Point launch, List<TowerStats> levels) {
    /** Copie la liste pour que la description ne puisse plus changer. */
    public TowerModel {
        levels = List.copyOf(levels);
    }
}
