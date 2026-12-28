package io.github.lixiscode.towerdefense.level;

import io.github.lixiscode.towerdefense.battle.MonsterType;
import io.github.lixiscode.towerdefense.data.DataNode;
import java.util.Map;

/**
 * Transforme les fichiers JSON de {@code assets/data} en données de jeu.
 * <p>
 * Dans ces fichiers, y se compte depuis le haut, comme dans les dessins SVG ; il est retourné ici une
 * fois pour toutes, et le reste du jeu compte depuis le bas.
 */
public final class LevelReader {
    /** Classe utilitaire : aucune instance. */
    private LevelReader() {}

    /**
     * Lit la carte d'un niveau.
     *
     * @param json contenu du fichier
     * @param file nom du fichier, pour les messages d'erreur
     * @return la carte
     * @throws IllegalArgumentException si une donnée manque ou est incorrecte ; le message nomme le champ
     */
    public static LevelMap readMap(String json, String file) {
        DataNode root = DataNode.parse(json, file);
        return new LevelMap(
            root.text("name"),
            rules(root),
            root.text("background"),
            root.positive("pathWidth"),
            root.list("path", 2, LevelReader::point),
            root.list("towerSpots", 1, LevelReader::point),
            point(root.child("heroStart")),
            root.positive("flagSize"),
            root.list("flags", 0, LevelReader::placement),
            root.list("decor", 0, LevelReader::placement));
    }

    /**
     * Lit les règles de la partie.
     *
     * @param root racine du fichier du niveau
     * @return les règles
     */
    private static LevelRules rules(DataNode root) {
        int lives = root.count("lives");
        if (lives == 0) throw root.invalid("lives", "au moins une vie attendue");
        return new LevelRules(root.count("startGold"), lives, root.nonNegative("waveDelay"),
            root.list("waves", 1, wave -> new Wave(wave.list("groups", 1, LevelReader::group))));
    }

    /**
     * Lit un groupe de monstres d'une vague.
     *
     * @param node objet avec {@code monster}, {@code count}, {@code interval} et {@code delay}
     * @return le groupe
     */
    private static SpawnGroup group(DataNode node) {
        int count = node.count("count");
        if (count == 0) throw node.invalid("count", "au moins un monstre attendu");
        return new SpawnGroup(node.choice("monster", MonsterType.values(), MonsterType::id), count,
            node.nonNegative("interval"), node.nonNegative("delay"));
    }

    /**
     * Lit les points d'ancrage des images.
     *
     * @param json contenu du fichier
     * @param file nom du fichier, pour les messages d'erreur
     * @return le point d'ancrage de chaque image, par chemin sous {@code textures/}
     * @throws IllegalArgumentException si une donnée manque ou est incorrecte ; le message nomme le champ
     */
    public static Map<String, Anchor> readAnchors(String json, String file) {
        return DataNode.parse(json, file).entries(LevelReader::anchor);
    }

    /**
     * Lit une position et la compte depuis le bas de la carte.
     *
     * @param node objet avec {@code x} et {@code y}
     * @return la position
     */
    private static Point point(DataNode node) {
        return new Point(node.number("x"), LevelMap.HEIGHT - node.number("y"));
    }

    /**
     * Lit une image posée sur la carte.
     *
     * @param node objet avec {@code image}, {@code x} et {@code y}
     * @return l'image et sa position
     */
    private static Placement placement(DataNode node) {
        return new Placement(node.text("image"), point(node));
    }

    /**
     * Lit un point d'ancrage et le compte depuis le bas du cadre. Sans {@code height}, le cadre est carré.
     *
     * @param node objet avec {@code frame}, {@code x}, {@code y} et au besoin {@code height}
     * @return le point d'ancrage
     */
    private static Anchor anchor(DataNode node) {
        float width = node.positive("frame");
        float height = node.nonNegative("height", width);
        return new Anchor(width, height, node.number("x"), height - node.number("y"));
    }
}
