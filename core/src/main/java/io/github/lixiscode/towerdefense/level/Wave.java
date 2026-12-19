package io.github.lixiscode.towerdefense.level;

import java.util.List;

/**
 * Vague de monstres.
 *
 * @param groups groupes de la vague, qui apparaissent en parallèle
 */
public record Wave(List<SpawnGroup> groups) {
    /** Copie la liste pour que la vague ne puisse plus changer. */
    public Wave {
        groups = List.copyOf(groups);
    }
}
