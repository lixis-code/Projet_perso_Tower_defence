package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.lixiscode.towerdefense.level.Anchor;

/** Image du jeu, fixe ou découpée en planche d'animation, dessinée par rapport à son point d'ancrage. */
public final class Sprite {
    /** Images de la planche, par ligne puis par colonne. */
    private final TextureRegion[][] frames;
    /** Point d'ancrage et taille d'une image. */
    private final Anchor anchor;

    /**
     * Crée une image du jeu.
     *
     * @param frames images, par ligne puis par colonne
     * @param anchor point d'ancrage et taille d'une image
     */
    Sprite(TextureRegion[][] frames, Anchor anchor) {
        this.frames = frames;
        this.anchor = anchor;
    }

    /**
     * Dessine la première image, son point d'ancrage posé sur la position.
     *
     * @param batch pinceau
     * @param x     abscisse du point d'ancrage
     * @param y     ordonnée du point d'ancrage
     * @param scale agrandissement, 1 pour la taille normale
     */
    public void draw(Batch batch, float x, float y, float scale) {
        batch.draw(frames[0][0], x - anchor.x() * scale, y - anchor.y() * scale, anchor.width() * scale, anchor.height() * scale);
    }

    /**
     * Dessine une image de la planche.
     *
     * @param batch    pinceau
     * @param row      ligne, de haut en bas
     * @param column   colonne, ramenée dans la planche
     * @param x        abscisse du point d'ancrage
     * @param y        ordonnée du point d'ancrage
     * @param mirrored vrai pour retourner l'image vers la gauche
     */
    public void draw(Batch batch, int row, int column, float x, float y, boolean mirrored) {
        float left = mirrored ? x + anchor.x() : x - anchor.x();
        batch.draw(frame(row, column), left, y - anchor.y(), mirrored ? -anchor.width() : anchor.width(), anchor.height());
    }

    /**
     * Dessine une image tournée autour de son point d'ancrage.
     *
     * @param batch  pinceau
     * @param column colonne de la première ligne
     * @param x      abscisse du point d'ancrage
     * @param y      ordonnée du point d'ancrage
     * @param angle  rotation en degrés, dans le sens inverse des aiguilles d'une montre
     * @param scale  agrandissement, 1 pour la taille normale
     */
    public void drawRotated(Batch batch, int column, float x, float y, float angle, float scale) {
        batch.draw(frame(0, column), x - anchor.x(), y - anchor.y(), anchor.x(), anchor.y(), anchor.width(), anchor.height(),
            scale, scale, angle);
    }

    /**
     * Donne le nombre d'images d'une ligne.
     *
     * @return le nombre de colonnes
     */
    public int columns() {
        return frames[0].length;
    }

    /**
     * Donne une image de la planche, en restant dans ses limites.
     *
     * @param row    ligne voulue
     * @param column colonne voulue
     * @return l'image
     */
    private TextureRegion frame(int row, int column) {
        TextureRegion[] line = frames[Math.min(row, frames.length - 1)];
        return line[Math.max(0, Math.min(column, line.length - 1))];
    }
}
