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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Lecture de art/palette.txt et art/formats.txt, et messages quand ils sont mal écrits. */
class ArtRulesTest {
    private static final List<String> PALETTE = List.of("# commentaire", "", "encre  #2B1F1A  contour", "ombre #000000");
    private static final List<String> FORMATS = List.of("# commentaire", "tours  64x96  32x32", "monstres 32x32");

    /** Vérifie que la lecture échoue avec un message contenant chaque fragment donné. */
    private static void assertInvalid(List<String> palette, List<String> formats, String... fragments) {
        ArtRules.InvalidRulesException e = assertThrows(ArtRules.InvalidRulesException.class,
            () -> ArtRules.parse(palette, formats));
        for (String fragment : fragments) {
            assertTrue(e.getMessage().contains(fragment), "« " + fragment + " » absent de : " + e.getMessage());
        }
    }

    @Test
    void readsPaletteAndFormatsIgnoringCommentsAndBlankLines() {
        ArtRules rules = ArtRules.parse(PALETTE, FORMATS);
        assertTrue(rules.isPaletteColor("#2b1f1a"));
        assertTrue(rules.isPaletteColor("#2B1F1A"));
        assertFalse(rules.isPaletteColor("#ffffff"));
        assertFalse(rules.isPaletteColor(null));
        assertEquals(List.of("tours", "monstres"), List.copyOf(rules.categories()));
        assertTrue(rules.isAllowedSize("tours", 32, 32));
        assertFalse(rules.isAllowedSize("tours", 96, 64));
        assertEquals("64x96, 32x32", rules.allowedSizes("tours"));
    }

    @Test
    void unknownCategoryHasNoSize() {
        ArtRules rules = ArtRules.parse(PALETTE, FORMATS);
        assertFalse(rules.isAllowedSize("inconnue", 32, 32));
        assertFalse(rules.isAllowedSize(null, 32, 32));
        assertEquals("aucune", rules.allowedSizes("inconnue"));
    }

    @Test
    void badPaletteLinesNameTheLine() {
        assertInvalid(List.of("encre #2b1f1a", "rouge"), FORMATS, "palette, ligne 2", "rouge");
        assertInvalid(List.of("encre #2b1f1a", "autre #2B1F1A"), FORMATS, "ligne 2", "double", "encre");
    }

    @Test
    void emptyFilesAreRefused() {
        assertInvalid(List.of("# rien"), FORMATS, "aucune couleur");
        assertInvalid(PALETTE, List.of(), "aucune catégorie");
    }

    @Test
    void badFormatLinesNameTheLine() {
        assertInvalid(PALETTE, List.of("tours"), "formats, ligne 1", "catégorie taille");
        assertInvalid(PALETTE, List.of("tours 64x"), "taille illisible : 64x");
        assertInvalid(PALETTE, List.of("tours 0x32"), "taille nulle");
        assertInvalid(PALETTE, List.of("tours 99999999999x32"), "trop grande");
        assertInvalid(PALETTE, List.of("tours 32x32", "tours 64x64"), "ligne 2", "déjà définie");
        assertInvalid(PALETTE, List.of("../tours 32x32"), "nom de catégorie");
    }

    @Test
    void loadNamesTheMissingOrBrokenFile(@TempDir Path dir) throws IOException {
        Path palette = dir.resolve("palette.txt");
        Path formats = dir.resolve("formats.txt");
        Files.write(formats, FORMATS, StandardCharsets.UTF_8);

        IOException missing = assertThrows(IOException.class, () -> ArtRules.load(palette, formats));
        assertTrue(missing.getMessage().contains("palette.txt"), missing.getMessage());
        assertTrue(missing.getMessage().contains("introuvable"), missing.getMessage());

        Files.write(palette, new byte[] {'a', ' ', (byte) 0xff, (byte) 0xfe});
        IOException badEncoding = assertThrows(IOException.class, () -> ArtRules.load(palette, formats));
        assertTrue(badEncoding.getMessage().contains("UTF-8"), badEncoding.getMessage());

        Files.write(palette, List.of("encre"), StandardCharsets.UTF_8);
        ArtRules.InvalidRulesException invalid = assertThrows(ArtRules.InvalidRulesException.class,
            () -> ArtRules.load(palette, formats));
        assertTrue(invalid.getMessage().contains("palette.txt, ligne 1"), invalid.getMessage());
    }
}
