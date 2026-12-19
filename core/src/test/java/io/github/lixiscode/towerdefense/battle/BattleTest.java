package io.github.lixiscode.towerdefense.battle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.lixiscode.towerdefense.level.LevelMap;
import io.github.lixiscode.towerdefense.level.LevelReader;
import io.github.lixiscode.towerdefense.level.LevelRules;
import io.github.lixiscode.towerdefense.level.Point;
import io.github.lixiscode.towerdefense.level.SpawnGroup;
import io.github.lixiscode.towerdefense.level.Wave;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Vérifie les règles d'une partie, avec les vraies statistiques sur un petit chemin droit. */
class BattleTest {
    /** Dossier des données, vu depuis le module {@code core} où tournent les tests. */
    private static final Path DATA = Path.of("..", "assets", "data");
    /** Or donné aux parties d'essai. */
    private static final int GOLD = 5000;
    /** Statistiques livrées avec le jeu. */
    private static Catalog catalog;

    /**
     * Lit les statistiques du jeu.
     *
     * @throws IOException si les fichiers ne se lisent pas
     */
    @BeforeAll
    static void readCatalog() throws IOException {
        catalog = StatsReader.read(Files.readString(DATA.resolve("tours.json")), Files.readString(DATA.resolve("monstres.json")));
    }

    /** Construire, améliorer et vendre font les bons mouvements d'or ; la vente rend 70 %. */
    @Test
    void comptesDesTours() {
        Battle battle = battle(GOLD, 20);
        assertTrue(battle.build(0, TowerType.ARCHER));
        assertFalse(battle.build(0, TowerType.MORTAR), "emplacement occupé");
        assertTrue(battle.upgrade(0));
        assertTrue(battle.upgrade(0));
        assertFalse(battle.upgrade(0), "niveau maximal");
        int spent = catalog.towers().get(TowerType.ARCHER).levels().stream().mapToInt(TowerStats::cost).sum();
        assertEquals(GOLD - spent, battle.gold());
        assertTrue(battle.sell(0));
        assertFalse(battle.sell(0));
        assertNull(battle.tower(0));
        assertEquals(GOLD - spent + spent * 70 / 100, battle.gold());
    }

    /** Sans assez d'or, rien ne se construit et l'or ne bouge pas. */
    @Test
    void refuseSansOr() {
        Battle battle = battle(10, 20);
        assertFalse(battle.build(0, TowerType.ARCHER));
        assertNull(battle.tower(0));
        assertEquals(10, battle.gold());
    }

    /** Un monstre non arrêté atteint la sortie et coûte ses vies ; à zéro vie, la partie est perdue. */
    @Test
    void sortieEtDefaite() {
        Battle battle = battle(0, 3, group(MonsterType.ORC, 2));
        battle.launchWave();
        runUntil(battle, () -> battle.lives() < 3);
        assertEquals(1, battle.lives());
        runUntil(battle, battle::isOver);
        assertEquals(Phase.LOST, battle.phase());
        assertEquals(0, battle.lives());
        assertEquals(0, battle.stars());
        assertFalse(battle.launchWave());
    }

    /** La tour tue le monstre, l'or n'est payé qu'une fois et la victoire donne trois étoiles. */
    @Test
    void victoireEtRecompense() {
        Battle battle = battle(GOLD, 20, group(MonsterType.GOBLIN, 1));
        for (int spot = 0; spot < 2; spot++) {
            battle.build(spot, TowerType.ARCHER);
            battle.upgrade(spot);
            battle.upgrade(spot);
        }
        int before = battle.gold();
        battle.launchWave();
        runUntil(battle, battle::isOver);
        assertEquals(Phase.WON, battle.phase());
        assertEquals(3, battle.stars());
        assertEquals(before + catalog.monsters().get(MonsterType.GOBLIN).reward(), battle.gold());
    }

    /** Plusieurs gardes attaquent un monstre seul, puis se répartissent dès que d'autres arrivent. */
    @Test
    void gardesEnUnContreUn() {
        Battle battle = battle(GOLD, 20, new SpawnGroup(MonsterType.TROLL, 1, 1, 0), new SpawnGroup(MonsterType.HOBGOBLIN, 2, 1, 6));
        battle.build(0, TowerType.GUARD_POST);
        battle.upgrade(0);
        battle.upgrade(0);
        battle.launchWave();
        runUntil(battle, () -> opponents(battle, MonsterType.TROLL) == 3);
        runUntil(battle, () -> battle.monsters().size() == 3
            && battle.monsters().stream().allMatch(monster -> monster.opponents.size() == 1));
        for (Guard guard : battle.guards()) assertNotNull(guard.target());
    }

