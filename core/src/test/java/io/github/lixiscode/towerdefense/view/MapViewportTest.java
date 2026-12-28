package io.github.lixiscode.towerdefense.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.badlogic.gdx.graphics.OrthographicCamera;
import org.junit.jupiter.api.Test;

/** Vérifie que la vue ne montre jamais l'extérieur de la carte. */
class MapViewportTest {
    /** Largeur de la carte d'essai. */
    private static final float WIDTH = 1280f;
    /** Hauteur de la carte d'essai. */
    private static final float HEIGHT = 720f;

    /** Quelle que soit la fenêtre et le déplacement, la vue la remplit et reste dans la carte. */
    @Test
    void resteDansLaCarte() {
        int[][] windows = {{1280, 720}, {1920, 1009}, {1920, 1080}, {3440, 1440}, {800, 1000}, {1024, 768}, {300, 900}};
        MapViewport viewport = new MapViewport(WIDTH, HEIGHT);
        viewport.setCamera(new StillCamera());
        for (int[] window : windows) {
            viewport.update(window[0], window[1], false);
            assertEquals(window[0], viewport.getScreenWidth());
            assertEquals(window[1], viewport.getScreenHeight());
            assertEquals((float) window[0] / window[1], viewport.getWorldWidth() / viewport.getWorldHeight(), 0.01f, "déformation");
            for (int step : new int[] {0, -5000, 5000}) {
                viewport.pan(step, step);
                float halfWidth = viewport.getWorldWidth() / 2, halfHeight = viewport.getWorldHeight() / 2;
                float x = viewport.getCamera().position.x, y = viewport.getCamera().position.y;
                assertTrue(x - halfWidth >= -0.01f && x + halfWidth <= WIDTH + 0.01f);
                assertTrue(y - halfHeight >= -0.01f && y + halfHeight <= HEIGHT + 0.01f);
            }
        }
    }

    /** La vue part du haut de la carte et y reste quand la fenêtre change de taille, tant qu'on ne la déplace pas. */
    @Test
    void gardeSaPlace() {
        MapViewport viewport = new MapViewport(WIDTH, HEIGHT);
        viewport.setCamera(new StillCamera());
        viewport.update(1280, 720, true);
        viewport.update(1920, 1009, false);
        assertEquals(HEIGHT, viewport.getCamera().position.y + viewport.getWorldHeight() / 2, 0.01f);
        viewport.pan(0, -5000);
        viewport.update(1280, 720, false);
        viewport.update(3440, 1440, false);
        assertEquals(0, viewport.getCamera().position.y - viewport.getWorldHeight() / 2, 0.01f);
    }

    /** Caméra qui ne calcule pas ses matrices : ce calcul natif n'est pas chargé pendant les tests. */
    private static final class StillCamera extends OrthographicCamera {
        @Override
        public void update() {}
    }
}
