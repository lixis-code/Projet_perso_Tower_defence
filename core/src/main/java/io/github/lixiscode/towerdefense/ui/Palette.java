package io.github.lixiscode.towerdefense.ui;

import com.badlogic.gdx.graphics.Color;

/**
 * Couleurs de l'interface, réunies ici pour changer de thème en un seul endroit.
 * Les couleurs des images, elles, viennent de {@code art/palette.txt}.
 */
public final class Palette {
    /** Classe de constantes : aucune instance. */
    private Palette() {}

    /** Fond des écrans. */
    public static final Color BACKGROUND = Color.valueOf("1b1f2e");
    /** Fond des panneaux dessinés par code. */
    public static final Color PANEL = Color.valueOf("262c40");
    /** Bordure des panneaux dessinés par code. */
    public static final Color BORDER = Color.valueOf("4a5578");
    /** Bouton texte au repos. */
    public static final Color BUTTON = Color.valueOf("34405e");
    /** Bouton texte survolé. */
    public static final Color BUTTON_OVER = Color.valueOf("45537c");
    /** Bouton texte enfoncé. */
    public static final Color BUTTON_DOWN = Color.valueOf("252d45");
    /** Texte courant : crème, la couleur « texte » de la charte. */
    public static final Color TEXT = Color.valueOf("f6f1e4");
    /** Texte secondaire : gris chaud. */
    public static final Color TEXT_MUTED = Color.valueOf("c2baad");
    /** Titres : or. */
    public static final Color TITLE = Color.valueOf("f2c037");
    /** Prix trop élevé : rouge. */
    public static final Color REFUSED = Color.valueOf("ff6b5e");
    /** Contour des lettres, même encre que le contour des images. */
    public static final Color INK = Color.valueOf("2b1f1a");
}
