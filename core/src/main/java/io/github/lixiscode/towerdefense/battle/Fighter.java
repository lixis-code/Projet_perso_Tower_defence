package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;

/** Ce que les monstres, les gardes et les héros ont en commun : position, points de vie, cadence et état pour l'affichage. */
public abstract class Fighter {
    /** Secondes pendant lesquelles un corps reste au sol avant de disparaître. */
    public static final float CORPSE_TIME = 1.6f;

    /** Position des pieds. */
    final Vector2 position = new Vector2();
    /** Cadence des coups. */
    final AttackCycle attack;
    /** Points de vie restants, jamais négatifs. */
    private float health;
    /** Vrai si le combattant regarde vers la gauche. */
    boolean facingLeft;
    /** Vrai si le combattant a avancé pendant le dernier pas. */
    boolean moving;
    /** Distance marchée depuis l'apparition, pour caler l'animation. */
    float walked;
    /** Secondes écoulées depuis la mort. */
    float deathAge;
    /** Vrai quand le combattant a quitté la partie et ne doit plus être affiché. */
    boolean gone;

    /**
     * Crée un combattant en pleine forme.
     *
     * @param health      points de vie
     * @param attackSpeed coups par seconde
     */
    Fighter(float health, float attackSpeed) {
        this.health = health;
        this.attack = new AttackCycle(attackSpeed);
    }

    /**
     * Donne les points de vie maximaux.
     *
     * @return le maximum
     */
    public abstract float maxHealth();

    /**
     * Donne la durabilité actuelle, qui réduit tous les dégâts sauf les dégâts bruts.
     *
     * @return la durabilité, en pour cent
     */
    public abstract float durability();

    /**
     * Donne la hauteur du corps.
     *
     * @return la hauteur, en unités
     */
    public abstract float height();

    /**
     * Donne l'avance par image de marche.
     *
     * @return l'avance, en unités
     */
    public abstract float stride();

    /**
     * Retire des points de vie. Sans effet sur un mort : un combattant ne meurt qu'une fois.
     *
     * @param amount dégâts déjà réduits par les protections
     * @return vrai si ce coup l'a tué
     */
    boolean hurt(float amount) {
        if (!isAlive()) return false;
        health = Math.max(0f, health - amount);
        return health == 0f;
    }

    /**
     * Rend des points de vie, sans dépasser le maximum. Sans effet sur un mort.
     *
     * @param amount points rendus
     */
    void heal(float amount) {
        if (isAlive()) health = Math.min(maxHealth(), health + amount);
    }

    /**
     * Fixe la part de vie, quand le maximum change.
     *
     * @param ratio part de vie à garder, de 0 à 1
     */
    void setHealthRatio(float ratio) {
        health = maxHealth() * ratio;
    }

    /**
     * Regarde vers une abscisse.
     *
     * @param x abscisse à regarder
     */
    void face(float x) {
        if (x != position.x) facingLeft = x < position.x;
    }

    /**
     * Déplace le combattant et note la distance pour l'animation.
     *
     * @param x nouvelle abscisse
     * @param y nouvelle ordonnée
     */
    void walkTo(float x, float y) {
        float length = position.dst(x, y);
        if (length == 0) return;
        face(x);
        walked += length;
        moving = true;
        position.set(x, y);
    }

    /**
     * Indique si le combattant est en vie.
     *
     * @return vrai s'il lui reste des points de vie
     */
    public boolean isAlive() {
        return health > 0f;
    }

    /**
     * Donne les points de vie restants.
     *
     * @return les points de vie, 0 pour un mort
     */
    public float health() {
        return health;
    }

    /**
     * Donne la part de vie restante.
     *
     * @return de 0 à 1
     */
    public float healthRatio() {
        return health / maxHealth();
    }

    /**
     * Donne l'abscisse des pieds.
     *
     * @return l'abscisse
     */
    public float x() {
        return position.x;
    }

    /**
     * Donne l'ordonnée des pieds.
     *
     * @return l'ordonnée
     */
    public float y() {
        return position.y;
    }

    /**
     * Donne la cadence des coups, dont l'avancement pilote l'animation.
     *
     * @return la cadence
     */
    public AttackCycle attack() {
        return attack;
    }

    /**
     * Indique le sens du regard.
     *
     * @return vrai si le combattant regarde vers la gauche
     */
    public boolean facesLeft() {
        return facingLeft;
    }

    /**
     * Indique si le combattant marche.
     *
     * @return vrai s'il a avancé pendant le dernier pas
     */
    public boolean isMoving() {
        return moving;
    }

    /**
     * Donne la distance marchée.
     *
     * @return la distance, en unités
     */
    public float walked() {
        return walked;
    }

    /**
     * Donne le temps écoulé depuis la mort.
     *
     * @return les secondes, 0 tant que le combattant est en vie
     */
    public float deathAge() {
        return deathAge;
    }

    /**
     * Indique si le combattant a quitté la partie.
     *
     * @return vrai s'il ne doit plus être affiché
     */
    public boolean isGone() {
        return gone;
    }
}
