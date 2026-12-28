package io.github.lixiscode.towerdefense;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import io.github.lixiscode.towerdefense.log.GameLog;
import io.github.lixiscode.towerdefense.model.HeroChoice;
import io.github.lixiscode.towerdefense.model.Wallet;
import io.github.lixiscode.towerdefense.screens.HeroHallScreen;
import io.github.lixiscode.towerdefense.screens.LevelScreen;
import io.github.lixiscode.towerdefense.screens.MainMenuScreen;
import io.github.lixiscode.towerdefense.screens.PlaceholderScreen;
import io.github.lixiscode.towerdefense.ui.UiSkin;
import java.util.function.Supplier;

/**
 * Point d'entrée du jeu, commun à toutes les plateformes. Gère le style partagé, les données du
 * joueur et le passage d'un écran à l'autre.
 */
public class Main extends Game {
    private static final String TAG = "Jeu";

    /** Style partagé de l'interface, créé au démarrage. */
    private Skin skin;
    /** Argent du joueur. */
    private Wallet wallet;
    /** Héros choisi par le joueur. */
    private final HeroChoice heroChoice = new HeroChoice();

    /** Démarre le jeu : journal, gestion des plantages, style, puis menu principal. */
    @Override
    public void create() {
        GameLog.startSession();
        installCrashLogger();
        skin = UiSkin.create();
        wallet = new Wallet();
        // Sur Android, le bouton retour revient au menu au lieu de fermer l'application.
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
        setScreen(new MainMenuScreen(this));
        GameLog.info(TAG, "Jeu démarré.");
    }

    /**
     * Note dans le journal toute erreur non rattrapée avant que le jeu ne s'arrête, pour pouvoir
     * comprendre un plantage après coup. Le comportement habituel (arrêt, message) est conservé.
     */
    private static void installCrashLogger() {
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            GameLog.error(TAG, "Plantage non rattrapé dans le fil « " + thread.getName() + " ».", error);
            if (previous != null) previous.uncaughtException(thread, error);
        });
    }

    /**
     * Donne le style partagé de l'interface.
     *
     * @return le skin, créé au démarrage du jeu
     */
    public Skin getSkin() {
        return skin;
    }

    /**
     * Donne l'argent du joueur.
     *
     * @return le porte-monnaie
     */
    public Wallet getWallet() {
        return wallet;
    }

    /**
     * Donne le héros choisi par le joueur.
     *
     * @return le choix, vide au démarrage
     */
    public HeroChoice getHeroChoice() {
        return heroChoice;
    }

    /** Ouvre le hall des héros. */
    public void showHeroHall() {
        changeScreen(() -> new HeroHallScreen(this));
    }

    /** Ouvre le menu principal. */
    public void showMainMenu() {
        changeScreen(() -> new MainMenuScreen(this));
    }

    /**
     * Ouvre un niveau. Si son fichier manque ou est incorrect, l'écran actuel reste affiché.
     *
     * @param number numéro du niveau (1 ou plus)
     */
    public void showLevel(int number) {
        changeScreen(() -> new LevelScreen(this, number));
    }

    /**
     * Ouvre l'écran provisoire d'une section pas encore faite.
     *
     * @param title nom de la section
     */
    public void showPlaceholder(String title) {
        changeScreen(() -> new PlaceholderScreen(this, title));
    }

    /**
     * Change d'écran à l'image suivante, pas tout de suite : l'appel vient en général d'un clic,
     * traité à l'intérieur de la scène de l'ancien écran, qu'on ne peut pas libérer en plein traitement.
     * Si le nouvel écran ne peut pas être construit, l'erreur est journalisée et l'écran actuel reste affiché.
     *
     * @param factory fabrique du nouvel écran, appelée au moment du changement
     */
    private void changeScreen(Supplier<Screen> factory) {
        Gdx.app.postRunnable(() -> {
            Screen next;
            try {
                next = factory.get();
            } catch (RuntimeException e) {
                GameLog.error(TAG, "Impossible d'ouvrir l'écran demandé ; l'écran actuel reste affiché.", e);
                return;
            }
            Screen previous = getScreen();
            setScreen(next);
            if (previous != null) previous.dispose();
        });
    }

    /** Ferme le jeu : libère l'écran affiché puis le style partagé. */
    @Override
    public void dispose() {
        Screen current = getScreen();
        if (current != null) {
            current.hide();
            current.dispose();
        }
        if (skin != null) skin.dispose();
        GameLog.info(TAG, "Jeu fermé.");
    }
}
