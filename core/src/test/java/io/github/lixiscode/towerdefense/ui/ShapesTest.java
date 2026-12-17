package io.github.lixiscode.towerdefense.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ShapesTest {

    @Test
    void roundedRectExcludesCornersButKeepsEdges() {
        Shape shape = Shapes.roundedRect(64, 64, 0, 14);
        assertFalse(shape.contains(0.5f, 0.5f));
        assertTrue(shape.contains(32, 0.5f));
        assertTrue(shape.contains(0.5f, 32));
        assertTrue(shape.contains(32, 32));
    }

    @Test
    void roundedRectInsetLeavesBorder() {
        Shape inner = Shapes.roundedRect(64, 64, 3, 11);
        assertFalse(inner.contains(32, 1));
        assertTrue(inner.contains(32, 4));
    }
}
