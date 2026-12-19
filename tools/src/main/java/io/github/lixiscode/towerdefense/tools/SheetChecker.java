package io.github.lixiscode.towerdefense.tools;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Vérifie une planche d'animation une fois rendue : chaque image doit être dessinée et rester dans
 * sa case. Un dessin qui touche le bord serait coupé, ou apparaîtrait dans l'image voisine en jeu.
 */
final class SheetChecker {
    /** Classe utilitaire : aucune instance. */
    private SheetChecker() {}

    /**
     * Vérifie toutes les cases d'une planche.
     *
     * @param sheet planche rendue
     * @param frameWidth largeur d'une case, en pixels
     * @param frameHeight hauteur d'une case, en pixels
     * @return les problèmes à afficher, vide si la planche est correcte
     */
    static List<String> check(BufferedImage sheet, int frameWidth, int frameHeight) {
        List<String> errors = new ArrayList<>();
        for (int y = 0; y + frameHeight <= sheet.getHeight(); y += frameHeight) {
            for (int x = 0; x + frameWidth <= sheet.getWidth(); x += frameWidth) {
                String where = "ligne " + (y / frameHeight + 1) + ", image " + (x / frameWidth + 1) + " : ";
                BufferedImage frame = sheet.getSubimage(x, y, frameWidth, frameHeight);
                if (isEmpty(frame)) {
                    errors.add(where + "case vide");
                } else {
                    String sides = touchedSides(frame);
                    if (!sides.isEmpty()) errors.add(where + "le dessin touche le bord (" + sides + ") et serait coupé");
                }
            }
        }
        return errors;
    }

    /**
     * Dit si une case ne contient aucun pixel visible.
     *
     * @param frame case
     * @return vrai si elle est entièrement transparente
     */
    private static boolean isEmpty(BufferedImage frame) {
        for (int y = 0; y < frame.getHeight(); y++) {
            if (hasInk(frame, 0, y, 1, 0)) return false;
        }
        return true;
    }

    /**
     * Nomme les bords de la case touchés par le dessin.
     *
     * @param frame case
     * @return par exemple « haut, droite », ou une chaîne vide
     */
    private static String touchedSides(BufferedImage frame) {
        List<String> sides = new ArrayList<>();
        if (hasInk(frame, 0, 0, 1, 0)) sides.add("haut");
        if (hasInk(frame, 0, frame.getHeight() - 1, 1, 0)) sides.add("bas");
        if (hasInk(frame, 0, 0, 0, 1)) sides.add("gauche");
        if (hasInk(frame, frame.getWidth() - 1, 0, 0, 1)) sides.add("droite");
        return String.join(", ", sides);
    }

    /**
     * Cherche un pixel visible en avançant en ligne droite jusqu'à sortir de l'image.
     *
     * @param image image à parcourir
     * @param x abscisse de départ
     * @param y ordonnée de départ
     * @param dx pas horizontal
     * @param dy pas vertical
     * @return vrai si un pixel n'est pas transparent
     */
    private static boolean hasInk(BufferedImage image, int x, int y, int dx, int dy) {
        for (; x < image.getWidth() && y < image.getHeight(); x += dx, y += dy) {
            if (image.getRGB(x, y) >>> 24 != 0) return true;
        }
        return false;
    }
}
