package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;

/** Garde déployé par un poste : tient sa place, attaque un seul monstre à la fois et se soigne hors combat. */
public final class Guard extends Fighter {
    /** Hauteur du corps. */
    private static final float HEIGHT = 34f;
    /** Avance par image de marche, voir {@code art/ANCRAGES.md}. */
    private static final float STRIDE = 3f;
    /** Secondes hors combat avant que les points de vie remontent. */
    private static final float REST_DELAY = 1f;

    /** Place du garde dans son poste, de 0 au nombre de gardes moins un. */
    final int slot;
    /** Endroit où le garde attend. */
    final Vector2 home = new Vector2();
    /** Centre de la zone surveillée, commun aux gardes du poste pour qu'ils voient les mêmes monstres. */
    final Vector2 watch = new Vector2();
    /** Statistiques, qui suivent le niveau du poste. */
    private GuardStats stats;
    /** Niveau du poste, pour l'apparence. */
    private int level;
    /** Monstre visé, ou {@code null}. */
    private Monster target;
    /** Vrai si le garde est au contact de sa cible. */
    boolean inContact;
    /** Secondes depuis la dernière action de combat. */
    private float sinceCombat;

    /**
     * Crée un garde.
     *
     * @param stats statistiques
     * @param level niveau du poste, à partir de 1
     * @param slot  place dans le poste
     */
    Guard(GuardStats stats, int level, int slot) {
        super(stats.health(), stats.attackSpeed());
        this.stats = stats;
        this.level = level;
        this.slot = slot;
    }

    /**
     * Passe au niveau du poste amélioré, en gardant la même part de vie.
     *
     * @param next      nouvelles statistiques
     * @param nextLevel nouveau niveau
     */
    void upgrade(GuardStats next, int nextLevel) {
        float ratio = healthRatio();
        stats = next;
        level = nextLevel;
        attack.setSpeed(next.attackSpeed());
        setHealthRatio(ratio);
    }

    /**
     * Change de cible et tient à jour la liste d'adversaires des monstres concernés.
     *
     * @param next nouvelle cible, ou {@code null} pour quitter le combat
     */
    void engage(Monster next) {
        if (target == next) return;
        if (target != null) target.opponents.remove(this);
        target = next;
        inContact = false;
        if (next != null) next.opponents.add(this);
    }

    /**
     * Compte le temps hors combat et soigne le garde après {@value #REST_DELAY} seconde.
     *
     * @param delta temps écoulé, en secondes
     */
    void rest(float delta) {
        sinceCombat = inContact ? 0f : sinceCombat + delta;
        if (sinceCombat >= REST_DELAY) heal(stats.regeneration() * delta);
    }

    @Override
    boolean hurt(float amount) {
        sinceCombat = 0f;
        return super.hurt(amount);
    }

    /**
     * Donne le monstre visé.
     *
     * @return la cible, ou {@code null}
     */
    public Monster target() {
        return target;
    }

    /**
     * Donne les statistiques actuelles.
     *
     * @return les statistiques
     */
    public GuardStats stats() {
        return stats;
    }

    /**
     * Donne le niveau du poste, qui fixe l'apparence.
     *
     * @return le niveau, à partir de 1
     */
    public int level() {
        return level;
    }

    @Override
    public float maxHealth() {
        return stats.health();
    }

    @Override
    public float height() {
        return HEIGHT;
    }

    @Override
    public float stride() {
        return STRIDE;
    }
}
