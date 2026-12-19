package io.github.lixiscode.towerdefense.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** L'outil complet sur un faux projet : rendu, nettoyage, et fichiers fautifs qui ne le font pas planter. */
class ArtBuilderTest {
    private static final String VALID_SVG = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"32\" height=\"32\""
        + " viewBox=\"0 0 32 32\"><title>Essai</title><rect width=\"32\" height=\"32\" fill=\"#2b1f1a\"/></svg>";

    @TempDir
    Path root;

    /** Prépare un projet minimal : palette, une catégorie « monstres » en 32x32. */
    @BeforeEach
    void createRules() throws IOException {
        Files.createDirectories(root.resolve("art/svg/monstres"));
        Files.write(root.resolve("art/palette.txt"), List.of("encre #2b1f1a"), StandardCharsets.UTF_8);
        Files.write(root.resolve("art/formats.txt"), List.of("monstres 32x32"), StandardCharsets.UTF_8);
    }

    /** Écrit un SVG dans la catégorie monstres. */
    private void writeSvg(String name, String content) throws IOException {
        Files.writeString(root.resolve("art/svg/monstres").resolve(name), content, StandardCharsets.UTF_8);
    }

    private int run() throws IOException {
        return new ArtBuilder(root).run(List.of(), false);
    }

    @Test
    void emptyCategoryIsConformingAndWritesNothing() throws IOException {
        assertEquals(0, run());
        assertFalse(Files.exists(root.resolve("assets/textures/monstres")));
    }

    @Test
    void rendersAtDoubleSizeAndRemovesOrphans() throws IOException {
        writeSvg("gobelin.svg", VALID_SVG);
        Path orphan = root.resolve("assets/textures/monstres/ancien.png");
        Files.createDirectories(orphan.getParent());
        Files.write(orphan, new byte[] {1});

        assertEquals(0, run());
        Path png = root.resolve("assets/textures/monstres/gobelin.png");
        assertEquals(64, javax.imageio.ImageIO.read(png.toFile()).getWidth());
        assertFalse(Files.exists(orphan));
        assertTrue(Files.exists(root.resolve("art/apercu/monstres.png")));
        assertTrue(Files.exists(root.resolve("art/apercu/tout.png")));

        long before = Files.getLastModifiedTime(png).toMillis();
        assertEquals(0, run());
        assertEquals(before, Files.getLastModifiedTime(png).toMillis(), "un PNG identique ne doit pas être réécrit");
    }

    @Test
    void badFilesAreCountedWithoutCrashing() throws IOException {
        writeSvg("gobelin.svg", VALID_SVG);
        writeSvg("Mauvais-Nom.svg", VALID_SVG);
        writeSvg("casse.svg", "<svg");
        Files.write(root.resolve("art/svg/monstres/encodage.svg"), new byte[] {'<', (byte) 0xff, (byte) 0xfe});
        Files.createDirectories(root.resolve("art/svg/inconnue"));

        assertEquals(4, run());
        // Une catégorie en erreur n'est pas écrite, même pour ses fichiers conformes.
        assertFalse(Files.exists(root.resolve("assets/textures/monstres/gobelin.png")));
    }

    @Test
    void unknownRequestedCategoryIsAnError() throws IOException {
        assertEquals(1, new ArtBuilder(root).run(List.of("dragons"), true));
    }

    @Test
    void missingRulesFileStopsWithItsName() throws IOException {
        Files.delete(root.resolve("art/formats.txt"));
        IOException e = assertThrows(IOException.class, this::run);
        assertTrue(e.getMessage().contains("formats.txt"), e.getMessage());
    }
}
