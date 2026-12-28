package io.github.lixiscode.towerdefense.level;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Vérifie la lecture des cartes et le contenu livré avec le jeu. */
class LevelReaderTest {
    /** Dossier des assets, vu depuis le module {@code core} où tournent les tests. */
    private static final Path ASSETS = Path.of("..", "assets");
    /** Plus petite carte valide. */
    private static final String MINIMAL = """
        {"name":"Essai","startGold":100,"lives":5,"waveDelay":3,
         "waves":[{"groups":[{"monster":"loup","count":2,"interval":1,"delay":0}]}],"background":"fond","pathWidth":10,"heroStart":{"x":9,"y":20},"flagSize":5,"flags":[],
         "path":[{"x":0,"y":0},{"x":30,"y":700}],"towerSpots":[{"x":1,"y":2}],
         "decor":[{"image":"arbre","x":3,"y":20}]}""";

    /** Le y du fichier part du haut, celui du jeu part du bas. */
    @Test
    void retourneLesPositions() {
        LevelMap map = LevelReader.readMap(MINIMAL, "essai.json");
        assertEquals(new Point(0, 720), map.path().get(0));
        assertEquals(new Point(30, 20), map.path().get(1));
        assertEquals(new Placement("arbre", new Point(3, 700)), map.decor().get(0));
        assertEquals(new Anchor(64, 64, 32, 9),
            LevelReader.readAnchors("{\"a\":{\"frame\":64,\"x\":32,\"y\":55}}", "a.json").get("a"));
    }

    /** Une donnée fautive est refusée avec le nom du fichier et du champ. */
    @Test
    void nommeLeChampFautif() {
        assertRefused(MINIMAL.replace("\"y\":700", "\"y\":\"bas\""), "essai.json > path[1] > y");
        assertRefused(MINIMAL.replace("\"pathWidth\":10", "\"pathWidth\":0"), "essai.json > pathWidth");
        assertRefused(MINIMAL.replace("\"name\":\"Essai\",", ""), "essai.json > name");
        assertRefused(MINIMAL.replace(",{\"x\":30,\"y\":700}", ""), "essai.json > path");
        assertRefused(MINIMAL.replace("{\"x\":1,\"y\":2}", "4"), "essai.json > towerSpots[0]");
        assertRefused(MINIMAL.replace("\"loup\"", "\"licorne\""), "essai.json > waves[0] > groups[0] > monster");
        assertRefused(MINIMAL.replace("\"lives\":5", "\"lives\":0"), "essai.json > lives");
    }

    /** Un texte vide, tronqué ou qui n'est pas un objet est refusé sans autre exception. */
    @Test
    void refuseUnJsonIllisible() {
        assertRefused("", "essai.json");
        assertRefused("[]", "essai.json");
        assertRefused("{\"name\": [", "essai.json");
    }

    /**
     * Chaque niveau livré se lit, ses images existent et celles posées ont un point d'ancrage.
     *
     * @throws IOException si les assets ne se lisent pas
     */
    @Test
    void niveauxLivresComplets() throws IOException {
        Map<String, Anchor> anchors = LevelReader.readAnchors(read(ASSETS.resolve("data/ancrages.json")), "ancrages.json");
        for (String path : anchors.keySet()) {
            if (!Files.isDirectory(ASSETS.resolve("textures/" + path))) assertImageExists(path);
        }
        try (Stream<Path> files = Files.list(ASSETS.resolve("data/niveaux"))) {
            for (Path file : files.toList()) {
                LevelMap map = LevelReader.readMap(read(file), file.getFileName().toString());
                assertImageExists(map.background());
                Stream.concat(map.decor().stream(), map.flags().stream())
                    .forEach(item -> assertTrue(anchors.containsKey(item.image()), "Sans ancrage : " + item.image()));
            }
        }
    }

    /**
     * Vérifie qu'une carte est refusée avec un message précis.
     *
     * @param json     contenu fautif
     * @param location emplacement attendu au début du message
     */
    private static void assertRefused(String json, String location) {
        IllegalArgumentException error =
            assertThrows(IllegalArgumentException.class, () -> LevelReader.readMap(json, "essai.json"));
        assertTrue(error.getMessage().startsWith(location + " : "), error.getMessage());
    }

    /**
     * Vérifie qu'une image du jeu existe.
     *
     * @param image chemin sous {@code textures/}, sans l'extension
     */
    private static void assertImageExists(String image) {
        assertTrue(Files.isRegularFile(ASSETS.resolve("textures/" + image + ".png")), "Image absente : " + image);
    }

    /**
     * Lit un fichier en entier.
     *
     * @param file fichier
     * @return son contenu
     * @throws IOException si la lecture échoue
     */
    private static String read(Path file) throws IOException {
        return Files.readString(file);
    }
}
