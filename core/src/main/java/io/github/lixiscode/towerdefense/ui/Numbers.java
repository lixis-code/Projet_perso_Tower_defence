package io.github.lixiscode.towerdefense.ui;

import java.util.Locale;

/** Met les nombres en forme pour l'interface. */
public final class Numbers {
    /** Classe utilitaire : aucune instance. */
    private Numbers() {}

    /**
     * Écrit un nombre avec toujours un chiffre après la virgule, pour un temps qui défile sans sauter.
     *
     * @param value nombre
     * @return le texte
     */
    public static String tenths(float value) {
        return String.format(Locale.FRANCE, "%.1f", value);
    }

    /**
     * Écrit un nombre court : « 12 », « 1,2 », ou « 0,35 » en dessous de 1.
     *
     * @param value nombre
     * @return le texte
     */
    public static String brief(float value) {
        if (Math.abs(value - Math.round(value)) < 0.05f) return String.valueOf(Math.round(value));
        return String.format(Locale.FRANCE, value < 1 ? "%.2f" : "%.1f", value);
    }
}
