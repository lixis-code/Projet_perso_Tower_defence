package io.github.lixiscode.towerdefense.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.scenes.scene2d.utils.UIUtils;
import org.lwjgl.glfw.GLFW;
import io.github.lixiscode.towerdefense.Main;

/** Lance la version bureau du jeu (LWJGL3). */
public class Lwjgl3Launcher {
    /** Largeur de la fenêtre au lancement, celle de la scène d'interface. */
    private static final int WINDOW_WIDTH = 1280;
    /** Hauteur de la fenêtre au lancement. */
    private static final int WINDOW_HEIGHT = 720;
    /** Largeur minimale de la fenêtre : en dessous, les boutons du menu se chevaucheraient. */
    private static final int MIN_WIDTH = 960;
    /** Hauteur minimale de la fenêtre. */
    private static final int MIN_HEIGHT = 540;
    /** Fréquence d'images utilisée si celle de l'écran est inconnue. */
    private static final int FALLBACK_REFRESH_RATE = 60;

    /** Classe de lancement : aucune instance. */
    private Lwjgl3Launcher() {}

    /**
     * Point d'entrée du programme sur ordinateur.
     *
     * @param args arguments de la ligne de commande, inutilisés
     */
    public static void main(String[] args) {
        // Relance la JVM si nécessaire (macOS, Linux avec NVIDIA) et contourne un plantage Windows.
        if (StartupHelper.startNewJvmIfRequired()) return;
        preferX11OnLinux();
        new Lwjgl3Application(new Main(), configuration());
    }

    /**
     * Sous Linux avec un affichage X11, demande X11 plutôt que Wayland : c'est nécessaire pour certains
     * empaquetages (Snap, Steam). Sans effet sur les autres systèmes.
     */
    private static void preferX11OnLinux() {
        if (!UIUtils.isLinux) return;
        String display = System.getenv("DISPLAY");
        if (display != null && !display.isEmpty()) GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11);
    }

    /**
     * Construit la configuration de la fenêtre : titre, taille, synchronisation verticale et icônes.
     *
     * @return la configuration
     */
    private static Lwjgl3ApplicationConfiguration configuration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle("Tower Defense");
        // La synchronisation verticale évite le déchirement de l'image ; sous Linux elle ne marche pas
        // toujours, d'où la limite d'images par seconde calée sur l'écran, plus une pour les fréquences fractionnaires.
        configuration.useVsync(true);
        configuration.setForegroundFPS(refreshRate() + 1);
        configuration.setWindowedMode(WINDOW_WIDTH, WINDOW_HEIGHT);
        configuration.setWindowSizeLimits(MIN_WIDTH, MIN_HEIGHT, -1, -1);
        // Icônes dans lwjgl3/src/main/resources/.
        configuration.setWindowIcon("libgdx128.png", "libgdx64.png", "libgdx32.png", "libgdx16.png");
        return configuration;
    }

    /**
     * Lit la fréquence de rafraîchissement de l'écran principal.
     *
     * @return la fréquence en images par seconde, ou {@value #FALLBACK_REFRESH_RATE} si elle est inconnue
     */
    private static int refreshRate() {
        try {
            int rate = Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate;
            return rate > 0 ? rate : FALLBACK_REFRESH_RATE;
        } catch (RuntimeException e) {
            return FALLBACK_REFRESH_RATE;
        }
    }
}
