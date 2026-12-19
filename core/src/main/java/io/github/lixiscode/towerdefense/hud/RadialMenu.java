package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.ArrayList;
import java.util.List;

/** Menu en cercle autour d'un emplacement de tour : un anneau de fer et un bouton par choix. */
final class RadialMenu extends Group {
    /** Rayon du cercle où sont posés les boutons. */
    static final float RADIUS = 68f;
    /** Rayon de l'anneau dans son image de 128 unités. */
    private static final float RING_DRAWN_RADIUS = 60f;
    /** Côté de l'image de l'anneau, en unités. */
    private static final float RING_DRAWN_SIZE = 128f;

    /** Boutons du menu. */
    private final List<OptionButton> buttons = new ArrayList<>();

    /**
     * Crée un menu centré sur un point.
     *
     * @param skin    style de l'interface
     * @param x       abscisse du centre
     * @param y       ordonnée du centre
     * @param options choix proposés
     */
    RadialMenu(Skin skin, float x, float y, List<MenuOption> options) {
        setPosition(x, y);
        Image ring = new Image(skin.getDrawable(UiSkin.DRAWABLE_MENU_RING));
        float size = RING_DRAWN_SIZE * RADIUS / RING_DRAWN_RADIUS;
        ring.setBounds(-size / 2f, -size / 2f, size, size);
        ring.setTouchable(Touchable.disabled);
        addActor(ring);
        for (MenuOption option : options) {
            OptionButton button = new OptionButton(skin, option, this::select);
            button.setPosition(MathUtils.cosDeg(option.angle()) * RADIUS, MathUtils.sinDeg(option.angle()) * RADIUS);
            buttons.add(button);
            addActor(button);
        }
    }

    /**
     * Présente un choix et annule le précédent.
     *
     * @param chosen bouton cliqué
     */
    private void select(OptionButton chosen) {
        for (OptionButton button : buttons) button.setSelected(button == chosen);
    }
}
