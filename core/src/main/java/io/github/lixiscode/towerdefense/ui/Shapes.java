package io.github.lixiscode.towerdefense.ui;

/**
 * Formes dessinées par code pour les panneaux qui n'ont pas encore d'image.
 * Les rectangles arrondis sont en pixels, origine en haut à gauche.
 */
public final class Shapes {
    private Shapes() {}

    public static Shape roundedRect(float width, float height, float inset, float radius) {
        return (x, y) -> {
            float left = inset, top = inset, right = width - inset, bottom = height - inset;
            if (x < left || x > right || y < top || y > bottom) return false;
            float nearestX = Math.max(left + radius, Math.min(x, right - radius));
            float nearestY = Math.max(top + radius, Math.min(y, bottom - radius));
            float dx = x - nearestX, dy = y - nearestY;
            return dx * dx + dy * dy <= radius * radius;
        };
    }
}
