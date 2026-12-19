package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;

/**
 * Projectile en vol. Une flèche ou un sort suit sa cible ; un boulet tombe là où elle devait se trouver.
 * Il arrive toujours à l'heure prévue, quelle que soit la vitesse du jeu.
 */
public final class Projectile {
    /** Durée minimale d'un vol, en secondes. */
    private static final float MIN_FLIGHT = 0.05f;

    /** Tour qui a tiré, pour l'apparence. */
    private final TowerType source;
    /** Attaque portée à l'arrivée. */
    final Attack attack;
    /** Cible suivie, ou {@code null} pour un boulet. */
    final Monster target;
    /** Point de départ. */
    private final Vector2 from = new Vector2();
    /** Point d'arrivée, mis à jour tant que la cible vit. */
    final Vector2 to = new Vector2();
    /** Durée du vol, en secondes. */
    private final float duration;
    /** Secondes de vol écoulées. */
    private float elapsed;

    /**
     * Lance un projectile.
     *
     * @param source tour qui tire
     * @param attack attaque portée
     * @param from   point de départ
     * @param to     point d'arrivée prévu
     * @param target cible à suivre, ou {@code null}
     */
    Projectile(TowerType source, Attack attack, Vector2 from, Vector2 to, Monster target) {
        this.source = source;
        this.attack = attack;
        this.target = target;
        this.from.set(from);
        this.to.set(to);
        this.duration = Math.max(MIN_FLIGHT, from.dst(to) / attack.projectileSpeed());
    }

    /**
     * Fait avancer le projectile.
     *
     * @param delta temps écoulé, en secondes
     */
    void update(float delta) {
        elapsed += delta;
        if (target != null && target.isAlive() && !target.isGone()) {
            to.set(target.x(), target.y() + target.height() / 2f);
        }
    }

    /**
     * Indique si le projectile est arrivé.
     *
     * @return vrai à la fin du vol
     */
    public boolean hasLanded() {
        return elapsed >= duration;
    }

    /**
     * Donne l'abscisse actuelle.
     *
     * @return l'abscisse
     */
    public float x() {
        return from.x + (to.x - from.x) * progress();
    }

    /**
     * Donne l'ordonnée actuelle, courbe comprise.
     *
     * @return l'ordonnée
     */
    public float y() {
        float t = progress();
        return from.y + (to.y - from.y) * t + attack.arc() * 4f * t * (1f - t);
    }

    /**
     * Donne la direction du vol.
     *
     * @return l'angle en degrés, 0 vers la droite
     */
    public float angle() {
        float climb = to.y - from.y + attack.arc() * 4f * (1f - 2f * progress());
        return (float) Math.toDegrees(Math.atan2(climb, to.x - from.x));
    }

    /**
     * Donne la tour qui a tiré.
     *
     * @return le type de tour
     */
    public TowerType source() {
        return source;
    }

    /**
     * Donne l'avancement du vol.
     *
     * @return de 0 à 1
     */
    private float progress() {
        return Math.min(1f, elapsed / duration);
    }
}
