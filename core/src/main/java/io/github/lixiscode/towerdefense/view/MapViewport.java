package io.github.lixiscode.towerdefense.view;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Vue sur une carte, qui remplit toujours la fenêtre sans bande ni déformation. Quand la fenêtre n'a pas
 * les proportions de la carte, une partie de la carte dépasse : {@link #pan} déplace la vue pour la voir.
 */
public final class MapViewport extends Viewport {
    /** Longueur cachée en dessous de laquelle la carte est considérée comme entière, contre les arrondis. */
    private static final float MIN_HIDDEN = 0.01f;

    /** Largeur de la carte. */
    private final float mapWidth;
    /** Hauteur de la carte. */
    private final float mapHeight;
    /** Place de la vue dans la largeur qui dépasse : 0 à gauche, 1 à droite. Gardée d'une taille de fenêtre à l'autre. */
    private float placeX = 0.5f;
    /** Place de la vue dans la hauteur qui dépasse : 0 en bas, 1 en haut, d'où arrivent les monstres. */
    private float placeY = 1f;

    /**
     * Crée la vue, placée en haut de la carte et centrée en largeur.
     *
     * @param mapWidth  largeur de la carte
     * @param mapHeight hauteur de la carte
     */
    public MapViewport(float mapWidth, float mapHeight) {
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        setCamera(new OrthographicCamera());
        setWorldSize(mapWidth, mapHeight);
    }

    /**
     * Agrandit la carte juste assez pour couvrir la fenêtre, en gardant la place de la vue.
     *
     * @param screenWidth  largeur de la fenêtre en pixels
     * @param screenHeight hauteur de la fenêtre en pixels
     * @param centerCamera vrai pour revenir à la vue de départ, en haut de la carte ; la scène le demande à sa création
     */
    @Override
    public void update(int screenWidth, int screenHeight, boolean centerCamera) {
        float scale = Math.max(screenWidth / mapWidth, screenHeight / mapHeight);
        setWorldSize(screenWidth / scale, screenHeight / scale);
        setScreenBounds(0, 0, screenWidth, screenHeight);
        Camera camera = getCamera();
        camera.viewportWidth = getWorldWidth();
        camera.viewportHeight = getWorldHeight();
        if (centerCamera) {
            placeX = 0.5f;
            placeY = 1f;
        }
        pan(0, 0);
    }

    /**
     * Déplace la vue sans jamais sortir de la carte.
     *
     * @param x déplacement horizontal, en unités de carte
     * @param y déplacement vertical, en unités de carte
     */
    public void pan(float x, float y) {
        float hiddenWidth = mapWidth - getWorldWidth();
        float hiddenHeight = mapHeight - getWorldHeight();
        placeX = movePlace(placeX, x, hiddenWidth);
        placeY = movePlace(placeY, y, hiddenHeight);
        Camera camera = getCamera();
        camera.position.set(getWorldWidth() / 2 + placeX * hiddenWidth, getWorldHeight() / 2 + placeY * hiddenHeight, 0);
        camera.update();
    }

    /**
     * Déplace la place de la vue sur un axe.
     *
     * @param place  place actuelle, de 0 à 1
     * @param move   déplacement, en unités de carte
     * @param hidden longueur de carte qui dépasse de la fenêtre
     * @return la nouvelle place, inchangée si rien ne dépasse
     */
    private static float movePlace(float place, float move, float hidden) {
        return hidden < MIN_HIDDEN ? place : MathUtils.clamp(place + move / hidden, 0, 1);
    }
}