    /** Un monstre volant passe au-dessus des gardes et le mortier ne le vise pas. */
    @Test
    void volantIgnoreGardesEtMortier() {
        Battle battle = battle(GOLD, 20, group(MonsterType.BAT, 1));
        battle.build(0, TowerType.GUARD_POST);
        battle.build(1, TowerType.MORTAR);
        battle.launchWave();
        runUntil(battle, () -> battle.lives() == 19);
        assertTrue(battle.guards().stream().allMatch(guard -> guard.target() == null));
    }

    /** Un garde tombé revient après le délai de son poste, et vendre le poste retire tous ses gardes. */
    @Test
    void remplacementDesGardes() {
        Battle battle = battle(GOLD, 20);
        battle.build(0, TowerType.GUARD_POST);
        run(battle, 1);
        assertEquals(3, battle.guards().size());
        battle.guards().get(0).hurt(10_000);
        run(battle, 5);
        assertEquals(2, battle.guards().size());
        run(battle, 1 / battle.tower(0).stats().attackSpeed());
        assertEquals(3, battle.guards().size());
        battle.sell(0);
        assertTrue(battle.guards().isEmpty());
    }

    /** Hors combat, un garde attend une seconde avant de reprendre des forces. */
    @Test
    void regenerationHorsCombat() {
        Battle battle = battle(GOLD, 20);
        battle.build(0, TowerType.GUARD_POST);
        run(battle, 2);
        Guard guard = battle.guards().get(0);
        guard.hurt(40);
        float wounded = guard.healthRatio();
        run(battle, 0.9f);
        assertEquals(wounded, guard.healthRatio());
        run(battle, 1);
        assertTrue(guard.healthRatio() > wounded);
    }

    /** Améliorer le poste améliore aussitôt ses gardes, sans changer leur part de vie. */
    @Test
    void ameliorationDesGardes() {
        Battle battle = battle(GOLD, 20);
        battle.build(0, TowerType.GUARD_POST);
        run(battle, 0.1f);
        Guard guard = battle.guards().get(0);
        guard.hurt(guard.maxHealth() / 2);
        battle.upgrade(0);
        assertEquals(2, guard.level());
        assertEquals(catalog.towers().get(TowerType.GUARD_POST).levels().get(1).guard().health(), guard.maxHealth());
        assertEquals(0.5f, guard.healthRatio(), 0.01f);
    }

    /** Les gardes se postent dans le rayon du poste, jamais au-delà. */
    @Test
    void ralliementDansLeRayon() {
        Battle battle = battle(GOLD, 20);
        battle.build(0, TowerType.GUARD_POST);
        battle.build(1, TowerType.ARCHER);
        assertTrue(battle.rally(0, 260, 300));
        assertFalse(battle.rally(0, 900, 300), "hors de portée");
        assertFalse(battle.rally(1, 700, 300), "pas un poste de garde");
        run(battle, 4);
        assertEquals(260, battle.guards().get(2).x(), 1);
    }

    /** Le mage blanc ralentit sa cible et baisse ses protections, puis l'effet passe. */
    @Test
    void affaiblissement() {
        Monster orc = new Monster(catalog.monsters().get(MonsterType.ORC), 0);
        float speed = orc.speed(), armor = orc.protection(DamageType.PHYSICAL);
        orc.weaken(new Weakness(50, 10, 5, 2));
        orc.weaken(new Weakness(30, 1, 1, 9));
        assertEquals(speed / 2, orc.speed(), 0.01f);
        assertEquals(armor - 10, orc.protection(DamageType.PHYSICAL));
        orc.updateWeakness(2.1f);
        assertEquals(speed, orc.speed());
    }

    /** La protection arrête un pourcentage du coup, diminué par la pénétration et jamais négatif. */
    @Test
    void calculDesDegats() {
        assertEquals(75, DamageRule.reduce(100, 25, 0), 0.01f);
        assertEquals(85, DamageRule.reduce(100, 25, 10), 0.01f);
        assertEquals(100, DamageRule.reduce(100, 5, 50), 0.01f);
        assertEquals(10, DamageRule.reduce(100, 500, 0), 0.01f);
    }

    /** Le chaman rend des points de vie aux monstres blessés proches. */
    @Test
    void soinDuChaman() {
        Battle battle = battle(0, 20, group(MonsterType.SHAMAN, 1), group(MonsterType.TROLL, 1));
        battle.launchWave();
        run(battle, 1);
        Monster troll = battle.monsters().get(1);
        troll.hurt(200);
        float wounded = troll.healthRatio();
        run(battle, 1);
        assertTrue(troll.healthRatio() > wounded);
    }

    /** La cadence réelle suit la statistique, même si elle ne tombe pas sur un nombre entier de pas. */
    @Test
    void cadenceExacte() {
        AttackCycle cycle = new AttackCycle(1.3f);
        int hits = 0;
        for (int i = 0; i < 60 * 100; i++) {
            if (cycle.advance(Battle.STEP, true)) hits++;
        }
        assertEquals(130, hits, 1);
    }

