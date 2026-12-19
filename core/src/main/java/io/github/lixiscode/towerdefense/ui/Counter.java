package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;

/** Compteur sur une plaque de fer : icône à gauche, texte aligné à droite. */
public final class Counter extends Table {
    /** Texte du compteur. */
    private final Label label;

    /**
     * Crée un compteur vide.
     *
     * @param skin style de l'interface
     * @param icon nom de l'icône dans le skin
     */
    public Counter(Skin skin, String icon) {
        label = new Label("", skin, UiSkin.TEXT_AMOUNT);
        label.setAlignment(Align.right);
        setBackground(skin.getDrawable(UiSkin.DRAWABLE_PLAQUE));
        add(new Image(skin.getDrawable(icon))).size(UiSkin.CURRENCY_ICON_SIZE).padRight(9f);
        add(label).growX();
        setName(icon);
    }

    /**
     * Change le texte, seulement s'il est différent.
     *
     * @param text nouveau texte
     */
    public void setText(String text) {
        if (!label.textEquals(text)) label.setText(text);
    }
}
