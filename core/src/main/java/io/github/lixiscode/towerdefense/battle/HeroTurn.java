package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.MathUtils;

/** Comportement d'un héros à chaque pas : obéir, se battre, utiliser ses pouvoirs et revenir après sa mort. */
final class HeroTurn {
    /** Durée du bond et du coup vertical, en secondes. */
    static final float SKILL_TIME = 0.75f;
    /** Part de l'animation où il quitte le sol : après la première image. */
    private static final float TAKEOFF = 1 / 6f;
    /** Part de l'animation où le coup porte : la quatrième image. */
    private static final float IMPACT = 0.5f;
    /** Secondes entre deux blessures de la rotation. */
    private static final float SPIN_STEP = 0.25f;

    /** Partie en cours. */
    private final Battle battle;
    /** Combat ordinaire, commun avec les gardes. */
    private final DefenderTurn defenderTurn;

    /**
     * Crée le comportement du héros d'une partie.
     *
     * @param battle       partie en cours
     * @param defenderTurn combat ordinaire
     */
    HeroTurn(Battle battle, DefenderTurn defenderTurn) {
        this.battle = battle;
        this.defenderTurn = defenderTurn;
    }

    /**
     * Fait agir un héros, mort ou vif.
     *
     * @param hero  héros
     * @param delta temps écoulé, en secondes
     */
    void update(Hero hero, float delta) {
        hero.passTime(delta);
        if (!hero.isAlive()) {
            waitForReturn(hero, delta);
            return;
        }
        hero.moving = false;
        switch (hero.action()) {
            case SKILL -> leap(hero);
            case ULTIMATE -> {
                spin(hero, delta);
                obey(hero, delta, false);
            }
            default -> obey(hero, delta, true);
        }
    }

    /**
     * Laisse passer le temps après la mort, puis fait revenir le héros.
     *
     * @param hero  héros mort
     * @param delta temps écoulé, en secondes
     */
    private static void waitForReturn(Hero hero, float delta) {
        hero.engage(null);
        hero.endAction();
        hero.deathAge += delta;
        if (hero.respawnLeft() == 0f) hero.revive();
    }

    /**
     * Rejoint l'endroit demandé sans combattre, puis défend autour de lui.
     *
     * @param hero      héros
     * @param delta     temps écoulé, en secondes
     * @param canStrike vrai s'il peut donner des coups ordinaires
     */
    private void obey(Hero hero, float delta, boolean canStrike) {
        if (!hero.marching) {
            defenderTurn.update(hero, delta, canStrike);
            return;
        }
        hero.engage(null);
        hero.attack.advance(delta, false);
        DefenderTurn.walkTowards(hero, hero.home.x, hero.home.y, delta);
        hero.marching = !hero.position.epsilonEquals(hero.home, 0.5f);
        hero.rest(delta);
    }

    /**
     * Commence la compétence si elle est prête et si un ennemi est à portée.
     *
     * @param hero héros
     * @return faux, sans rien changer, si elle ne peut pas partir
     */
    boolean startSkill(Hero hero) {
        if (!isFree(hero) || hero.cooldownLeft() > 0) return false;
        Monster prey = toughestInReach(hero);
        if (prey == null) return false;
        hero.prey = prey;
        hero.struck = false;
        hero.leapFrom.set(hero.position);
        hero.inContact = false;
        hero.begin(HeroAction.SKILL);
        return true;
    }

    /**
     * Commence la capacité ultime si elle est chargée.
     *
     * @param hero héros
     * @return faux, sans rien changer, si elle ne peut pas partir
     */
    boolean startUltimate(Hero hero) {
        if (!isFree(hero) || hero.chargeRatio() < 1f) return false;
        UltimateStats ultimate = hero.model().ultimate();
        hero.begin(HeroAction.ULTIMATE);
        hero.spinTimer = 0f;
        hero.protect(ultimate.durability(), ultimate.durabilityTime());
        return true;
    }

    /**
     * Indique si le héros peut commencer un pouvoir.
     *
     * @param hero héros
     * @return vrai s'il est en vie et n'en utilise aucun
     */
    private static boolean isFree(Hero hero) {
        return hero.isAlive() && hero.action() == HeroAction.NONE;
    }

    /**
     * Cherche l'ennemi à portée de bond qui a le plus de points de vie.
     *
     * @param hero héros
     * @return l'ennemi, ou {@code null} s'il n'y en a pas
     */
    Monster toughestInReach(Hero hero) {
        Monster best = null;
        for (Monster monster : battle.monsters()) {
            if (!monster.isWithin(hero.position, hero.model().skill().range())) continue;
            if (best == null || monster.health() > best.health()) best = monster;
        }
        return best;
    }

    /**
     * Joue le bond : le héros vole vers sa proie, frappe, puis se relève.
     *
     * @param hero héros
     */
    private void leap(Hero hero) {
        float progress = hero.skillProgress();
        Monster prey = hero.prey;
        if (!hero.struck) {
            if (prey.isAlive() && !prey.isGone()) {
                float side = hero.leapFrom.x < prey.x() ? -1f : 1f;
                hero.leapTo.set(prey.x() + side * (hero.radius() + prey.stats().radius()), prey.y());
                hero.face(prey.x());
            }
            float flight = MathUtils.clamp((progress - TAKEOFF) / (IMPACT - TAKEOFF), 0f, 1f);
            hero.position.set(hero.leapFrom).lerp(hero.leapTo, flight);
            if (progress >= IMPACT) smash(hero);
        }
        if (progress >= 1f) hero.endAction();
    }

    /**
     * Porte le coup vertical : dégâts bruts autour de l'impact, puis exécution des plus affaiblis.
     *
     * @param hero héros
     */
    private void smash(Hero hero) {
        hero.struck = true;
        SkillStats skill = hero.model().skill();
        float reach = hero.radius() + hero.prey.stats().radius();
        battle.scratch.set(hero.x() + (hero.facingLeft ? -reach : reach), hero.y());
        battle.reportHeroStrike(battle.scratch.x, battle.scratch.y, skill.radius());
        for (Monster monster : battle.monsters()) {
            if (!monster.isWithin(battle.scratch, skill.radius())) continue;
            hero.dealt(battle.wound(monster, skill.damage()));
            if (monster.healthRatio() * 100f < skill.execute()) hero.dealt(battle.wound(monster, monster.health()));
        }
        if (hero.prey.isAlive() && !hero.prey.isGone()) hero.engage(hero.prey);
    }

    /**
     * Joue la rotation : soin continu, blessures régulières et protection des gardes à portée.
     *
     * @param hero  héros
     * @param delta temps écoulé, en secondes
     */
    private void spin(Hero hero, float delta) {
        UltimateStats ultimate = hero.model().ultimate();
        hero.heal(hero.maxHealth() * ultimate.regeneration() / 100f * delta);
        hero.spinTimer -= delta;
        if (hero.spinTimer <= 0) {
            hero.spinTimer += SPIN_STEP;
            for (Monster monster : battle.monsters()) {
                if (!monster.isWithin(hero.position, ultimate.radius())) continue;
                battle.hit(monster, DamageType.PHYSICAL, ultimate.damage() * SPIN_STEP, ultimate.penetration());
            }
            for (Guard guard : battle.guards()) {
                boolean near = guard.position.dst2(hero.position) <= ultimate.radius() * ultimate.radius();
                // La protection des gardes finit en même temps que celle du héros.
                if (near) guard.protect(ultimate.durability(), ultimate.durabilityTime() - hero.actionAge());
            }
        }
        if (hero.actionAge() >= ultimate.duration()) hero.endAction();
    }
}
