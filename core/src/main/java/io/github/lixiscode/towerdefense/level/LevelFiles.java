package io.github.lixiscode.towerdefense.level;

import com.badlogic.gdx.utils.GdxRuntimeException;
import io.github.lixiscode.towerdefense.data.DataFiles;
import io.github.lixiscode.towerdefense.log.GameLog;
import java.util.Map;

/** Charge les données des niveaux depuis {@code assets/data}. */
public final class LevelFiles {
    /** Classe utilitaire : aucune instance. */
    private LevelFiles() {}

    /**
     * Charge la carte d'un niveau. Sans elle le niveau ne peut pas s'ouvrir : l'erreur remonte à l'appelant.
     *
     * @param number numéro du niveau (1 ou plus)
     * @return la carte
     * @throws GdxRuntimeException      si le fichier manque
     * @throws IllegalArgumentException si son contenu est incorrect
     */
    public static LevelMap loadMap(int number) {
        String file = "niveaux/niveau_" + number + ".json";
        return LevelReader.readMap(DataFiles.read(file), file);
    }

    /**
     * Charge les points d'ancrage des images. En cas d'échec, l'erreur est journalisée et les images
     * seront posées par le milieu de leur bord bas.
     *
     * @return les points d'ancrage par image, vide en cas d'échec
     */
    public static Map<String, Anchor> loadAnchors() {
        String file = "ancrages.json";
        try {
            return LevelReader.readAnchors(DataFiles.read(file), file);
        } catch (GdxRuntimeException | IllegalArgumentException e) {
            GameLog.error("Niveaux", "Points d'ancrage illisibles ; les décors seront posés par leur bord bas.", e);
            return Map.of();
        }
    }
}
