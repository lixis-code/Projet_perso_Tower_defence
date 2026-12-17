package io.github.lixiscode.towerdefense;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import io.github.lixiscode.towerdefense.model.Wallet;
import io.github.lixiscode.towerdefense.screens.MainMenuScreen;
import io.github.lixiscode.towerdefense.screens.PlaceholderScreen;
import io.github.lixiscode.towerdefense.ui.UiSkin;

/** Point d'entrée du jeu, commun à toutes les plateformes. Gère le style partagé et le passage d'un écran à l'autre. */
public class Main extends Game {
    private Skin skin;
    private Wallet wallet;

    @Override
    public void create() {
        skin = UiSkin.create();
        wallet = new Wallet();
        // Sur Android, le bouton retour revient au menu au lieu de fermer l'application.
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
        setScreen(new MainMenuScreen(this));
    }

    public Skin getSkin() {
        return skin;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public void showMainMenu() {
        changeScreen(new MainMenuScreen(this));
    }

    public void showPlaceholder(String title) {
        changeScreen(new PlaceholderScreen(this, title));
    }

    /**
     * Change d'écran à l'image suivante, pas tout de suite : l'appel vient en général d'un clic,
     * traité à l'intérieur de la scène de l'ancien écran, qu'on ne peut pas libérer en plein traitement.
     */
    private void changeScreen(Screen next) {
        Gdx.app.postRunnable(() -> {
            Screen previous = getScreen();
            setScreen(next);
            if (previous != null) previous.dispose();
        });
    }

    @Override
    public void dispose() {
        Screen current = getScreen();
        if (current != null) {
            current.hide();
            current.dispose();
        }
        skin.dispose();
    }
}
