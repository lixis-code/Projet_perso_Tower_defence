package io.github.lixiscode.towerdefense.battle;

import io.github.lixiscode.towerdefense.data.DataFiles;
import java.util.Map;

/**
 * Statistiques des tours, des monstres et des héros.
 *
 * @param towers   description de chaque tour
 * @param monsters statistiques de chaque monstre
 * @param heroes   description de chaque héros
 */
public record Catalog(Map<TowerType, TowerModel> towers, Map<MonsterType, MonsterStats> monsters,
                      Map<HeroType, HeroStats> heroes) {
    /**
     * Charge les statistiques depuis {@code assets/data}.
     *
     * @return le catalogue complet
     * @throws RuntimeException si un fichier manque ou contient une erreur ; le message nomme le champ
     */
    public static Catalog load() {
        return StatsReader.read(DataFiles.read("tours.json"), DataFiles.read("monstres.json"), DataFiles.read("heros.json"));
    }
}
