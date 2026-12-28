package io.github.lixiscode.towerdefense.battle;

import io.github.lixiscode.towerdefense.level.LevelMap;
import io.github.lixiscode.towerdefense.level.LevelRules;
import io.github.lixiscode.towerdefense.level.Point;
import io.github.lixiscode.towerdefense.level.SpawnGroup;
import io.github.lixiscode.towerdefense.level.Wave;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;

/** Parties d'essai communes aux tests : vraies statistiques, petit chemin droit. */
final class BattleFixture {
    /** Dossier des données, vu depuis le module {@code core} où tournent les tests. */
    static final Path DATA = Path.of("..", "assets", "data");
    /** Statistiques livrées avec le jeu. */
    static final Catalog CATALOG = StatsReader.read(read("tours.json"), read("monstres.json"), read("heros.json"));

    /** Classe utilitaire : aucune instance. */
    private BattleFixture() {}

    /**
     * Lit un fichier de données du jeu.
     *
     * @param file nom du fichier
     * @return le contenu
     */
    private static String read(String file) {
        try {
            return Files.readString(DATA.resolve(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Crée un groupe de monstres qui sortent chaque seconde.
     *
     * @param type  type de monstre
     * @param count nombre
     * @return le groupe
     */
    static SpawnGroup group(MonsterType type, int count) {
        return new SpawnGroup(type, count, 1, 0);
    }

    /**
     * Crée une vague.
     *
     * @param groups groupes de la vague
     * @return la vague
     */
    static Wave wave(SpawnGroup... groups) {
        return new Wave(Arrays.asList(groups));
    }

    /**
     * Crée une partie d'une seule vague sur un chemin droit, avec deux emplacements.
     *
     * @param gold   or de départ
     * @param lives  vies de départ
     * @param groups monstres de la vague ; un gobelin si rien n'est précisé
     * @return la partie
     */
    static Battle battle(int gold, int lives, SpawnGroup... groups) {
        Wave wave = groups.length == 0 ? wave(group(MonsterType.GOBLIN, 1)) : wave(groups);
        return new Battle(map(new LevelRules(gold, lives, 5, List.of(wave))), CATALOG, 1, new Silent());
    }

    /**
     * Crée une carte au chemin droit de 800 unités.
     *
     * @param rules règles de la partie
     * @return la carte
     */
    static LevelMap map(LevelRules rules) {
        return new LevelMap("Essai", rules, "fond", 76, List.of(new Point(0, 300), new Point(800, 300)),
            List.of(new Point(300, 360), new Point(450, 360)), new Point(700, 300), 46, new ArrayList<>(), new ArrayList<>());
    }

    /**
     * Joue une partie pendant un temps donné.
     *
     * @param battle  partie
     * @param seconds durée, en secondes
     */
    static void run(Battle battle, float seconds) {
        for (float time = 0; time < seconds; time += Battle.STEP) battle.update(Battle.STEP);
    }

    /**
     * Joue une partie jusqu'à ce qu'une condition soit vraie, ou échoue après dix minutes de jeu.
     *
     * @param battle partie
     * @param done   condition attendue
     */
    static void runUntil(Battle battle, BooleanSupplier done) {
        for (int i = 0; i < 60 * 600; i++) {
            if (done.getAsBoolean()) return;
            battle.update(Battle.STEP);
        }
        throw new AssertionError("Condition jamais remplie : " + battle.phase() + ", vies " + battle.lives());
    }

    /** Écouteur qui ignore tout : les tests regardent directement la partie. */
    static final class Silent implements BattleListener {
        @Override
        public void towerBuilt(Tower tower) {}

        @Override
        public void monsterArrived(Monster monster) {}

        @Override
        public void guardDeployed(Guard guard) {}

        @Override
        public void heroArrived(Hero hero) {}

        @Override
        public void heroStruck(float x, float y, float radius) {}

        @Override
        public void projectileLaunched(Projectile projectile) {}

        @Override
        public void exploded(float x, float y, float radius) {}
    }
}
