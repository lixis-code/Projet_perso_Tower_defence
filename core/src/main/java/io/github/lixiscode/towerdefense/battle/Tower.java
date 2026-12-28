package io.github.lixiscode.towerdefense.battle;

import com.badlogic.gdx.math.Vector2;
import io.github.lixiscode.towerdefense.level.Point;

/** Tour construite sur un emplacement. */
public final class Tower {
    /** Nombre maximal de gardes d'un poste. */
    static final int MAX_GUARDS = 3;
    /** Part de l'or investi rendue à la vente, en pour cent. */
    private static final int REFUND_PERCENT = 70;

    /** Description de son type. */
    private final TowerModel model;
    /** Pied de la tour, au centre de l'emplacement. */
    private final Point position;
    /** Niveau actuel, à partir de 1. */
    private int level = 1;
    /** Or dépensé en construction et en améliorations. */
    private int invested;
    /** Cadence de tir ; sans usage pour un poste de garde. */
    final AttackCycle attack;
    /** Gardes en vie, par place ; {@code null} si la place attend un remplaçant. */
    final Guard[] guards = new Guard[MAX_GUARDS];
    /** Secondes avant le retour d'un garde, par place. */
    final float[] respawn = new float[MAX_GUARDS];
    /** Point de ralliement des gardes. */
    final Vector2 rally = new Vector2();
    /** Vrai si les tireurs regardent vers la gauche. */
    boolean facingLeft;
    /** Vrai quand la tour a été vendue et ne doit plus être affichée. */
    boolean sold;

    /**
     * Construit une tour de niveau 1.
     *
     * @param model    description du type
     * @param position centre de l'emplacement
     */
    Tower(TowerModel model, Point position) {
        this.model = model;
        this.position = position;
        this.invested = stats().cost();
        this.attack = new AttackCycle(stats().attackSpeed());
    }

    /** Passe au niveau suivant ; les gardes déjà déployés en profitent tout de suite. */
    void upgrade() {
        TowerStats next = nextStats();
        if (next == null) throw new IllegalStateException("Tour déjà au niveau maximal");
        level++;
        invested += next.cost();
        attack.setSpeed(next.attackSpeed());
        for (Guard guard : guards) {
            if (guard != null) guard.upgrade(next.guard().unit(), level);
        }
    }

    /**
     * Donne l'or rendu à la vente : 70 % de l'or dépensé, arrondi en dessous.
     *
     * @return l'or rendu
     */
    public int refund() {
        return (int) ((long) invested * REFUND_PERCENT / 100);
    }

    /**
     * Donne les statistiques du niveau actuel.
     *
     * @return les statistiques
     */
    public TowerStats stats() {
        return model.levels().get(level - 1);
    }

    /**
     * Donne les statistiques du niveau suivant.
     *
     * @return les statistiques, ou {@code null} au niveau maximal
     */
    public TowerStats nextStats() {
        return level < model.levels().size() ? model.levels().get(level) : null;
    }

    /**
     * Donne la description du type de tour.
     *
     * @return la description
     */
    public TowerModel model() {
        return model;
    }

    /**
     * Donne le pied de la tour.
     *
     * @return la position
     */
    public Point position() {
        return position;
    }

    /**
     * Donne le niveau actuel.
     *
     * @return le niveau, à partir de 1
     */
    public int level() {
        return level;
    }

    /**
     * Donne la cadence de tir, dont l'avancement pilote l'animation.
     *
     * @return la cadence
     */
    public AttackCycle attack() {
        return attack;
    }

    /**
     * Indique le sens du regard des tireurs.
     *
     * @return vrai s'ils regardent vers la gauche
     */
    public boolean facesLeft() {
        return facingLeft;
    }

    /**
     * Indique si la tour a été vendue.
     *
     * @return vrai si elle ne doit plus être affichée
     */
    public boolean isSold() {
        return sold;
    }
}
