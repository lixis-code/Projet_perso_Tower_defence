package io.github.lixiscode.towerdefense.view;

/** Découpage commun à toutes les planches d'animation, voir {@code art/STYLE.md}. */
final class Frames {
    /** Images par action. */
    static final int COUNT = 6;
    /** Ligne de la marche, ou de l'attente pour les tireurs. */
    static final int MOVE_ROW = 0;
    /** Ligne de l'attaque, du tir ou du soin. */
    static final int ATTACK_ROW = 1;
    /** Ligne de la mort. */
    static final int DEATH_ROW = 2;

    /** Ligne de la compétence d'un héros. */
    static final int SKILL_ROW = 3;
    /** Ligne de la capacité ultime d'un héros, en boucle. */
    static final int ULTIMATE_ROW = 4;

    /** Classe utilitaire : aucune instance. */
    private Frames() {}

    /**
     * Donne l'image d'une animation jouée une fois.
     *
     * @param progress avancement, de 0 à 1
     * @return la colonne, la dernière une fois l'animation finie
     */
    static int once(float progress) {
        return Math.min(COUNT - 1, (int) (progress * COUNT));
    }

    /**
     * Donne l'image d'une animation en boucle.
     *
     * @param steps images écoulées depuis le début
     * @return la colonne
     */
    static int loop(float steps) {
        return (int) (steps % COUNT);
    }
}
