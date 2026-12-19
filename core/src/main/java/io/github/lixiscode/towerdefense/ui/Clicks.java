package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import io.github.lixiscode.towerdefense.log.GameLog;
import java.util.Objects;

/** Branche des actions sur les boutons, sans qu'une erreur puisse faire planter le jeu. */
public final class Clicks {
    /** Classe utilitaire : aucune instance. */
    private Clicks() {}

    /**
     * Lance une action à chaque clic sur un bouton. Une erreur dans l'action est journalisée.
     *
     * @param button bouton à écouter
     * @param action action à lancer
     */
    public static void onClick(Button button, Runnable action) {
        Objects.requireNonNull(action, "Action manquante");
        button.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                try {
                    action.run();
                } catch (RuntimeException e) {
                    GameLog.error("Interface", "Erreur pendant le clic sur « " + button.getName() + " ».", e);
                }
            }
        });
    }

    /**
     * Crée un bouton fait d'une seule image.
     *
     * @param skin   style de l'interface
     * @param style  nom du style du bouton dans le skin
     * @param name   nom du bouton, pour le journal et les tests
     * @param action action du clic
     * @return le bouton
     */
    public static Button imageButton(Skin skin, String style, String name, Runnable action) {
        Button button = new Button(skin, style);
        button.setName(name);
        onClick(button, action);
        return button;
    }
}
