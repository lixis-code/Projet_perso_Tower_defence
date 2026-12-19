package io.github.lixiscode.towerdefense.screens;

import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import io.github.lixiscode.towerdefense.Main;
import io.github.lixiscode.towerdefense.ui.Clicks;
import io.github.lixiscode.towerdefense.ui.UiSkin;

/** Écran provisoire pour une section pas encore faite, avec un retour au menu. */
public class PlaceholderScreen extends BaseScreen {
    /** Largeur du bouton « Retour », en unités d'interface. */
    private static final float BACK_WIDTH = 200f;
    /** Hauteur du bouton « Retour », en unités d'interface. */
    private static final float BACK_HEIGHT = 64f;

    /**
     * Crée l'écran provisoire d'une section.
     *
     * @param game  jeu auquel appartient l'écran
     * @param title nom de la section, affiché en titre ; {@code null} affiche un titre vide
     */
    public PlaceholderScreen(Main game, String title) {
        super(game);
        Table root = createRoot();
        root.add(new Label(title == null ? "" : title, skin, UiSkin.TEXT_TITLE)).padBottom(16f).row();
        root.add(new Label("Bientôt disponible", skin, UiSkin.TEXT_MUTED)).padBottom(48f).row();
        TextButton back = new TextButton("Retour", skin);
        back.setName("Retour");
        Clicks.onClick(back, this::onBack);
        root.add(back).size(BACK_WIDTH, BACK_HEIGHT);
    }

    /** Revient au menu principal. */
    @Override
    protected void onBack() {
        game.showMainMenu();
    }
}
