package io.github.lixiscode.towerdefense.battle;

/** Garde déployé par un poste ; ses statistiques et son apparence suivent le niveau de celui-ci. */
public final class Guard extends Defender {
    /** Hauteur du corps. */
    private static final float HEIGHT = 34f;
    /** Demi-largeur du corps. */
    private static final float RADIUS = 10f;
    /** Avance par image de marche, voir {@code art/ANCRAGES.md}. */
    private static final float STRIDE = 3f;

    /** Statistiques, qui suivent le niveau du poste. */
    private DefenderStats stats;
    /** Niveau du poste, pour l'apparence. */
    private int level;

    /**
     * Crée un garde.
     *
     * @param stats statistiques
     * @param level niveau du poste, à partir de 1
     * @param slot  place dans le poste, de 0 au nombre de gardes moins un
     */
    Guard(DefenderStats stats, int level, int slot) {
        super(stats, slot);
        this.stats = stats;
        this.level = level;
    }

    /**
     * Passe au niveau du poste amélioré, en gardant la même part de vie.
     *
     * @param next      nouvelles statistiques
     * @param nextLevel nouveau niveau
     */
    void upgrade(DefenderStats next, int nextLevel) {
        float ratio = healthRatio();
        stats = next;
        level = nextLevel;
        attack.setSpeed(next.attackSpeed());
        setHealthRatio(ratio);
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
    public DefenderStats stats() {
        return stats;
    }

    @Override
    float radius() {
        return RADIUS;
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
