package io.github.lixiscode.towerdefense.battle;

/** Nature d'un dégât : l'armure arrête le physique, la résistance arrête le magique. */
public enum DamageType {
    /** Flèches, boulets, coups des gardes et des monstres. */
    PHYSICAL("physique"),
    /** Sorts des mages. */
    MAGIC("magique");

    /** Nom dans les fichiers de données et à l'écran. */
    private final String id;

    /**
     * Crée un type de dégât.
     *
     * @param id nom dans les fichiers de données
     */
    DamageType(String id) {
        this.id = id;
    }

    /**
     * Donne le nom du type dans les fichiers de données.
     *
     * @return le nom
     */
    public String id() {
        return id;
    }
}
