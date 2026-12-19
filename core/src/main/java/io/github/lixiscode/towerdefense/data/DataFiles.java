package io.github.lixiscode.towerdefense.data;

import com.badlogic.gdx.Gdx;

/** Lit les fichiers de {@code assets/data}. */
public final class DataFiles {
    /** Dossier des données, relatif aux assets. */
    private static final String DATA_DIR = "data/";

    /** Classe utilitaire : aucune instance. */
    private DataFiles() {}

    /**
     * Lit un fichier de données en entier.
     *
     * @param file chemin sous {@code data/}
     * @return le contenu
     * @throws com.badlogic.gdx.utils.GdxRuntimeException si le fichier manque
     */
    public static String read(String file) {
        return Gdx.files.internal(DATA_DIR + file).readString("UTF-8");
    }
}
