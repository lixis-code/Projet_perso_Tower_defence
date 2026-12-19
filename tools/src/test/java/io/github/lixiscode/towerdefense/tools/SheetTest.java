package io.github.lixiscode.towerdefense.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Planches d'animation : lecture de leur format, contrôle des cases et page d'aperçu. */
class SheetTest {
    /** Côté d'une case des planches d'essai, en pixels. */
    private static final int FRAME = 8;

    /** Crée une planche de deux cases avec un point visible au centre de la première. */
    private static BufferedImage sheetWithFirstFrame() {
        BufferedImage sheet = new BufferedImage(2 * FRAME, FRAME, BufferedImage.TYPE_INT_ARGB);
        sheet.setRGB(4, 4, 0xff2b1f1a);
        return sheet;
    }

    /** Un format de planche donne la taille totale et celle d'une case. */
    @Test
    void sheetFormatGivesFrameSize() {
        ArtRules rules = ArtRules.parse(List.of("encre #2b1f1a"), List.of("monstres 32x32 48x48*6x2"));
        assertEquals("48x48", rules.frameSize("monstres", 288, 96).toString());
        assertEquals("32x32", rules.frameSize("monstres", 32, 32).toString());
        assertNull(rules.frameSize("monstres", 48, 48));
        assertEquals("32x32, 288x96 (6x2 cases de 48x48)", rules.allowedSizes("monstres"));
    }

    /** Une case vide est signalée avec sa position. */
    @Test
    void emptyFrameIsReported() {
        assertEquals(List.of("ligne 1, image 2 : case vide"), SheetChecker.check(sheetWithFirstFrame(), FRAME, FRAME));
    }

    /** Un dessin collé au bord de sa case est signalé avec le côté touché. */
    @Test
    void drawingOnFrameEdgeIsReported() {
        BufferedImage sheet = sheetWithFirstFrame();
        sheet.setRGB(FRAME, 4, 0xff2b1f1a);
        List<String> errors = SheetChecker.check(sheet, FRAME, FRAME);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("image 2") && errors.get(0).contains("gauche"), errors.get(0));
    }

    /** Une planche correcte ne donne aucune erreur. */
    @Test
    void cleanSheetIsAccepted() {
        BufferedImage sheet = sheetWithFirstFrame();
        sheet.setRGB(FRAME + 4, 4, 0xff2b1f1a);
        assertEquals(List.of(), SheetChecker.check(sheet, FRAME, FRAME));
    }

    /** La page d'aperçu joue chaque ligne de la planche. */
    @Test
    void previewPlaysEveryRow() {
        String html = AnimationPreview.html(List.of(new AnimationPreview.Sheet("monstres", "loup", 128, 128, 6, 2)));
        assertEquals(2, html.split("monstres/loup.png", -1).length - 1);
        assertTrue(html.contains("--fin:-768px"), html);
    }
}
