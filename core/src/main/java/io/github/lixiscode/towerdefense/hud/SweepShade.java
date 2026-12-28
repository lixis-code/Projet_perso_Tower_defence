package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;

/**
 * Voile sombre d'une recharge : il couvre tout un disque, puis se retire dans le sens des aiguilles d'une
 * montre à mesure que la recharge avance.
 */
final class SweepShade extends Actor {
    /** Tranches d'un tour complet, assez pour que le bord paraisse rond. */
    private static final int SLICES = 48;
    /** Valeurs par sommet : position, couleur et place dans la texture. */
    private static final int VERTEX_SIZE = 5;
    /** Couleur du voile. */
    private static final float SHADE = new Color(0.05f, 0.04f, 0.06f, 0.72f).toFloatBits();

    /** Carré blanc à teinter. */
    private final TextureRegion pixel;
    /** Sommets d'une tranche, réutilisés. */
    private final float[] slice = new float[4 * VERTEX_SIZE];
    /** Part encore couverte, de 0 à 1. */
    private float covered;

    /**
     * Crée un voile.
     *
     * @param pixel carré blanc
     */
    SweepShade(TextureRegion pixel) {
        this.pixel = pixel;
        setTouchable(Touchable.disabled);
    }

    /**
     * Change la part couverte.
     *
     * @param covered 1 au début de la recharge, 0 à la fin
     */
    void setCovered(float covered) {
        this.covered = MathUtils.clamp(covered, 0f, 1f);
    }

    /**
     * Dessine le voile, tranche par tranche.
     *
     * @param batch       pinceau
     * @param parentAlpha opacité du parent
     */
    @Override
    public void draw(Batch batch, float parentAlpha) {
        float radius = getWidth() / 2f, centerX = getX() + radius, centerY = getY() + radius;
        float start = 1f - covered;
        int count = MathUtils.ceil(covered * SLICES);
        for (int i = 0; i < count; i++) {
            float from = start + covered * i / count, to = start + covered * (i + 1) / count;
            setVertex(0, centerX, centerY);
            setVertex(1, centerX + radius * sin(from), centerY + radius * cos(from));
            setVertex(2, centerX + radius * sin(to), centerY + radius * cos(to));
            setVertex(3, centerX, centerY);
            batch.draw(pixel.getTexture(), slice, 0, slice.length);
        }
    }

    /**
     * Remplit un sommet de la tranche.
     *
     * @param index rang du sommet
     * @param x     abscisse
     * @param y     ordonnée
     */
    private void setVertex(int index, float x, float y) {
        int at = index * VERTEX_SIZE;
        slice[at] = x;
        slice[at + 1] = y;
        slice[at + 2] = SHADE;
        slice[at + 3] = pixel.getU();
        slice[at + 4] = pixel.getV();
    }

    /**
     * Donne le sinus d'une part de tour, comptée depuis le haut.
     *
     * @param turn part de tour, de 0 à 1
     * @return le sinus
     */
    private static float sin(float turn) {
        return (float) Math.sin(turn * Math.PI * 2);
    }

    /**
     * Donne le cosinus d'une part de tour, comptée depuis le haut.
     *
     * @param turn part de tour, de 0 à 1
     * @return le cosinus
     */
    private static float cos(float turn) {
        return (float) Math.cos(turn * Math.PI * 2);
    }
}
