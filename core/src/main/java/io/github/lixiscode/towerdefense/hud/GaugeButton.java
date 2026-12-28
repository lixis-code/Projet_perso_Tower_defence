package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import io.github.lixiscode.towerdefense.ui.Clicks;
import io.github.lixiscode.towerdefense.ui.UiSkin;

/** Bouton rond avec une image, couverte par un voile tournant et au besoin un texte pendant une recharge. */
final class GaugeButton extends Group {
    /** Part du bouton occupée par l'image. */
    private static final float PICTURE_PART = 0.68f;
    /** Part du bouton occupée par la cuvette, que le voile recouvre. */
    private static final float SHADE_PART = 0.72f;
    /** Teinte d'une image dont l'action ne peut pas servir pour l'instant. */
    private static final Color UNAVAILABLE = new Color(0.62f, 0.62f, 0.62f, 1f);

    /** Bouton rond. */
    private final Button button;
    /** Image de l'action. */
    private final Image picture;
    /** Voile de recharge. */
    private final SweepShade shade;
    /** Texte par-dessus le voile. */
    private final Label label;

    /**
     * Crée un bouton prêt à servir.
     *
     * @param skin    style de l'interface
     * @param picture image de l'action
     * @param size    diamètre
     * @param name    nom du bouton, pour le journal et les tests
     * @param action  action du clic
     */
    GaugeButton(Skin skin, Drawable picture, float size, String name, Runnable action) {
        setSize(size, size);
        button = Clicks.imageButton(skin, UiSkin.STYLE_ROUND, name, action);
        button.setSize(size, size);
        addActor(button);
        this.picture = new Image(picture, Scaling.fit);
        this.picture.setTouchable(Touchable.disabled);
        addCentered(this.picture, size, size * PICTURE_PART);
        shade = new SweepShade(skin.getRegion(UiSkin.REGION_PIXEL));
        addCentered(shade, size, size * SHADE_PART);
        label = new Label("", skin, UiSkin.TEXT_AMOUNT);
        label.setAlignment(Align.center);
        label.setTouchable(Touchable.disabled);
        addCentered(label, size, size);
    }

    /**
     * Ajoute un élément carré au centre du bouton.
     *
     * @param actor élément
     * @param size  diamètre du bouton
     * @param side  côté de l'élément
     */
    private void addCentered(Actor actor, float size, float side) {
        actor.setBounds((size - side) / 2f, (size - side) / 2f, side, side);
        addActor(actor);
    }

    /**
     * Met le bouton à jour.
     *
     * @param remaining part de recharge restante, de 0 (prêt) à 1
     * @param text      texte affiché par-dessus, vide pour aucun
     * @param available faux pour assombrir une action prête mais inutilisable
     */
    void refresh(float remaining, String text, boolean available) {
        shade.setCovered(remaining);
        if (!label.textEquals(text)) label.setText(text);
        picture.setColor(available ? Color.WHITE : UNAVAILABLE);
    }

    /**
     * Teinte l'anneau du bouton.
     *
     * @param color teinte, blanc pour l'aspect normal
     */
    void tint(Color color) {
        button.setColor(color);
    }
}
