package io.github.lixiscode.towerdefense.battle;

/** Les monstres du jeu. Leurs statistiques sont dans {@code assets/data/monstres.json}. */
public enum MonsterType {
    /** Gobelin : faible et nombreux. */
    GOBLIN("gobelin"),
    /** Hobgobelin : protégé par une armure. */
    HOBGOBLIN("hobgobelin"),
    /** Orc : solide et violent. */
    ORC("orc"),
    /** Chaman gobelin : soigne les monstres proches. */
    SHAMAN("chaman_gobelin"),
    /** Troll : lent et très résistant. */
    TROLL("troll"),
    /** Loup : rapide. */
    WOLF("loup"),
    /** Chauve-souris : vole au-dessus des gardes et des boulets. */
    BAT("chauve_souris");

    /** Nom dans les fichiers de données et début du nom des images. */
    private final String id;

    /**
     * Crée un type de monstre.
     *
     * @param id nom dans les fichiers de données
     */
    MonsterType(String id) {
        this.id = id;
    }

    /**
     * Donne le nom du monstre dans les fichiers de données et d'images.
     *
     * @return le nom
     */
    public String id() {
        return id;
    }
}
