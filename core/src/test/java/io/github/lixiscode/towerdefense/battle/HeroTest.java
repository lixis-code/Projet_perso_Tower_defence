package io.github.lixiscode.towerdefense.battle;

import static io.github.lixiscode.towerdefense.battle.BattleFixture.CATALOG;
import static io.github.lixiscode.towerdefense.battle.BattleFixture.battle;
import static io.github.lixiscode.towerdefense.battle.BattleFixture.group;
import static io.github.lixiscode.towerdefense.battle.BattleFixture.run;
import static io.github.lixiscode.towerdefense.battle.BattleFixture.runUntil;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.lixiscode.towerdefense.level.SpawnGroup;
import org.junit.jupiter.api.Test;

/** Vérifie le premier héros : déplacement, compétence, capacité ultime et retour. */
class HeroTest {
    /** Description du héros testé. */
    private static final HeroStats GAREN = CATALOG.heroes().get(HeroType.GAREN);

    /** Le héros attend au départ prévu, rejoint le point demandé et reste sur le chemin. */
    @Test
    void deplacement() {
        Battle battle = withHero();
        run(battle, 1);
        assertEquals(700, battle.hero().x(), 1);
        assertTrue(battle.sendHero(400, 600));
        run(battle, 5);
        assertEquals(400, battle.hero().x(), 1);
        assertEquals(300, battle.hero().y(), 1);
    }

    /** Sans héros choisi, aucune commande n'a d'effet. */
    @Test
    void sansHeros() {
        Battle battle = battle(0, 20);
        assertFalse(battle.sendHero(400, 300));
        assertFalse(battle.useSkill());
        assertFalse(battle.useUltimate());
        run(battle, 1);
    }

    /** Le héros arrête un monstre, le combat, et le monstre lui rend ses coups. */
    @Test
    void combat() {
        Battle battle = withHero(group(MonsterType.TROLL, 1));
        Monster troll = arrived(battle);
        runUntil(battle, () -> troll.healthRatio() < 1 && battle.hero().healthRatio() < 1);
        assertFalse(troll.isMoving());
        assertTrue(battle.hero().chargeRatio() > 0);
    }

    /** La compétence inflige ses dégâts bruts malgré l'armure, puis se recharge. */
    @Test
    void competenceIgnoreLesProtections() {
        Battle battle = withHero(group(MonsterType.TROLL, 1));
        assertFalse(battle.useSkill(), "aucun ennemi à portée");
        Monster troll = arrived(battle);
        float before = troll.health();
        assertTrue(battle.useSkill());
        assertFalse(battle.useSkill(), "déjà en cours");
        run(battle, HeroTurn.SKILL_TIME * 0.6f);
        assertEquals(before - GAREN.skill().damage(), troll.health(), 0.1f);
        run(battle, 1);
        assertFalse(battle.useSkill(), "en recharge");
        assertTrue(battle.hero().cooldownLeft() > GAREN.skill().cooldown() - 2);
        run(battle, GAREN.skill().cooldown());
        assertEquals(0, battle.hero().cooldownLeft());
    }

    /** Un ennemi qui survit au coup avec moins de 15 % de sa vie est exécuté ; au-dessus, il survit. */
    @Test
    void execution() {
        assertEquals(0f, healthAfterSkill(0.14f));
        assertEquals(0.16f, healthAfterSkill(0.16f), 0.005f);
    }

    /** L'ultime ne part que chargée, blesse, soigne, protège 10 secondes et ne se recharge pas elle-même. */
    @Test
    void ultime() {
        Battle battle = withHero(group(MonsterType.TROLL, 1));
        Monster troll = arrived(battle);
        Hero hero = battle.hero();
        assertFalse(battle.useUltimate(), "pas chargée");
        hero.dealt(GAREN.ultimate().charge() * 2);
        assertEquals(1f, hero.chargeRatio());
        hero.setHealthRatio(0.3f);
        float before = troll.health();
        assertTrue(battle.useUltimate());
        run(battle, GAREN.ultimate().duration() - 0.1f);
        assertEquals(HeroAction.ULTIMATE, hero.action());
        assertTrue(troll.health() < before);
        assertTrue(hero.healthRatio() > 0.6f);
        assertEquals(0f, hero.chargeRatio());
        assertEquals(GAREN.unit().durability() + GAREN.ultimate().durability(), hero.durability());
        run(battle, 0.2f);
        assertEquals(HeroAction.NONE, hero.action());
        assertTrue(hero.isProtected());
        run(battle, GAREN.ultimate().durabilityTime() - GAREN.ultimate().duration());
        assertFalse(hero.isProtected());
    }

