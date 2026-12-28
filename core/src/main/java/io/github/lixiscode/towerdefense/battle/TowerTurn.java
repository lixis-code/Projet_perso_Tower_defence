package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;
import io.github.lixiscode.towerdefense.level.Point;

/** Comportement d'une tour à chaque pas : tirer, ou remplacer ses gardes tombés. */
final class TowerTurn {
    /** Places des gardes autour du point de ralliement. */
    private static final Point[] FORMATION = {new Point(-17, -5), new Point(17, -5), new Point(0, 13)};

    /** Partie en cours. */
    private final Battle battle;
    /** Départ du projectile, réutilisé. */
    private final Vector2 from = new Vector2();
    /** Arrivée du projectile, réutilisée. */
    private final Vector2 to = new Vector2();

    /**
     * Crée le comportement des tours d'une partie.
     *
     * @param battle partie en cours
     */
    TowerTurn(Battle battle) {
        this.battle = battle;
    }

    /**
     * Fait agir une tour.
     *
     * @param tower tour
     * @param delta temps écoulé, en secondes
     */
    void update(Tower tower, float delta) {
        if (tower.stats().guard() != null) {
            replaceGuards(tower, delta);
            return;
        }
        Monster target = chooseTarget(tower);
        if (target != null) tower.facingLeft = target.x() < tower.position().x();
        if (tower.attack.advance(delta, target != null) && target != null) shoot(tower, target);
    }

    /**
     * Choisit le monstre à portée le plus avancé. Une tour qui affaiblit préfère un monstre qui ne l'est pas encore.
     *
     * @param tower tour
     * @return la cible, ou {@code null} si rien n'est à portée
     */
    private Monster chooseTarget(Tower tower) {
        Attack attack = tower.stats().attack();
        float range = tower.stats().range();
        Monster best = null;
        for (Monster monster : battle.monsters()) {
            if (!monster.isAlive() || (monster.stats().flying() && !attack.hitsFlying())) continue;
            if (monster.position.dst2(tower.position().x(), tower.position().y()) > range * range) continue;
            if (best == null || isBetter(attack, monster, best)) best = monster;
        }
        return best;
    }

    /**
     * Compare deux cibles possibles.
     *
     * @param attack attaque de la tour
     * @param a      première cible
     * @param b      seconde cible
     * @return vrai si la première est préférable
     */
    private static boolean isBetter(Attack attack, Monster a, Monster b) {
        if (attack.weakness() != null && a.isWeakened() != b.isWeakened()) return !a.isWeakened();
        return a.distance > b.distance;
    }

    /**
     * Tire un projectile par tireur de la tour.
     *
     * @param tower  tour
     * @param target cible
     */
    private void shoot(Tower tower, Monster target) {
        Attack attack = tower.stats().attack();
        Point launch = tower.model().launch();
        float launchX = tower.facingLeft ? -launch.x() : launch.x();
        for (Point shooter : tower.stats().crew()) {
            from.set(tower.position().x() + shooter.x() + launchX, tower.position().y() + shooter.y() + launch.y());
            boolean area = attack.splash() > 0;
            if (area) aimAhead(attack, target);
            else to.set(target.x(), target.y() + target.height() / 2f);
            battle.launch(new Projectile(tower.model().type(), attack, from, to, area ? null : target));
        }
    }

    /**
     * Vise l'endroit où la cible sera à l'arrivée du boulet.
     *
     * @param attack attaque de la tour
     * @param target cible
     */
    private void aimAhead(Attack attack, Monster target) {
        float flight = from.dst(target.position) / attack.projectileSpeed();
        float walked = target.isMoving() ? target.speed() * flight : 0f;
        battle.route().at(target.distance + walked, target.lane, to);
    }

    /**
     * Déploie les gardes manquants quand leur délai est écoulé. Le premier déploiement est immédiat.
     *
     * @param post  poste de garde
     * @param delta temps écoulé, en secondes
     */
    private void replaceGuards(Tower post, float delta) {
        for (int slot = 0; slot < post.stats().guard().count(); slot++) {
            Guard guard = post.guards[slot];
            if (guard != null && guard.isAlive()) continue;
            if (guard != null) {
                post.guards[slot] = null;
                post.respawn[slot] = 1f / post.stats().attackSpeed();
            }
            post.respawn[slot] -= delta;
            if (post.respawn[slot] > 0) continue;
            Guard recruit = new Guard(post.stats().guard().unit(), post.level(), slot);
            recruit.position.set(post.position().x(), post.position().y());
            post.guards[slot] = recruit;
            assignHome(post, recruit);
            battle.deploy(recruit);
        }
    }

    /**
     * Donne à un garde sa place autour du point de ralliement et la zone à surveiller.
     *
     * @param post  poste de garde
     * @param guard garde
     */
    static void assignHome(Tower post, Guard guard) {
        Point place = FORMATION[guard.slot];
        guard.watch.set(post.rally);
        guard.home.set(post.rally.x + place.x(), post.rally.y + place.y());
    }
}
