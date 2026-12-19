package io.github.lixiscode.towerdefense.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Tests des formes dessinées par code. */
class ShapesTest {

    /** Les coins sont arrondis mais les bords restent pleins. */
    @Test
    void roundedRectExcludesCornersButKeepsEdges() {
        Shape shape = Shapes.roundedRect(64, 64, 0, 14);
        assertFalse(shape.contains(0.5f, 0.5f));
        assertTrue(shape.contains(32, 0.5f));
        assertTrue(shape.contains(0.5f, 32));
        assertTrue(shape.contains(32, 32));
    }

    /** La marge laisse une bordure libre autour de la forme. */
    @Test
    void roundedRectInsetLeavesBorder() {
        Shape inner = Shapes.roundedRect(64, 64, 3, 11);
        assertFalse(inner.contains(32, 1));
        assertTrue(inner.contains(32, 4));
    }

    /** Une marge ou un rayon impossible est refusé. */
    @Test
    void roundedRectRejectsImpossibleSizes() {
        assertThrows(IllegalArgumentException.class, () -> Shapes.roundedRect(64, 64, 40, 2));
        assertThrows(IllegalArgumentException.class, () -> Shapes.roundedRect(64, 64, 0, 40));
        assertThrows(IllegalArgumentException.class, () -> Shapes.roundedRect(64, 64, -1, 2));
    }
}
