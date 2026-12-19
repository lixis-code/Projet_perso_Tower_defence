package io.github.lixiscode.towerdefense.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import io.github.lixiscode.towerdefense.Main;
import io.github.lixiscode.towerdefense.ui.Palette;
import java.util.Objects;

/**
 * Écran d'interface : une scène Scene2D en 1280 × 720 unités, étendue pour remplir tout l'écran.
 * Sur un écran plus large ou plus haut, les éléments ancrés aux bords suivent les bords.
 * <p>
 * Fournit aux écrans les outils communs : table racine, touche retour.
 */
public abstract class BaseScreen extends ScreenAdapter {
    /** Largeur minimale de la scène, en unités d'interface. */
    public static final float WIDTH = 1280f;
    /** Hauteur minimale de la scène, en unités d'interface. */
    public static final float HEIGHT = 720f;
    /** Pas de temps maximal d'une image : après un gel, l'interface ne fait pas un bond en avant. */
    private static final float MAX_DELTA = 1 / 30f;

    /** Jeu, pour changer d'écran et lire les données partagées. */
    protected final Main game;
    /** Style partagé de l'interface. */
    protected final Skin skin;
    /** Scène de l'écran, libérée avec lui. */
    protected final Stage stage;

    /**
     * Prépare la scène de l'écran.
     *
     * @param game jeu auquel appartient l'écran
     * @throws NullPointerException si le jeu est {@code null}
     */
    protected BaseScreen(Main game) {
        this.game = Objects.requireNonNull(game, "Jeu manquant");
        this.skin = game.getSkin();
        this.stage = new Stage(new ExtendViewport(WIDTH, HEIGHT));
    }

    /** Réagit à la touche Échap au clavier ou au bouton retour sur Android. Par défaut, ne fait rien. */
    protected void onBack() {}

    /** Dessine ce qui va sous l'interface, après l'effacement de l'écran. Par défaut, rien. */
    protected void drawBehindInterface() {}

    /**
     * Fait avancer ce qui vit sous l'interface. Par défaut, rien.
     *
     * @param delta temps écoulé depuis l'image précédente, en secondes
     */
    protected void update(float delta) {}

    /**
     * Donne ce qui reçoit les clics que l'interface n'a pas pris. Par défaut, rien ne les reçoit.
     *
     * @return le récepteur
     */
    protected InputProcessor inputBehindInterface() {
        return new InputAdapter();
    }

    /**
     * Crée la table qui occupe tout l'écran et l'ajoute à la scène.
     *
     * @return la table racine, vide
     */
    protected Table createRoot() {
        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);
        return root;
    }

    /** Donne la main à cet écran : clics et touches vont à sa scène, à ce qui est dessous, puis à la touche retour. */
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
        Gdx.input.setInputProcessor(new InputMultiplexer(stage, inputBehindInterface(), keys));
    }

    /** Retire la main à cet écran quand un autre le remplace. */
    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Adapte la scène à la nouvelle taille de la fenêtre. Ignoré quand la fenêtre est réduite (taille nulle).
     *
     * @param width  largeur de la fenêtre en pixels
     * @param height hauteur de la fenêtre en pixels
     */
    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        stage.getViewport().update(width, height, true);
    }

    /**
     * Efface l'écran, fait avancer la scène, puis la dessine par-dessus le fond propre à l'écran.
     *
     * @param delta temps écoulé depuis l'image précédente, en secondes
     */
    @Override
    public void render(float delta) {
        ScreenUtils.clear(Palette.BACKGROUND);
        update(delta);
        stage.act(Math.min(delta, MAX_DELTA));
        drawBehindInterface();
        stage.getViewport().apply();
        stage.draw();
    }

    /** Libère la scène de l'écran. Le skin, partagé, reste au jeu. */
    @Override
    public void dispose() {
        stage.dispose();
    }
}
