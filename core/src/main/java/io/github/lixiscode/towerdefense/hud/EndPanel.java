package io.github.lixiscode.towerdefense.hud;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import io.github.lixiscode.towerdefense.battle.Battle;
import io.github.lixiscode.towerdefense.battle.Phase;
import io.github.lixiscode.towerdefense.ui.Clicks;
import io.github.lixiscode.towerdefense.ui.StarRow;
import io.github.lixiscode.towerdefense.ui.UiSkin;

/** Panneau de fin de partie : résultat, étoiles, puis rejouer ou revenir au menu. */
public final class EndPanel extends Table {
    /** Côté d'une étoile. */
    private static final float STAR_SIZE = 56f;
    /** Largeur d'un bouton. */
    private static final float BUTTON_WIDTH = 170f;
    /** Hauteur d'un bouton. */
    private static final float BUTTON_HEIGHT = 56f;

    /**
     * Crée le panneau d'une partie finie.
     *
     * @param skin   style de l'interface
     * @param battle partie finie
     * @param replay relance le niveau
     * @param leave  revient au menu
     */
    public EndPanel(Skin skin, Battle battle, Runnable replay, Runnable leave) {
        setBackground(skin.getDrawable(UiSkin.DRAWABLE_PANEL));
        setTouchable(Touchable.enabled);
        pad(28f, 44f, 28f, 44f);
        boolean won = battle.phase() == Phase.WON;
        add(new Label(won ? "Victoire !" : "Défaite", skin, UiSkin.TEXT_TITLE)).colspan(2).row();
        add(new StarRow(skin, battle.stars(), STAR_SIZE)).colspan(2).padTop(14f).row();
        String text = won ? "Vies restantes : " + battle.lives() : "Les monstres sont passés.";
        add(new Label(text, skin, UiSkin.TEXT_DEFAULT)).colspan(2).padTop(14f).padBottom(22f).row();
        add(button(skin, "Rejouer", replay)).size(BUTTON_WIDTH, BUTTON_HEIGHT).padRight(16f);
        add(button(skin, "Menu", leave)).size(BUTTON_WIDTH, BUTTON_HEIGHT);
        pack();
    }

    /**
     * Crée un bouton texte.
     *
     * @param skin   style de l'interface
     * @param text   texte, qui sert aussi de nom
     * @param action action du clic
     * @return le bouton
     */
    private static TextButton button(Skin skin, String text, Runnable action) {
        TextButton button = new TextButton(text, skin);
        button.setName(text);
        Clicks.onClick(button, action);
        return button;
    }
}
