package io.github.lixiscode.towerdefense.battle;

/** Héros jouables. */
public enum HeroType {
    /** Chevalier à l'épée à deux mains. */
    GAREN("garen");

    /** Nom dans les fichiers de données et les images. */
    private final String id;

    /**
     * Déclare un héros.
     *
     * @param id nom dans les fichiers
     */
    HeroType(String id) {
        this.id = id;
    }

    /**
     * Donne le nom du héros dans les fichiers.
     *
     * @return le nom, en minuscules
     */
    public String id() {
        return id;
    }
}
