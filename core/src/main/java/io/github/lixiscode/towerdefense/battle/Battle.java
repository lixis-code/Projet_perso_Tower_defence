package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;
import io.github.lixiscode.towerdefense.level.LevelMap;
import io.github.lixiscode.towerdefense.level.LevelRules;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Partie en cours dans un niveau : toutes les règles du jeu, sans affichage.
 * <p>
 * Le temps avance par pas fixes, pour que le résultat ne dépende pas de la vitesse de la machine. Le
 * joueur agit par {@link #build}, {@link #upgrade}, {@link #sell}, {@link #rally}, {@link #launchWave},
 * {@link #sendHero}, {@link #useSkill} et {@link #useUltimate}.
 */
public final class Battle {
    /** Durée d'un pas, en secondes. */
    static final float STEP = 1 / 60f;
    /** Temps maximal rattrapé en une fois, après un gel de la fenêtre. */
    private static final float MAX_DELTA = 0.25f;
    /** Écart maximal d'un monstre par rapport au milieu du chemin. */
    private static final float MAX_LANE = 13f;
    /** Distance au milieu du chemin au-delà de laquelle un ralliement est ramené sur le chemin. */
    private static final float PATH_HALF_WIDTH = 30f;

    /** Carte du niveau. */
    private final LevelMap map;
    /** Statistiques des tours et des monstres. */
    private final Catalog catalog;
    /** Trajet des monstres. */
    private final Route route;
    /** Déroulement des vagues. */
    private final WaveSchedule schedule;
    /** Réagit aux événements, pour l'affichage. */
    private final BattleListener listener;
    /** Hasard de la partie, reproductible avec la même graine. */
    private final Random random;
    /** Tour de chaque emplacement, ou {@code null}. */
    private final Tower[] towers;
    /** Monstres présents, corps compris. */
    private final List<Monster> monsters = new ArrayList<>();
    /** Gardes présents, corps compris. */
    private final List<Guard> guards = new ArrayList<>();
    /** Héros du joueur, ou {@code null}. */
    private Hero hero;
    /** Projectiles en vol. */
    private final List<Projectile> projectiles = new ArrayList<>();
    /** Comportement des monstres. */
    private final MonsterTurn monsterTurn = new MonsterTurn(this);
    /** Combat des gardes et du héros. */
    private final DefenderTurn defenderTurn = new DefenderTurn(this);
    /** Comportement du héros. */
    private final HeroTurn heroTurn = new HeroTurn(this, defenderTurn);
    /** Comportement des tours. */
    private final TowerTurn towerTurn = new TowerTurn(this);
    /** Position de travail, réutilisée pour ne rien créer à chaque pas. */
    final Vector2 scratch = new Vector2();
    /** État de la partie. */
    private Phase phase = Phase.PREPARING;
    /** Or de la partie. */
    private int gold;
    /** Vies restantes. */
    private int lives;
    /** Temps reçu mais pas encore joué. */
    private float pendingTime;

    /**
     * Prépare une partie.
     *
     * @param map      carte et règles du niveau
     * @param catalog  statistiques des tours et des monstres
     * @param seed     graine du hasard
     * @param listener réagit aux événements
     */
    public Battle(LevelMap map, Catalog catalog, long seed, BattleListener listener) {
        this.map = Objects.requireNonNull(map, "Carte manquante");
        this.catalog = Objects.requireNonNull(catalog, "Statistiques manquantes");
        this.listener = Objects.requireNonNull(listener, "Écouteur manquant");
        LevelRules rules = map.rules();
        route = new Route(map.path());
        schedule = new WaveSchedule(rules.waves(), rules.waveDelay());
        random = new Random(seed);
        towers = new Tower[map.towerSpots().size()];
        gold = rules.startGold();
        lives = rules.lives();
    }

    /**
     * Fait avancer la partie du temps écoulé. Sans effet une fois la partie finie.
     *
     * @param delta temps écoulé depuis l'image précédente, en secondes
     */
    public void update(float delta) {
        pendingTime += Math.min(delta, MAX_DELTA);
        while (pendingTime >= STEP) {
            pendingTime -= STEP;
            if (isOver()) return;
            step();
        }
    }

    /** Joue un pas : apparitions, tours, gardes, héros, monstres, projectiles, puis ménage. */
    private void step() {
        schedule.update(STEP, this::spawn);
        for (Tower tower : towers) {
            if (tower != null) towerTurn.update(tower, STEP);
        }
        for (Guard guard : guards) {
            guard.updateProtection(STEP);
            if (guard.isAlive()) defenderTurn.update(guard, STEP, true);
        }
        if (hero != null) heroTurn.update(hero, STEP);
        for (Monster monster : monsters) {
            if (monster.isAlive() && !monster.gone) monsterTurn.update(monster, STEP);
        }
        for (Projectile projectile : projectiles) {
            projectile.update(STEP);
            if (projectile.hasLanded()) land(projectile);
        }
        projectiles.removeIf(Projectile::hasLanded);
        buryDead(monsters);
        buryDead(guards);
        if (phase == Phase.FIGHTING && schedule.isOver() && monsters.isEmpty()) phase = Phase.WON;
    }

    /**
     * Fait vieillir les corps et retire les combattants partis.
     *
     * @param fighters combattants à trier
     */
    private static void buryDead(List<? extends Fighter> fighters) {
        for (Fighter fighter : fighters) {
            if (fighter.isAlive()) continue;
            if (fighter instanceof Guard guard) guard.engage(null);
            fighter.deathAge += STEP;
            if (fighter.deathAge >= Fighter.CORPSE_TIME) fighter.gone = true;
        }
        fighters.removeIf(Fighter::isGone);
    }

    /**
     * Fait entrer un monstre.
     *
     * @param type type de monstre
     */
    private void spawn(MonsterType type) {
        Monster monster = new Monster(catalog.monsters().get(type), (random.nextFloat() * 2 - 1) * MAX_LANE);
        route.at(0, monster.lane, monster.position);
        monsters.add(monster);
        listener.monsterArrived(monster);
    }

    /**
     * Retire un monstre arrivé au bout du chemin et les vies qu'il coûte.
     *
     * @param monster monstre sorti
     */
    void escape(Monster monster) {
        monster.gone = true;
        monster.releaseOpponents();
        lives = Math.max(0, lives - monster.stats().lives());
        if (lives == 0) phase = Phase.LOST;
    }

    /**
     * Ajoute un garde à la partie.
     *
     * @param guard garde déployé
     */
    void deploy(Guard guard) {
        guards.add(guard);
        listener.guardDeployed(guard);
    }

    /**
     * Ajoute un projectile à la partie.
     *
     * @param projectile projectile tiré
     */
    void launch(Projectile projectile) {
        projectiles.add(projectile);
        listener.projectileLaunched(projectile);
    }

    /**
     * Applique l'attaque d'un projectile arrivé : explosion au sol, ou cible unique si elle vit encore.
     *
     * @param projectile projectile arrivé
     */
    private void land(Projectile projectile) {
        Attack attack = projectile.attack;
        if (attack.splash() <= 0) {
            hit(projectile.target, attack);
            return;
        }
        listener.exploded(projectile.to.x, projectile.to.y, attack.splash());
        for (Monster monster : monsters) {
            boolean reached = monster.position.dst2(projectile.to) <= attack.splash() * attack.splash();
            if (reached && (attack.hitsFlying() || !monster.stats().flying())) hit(monster, attack);
        }
    }

    /**
     * Applique une attaque de tour à un monstre : les dégâts, puis l'affaiblissement.
     *
     * @param monster monstre touché
     * @param attack  attaque
     */
    private void hit(Monster monster, Attack attack) {
        hit(monster, attack.type(), attack.damage(), attack.penetration());
        if (attack.weakness() != null) monster.weaken(attack.weakness());
    }

    /**
     * Blesse un monstre en tenant compte de ses protections.
     *
     * @param monster     monstre touché
     * @param type        nature des dégâts
     * @param damage      dégâts avant protection
     * @param penetration points de protection ignorés
     * @return les points de vie perdus
     */
    float hit(Monster monster, DamageType type, float damage, float penetration) {
        return wound(monster, DamageRule.reduce(damage, monster.protection(type), penetration, monster.durability()));
    }

    /**
     * Retire des points de vie à un monstre et paie sa mort, une seule fois. Sans effet s'il est déjà mort ou sorti.
     *
     * @param monster monstre touché
     * @param amount  dégâts bruts, ou déjà réduits par les protections
     * @return les points de vie perdus
     */
    float wound(Monster monster, float amount) {
        if (monster.gone) return 0f;
        float before = monster.health();
        if (monster.hurt(amount)) {
            monster.releaseOpponents();
            gold += monster.stats().reward();
        }
        return before - monster.health();
    }

    /**
     * Annonce l'impact de la compétence du héros.
     *
     * @param x      abscisse
     * @param y      ordonnée
     * @param radius rayon touché
     */
    void reportHeroStrike(float x, float y, float radius) {
        listener.heroStruck(x, y, radius);
    }

    /**
     * Fait entrer le héros du joueur, à son point de départ. Un seul héros par partie.
     *
     * @param type héros choisi
     * @throws IllegalStateException si un héros est déjà en jeu
     */
    public void summon(HeroType type) {
        if (hero != null) throw new IllegalStateException("Un héros est déjà en jeu");
        hero = new Hero(catalog.heroes().get(type), map.heroStart().x(), map.heroStart().y());
        listener.heroArrived(hero);
    }

    /**
     * Envoie le héros quelque part. Un point hors du chemin est ramené dessus.
     *
     * @param x abscisse voulue
     * @param y ordonnée voulue
     * @return faux s'il n'y a pas de héros en vie ou si la partie est finie
     */
    public boolean sendHero(float x, float y) {
        if (isOver() || hero == null || !hero.isAlive()) return false;
        toPath(x, y);
        hero.sendTo(scratch.x, scratch.y);
        return true;
    }

    /**
     * Indique si un ennemi est à portée de la compétence du héros.
     *
     * @return vrai s'il y en a un
     */
    public boolean hasSkillTarget() {
        return hero != null && heroTurn.toughestInReach(hero) != null;
    }

    /**
     * Utilise la compétence du héros.
     *
     * @return faux, sans rien changer, si elle n'est pas prête ou si aucun ennemi n'est à portée
     */
    public boolean useSkill() {
        return !isOver() && hero != null && heroTurn.startSkill(hero);
    }

    /**
     * Utilise la capacité ultime du héros.
     *
     * @return faux, sans rien changer, si elle n'est pas chargée
     */
    public boolean useUltimate() {
        return !isOver() && hero != null && heroTurn.startUltimate(hero);
    }

    /**
     * Place {@link #scratch} sur un point du chemin : le point voulu s'il y est, sinon le plus proche.
     *
     * @param x abscisse voulue
     * @param y ordonnée voulue
     */
    private void toPath(float x, float y) {
        route.nearest(x, y, scratch);
        if (scratch.dst2(x, y) <= PATH_HALF_WIDTH * PATH_HALF_WIDTH) scratch.set(x, y);
    }

    /**
     * Construit une tour si l'emplacement est libre et l'or suffisant.
     *
     * @param spot rang de l'emplacement
     * @param type type de tour
     * @return vrai si la tour est construite ; sinon rien ne change
     */
    public boolean build(int spot, TowerType type) {
        TowerModel model = catalog.towers().get(type);
        if (towers[spot] != null || !spend(model.levels().get(0).cost())) return false;
        Tower tower = new Tower(model, map.towerSpots().get(spot));
        route.nearest(tower.position().x(), tower.position().y(), tower.rally);
        towers[spot] = tower;
        listener.towerBuilt(tower);
        return true;
    }

    /**
     * Améliore une tour si elle n'est pas au maximum et si l'or suffit.
     *
     * @param spot rang de l'emplacement
     * @return vrai si la tour est améliorée ; sinon rien ne change
     */
    public boolean upgrade(int spot) {
        Tower tower = towers[spot];
        if (tower == null || tower.nextStats() == null || !spend(tower.nextStats().cost())) return false;
        tower.upgrade();
        return true;
    }

    /**
     * Vend une tour : elle disparaît avec ses gardes et rend une partie de l'or.
     *
     * @param spot rang de l'emplacement
     * @return vrai si une tour a été vendue
     */
    public boolean sell(int spot) {
        Tower tower = towers[spot];
        if (tower == null || isOver()) return false;
        gold += tower.refund();
        tower.sold = true;
        towers[spot] = null;
        for (Guard guard : tower.guards) {
            if (guard == null) continue;
            guard.engage(null);
            guard.gone = true;
        }
        guards.removeIf(Fighter::isGone);
        return true;
    }

    /**
     * Déplace le point de ralliement des gardes d'un poste. Un point hors du chemin est ramené dessus.
     *
     * @param spot rang de l'emplacement
     * @param x    abscisse voulue
     * @param y    ordonnée voulue
     * @return faux, sans rien changer, si ce n'est pas un poste de garde ou si le point est hors de portée
     */
    public boolean rally(int spot, float x, float y) {
        Tower post = towers[spot];
        if (post == null || post.stats().guard() == null) return false;
        toPath(x, y);
        float range = post.stats().range();
        if (scratch.dst2(post.position().x(), post.position().y()) > range * range) return false;
        post.rally.set(scratch);
        for (Guard guard : post.guards) {
            if (guard != null) TowerTurn.assignHome(post, guard);
        }
        return true;
    }

    /**
     * Lance la vague suivante sans attendre.
     *
     * @return faux s'il n'en reste aucune ou si la partie est finie
     */
    public boolean launchWave() {
        if (isOver() || !schedule.launchNext()) return false;
        phase = Phase.FIGHTING;
        return true;
    }

    /**
     * Débite l'or de la partie si elle n'est pas finie et si le solde suffit.
     *
     * @param amount montant
     * @return vrai si le montant a été débité
     */
    private boolean spend(int amount) {
        if (isOver() || gold < amount) return false;
        gold -= amount;
        return true;
    }

    /**
     * Donne les étoiles gagnées : 3 si presque aucune vie n'est perdue, 2 s'il en reste la moitié, sinon 1.
     *
     * @return de 1 à 3 après une victoire, 0 sinon
     */
    public int stars() {
        if (phase != Phase.WON) return 0;
        float left = lives / (float) map.rules().lives();
        if (left >= 0.9f) return 3;
        return left >= 0.5f ? 2 : 1;
    }

    /**
     * Indique si la partie est finie.
     *
     * @return vrai après une victoire ou une défaite
     */
    public boolean isOver() {
        return phase == Phase.WON || phase == Phase.LOST;
    }

    /**
     * Donne l'état de la partie.
     *
     * @return l'état
     */
    public Phase phase() {
        return phase;
    }

    /**
     * Donne l'or de la partie.
     *
     * @return l'or
     */
    public int gold() {
        return gold;
    }

    /**
     * Donne les vies restantes.
     *
     * @return les vies
     */
    public int lives() {
        return lives;
    }

    /**
     * Donne le nombre de vagues lancées.
     *
     * @return le nombre
     */
    public int wavesLaunched() {
        return schedule.launched();
    }

    /**
     * Indique s'il reste une vague à lancer.
     *
     * @return vrai s'il en reste
     */
    public boolean hasNextWave() {
        return schedule.hasNext();
    }

    /**
     * Donne le temps avant la prochaine vague.
     *
     * @return les secondes, ou -1 si aucun compte à rebours ne tourne
     */
    public float waveCountdown() {
        return schedule.countdown();
    }

    /**
     * Donne la tour d'un emplacement.
     *
     * @param spot rang de l'emplacement
     * @return la tour, ou {@code null} s'il est libre
     */
    public Tower tower(int spot) {
        return towers[spot];
    }

    /**
     * Donne les statistiques des tours et des monstres.
     *
     * @return le catalogue
     */
    public Catalog catalog() {
        return catalog;
    }

    /**
     * Donne le trajet des monstres.
     *
     * @return le trajet
     */
    public Route route() {
        return route;
    }

    /**
     * Donne les monstres présents, corps compris.
     *
     * @return les monstres, en lecture seule
     */
    public List<Monster> monsters() {
        return Collections.unmodifiableList(monsters);
    }

    /**
     * Donne le héros du joueur.
     *
     * @return le héros, mort ou vif, ou {@code null} si aucun n'a été choisi
     */
    public Hero hero() {
        return hero;
    }

    /**
     * Donne les gardes présents, corps compris.
     *
     * @return les gardes, en lecture seule
     */
    public List<Guard> guards() {
        return Collections.unmodifiableList(guards);
    }
}
