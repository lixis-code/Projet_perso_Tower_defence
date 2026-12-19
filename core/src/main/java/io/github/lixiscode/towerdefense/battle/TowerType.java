package io.github.lixiscode.towerdefense.battle;

/** Les cinq tours du jeu. Leurs statistiques sont dans {@code assets/data/tours.json}. */
public enum TowerType {
    /** Tour d'archer : tir rapide, un archer par niveau. */
    ARCHER("tour_archer"),
    /** Mortier : dégâts de zone, au sol seulement. */
    MORTAR("mortier"),
    /** Tour de mage noir : gros dégâts magiques. */
    BLACK_MAGE("tour_mage_noir"),
    /** Tour de mage blanc : affaiblit les monstres. */
    WHITE_MAGE("tour_mage_blanc"),
    /** Poste de garde : déploie des gardes. */
    GUARD_POST("poste_garde");

    /** Nom dans les fichiers de données et début du nom des images. */
    private final String id;

    /**
     * Crée un type de tour.
     *
     * @param id nom dans les fichiers de données
     */
    TowerType(String id) {
        this.id = id;
    }

    /**
     * Donne le nom de la tour dans les fichiers de données et d'images.
     *
     * @return le nom
     */
    public String id() {
        return id;
    }
}
