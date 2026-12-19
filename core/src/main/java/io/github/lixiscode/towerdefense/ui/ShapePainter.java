package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;

/** Dessine une {@link Shape} dans une Pixmap, avec un anticrénelage par sur-échantillonnage. */
final class ShapePainter {
    /** Échantillons par côté de pixel : 4 × 4 = 16 tests par pixel, assez pour des bords lisses. */
    private static final int SAMPLES = 4;

    /** Classe utilitaire : aucune instance. */
    private ShapePainter() {}

    /**
     * Peint une forme décrite en pixels (origine en haut à gauche) par-dessus le contenu de l'image.
     * Chaque pixel reçoit la couleur avec une opacité proportionnelle à la part du pixel couverte.
     *
     * @param pixmap image où peindre
     * @param shape  forme à peindre
     * @param color  couleur de la forme
     */
    static void paintPixels(Pixmap pixmap, Shape shape, Color color) {
        int width = pixmap.getWidth(), height = pixmap.getHeight();
        Color pixel = new Color();
        pixmap.setBlending(Pixmap.Blending.SourceOver);
        for (int py = 0; py < height; py++) {
            for (int px = 0; px < width; px++) {
                float coverage = coverage(shape, px, py);
                if (coverage == 0) continue;
                pixel.set(color);
                pixel.a *= coverage;
                pixmap.drawPixel(px, py, Color.rgba8888(pixel));
            }
        }
    }

    /**
     * Mesure la part d'un pixel couverte par la forme.
     *
     * @param shape forme à tester
     * @param px    colonne du pixel
     * @param py    ligne du pixel
     * @return la part couverte, de 0 (hors de la forme) à 1 (entièrement dedans)
     */
    private static float coverage(Shape shape, int px, int py) {
        int inside = 0;
        for (int sy = 0; sy < SAMPLES; sy++) {
            for (int sx = 0; sx < SAMPLES; sx++) {
                if (shape.contains(px + (sx + 0.5f) / SAMPLES, py + (sy + 0.5f) / SAMPLES)) inside++;
            }
        }
        return inside / (float) (SAMPLES * SAMPLES);
    }
}
