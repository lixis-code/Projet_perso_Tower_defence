package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import io.github.lixiscode.towerdefense.view.MapViewport;

/** Gestes sur la carte : un appui court est un clic, un appui maintenu qui glisse déplace la vue. */
abstract class MapTouch extends ClickListener {
    /** Vue à déplacer. */
    private final MapViewport viewport;
    /** Abscisse du point de la carte saisi. */
    private float grabX;
    /** Ordonnée du point de la carte saisi. */
    private float grabY;
    /** Vrai dès que l'appui en cours a glissé : il ne comptera pas comme un clic. */
    private boolean dragging;

    /**
     * Crée l'écouteur des gestes.
     *
     * @param viewport vue à déplacer
     */
    MapTouch(MapViewport viewport) {
        this.viewport = viewport;
    }

    /**
     * Traite un clic, hors déplacement de la vue.
     *
     * @param x abscisse sur la carte
     * @param y ordonnée sur la carte
     */
    protected abstract void tapped(float x, float y);

    @Override
    public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
        boolean accepted = super.touchDown(event, x, y, pointer, button);
        if (accepted) {
            dragging = false;
            grabX = x;
            grabY = y;
        }
        return accepted;
    }

    /** Garde sous la souris le point de la carte saisi au début de l'appui. */
    @Override
    public void touchDragged(InputEvent event, float x, float y, int pointer) {
        super.touchDragged(event, x, y, pointer);
        if (pointer != getPressedPointer()) return;
        if (!inTapSquare(x, y)) dragging = true;
        if (dragging) viewport.pan(grabX - x, grabY - y);
    }

    @Override
    public void clicked(InputEvent event, float x, float y) {
        if (!dragging) tapped(x, y);
    }
}
