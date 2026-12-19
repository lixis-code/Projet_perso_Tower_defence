package io.github.lixiscode.towerdefense.battle;

import io.github.lixiscode.towerdefense.data.DataFiles;
import java.util.Map;

/**
 * Statistiques de toutes les tours et de tous les monstres.
 *
 * @param towers   description de chaque tour
 * @param monsters statistiques de chaque monstre
 */
public record Catalog(Map<TowerType, TowerModel> towers, Map<MonsterType, MonsterStats> monsters) {
    /**
     * Charge les statistiques depuis {@code assets/data}.
     *
     * @return le catalogue complet
     * @throws RuntimeException si un fichier manque ou contient une erreur ; le message nomme le champ
     */
    public static Catalog load() {
        return StatsReader.read(DataFiles.read("tours.json"), DataFiles.read("monstres.json"));
    }
}
