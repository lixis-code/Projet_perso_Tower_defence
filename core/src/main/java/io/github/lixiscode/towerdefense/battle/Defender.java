package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;

/** Garde ou héros : tient une place, attaque un seul monstre à la fois et se soigne hors combat. */
public abstract class Defender extends Fighter {
    /** Secondes hors combat avant que les points de vie remontent. */
    private static final float REST_DELAY = 1f;

    /** Rang dans son groupe, qui décale les défenseurs autour d'un même monstre. */
    final int slot;
    /** Endroit où il attend. */
    final Vector2 home = new Vector2();
    /** Centre de la zone surveillée, commun aux gardes d'un poste pour qu'ils voient les mêmes monstres. */
    final Vector2 watch = new Vector2();
    /** Monstre visé, ou {@code null}. */
    private Monster target;
    /** Vrai s'il est au contact de sa cible. */
    boolean inContact;
    /** Secondes depuis la dernière action de combat. */
    private float sinceCombat;
    /** Durabilité ajoutée pour un temps, en pour cent. */
    private float bonusDurability;
    /** Secondes de durabilité ajoutée restantes. */
    private float bonusLeft;

    /**
     * Crée un défenseur en pleine forme.
     *
     * @param stats statistiques de départ
     * @param slot  rang dans son groupe
     */
    Defender(DefenderStats stats, int slot) {
        super(stats.health(), stats.attackSpeed());
        this.slot = slot;
    }

    /**
     * Donne les statistiques actuelles.
     *
     * @return les statistiques
     */
    public abstract DefenderStats stats();

    /**
     * Donne la demi-largeur du corps, pour le combat au contact.
     *
     * @return la demi-largeur, en unités
     */
    abstract float radius();

    /**
     * Prévient le défenseur des points de vie qu'il vient d'enlever. Par défaut, sans effet.
     *
     * @param amount points de vie perdus par les monstres
     */
    void dealt(float amount) {}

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
     * Compte le temps hors combat et soigne le défenseur après {@value #REST_DELAY} seconde.
     *
     * @param delta temps écoulé, en secondes
     */
    void rest(float delta) {
        sinceCombat = inContact ? 0f : sinceCombat + delta;
        if (sinceCombat >= REST_DELAY) heal(stats().regeneration() * delta);
    }

    /**
     * Ajoute de la durabilité pour un temps. Un bonus plus fort encore actif est gardé.
     *
     * @param percent  durabilité ajoutée
     * @param duration durée, en secondes
     */
    void protect(float percent, float duration) {
        if (isProtected() && bonusDurability > percent) return;
        bonusDurability = percent;
        bonusLeft = duration;
    }

    /**
     * Fait passer le temps sur la durabilité ajoutée.
     *
     * @param delta temps écoulé, en secondes
     */
    void updateProtection(float delta) {
        bonusLeft = Math.max(0f, bonusLeft - delta);
    }

    /**
     * Indique si une durabilité ajoutée est active.
     *
     * @return vrai tant qu'elle dure
     */
    public boolean isProtected() {
        return bonusLeft > 0;
    }

    /**
     * Donne la durabilité ajoutée.
     *
     * @return la durabilité, sans objet si aucune n'est active
     */
    public float bonusDurability() {
        return bonusDurability;
    }

    /**
     * Donne la durée restante de la durabilité ajoutée.
     *
     * @return les secondes, 0 si aucune n'est active
     */
    public float bonusLeft() {
        return bonusLeft;
    }

    @Override
    public float durability() {
        return stats().durability() + (isProtected() ? bonusDurability : 0f);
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

    @Override
    public float maxHealth() {
        return stats().health();
    }
}
