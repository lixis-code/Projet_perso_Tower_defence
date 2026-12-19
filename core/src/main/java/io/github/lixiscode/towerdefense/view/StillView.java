package io.github.lixiscode.towerdefense.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import io.github.lixiscode.towerdefense.level.Point;
import io.github.lixiscode.towerdefense.ui.Sprite;

/** Élément fixe de la carte : arbre, rocher, bannière ou emplacement de tour. */
public final class StillView extends Actor {
    /** Image dessinée. */
    private final Sprite sprite;
    /** Agrandissement de l'image. */
    private final float scale;

    /**
     * Pose une image sur la carte.
     *
     * @param sprite   image
     * @param position endroit où l'image touche le sol
     * @param scale    agrandissement, 1 pour la taille normale
     */
    public StillView(Sprite sprite, Point position, float scale) {
        this.sprite = sprite;
        this.scale = scale;
        setPosition(position.x(), position.y());
    }

    /**
     * Dessine l'image.
     *
     * @param batch       pinceau
     * @param parentAlpha opacité du parent
     */
    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(Color.WHITE);
        sprite.draw(batch, getX(), getY(), scale);
    }
}
