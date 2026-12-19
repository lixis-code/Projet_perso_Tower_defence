package io.github.lixiscode.towerdefense.tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SvgCheckerTest {
    private static final ArtRules RULES = ArtRules.parse(
        List.of("# commentaire", "encre  #161a29  contour", "ombre  #000000", "or-3  #F2C14E"),
        List.of("monstres 32x32 48x48", "tours 64x96"));
    private final SvgChecker checker = new SvgChecker(RULES);

    private static String svg(int w, int h, String body) {
        return "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" + w + "\" height=\"" + h
            + "\" viewBox=\"0 0 " + w + " " + h + "\"><title>Essai</title>" + body + "</svg>";
    }

    private SvgChecker.Result check(String body) {
        return checker.check(svg(32, 32, body), "monstres");
    }

    private static void assertError(SvgChecker.Result result, String fragment) {
        assertTrue(result.errors.stream().anyMatch(e -> e.contains(fragment)),
            "attendu une erreur contenant « " + fragment + " », obtenu " + result.errors);
    }

    @Test
    void acceptsPaletteColorsInAnyCase() {
        SvgChecker.Result result = check("<g fill=\"#f2c14e\" stroke=\"#161A29\" stroke-width=\"2\">"
            + "<circle cx=\"16\" cy=\"16\" r=\"8\"/><path d=\"M0 0L4 4\" fill=\"none\"/></g>");
        assertTrue(result.ok(), result.errors.toString());
        assertEquals(32, result.width);
        assertEquals(32, result.height);
    }

    @Test
    void rejectsColorsOutsideThePalette() {
        assertError(check("<rect width=\"4\" height=\"4\" fill=\"#ff0000\"/>"), "hors de art/palette.txt");
        assertError(check("<rect width=\"4\" height=\"4\" fill=\"red\"/>"), "#rrggbb");
        assertError(check("<rect width=\"4\" height=\"4\" fill=\"#f2c14e\" stroke=\"rgb(0,0,0)\"/>"), "#rrggbb");
    }

    @Test
    void blackIsOnlyForTranslucentShadows() {
        assertError(check("<ellipse cx=\"16\" cy=\"28\" rx=\"8\" ry=\"3\" fill=\"#000000\"/>"), "ombre portée");
        assertTrue(check("<ellipse cx=\"16\" cy=\"28\" rx=\"8\" ry=\"3\" fill=\"#000000\" opacity=\"0.25\"/>").ok());
        assertTrue(check("<g opacity=\"0.5\"><ellipse cx=\"16\" cy=\"28\" rx=\"8\" ry=\"3\" fill=\"#000000\""
            + " fill-opacity=\"0.5\"/></g>").ok());
    }

    @Test
    void rejectsForbiddenElementsAndAttributes() {
        assertError(check("<defs><linearGradient id=\"d\"/></defs>"), "dégradé");
        assertError(check("<text x=\"0\" y=\"10\" fill=\"#161a29\">A</text>"), "<text>");
        assertError(check("<rect width=\"4\" height=\"4\" style=\"fill:#161a29\"/>"), "attribut style");
        assertError(check("<image href=\"file:///etc/passwd\"/>"), "<image>");
    }

    @Test
    void everyShapeNeedsAFill() {
        assertError(check("<circle cx=\"16\" cy=\"16\" r=\"8\"/>"), "sans fill");
        assertError(check("<line x1=\"0\" y1=\"0\" x2=\"4\" y2=\"4\"/>"), "sans stroke");
        // Dans un clipPath, la forme ne sert que de découpe : pas de couleur exigée.
        assertTrue(check("<defs><clipPath id=\"c\"><rect width=\"4\" height=\"4\"/></clipPath></defs>").ok());
    }

    @Test
    void sizeMustMatchTheCategory() {
        assertTrue(checker.check(svg(48, 48, ""), "monstres").ok());
        assertError(checker.check(svg(40, 40, ""), "monstres"), "non permise pour monstres");
        assertError(checker.check(svg(32, 32, ""), "tours"), "permises : 64x96");
        assertError(checker.check("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"32px\" height=\"32\""
            + " viewBox=\"0 0 32 32\"/>", "monstres"), "entiers sans unité");
        assertError(checker.check("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"32\" height=\"32\""
            + " viewBox=\"0 0 64 64\"/>", "monstres"), "comme width et height");
        assertError(checker.check("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"99999999999\" height=\"32\""
            + " viewBox=\"0 0 99999999999 32\"/>", "monstres"), "trop grands");
        assertError(checker.check(svg(32, 32, ""), "inconnue"), "permises : aucune");
    }

    @Test
    void refusesDoctypesAndBrokenXml() {
        assertError(checker.check("<!DOCTYPE svg [<!ENTITY x SYSTEM \"file:///etc/passwd\">]>"
            + svg(32, 32, "&x;"), "monstres"), "XML illisible");
        assertError(checker.check("<svg", "monstres"), "XML illisible");
        assertError(checker.check("<svg width=\"32\" height=\"32\" viewBox=\"0 0 32 32\"/>", "monstres"), "xmlns");
    }

    @Test
    void useMustPointInsideTheFile() {
        assertError(check("<use href=\"autre.svg#a\"/>"), "href");
        assertTrue(check("<defs><circle id=\"a\" r=\"2\" fill=\"#161a29\"/></defs><use href=\"#a\"/>").ok());
    }

    @Test
    void requiresANonEmptyTitle() {
        String bare = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"32\" height=\"32\" viewBox=\"0 0 32 32\">";
        assertError(checker.check(bare + "</svg>", "monstres"), "<title>");
        assertError(checker.check(bare + "<title> </title></svg>", "monstres"), "<title>");
    }
}
