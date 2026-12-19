package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;

/**
 * Comportement d'un garde à chaque pas.
 * <p>
 * Un garde n'affronte qu'un monstre ; un monstre peut en affronter plusieurs. Dès qu'un monstre que
 * personne n'affronte passe à portée, un garde en surnombre quitte son combat pour l'attaquer, jusqu'à
 * ce que tous soient en un contre un.
 */
final class GuardTurn {
    /** Demi-largeur d'un garde. */
    private static final float RADIUS = 10f;
    /** Marge au-delà du rayon de détection avant d'abandonner une poursuite, pour ne pas hésiter à la limite. */
    private static final float LEASH = 25f;
    /** Distance à la place de combat en dessous de laquelle le garde peut frapper. */
    private static final float CONTACT = 5f;
    /** Décalage vertical des gardes autour d'un même monstre, par place. */
    private static final float[] SPREAD = {0f, 11f, -11f};

    /** Partie en cours. */
    private final Battle battle;

    /**
     * Crée le comportement des gardes d'une partie.
     *
     * @param battle partie en cours
     */
    GuardTurn(Battle battle) {
        this.battle = battle;
    }

    /**
     * Fait agir un garde en vie.
     *
     * @param guard garde
     * @param delta temps écoulé, en secondes
     */
    void update(Guard guard, float delta) {
        guard.moving = false;
        chooseTarget(guard);
        Monster target = guard.target();
        if (target == null) walkTowards(guard, guard.home.x, guard.home.y, delta);
        else approach(guard, target, delta);
        if (guard.attack.advance(delta, guard.inContact) && guard.inContact) {
            GuardStats stats = guard.stats();
            battle.hit(target, DamageType.PHYSICAL, stats.damage(), stats.penetration());
        }
        guard.rest(delta);
    }

    /**
     * Garde, change ou abandonne la cible du garde.
     *
     * @param guard garde
     */
    private void chooseTarget(Guard guard) {
        Monster current = guard.target();
        if (current != null && !isWithin(guard, current, guard.stats().aggroRadius() + LEASH)) {
            guard.engage(null);
            current = null;
        }
        if (current != null && current.opponents.size() == 1) return;
        Monster best = leastOpposed(guard);
        if (best == null) return;
        // Un garde déjà au combat ne change que pour un monstre que personne n'affronte.
        if (current == null || best.opponents.isEmpty()) guard.engage(best);
    }

    /**
     * Cherche le monstre à portée affronté par le moins de gardes, le plus proche à égalité.
     *
     * @param guard garde
     * @return le monstre, ou {@code null} s'il n'y en a pas
     */
    private Monster leastOpposed(Guard guard) {
        Monster best = null;
        for (Monster monster : battle.monsters()) {
            if (monster.stats().flying() || !isWithin(guard, monster, guard.stats().aggroRadius())) continue;
            if (best == null || isBetter(guard, monster, best)) best = monster;
        }
        return best;
    }

    /**
     * Compare deux cibles possibles.
     *
     * @param guard garde
     * @param a     première cible
     * @param b     seconde cible
     * @return vrai si la première est préférable
     */
    private static boolean isBetter(Guard guard, Monster a, Monster b) {
        int difference = a.opponents.size() - b.opponents.size();
        if (difference != 0) return difference < 0;
        return guard.position.dst2(a.position) < guard.position.dst2(b.position);
    }

    /**
     * Indique si un monstre vivant est dans la zone surveillée par le garde.
     *
     * @param guard    garde
     * @param monster  monstre
     * @param distance rayon de la zone
     * @return vrai s'il est à portée
     */
    private static boolean isWithin(Guard guard, Monster monster, float distance) {
        return monster.isAlive() && !monster.isGone() && guard.watch.dst2(monster.position) <= distance * distance;
    }

    /**
     * Rejoint la place de combat, à côté du monstre, et note si le contact est établi.
     *
     * @param guard  garde
     * @param target monstre visé
     * @param delta  temps écoulé, en secondes
     */
    private static void approach(Guard guard, Monster target, float delta) {
        float side = guard.x() < target.x() ? -1f : 1f;
        float x = target.x() + side * (RADIUS + target.stats().radius());
        float y = target.y() + SPREAD[guard.slot % SPREAD.length];
        walkTowards(guard, x, y, delta);
        guard.inContact = guard.position.dst2(x, y) <= CONTACT * CONTACT;
        if (guard.inContact) guard.face(target.x());
    }

    /**
     * Marche vers un point sans le dépasser.
     *
     * @param guard garde
     * @param x     abscisse du point
     * @param y     ordonnée du point
     * @param delta temps écoulé, en secondes
     */
    private static void walkTowards(Guard guard, float x, float y, float delta) {
        float step = guard.stats().moveSpeed() * delta;
        float distance = Vector2.dst(guard.x(), guard.y(), x, y);
        float part = distance <= step ? 1f : step / distance;
        guard.walkTo(guard.x() + (x - guard.x()) * part, guard.y() + (y - guard.y()) * part);
    }
}
