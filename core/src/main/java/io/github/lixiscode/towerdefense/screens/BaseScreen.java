package io.github.lixiscode.towerdefense.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.lixiscode.towerdefense.Main;
import io.github.lixiscode.towerdefense.ui.Palette;

/**
 * Écran d'interface : une scène Scene2D en 1280×720 unités, étendue pour remplir tout l'écran.
 * Sur un écran plus large ou plus haut, les éléments ancrés aux bords suivent les bords.
 */
public abstract class BaseScreen extends ScreenAdapter {
    public static final float WIDTH = 1280f;
    public static final float HEIGHT = 720f;

    protected final Main game;
    protected final Skin skin;
    protected final Stage stage;

    protected BaseScreen(Main game) {
        this.game = game;
        this.skin = game.getSkin();
        this.stage = new Stage(new ExtendViewport(WIDTH, HEIGHT));
    }

    /** Touche Échap au clavier, bouton retour sur Android. */
    protected void onBack() {}

    @Override
    public void show() {
        InputAdapter keys = new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK) {
                    onBack();
                    return true;
                }
                return false;
            }
        };
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, keys));
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() != null) Gdx.input.setInputProcessor(null);
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Palette.BACKGROUND);
        stage.act(Math.min(delta, 1 / 30f));
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
