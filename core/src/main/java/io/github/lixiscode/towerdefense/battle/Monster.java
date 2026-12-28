package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

/** Monstre en jeu : avance sur le trajet et se bat contre les défenseurs qui l'arrêtent. */
public final class Monster extends Fighter {
    /** Statistiques de son type. */
    private final MonsterStats stats;
    /** Écart sur le côté du chemin, pour que les monstres ne se superposent pas. */
    final float lane;
    /** Distance parcourue sur le trajet. */
    float distance;
    /** Gardes et héros qui l'ont pris pour cible ; un monstre peut en affronter plusieurs. */
    final List<Defender> opponents = new ArrayList<>();
    /** Affaiblissement en cours, ou {@code null}. */
    private Weakness weakness;
    /** Secondes d'affaiblissement restantes. */
    private float weaknessLeft;

    /**
     * Fait apparaître un monstre à l'entrée du trajet.
     *
     * @param stats statistiques du type
     * @param lane  écart sur le côté du chemin
     */
    Monster(MonsterStats stats, float lane) {
        super(stats.health(), stats.attackSpeed());
        this.stats = stats;
        this.lane = lane;
    }

    /**
     * Pose un affaiblissement. Il remplace l'actuel sauf si celui-ci est plus fort ; à force égale, la durée repart.
     *
     * @param next affaiblissement à poser
     */
    void weaken(Weakness next) {
        if (weakness != null && weakness.slow() > next.slow()) return;
        weakness = next;
        weaknessLeft = next.duration();
    }

    /**
     * Fait passer le temps sur l'affaiblissement.
     *
     * @param delta temps écoulé, en secondes
     */
    void updateWeakness(float delta) {
        if (weakness == null) return;
        weaknessLeft -= delta;
        if (weaknessLeft <= 0) weakness = null;
    }

    /**
     * Donne la protection contre un type de dégât, affaiblissement compris.
     *
     * @param type type de dégât
     * @return les points de protection, éventuellement négatifs
     */
    public float protection(DamageType type) {
        boolean physical = type == DamageType.PHYSICAL;
        float base = physical ? stats.armor() : stats.resistance();
        if (weakness == null) return base;
        return base - (physical ? weakness.armor() : weakness.resistance());
    }

    /**
     * Donne la vitesse actuelle, affaiblissement compris.
     *
     * @return la vitesse, en unités par seconde
     */
    public float speed() {
        return weakness == null ? stats.moveSpeed() : stats.moveSpeed() * (1f - weakness.slow() / 100f);
    }

    /** Libère les défenseurs qui le visaient, à sa mort ou à sa fuite. */
    void releaseOpponents() {
        for (Defender defender : new ArrayList<>(opponents)) defender.engage(null);
    }

    /**
     * Indique si le monstre peut être touché autour d'un point.
     *
     * @param center centre
     * @param radius rayon
     * @return vrai s'il est en vie, sur la carte et dans le rayon
     */
    boolean isWithin(Vector2 center, float radius) {
        return isAlive() && !gone && center.dst2(position) <= radius * radius;
    }

    /**
     * Donne les statistiques du type.
     *
     * @return les statistiques
     */
    public MonsterStats stats() {
        return stats;
    }

    /**
     * Indique si le monstre est affaibli.
     *
     * @return vrai s'il subit un affaiblissement
     */
    public boolean isWeakened() {
        return weakness != null;
    }

    /**
     * Donne l'affaiblissement en cours.
     *
     * @return l'affaiblissement, ou {@code null}
     */
    public Weakness weakness() {
        return weakness;
    }

    /**
     * Donne la durée restante de l'affaiblissement.
     *
     * @return les secondes, sans objet si le monstre n'est pas affaibli
     */
    public float weaknessLeft() {
        return weaknessLeft;
    }

    @Override
    public float maxHealth() {
        return stats.health();
    }

    @Override
    public float durability() {
        return stats.durability();
    }

    @Override
    public float height() {
        return stats.height();
    }

    @Override
    public float stride() {
        return stats.stride();
    }
}
