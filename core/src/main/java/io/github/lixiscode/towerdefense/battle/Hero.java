package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;

/** Héros en jeu : un défenseur que le joueur déplace, avec une compétence et une capacité ultime. */
public final class Hero extends Defender {
    /** Description du héros. */
    private final HeroStats model;
    /** Endroit où il apparaît et revient. */
    private final Vector2 start = new Vector2();
    /** Vrai tant qu'il rejoint l'endroit demandé : il ignore les monstres en chemin. */
    boolean marching;
    /** Pouvoir en cours. */
    private HeroAction action = HeroAction.NONE;
    /** Secondes depuis le début du pouvoir en cours. */
    private float actionAge;
    /** Secondes avant de pouvoir réutiliser la compétence. */
    private float cooldownLeft;
    /** Points de vie enlevés depuis la dernière capacité ultime. */
    private float charge;
    /** Départ du bond. */
    final Vector2 leapFrom = new Vector2();
    /** Arrivée du bond. */
    final Vector2 leapTo = new Vector2();
    /** Monstre visé par le bond, ou {@code null}. */
    Monster prey;
    /** Vrai si le coup du bond a porté. */
    boolean struck;
    /** Secondes avant la prochaine blessure de la rotation. */
    float spinTimer;

    /**
     * Crée un héros.
     *
     * @param model description
     * @param x     abscisse de départ
     * @param y     ordonnée de départ
     */
    Hero(HeroStats model, float x, float y) {
        super(model.unit(), 0);
        this.model = model;
        start.set(x, y);
        home.set(start);
        watch.set(start);
        returnToStart();
    }

    /** Remet le héros à son point de départ, tourné vers l'arrivée des monstres. */
    private void returnToStart() {
        position.set(start);
        marching = false;
        facingLeft = true;
    }

    /** Fait revenir le héros mort, en pleine forme ; il repart ensuite vers la place choisie par le joueur. */
    void revive() {
        deathAge = 0f;
        setHealthRatio(1f);
        returnToStart();
    }

    /**
     * Envoie le héros quelque part.
     *
     * @param x abscisse
     * @param y ordonnée
     */
    void sendTo(float x, float y) {
        home.set(x, y);
        watch.set(x, y);
        marching = true;
    }

    /**
     * Commence un pouvoir et remet sa recharge à zéro.
     *
     * @param next pouvoir
     */
    void begin(HeroAction next) {
        action = next;
        actionAge = 0f;
        if (next == HeroAction.SKILL) cooldownLeft = model.skill().cooldown();
        if (next == HeroAction.ULTIMATE) charge = 0f;
    }

    /** Termine le pouvoir en cours. */
    void endAction() {
        action = HeroAction.NONE;
        prey = null;
    }

    /**
     * Fait passer le temps sur la recharge, la protection et le pouvoir en cours.
     *
     * @param delta temps écoulé, en secondes
     */
    void passTime(float delta) {
        cooldownLeft = Math.max(0f, cooldownLeft - delta);
        actionAge += delta;
        updateProtection(delta);
    }

    /** Charge la capacité ultime, sauf avec les dégâts de cette capacité elle-même. */
    @Override
    void dealt(float amount) {
        if (action != HeroAction.ULTIMATE) charge = Math.min(model.ultimate().charge(), charge + amount);
    }

    /**
     * Donne la description du héros.
     *
     * @return la description
     */
    public HeroStats model() {
        return model;
    }

    /**
     * Donne le pouvoir en cours.
     *
     * @return le pouvoir, ou {@link HeroAction#NONE}
     */
    public HeroAction action() {
        return action;
    }

    /**
     * Donne l'avancement du bond et du coup vertical.
     *
     * @return de 0 à 1
     */
    public float skillProgress() {
        return actionAge / HeroTurn.SKILL_TIME;
    }

    /**
     * Donne le temps écoulé depuis le début du pouvoir en cours.
     *
     * @return les secondes
     */
    float actionAge() {
        return actionAge;
    }

    /**
     * Donne le temps de recharge restant de la compétence.
     *
     * @return les secondes, 0 quand elle est prête
     */
    public float cooldownLeft() {
        return cooldownLeft;
    }

    /**
     * Donne la charge de la capacité ultime.
     *
     * @return de 0 à 1, 1 quand elle est prête
     */
    public float chargeRatio() {
        return charge / model.ultimate().charge();
    }

    /**
     * Donne le temps avant le retour du héros mort.
     *
     * @return les secondes, 0 s'il est en vie
     */
    public float respawnLeft() {
        return isAlive() ? 0f : Math.max(0f, model.respawn() - deathAge);
    }

    @Override
    public DefenderStats stats() {
        return model.unit();
    }

    @Override
    float radius() {
        return model.radius();
    }

    @Override
    public float height() {
        return model.height();
    }

    @Override
    public float stride() {
        return model.stride();
    }
}
