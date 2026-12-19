package io.github.lixiscode.towerdefense.ui;

/**
 * Formes dessinées par code pour les panneaux qui n'ont pas encore d'image.
 * Les coordonnées sont en pixels, origine en haut à gauche.
 */
public final class Shapes {
    /** Classe utilitaire : aucune instance. */
    private Shapes() {}

    /**
     * Rectangle aux coins arrondis, éventuellement rentré d'une marge sur ses quatre côtés.
     *
     * @param width  largeur totale de la zone, en pixels
     * @param height hauteur totale de la zone, en pixels
     * @param inset  marge retirée de chaque côté, positive ou nulle
     * @param radius rayon des coins, entre 0 et la moitié du plus petit côté restant
     * @return la forme
     * @throws IllegalArgumentException si une dimension est négative ou si le rayon ne tient pas
     */
    public static Shape roundedRect(float width, float height, float inset, float radius) {
        float innerWidth = width - 2 * inset;
        float innerHeight = height - 2 * inset;
        if (inset < 0 || radius < 0 || innerWidth < 0 || innerHeight < 0) {
            throw new IllegalArgumentException("Rectangle arrondi invalide : " + width + "x" + height
                + ", marge " + inset + ", rayon " + radius);
        }
        if (radius * 2 > Math.min(innerWidth, innerHeight)) {
            throw new IllegalArgumentException("Rayon " + radius + " trop grand pour " + innerWidth + "x" + innerHeight);
        }
        float left = inset, top = inset, right = width - inset, bottom = height - inset;
        return (x, y) -> {
            if (x < left || x > right || y < top || y > bottom) return false;
            // Distance au point le plus proche du rectangle intérieur, celui des centres des coins.
            float nearestX = Math.max(left + radius, Math.min(x, right - radius));
            float nearestY = Math.max(top + radius, Math.min(y, bottom - radius));
            float dx = x - nearestX, dy = y - nearestY;
            return dx * dx + dy * dy <= radius * radius;
        };
    }
}