    /** La vague suivante part seule à la fin du compte à rebours, ou plus tôt à la demande. */
    @Test
    void enchainementDesVagues() {
        LevelRules rules = new LevelRules(0, 20, 5, List.of(wave(group(MonsterType.GOBLIN, 1)),
            wave(group(MonsterType.GOBLIN, 1)), wave(group(MonsterType.GOBLIN, 1))));
        Battle battle = new Battle(map(rules), catalog, 1, new Silent());
        run(battle, 30);
        assertEquals(0, battle.wavesLaunched(), "la première vague attend le joueur");
        battle.launchWave();
        run(battle, 1);
        assertTrue(battle.waveCountdown() > 3);
        run(battle, 5);
        assertEquals(2, battle.wavesLaunched());
        assertTrue(battle.launchWave());
        assertFalse(battle.hasNextWave());
    }

    /**
     * Le niveau 1 se gagne avec des tours au maximum et se perd sans défense ; son or suffit pour 20 tours
     * au niveau maximal, comme demandé pour les essais.
     *
     * @throws IOException si le fichier du niveau ne se lit pas
     */
    @Test
    void niveau1Jouable() throws IOException {
        LevelMap level = LevelReader.readMap(Files.readString(DATA.resolve("niveaux/niveau_1.json")), "niveau_1.json");
        int dearest = catalog.towers().values().stream()
            .mapToInt(tower -> tower.levels().stream().mapToInt(TowerStats::cost).sum()).max().orElseThrow();
        assertTrue(level.rules().startGold() >= 20 * dearest);

        Battle defended = new Battle(level, catalog, 1, new Silent());
        for (int spot = 0; spot < level.towerSpots().size(); spot++) {
            defended.build(spot, TowerType.values()[spot % TowerType.values().length]);
            while (defended.upgrade(spot)) { }
        }
        defended.launchWave();
        runUntil(defended, defended::isOver);
        assertEquals(Phase.WON, defended.phase());

        Battle abandoned = new Battle(level, catalog, 1, new Silent());
        abandoned.launchWave();
        runUntil(abandoned, abandoned::isOver);
        assertEquals(Phase.LOST, abandoned.phase());
    }

    /**
     * Compte les gardes qui affrontent un type de monstre.
     *
     * @param battle partie
     * @param type   type de monstre
     * @return le nombre de gardes au combat contre lui
     */
    private static long opponents(Battle battle, MonsterType type) {
        return battle.guards().stream().filter(guard -> guard.target() != null && guard.target().stats().type() == type).count();
    }

    /**
     * Crée un groupe de monstres qui sortent chaque seconde.
     *
     * @param type  type de monstre
     * @param count nombre
     * @return le groupe
     */
    private static SpawnGroup group(MonsterType type, int count) {
        return new SpawnGroup(type, count, 1, 0);
    }

    /**
     * Crée une vague.
     *
     * @param groups groupes de la vague
     * @return la vague
     */
    private static Wave wave(SpawnGroup... groups) {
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
    private static Battle battle(int gold, int lives, SpawnGroup... groups) {
        Wave wave = groups.length == 0 ? wave(group(MonsterType.GOBLIN, 1)) : wave(groups);
        return new Battle(map(new LevelRules(gold, lives, 5, List.of(wave))), catalog, 1, new Silent());
    }

    /**
     * Crée une carte au chemin droit de 800 unités.
     *
     * @param rules règles de la partie
     * @return la carte
     */
    private static LevelMap map(LevelRules rules) {
        return new LevelMap("Essai", rules, "fond", 76, List.of(new Point(0, 300), new Point(800, 300)),
            List.of(new Point(300, 360), new Point(450, 360)), 46, new ArrayList<>(), new ArrayList<>());
    }

    /**
     * Joue une partie pendant un temps donné.
     *
     * @param battle  partie
     * @param seconds durée, en secondes
     */
    private static void run(Battle battle, float seconds) {
        for (float time = 0; time < seconds; time += Battle.STEP) battle.update(Battle.STEP);
    }

    /**
     * Joue une partie jusqu'à ce qu'une condition soit vraie, ou échoue après dix minutes de jeu.
     *
     * @param battle partie
     * @param done   condition attendue
     */
    private static void runUntil(Battle battle, BooleanSupplier done) {
        for (int i = 0; i < 60 * 600; i++) {
            if (done.getAsBoolean()) return;
            battle.update(Battle.STEP);
        }
        throw new AssertionError("Condition jamais remplie : " + battle.phase() + ", vies " + battle.lives());
    }

    /** Écouteur qui ignore tout : les tests regardent directement la partie. */
    private static final class Silent implements BattleListener {
        @Override
        public void towerBuilt(Tower tower) {}

        @Override
        public void monsterArrived(Monster monster) {}

        @Override
        public void guardDeployed(Guard guard) {}

        @Override
        public void projectileLaunched(Projectile projectile) {}

        @Override
        public void exploded(float x, float y, float radius) {}
    }
}
