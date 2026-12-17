package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;

/** Dessine une {@link Shape} dans une Pixmap avec un anticrénelage par sur-échantillonnage. */
final class ShapePainter {
    private static final int SAMPLES = 4;

    private ShapePainter() {}

    /** Forme décrite en pixels, origine en haut à gauche. */
    static void paintPixels(Pixmap pixmap, Shape shape, Color color) {
        int width = pixmap.getWidth(), height = pixmap.getHeight();
        Color pixel = new Color();
        pixmap.setBlending(Pixmap.Blending.SourceOver);
        for (int py = 0; py < height; py++) {
            for (int px = 0; px < width; px++) {
                int inside = 0;
                for (int sy = 0; sy < SAMPLES; sy++) {
                    for (int sx = 0; sx < SAMPLES; sx++) {
                        float x = px + (sx + 0.5f) / SAMPLES;
                        float y = py + (sy + 0.5f) / SAMPLES;
                        if (shape.contains(x, y)) inside++;
                    }
                }
                if (inside == 0) continue;
                pixel.set(color);
                pixel.a *= inside / (float) (SAMPLES * SAMPLES);
                pixmap.drawPixel(px, py, Color.rgba8888(pixel));
            }
        }
    }
}
