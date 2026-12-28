package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;

/**
 * Combat ordinaire d'un garde ou d'un héros à chaque pas.
 * <p>
 * Un garde n'affronte qu'un monstre ; un monstre peut en affronter plusieurs. Dès qu'un monstre que
 * personne n'affronte passe à portée, un garde en surnombre quitte son combat pour l'attaquer, jusqu'à
 * ce que tous soient en un contre un.
 */
final class DefenderTurn {
    /** Marge au-delà du rayon de détection avant d'abandonner une poursuite, pour ne pas hésiter à la limite. */
    private static final float LEASH = 25f;
    /** Distance à la place de combat en dessous de laquelle le garde peut frapper. */
    private static final float CONTACT = 5f;
    /** Décalage vertical des gardes autour d'un même monstre, par place. */
    private static final float[] SPREAD = {0f, 11f, -11f};

    /** Partie en cours. */
    private final Battle battle;

    /**
     * Crée le combat des défenseurs d'une partie.
     *
     * @param battle partie en cours
     */
    DefenderTurn(Battle battle) {
        this.battle = battle;
    }

    /**
     * Fait agir un défenseur en vie.
     *
     * @param defender garde ou héros
     * @param delta temps écoulé, en secondes
     * @param canStrike vrai s'il peut donner des coups ; sinon il retient seulement sa cible
     */
    void update(Defender defender, float delta, boolean canStrike) {
        defender.moving = false;
        chooseTarget(defender);
        Monster target = defender.target();
        if (target == null) walkTowards(defender, defender.home.x, defender.home.y, delta);
        else approach(defender, target, delta);
        if (defender.attack.advance(delta, canStrike && defender.inContact) && canStrike && defender.inContact) {
            DefenderStats stats = defender.stats();
            defender.dealt(battle.hit(target, DamageType.PHYSICAL, stats.damage(), stats.penetration()));
        }
        defender.rest(delta);
    }

    /**
     * Garde, change ou abandonne la cible du garde.
     *
     * @param defender garde ou héros
     */
    private void chooseTarget(Defender defender) {
        Monster current = defender.target();
        if (current != null && !isWithin(defender, current, defender.stats().aggroRadius() + LEASH)) {
            defender.engage(null);
            current = null;
        }
        if (current != null && current.opponents.size() == 1) return;
        Monster best = leastOpposed(defender);
        if (best == null) return;
        // Un garde déjà au combat ne change que pour un monstre que personne n'affronte.
        if (current == null || best.opponents.isEmpty()) defender.engage(best);
    }

    /**
     * Cherche le monstre à portée affronté par le moins de gardes, le plus proche à égalité.
     *
     * @param defender garde ou héros
     * @return le monstre, ou {@code null} s'il n'y en a pas
     */
    private Monster leastOpposed(Defender defender) {
        Monster best = null;
        for (Monster monster : battle.monsters()) {
            if (monster.stats().flying() || !isWithin(defender, monster, defender.stats().aggroRadius())) continue;
            if (best == null || isBetter(defender, monster, best)) best = monster;
        }
        return best;
    }

    /**
     * Compare deux cibles possibles.
     *
     * @param defender garde ou héros
     * @param a première cible
     * @param b seconde cible
     * @return vrai si la première est préférable
     */
    private static boolean isBetter(Defender defender, Monster a, Monster b) {
        int difference = a.opponents.size() - b.opponents.size();
        if (difference != 0) return difference < 0;
        return defender.position.dst2(a.position) < defender.position.dst2(b.position);
    }

    /**
     * Indique si un monstre vivant est dans la zone surveillée par le garde.
     *
     * @param defender garde ou héros
     * @param monster monstre
     * @param distance rayon de la zone
     * @return vrai s'il est à portée
     */
    private static boolean isWithin(Defender defender, Monster monster, float distance) {
        return monster.isWithin(defender.watch, distance);
    }

    /**
     * Rejoint la place de combat, à côté du monstre, et note si le contact est établi.
     *
     * @param defender garde ou héros
     * @param target monstre visé
     * @param delta temps écoulé, en secondes
     */
    private static void approach(Defender defender, Monster target, float delta) {
        float side = defender.x() < target.x() ? -1f : 1f;
        float x = target.x() + side * (defender.radius() + target.stats().radius());
        float y = target.y() + SPREAD[defender.slot % SPREAD.length];
        walkTowards(defender, x, y, delta);
        defender.inContact = defender.position.dst2(x, y) <= CONTACT * CONTACT;
        if (defender.inContact) defender.face(target.x());
    }

    /**
     * Marche vers un point sans le dépasser.
     *
     * @param defender garde ou héros
     * @param x abscisse du point
     * @param y ordonnée du point
     * @param delta temps écoulé, en secondes
     */
    static void walkTowards(Defender defender, float x, float y, float delta) {
        float step = defender.stats().moveSpeed() * delta;
        float distance = Vector2.dst(defender.x(), defender.y(), x, y);
        float part = distance <= step ? 1f : step / distance;
        defender.walkTo(defender.x() + (x - defender.x()) * part, defender.y() + (y - defender.y()) * part);
    }
}
