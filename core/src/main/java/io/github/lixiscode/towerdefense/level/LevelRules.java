package io.github.lixiscode.towerdefense.level;

import java.util.List;

/**
 * Règles d'une partie dans un niveau.
 *
 * @param startGold or de départ, propre à la partie
 * @param lives     vies de départ
 * @param waveDelay secondes entre le dernier monstre d'une vague et le lancement automatique de la suivante
 * @param waves     vagues, dans l'ordre
 */
public record LevelRules(int startGold, int lives, float waveDelay, List<Wave> waves) {
    /** Copie la liste pour que les règles ne puissent plus changer. */
    public LevelRules {
        waves = List.copyOf(waves);
    }
}
