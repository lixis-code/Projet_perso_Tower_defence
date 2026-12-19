package io.github.lixiscode.towerdefense.battle;

/**
 * Cadence d'un combattant ou d'une tour. Chaque attaque commence par un élan : le coup porte au moment
 * de la quatrième image de l'animation, et l'affichage suit l'avancement donné ici.
 */
public final class AttackCycle {
    /** Durée normale d'une animation d'attaque, en secondes. */
    private static final float ANIMATION = 0.5f;
    /** Part de l'animation avant le coup : trois images sur six. */
    private static final float WINDUP = 0.5f;

    /** Secondes entre deux attaques. */
    private float interval;
    /** Secondes depuis le début de la dernière attaque. */
    private float elapsed;
    /** Vrai si une attaque a commencé et n'a pas encore porté. */
    private boolean pending;

    /**
     * Crée une cadence, prête à attaquer tout de suite.
     *
     * @param attackSpeed attaques par seconde
     */
    AttackCycle(float attackSpeed) {
        setSpeed(attackSpeed);
        elapsed = interval;
    }

    /**
     * Change la cadence.
     *
     * @param attackSpeed attaques par seconde, strictement positif
     */
    void setSpeed(float attackSpeed) {
        interval = 1f / attackSpeed;
    }

    /**
     * Fait avancer la cadence et commence une attaque dès que c'est possible.
     *
     * @param delta temps écoulé, en secondes
     * @param wants vrai s'il y a quelqu'un à attaquer
     * @return vrai à l'instant précis où le coup porte
     */
    boolean advance(float delta, boolean wants) {
        elapsed += delta;
        if (!pending && wants && elapsed >= interval) {
            // Le retard d'un pas est reporté, pour que la cadence réelle soit la bonne.
            elapsed = Math.min(elapsed - interval, delta);
            pending = true;
        }
        if (!pending || elapsed < duration() * WINDUP) return false;
        pending = false;
        return true;
    }

    /**
     * Donne l'avancement de l'animation d'attaque.
     *
     * @return de 0 (début) à 1 (fin), ou -1 si aucune attaque n'est en cours
     */
    public float progress() {
        return elapsed < duration() ? elapsed / duration() : -1f;
    }

    /**
     * Donne la durée de l'animation, raccourcie si la cadence est très rapide.
     *
     * @return la durée, en secondes
     */
    private float duration() {
        return Math.min(ANIMATION, interval);
    }
}
