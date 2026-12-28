package io.github.lixiscode.towerdefense.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.lixiscode.towerdefense.ui.LevelImages;
import io.github.lixiscode.towerdefense.ui.Sprite;

/** Explosion d'un boulet ou impact d'un héros, joué une fois à la taille de la zone touchée. */
final class ExplosionView extends Actor {
    /** Durée de l'animation, en secondes. */
    private static final float DURATION = 0.5f;
    /** Rayon de l'explosion dessinée, en unités. */
    private static final float DRAWN_RADIUS = 28f;

    /** Planche de l'explosion. */
    private final Sprite sheet;
    /** Temps écoulé depuis l'explosion. */
    private float time;

    /**
     * Affiche une explosion.
     *
     * @param path   planche à jouer, chemin sous {@code textures/}
     * @param x      abscisse du centre
     * @param y      ordonnée du centre
     * @param radius rayon touché
     * @param images images du niveau
     */
    ExplosionView(String path, float x, float y, float radius, LevelImages images) {
        sheet = images.sheet(path, Frames.COUNT, 1);
        setPosition(x, y);
        setScale(radius / DRAWN_RADIUS);
    }

    /**
     * Fait avancer l'animation et disparaît à la fin.
     *
     * @param delta temps écoulé, en secondes
     */
    @Override
    public void act(float delta) {
        super.act(delta);
        time += delta;
        if (time >= DURATION) remove();
    }

    /**
     * Dessine l'image du moment.
     *
     * @param batch       pinceau
     * @param parentAlpha opacité du parent
     */
    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(Color.WHITE);
        sheet.drawRotated(batch, Frames.once(time / DURATION), getX(), getY(), 0f, getScaleX());
    }
}