    /** L'ultime protège les gardes à portée, et eux seuls. */
    @Test
    void ultimeProtegeLesGardes() {
        Battle battle = battle(5000, 20);
        battle.summon(HeroType.GAREN);
        battle.build(0, TowerType.GUARD_POST);
        battle.build(1, TowerType.GUARD_POST);
        battle.sendHero(300, 300);
        run(battle, 6);
        battle.hero().dealt(GAREN.ultimate().charge());
        assertTrue(battle.useUltimate());
        run(battle, 0.5f);
        for (Guard guard : battle.guards()) {
            boolean near = guard.position.dst(battle.hero().position) <= GAREN.ultimate().radius();
            assertEquals(near, guard.isProtected());
            assertEquals(near ? GAREN.ultimate().durability() : 0f, guard.durability());
        }
        assertTrue(battle.guards().stream().anyMatch(Guard::isProtected));
        assertFalse(battle.guards().stream().allMatch(Guard::isProtected));
    }

    /** Après un combat ordinaire, une compétence ou une ultime, le héros revient là où le joueur l'a placé. */
    @Test
    void retourApresLeCombat() {
        for (HeroAction power : HeroAction.values()) {
            Battle battle = withHero(group(MonsterType.GOBLIN, 3));
            battle.sendHero(400, 310);
            run(battle, 6);
            battle.launchWave();
            runUntil(battle, battle::hasSkillTarget);
            if (power == HeroAction.SKILL) assertTrue(battle.useSkill());
            if (power == HeroAction.ULTIMATE) {
                battle.hero().dealt(GAREN.ultimate().charge());
                assertTrue(battle.useUltimate());
            }
            runUntil(battle, () -> battle.hero().position.dst(400, 310) > 20);
            runUntil(battle, battle::isOver);
            assertEquals(0, battle.hero().position.dst(400, 310), 1, power.name());
        }
    }

    /** Un héros mort n'obéit plus, puis réapparaît au départ en pleine forme et rejoint sa place. */
    @Test
    void retourApresLaMort() {
        Battle battle = withHero();
        battle.sendHero(400, 300);
        run(battle, 1);
        battle.hero().hurt(100_000);
        run(battle, 1);
        assertFalse(battle.sendHero(200, 300));
        assertTrue(battle.hero().respawnLeft() > 0);
        runUntil(battle, battle.hero()::isAlive);
        assertEquals(1f, battle.hero().healthRatio());
        assertEquals(700, battle.hero().x(), 2);
        run(battle, 5);
        assertEquals(400, battle.hero().x(), 1);
    }

    /**
     * Frappe un troll avec la compétence.
     *
     * @param left part de vie que les dégâts seuls doivent lui laisser
     * @return la part de vie qu'il lui reste
     */
    private static float healthAfterSkill(float left) {
        Battle battle = withHero(group(MonsterType.TROLL, 1));
        Monster troll = arrived(battle);
        troll.setHealthRatio(left + GAREN.skill().damage() / troll.maxHealth());
        battle.useSkill();
        run(battle, HeroTurn.SKILL_TIME * 0.6f);
        return troll.healthRatio();
    }

    /**
     * Lance la vague et place son premier monstre à côté du héros.
     *
     * @param battle partie avec un héros
     * @return le monstre
     */
    private static Monster arrived(Battle battle) {
        battle.sendHero(150, 300);
        run(battle, 8);
        battle.launchWave();
        runUntil(battle, battle::hasSkillTarget);
        return battle.monsters().get(0);
    }

    /**
     * Crée une partie avec le héros.
     *
     * @param groups monstres de la vague
     * @return la partie
     */
    private static Battle withHero(SpawnGroup... groups) {
        Battle battle = battle(0, 20, groups);
        battle.summon(HeroType.GAREN);
        return battle;
    }
}
