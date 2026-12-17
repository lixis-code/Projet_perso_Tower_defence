package io.github.lixiscode.towerdefense.screens;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import io.github.lixiscode.towerdefense.Main;

/** Écran provisoire pour une section pas encore faite, avec un retour au menu. */
public class PlaceholderScreen extends BaseScreen {

    public PlaceholderScreen(Main game, String title) {
        super(game);
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        root.add(new Label(title, skin, "title")).padBottom(16f).row();
        root.add(new Label("Bientôt disponible", skin, "muted")).padBottom(48f).row();

        TextButton back = new TextButton("Retour", skin);
        back.setName("Retour");
        back.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                onBack();
            }
        });
        root.add(back).size(200f, 64f);
    }

    @Override
    protected void onBack() {
        game.showMainMenu();
    }
}
