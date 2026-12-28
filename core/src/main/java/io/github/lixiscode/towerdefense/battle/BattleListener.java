package io.github.lixiscode.towerdefense.battle;

/** Réagit aux événements de la partie, par exemple pour les afficher. Ne doit pas modifier la partie. */
public interface BattleListener {
    /**
     * Une tour vient d'être construite.
     *
     * @param tower nouvelle tour
     */
    void towerBuilt(Tower tower);

    /**
     * Un monstre est entré sur la carte.
     *
     * @param monster nouveau monstre
     */
    void monsterArrived(Monster monster);

    /**
     * Un garde a été déployé.
     *
     * @param guard nouveau garde
     */
    void guardDeployed(Guard guard);

    /**
     * Un héros est entré en jeu. Il reste le même objet quand il meurt et revient.
     *
     * @param hero héros
     */
    void heroArrived(Hero hero);

    /**
     * Un héros vient de frapper le sol avec sa compétence.
     *
     * @param x      abscisse de l'impact
     * @param y      ordonnée de l'impact
     * @param radius rayon touché
     */
    void heroStruck(float x, float y, float radius);

    /**
     * Un projectile vient de partir.
     *
     * @param projectile nouveau projectile
     */
    void projectileLaunched(Projectile projectile);

    /**
     * Un boulet vient d'exploser.
     *
     * @param x      abscisse de l'explosion
     * @param y      ordonnée de l'explosion
     * @param radius rayon touché
     */
    void exploded(float x, float y, float radius);
}
